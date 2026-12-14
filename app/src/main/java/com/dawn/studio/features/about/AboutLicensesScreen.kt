package com.dawn.studio.features.about

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class ThirdPartyLicense(
    val name: String,
    val role: String,
    val license: String,
    val repository: String,
    val commitOrVersion: String,
    val notice: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutLicensesScreen(
    onDismiss: () -> Unit
) {
    val licenses = listOf(
        ThirdPartyLicense(
            name = "UAPMD",
            role = "Sequencer / DAW Engine candidate",
            license = "MIT / Apache-2.0",
            repository = "https://github.com/atsushieno/uapmd",
            commitOrVersion = "09988339bdf0d8bb0b6f1d5959b83a35bfedb40b",
            notice = "Copyright (c) Atsushi Eno. Licensed under MIT / Apache-2.0."
        ),
        ThirdPartyLicense(
            name = "OpenUtau Mobile",
            role = "Vocal Editor / USTX engine candidate",
            license = "Apache-2.0",
            repository = "https://github.com/vocoder712/OpenUtauMobile",
            commitOrVersion = "11a8cf62bbaec7c8317a228121318be2a0c3d73d",
            notice = "Copyright (c) OpenUtau Contributors & vocoder712. Licensed under Apache-2.0."
        ),
        ThirdPartyLicense(
            name = "OpenUtau Desktop",
            role = "Vocal format reference & USTX spec",
            license = "MIT",
            repository = "https://github.com/openutau/OpenUtau",
            commitOrVersion = "Reference",
            notice = "Copyright (c) OpenUtau Contributors. Licensed under MIT."
        ),
        ThirdPartyLicense(
            name = "DiffSinger",
            role = "Singing Voice Synthesis research",
            license = "Apache-2.0",
            repository = "https://github.com/openvpi/DiffSinger",
            commitOrVersion = "Reference",
            notice = "Copyright (c) OpenVPI. Code licensed under Apache-2.0 (weights separate)."
        ),
        ThirdPartyLicense(
            name = "Google Oboe",
            role = "Low-latency audio library",
            license = "Apache-2.0",
            repository = "https://github.com/google/oboe",
            commitOrVersion = "Reference",
            notice = "Copyright 2018 The Android Open Source Project. Licensed under Apache-2.0."
        ),
        ThirdPartyLicense(
            name = "FluidSynth",
            role = "SoundFont synthesizer",
            license = "LGPL-2.1",
            repository = "https://github.com/FluidSynth/fluidsynth",
            commitOrVersion = "Reference",
            notice = "Licensed under GNU Lesser General Public License v2.1."
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About & Open Source Licenses (Phase 10)") },
                navigationIcon = {
                    TextButton(onClick = onDismiss) {
                        Text("Close")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("DAWN V1 — Studio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("AI-Powered Android Music Production Studio", style = MaterialTheme.typography.bodyMedium)
            Text("Target Device: Infinix GT 30 Pro • Offline Core", style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(16.dp))
            Text("Third-Party Components & Notices", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(licenses) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(item.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text(item.license, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                            Text(item.role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Text("Repo: ${item.repository}", style = MaterialTheme.typography.labelSmall)
                            Text("Commit/Ref: ${item.commitOrVersion}", style = MaterialTheme.typography.labelSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(item.notice, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }
        }
    }
}
