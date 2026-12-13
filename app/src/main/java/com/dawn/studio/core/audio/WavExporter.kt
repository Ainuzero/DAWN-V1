package com.dawn.studio.core.audio

import com.dawn.studio.model.MidiNote
import com.dawn.studio.model.ProjectManifest
import com.dawn.studio.model.Track
import com.dawn.studio.model.TrackType
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Offline deterministic 16-bit 44.1 kHz stereo PCM WAV renderer for [ProjectManifest].
 * Honors track mute, solo, gain, pan, and project tempo (BPM).
 */
object WavExporter {

    const val SAMPLE_RATE = 44_100
    const val CHANNELS = 2
    const val BITS_PER_SAMPLE = 16
    const val DEFAULT_PPQ = 480
    private const val WAV_HEADER_SIZE = 44

    fun exportToFile(
        manifest: ProjectManifest,
        outputFile: File,
        ticksPerQuarterNote: Int = DEFAULT_PPQ
    ) {
        outputFile.parentFile?.mkdirs()
        outputFile.writeBytes(renderToWavBytes(manifest, ticksPerQuarterNote))
    }

    fun renderToWavBytes(
        manifest: ProjectManifest,
        ticksPerQuarterNote: Int = DEFAULT_PPQ
    ): ByteArray {
        val pcmSamples = renderStereoPcm(manifest, ticksPerQuarterNote)
        val dataSize = pcmSamples.size * 2
        val buffer = ByteBuffer.allocate(WAV_HEADER_SIZE + dataSize).order(ByteOrder.LITTLE_ENDIAN)

        // RIFF header
        buffer.put("RIFF".toByteArray(Charsets.US_ASCII))
        buffer.putInt(36 + dataSize)
        buffer.put("WAVE".toByteArray(Charsets.US_ASCII))

        // fmt subchunk
        buffer.put("fmt ".toByteArray(Charsets.US_ASCII))
        buffer.putInt(16) // Subchunk1Size for PCM
        buffer.putShort(1.toShort()) // AudioFormat = 1 (PCM)
        buffer.putShort(CHANNELS.toShort())
        buffer.putInt(SAMPLE_RATE)
        buffer.putInt(SAMPLE_RATE * CHANNELS * (BITS_PER_SAMPLE / 8)) // ByteRate
        buffer.putShort((CHANNELS * (BITS_PER_SAMPLE / 8)).toShort()) // BlockAlign
        buffer.putShort(BITS_PER_SAMPLE.toShort())

        // data subchunk
        buffer.put("data".toByteArray(Charsets.US_ASCII))
        buffer.putInt(dataSize)

        for (sample in pcmSamples) {
            buffer.putShort(sample)
        }

        return buffer.array()
    }

