package com.dawnv1.studio.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HomeScreen(
    onOpenCredits: () -> Unit,
    viewModel: ProjectsViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("DAWN V1", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
        Text("Studio musik MIDI-first untuk Android. Inti DAW berjalan offline; AI cloud opsional.")

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Status Phase 1", style = androidx.compose.material3.MaterialTheme.typography.titleSmall)
                Text("Model data, validasi MIDI, kompiler plan→MIDI, dan unit test siap.")
                Text("Playback audio dan render vokal menunggu integrasi engine (ADR-0001/0002/0004).")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { viewModel.newProject("Proyek baru") }) {
                Text("Buat proyek lokal")
            }
            AssistChip(onClick = onOpenCredits, label = { Text("Credits & Licenses") })
        }

        state.message?.let { Text(it) }

        Text("Proyek tersimpan", style = androidx.compose.material3.MaterialTheme.typography.titleSmall)
        if (state.projects.isEmpty()) {
            Text("Belum ada proyek. Tombol di atas membuat file JSON privat dan lolos validasi.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.projects) { project ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(project.title, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                            Text("Tempo ${project.tempoBpm} BPM · ${project.tracks.size} track · schema v${project.schemaVersion}")
                        }
                    }
                }
            }
        }
    }
}
