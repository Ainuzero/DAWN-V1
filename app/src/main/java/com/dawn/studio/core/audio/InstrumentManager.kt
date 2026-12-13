package com.dawn.studio.core.audio

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

/**
 * License metadata for built-in synth presets and external SoundFont (.sf2) packages.
 */
data class LicenseMetadata(
    val spdxId: String,
    val attribution: String,
    val commercialUseAllowed: Boolean = true,
    val url: String? = null
)

enum class InstrumentSource {
    BUILTIN_SYNTH,
    SOUNDFONT_SF2
}

enum class SoundFontStatus {
    READY,
    MISSING,
    CHECKSUM_MISMATCH,
    INVALID_FORMAT,
    UNVERIFIED
}

data class InstrumentPreset(
    val id: String,
    val name: String,
    val category: String,
    val gmProgram: Int,
    val source: InstrumentSource,
    val soundFontId: String? = null,
    val license: LicenseMetadata
)

data class SoundFontPackage(
    val id: String,
    val name: String,
    val filePath: String,
    val expectedSha256: String,
    val actualSha256: String? = null,
    val sizeBytes: Long = 0L,
    val status: SoundFontStatus = SoundFontStatus.UNVERIFIED,
    val statusMessage: String? = null,
    val license: LicenseMetadata,
    val presets: List<InstrumentPreset> = emptyList()
)

data class InstrumentResolution(
    val preset: InstrumentPreset,
    val usedFallback: Boolean,
    val warning: String? = null
)

/**
 * Manages built-in synth presets and optional SoundFont (.sf2) packages with
 * SHA-256 checksum verification, license metadata, and graceful missing-file handling.
 */
