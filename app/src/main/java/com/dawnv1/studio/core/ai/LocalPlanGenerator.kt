package com.dawnv1.studio.core.ai

import com.dawnv1.studio.core.plan.MusicPlan
import com.dawnv1.studio.core.plan.PlanNote
import com.dawnv1.studio.core.plan.PlanProvenance
import com.dawnv1.studio.core.plan.PlanSection
import com.dawnv1.studio.core.plan.PlanTrack

/**
 * Fallback offline: generator pola deterministik (chord progression, bass, drums, motif).
 * Tidak memanggil jaringan dan tidak memakai bobot model. Tujuannya menstandarkan pipeline
 * prompt -> plan tervalidasi -> MIDI editable, termasuk saat kuota cloud habis/offline.
 */
object LocalPlanGenerator {

    private data class Bar(val chordName: String, val rootMidi: Int)

    // 12 bar: Intro 2, Verse 4, Chorus 4, Outro 2. Root MIDI dalam oktaf C3 (48).
    private val progression = listOf(
        Bar("C", 48), Bar("C", 48),
        Bar("C", 48), Bar("C", 48), Bar("F", 53), Bar("G", 55),
        Bar("F", 53), Bar("G", 55), Bar("Am", 45), Bar("C", 48),
        Bar("C", 48), Bar("C", 48),
    )

    fun generate(title: String, bpm: Int = 100, generatedAt: String = "local"): MusicPlan {
        val sections = listOf(
            PlanSection("Intro", startBar = 0, barCount = 2, chord = "C"),
            PlanSection("Verse", startBar = 2, barCount = 4, chord = "C"),
            PlanSection("Chorus", startBar = 6, barCount = 4, chord = "F-G-Am-C"),
            PlanSection("Outro", startBar = 10, barCount = 2, chord = "C"),
        )

        val lead = mutableListOf<PlanNote>()
        val bass = mutableListOf<PlanNote>()
        val drums = mutableListOf<PlanNote>()

        progression.forEachIndexed { barIndex, bar ->
            val barStart = barIndex * 4.0
            // Lead: triad chord tone bergantian pada setiap beat.
            val chordTones = listOf(bar.rootMidi + 12, bar.rootMidi + 16, bar.rootMidi + 19)
            repeat(4) { beat ->
                lead += PlanNote(
                    pitch = chordTones[(barIndex + beat) % chordTones.size],
                    startBeat = barStart + beat,
                    beats = 1.0,
                    velocity = 86,
                    role = "lead",
                )
            }
            // Bass: root pada beat 0 dan 2 (half note).
            bass += PlanNote(bar.rootMidi - 12, barStart + 0.0, 2.0, 102, "bass")
            bass += PlanNote(bar.rootMidi - 12, barStart + 2.0, 2.0, 96, "bass")
            // Drums (channel 9 / GM percussion): kick 0,2; snare 1,3; hat tiap eighth.
            drums += PlanNote(36, barStart + 0.0, 0.5, 110, "kick")
            drums += PlanNote(38, barStart + 1.0, 0.5, 96, "snare")
            drums += PlanNote(36, barStart + 2.0, 0.5, 110, "kick")
            drums += PlanNote(38, barStart + 3.0, 0.5, 96, "snare")
            repeat(8) { e ->
                drums += PlanNote(42, barStart + e * 0.5, 0.25, 70, "hat")
            }
        }

        return MusicPlan(
            schemaVersion = 1,
            bpm = bpm.coerceIn(40, 240),
            meterNumerator = 4,
            meterDenominator = 4,
            keyName = "C",
            styleTags = listOf("pop", "mid-tempo", "piano", "bass", "drums"),
            sections = sections,
            tracks = listOf(
                PlanTrack(role = "lead", program = 0, channel = 0, notes = lead),
                PlanTrack(role = "bass", program = 32, channel = 1, notes = bass),
                PlanTrack(role = "drums", program = 0, channel = 9, notes = drums),
            ),
            provenance = PlanProvenance(
                source = "local-deterministic",
                prompt = title.ifBlank { "offline demo plan" },
                model = null,
                generatedAt = generatedAt,
            ),
        )
    }
}
