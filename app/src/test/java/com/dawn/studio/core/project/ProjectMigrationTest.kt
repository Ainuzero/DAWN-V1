package com.dawn.studio.core.project

import com.dawn.studio.model.ProjectManifest
import com.dawn.studio.model.Track
import com.dawn.studio.model.TrackType
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ProjectMigrationTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun atomicSave_createsTargetFileAndNoTempRemains() {
        val target = File(tempFolder.root, "atomic_proj.json")
        val manifest = ProjectManifest(
            projectId = "p_atomic",
            title = "Atomic Test",
            tracks = listOf(Track("t1", "Track 1", TrackType.MIDI))
        )

        ProjectMigration.atomicSaveProject(manifest, target)

        assertTrue(target.exists())
        val temp = File(tempFolder.root, "atomic_proj.json.tmp")
        assertFalse(temp.exists()) // Temp should be cleaned up
    }

    @Test
    fun migrate_schemaV1toV2_addsRenderSettingsAndMarkers() {
        val v1Json = JSONObject()
        v1Json.put("schemaVersion", 1)
        v1Json.put("projectId", "p_v1")
        v1Json.put("title", "Legacy V1 Project")

        val migrated = ProjectMigration.migrate(v1Json, fromVersion = 1, toVersion = 2)

        assertEquals(2, migrated.getInt("schemaVersion"))
        assertTrue(migrated.has("renderSettings"))
        val render = migrated.getJSONObject("renderSettings")
        assertEquals(44100, render.getInt("sampleRate"))
        assertTrue(migrated.has("markers"))
    }
}
