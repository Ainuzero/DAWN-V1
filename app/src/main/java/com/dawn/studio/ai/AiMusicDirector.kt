package com.dawn.studio.ai

import com.dawn.studio.model.MidiNote
import com.dawn.studio.model.ProjectManifest
import com.dawn.studio.model.Track
import com.dawn.studio.model.TrackType

enum class PlanSource {
    AI_JSON,
    OFFLINE_FALLBACK
}

data class AiMusicPlan(
    val bpm: Double,
    val key: String,
    val mood: String,
    val bars: Int = 4,
    val timeSignatureNumerator: Int = 4,
    val timeSignatureDenominator: Int = 4,
    val chordProgression: List<String> = emptyList(),
    val tracks: List<Track> = emptyList(),
    val source: PlanSource = PlanSource.OFFLINE_FALLBACK
) {
    fun toProjectManifest(projectId: String, title: String): ProjectManifest =
        ProjectManifest(
            projectId = projectId,
            title = title,
            bpm = bpm,
            timeSignatureNumerator = timeSignatureNumerator,
            timeSignatureDenominator = timeSignatureDenominator,
            keySignature = key,
            tracks = tracks
        )
}

sealed class ValidationResult {
    data class Valid(val plan: AiMusicPlan) : ValidationResult()
    data class Invalid(val errors: List<String>) : ValidationResult()
}

object AiMusicDirector {

    const val DEFAULT_PPQ: Long = 480L
    const val MIN_BPM: Double = 40.0
    const val MAX_BPM: Double = 240.0
    const val MIN_BARS: Int = 1
    const val MAX_BARS: Int = 64

    private val NOTE_OFFSETS = mapOf(
        "C" to 0, "B#" to 0,
        "C#" to 1, "DB" to 1,
        "D" to 2,
        "D#" to 3, "EB" to 3,
        "E" to 4, "FB" to 4,
        "F" to 5, "E#" to 5,
        "F#" to 6, "GB" to 6,
        "G" to 7,
        "G#" to 8, "AB" to 8,
        "A" to 9,
        "A#" to 10, "BB" to 10,
        "B" to 11, "CB" to 11
    )

    private data class MoodProfile(
        val baseVelocity: Int,
        val chordIntervals: List<List<Int>>,
        val chordNames: List<String>,
        val scaleIntervals: List<Int>,
        val melodyPattern: List<Pair<Int, Long>>, // (scaleDegreeIndex, durationInEighths)
        val hatSubdivision: Int // 1 = quarter, 2 = eighth, 4 = sixteenth
    )

