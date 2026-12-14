# Perbandingan dua sejarah `DAWN-V1` (2026-12-14)

## Temuan koneksi

- SSH autentik sebagai **Ainuzero** (`ssh -T git@github.com` → `Hi Ainuzero!`).
- Remote `git@github.com:Ainuzero/DAWN-V1.git` sudah ada dan bukan repo kosong.
- Dua sejarah **tidak punya common ancestor** (`git merge-base` kosong), sehingga tidak bisa
  fast-forward; pilihan aman adalah branch terpisah atau rekonsiliasi sadar.
- Lokal di-push ke branch `autopilot/local-phase0-shell`; `main` remote tidak diubah/ditimpa.

## Remote `main` (8 commit, 57 file)

| Aspek | Isi |
|---|---|
| Package / appId | `com.dawn.studio` |
| Toolchain | AGP 8.7.2, Kotlin 2.0.21, compose plugin, compileSdk 35, minSdk 26 |
| Versi | `versionName 1.0.0-alpha01` |
| Klaim komitmen | Phase 0/1, 2 CI, 3 DAW core, 4 audio, 5 AI, 6 vocal, 7 bahasa, 8 mixer/export, 9 offline, 10 security |
| Bukti build | **Belum membuktikan APK**: `android-ci.yml` dan `android-debug-apk.yml` memakai syarat `hashFiles('gradlew') != ''`, tetapi tidak ada `gradlew`/wrapper di repo; langkah test/build/upload berstatus `skipped`. Job hijau, bukan artefak hijau |
| Kekuatan | Sudah ada file engine audio, USTX, G2p Indonesia, exporter, layar vocal/mixer; workflow `uapmd-proof-build.yml` |
| Kelemahan | Tidak ada direktori `docs/adr/`, registry lisensi lengkap, data riset mentah, dan audit dependency eksternal; materi audio/vokal belum teruji build; wrapper Gradle absen |

## Branch lokal `autopilot/local-phase0-shell` (9 commit, 113 file)

| Aspek | Isi |
|---|---|
| Package / appId | `com.dawnv1.studio` |
| Toolchain | AGP 8.5.2, Kotlin 1.9.24, compose compiler 1.5.14, compileSdk 34, minSdk 24 |
| Versi | `0.1.0-phase1` |
| Cakupan jujur | Phase 0 governance + Phase 1 riset; shell data/model; tidak mengklaim audio/vokal |
| Bukti lokal | `scripts/dependency-audit.sh` PASS 13 koordinat; 5 file unit test JVM; 5 ADR; matriks lisensi/repo mentah |
| Workflow | `android-ci` memakai `gradle` CLI (Gradle 8.9 dipin di `setup-gradle`), bukan `./gradlew`; belum pernah dieksekusi di GitHub |
| Kelemahan | Belum ada engine audio, layar vocal nyata, exporter WAV; belum ada APK dari CI; butuh verifikasi compile pertama |

## Risiko tiap jalur

1. **Pertahankan remote `main` sebagai dasar**, lalu port governance/riset lokal ke atasnya dan
   perbaiki pipeline agar benar-benar menjalankan Gradle (tambahkan wrapper/perbaiki kondisi `if`).
   Menjaga sejarah fitur yang ada; pekerjaan menyatukan package dan test perlu dievaluasi.
2. **Jadikan lokal sebagai `main`** dengan force-push. 8 commit remote keluar dari `main`
   (masih tersimpan sementara di objek GitHub tetapi tidak praktis untuk dilanjutkan); hanya
   dipilih bila remote dinilai tidak dapat diselamatkan.
3. **Biarkan terpisah** sampai salah satu sejarah menghasilkan APK debug yang teruji di
   Infinix GT 30 Pro; baru lakukan rekonsiliasi berbasis bukti.

## Kriteria keputusan (sesuai blueprint)

- Build pertama yang benar-benar menghasilkan APK + checksum, bukan job berstatus hijau.
- Unit test JVM lulus pada runner JDK 17.
- Setiap dependency/aset/model/voicebank tercatat lisensinya; tidak ada bobot non-komersial dibundel.
- Klaim fitur audio/vokal hanya ditulis setelah ada bukti pemutaran/render di perangkat target.
