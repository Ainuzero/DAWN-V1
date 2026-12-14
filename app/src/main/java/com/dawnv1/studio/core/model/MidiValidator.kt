package com.dawnv1.studio.core.model

/**
 * Validasi data MIDI sebelum ditulis ke proyek, file SMF, atau dikirim renderer.
 * Aturan blueprint: pitch 0..127, event berurutan, durasi > 0, velocity sah,
 * ukuran/skema terjaga. Overlap per channel adalah peringatan, bukan error keras.
 */
object MidiValidator {

    const val SEVERITY_ERROR = "error"
    const val SEVERITY_WARNING = "warning"

    data class Issue(val severity: String, val message: String)

    data class Result(val issues: List<Issue>) {
        val hasError: Boolean get() = issues.any { it.severity == SEVERITY_ERROR }
        val errors: List<Issue> get() = issues.filter { it.severity == SEVERITY_ERROR }
        val warnings: List<Issue> get() = issues.filter { it.severity == SEVERITY_WARNING }
    }

    fun validateNote(note: MidiNote, issues: MutableList<Issue>, label: String = note.noteId) {
        if (note.pitch !in 0..127) {
            issues += Issue(SEVERITY_ERROR, "$label: pitch ${note.pitch} di luar 0..127")
        }
        if (note.velocity !in 1..127) {
            issues += Issue(SEVERITY_ERROR, "$label: velocity ${note.velocity} di luar 1..127")
        }
        if (note.durationTicks <= 0) {
            issues += Issue(SEVERITY_ERROR, "$label: durationTicks harus > 0")
        }
        if (note.startTick < 0) {
            issues += Issue(SEVERITY_ERROR, "$label: startTick negatif (${note.startTick})")
        }
        if (note.channel !in 0..15) {
            issues += Issue(SEVERITY_ERROR, "$label: channel ${note.channel} di luar 0..15")
        }
    }

    /** Validasi satu klip/daftar note: rentang, urutan naik, dan overlap ringan. */
    fun validateNotes(notes: List<MidiNote>): Result {
        val issues = mutableListOf<Issue>()
        notes.forEach { validateNote(it, issues) }

        val sorted = notes.sortedBy { it.startTick }
        if (sorted.map { it.noteId } != notes.map { it.noteId } && notes.isNotEmpty()) {
            issues += Issue(SEVERITY_WARNING, "Urutan note tidak menaik; akan diurutkan saat compile")
        }
        for (i in 1 until sorted.size) {
            val prev = sorted[i - 1]
            val cur = sorted[i]
            if (cur.channel == prev.channel &&
                cur.startTick < prev.startTick + prev.durationTicks &&
                cur.startTick != prev.startTick
            ) {
                issues += Issue(
                    SEVERITY_WARNING,
                    "Overlap ringan: ${prev.noteId} dan ${cur.noteId} di channel ${cur.channel}"
                )
            }
        }
        return Result(issues)
    }

    fun validateProject(project: ProjectManifest): Result {
        val issues = mutableListOf<Issue>()
        if (project.tempoBpm !in 20..320) {
            issues += Issue(SEVERITY_ERROR, "tempoBpm ${project.tempoBpm} di luar 20..320")
        }
        if (project.timeSignature.numerator !in 1..32 || project.timeSignature.denominator !in listOf(1, 2, 4, 8, 16)) {
            issues += Issue(SEVERITY_ERROR, "timeSignature tidak valid")
        }
        project.tracks.forEach { track ->
            track.clips.forEach { clip ->
                val r = validateNotes(clip.notes)
                issues += r.issues.map {
                    it.copy(message = "[${track.name}/${clip.name}] ${it.message}")
                }
            }
        }
        return Result(issues)
    }
}