    /**
     * Validates an AI-generated JSON plan string.
     * Supports:
     * - bpm (number, 40..240)
     * - key (non-blank string, e.g. "C", "Am", "F#m")
     * - mood (non-blank string)
     * - bars (optional int, 1..64, default 4)
     * - chordProgression (optional array of strings)
     * - tracks (optional array of track objects with name & notes; if omitted, tracks are compiled deterministically)
     */
    fun validatePlanJson(json: String, ppq: Long = DEFAULT_PPQ): ValidationResult {
        if (json.isBlank()) {
            return ValidationResult.Invalid(listOf("JSON input is blank"))
        }

        val parsed = try {
            SimpleJsonParser(json).parseObject()
        } catch (e: IllegalArgumentException) {
            return ValidationResult.Invalid(listOf("Malformed JSON: ${e.message}"))
        }

        val errors = mutableListOf<String>()

        val bpmValue = (parsed["bpm"] as? Number)?.toDouble()
        if (bpmValue == null || bpmValue.isNaN() || bpmValue < MIN_BPM || bpmValue > MAX_BPM) {
            errors.add("bpm must be a number between $MIN_BPM and $MAX_BPM")
        }

        val keyValue = parsed["key"] as? String
        if (keyValue.isNullOrBlank()) {
            errors.add("key must be a non-empty string")
        }

        val moodValue = parsed["mood"] as? String
        if (moodValue.isNullOrBlank()) {
            errors.add("mood must be a non-empty string")
        }

        val barsRaw = parsed["bars"]
        val barsValue = when (barsRaw) {
            null -> 4
            is Number -> barsRaw.toInt()
            else -> {
                errors.add("bars must be an integer between $MIN_BARS and $MAX_BARS")
                4
            }
        }
        if (barsValue < MIN_BARS || barsValue > MAX_BARS) {
            errors.add("bars must be between $MIN_BARS and $MAX_BARS")
        }

        val chordProgression = when (val cp = parsed["chordProgression"]) {
            null -> emptyList()
            is List<*> -> cp.mapIndexedNotNull { idx, item ->
                if (item is String && item.isNotBlank()) item
                else {
                    errors.add("chordProgression[$idx] must be a non-empty string")
                    null
                }
            }
            else -> {
                errors.add("chordProgression must be an array of strings")
                emptyList()
            }
        }

        val parsedTracks = mutableListOf<Track>()
        val tracksRaw = parsed["tracks"]
        if (tracksRaw != null) {
            if (tracksRaw !is List<*>) {
                errors.add("tracks must be an array")
            } else {
                tracksRaw.forEachIndexed { tIdx, tItem ->
                    val tObj = tItem as? Map<*, *>
                    if (tObj == null) {
                        errors.add("tracks[$tIdx] must be an object")
                        return@forEachIndexed
                    }
                    val trackName = (tObj["name"] as? String)?.takeIf { it.isNotBlank() }
                    if (trackName == null) {
                        errors.add("tracks[$tIdx].name must be a non-empty string")
                        return@forEachIndexed
                    }
                    val channel = (tObj["channel"] as? Number)?.toInt() ?: tIdx.coerceIn(0, 15)
                    val notesRaw = tObj["notes"] as? List<*>
                    if (notesRaw == null) {
                        errors.add("tracks[$tIdx].notes must be an array")
                        return@forEachIndexed
                    }
                    val notes = mutableListOf<MidiNote>()
                    notesRaw.forEachIndexed { nIdx, nItem ->
                        val nObj = nItem as? Map<*, *>
                        if (nObj == null) {
                            errors.add("tracks[$tIdx].notes[$nIdx] must be an object")
                            return@forEachIndexed
                        }
                        val pitch = (nObj["pitch"] as? Number)?.toInt()
                        val startTick = (nObj["startTick"] as? Number)?.toLong()
                        val durationTicks = (nObj["durationTicks"] as? Number)?.toLong()
                        val velocity = (nObj["velocity"] as? Number)?.toInt() ?: 96
                        if (pitch == null || pitch !in 0..127) {
                            errors.add("tracks[$tIdx].notes[$nIdx].pitch must be 0..127")
                        }
                        if (startTick == null || startTick < 0L) {
                            errors.add("tracks[$tIdx].notes[$nIdx].startTick must be >= 0")
                        }
                        if (durationTicks == null || durationTicks <= 0L) {
                            errors.add("tracks[$tIdx].notes[$nIdx].durationTicks must be > 0")
                        }
                        if (velocity !in 0..127) {
                            errors.add("tracks[$tIdx].notes[$nIdx].velocity must be 0..127")
                        }
                        if (pitch != null && pitch in 0..127 &&
                            startTick != null && startTick >= 0L &&
                            durationTicks != null && durationTicks > 0L &&
                            velocity in 0..127
                        ) {
                            notes.add(
                                MidiNote(
                                    noteId = "${trackName.lowercase()}-$nIdx",
                                    pitch = pitch,
                                    startTick = startTick,
                                    durationTicks = durationTicks,
                                    velocity = velocity,
                                    channel = channel
                                )
                            )
                        }
                    }
                    parsedTracks.add(
                        Track(
                            id = "track-${trackName.lowercase()}",
                            name = trackName,
                            type = TrackType.MIDI,
                            instrumentOrSingerRef = trackName.lowercase(),
                            midiNotes = notes
                        )
                    )
                }
            }
        }

        if (errors.isNotEmpty()) {
            return ValidationResult.Invalid(errors)
        }

        val safeBpm = bpmValue!!
        val safeKey = keyValue!!.trim()
        val safeMood = moodValue!!.trim()

        val finalTracks = if (parsedTracks.isNotEmpty()) {
            parsedTracks
        } else {
            generateFallbackPlan(safeBpm, safeKey, safeMood, barsValue, ppq).tracks
        }

        return ValidationResult.Valid(
            AiMusicPlan(
                bpm = safeBpm,
                key = safeKey,
                mood = safeMood,
                bars = barsValue,
                chordProgression = chordProgression,
                tracks = finalTracks,
                source = PlanSource.AI_JSON
            )
        )
    }

