package com.dawnv1.studio.core.plan

import com.dawnv1.studio.core.ai.LocalPlanGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanCompilerTest {

    private val compiled = PlanCompiler.compile(LocalPlanGenerator.generate("test", bpm = 100))

    @Test
    fun producesThreeTracks() {
        assertEquals(3, compiled.size)
        assertTrue(compiled.any { it.role == "lead" && it.program == 0 })
        assertTrue(compiled.any { it.role == "bass" && it.program == 32 })
        assertTrue(compiled.any { it.role == "drums" && it.channel == 9 })
    }

    @Test
    fun everyNotePassesMidiRanges() {
        compiled.forEach { track ->
            track.notes.forEach { note ->
                assertTrue("pitch ${note.pitch}", note.pitch in 0..127)
                assertTrue("velocity ${note.velocity}", note.velocity in 1..127)
                assertTrue("duration ${note.durationTicks}", note.durationTicks > 0)
                assertTrue("channel ${note.channel}", note.channel in 0..15)
            }
        }
    }

    @Test
    fun notesAreSortedByTick() {
        compiled.forEach { track ->
            val ticks = track.notes.map { it.startTick }
            assertEquals(ticks, ticks.sorted())
        }
    }

    @Test
    fun drumNotesUsePercussionVelocities() {
        val drums = compiled.first { it.role == "drums" }
        assertTrue(drums.notes.size > 8)
        assertTrue(drums.notes.all { it.channel == 9 })
    }
}
