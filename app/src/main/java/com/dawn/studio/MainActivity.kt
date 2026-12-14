package com.dawn.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dawn.studio.features.ai.AiDirectorScreen
import com.dawn.studio.core.project.ProjectStorage
import com.dawn.studio.core.project.UndoRedoManager
import com.dawn.studio.features.pianoroll.PianoRollScreen
import com.dawn.studio.features.projects.ProjectManagerScreen
import com.dawn.studio.features.timeline.TimelineScreen
import com.dawn.studio.model.ProjectManifest
import com.dawn.studio.model.Track
import com.dawn.studio.model.TrackType
import com.dawn.studio.features.about.AboutLicensesScreen
import com.dawn.studio.features.mixer.MixerScreen
import com.dawn.studio.features.vocal.VocalStudioScreen
import java.io.File
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DawnStudioShell()
            }
        }
    }

    if (showAboutDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showAboutDialog = false }) {
            Surface(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                shape = MaterialTheme.shapes.large
            ) {
                AboutLicensesScreen(onDismiss = { showAboutDialog = false })
            }
        }
    }
}

@Composable
fun DawnStudioShell() {
    val context = LocalContext.current
    val projectsDir = remember(context) { File(context.filesDir, "dawn_projects").apply { mkdirs() } }

    val initialManifest = remember {
        ProjectManifest(
            projectId = UUID.randomUUID().toString(),
            title = "New DAWN Project",
            bpm = 120.0,
            keySignature = "C",
            tracks = listOf(
                Track(
                    id = UUID.randomUUID().toString(),
                    name = "Lead Synth",
                    type = TrackType.MIDI
                )
            )
        )
    }

    val undoRedoManager = remember { UndoRedoManager(initialManifest) }
    var manifest by remember { mutableStateOf(undoRedoManager.currentState) }
    var selectedTrackId by remember { mutableStateOf(manifest.tracks.firstOrNull()?.id) }
    var showAboutDialog by remember { mutableStateOf(false) }
    val tabs = listOf("Projects", "Timeline", "Piano Roll", "Vocal", "AI Director", "Mixer")

    fun updateManifest(newManifest: ProjectManifest) {
        undoRedoManager.push(newManifest)
        manifest = newManifest
        if (selectedTrackId == null || newManifest.tracks.none { it.id == selectedTrackId }) {
            selectedTrackId = newManifest.tracks.firstOrNull()?.id
        }
    }

    fun loadManifest(loaded: ProjectManifest) {
        undoRedoManager.reset(loaded)
        manifest = loaded
        selectedTrackId = loaded.tracks.firstOrNull()?.id
    }

    fun saveCurrentManifest() {
        val file = File(projectsDir, "${manifest.projectId}.json")
        ProjectStorage.saveProject(manifest, file)
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DAWN V1 — ${manifest.title}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${manifest.bpm.toInt()} BPM • Key ${manifest.keySignature} • ${manifest.tracks.size} tracks",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            undoRedoManager.undo()?.let { restored ->
                                manifest = restored
                                if (restored.tracks.none { it.id == selectedTrackId }) {
                                    selectedTrackId = restored.tracks.firstOrNull()?.id
                                }
                            }
                        },
                        enabled = undoRedoManager.canUndo
                    ) {
                        Text("Undo")
                    }
                    OutlinedButton(
                        onClick = {
                            undoRedoManager.redo()?.let { restored ->
                                manifest = restored
                                if (restored.tracks.none { it.id == selectedTrackId }) {
                                    selectedTrackId = restored.tracks.firstOrNull()?.id
                                }
                            }
                        },
                        enabled = undoRedoManager.canRedo
                    ) {
                        Text("Redo")
                    }
                    Button(onClick = { saveCurrentManifest() }) {
                        Text("Save")
                    }
                    TextButton(onClick = { showAboutDialog = true }) {
                        Text("About")
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Text(title.take(2)) },
                        label = { Text(title, maxLines = 1) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> ProjectManagerScreen(
                    projectsDir = projectsDir,
                    currentProject = manifest,
                    onProjectSelected = { selected ->
                        loadManifest(selected)
                        selectedTab = 1
                    },
                    onSaveCurrentProject = { saveCurrentManifest() }
                )

                1 -> TimelineScreen(
                    manifest = manifest,
                    selectedTrackId = selectedTrackId,
                    onManifestChange = { updated -> updateManifest(updated) },
                    onSelectTrackForPianoRoll = { trackId ->
                        selectedTrackId = trackId
                        selectedTab = 2
                    }
                )

                2 -> {
                    val activeTrack = manifest.tracks.firstOrNull { it.id == selectedTrackId }
                        ?: manifest.tracks.firstOrNull()
                    if (activeTrack == null) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No tracks available. Add a track in Timeline first.")
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Text(
                                text = "Editing: ${activeTrack.name} (${activeTrack.type.name})",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                            PianoRollScreen(
                                notes = activeTrack.midiNotes,
                                onNotesChange = { updatedNotes ->
                                    val updatedTracks = manifest.tracks.map {
                                        if (it.id == activeTrack.id) it.copy(midiNotes = updatedNotes) else it
                                    }
                                    updateManifest(manifest.copy(tracks = updatedTracks))
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                3 -> {
                    val activeTrack = manifest.tracks.firstOrNull { it.id == selectedTrackId }
                        ?: manifest.tracks.firstOrNull()
                    VocalStudioScreen(
                        currentTrack = activeTrack,
                        cacheDir = File(context.cacheDir, "vocal_cache"),
                        onTrackUpdated = { updatedTrack ->
                            val updatedTracks = manifest.tracks.map {
                                if (it.id == updatedTrack.id) updatedTrack else it
                            }
                            updateManifest(manifest.copy(tracks = updatedTracks))
                        }
                    )
                }

                4 -> AiDirectorScreen(
                    currentManifest = manifest,
                    onApplyPlan = { generated ->
                        updateManifest(generated)
                        selectedTab = 1
                    }
                )

                5 -> MixerScreen(
                    manifest = manifest,
                    outputDir = File(context.getExternalFilesDir(null) ?: context.filesDir, "dawn_exports"),
                    onManifestChange = { updated -> updateManifest(updated) }
                )
            }
        }
    }

    if (showAboutDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showAboutDialog = false }) {
            Surface(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                shape = MaterialTheme.shapes.large
            ) {
                AboutLicensesScreen(onDismiss = { showAboutDialog = false })
            }
        }
    }
}
