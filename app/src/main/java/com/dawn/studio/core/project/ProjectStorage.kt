package com.dawn.studio.core.project

import com.dawn.studio.model.MidiNote
import com.dawn.studio.model.ProjectManifest
import com.dawn.studio.model.Track
import com.dawn.studio.model.TrackType
import com.dawn.studio.model.VocalNote
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Offline-first local JSON storage for [ProjectManifest] and its tracks/notes
 * using Android's built-in `org.json` APIs.
 */
object ProjectStorage {

    fun saveProject(manifest: ProjectManifest, file: File) {
        file.parentFile?.mkdirs()
        val json = toJson(manifest).toString(2)
        file.writeText(json, Charsets.UTF_8)
    }

    fun loadProject(file: File): ProjectManifest {
        require(file.exists()) { "Project file does not exist: ${file.absolutePath}" }
        val json = file.readText(Charsets.UTF_8)
        return fromJson(JSONObject(json))
    }

    fun listProjects(directory: File): List<ProjectManifest> {
        if (!directory.exists() || !directory.isDirectory) return emptyList()
        return directory.listFiles { f -> f.isFile && f.extension.equals("json", ignoreCase = true) }
            ?.mapNotNull { file ->
                runCatching { loadProject(file) }.getOrNull()
            }
            ?: emptyList()
    }

    fun toJson(manifest: ProjectManifest): JSONObject {
        val tracksArray = JSONArray()
        manifest.tracks.forEach { tracksArray.put(trackToJson(it)) }

        return JSONObject().apply {
            put("schemaVersion", manifest.schemaVersion)
            put("projectId", manifest.projectId)
            put("title", manifest.title)
            put("bpm", manifest.bpm)
            put("timeSignatureNumerator", manifest.timeSignatureNumerator)
            put("timeSignatureDenominator", manifest.timeSignatureDenominator)
            put("keySignature", manifest.keySignature)
            put("tracks", tracksArray)
        }
    }

    fun fromJson(obj: JSONObject): ProjectManifest {
        val tracksArray = obj.optJSONArray("tracks") ?: JSONArray()
        val tracks = buildList {
            for (i in 0 until tracksArray.length()) {
                add(trackFromJson(tracksArray.getJSONObject(i)))
            }
        }
        return ProjectManifest(
            schemaVersion = obj.optInt("schemaVersion", 1),
            projectId = obj.getString("projectId"),
            title = obj.getString("title"),
            bpm = obj.optDouble("bpm", 120.0),
            timeSignatureNumerator = obj.optInt("timeSignatureNumerator", 4),
            timeSignatureDenominator = obj.optInt("timeSignatureDenominator", 4),
            keySignature = obj.optString("keySignature", "C"),
            tracks = tracks
        )
    }

    fun trackToJson(track: Track): JSONObject {
        val midiArray = JSONArray()
        track.midiNotes.forEach { midiArray.put(midiNoteToJson(it)) }

        val vocalArray = JSONArray()
        track.vocalNotes.forEach { vocalArray.put(vocalNoteToJson(it)) }

        return JSONObject().apply {
            put("id", track.id)
            put("name", track.name)
            put("type", track.type.name)
            put("mute", track.mute)
            put("solo", track.solo)
            put("gain", track.gain.toDouble())
            put("pan", track.pan.toDouble())
            putOpt("instrumentOrSingerRef", track.instrumentOrSingerRef)
            put("midiNotes", midiArray)
            put("vocalNotes", vocalArray)
        }
    }

    fun trackFromJson(obj: JSONObject): Track {
        val midiArray = obj.optJSONArray("midiNotes") ?: JSONArray()
        val midiNotes = buildList {
            for (i in 0 until midiArray.length()) {
                add(midiNoteFromJson(midiArray.getJSONObject(i)))
            }
        }

        val vocalArray = obj.optJSONArray("vocalNotes") ?: JSONArray()
        val vocalNotes = buildList {
            for (i in 0 until vocalArray.length()) {
                add(vocalNoteFromJson(vocalArray.getJSONObject(i)))
            }
        }

        return Track(
            id = obj.getString("id"),
            name = obj.getString("name"),
            type = TrackType.valueOf(obj.getString("type")),
            mute = obj.optBoolean("mute", false),
            solo = obj.optBoolean("solo", false),
            gain = obj.optDouble("gain", 1.0).toFloat(),
            pan = obj.optDouble("pan", 0.0).toFloat(),
            instrumentOrSingerRef = obj.optNullableString("instrumentOrSingerRef"),
            midiNotes = midiNotes,
            vocalNotes = vocalNotes
        )
    }

    fun midiNoteToJson(note: MidiNote): JSONObject {
        return JSONObject().apply {
            put("noteId", note.noteId)
            put("pitch", note.pitch)
            put("startTick", note.startTick)
            put("durationTicks", note.durationTicks)
            put("velocity", note.velocity)
            put("channel", note.channel)
            putOpt("articulation", note.articulation)
        }
    }

    fun midiNoteFromJson(obj: JSONObject): MidiNote {
        return MidiNote(
            noteId = obj.getString("noteId"),
            pitch = obj.getInt("pitch"),
            startTick = obj.getLong("startTick"),
            durationTicks = obj.getLong("durationTicks"),
            velocity = obj.getInt("velocity"),
            channel = obj.optInt("channel", 0),
            articulation = obj.optNullableString("articulation")
        )
    }

    fun vocalNoteToJson(note: VocalNote): JSONObject {
        val phonemes = JSONArray()
        note.phonemeSequence.forEach { phonemes.put(it) }

        return JSONObject().apply {
            put("midiNote", midiNoteToJson(note.midiNote))
            put("lyricSyllable", note.lyricSyllable)
            put("phonemeSequence", phonemes)
            putOpt("singerReference", note.singerReference)
        }
    }

    fun vocalNoteFromJson(obj: JSONObject): VocalNote {
        val phonemesArray = obj.optJSONArray("phonemeSequence") ?: JSONArray()
        val phonemes = buildList {
            for (i in 0 until phonemesArray.length()) {
                add(phonemesArray.getString(i))
            }
        }

        return VocalNote(
            midiNote = midiNoteFromJson(obj.getJSONObject("midiNote")),
            lyricSyllable = obj.getString("lyricSyllable"),
            phonemeSequence = phonemes,
            singerReference = obj.optNullableString("singerReference")
        )
    }

    private fun JSONObject.optNullableString(key: String): String? {
        return if (isNull(key)) null else optString(key, null)
    }
}
