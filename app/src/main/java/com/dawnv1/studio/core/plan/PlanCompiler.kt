package com.dawnv1.studio.core.plan

import com.dawnv1.studio.core.model.MidiNote
import kotlin.math.roundToLong

/**
 * Kompiler deterministik: MusicPlan -> track berisi MidiNote.
 * Tidak ada acak tersembunyi; output sama untuk plan yang sama sehingga dapat diuji ulang.
 */
object PlanCompiler {

    const val TICKS_PER_QUARTER: Long = 480L

    data class CompiledTrack(
        val role: String,
        val program: Int,
        val channel: Int,
        val notes: List<MidiNote>,
    )

    fun compile(plan: MusicPlan): List<CompiledTrack> =
        plan.tracks.map { track ->
            val notes = track.notes
                .filter { it.beats > 0.0 }
                .mapIndexed { index, n ->
                    MidiNote(
                        noteId = "t${track.channel}-n$index",
                        pitch = n.pitch.coerceIn(0, 127),
                        startTick = (n.startBeat * TICKS_PER_QUARTER).roundToLong().coerceAtLeast(0L),
                        durationTicks = (n.beats * TICKS_PER_QUARTER).roundToLong().coerceAtLeast(1L),
                        velocity = n.velocity.coerceIn(1, 127),
                        channel = track.channel.coerceIn(0, 15),
                    )
                }
                .sortedWith(compareBy({ it.startTick }, { it.pitch }))
            CompiledTrack(track.role, track.program, track.channel, notes)
        }
}
