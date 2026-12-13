package com.dawn.studio.core.vocal

import com.dawn.studio.model.VocalNote
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.sin

enum class RenderState {
    IDLE,
    RENDERING,
    DONE,
    CANCELED,
    ERROR
}

data class RenderJob(
    val jobId: String,
    val singer: String,
    val noteCount: Int,
    val state: RenderState,
    val progress: Float,
    val cachedWavPath: String? = null,
    val errorMessage: String? = null
)

/**
 * VocalRenderEngine handles vocal synthesis abstraction, asynchronous background rendering,
 * caching WAV output to disk, and offline synthetic vocal rendering.
 */
class VocalRenderEngine(private val cacheDir: File) {

    private val jobRegistry = ConcurrentHashMap<String, RenderJob>()
    @Volatile
    private var isCancelled = false

    init {
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
    }

    fun getJob(jobId: String): RenderJob? = jobRegistry[jobId]

    fun cancelJob(jobId: String) {
        isCancelled = true
        jobRegistry[jobId]?.let {
            jobRegistry[jobId] = it.copy(state = RenderState.CANCELED)
        }
    }

    /**
     * Renders vocal notes into a cached 16-bit 44.1kHz mono WAV file deterministically.
     * Uses formant-approximation for singing phonemes offline.
     */
    fun renderVocalNotesAsync(
        jobId: String,
        singer: String,
        bpm: Double,
        vocalNotes: List<VocalNote>,
        onProgress: (Float) -> Unit = {},
        onComplete: (RenderJob) -> Unit = {}
    ) {
        isCancelled = false
        val initialJob = RenderJob(jobId, singer, vocalNotes.size, RenderState.RENDERING, 0.0f)
        jobRegistry[jobId] = initialJob

        Thread {
            try {
                if (vocalNotes.isEmpty()) {
                    val emptyFile = File(cacheDir, "$jobId.wav")
                    emptyFile.writeBytes(generateWavPcm(shortArrayOf(), 44100))
                    val doneJob = initialJob.copy(
                        state = RenderState.DONE,
                        progress = 1.0f,
                        cachedWavPath = emptyFile.absolutePath
                    )
                    jobRegistry[jobId] = doneJob
                    onProgress(1.0f)
                    onComplete(doneJob)
                    return@Thread
                }

                val sampleRate = 44100
                val ticksPerQuarter = 480.0
                val secondsPerTick = (60.0 / bpm) / ticksPerQuarter

                val maxTick = vocalNotes.maxOf { it.midiNote.startTick + it.midiNote.durationTicks }
                val totalSeconds = (maxTick * secondsPerTick) + 0.5
                val totalSamples = (totalSeconds * sampleRate).toInt().coerceAtLeast(sampleRate / 2)
                val buffer = FloatArray(totalSamples)

                vocalNotes.forEachIndexed { index, vNote ->
                    if (isCancelled) {
                        val canceledJob = initialJob.copy(state = RenderState.CANCELED)
                        jobRegistry[jobId] = canceledJob
                        onComplete(canceledJob)
                        return@Thread
                    }

                    val note = vNote.midiNote
                    val startSec = note.startTick * secondsPerTick
                    val durSec = note.durationTicks * secondsPerTick
                    val startSample = (startSec * sampleRate).toInt().coerceIn(0, totalSamples - 1)
                    val sampleCount = (durSec * sampleRate).toInt().coerceAtMost(totalSamples - startSample)

                    val freq = 440.0 * Math.pow(2.0, (note.pitch - 69) / 12.0)
                    val attack = (0.015 * sampleRate).toInt().coerceAtMost(sampleCount / 2)
                    val release = (0.025 * sampleRate).toInt().coerceAtMost(sampleCount / 2)

                    // Formant harmonics depending on vowel in lyric
                    val vowel = extractVowel(vNote.lyricSyllable)
                    val harmonicWeights = getFormantWeights(vowel)

                    for (i in 0 until sampleCount) {
                        val t = i.toDouble() / sampleRate
                        var sampleVal = 0.0
                        harmonicWeights.forEachIndexed { hIdx, weight ->
                            val harmonicFreq = freq * (hIdx + 1)
                            if (harmonicFreq < sampleRate / 2) {
                                sampleVal += sin(2.0 * PI * harmonicFreq * t) * weight
                            }
                        }

                        // Apply envelope
                        val env = when {
                            i < attack -> (i.toDouble() / attack)
                            i > sampleCount - release -> ((sampleCount - i).toDouble() / release)
                            else -> 1.0
                        }

                        val finalVal = (sampleVal * env * (note.velocity / 127.0) * 0.4).toFloat()
                        buffer[startSample + i] += finalVal
                    }

                    val prog = (index + 1).toFloat() / vocalNotes.size
                    jobRegistry[jobId] = initialJob.copy(progress = prog)
                    onProgress(prog)
                }

                // Convert to 16-bit PCM
                val pcmShorts = ShortArray(totalSamples)
                for (i in 0 until totalSamples) {
                    val clamped = buffer[i].coerceIn(-1.0f, 1.0f)
                    pcmShorts[i] = (clamped * 32767.0f).toInt().toShort()
                }

                val wavBytes = generateWavPcm(pcmShorts, sampleRate)
                val targetFile = File(cacheDir, "$jobId.wav")
                targetFile.writeBytes(wavBytes)

                val completedJob = RenderJob(
                    jobId = jobId,
                    singer = singer,
                    noteCount = vocalNotes.size,
                    state = RenderState.DONE,
                    progress = 1.0f,
                    cachedWavPath = targetFile.absolutePath
                )
                jobRegistry[jobId] = completedJob
                onProgress(1.0f)
                onComplete(completedJob)

            } catch (e: Exception) {
                val errorJob = RenderJob(
                    jobId = jobId,
                    singer = singer,
                    noteCount = vocalNotes.size,
                    state = RenderState.ERROR,
                    progress = 0.0f,
                    errorMessage = e.message ?: "Unknown error"
                )
                jobRegistry[jobId] = errorJob
                onComplete(errorJob)
            }
        }.start()
    }

