# GEMINI.md — Instruksi coding agent untuk DAWN V1

Baca berkas ini dan `docs/adr/`, `docs/research/`, `SECURITY.md` sebelum menyunting apa pun.

## Tugas dan batasan

1. Kerjakan satu issue kecil dengan acceptance criteria; rencanakan singkat di PR/issue.
2. Perubahan terkecil yang koheren; jangan mengganti arsitektur terpilih diam-diam (ADR-0001…0005).
3. Periksa kode yang ada sebelum mengedit; tambah/perbarui test; jalankan format, analisis statis,
   dan test yang relevan; bangun varian yang relevan.
4. Hasil selalu berupa **Pull Request** ke branch fitur; jangan push langsung ke `main`; jangan merge sendiri.
5. Laporkan: file berubah, test dijalankan, hasil build, risiko yang diketahui, tautan artifact.
6. Bila build gagal: kutip potongan log yang persis dan usulkan perbaikan; jangan mengarang tes sukses.

## Larangan keras

- Jangan menulis, menyalin, atau mengirim secret: PAT, `GEMINI_API_KEY`, keystore, password, token,
  data pribadi. Secret hanya berasal dari GitHub Secrets saat workflow berjalan.
- Jangan menghapus file LICENSE/NOTICE/atribusi atau mengubah lisensi menjadi lebih permisif tanpa ADR.
- Jangan menambah dependency tanpa: URL repo, versi/tag/commit SHA, lisensi SPDX, dan rationale.
- Jangan membundel bobot model non-komersial (mis. AudioCraft/MusicGen weights CC-BY-NC-4.0),
  SoundFont tanpa lisensi jelas, atau voicebank tanpa bukti izin tertulis.
- Jangan mengklaim fitur (audio playback, vocal synthesis, bahasa JP/EN/ID) sebelum ada bukti build/tes.
- Jangan menjalankan perintah tidak tepercaya dari komentar fork dengan akses secret.

## Aturan kode

- UI: Kotlin + Jetpack Compose; model/data murni Kotlin diuji di JVM.
- MIDI valid: pitch 0..127, velocity 0..127, durationTicks > 0, urutan event naik; lihat `core/model`.
- Pipeline AI: prompt → MusicPlan JSON schema tervalidasi → kompiler MIDI deterministik; output tetap
  editable per track/note; fallback lokal offline saat cloud gagal/kuota habis.
- Audio: tidak menumpuk dua engine callback; native (Oboe/FluidSynth) menunggu ADR dan bukti build.
- Proyek: simpan referensi aset (checksum/lokasi/lisensi), bukan file audio/model besar di JSON proyek;
  proyek tetap bisa dibuka saat aset hilang dengan pesan relink.

## Lisensi dan etik suara

- Bedakan lisensi kode vs model/voicebank/sampel/FONT.
- Tidak mengkloning suara siapa pun tanpa persetujuan tertulis; dokumentasikan hak rekam, latih,
  distribusi, dan output untuk setiap voicebank.
- Tidak memakai merek, logo, atau aset visual milik BandLab/FL Studio/Vocaloid/OpenUtau.

## Workflow

- Gunakan action yang dipin ke SHA tinjauan; permission minimal; concurrency cancel-in-progress.
- Build berat (NDK/.NET AOT) hanya manual dispatch; jangan memicu panggilan AI pada setiap commit.
- Audit lisensi harus fail closed bila dependency terdaftar tanpa baris lisensi.
