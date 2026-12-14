package com.dawnv1.studio.core.plan

import kotlinx.serialization.Serializable

/**
 * DAWN Music Plan: hasil terstruktur dari prompt/aturan, divalidasi ke schema sebelum
 * dikompilasi menjadi MIDI editable. Bukan file audio; setiap note dapat diedit.
 */
@Serializable
data class PlanSection(
    val name: String,
    val startBar: Int,
    val barCount: Int,
    val chord: String,
)

@Serializable
data class PlanNote(
    val pitch: Int,
    val startBeat: Double,
    val beats: Double,
    val velocity: Int,
    val role: String,
)

@Serializable
data class PlanTrack(
    val role: String,
    val program: Int,
    val channel: Int,
    val notes: List<PlanNote>,
)

@Serializable
data class PlanProvenance(
    val source: String,        // "local-deterministic" | "cloud-llm" | "import"
    val prompt: String? = null,
    val model: String? = null,
    val generatedAt: String,
)

@Serializable
data class MusicPlan(
    val schemaVersion: Int = 1,
    val bpm: Int,
    val meterNumerator: Int = 4,
    val meterDenominator: Int = 4,
    val keyName: String = "C",
    val styleTags: List<String> = emptyList(),
    val sections: List<PlanSection> = emptyList(),
    val tracks: List<PlanTrack> = emptyList(),
    val provenance: PlanProvenance,
)
