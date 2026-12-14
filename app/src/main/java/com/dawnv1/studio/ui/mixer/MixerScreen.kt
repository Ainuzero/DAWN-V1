package com.dawnv1.studio.ui.mixer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MixerScreen() {
    val labels = listOf("Lead", "Bass", "Drums", "Vocal")
    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Mixer", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        labels.forEach { label ->
            var gain by remember { mutableFloatStateOf(1f) }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(label)
                    Slider(value = gain, onValueChange = { gain = it }, valueRange = 0f..2f)
                    Text("Gain ${"%.2f".format(gain)} · mute/solo dan metering menyusul Phase 4/8")
                }
            }
        }
        Card(Modifier.fillMaxWidth()) {
            Text(
                "Belum ada jalur audio aktif. ADR-0002: engine native ditunda sampai spike terbukti; " +
                    "tidak menumpuk dua audio callback.",
                Modifier.padding(12.dp),
                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            )
        }
    }
}