    /**
     * Compiles an AI JSON plan if valid, or falls back to the offline deterministic generator.
     */
    fun compileFromJsonOrFallback(
        json: String?,
        fallbackBpm: Double = 120.0,
        fallbackKey: String = "C",
        fallbackMood: String = "chill",
        bars: Int = 4,
        ppq: Long = DEFAULT_PPQ
    ): AiMusicPlan {
        if (!json.isNullOrBlank()) {
            when (val result = validatePlanJson(json, ppq)) {
                is ValidationResult.Valid -> return result.plan
                is ValidationResult.Invalid -> Unit
            }
        }
        return generateFallbackPlan(fallbackBpm, fallbackKey, fallbackMood, bars, ppq)
    }

    /**
     * Offline deterministic fallback generator that compiles prompt parameters (bpm, key, mood)
     * into editable multi-track MIDI (chords, bass, melody, drums).
     */
    fun generateFallbackPlan(
        bpm: Double,
        key: String,
        mood: String,
        bars: Int = 4,
        ppq: Long = DEFAULT_PPQ
    ): AiMusicPlan {
        val clampedBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        val clampedBars = bars.coerceIn(MIN_BARS, MAX_BARS)
        val (rootMidi, isMinor) = parseKey(key)
        val profile = selectMoodProfile(mood, isMinor)

        val ticksPerBar = ppq * 4L
        val eighthTicks = ppq / 2L
        val sixteenthTicks = ppq / 4L

        val chordNotes = mutableListOf<MidiNote>()
        val bassNotes = mutableListOf<MidiNote>()
        val melodyNotes = mutableListOf<MidiNote>()
        val drumNotes = mutableListOf<MidiNote>()

        val progression = mutableListOf<String>()

        for (bar in 0 until clampedBars) {
            val barStart = bar * ticksPerBar
            val chordIdx = bar % profile.chordIntervals.size
            val intervals = profile.chordIntervals[chordIdx]
            progression.add(profile.chordNames[chordIdx])

            // 1. Chords track (channel 0, octave 4)
            intervals.forEachIndexed { idx, interval ->
                val pitch = (rootMidi + 60 + interval).coerceIn(0, 127)
                chordNotes.add(
                    MidiNote(
                        noteId = "chords-$bar-$idx",
                        pitch = pitch,
                        startTick = barStart,
                        durationTicks = ticksPerBar - (ppq / 8L),
                        velocity = (profile.baseVelocity - 10).coerceIn(1, 127),
                        channel = 0
                    )
                )
            }

            // 2. Bass track (channel 1, octave 2)
            val bassPitch = (rootMidi + 36 + intervals.first()).coerceIn(0, 127)
            bassNotes.add(
                MidiNote(
                    noteId = "bass-$bar-0",
                    pitch = bassPitch,
                    startTick = barStart,
                    durationTicks = ppq * 2L - (ppq / 8L),
                    velocity = profile.baseVelocity.coerceIn(1, 127),
                    channel = 1
                )
            )
            bassNotes.add(
                MidiNote(
                    noteId = "bass-$bar-1",
                    pitch = bassPitch,
                    startTick = barStart + ppq * 2L,
                    durationTicks = ppq * 2L - (ppq / 8L),
                    velocity = (profile.baseVelocity - 8).coerceIn(1, 127),
                    channel = 1
                )
            )

            // 3. Melody track (channel 2, octave 5)
            var cursor = barStart
            profile.melodyPattern.forEachIndexed { mIdx, (degree, eighths) ->
                if (cursor < barStart + ticksPerBar) {
                    val scaleInterval = profile.scaleIntervals[degree % profile.scaleIntervals.size]
                    val melodyPitch = (rootMidi + 72 + scaleInterval).coerceIn(0, 127)
                    val dur = (eighths * eighthTicks).coerceAtMost(barStart + ticksPerBar - cursor)
                    if (dur > 0L) {
                        melodyNotes.add(
                            MidiNote(
                                noteId = "melody-$bar-$mIdx",
                                pitch = melodyPitch,
                                startTick = cursor,
                                durationTicks = (dur - 20L).coerceAtLeast(1L),
                                velocity = (profile.baseVelocity + 6).coerceIn(1, 127),
                                channel = 2
                            )
                        )
                    }
                    cursor += eighths * eighthTicks
                }
            }

            // 4. Drums track (channel 9 GM)
            for (beat in 0 until 4) {
                val beatStart = barStart + beat * ppq
                if (beat == 0 || beat == 2) {
                    drumNotes.add(
                        MidiNote(
                            noteId = "drums-kick-$bar-$beat",
                            pitch = 36, // GM Kick
                            startTick = beatStart,
                            durationTicks = sixteenthTicks,
                            velocity = (profile.baseVelocity + 12).coerceIn(1, 127),
                            channel = 9
                        )
                    )
                }
                if (beat == 1 || beat == 3) {
                    drumNotes.add(
                        MidiNote(
                            noteId = "drums-snare-$bar-$beat",
                            pitch = 38, // GM Snare
                            startTick = beatStart,
                            durationTicks = sixteenthTicks,
                            velocity = (profile.baseVelocity + 5).coerceIn(1, 127),
                            channel = 9
                        )
                    )
                }
                val hatStepTicks = ppq / profile.hatSubdivision
                for (sub in 0 until profile.hatSubdivision) {
                    drumNotes.add(
                        MidiNote(
                            noteId = "drums-hat-$bar-$beat-$sub",
                            pitch = 42, // GM Closed Hi-Hat
                            startTick = beatStart + sub * hatStepTicks,
                            durationTicks = sixteenthTicks,
                            velocity = (profile.baseVelocity - 18).coerceIn(1, 127),
                            channel = 9
                        )
                    )
                }
            }
        }

        val tracks = listOf(
            Track(
                id = "track-chords",
                name = "Chords",
                type = TrackType.MIDI,
                instrumentOrSingerRef = "piano",
                midiNotes = chordNotes
            ),
            Track(
                id = "track-bass",
                name = "Bass",
                type = TrackType.MIDI,
                instrumentOrSingerRef = "bass",
                midiNotes = bassNotes
            ),
            Track(
                id = "track-melody",
                name = "Melody",
                type = TrackType.MIDI,
                instrumentOrSingerRef = "lead",
                midiNotes = melodyNotes
            ),
            Track(
                id = "track-drums",
                name = "Drums",
                type = TrackType.MIDI,
                instrumentOrSingerRef = "drums",
                midiNotes = drumNotes
            )
        )

        return AiMusicPlan(
            bpm = clampedBpm,
            key = key.trim().ifEmpty { "C" },
            mood = mood.trim().ifEmpty { "chill" },
            bars = clampedBars,
            chordProgression = progression,
            tracks = tracks,
            source = PlanSource.OFFLINE_FALLBACK
        )
    }

