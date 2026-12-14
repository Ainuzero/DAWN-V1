# Laporan kelayakan build (Phase 1) — bukti saat ini vs bukti yang belum ada

> Aturan blueprint: **tidak mengklaim fitur berfungsi sebelum ada build/test/demonstrasi yang
> dapat diulang.** Status di bawah memisahkan "bukti terlihat" dari "rencana spike".

## 1. Lingkungan host (cloud VM sesi ini)

Dijalankan `android-autopilot-builder/scripts/check_android_env.sh`:

| Tool | Status |
|---|---|
| git 2.34.1 | OK |
| gh 2.4.0 (lama; tanpa token) | terpasang, **belum login** |
| java OpenJDK 11.0.33 | OK (AGP 8.x butuh 17; shell dibangun di CI JDK 17) |
| gradle | MISSING |
| Android SDK / sdkmanager / ANDROID_HOME | MISSING |
| adb | MISSING |

Kesimpulan: host hanya menghasilkan **source tree**; APK tidak bisa dibangun di VM ini.
Sesuai blueprint, APK dibangun di cloud CI (GitHub Actions), dan pengguna mengunduh artifact lalu
memasang ke HP. Tidak ada klaim APK lokal.

## 2. Kandidat fondasi

### 2.1 Shell Kotlin/Compose DAWN V1 (dibuat di sesi ini)

| Item | Status bukti |
|---|---|
| Struktur Gradle, manifest, dependency versi | Ditulis di `app/`; menunggu build CI pertama |
| Unit test murni JVM (validator, SMF writer, compiler) | Ditulis di `app/src/test`; akan dijalankan `gradle testDebugUnitTest` di Actions |
| Build APK | **Belum ada bukti**; workflow `android-ci.yml` + `android-debug-apk.yml` disiapkan |
| Runtime di Infinix GT 30 Pro | **Belum ada**; menunggu APK artifact → `adb install` atau salin file |

Verifikasi yang harus dilakukan saat CI jalan: compile Kotlin sukses, test lulus, APK artifact ada,
ukuran APK dicatat, launch di HP, layar tidak crash, Credits terbuka.

### 2.2 UAPMD (engine sequencer)

Bukti yang ada: repo aktif, Android Gradle app + workflow `android.yml` upstream opt-in, deskripsi
SMF/project/WAV renderer (lihat `01-uapmd-inspection.md`).

Bukti yang belum ada untuk DAWN:

- Build APK dari commit terpilih di CI kami (fork/spike terpisah).
- Waktu build, ukuran APK, konsumsi menit free tier.
- Uji launch + SMF import + save/load + WAV di HP target.
- Audit lisensi transitif native (CPM dependencies, SDL3, Oboe, AAR).

Rencana spike (Phase 1 gate): jalankan workflow `android.yml` dengan `workflow_dispatch` pada fork;
boleh menyederhanakan flag CMake non-esensial pada spike; catat log dan ukuran; keputusan ADR diperbarui.

### 2.3 OpenUtau Mobile (vocal editor)

Bukti: Apache-2.0, .NET MAUI, USTX + DiffSinger/UTAU/Vogen, workflow canary `dev` dengan APK signed.

Bukti yang belum ada: build branch `dev` kami sendiri; stabilitas memori di HP target; audit `.so`;
pengukuran USTX round-trip. README mengingatkan tidak stabil dan masalah memori — jangan dijadikan
fondasi produksi v1 sebelum bukti stabilitas.

### 2.4 OpenUtau desktop / DiffSinger / FluidSynth / Oboe / miniaudio

- OpenUtau desktop: referensi arsitektur (MIT), bukan target Android.
- DiffSinger: Apache-2.0 kode; render neural berat → abstraksi async/cloud; tidak ada klaim on-device.
- FluidSynth: LGPL + NDK build kompleks → Phase 4, proof-build lebih dulu; jangan static-link tertutup.
- Oboe: hanya bila jalur audio native butuh.
- miniaudio: cadangan ringan, bukan engine DAW.

## 3. Matriks keputusan spike (sesuai blueprint D: bandingkan 9 metrik)

| Metrik | Shell Compose (DAWN sendiri) | UAPMD Android | OpenUtau Mobile |
|---|---|---|---|
| Build success | Menunggu CI | Ada workflow upstream; belum di-reproduksi | Ada workflow canary; berat (.NET/swap) |
| Runtime startup | Menunggu APK | Belama diuji | Tidak stabil menurut README |
| Audio output | Belum (MVP data/MIDI) | Klaim ada; perlu uji | Ada (vocal focus) |
| MIDI import/playback | Data model + SMF writer MVP; playback menyusul | Klaim SMF import | Fokus USTX vocal, bukan sequencer umum |
| Save/reopen | JSON repo + test | Format `.uapmdz` klaim ada | `.ustx` + autosave |
| Memory | Ringan diharapkan | Native C++ berat | Catatan masalah memori resmi |
| License burden | Rendah (Apache/MIT deps) | MIT inti + audit native | Apache-2.0 + audit `.so` |
| Build duration / APK size | Cepat diharapkan | Berat (NDK/CMake) | Berat (.NET AOT) |
| Touch usability Compose | native Compose, touch-first | SDL/ImGui/SurfaceView campuran | MAUI XAML; belum diuji |

## 4. Gate Phase 1 (kriteria lulus sebelum lanjut Phase 2 penuh)

- [ ] Satu workflow CI shell hijau (compile + unit test + artifact debug APK) — disiapkan, belum jalan.
- [ ] Spike UAPMD: minimal 1 run workflow terdokumentasi (atau keputusan tertunda dengan alasan kuota/bangunan).
- [ ] Spike OpenUtau Mobile: struktur branch `dev` dipetakan; keputusan integrasi tercatat ADR.
- [ ] ADR-0001 diperbarui dengan bukti, bukan preferensi subjektif.

## 5. Catatan kejujuran

Dokumen ini bukan sertifikasi fitur. Tidak ada klaim playback audio, synthesizer, atau vocal rendering
pada tahap ini. Yang tersedia sejauh ini: governance, riset ber-SHA, model data + validasi + compiler
MIDI deterministik yang teruji di unit test, dan workflow build yang menunggu secret/eksekusi CI.
