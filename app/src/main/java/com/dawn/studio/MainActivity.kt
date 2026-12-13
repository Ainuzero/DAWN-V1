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
import com.dawn.studio.ai.AiMusicDirector
import com.dawn.studio.core.project.ProjectStorage
import com.dawn.studio.core.project.UndoRedoManager
import com.dawn.studio.features.pianoroll.PianoRollScreen
import com.dawn.studio.features.projects.ProjectManagerScreen
import com.dawn.studio.features.timeline.TimelineScreen
import com.dawn.studio.model.ProjectManifest
import com.dawn.studio.model.Track
import com.dawn.studio.model.TrackType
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
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Projects", "Timeline", "Piano Roll", "AI Director")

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

                3 -> AiDirectorTab(
                    currentManifest = manifest,
                    onApplyPlan = { generated ->
                        updateManifest(generated)
                        selectedTab = 1
                    }
                )
            }
        }
    }
}

@Composable
private fun AiDirectorTab(
    currentManifest: ProjectManifest,
    onApplyPlan: (ProjectManifest) -> Unit
) {
    var bpmText by remember { mutableStateOf(currentManifest.bpm.toInt().toString()) }
    var keyText by remember { mutableStateOf(currentManifest.keySignature) }
    var mood by remember { mutableStateOf("chill") }
    var barsText by remember { mutableStateOf("4") }
    var jsonOverride by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf<String?>(null) }

    val moods = listOf("chill", "energetic", "dark", "uplifting")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("AI Music Director", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            "Generate an offline multi-track arrangement or paste an AI JSON plan.",
            style = MaterialTheme.typography.bodySmall
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    moods.forEach { m ->
                        FilterChip(
                            selected = mood == m,
                            onClick = { mood = m },
                            label = { Text(m) }
                        )
                    }
                }

                OutlinedTextField(
                    value = jsonOverride,
                    onValueChange = { jsonOverride = it },
                    label = { Text("Optional AI JSON Plan") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 6
                )

                Button(onClick = {
                    val bpm = bpmText.toDoubleOrNull() ?: currentManifest.bpm
                    val key = keyText.trim().ifEmpty { currentManifest.keySignature }
                    val bars = barsText.toIntOrNull() ?: 4
                    val plan = AiMusicDirector.compileFromJsonOrFallback(
                        json = jsonOverride.takeIf { it.isNotBlank() },
                        fallbackBpm = bpm,
                        fallbackKey = key,
                        fallbackMood = mood,
                        bars = bars
                    )
                    val newManifest = plan.toProjectManifest(
                        projectId = currentManifest.projectId,
                        title = currentManifest.title
                    )
                    statusText = "Generated ${newManifest.tracks.size} tracks (${plan.source.name})"
                    onApplyPlan(newManifest)
                }) {
                    Text("Generate & Apply to Project")
                }
            }
        }

        statusText?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}
