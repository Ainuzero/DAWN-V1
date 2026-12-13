package com.dawn.studio.features.projects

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dawn.studio.core.project.ProjectStorage
import com.dawn.studio.model.ProjectManifest
import com.dawn.studio.model.Track
import com.dawn.studio.model.TrackType
import java.io.File
import java.util.UUID

@Composable
fun ProjectManagerScreen(
    projectsDir: File,
    currentProject: ProjectManifest,
    onProjectSelected: (ProjectManifest) -> Unit,
    onSaveCurrentProject: () -> Unit,
    modifier: Modifier = Modifier
) {
    var savedProjects by remember { mutableStateOf<List<ProjectManifest>>(emptyList()) }
    var newTitle by remember { mutableStateOf("") }
    var newBpm by remember { mutableStateOf("120") }
    var newKey by remember { mutableStateOf("C") }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    fun refreshProjects() {
        savedProjects = ProjectStorage.listProjects(projectsDir).sortedBy { it.title.lowercase() }
    }

    LaunchedEffect(projectsDir) {
        refreshProjects()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Projects", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Active: ${currentProject.title} (${currentProject.bpm.toInt()} BPM, ${currentProject.keySignature})",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(onClick = {
                onSaveCurrentProject()
                refreshProjects()
                statusMessage = "Saved '${currentProject.title}'"
            }) {
                Text("Save Current")
            }
        }

        statusMessage?.let { msg ->
            Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("New Project", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.weight(2f)
                    )
                    OutlinedTextField(
                        value = newBpm,
                        onValueChange = { newBpm = it },
                        label = { Text("BPM") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = newKey,
                        onValueChange = { newKey = it },
                        label = { Text("Key") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    onClick = {
                        val title = newTitle.trim().ifEmpty { "Untitled Project" }
                        val bpm = newBpm.toDoubleOrNull()?.coerceIn(40.0, 240.0) ?: 120.0
                        val key = newKey.trim().ifEmpty { "C" }
                        val projectId = UUID.randomUUID().toString()
                        val created = ProjectManifest(
                            projectId = projectId,
                            title = title,
                            bpm = bpm,
                            keySignature = key,
                            tracks = listOf(
                                Track(
                                    id = UUID.randomUUID().toString(),
                                    name = "Lead Synth",
                                    type = TrackType.MIDI
                                )
                            )
                        )
                        val file = File(projectsDir, "$projectId.json")
                        ProjectStorage.saveProject(created, file)
                        onProjectSelected(created)
                        newTitle = ""
                        refreshProjects()
                        statusMessage = "Created '$title'"
                    }
                ) {
                    Text("Create & Open")
                }
            }
        }

        Text("Saved Local Projects (${savedProjects.size})", style = MaterialTheme.typography.titleMedium)

        if (savedProjects.isEmpty()) {
            Text(
                "No saved projects yet. Create one above or save the current project.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(savedProjects, key = { it.projectId }) { project ->
                    val isCurrent = project.projectId == currentProject.projectId
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = if (isCurrent) {
                            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        } else {
                            CardDefaults.cardColors()
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(project.title, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${project.bpm.toInt()} BPM • Key ${project.keySignature} • ${project.tracks.size} tracks",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    onProjectSelected(project)
                                    statusMessage = "Opened '${project.title}'"
                                }) {
                                    Text(if (isCurrent) "Reload" else "Open")
                                }
                                OutlinedButton(onClick = {
                                    val file = File(projectsDir, "${project.projectId}.json")
                                    if (file.exists()) file.delete()
                                    refreshProjects()
                                    statusMessage = "Deleted '${project.title}'"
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