    fun renderStereoPcm(
        manifest: ProjectManifest,
        ticksPerQuarterNote: Int = DEFAULT_PPQ
    ): ShortArray {
        val activeTracks = selectActiveTracks(manifest.tracks)
        val bpm = manifest.bpm.coerceIn(20.0, 300.0)
        val secondsPerTick = 60.0 / (bpm * ticksPerQuarterNote)

        val maxEndTick = activeTracks
            .flatMap { extractNotes(it) }
            .maxOfOrNull { it.startTick + it.durationTicks }
            ?: 0L

        // Render at least 0.5s tail for release, or 1s if empty
        val totalSeconds = max(1.0, maxEndTick * secondsPerTick + 0.5)
        val totalFrames = (totalSeconds * SAMPLE_RATE).toInt()
        val mixLeft = DoubleArray(totalFrames)
        val mixRight = DoubleArray(totalFrames)

        for (track in activeTracks) {
            val notes = extractNotes(track)
            if (notes.isEmpty()) continue

            val gain = track.gain.coerceIn(0f, 2f).toDouble()
            val pan = track.pan.coerceIn(-1f, 1f).toDouble()
            // Constant-power pan law
            val angle = (pan + 1.0) * (PI / 4.0)
            val leftGain = gain * cos(angle)
            val rightGain = gain * sin(angle)

            for (note in notes) {
                synthesizeNoteIntoMix(
                    note = note,
                    trackType = track.type,
                    secondsPerTick = secondsPerTick,
                    leftGain = leftGain,
                    rightGain = rightGain,
                    mixLeft = mixLeft,
                    mixRight = mixRight
                )
            }
        }

        val output = ShortArray(totalFrames * CHANNELS)
        for (i in 0 until totalFrames) {
            val l = softClip(mixLeft[i])
            val r = softClip(mixRight[i])
            output[i * 2] = (l * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            output[i * 2 + 1] = (r * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return output
    }

    internal fun selectActiveTracks(tracks: List<Track>): List<Track> {
        val hasSolo = tracks.any { it.solo }
        return tracks.filter { track ->
            !track.mute && (!hasSolo || track.solo)
        }
    }

    internal fun extractNotes(track: Track): List<MidiNote> {
        return when (track.type) {
            TrackType.MIDI -> track.midiNotes
            TrackType.VOCAL -> track.vocalNotes.map { it.midiNote }
            TrackType.AUDIO -> track.midiNotes
        }
    }

    internal fun midiPitchToFrequency(pitch: Int): Double {
        return 440.0 * 2.0.pow((pitch - 69) / 12.0)
    }

    private fun synthesizeNoteIntoMix(
        note: MidiNote,
        trackType: TrackType,
        secondsPerTick: Double,
        leftGain: Double,
        rightGain: Double,
        mixLeft: DoubleArray,
        mixRight: DoubleArray
    ) {
        val startFrame = (note.startTick * secondsPerTick * SAMPLE_RATE).toInt().coerceAtLeast(0)
        val durationSec = note.durationTicks * secondsPerTick
        val releaseSec = 0.08
        val totalNoteFrames = ((durationSec + releaseSec) * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val endFrame = min(mixLeft.size, startFrame + totalNoteFrames)
        if (startFrame >= endFrame) return

        val velocityAmp = (note.velocity / 127.0) * 0.25
        val freq = midiPitchToFrequency(note.pitch)
        val isDrum = note.channel == 9

        for (frame in startFrame until endFrame) {
            val t = (frame - startFrame).toDouble() / SAMPLE_RATE
            val env = computeEnvelope(t, durationSec, releaseSec)
            val sample = if (isDrum) {
                synthesizeDrumSample(note.pitch, t)
            } else {
                synthesizeTonalSample(freq, t, trackType)
            }
            val value = sample * env * velocityAmp
            mixLeft[frame] += value * leftGain
            mixRight[frame] += value * rightGain
        }
    }

    private fun computeEnvelope(t: Double, durationSec: Double, releaseSec: Double): Double {
        val attack = 0.008
        val decay = 0.05
        val sustain = 0.75
        return when {
            t < attack -> t / attack
            t < attack + decay -> 1.0 - (1.0 - sustain) * ((t - attack) / decay)
            t < durationSec -> sustain
            else -> {
                val relT = (t - durationSec) / releaseSec
                (sustain * (1.0 - relT)).coerceAtLeast(0.0)
            }
        }
    }

    private fun synthesizeTonalSample(freq: Double, t: Double, trackType: TrackType): Double {
        val phase = 2.0 * PI * freq * t
        return when (trackType) {
            TrackType.VOCAL -> {
                // Warm formant-like harmonic blend
                0.65 * sin(phase) + 0.25 * sin(2.0 * phase) + 0.10 * sin(3.0 * phase)
            }
            else -> {
                // Balanced synth tone
                0.70 * sin(phase) + 0.20 * sin(2.0 * phase) + 0.10 * sin(3.0 * phase)
            }
        }
    }

    private fun synthesizeDrumSample(pitch: Int, t: Double): Double {
        // Deterministic drum synthesis: kick-like pitch drop for low pitches, hi-hat/snare-like for higher
        return if (pitch < 40) {
            val kickFreq = 120.0 * kotlin.math.exp(-t * 25.0) + 45.0
            sin(2.0 * PI * kickFreq * t) * kotlin.math.exp(-t * 12.0)
        } else {
            // Deterministic pseudo-noise via inharmonic sines
            val n = sin(2.0 * PI * 317.0 * t) * sin(2.0 * PI * 743.0 * t) * sin(2.0 * PI * 1489.0 * t)
            n * kotlin.math.exp(-t * 30.0)
        }
    }

    private fun softClip(x: Double): Double {
        return when {
            x > 1.0 -> 1.0 - (1.0 / (x + 1.0))
            x < -1.0 -> -1.0 + (1.0 / (-x + 1.0))
            else -> x
        }.let { it / sqrt(1.0 + it * it * 0.1) }.coerceIn(-1.0, 1.0)
    }
}
