package com.dawnv1.studio.core.midi

import com.dawnv1.studio.core.model.MidiNote
import com.dawnv1.studio.core.plan.PlanCompiler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SmfWriterTest {

    private fun sampleTrack() = PlanCompiler.CompiledTrack(
        role = "lead",
        program = 0,
        channel = 0,
        notes = listOf(
            MidiNote("n1", 60, 0, 480, 96, 0),
            MidiNote("n2", 64, 480, 480, 90, 0),
        ),
    )

    @Test
    fun headerIsTypeOneWith480Division() {
        val bytes = SmfWriter.render(listOf(sampleTrack()), bpm = 120)
        assertEquals("MThd", String(bytes.copyOfRange(0, 4), Charsets.US_ASCII))
        val format = (bytes[8].toInt() and 0xFF) * 256 + (bytes[9].toInt() and 0xFF)
        val division = (bytes[12].toInt() and 0xFF) * 256 + (bytes[13].toInt() and 0xFF)
        assertEquals(1, format)
        assertEquals(480, division)
    }

    @Test
    fun containsTwoTrackChunksAndTempoMeta() {
        val bytes = SmfWriter.render(listOf(sampleTrack()), bpm = 120)
        val chunks = String(bytes, Charsets.US_ASCII).split("MTrk").size - 1
        assertEquals(2, chunks) // meta track + one data track
        val body = bytes.toList()
        assertTrue(body.contains(0xFF.toByte()))
        assertTrue(body.contains(0x51.toByte())) // tempo meta type
    }

    @Test
    fun containsNoteOnAndNoteOffEvents() {
        val bytes = SmfWriter.render(listOf(sampleTrack()), bpm = 120).toList()
        assertTrue(bytes.any { it.toInt() and 0xF0 == 0x90 })
        assertTrue(bytes.any { it.toInt() and 0xF0 == 0x80 })
    }

    @Test
    fun outputIsDeterministic() {
        val first = SmfWriter.render(listOf(sampleTrack()), bpm = 120)
        val second = SmfWriter.render(listOf(sampleTrack()), bpm = 120)
        assertTrue(first.contentEquals(second))
    }
}
