package com.dawn.studio.core.audio

import com.dawn.studio.model.MidiNote
import com.dawn.studio.model.ProjectManifest
import com.dawn.studio.model.Track
import com.dawn.studio.model.TrackType
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class StemExporterTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun exportMasterWav_createsValidWavFile() {
        val project = ProjectManifest(
            projectId = "p_test",
            title = "Stem Test",
            tracks = listOf(
                Track(
                    id = "t1",
                    name = "Piano",
                    type = TrackType.MIDI,
                    midiNotes = listOf(MidiNote("n1", 60, 0, 480, 100))
                )
            )
        )

        val exporter = StemExporter()
        val targetFile = File(tempFolder.root, "master_test.wav")
        val result = exporter.exportMasterWav(project, targetFile)

        assertTrue(result.exists())
        assertTrue(result.length() > 44) // Contains RIFF header and PCM data
    }

    @Test
    fun exportStems_exportsEachTrackSeparately() {
        val project = ProjectManifest(
            projectId = "p_test_stems",
            title = "Multi Stems",
            tracks = listOf(
                Track(
                    id = "t1",
                    name = "Lead",
                    type = TrackType.MIDI,
                    midiNotes = listOf(MidiNote("n1", 64, 0, 480, 100))
                ),
                Track(
                    id = "t2",
                    name = "Bass",
                    type = TrackType.MIDI,
                    midiNotes = listOf(MidiNote("n2", 36, 0, 480, 100))
                )
            )
        )

        val exporter = StemExporter()
        val stemsDir = File(tempFolder.root, "stems")
        val results = exporter.exportStems(project, stemsDir)

        assertEquals(2, results.size)
        results.forEach { stem ->
            assertTrue(stem.file.exists())
            assertTrue(stem.file.length() > 44)
        }
    }

    @Test
    fun mixerEngine_panCalculation_balancedEnergy() {
        val mixer = MixerEngine()
        val center = mixer.calculatePanGains(0.0f)
        val left = mixer.calculatePanGains(-1.0f)
        val right = mixer.calculatePanGains(1.0f)

        // At center, both left and right should be equal (~0.707)
        assertEquals(center.first, center.second, 0.01f)
        // At hard left, left ~ 1.0, right ~ 0.0
        assertTrue(left.first > 0.99f && left.second < 0.01f)
        // At hard right, left ~ 0.0, right ~ 1.0
        assertTrue(right.second > 0.99f && right.first < 0.01f)
    }
}
