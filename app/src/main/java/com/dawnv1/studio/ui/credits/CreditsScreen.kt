package com.dawnv1.studio.ui.credits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private data class NoticeRow(val title: String, val detail: String)

private val dependencyRows = listOf(
    NoticeRow("AndroidX Core / Activity / Lifecycle", "Apache-2.0 · Google"),
    NoticeRow("Jetpack Compose + Material3", "Apache-2.0 · Google"),
    NoticeRow("Navigation Compose", "Apache-2.0 · Google"),
    NoticeRow("kotlinx.serialization JSON", "Apache-2.0 · JetBrains"),
    NoticeRow("DataStore Preferences", "Apache-2.0 · Google"),
    NoticeRow("JUnit", "EPL-1.0 / BSD-3-Clause · test scope"),
)

private val researchRows = listOf(
    NoticeRow("atsushieno/uapmd", "MIT inti; modul Apache-2.0 · spike engine terisolasi"),
    NoticeRow("vocoder712/OpenUtauMobile", "Apache-2.0 · kandidat vokal terpisah; belum stabil menurut README"),
    NoticeRow("openutau/OpenUtau", "MIT · referensi desktop, bukan drop-in Android"),
    NoticeRow("openvpi/DiffSinger", "Apache-2.0 kode; bobot/voicebank terpisah"),
    NoticeRow("google/oboe", "Apache-2.0 · opsional native audio"),
    NoticeRow("FluidSynth/fluidsynth", "LGPL-2.1 · dinamis/relinkable; audit sebelum pakai"),
    NoticeRow("mackron/miniaudio", "MIT / Unlicense · cadangan ringan"),
    NoticeRow("facebookresearch/audiocraft", "Kode MIT; bobot CC-BY-NC-4.0 · tidak dibundel"),
)

@Composable
fun CreditsScreen(onBack: () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Credits & Licenses") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Kembali")
                }
            },
        )
    }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Section("Kode DAWN V1") {
                Text("MIT License © 2026 DAWN V1 contributors. Berkas: /LICENSE.")
            }
            Section("Dependensi aplikasi") {
                dependencyRows.forEach { Text("• ${it.title} — ${it.detail}") }
            }
            Section("Riset upstream (belum tentu dipakai)") {
                researchRows.forEach { Text("• ${it.title} — ${it.detail}") }
            }
            Section("Status jujur") {
                Text("Belum ada klaim playback audio, synthesizer, atau render vokal.")
                Text("Voicebank JP/EN/ID: belum ada yang terdaftar berizin (VOICEBANK_LICENSES.md).")
                Text("Aset SoundFont/model tidak dibundel tanpa audit lisensi.")
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