    private fun parseKey(key: String): Pair<Int, Boolean> {
        val cleaned = key.trim()
        if (cleaned.isEmpty()) return 0 to false
        val isMinor = cleaned.endsWith("m", ignoreCase = true) && !cleaned.endsWith("maj", ignoreCase = true)
        val rootPart = if (isMinor) cleaned.dropLast(1) else cleaned.replace("maj", "", ignoreCase = true)
        val offset = NOTE_OFFSETS[rootPart.uppercase()] ?: 0
        return offset to isMinor
    }

    private fun selectMoodProfile(mood: String, isMinor: Boolean): MoodProfile {
        val m = mood.trim().lowercase()
        val scale = if (isMinor) listOf(0, 2, 3, 5, 7, 8, 10) else listOf(0, 2, 4, 5, 7, 9, 11)
        return when {
            m.contains("energetic") || m.contains("uplifting") || m.contains("happy") -> MoodProfile(
                baseVelocity = 104,
                chordIntervals = listOf(
                    listOf(0, 4, 7),
                    listOf(7, 11, 14),
                    listOf(9, 12, 16),
                    listOf(5, 9, 12)
                ),
                chordNames = listOf("I", "V", "vi", "IV"),
                scaleIntervals = scale,
                melodyPattern = listOf(0 to 2L, 2 to 2L, 4 to 2L, 2 to 2L),
                hatSubdivision = 4
            )
            m.contains("melancholic") || m.contains("sad") || m.contains("dark") -> MoodProfile(
                baseVelocity = 76,
                chordIntervals = listOf(
                    listOf(0, 3, 7),
                    listOf(8, 12, 15),
                    listOf(5, 8, 12),
                    listOf(7, 10, 14)
                ),
                chordNames = listOf("i", "VI", "iv", "v"),
                scaleIntervals = listOf(0, 2, 3, 5, 7, 8, 10),
                melodyPattern = listOf(0 to 4L, 2 to 2L, 1 to 2L),
                hatSubdivision = 1
            )
            else -> MoodProfile(
                baseVelocity = 88,
                chordIntervals = listOf(
                    listOf(0, 4, 7, 11),
                    listOf(9, 12, 16, 19),
                    listOf(5, 9, 12, 16),
                    listOf(7, 11, 14, 17)
                ),
                chordNames = listOf("Imaj7", "vi7", "IVmaj7", "V7"),
                scaleIntervals = scale,
                melodyPattern = listOf(0 to 2L, 4 to 2L, 2 to 4L),
                hatSubdivision = 2
            )
        }
    }
}

