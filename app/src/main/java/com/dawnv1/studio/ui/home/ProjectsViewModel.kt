package com.dawnv1.studio.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.dawnv1.studio.core.model.Marker
import com.dawnv1.studio.core.model.ProjectManifest
import com.dawnv1.studio.core.model.TimeSignature
import com.dawnv1.studio.core.model.Track
import com.dawnv1.studio.core.model.TrackType
import com.dawnv1.studio.core.project.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class ProjectsViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = ProjectRepository(app.filesDir)

    private val _uiState = MutableStateFlow(ProjectsUiState())
    val uiState: StateFlow<ProjectsUiState> = _uiState.asStateFlow()

    init { refresh() }

    fun newProject(title: String) {
        val now = System.currentTimeMillis().toString()
        val manifest = ProjectManifest(
            projectId = UUID.randomUUID().toString(),
            title = title.ifBlank { "Proyek tanpa judul" },
            tempoBpm = 120,
            timeSignature = TimeSignature(),
            tracks = listOf(
                Track(trackId = "t-lead", name = "Lead", type = TrackType.MIDI),
                Track(trackId = "t-bass", name = "Bass", type = TrackType.MIDI),
                Track(trackId = "t-vocal", name = "Vocal", type = TrackType.VOCAL),
            ),
            markers = listOf(Marker(0, "Intro", "Intro")),
            createdAt = now,
            updatedAt = now,
        )
        val result = repository.save(manifest)
        _uiState.value = _uiState.value.copy(
            message = result.fold(
                onSuccess = { "Proyek tersimpan di penyimpanan privat aplikasi" },
                onFailure = { "Validasi gagal: ${it.message}" },
            ),
        )
        refresh()
    }

    private fun refresh() {
        _uiState.value = _uiState.value.copy(projects = repository.list())
    }
}

data class ProjectsUiState(
    val projects: List<ProjectManifest> = emptyList(),
    val message: String? = null,
)
