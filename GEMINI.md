# GEMINI.md — DAWN V1 Agent Instructions

## Aturan Wajib
1. **Keamanan & Secrets:** Jangan pernah menaruh `GEMINI_API_KEY`, signing keystore, token, atau data sensitif ke dalam kode, log, issue, atau PR.
2. **PR-Only:** Agent tidak boleh push langsung ke `main`. Semua perubahan harus melalui branch dan Pull Request.
3. **Lisensi & Aset:** Jangan menambahkan dependency, SoundFont, model AI, atau voicebank tanpa mencatat URL repository, commit SHA/versi, dan lisensi di `THIRD_PARTY_NOTICES.md`.
4. **MIDI-First:** Fitur AI Music Director harus menghasilkan struktur/MIDI yang dapat diedit di Piano Roll, bukan hanya audio tunggal.
5. **Verifikasi:** Jangan mengklaim fitur berhasil sebelum ada bukti build/test dari GitHub Actions atau pengujian perangkat nyata.
