package com.dawn.studio.ai

import com.dawn.studio.model.TrackType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiMusicDirectorTest {

    @Test
    fun `generateFallbackPlan produces 4 editable MIDI tracks`() {
        val plan = AiMusicDirector.generateFallbackPlan(
            bpm = 128.0,
            key = "Am",
            mood = "energetic",
            bars = 4
        )

        assertEquals(PlanSource.OFFLINE_FALLBACK, plan.source)
        assertEquals(128.0, plan.bpm, 0.001)
        assertEquals("Am", plan.key)
        assertEquals("energetic", plan.mood)
        assertEquals(4, plan.bars)
        assertEquals(4, plan.tracks.size)
        assertEquals(listOf("Chords", "Bass", "Melody", "Drums"), plan.tracks.map { it.name })

        plan.tracks.forEach { track ->
            assertEquals(TrackType.MIDI, track.type)
            assertTrue("Track ${track.name} should have notes", track.midiNotes.isNotEmpty())
            track.midiNotes.forEach { note ->
                assertTrue(note.pitch in 0..127)
                assertTrue(note.velocity in 0..127)
                assertTrue(note.durationTicks > 0L)
                assertTrue(note.startTick >= 0L)
            }
        }

        val drumTrack = plan.tracks.first { it.name == "Drums" }
        assertTrue(drumTrack.midiNotes.all { it.channel == 9 })
    }

    @Test
    fun `generateFallbackPlan is deterministic for identical parameters`() {
        val first = AiMusicDirector.generateFallbackPlan(110.0, "C", "chill", bars = 4)
        val second = AiMusicDirector.generateFallbackPlan(110.0, "C", "chill", bars = 4)

        assertEquals(first, second)
    }

    @Test
    fun `generateFallbackPlan varies output by mood and key`() {
        val energetic = AiMusicDirector.generateFallbackPlan(120.0, "C", "energetic", bars = 2)
        val melancholic = AiMusicDirector.generateFallbackPlan(120.0, "Am", "melancholic", bars = 2)

        assertNotEquals(energetic.tracks, melancholic.tracks)
        assertNotEquals(energetic.chordProgression, melancholic.chordProgression)
    }

    @Test
    fun `validatePlanJson accepts valid minimal JSON and compiles tracks`() {
        val json = """
            {
              "bpm": 95,
              "key": "F#m",
              "mood": "chill",
              "bars": 4,
              "chordProgression": ["F#m7", "Dmaj7", "Bm7", "C#7"]
            }
        """.trimIndent()

        val result = AiMusicDirector.validatePlanJson(json)
        assertTrue(result is ValidationResult.Valid)
        val plan = (result as ValidationResult.Valid).plan
        assertEquals(PlanSource.AI_JSON, plan.source)
        assertEquals(95.0, plan.bpm, 0.001)
        assertEquals("F#m", plan.key)
        assertEquals(4, plan.tracks.size)
        assertEquals(listOf("F#m7", "Dmaj7", "Bm7", "C#7"), plan.chordProgression)
    }

    @Test
    fun `validatePlanJson accepts explicit tracks and notes`() {
        val json = """
            {
              "bpm": 120,
              "key": "C",
              "mood": "uplifting",
              "tracks": [
                {
                  "name": "Chords",
                  "channel": 0,
                  "notes": [
                    {"pitch": 60, "startTick": 0, "durationTicks": 480, "velocity": 90}
                  ]
                }
              ]
            }
        """.trimIndent()

        val result = AiMusicDirector.validatePlanJson(json)
        assertTrue(result is ValidationResult.Valid)
        val plan = (result as ValidationResult.Valid).plan
        assertEquals(1, plan.tracks.size)
        assertEquals(60, plan.tracks[0].midiNotes[0].pitch)
    }

    @Test
    fun `validatePlanJson rejects invalid fields and malformed JSON`() {
        val malformed = AiMusicDirector.validatePlanJson("{bad json")
        assertTrue(malformed is ValidationResult.Invalid)

        val invalidFields = AiMusicDirector.validatePlanJson(
            """
            {
              "bpm": 999,
              "key": "",
              "mood": "chill",
              "tracks": [
                {
                  "name": "Lead",
                  "notes": [
                    {"pitch": 200, "startTick": -1, "durationTicks": 0}
                  ]
                }
              ]
            }
            """.trimIndent()
        )
        assertTrue(invalidFields is ValidationResult.Invalid)
        val errors = (invalidFields as ValidationResult.Invalid).errors
        assertTrue(errors.any { it.contains("bpm") })
        assertTrue(errors.any { it.contains("key") })
        assertTrue(errors.any { it.contains("pitch") })
    }

    @Test
    fun `compileFromJsonOrFallback falls back cleanly on invalid JSON`() {
        val plan = AiMusicDirector.compileFromJsonOrFallback(
            json = "not-json",
            fallbackBpm = 100.0,
            fallbackKey = "Dm",
            fallbackMood = "dark",
            bars = 2
        )

        assertEquals(PlanSource.OFFLINE_FALLBACK, plan.source)
        assertEquals(100.0, plan.bpm, 0.001)
        assertEquals("Dm", plan.key)
        assertEquals(4, plan.tracks.size)
    }

    @Test
    fun `toProjectManifest maps AiMusicPlan to ProjectManifest`() {
        val plan = AiMusicDirector.generateFallbackPlan(124.0, "G", "uplifting", bars = 2)
        val manifest = plan.toProjectManifest(projectId = "proj-1", title = "Sunrise")

        assertEquals("proj-1", manifest.projectId)
        assertEquals("Sunrise", manifest.title)
        assertEquals(124.0, manifest.bpm, 0.001)
        assertEquals("G", manifest.keySignature)
        assertEquals(4, manifest.tracks.size)
    }
}
