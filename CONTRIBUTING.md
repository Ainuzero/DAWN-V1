# Contributing ke DAWN V1

## Alur kerja

1. Fork (bila repo publik) atau buat branch fitur dari `main`.
2. Satu perubahan koheren per PR; gunakan conventional commits:
   `feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `ci:`, `chore:`.
3. Tambah/perbarui unit test untuk perubahan logika; jalankan `gradle :app:testDebugUnitTest`.
4. Pastikan tidak ada secret (lihat `SECURITY.md`) dan file lisensi tetap ada.
5. Isi `PULL_REQUEST_TEMPLATE.md`; jangan self-merge tanpa review yang disyaratkan pemilik.

## Standar teknis

- Kotlin + Jetpack Compose; paket di bawah `com.dawnv1.studio`; model murni Kotlin agar bisa diuji JVM.
- Data MIDI divalidasi `core/model/MidiValidator.kt` sebelum dipakai renderer/komposer.
- Dependsikan library baru hanya bila ada URL repo, versi/commit, lisensi SPDX, dan rationale.
- Aset visual bersifat netral: tidak memakai logo/ merek BandLab, FL Studio, Vocaloid, OpenUtau, dsb.
- Aset suara/SoundFont/model/voicebank tidak ditambahkan ke kode tanpa baris di registry lisensi.

## Dokumen yang diperbarui saat berubah

- Dependency/aset/model/voicebank → `DEPENDENCIES.md`, `ASSET_LICENSES.md`, `MODEL_LICENSES.md`, `VOICEBANK_LICENSES.md`.
- Keputusan arsitektur baru → file ADR baru di `docs/adr/`.
- Status gate dan hasil build → `docs/REPORT.md`.

## Penjujuran teknis

Jangan mengklaim fitur berfungsi tanpa build/test/demonstrasi yang dapat diulang. Laporkan kegagalan
build dengan kutipan log, bukan menyembunyikannya. Status dukungan bahasa/JP/EN/ID dan ketersediaan
voicebank ditulis apa adanya.
