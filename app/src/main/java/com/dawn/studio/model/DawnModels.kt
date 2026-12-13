package com.dawn.studio.model

enum class TrackType {
    MIDI, AUDIO, VOCAL
}

data class MidiNote(
    val noteId: String,
    val pitch: Int,          // 0..127
    val startTick: Long,
    val durationTicks: Long, // > 0
    val velocity: Int,       // 0..127
    val channel: Int = 0,
    val articulation: String? = null
) {
    init {
        require(pitch in 0..127) { "MIDI pitch must be 0..127" }
        require(durationTicks > 0) { "durationTicks must be > 0" }
        require(velocity in 0..127) { "velocity must be 0..127" }
    }
}

data class VocalNote(
    val midiNote: MidiNote,
    val lyricSyllable: String,
    val phonemeSequence: List<String> = emptyList(),
    val singerReference: String? = null
)

data class Track(
    val id: String,
    val name: String,
    val type: TrackType,
    val mute: Boolean = false,
    val solo: Boolean = false,
    val gain: Float = 1.0f,
    val pan: Float = 0.0f,
    val instrumentOrSingerRef: String? = null,
    val midiNotes: List<MidiNote> = emptyList(),
    val vocalNotes: List<VocalNote> = emptyList()
)

data class ProjectManifest(
    val schemaVersion: Int = 1,
    val projectId: String,
    val title: String,
    val bpm: Double = 120.0,
    val timeSignatureNumerator: Int = 4,
    val timeSignatureDenominator: Int = 4,
    val keySignature: String = "C",
    val tracks: List<Track> = emptyList()
)
