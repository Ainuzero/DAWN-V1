package com.dawnv1.studio.core.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalPlanGeneratorTest {

    @Test
    fun deterministicForSameInputs() {
        val a = LocalPlanGenerator.generate("demo", bpm = 100)
        val b = LocalPlanGenerator.generate("demo", bpm = 100)
        assertEquals(a, b)
    }

    @Test
    fun planHasFourSectionsAndThreeTracks() {
        val plan = LocalPlanGenerator.generate("demo", bpm = 100)
        assertEquals(4, plan.sections.size)
        assertEquals(3, plan.tracks.size)
        assertEquals(100, plan.bpm)
        assertTrue(plan.styleTags.isNotEmpty())
        assertEquals("local-deterministic", plan.provenance.source)
    }

    @Test
    fun totalNoteCountIsPositive() {
        val plan = LocalPlanGenerator.generate("demo", bpm = 100)
        val total = plan.tracks.sumOf { it.notes.size }
        assertTrue(total > 20)
    }
}