    private fun extractVowel(lyric: String): Char {
        val lower = lyric.lowercase()
        return lower.firstOrNull { it in "aiueo" } ?: 'a'
    }

    private fun getFormantWeights(vowel: Char): DoubleArray {
        return when (vowel) {
            'a' -> doubleArrayOf(1.0, 0.7, 0.5, 0.3, 0.2)
            'i' -> doubleArrayOf(1.0, 0.2, 0.3, 0.8, 0.6)
            'u' -> doubleArrayOf(1.0, 0.4, 0.1, 0.1, 0.05)
            'e' -> doubleArrayOf(1.0, 0.8, 0.6, 0.4, 0.2)
            'o' -> doubleArrayOf(1.0, 0.6, 0.2, 0.1, 0.05)
            else -> doubleArrayOf(1.0, 0.5, 0.3)
        }
    }

    private fun generateWavPcm(pcmData: ShortArray, sampleRate: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val numChannels = 1
        val bitsPerSample = 16
        val byteRate = sampleRate * numChannels * (bitsPerSample / 8)
        val dataSize = pcmData.size * 2
        val chunkSize = 36 + dataSize

        out.write("RIFF".toByteArray())
        out.write(intToBytesLe(chunkSize))
        out.write("WAVE".toByteArray())

        out.write("fmt ".toByteArray())
        out.write(intToBytesLe(16)) // subchunk1 size
        out.write(shortToBytesLe(1))  // PCM
        out.write(shortToBytesLe(numChannels.toShort()))
        out.write(intToBytesLe(sampleRate))
        out.write(intToBytesLe(byteRate))
        out.write(shortToBytesLe((numChannels * (bitsPerSample / 8)).toShort()))
        out.write(shortToBytesLe(bitsPerSample.toShort()))

        out.write("data".toByteArray())
        out.write(intToBytesLe(dataSize))

        for (sample in pcmData) {
            out.write(sample.toInt() and 0xFF)
            out.write((sample.toInt() shr 8) and 0xFF)
        }
        return out.toByteArray()
    }

    private fun intToBytesLe(value: Int): ByteArray = byteArrayOf(
        (value and 0xFF).toByte(),
        ((value shr 8) and 0xFF).toByte(),
        ((value shr 16) and 0xFF).toByte(),
        ((value shr 24) and 0xFF).toByte()
    )

    private fun shortToBytesLe(value: Short): ByteArray = byteArrayOf(
        (value.toInt() and 0xFF).toByte(),
        ((value.toInt() shr 8) and 0xFF).toByte()
    )
}
