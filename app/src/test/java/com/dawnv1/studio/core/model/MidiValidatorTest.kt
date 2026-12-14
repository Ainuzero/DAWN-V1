package com.dawnv1.studio.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MidiValidatorTest {

    private fun note(
        pitch: Int = 60,
        velocity: Int = 96,
        duration: Long = 480,
        start: Long = 0,
        channel: Int = 0,
    ) = MidiNote("n1", pitch, start, duration, velocity, channel)

    @Test
    fun validNoteProducesNoErrors() {
        val result = MidiValidator.validateNotes(listOf(note()))
        assertFalse(result.hasError)
    }

    @Test
    fun rejectsOutOfRangePitchVelocityAndDuration() {
        val issues = mutableListOf<MidiValidator.Issue>()
        MidiValidator.validateNote(note(pitch = 128), issues)
        MidiValidator.validateNote(note(velocity = 0), issues)
        MidiValidator.validateNote(note(duration = 0), issues)
        MidiValidator.validateNote(note(start = -1), issues)
        MidiValidator.validateNote(note(channel = 16), issues)
        assertEquals(5, issues.count { it.severity == MidiValidator.SEVERITY_ERROR })
    }

    @Test
    fun overlapOnSameChannelIsWarningNotError() {
        val a = note(start = 0, duration = 480)
        val b = note(start = 240, duration = 480)
        val result = MidiValidator.validateNotes(listOf(a, b))
        assertFalse(result.hasError)
        assertTrue(result.warnings.any { it.message.contains("Overlap") })
    }

    @Test
    fun projectRejectsImpossibleTempo() {
        val project = ProjectManifest(
            projectId = "p1",
            title = "t",
            tempoBpm = 500,
            createdAt = "now",
            updatedAt = "now",
        )
        val result = MidiValidator.validateProject(project)
        assertTrue(result.hasError)
        assertTrue(result.errors.any { it.message.contains("tempoBpm") })
    }
}
