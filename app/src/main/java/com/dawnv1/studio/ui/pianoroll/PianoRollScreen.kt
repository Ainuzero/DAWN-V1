package com.dawnv1.studio.ui.pianoroll

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dawnv1.studio.core.ai.LocalPlanGenerator
import com.dawnv1.studio.core.model.MidiNote
import com.dawnv1.studio.core.plan.PlanCompiler

private const val BEATS = 16
private const val PITCH_ROWS = 18

@Composable
fun PianoRollScreen() {
    var notes by remember { mutableStateOf<List<MidiNote>>(emptyList()) }
    var sourceLabel by remember { mutableStateOf("Belum ada data") }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Piano Roll", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                val plan = LocalPlanGenerator.generate("demo offline", bpm = 100)
                val compiled = PlanCompiler.compile(plan)
                notes = compiled.flatMap { it.notes }
                sourceLabel = "Generator lokal: ${compiled.sumOf { it.notes.size }} note · offline"
            }) {
                Text("Muat demo plan (offline)")
            }
        }
        Text(sourceLabel)
        Card(Modifier.fillMaxWidth().height(260.dp)) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                for (b in 0..BEATS) {
                    val x = w * b / BEATS
                    drawLine(Color(0x22000000), Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                }
                for (r in 0..PITCH_ROWS) {
                    val y = h * r / PITCH_ROWS
                    drawLine(Color(0x18000000), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                }
                notes.forEach { note ->
                    val beat = note.startTick / 480.0
                    val dur = note.durationTicks / 480.0
                    val x = (w * beat / BEATS).toFloat()
                    val dw = (w * dur / BEATS).toFloat().coerceAtLeast(3f)
                    val row = (72 - note.pitch).coerceIn(0, PITCH_ROWS - 1)
                    val y = (h * row / PITCH_ROWS).toFloat()
                    val dh = (h / PITCH_ROWS) * 0.72f
                    val color = when (note.channel) {
                        9 -> Color(0xFF8E7CC3)
                        1 -> Color(0xFF5B7FA6)
                        else -> Color(0xFF6B8F71)
                    }
                    drawRect(color, topLeft = Offset(x, y), size = Size(dw, dh))
                }
            }
        }
        Text(
            "Tahap ini: visualisasi note dari plan hasil kompiler. Tambah/geser/ubah durasi, velocity lane, " +
                "snap, dan undo/redo masuk backlog Phase 3.",
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
        )
    }
}
