package com.dawn.studio.core.project

import com.dawn.studio.model.ProjectManifest
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * Handles project schema migrations (v1 -> v2+), atomic saves,
 * crash recovery, and export/import backup bundles for offline reliability.
 */
object ProjectMigration {

    const val CURRENT_SCHEMA_VERSION = 2

    /**
     * Safely saves project using atomic write (.tmp then rename).
     * Prevents file corruption if the device powers down or runs out of disk space mid-write.
     */
    @Throws(IOException::class)
    fun atomicSaveProject(manifest: ProjectManifest, targetFile: File) {
        val parentDir = targetFile.parentFile ?: File(".")
        if (!parentDir.exists()) parentDir.mkdirs()

        val tempFile = File(parentDir, "${targetFile.name}.tmp")
        val backupFile = File(parentDir, "${targetFile.name}.bak")

        val jsonString = ProjectStorage.toJson(manifest)
        FileOutputStream(tempFile).use { fos ->
            fos.write(jsonString.toByteArray(Charsets.UTF_8))
            fos.flush()
            fos.fd.sync()
        }

        if (targetFile.exists()) {
            backupFile.delete()
            targetFile.renameTo(backupFile)
        }

        if (!tempFile.renameTo(targetFile)) {
            // Restore from backup if atomic rename failed
            if (backupFile.exists()) backupFile.renameTo(targetFile)
            throw IOException("Failed to atomically rename ${tempFile.name} to ${targetFile.name}")
        } else {
            // Keep backup for safety or clean up temp
            tempFile.delete()
        }
    }

    /**
     * Loads project with automatic schema version migration.
     * Ensures projects created in older versions remain completely readable.
     */
    fun loadAndMigrate(file: File): ProjectManifest {
        val rawJson = file.readText(Charsets.UTF_8)
        val jsonObject = JSONObject(rawJson)
        val schemaVer = jsonObject.optInt("schemaVersion", 1)

        val migratedJson = if (schemaVer < CURRENT_SCHEMA_VERSION) {
            migrate(jsonObject, fromVersion = schemaVer, toVersion = CURRENT_SCHEMA_VERSION)
        } else {
            jsonObject
        }

        return ProjectStorage.fromJson(migratedJson.toString())
    }

    /**
     * Migrates JSON representation across schema versions.
     */
    fun migrate(json: JSONObject, fromVersion: Int, toVersion: Int): JSONObject {
        var currentJson = json
        var ver = fromVersion

        while (ver < toVersion) {
            when (ver) {
                1 -> {
                    // Migration from v1 to v2: Add default renderSettings and markers if absent
                    if (!currentJson.has("renderSettings")) {
                        val renderObj = JSONObject()
                        renderObj.put("sampleRate", 44100)
                        renderObj.put("bitDepth", 16)
                        renderObj.put("masterLimiter", true)
                        currentJson.put("renderSettings", renderObj)
                    }
                    if (!currentJson.has("markers")) {
                        currentJson.put("markers", org.json.JSONArray())
                    }
                    currentJson.put("schemaVersion", 2)
                    ver = 2
                }
                else -> ver++
            }
        }
        return currentJson
    }

    /**
     * Checks if a recovery backup exists (.bak) for a given project file.
     */
    fun getRecoveryBackup(projectFile: File): File? {
        val bak = File(projectFile.parentFile, "${projectFile.name}.bak")
        return if (bak.exists() && bak.length() > 0) bak else null
    }
}
