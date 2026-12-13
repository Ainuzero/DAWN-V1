package com.dawn.studio.core.audio

import com.dawn.studio.model.MidiNote
import com.dawn.studio.model.ProjectManifest
import com.dawn.studio.model.Track
import com.dawn.studio.model.TrackType
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class WavExporterTest {

    private fun sampleManifest(mute: Boolean = false, solo: Boolean = false): ProjectManifest {
        return ProjectManifest(
            projectId = "test-proj",
            title = "Test Song",
            bpm = 120.0,
            tracks = listOf(
                Track(
                    id = "t1",
                    name = "Lead",
                    type = TrackType.MIDI,
                    mute = mute,
                    solo = solo,
                    gain = 1.0f,
                    pan = 0.0f,
                    midiNotes = listOf(
                        MidiNote(
                            noteId = "n1",
                            pitch = 60,
                            startTick = 0L,
                            durationTicks = 480L,
                            velocity = 100
                        )
                    )
                )
            )
        )
    }

    @Test
    fun `renderToWavBytes writes valid 16-bit 44100Hz stereo WAV header and non-empty PCM`() {
        val wav = WavExporter.renderToWavBytes(sampleManifest())
        assertTrue("WAV output must be larger than 44-byte header", wav.size > 44)

        val buf = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN)
        val riff = ByteArray(4).also { buf.get(it) }
        assertEquals("RIFF", String(riff, Charsets.US_ASCII))

        val chunkSize = buf.int
        assertEquals(wav.size - 8, chunkSize)

        val wave = ByteArray(4).also { buf.get(it) }
        assertEquals("WAVE", String(wave, Charsets.US_ASCII))

        val fmt = ByteArray(4).also { buf.get(it) }
        assertEquals("fmt ", String(fmt, Charsets.US_ASCII))

        val subchunk1Size = buf.int
        assertEquals(16, subchunk1Size)
        assertEquals(1.toShort(), buf.short) // PCM
        assertEquals(2.toShort(), buf.short) // Stereo
        assertEquals(44100, buf.int) // Sample rate
        assertEquals(176400, buf.int) // Byte rate
        assertEquals(4.toShort(), buf.short) // Block align
        assertEquals(16.toShort(), buf.short) // Bits per sample

        val data = ByteArray(4).also { buf.get(it) }
        assertEquals("data", String(data, Charsets.US_ASCII))

        val dataSize = buf.int
        assertEquals(wav.size - 44, dataSize)

        // Verify non-zero PCM samples exist
        var hasNonZeroSample = false
        while (buf.hasRemaining()) {
            if (buf.short != 0.toShort()) {
                hasNonZeroSample = true
                break
            }
        }
        assertTrue("Rendered PCM should contain non-zero audio samples", hasNonZeroSample)
    }

    @Test
    fun `renderToWavBytes is deterministic`() {
        val manifest = sampleManifest()
        val first = WavExporter.renderToWavBytes(manifest)
        val second = WavExporter.renderToWavBytes(manifest)
        assertArrayEquals(first, second)
    }

    @Test
    fun `muted track produces silence`() {
        val pcm = WavExporter.renderStereoPcm(sampleManifest(mute = true))
        assertTrue(pcm.all { it == 0.toShort() })
    }
}