/**
 * Lightweight, zero-dependency JSON parser for JVM unit tests and Android runtime.
 */
internal class SimpleJsonParser(private val input: String) {
    private var pos = 0

    fun parseObject(): Map<String, Any?> {
        skipWhitespace()
        val value = readObject()
        skipWhitespace()
        if (pos != input.length) {
            throw IllegalArgumentException("Unexpected trailing content at index $pos")
        }
        return value
    }

    private fun readValue(): Any? {
        skipWhitespace()
        if (pos >= input.length) throw IllegalArgumentException("Unexpected end of JSON")
        return when (val c = input[pos]) {
            '{' -> readObject()
            '[' -> readArray()
            '"' -> readString()
            't', 'f' -> readBoolean()
            'n' -> readNull()
            '-', in '0'..'9' -> readNumber()
            else -> throw IllegalArgumentException("Unexpected character '$c' at index $pos")
        }
    }

    private fun readObject(): Map<String, Any?> {
        expect('{')
        val map = linkedMapOf<String, Any?>()
        skipWhitespace()
        if (peek() == '}') {
            pos++
            return map
        }
        while (true) {
            skipWhitespace()
            if (peek() != '"') throw IllegalArgumentException("Expected string key at index $pos")
            val key = readString()
            skipWhitespace()
            expect(':')
            val value = readValue()
            map[key] = value
            skipWhitespace()
            when (peek()) {
                ',' -> pos++
                '}' -> {
                    pos++
                    return map
                }
                else -> throw IllegalArgumentException("Expected ',' or '}' at index $pos")
            }
        }
    }

    private fun readArray(): List<Any?> {
        expect('[')
        val list = mutableListOf<Any?>()
        skipWhitespace()
        if (peek() == ']') {
            pos++
            return list
        }
        while (true) {
            list.add(readValue())
            skipWhitespace()
            when (peek()) {
                ',' -> pos++
                ']' -> {
                    pos++
                    return list
                }
                else -> throw IllegalArgumentException("Expected ',' or ']' at index $pos")
            }
        }
    }

    private fun readString(): String {
        expect('"')
        val sb = StringBuilder()
        while (pos < input.length) {
            val c = input[pos++]
            when (c) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (pos >= input.length) throw IllegalArgumentException("Unterminated escape")
                    when (val esc = input[pos++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (pos + 4 > input.length) throw IllegalArgumentException("Invalid unicode escape")
                            val hex = input.substring(pos, pos + 4)
                            sb.append(hex.toInt(16).toChar())
                            pos += 4
                        }
                        else -> throw IllegalArgumentException("Invalid escape '\\$esc'")
                    }
                }
                else -> sb.append(c)
            }
        }
        throw IllegalArgumentException("Unterminated string")
    }

    private fun readBoolean(): Boolean {
        return if (input.startsWith("true", pos)) {
            pos += 4
            true
        } else if (input.startsWith("false", pos)) {
            pos += 5
            false
        } else {
            throw IllegalArgumentException("Invalid boolean at index $pos")
        }
    }

    private fun readNull(): Any? {
        if (input.startsWith("null", pos)) {
            pos += 4
            return null
        }
        throw IllegalArgumentException("Invalid null at index $pos")
    }

    private fun readNumber(): Number {
        val start = pos
        if (input[pos] == '-') pos++
        while (pos < input.length && input[pos] in '0'..'9') pos++
        var isDouble = false
        if (pos < input.length && input[pos] == '.') {
            isDouble = true
            pos++
            while (pos < input.length && input[pos] in '0'..'9') pos++
        }
        if (pos < input.length && (input[pos] == 'e' || input[pos] == 'E')) {
            isDouble = true
            pos++
            if (pos < input.length && (input[pos] == '+' || input[pos] == '-')) pos++
            while (pos < input.length && input[pos] in '0'..'9') pos++
        }
        val token = input.substring(start, pos)
        return try {
            if (isDouble) token.toDouble() else token.toLong()
        } catch (e: NumberFormatException) {
            throw IllegalArgumentException("Invalid number '$token'")
        }
    }

    private fun skipWhitespace() {
        while (pos < input.length && input[pos].isWhitespace()) pos++
    }

    private fun peek(): Char =
        if (pos < input.length) input[pos] else '\u0000'

    private fun expect(expected: Char) {
        if (pos >= input.length || input[pos] != expected) {
            throw IllegalArgumentException("Expected '$expected' at index $pos")
        }
        pos++
    }
}
