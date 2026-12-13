package com.dawn.studio.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DawnModelsTest {
    @Test
    fun midiNote_validRange_succeeds() {
        val note = MidiNote(
            noteId = "n1",
            pitch = 60,
            startTick = 0L,
            durationTicks = 480L,
            velocity = 100
        )
        assertEquals(60, note.pitch)
        assertEquals(480L, note.durationTicks)
    }

    @Test(expected = IllegalArgumentException::class)
    fun midiNote_invalidPitch_throws() {
        MidiNote(
            noteId = "n2",
            pitch = 128,
            startTick = 0L,
            durationTicks = 480L,
            velocity = 100
        )
    }
}
