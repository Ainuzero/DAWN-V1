package com.dawn.studio.features.ai

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.dawn.studio.ai.AiMusicDirector
import com.dawn.studio.ai.AiMusicPlan
import com.dawn.studio.ai.PlanSource
import com.dawn.studio.model.ProjectManifest

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiDirectorScreen(
    currentManifest: ProjectManifest,
    onApplyPlan: (ProjectManifest) -> Unit,
    modifier: Modifier = Modifier
) {
    var promptText by remember { mutableStateOf("") }
    var bpmText by remember { mutableStateOf(currentManifest.bpm.toInt().toString()) }
    var keyText by remember { mutableStateOf(currentManifest.keySignature) }
    var barsText by remember { mutableStateOf("4") }
    var mood by remember { mutableStateOf("chill") }
    var previewPlan by remember { mutableStateOf<AiMusicPlan?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val moods = listOf("chill", "energetic", "dark", "uplifting")
    val keys = listOf("C", "Am", "Dm", "Em", "F", "G", "Bb")

    fun runGeneration() {
        val bpm = bpmText.toDoubleOrNull() ?: currentManifest.bpm
        val key = keyText.trim().ifEmpty { currentManifest.keySignature }
        val bars = barsText.toIntOrNull() ?: 4
        val jsonCandidate = promptText.trim().takeIf { it.startsWith("{") }
        val plan = AiMusicDirector.compileFromJsonOrFallback(
            json = jsonCandidate,
            fallbackBpm = bpm,
            fallbackKey = key,
            fallbackMood = mood,
            bars = bars
        )
        previewPlan = plan
        statusMessage = "Generated ${plan.tracks.size} tracks (${plan.bars} bars, ${plan.bpm.toInt()} BPM, ${plan.key})"
    }

    val isOnlineJson = previewPlan?.source == PlanSource.AI_JSON

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Music Director",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Describe an arrangement or paste an AI JSON plan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (isOnlineJson) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = if (isOnlineJson) "AI JSON" else "Offline Engine",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isOnlineJson) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = promptText,
                        onValueChange = { promptText = it },
                        label = { Text("Prompt or AI JSON Plan") },
                        placeholder = { Text("e.g. Dreamy lo-fi beat in Am, or paste JSON { \"bpm\": 120, ... }") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 5
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = bpmText,
                            onValueChange = { bpmText = it },
                            label = { Text("BPM") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = keyText,
                            onValueChange = { keyText = it },
                            label = { Text("Key") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = barsText,
                            onValueChange = { barsText = it },
                            label = { Text("Bars") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("Key Presets", style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        keys.forEach { presetKey ->
                            AssistChip(
                                onClick = { keyText = presetKey },
                                label = { Text(presetKey) }
                            )
                        }
                    }

                    Text("Mood", style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        moods.forEach { m ->
                            FilterChip(
                                selected = mood == m,
                                onClick = { mood = m },
                                label = { Text(m.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { runGeneration() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (previewPlan == null) "Generate" else "Generate New")
                        }

                        if (previewPlan != null) {
                            OutlinedButton(
                                onClick = { runGeneration() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Regenerate")
                            }
                        }
                    }
                }
            }
        }

        statusMessage?.let { msg ->
            item {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        previewPlan?.let { plan ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Arrangement Preview",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${plan.bpm.toInt()} BPM • Key ${plan.key} • ${plan.mood} • ${plan.bars} bars",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (plan.chordProgression.isNotEmpty()) {
                            Text(
                                text = "Chords: ${plan.chordProgression.joinToString(" → ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            items(plan.tracks, key = { it.id }) { track ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = track.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${track.type.name} • ${track.instrumentOrSingerRef}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${track.midiNotes.size} notes",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        val updatedManifest = plan.toProjectManifest(
                            projectId = currentManifest.projectId,
                            title = currentManifest.title
                        )
                        onApplyPlan(updatedManifest)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Apply to Project")
                }
            }
        }
    }
}
