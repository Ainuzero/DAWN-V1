package com.dawn.studio.features.mixer

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dawn.studio.core.audio.MixerEngine
import com.dawn.studio.core.audio.StemExporter
import com.dawn.studio.model.ProjectManifest
import com.dawn.studio.model.Track
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MixerScreen(
    manifest: ProjectManifest,
    outputDir: File,
    onManifestChange: (ProjectManifest) -> Unit
) {
    val mixerEngine = remember { MixerEngine() }
    val stemExporter = remember { StemExporter() }

    var masterVolume by remember { mutableFloatStateOf(1.0f) }
    var bassGain by remember { mutableFloatStateOf(1.0f) }
    var midGain by remember { mutableFloatStateOf(1.0f) }
    var trebleGain by remember { mutableFloatStateOf(1.0f) }

    var isExporting by remember { mutableStateOf(false) }
    var exportStatusText by remember { mutableStateOf<String?>(null) }
    var exportProgress by remember { mutableFloatStateOf(0.0f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Studio Mixer & Mastering (Phase 8)") },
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
                .padding(12.dp)
        ) {
            // Export controls bar
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Export / Stems", style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    isExporting = true
                                    exportStatusText = "Rendering Master WAV..."
                                    Thread {
                                        try {
                                            val outFile = File(outputDir, "master_${manifest.title.replace(" ", "_")}.wav")
                                            stemExporter.exportMasterWav(
                                                manifest,
                                                outFile,
                                                onProgress = { p -> exportProgress = p }
                                            )
                                            exportStatusText = "Master exported: ${outFile.name}"
                                        } catch (e: Exception) {
                                            exportStatusText = "Export failed: ${e.message}"
                                        } finally {
                                            isExporting = false
                                        }
                                    }.start()
                                },
                                enabled = !isExporting
                            ) {
                                Text("Master WAV")
                            }

                            OutlinedButton(
                                onClick = {
                                    isExporting = true
                                    exportStatusText = "Rendering Stems..."
                                    Thread {
                                        try {
                                            val stemsDir = File(outputDir, "stems_${manifest.projectId.take(6)}")
                                            val stems = stemExporter.exportStems(
                                                manifest,
                                                stemsDir,
                                                onProgress = { p -> exportProgress = p }
                                            )
                                            exportStatusText = "Exported ${stems.size} stems to ${stemsDir.name}"
                                        } catch (e: Exception) {
                                            exportStatusText = "Stems failed: ${e.message}"
                                        } finally {
                                            isExporting = false
                                        }
                                    }.start()
                                },
                                enabled = !isExporting
                            ) {
                                Text("All Stems")
                            }
                        }
                    }

                    if (isExporting) {
                        LinearProgressIndicator(
                            progress = { exportProgress },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        )
                    }

                    exportStatusText?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Channel Strips Row (Horizontal Scroll)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Individual track channel strips
                manifest.tracks.forEach { track ->
                    ChannelStripCard(
                        track = track,
                        onTrackChange = { updated ->
                            val updatedTracks = manifest.tracks.map {
                                if (it.id == updated.id) updated else it
                            }
                            onManifestChange(manifest.copy(tracks = updatedTracks))
                        }
                    )
                }

                // Master Bus Strip
                MasterBusCard(
                    masterVolume = masterVolume,
                    onVolumeChange = { masterVolume = it },
                    bass = bassGain,
                    onBassChange = { bassGain = it },
                    mid = midGain,
                    onMidChange = { midGain = it },
                    treble = trebleGain,
                    onTrebleChange = { trebleGain = it }
                )
            }
        }
    }
}

@Composable
fun ChannelStripCard(
    track: Track,
    onTrackChange: (Track) -> Unit
) {
    Card(
        modifier = Modifier
            .width(130.dp)
            .fillMaxHeight(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = track.name,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
            Text(
                text = track.type.name,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Mute / Solo Buttons
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(
                    selected = track.mute,
                    onClick = { onTrackChange(track.copy(mute = !track.mute)) },
                    label = { Text("M", style = MaterialTheme.typography.labelSmall) }
                )
                FilterChip(
                    selected = track.solo,
                    onClick = { onTrackChange(track.copy(solo = !track.solo)) },
                    label = { Text("S", style = MaterialTheme.typography.labelSmall) }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Peak Meter Simulation
            val isClipping = track.gain > 1.2f
            Row(
                modifier = Modifier.height(70.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .fillMaxHeight(fraction = (track.gain * 0.7f).coerceIn(0.05f, 1.0f))
                        .background(if (isClipping) Color.Red else Color(0xFF4CAF50), RoundedCornerShape(2.dp))
                )
            }
            Text(
                text = "${(20.0 * kotlin.math.log10(track.gain.coerceAtLeast(0.01f).toDouble())).roundToInt()} dB",
                style = MaterialTheme.typography.labelSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Gain Fader
            Text("Gain: ${(track.gain * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
            Slider(
                value = track.gain,
                onValueChange = { onTrackChange(track.copy(gain = it)) },
                valueRange = 0.0f..1.5f
            )

            // Pan Knob / Slider
            Text(
                text = when {
                    track.pan < -0.1f -> "L ${(track.pan * -100).roundToInt()}"
                    track.pan > 0.1f -> "R ${(track.pan * 100).roundToInt()}"
                    else -> "C"
                },
                style = MaterialTheme.typography.labelSmall
            )
            Slider(
                value = track.pan,
                onValueChange = { onTrackChange(track.copy(pan = it)) },
                valueRange = -1.0f..1.0f
            )
        }
    }
}

@Composable
fun MasterBusCard(
    masterVolume: Float,
    onVolumeChange: (Float) -> Unit,
    bass: Float,
    onBassChange: (Float) -> Unit,
    mid: Float,
    onMidChange: (Float) -> Unit,
    treble: Float,
    onTrebleChange: (Float) -> Unit
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .fillMaxHeight(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "MASTER BUS",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Stereo Master Meters
            Row(
                modifier = Modifier.height(60.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .fillMaxHeight(fraction = (masterVolume * 0.75f).coerceIn(0.05f, 1.0f))
                        .background(if (masterVolume > 1.2f) Color.Red else Color(0xFF2E7D32))
                )
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .fillMaxHeight(fraction = (masterVolume * 0.75f).coerceIn(0.05f, 1.0f))
                        .background(if (masterVolume > 1.2f) Color.Red else Color(0xFF2E7D32))
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text("Vol: ${(masterVolume * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
            Slider(
                value = masterVolume,
                onValueChange = onVolumeChange,
                valueRange = 0.0f..1.5f
            )

            Divider(modifier = Modifier.padding(vertical = 4.dp))
            Text("Master 3-Band EQ", style = MaterialTheme.typography.labelSmall)

            Text("Bass", style = MaterialTheme.typography.labelSmall)
            Slider(value = bass, onValueChange = onBassChange, valueRange = 0.5f..1.5f)

            Text("Mid", style = MaterialTheme.typography.labelSmall)
            Slider(value = mid, onValueChange = onMidChange, valueRange = 0.5f..1.5f)

            Text("Treble", style = MaterialTheme.typography.labelSmall)
            Slider(value = treble, onValueChange = onTrebleChange, valueRange = 0.5f..1.5f)
        }
    }
}
