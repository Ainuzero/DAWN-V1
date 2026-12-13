package com.dawn.studio.features.instruments

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dawn.studio.core.audio.*

private enum class LibraryTab {
    INSTRUMENTS,
    SOUNDFONTS
}

@Composable
fun InstrumentLibraryScreen(
    instrumentManager: InstrumentManager = remember { InstrumentManager() },
    onInstrumentSelected: (InstrumentPreset) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val soundFonts by instrumentManager.soundFonts.collectAsState()
    val selectedInstrumentId by instrumentManager.selectedInstrumentId.collectAsState()

    var activeTab by remember { mutableStateOf(LibraryTab.INSTRUMENTS) }
    var searchQuery by remember { mutableStateOf("") }
    var licenseDialogTarget by remember { mutableStateOf<Pair<String, LicenseMetadata>?>(null) }
    var showAddSf2Dialog by remember { mutableStateOf(false) }

    val allPresets = remember(soundFonts) { instrumentManager.getAllAvailablePresets() }
    val filteredPresets = remember(allPresets, searchQuery) {
        if (searchQuery.isBlank()) allPresets
        else allPresets.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
        }
    }
    val activeResolution = remember(selectedInstrumentId, soundFonts) {
        instrumentManager.resolveInstrument(selectedInstrumentId)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Instrument & SoundFont Library",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )

        // Active instrument summary card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Active: ${activeResolution.preset.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${activeResolution.preset.category} • GM #${activeResolution.preset.gmProgram} • ${
                        if (activeResolution.preset.source == InstrumentSource.BUILTIN_SYNTH) "Built-in Synth" else "SoundFont (.sf2)"
                    }",
                    style = MaterialTheme.typography.bodySmall
                )
                activeResolution.warning?.let { warning ->
                    Text(
                        text = warning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Tab switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = activeTab == LibraryTab.INSTRUMENTS,
                onClick = { activeTab = LibraryTab.INSTRUMENTS },
                label = { Text("Instruments (${allPresets.size})") }
            )
            FilterChip(
                selected = activeTab == LibraryTab.SOUNDFONTS,
                onClick = { activeTab = LibraryTab.SOUNDFONTS },
                label = { Text("SoundFonts (${soundFonts.size})") }
            )
        }

        when (activeTab) {
            LibraryTab.INSTRUMENTS -> {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search instruments or categories") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredPresets, key = { it.id }) { preset ->
                        val isSelected = preset.id == selectedInstrumentId
                        InstrumentPresetCard(
                            preset = preset,
                            isSelected = isSelected,
                            onSelect = {
                                instrumentManager.selectInstrument(preset.id)
                                onInstrumentSelected(preset)
                            },
                            onInspectLicense = {
                                licenseDialogTarget = preset.name to preset.license
                            }
                        )
                    }
                }
            }

            LibraryTab.SOUNDFONTS -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { instrumentManager.verifyAllSoundFonts() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Verify All SHA-256")
                    }
                    OutlinedButton(
                        onClick = { showAddSf2Dialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Add .sf2 Package")
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(soundFonts, key = { it.id }) { pkg ->
                        SoundFontPackageCard(
                            pkg = pkg,
                            onVerify = { instrumentManager.verifySoundFont(pkg.id) },
                            onInspectLicense = { licenseDialogTarget = pkg.name to pkg.license },
                            onRemove = { instrumentManager.removeSoundFont(pkg.id) }
                        )
                    }
                }
            }
        }
    }

    licenseDialogTarget?.let { (title, license) ->
        LicenseInfoDialog(
            title = title,
            license = license,
            onDismiss = { licenseDialogTarget = null }
        )
    }

    if (showAddSf2Dialog) {
        AddSoundFontDialog(
            onDismiss = { showAddSf2Dialog = false },
            onAdd = { name, path, sha256, spdx ->
                val id = "sf2_${System.currentTimeMillis()}"
                val license = LicenseMetadata(
                    spdxId = spdx.ifBlank { "Custom" },
                    attribution = name,
                    commercialUseAllowed = true
                )
                instrumentManager.registerSoundFont(
                    SoundFontPackage(
                        id = id,
                        name = name,
                        filePath = path,
                        expectedSha256 = sha256,
                        license = license,
                        presets = listOf(
                            InstrumentPreset(
                                id = "${id}_default",
                                name = "$name (Default)",
                                category = "SoundFont",
                                gmProgram = 0,
                                source = InstrumentSource.SOUNDFONT_SF2,
                                soundFontId = id,
                                license = license
                            )
                        )
                    )
                )
                showAddSf2Dialog = false
            }
        )
    }
}

@Composable
private fun InstrumentPresetCard(
    preset: InstrumentPreset,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onInspectLicense: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = preset.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${preset.category} • GM #${preset.gmProgram} • ${preset.license.spdxId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onInspectLicense) {
                    Text("License")
                }
                Button(onClick = onSelect, enabled = !isSelected) {
                    Text(if (isSelected) "Selected" else "Select")
                }
            }
        }
    }
}

@Composable
private fun SoundFontPackageCard(
    pkg: SoundFontPackage,
    onVerify: () -> Unit,
    onInspectLicense: () -> Unit,
    onRemove: () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pkg.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = {},
                    label = { Text(pkg.status.name) }
                )
            }

            Text(
                text = pkg.filePath,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "Expected SHA-256: ${pkg.expectedSha256.take(16)}…",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace
            )

            pkg.statusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (pkg.status == SoundFontStatus.READY) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onVerify) {
                    Text("Verify")
                }
                TextButton(onClick = onInspectLicense) {
                    Text("License")
                }
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = onRemove) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun LicenseInfoDialog(
    title: String,
    license: LicenseMetadata,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("License: $title") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("SPDX: ${license.spdxId}", fontWeight = FontWeight.Medium)
                Text("Attribution: ${license.attribution}")
                Text("Commercial Use: ${if (license.commercialUseAllowed) "Allowed" else "Restricted"}")
                license.url?.let { Text("URL: $it", style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun AddSoundFontDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, path: String, sha256: String, spdx: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var path by remember { mutableStateOf("/storage/emulated/0/Documents/DAWN/SoundFonts/") }
    var sha256 by remember { mutableStateOf("") }
    var spdx by remember { mutableStateOf("CC-BY-4.0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register SoundFont (.sf2)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Package Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = path,
                    onValueChange = { path = it },
                    label = { Text("File Path (.sf2)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = sha256,
                    onValueChange = { sha256 = it },
                    label = { Text("Expected SHA-256") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = spdx,
                    onValueChange = { spdx = it },
                    label = { Text("License SPDX ID") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name.trim(), path.trim(), sha256.trim(), spdx.trim()) },
                enabled = name.isNotBlank() && path.isNotBlank()
            ) {
                Text("Register")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
