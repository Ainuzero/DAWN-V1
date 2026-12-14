package com.dawnv1.studio.ui.timeline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private data class TimelineRow(
    val name: String,
    val typeLabel: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    var gain: Float = 1f,
    var mute: Boolean = false,
    var solo: Boolean = false,
)

@Composable
fun TimelineScreen() {
    val rows = remember {
        mutableStateOf(
            listOf(
                TimelineRow("Lead", "MIDI · program 0", Icons.Outlined.MusicNote),
                TimelineRow("Bass", "MIDI · program 32", Icons.Outlined.MusicNote),
                TimelineRow("Drums", "MIDI · channel 9", Icons.Outlined.MusicNote),
                TimelineRow("Vocal", "VOCAL · menunggu engine render", Icons.Outlined.Person),
            ),
        )
    }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Arrangement Timeline", style = MaterialTheme.typography.titleLarge)
        Text("Intro · Verse · Chorus · Outro (12 bar, 4/4, 100 BPM pada generator contoh).")
        rows.value.forEachIndexed { index, row ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(row.icon, contentDescription = null)
                        Column(Modifier.weight(1f).padding(start = 8.dp)) {
                            Text(row.name, style = MaterialTheme.typography.titleMedium)
                            Text(row.typeLabel, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = {
                            rows.value = rows.value.toMutableList().also { it[index] = row.copy(mute = !row.mute) }
                        }) {
                            Icon(
                                Icons.Outlined.PowerSettingsNew,
                                contentDescription = "Mute",
                                tint = if (row.mute) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Switch(checked = row.solo, onCheckedChange = { solo ->
                            rows.value = rows.value.toMutableList().also { it[index] = row.copy(solo = solo) }
                        })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Gain", Modifier.padding(end = 8.dp))
                        Slider(
                            value = row.gain,
                            onValueChange = { g ->
                                rows.value = rows.value.toMutableList().also { it[index] = row.copy(gain = g) }
                            },
                            valueRange = 0f..2f,
                        )
                    }
                }
            }
        }
        Text(
            "Catatan: kontrol ini state tata letak MVP; pemutaran audio menyusul setelah pilihan engine (ADR-0002).",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
