package com.dawn.studio.core.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.dawn.studio.model.ProjectManifest
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Non-blocking Android [AudioTrack] playback engine with metronome, play/stop,
 * and multi-track synthesis.
 */
class DawnAudioEngine {

    private val playing = AtomicBoolean(false)
    private var playbackThread: Thread? = null
    private var audioTrack: AudioTrack? = null

    fun isPlaying(): Boolean = playing.get()

    fun play(
        manifest: ProjectManifest,
        metronomeEnabled: Boolean = false,
        startTick: Long = 0L,
        ticksPerQuarterNote: Int = WavExporter.DEFAULT_PPQ,
        onTickUpdate: ((Long) -> Unit)? = null,
        onPlaybackComplete: (() -> Unit)? = null
    ) {
        stop()

        val pcm = WavExporter.renderStereoPcm(manifest, ticksPerQuarterNote)
        val bpm = manifest.bpm.coerceIn(20.0, 300.0)
        val secondsPerTick = 60.0 / (bpm * ticksPerQuarterNote)
        val startFrame = (startTick * secondsPerTick * WavExporter.SAMPLE_RATE).toInt().coerceAtLeast(0)
        val totalFrames = pcm.size / WavExporter.CHANNELS

        if (startFrame >= totalFrames) {
            onPlaybackComplete?.invoke()
            return
        }

        val minBufferBytes = AudioTrack.getMinBufferSize(
            WavExporter.SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(8192)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(WavExporter.SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .build()
            )
            .setBufferSizeInBytes(minBufferBytes)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack = track
        playing.set(true)
        track.play()

        val framesPerBeat = ((60.0 / bpm) * WavExporter.SAMPLE_RATE).toInt().coerceAtLeast(1)
        val numerator = manifest.timeSignatureNumerator.coerceAtLeast(1)
        val chunkFrames = 2048
        val chunkBuffer = ShortArray(chunkFrames * WavExporter.CHANNELS)

        playbackThread = Thread({
            try {
                var currentFrame = startFrame
                while (playing.get() && currentFrame < totalFrames) {
                    val framesToWrite = min(chunkFrames, totalFrames - currentFrame)
                    for (i in 0 until framesToWrite) {
                        val frameIndex = currentFrame + i
                        var left = pcm[frameIndex * 2].toInt()
                        var right = pcm[frameIndex * 2 + 1].toInt()

                        if (metronomeEnabled) {
                            val click = metronomeSample(frameIndex, framesPerBeat, numerator)
                            left = (left + click).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            right = (right + click).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        }

                        chunkBuffer[i * 2] = left.toShort()
                        chunkBuffer[i * 2 + 1] = right.toShort()
                    }

                    track.write(chunkBuffer, 0, framesToWrite * WavExporter.CHANNELS)
                    currentFrame += framesToWrite

                    val currentTick = (currentFrame.toDouble() / (WavExporter.SAMPLE_RATE * secondsPerTick)).toLong()
                    onTickUpdate?.invoke(currentTick)
                }
            } finally {
                val completedNormally = playing.getAndSet(false)
                try {
                    track.stop()
                } catch (_: IllegalStateException) {
                }
                track.release()
                if (audioTrack === track) {
                    audioTrack = null
                }
                if (completedNormally) {
                    onPlaybackComplete?.invoke()
                }
            }
        }, "DawnAudioEngine-Playback").apply {
            isDaemon = true
            start()
        }
    }

    fun stop() {
        playing.set(false)
        try {
            audioTrack?.pause()
            audioTrack?.flush()
        } catch (_: IllegalStateException) {
        }
        playbackThread?.join(300)
        playbackThread = null
    }

    private fun metronomeSample(frameIndex: Int, framesPerBeat: Int, beatsPerBar: Int): Int {
        val frameInBeat = frameIndex % framesPerBeat
        val clickDurationFrames = (0.025 * WavExporter.SAMPLE_RATE).toInt()
        if (frameInBeat >= clickDurationFrames) return 0

        val beatIndex = frameIndex / framesPerBeat
        val isDownbeat = (beatIndex % beatsPerBar) == 0
        val freq = if (isDownbeat) 1200.0 else 800.0
        val t = frameInBeat.toDouble() / WavExporter.SAMPLE_RATE
        val env = exp(-t * 140.0)
        val amp = if (isDownbeat) 0.35 else 0.22
        return (sin(2.0 * PI * freq * t) * env * amp * Short.MAX_VALUE).toInt()
    }
}
