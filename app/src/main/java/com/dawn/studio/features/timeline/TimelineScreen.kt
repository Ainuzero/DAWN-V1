package com.dawn.studio.features.timeline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dawn.studio.model.ProjectManifest
import com.dawn.studio.model.Track
import com.dawn.studio.model.TrackType
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun TimelineScreen(
    manifest: ProjectManifest,
    selectedTrackId: String?,
    onManifestChange: (ProjectManifest) -> Unit,
    onSelectTrackForPianoRoll: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var newTrackName by remember { mutableStateOf("") }
    var newTrackType by remember { mutableStateOf(TrackType.MIDI) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Timeline — ${manifest.title}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${manifest.bpm.toInt()} BPM • ${manifest.timeSignatureNumerator}/${manifest.timeSignatureDenominator} • Key ${manifest.keySignature}",
            style = MaterialTheme.typography.bodySmall
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Add Track", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newTrackName,
                        onValueChange = { newTrackName = it },
                        label = { Text("Track Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = {
                        val name = newTrackName.trim().ifEmpty {
                            "${newTrackType.name.lowercase().replaceFirstChar { it.uppercase() }} ${manifest.tracks.size + 1}"
                        }
                        val track = Track(
                            id = UUID.randomUUID().toString(),
                            name = name,
                            type = newTrackType
                        )
                        onManifestChange(manifest.copy(tracks = manifest.tracks + track))
                        newTrackName = ""
                    }) {
                        Text("Add")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrackType.entries.forEach { type ->
                        FilterChip(
                            selected = newTrackType == type,
                            onClick = { newTrackType = type },
                            label = { Text(type.name) }
                        )
                    }
                }
            }
        }

        if (manifest.tracks.isEmpty()) {
            Text(
                "No tracks in this project yet. Add a track above.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(manifest.tracks, key = { it.id }) { track ->
                    val isSelected = track.id == selectedTrackId
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = if (isSelected) {
                            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        } else {
                            CardDefaults.cardColors()
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(track.name, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${track.type.name} • ${track.midiNotes.size} MIDI notes",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(
                                        selected = track.mute,
                                        onClick = {
                                            val updated = manifest.tracks.map {
                                                if (it.id == track.id) it.copy(mute = !it.mute) else it
                                            }
                                            onManifestChange(manifest.copy(tracks = updated))
                                        },
                                        label = { Text("M") }
                                    )
                                    FilterChip(
                                        selected = track.solo,
                                        onClick = {
                                            val updated = manifest.tracks.map {
                                                if (it.id == track.id) it.copy(solo = !it.solo) else it
                                            }
                                            onManifestChange(manifest.copy(tracks = updated))
                                        },
                                        label = { Text("S") }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Gain ${(track.gain * 100).roundToInt()}%", modifier = Modifier.weight(0.32f), style = MaterialTheme.typography.bodySmall)
                                Slider(
                                    value = track.gain,
                                    onValueChange = { value ->
                                        val updated = manifest.tracks.map {
                                            if (it.id == track.id) it.copy(gain = value) else it
                                        }
                                        onManifestChange(manifest.copy(tracks = updated))
                                    },
                                    valueRange = 0f..1.5f,
                                    modifier = Modifier.weight(0.68f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val panLabel = when {
                                    track.pan < -0.05f -> "L ${(-track.pan * 100).roundToInt()}"
                                    track.pan > 0.05f -> "R ${(track.pan * 100).roundToInt()}"
                                    else -> "Center"
                                }
                                Text("Pan $panLabel", modifier = Modifier.weight(0.32f), style = MaterialTheme.typography.bodySmall)
                                Slider(
                                    value = track.pan,
                                    onValueChange = { value ->
                                        val updated = manifest.tracks.map {
                                            if (it.id == track.id) it.copy(pan = value) else it
                                        }
                                        onManifestChange(manifest.copy(tracks = updated))
                                    },
                                    valueRange = -1f..1f,
                                    modifier = Modifier.weight(0.68f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(onClick = { onSelectTrackForPianoRoll(track.id) }) {
                                    Text("Edit Notes")
                                }
                                OutlinedButton(onClick = {
                                    val updated = manifest.tracks.filterNot { it.id == track.id }
                                    onManifestChange(manifest.copy(tracks = updated))
                                }) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(8.dp)) }
            }
        }
    }
}
