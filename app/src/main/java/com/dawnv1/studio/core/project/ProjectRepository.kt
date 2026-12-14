package com.dawnv1.studio.core.project

import com.dawnv1.studio.core.model.MidiValidator
import com.dawnv1.studio.core.model.ProjectManifest
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Penyimpanan proyek privat aplikasi: satu file JSON per proyek di folder aplikasi.
 * Aset audio/model besar tidak diembeder; hanya referensi di manifest.
 */
class ProjectRepository(private val rootDir: File) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun projectsDir(): File = File(rootDir, "dawn/projects").apply { mkdirs() }

    fun save(project: ProjectManifest): Result<File> = runCatching {
        val result = MidiValidator.validateProject(project)
        if (result.hasError) {
            throw IllegalArgumentException("Proyek tidak valid: ${result.errors.joinToString("; ") { it.message }}")
        }
        val dir = projectsDir()
        val file = File(dir, "${project.projectId}.json")
        file.writeText(json.encodeToString(ProjectManifest.serializer(), project))
        file
    }

    fun load(file: File): ProjectManifest =
        json.decodeFromString(ProjectManifest.serializer(), file.readText())

    fun list(): List<ProjectManifest> {
        val files = projectsDir().listFiles { f -> f.extension == "json" } ?: return emptyList()
        return files.mapNotNull { runCatching { load(it) }.getOrNull() }
            .sortedByDescending { it.updatedAt }
    }
}