class InstrumentManager(
    initialSoundFonts: List<SoundFontPackage> = defaultSampleSoundFonts()
) {
    private val builtinLicense = LicenseMetadata(
        spdxId = "Apache-2.0",
        attribution = "DAWN Studio Built-in Synth Engine",
        commercialUseAllowed = true,
        url = "https://www.apache.org/licenses/LICENSE-2.0"
    )

    private val _builtinPresets: List<InstrumentPreset> = listOf(
        InstrumentPreset("builtin_grand_piano", "DAWN Grand Piano", "Keys", 0, InstrumentSource.BUILTIN_SYNTH, null, builtinLicense),
        InstrumentPreset("builtin_epiano", "Warm Electric Piano", "Keys", 4, InstrumentSource.BUILTIN_SYNTH, null, builtinLicense),
        InstrumentPreset("builtin_analog_bass", "Sub Analog Bass", "Bass", 38, InstrumentSource.BUILTIN_SYNTH, null, builtinLicense),
        InstrumentPreset("builtin_pluck_lead", "Crystal Pluck Lead", "Synth", 80, InstrumentSource.BUILTIN_SYNTH, null, builtinLicense),
        InstrumentPreset("builtin_warm_pad", "Tape Warm Pad", "Pad", 89, InstrumentSource.BUILTIN_SYNTH, null, builtinLicense),
        InstrumentPreset("builtin_strings", "Studio Ensemble Strings", "Strings", 48, InstrumentSource.BUILTIN_SYNTH, null, builtinLicense),
        InstrumentPreset("builtin_drum_kit", "Standard Studio Kit", "Drums", 128, InstrumentSource.BUILTIN_SYNTH, null, builtinLicense)
    )

    private val _soundFonts = MutableStateFlow(initialSoundFonts)
    val soundFonts: StateFlow<List<SoundFontPackage>> = _soundFonts.asStateFlow()

    private val _selectedInstrumentId = MutableStateFlow(_builtinPresets.first().id)
    val selectedInstrumentId: StateFlow<String> = _selectedInstrumentId.asStateFlow()

    fun getBuiltinPresets(): List<InstrumentPreset> = _builtinPresets

    fun getAllAvailablePresets(): List<InstrumentPreset> {
        val readySfPresets = _soundFonts.value
            .filter { it.status == SoundFontStatus.READY }
            .flatMap { it.presets }
        return _builtinPresets + readySfPresets
    }

    fun selectInstrument(instrumentId: String) {
        _selectedInstrumentId.value = instrumentId
    }

    /**
     * Resolves an instrument reference (e.g., from Track.instrumentOrSingerRef).
     * Gracefully falls back to a built-in synth preset if the referenced SoundFont
     * is missing, corrupted, or fails SHA-256 verification.
     */
    fun resolveInstrument(instrumentRef: String?): InstrumentResolution {
        if (instrumentRef.isNullOrBlank()) {
            return InstrumentResolution(
                preset = _builtinPresets.first(),
                usedFallback = false
            )
        }

        _builtinPresets.find { it.id == instrumentRef }?.let {
            return InstrumentResolution(preset = it, usedFallback = false)
        }

        for (sf in _soundFonts.value) {
            val match = sf.presets.find { it.id == instrumentRef }
            if (match != null) {
                return if (sf.status == SoundFontStatus.READY) {
                    InstrumentResolution(preset = match, usedFallback = false)
                } else {
                    InstrumentResolution(
                        preset = _builtinPresets.first(),
                        usedFallback = true,
                        warning = "SoundFont '${sf.name}' unavailable (${sf.status.name}); using built-in synth fallback."
                    )
                }
            }
        }

        return InstrumentResolution(
            preset = _builtinPresets.first(),
            usedFallback = true,
            warning = "Instrument '$instrumentRef' not found; using built-in synth fallback."
        )
    }

    fun registerSoundFont(pkg: SoundFontPackage) {
        val verified = verifySoundFontPackage(pkg)
        _soundFonts.value = _soundFonts.value.filterNot { it.id == pkg.id } + verified
    }

    fun removeSoundFont(id: String) {
        _soundFonts.value = _soundFonts.value.filterNot { it.id == id }
        if (_selectedInstrumentId.value.startsWith("${id}_")) {
            _selectedInstrumentId.value = _builtinPresets.first().id
        }
    }

    fun verifySoundFont(id: String): SoundFontPackage? {
        val current = _soundFonts.value.find { it.id == id } ?: return null
        val updated = verifySoundFontPackage(current)
        _soundFonts.value = _soundFonts.value.map { if (it.id == id) updated else it }
        return updated
    }

    fun verifyAllSoundFonts() {
        _soundFonts.value = _soundFonts.value.map { verifySoundFontPackage(it) }
    }

    /**
     * Verifies a SoundFont (.sf2) file's existence, RIFF/sfbk header, and SHA-256 checksum
     * without throwing on missing or unreadable files.
     */
    fun verifySoundFontPackage(pkg: SoundFontPackage): SoundFontPackage {
        val file = File(pkg.filePath)
        if (!file.exists() || !file.isFile) {
            return pkg.copy(
                actualSha256 = null,
                sizeBytes = 0L,
                status = SoundFontStatus.MISSING,
                statusMessage = "File not found at ${pkg.filePath}. Built-in synth fallback active."
            )
        }

        return try {
            if (!hasValidSf2Header(file)) {
                return pkg.copy(
                    actualSha256 = null,
                    sizeBytes = file.length(),
                    status = SoundFontStatus.INVALID_FORMAT,
                    statusMessage = "Invalid SF2 header (expected RIFF/sfbk)."
                )
            }

            val actualHash = computeSha256(file)
            val expectedNormalized = pkg.expectedSha256.trim().lowercase()
            val matches = expectedNormalized.isNotEmpty() && actualHash == expectedNormalized

            pkg.copy(
                actualSha256 = actualHash,
                sizeBytes = file.length(),
                status = if (matches) SoundFontStatus.READY else SoundFontStatus.CHECKSUM_MISMATCH,
                statusMessage = if (matches) {
                    "Verified SHA-256 (${file.length() / 1024} KB)"
                } else {
                    "SHA-256 mismatch: expected ${expectedNormalized.take(12)}…, got ${actualHash.take(12)}…"
                }
            )
        } catch (e: Exception) {
            pkg.copy(
                actualSha256 = null,
                status = SoundFontStatus.MISSING,
                statusMessage = "Unable to read SoundFont: ${e.message ?: "I/O error"}"
            )
        }
    }

    private fun hasValidSf2Header(file: File): Boolean {
        if (file.length() < 12L) return false
        val header = ByteArray(12)
        FileInputStream(file).use { input ->
            val read = input.read(header)
            if (read < 12) return false
        }
        val riff = String(header, 0, 4, Charsets.US_ASCII)
        val sfbk = String(header, 8, 4, Charsets.US_ASCII)
        return riff == "RIFF" && sfbk == "sfbk"
    }

    private fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(8192)
        FileInputStream(file).use { input ->
            var bytesRead = input.read(buffer)
            while (bytesRead != -1) {
                digest.update(buffer, 0, bytesRead)
                bytesRead = input.read(buffer)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    companion object {
        fun defaultSampleSoundFonts(): List<SoundFontPackage> = listOf(
            SoundFontPackage(
                id = "sf2_generaluser_gs",
                name = "GeneralUser GS (Optional)",
                filePath = "/storage/emulated/0/Documents/DAWN/SoundFonts/GeneralUser_GS.sf2",
                expectedSha256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
                status = SoundFontStatus.MISSING,
                statusMessage = "Optional SoundFont not installed; built-in synth active.",
                license = LicenseMetadata(
                    spdxId = "Custom-Permissive",
                    attribution = "S. Christian Collins (GeneralUser GS)",
                    commercialUseAllowed = true,
                    url = "https://schristiancollins.com/generaluser.php"
                ),
                presets = listOf(
                    InstrumentPreset(
                        id = "sf2_generaluser_gs_piano",
                        name = "GS Concert Grand",
                        category = "Keys",
                        gmProgram = 0,
                        source = InstrumentSource.SOUNDFONT_SF2,
                        soundFontId = "sf2_generaluser_gs",
                        license = LicenseMetadata(
                            spdxId = "Custom-Permissive",
                            attribution = "S. Christian Collins (GeneralUser GS)",
                            commercialUseAllowed = true,
                            url = "https://schristiancollins.com/generaluser.php"
                        )
                    )
                )
            )
        )
    }
}
