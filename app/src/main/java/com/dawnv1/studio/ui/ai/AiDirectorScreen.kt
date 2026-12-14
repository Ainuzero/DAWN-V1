package com.dawnv1.studio.ui.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dawnv1.studio.core.ai.LocalPlanGenerator
import com.dawnv1.studio.core.plan.PlanCompiler

private data class PlanRow(val role: String, val program: Int, val channel: Int, val noteCount: Int)

@Composable
fun AiDirectorScreen() {
    var prompt by remember { mutableStateOf("") }
    var rows by remember { mutableStateOf<List<PlanRow>>(emptyList()) }
    var offlineNote by remember { mutableStateOf("Generator lokal siap dipakai tanpa internet.") }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("AI Music Director", style = MaterialTheme.typography.titleLarge)
        Text("Alur: prompt → Music Plan JSON tervalidasi → kompiler MIDI editable (ADR-0003).")
        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text("Gaya / judul (opsional)") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedButton(onClick = {
            val plan = LocalPlanGenerator.generate(prompt.ifBlank { "offline demo plan" })
            val compiled = PlanCompiler.compile(plan)
            rows = compiled.map { PlanRow(it.role, it.program, it.channel, it.notes.size) }
            offlineNote = "Sumber: local-deterministic · ${plan.bpm} BPM · ${plan.sections.size} section · tanpa jaringan"
        }) {
            Text("Generate plan MIDI (fallback offline)")
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(offlineNote, style = MaterialTheme.typography.bodySmall)
                Text("Adapter LLM cloud (mis. Gemini) belum dikonfigurasi; bila ditambahkan, kunci hanya di Secrets GitHub.")
                rows.forEach { r ->
                    Text("• ${r.role}: program ${r.program}, channel ${r.channel}, ${r.noteCount} note editable")
                }
            }
        }
        Text(
            "Bukan file audio tunggal: setiap note dapat dibuka di Piano Roll dan diedit. Bobot MusicGen/AudioCraft " +
                "tidak dibundel (lisensi CC-BY-NC pada bobot).",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
