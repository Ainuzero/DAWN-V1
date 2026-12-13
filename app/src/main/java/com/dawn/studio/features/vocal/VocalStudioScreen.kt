package com.dawn.studio.features.vocal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dawn.studio.core.vocal.IndonesianG2p
import com.dawn.studio.core.vocal.RenderJob
import com.dawn.studio.core.vocal.RenderState
import com.dawn.studio.core.vocal.UstxCodec
import com.dawn.studio.core.vocal.VocalRenderEngine
import com.dawn.studio.model.MidiNote
import com.dawn.studio.model.Track
import com.dawn.studio.model.TrackType
import com.dawn.studio.model.VocalNote
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocalStudioScreen(
    currentTrack: Track?,
    cacheDir: File,
    onTrackUpdated: (Track) -> Unit
) {
    val vocalEngine = remember { VocalRenderEngine(cacheDir) }
    var selectedSinger by remember { mutableStateOf("Dawn Singer (Neutral F)") }
    val singers = listOf(
        "Dawn Singer (Neutral F)",
        "Dawn Vocalist (Warm M)",
        "OpenUtau Reference (JP)",
        "DiffSinger EN (Experimental)"
    )

    var lyricsInput by remember { mutableStateOf("bintang kecil di langit yang tinggi") }
    var renderJob by remember { mutableStateOf<RenderJob?>(null) }
    var vocalNotes by remember(currentTrack) {
        mutableStateOf(currentTrack?.vocalNotes ?: emptyList())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vocal Studio (Phase 6 & 7)") },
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
            // Singer selection
            Text("Singer / Voicebank", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                singers.take(2).forEach { s ->
                    FilterChip(
                        selected = selectedSinger == s,
                        onClick = { selectedSinger = s },
                        label = { Text(s.take(18)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Lyrics input & G2P convert
            Text("Lyrics Input (Indonesian G2P Supported)", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = lyricsInput,
                onValueChange = { lyricsInput = it },
                label = { Text("Enter lyrics") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val syllables = IndonesianG2p.syllabify(lyricsInput)
                    val newNotes = syllables.mapIndexed { idx, syl ->
                        val phonemes = IndonesianG2p.convertWordToPhonemes(syl)
                        VocalNote(
                            midiNote = MidiNote(
                                noteId = "voc_$idx",
                                pitch = 60 + (idx % 8),
                                startTick = (idx * 480).toLong(),
                                durationTicks = 480L,
                                velocity = 100
                            ),
                            lyricSyllable = syl,
                            phonemeSequence = phonemes,
                            singerReference = selectedSinger
                        )
                    }
                    vocalNotes = newNotes
                    currentTrack?.let {
                        onTrackUpdated(it.copy(vocalNotes = newNotes, type = TrackType.VOCAL))
                    }
                }) {
                    Text("Auto Syllables & G2P")
                }

                OutlinedButton(onClick = {
                    if (renderJob?.state == RenderState.RENDERING) {
                        vocalEngine.cancelJob(renderJob!!.jobId)
                    } else {
                        val jobId = "job_${System.currentTimeMillis()}"
                        vocalEngine.renderVocalNotesAsync(
                            jobId = jobId,
                            singer = selectedSinger,
                            bpm = 120.0,
                            vocalNotes = vocalNotes,
                            onProgress = { prog ->
                                renderJob = vocalEngine.getJob(jobId)
                            },
                            onComplete = { job ->
                                renderJob = job
                            }
                        )
                    }
                }) {
                    Text(if (renderJob?.state == RenderState.RENDERING) "Cancel Render" else "Render Vocal WAV")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Render status banner
            renderJob?.let { job ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = when (job.state) {
                            RenderState.DONE -> Color(0xFFE8F5E9)
                            RenderState.RENDERING -> Color(0xFFFFF8E1)
                            RenderState.ERROR -> Color(0xFFFFEBEE)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Status: ${job.state}", style = MaterialTheme.typography.bodyMedium)
                        if (job.state == RenderState.RENDERING) {
                            LinearProgressIndicator(
                                progress = { job.progress },
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                            )
                        }
                        job.cachedWavPath?.let { path ->
                            Text("Cached WAV: $path", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Vocal Notes (${vocalNotes.size})", style = MaterialTheme.typography.titleSmall)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                itemsIndexed(vocalNotes) { index, vNote ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Not #${index + 1}: \"${vNote.lyricSyllable}\"", style = MaterialTheme.typography.bodyMedium)
                                Text("Pitch: ${vNote.midiNote.pitch} | Fonem: ${vNote.phonemeSequence.joinToString("-")}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("Tick: ${vNote.midiNote.startTick}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
