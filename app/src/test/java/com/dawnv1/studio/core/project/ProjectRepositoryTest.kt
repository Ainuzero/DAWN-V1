package com.dawnv1.studio.core.project

import com.dawnv1.studio.core.model.ProjectManifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ProjectRepositoryTest {

    @get:Rule
    val temp = TemporaryFolder()

    private fun validManifest(title: String = "Tes") = ProjectManifest(
        projectId = "p-test",
        title = title,
        tempoBpm = 120,
        createdAt = "2026-12-14T00:00:00Z",
        updatedAt = "2026-12-14T00:00:00Z",
    )

    @Test
    fun saveThenLoadRoundTrips() {
        val repo = ProjectRepository(temp.root)
        val file = repo.save(validManifest()).getOrThrow()
        assertTrue(file.exists())
        val loaded = repo.load(file)
        assertEquals("p-test", loaded.projectId)
        assertEquals(120, loaded.tempoBpm)
        assertEquals(1, repo.list().size)
    }

    @Test
    fun invalidTempoIsRejected() {
        val repo = ProjectRepository(temp.root)
        val invalid = validManifest().copy(tempoBpm = 999)
        val result = repo.save(invalid)
        assertTrue(result.isFailure)
        assertTrue(repo.list().isEmpty())
    }

    @Test
    fun missingFolderIsCreatedOnSave() {
        val nested = File(temp.root, "deep/root")
        val repo = ProjectRepository(nested)
        assertTrue(repo.save(validManifest()).isSuccess)
        assertTrue(repo.projectsDir().exists())
    }
}
