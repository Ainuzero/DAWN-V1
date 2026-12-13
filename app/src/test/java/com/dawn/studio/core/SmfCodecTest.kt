package com.dawn.studio.core

import com.dawn.studio.core.midi.SmfCodec
import com.dawn.studio.model.MidiNote
import com.dawn.studio.model.Track
import com.dawn.studio.model.TrackType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmfCodecTest {

    @Test
    fun `encode and decode round-trips tracks and midi notes`() {
        val pianoTrack = Track(
            id = "track-1",
            name = "Piano",
            type = TrackType.MIDI,
            midiNotes = listOf(
                MidiNote(
                    noteId = "n1",
                    pitch = 60,
                    startTick = 0L,
                    durationTicks = 480L,
                    velocity = 100,
                    channel = 0
                ),
                MidiNote(
                    noteId = "n2",
                    pitch = 64,
                    startTick = 480L,
                    durationTicks = 960L,
                    velocity = 90,
                    channel = 0
                )
            )
        )

        val bassTrack = Track(
            id = "track-2",
            name = "Bass",
            type = TrackType.MIDI,
            midiNotes = listOf(
                MidiNote(
                    noteId = "n3",
                    pitch = 36,
                    startTick = 0L,
                    durationTicks = 1920L,
                    velocity = 110,
                    channel = 1
                )
            )
        )

        val smfBytes = SmfCodec.encode(listOf(pianoTrack, bassTrack), bpm = 128.0)
        assertTrue(smfBytes.size > 14)
        assertEquals("MThd", String(smfBytes, 0, 4, Charsets.US_ASCII))

        val decoded = SmfCodec.decode(smfBytes)
        assertEquals(2, decoded.size)

        assertEquals("Piano", decoded[0].name)
        assertEquals(2, decoded[0].midiNotes.size)
        assertEquals(60, decoded[0].midiNotes[0].pitch)
        assertEquals(0L, decoded[0].midiNotes[0].startTick)
        assertEquals(480L, decoded[0].midiNotes[0].durationTicks)
        assertEquals(100, decoded[0].midiNotes[0].velocity)

        assertEquals(64, decoded[0].midiNotes[1].pitch)
        assertEquals(480L, decoded[0].midiNotes[1].startTick)
        assertEquals(960L, decoded[0].midiNotes[1].durationTicks)

        assertEquals("Bass", decoded[1].name)
        assertEquals(1, decoded[1].midiNotes.size)
        assertEquals(36, decoded[1].midiNotes[0].pitch)
        assertEquals(1920L, decoded[1].midiNotes[0].durationTicks)
        assertEquals(1, decoded[1].midiNotes[0].channel)
    }
}
