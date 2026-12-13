package com.dawn.studio.core.vocal

import com.dawn.studio.model.MidiNote
import com.dawn.studio.model.VocalNote

/**
 * Lightweight USTX (OpenUtau format) parser and serializer.
 * Supports interoperability with OpenUtau / OpenUtau Mobile projects.
 */
object UstxCodec {

    fun exportToUstx(
        projectTitle: String,
        bpm: Double,
        singer: String,
        vocalNotes: List<VocalNote>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("name: \"${projectTitle.replace("\"", "\\\"")}\"")
        sb.appendLine("bpm: $bpm")
        sb.appendLine("resolution: 480")
        sb.appendLine("singer: \"${singer.replace("\"", "\\\"")}\"")
        sb.appendLine("tracks:")
        sb.appendLine("  - track_name: \"Vocal Track\"")
        sb.appendLine("    singer: \"${singer.replace("\"", "\\\"")}\"")
        sb.appendLine("    phonemizer: \"default\"")
        sb.appendLine("notes:")

        for (vNote in vocalNotes) {
            val note = vNote.midiNote
            sb.appendLine("  - position: ${note.startTick}")
            sb.appendLine("    duration: ${note.durationTicks}")
            sb.appendLine("    tone: ${note.pitch}")
            sb.appendLine("    lyric: \"${vNote.lyricSyllable.replace("\"", "\\\"")}\"")
            if (vNote.phonemeSequence.isNotEmpty()) {
                val phonemesStr = vNote.phonemeSequence.joinToString(", ") { "\"$it\"" }
                sb.appendLine("    phonemes: [$phonemesStr]")
            }
        }
        return sb.toString()
    }

    fun parseUstx(content: String): List<VocalNote> {
        val notes = mutableListOf<VocalNote>()
        val lines = content.lines()
        var currentPosition: Long = 0
        var currentDuration: Long = 480
        var currentTone: Int = 60
        var currentLyric: String = "la"
        var currentPhonemes = mutableListOf<String>()
        var inNote = false

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.startsWith("- position:") || (inNote && line.startsWith("- "))) {
                if (inNote) {
                    val midiNote = MidiNote(
                        noteId = "ustx_${notes.size}",
                        pitch = currentTone.coerceIn(0, 127),
                        startTick = currentPosition,
                        durationTicks = currentDuration.coerceAtLeast(1),
                        velocity = 100
                    )
                    notes.add(
                        VocalNote(
                            midiNote = midiNote,
                            lyricSyllable = currentLyric,
                            phonemeSequence = currentPhonemes.toList()
                        )
                    )
                    currentPhonemes = mutableListOf()
                }
                inNote = true
                val posStr = line.substringAfter("position:").trim()
                currentPosition = posStr.toLongOrNull() ?: currentPosition
            } else if (inNote) {
                when {
                    line.startsWith("duration:") -> {
                        currentDuration = line.substringAfter("duration:").trim().toLongOrNull() ?: 480
                    }
                    line.startsWith("tone:") -> {
                        currentTone = line.substringAfter("tone:").trim().toIntOrNull() ?: 60
                    }
                    line.startsWith("lyric:") -> {
                        currentLyric = line.substringAfter("lyric:").trim().removeSurrounding("\"")
                    }
                    line.startsWith("phonemes:") -> {
                        val rawArray = line.substringAfter("phonemes:").trim()
                            .removePrefix("[").removeSuffix("]")
                        currentPhonemes.clear()
                        rawArray.split(",").map { it.trim().removeSurrounding("\"") }
                            .filter { it.isNotEmpty() }
                            .forEach { currentPhonemes.add(it) }
                    }
                }
            }
        }

        if (inNote) {
            val midiNote = MidiNote(
                noteId = "ustx_${notes.size}",
                pitch = currentTone.coerceIn(0, 127),
                startTick = currentPosition,
                durationTicks = currentDuration.coerceAtLeast(1),
                velocity = 100
            )
            notes.add(
                VocalNote(
                    midiNote = midiNote,
                    lyricSyllable = currentLyric,
                    phonemeSequence = currentPhonemes.toList()
                )
            )
        }
        return notes
    }
}
