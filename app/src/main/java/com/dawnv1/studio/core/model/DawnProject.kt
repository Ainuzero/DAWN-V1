package com.dawnv1.studio.core.model

import kotlinx.serialization.Serializable

/** Tipe jalur (track). Audio clip menyimpan referensi file, bukan blob besar di JSON proyek. */
@Serializable
enum class TrackType { MIDI, AUDIO, VOCAL }

@Serializable
data class TimeSignature(val numerator: Int = 4, val denominator: Int = 4)

/**
 * Note MIDI dasar. Rentang resmi: pitch 0..127, velocity 1..127; durasi tick > 0.
 * Tick memakai 480 ticks per quarter note (lihat PlanCompiler.TICKS_PER_QUARTER).
 */
@Serializable
data class MidiNote(
    val noteId: String,
    val pitch: Int,
    val startTick: Long,
    val durationTicks: Long,
    val velocity: Int = 96,
    val channel: Int = 0,
    val lyric: String? = null,
)

@Serializable
data class PhonemeEvent(val phoneme: String, val offsetTicks: Long, val durationTicks: Long)

@Serializable
data class CurvePoint(val tick: Long, val value: Double)

/** Note vokal: note MIDI + teks suku kata, fonem, dan kurva ekspresi. */
@Serializable
data class VocalNote(
    val base: MidiNote,
    val syllable: String = "",
    val phonemes: List<PhonemeEvent> = emptyList(),
    val pitchCurve: List<CurvePoint> = emptyList(),
    val dynamicsCurve: List<CurvePoint> = emptyList(),
    val vibratoHz: Double = 0.0,
    val singerRef: String? = null,
)

@Serializable
data class Clip(
    val clipId: String,
    val name: String,
    val startTick: Long,
    val lengthTicks: Long,
    val notes: List<MidiNote> = emptyList(),
    val vocalNotes: List<VocalNote> = emptyList(),
    val audioUri: String? = null,
)

@Serializable
data class Track(
    val trackId: String,
    val name: String,
    val type: TrackType,
    val mute: Boolean = false,
    val solo: Boolean = false,
    val gain: Double = 1.0,
    val pan: Double = 0.0,
    val instrumentRef: String? = null,
    val singerRef: String? = null,
    val clips: List<Clip> = emptyList(),
)

@Serializable
data class Marker(val tick: Long, val label: String, val section: String? = null)

/** Manifest proyek ter-version. Aset besar hanya disimpan sebagai referensi, bukan diembeder. */
@Serializable
data class ProjectManifest(
    val schemaVersion: Int = 1,
    val projectId: String,
    val title: String,
    val tempoBpm: Int = 120,
    val timeSignature: TimeSignature = TimeSignature(),
    val keyName: String = "C",
    val tracks: List<Track> = emptyList(),
    val markers: List<Marker> = emptyList(),
    val createdAt: String,
    val updatedAt: String,
    val renderSettings: Map<String, String> = emptyMap(),
)
