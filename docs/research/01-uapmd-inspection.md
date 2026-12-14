# Riset 01 — UAPMD (kandidat engine/sequencer DAW)

> Tanggal inspeksi: 2026-12-14 (WIB). Sumber: GitHub REST API + file mentah yang disimpan di
> `docs/research/raw/`. Semua angka commit harus diverifikasi ulang saat spike build (ADR-0001).

## 1. Identitas repo

| Item | Nilai |
|---|---|
| URL | https://github.com/atsushieno/uapmd |
| Default branch | `main` |
| Commit SHA (terperiksa) | `56bc1b9e5b9c40af7a032cfb085e87eb3cd10b6b` |
| Commit date | 2026-12-13T13:59:51Z |
| Pushed at | 2026-12-13T14:00:12Z (aktif) |
| License (repo root) | **MIT** (`LICENSE`, Copyright (c) 2024-2026 Atsushi Eno) |
| Bahasa utama | C++ (core) + Kotlin/Java (Android app) |
| Deskripsi resmi | "MIDI 2.0 native audio plugin hosting and DAW sequencer engine libraries" |

Catatan lisensi: README menyatakan inti MIT; modul opt-in tertentu (mis. ARA support,
`aap-ara`) berlisensi Apache-2.0. Setiap dependency transitif dan file native harus diaudit
ulang (lihat `docs/research/license-matrix.md`).

## 2. Klaim kemampuan (dari README `uapmd-README.md`)

- Sequencer engine lintas platform: Android, Linux, iOS, desktop, web (wasm).
- Import Standard MIDI File (SMF) sebagai clip atau split per-track; MIDI 2.0 clips.
- Project save/load (format `.uapmdz`).
- Audio clip recording; offline WAV renderer (`uapmd-apply` merender `.uapmdz` ke WAV tanpa GUI).
- Plugin hosting AAP di Android; track freezing, latency compensation, DAG, plugin scan.
- Proof-of-concept aplikasi `uapmd-app` (desktop / Android / iOS / web).
- Autosave/Recovery di Android (checkpoint periodik, menu Project → Load from autosave).

Klaim ini **belum diverifikasi build/run** untuk DAWN; statusnya "klaim upstream", bukan bukti DAWN.

## 3. Bukti struktur Android (path `android/`)

Berdasarkan tree `docs/research/raw/uapmd-tree.txt`:

- `android/settings.gradle.kts` — `rootProject.name = "uapmd"`, `include(":app")`;
  repository `mavenLocal()`, `google()`, `mavenCentral()`; plugin foojay toolchains resolver.
- `android/app/build.gradle.kts`:
  - `namespace = "dev.atsushieno.uapmd"`, `applicationId = "dev.atsushieno.uapmd"`
  - `compileSdk = 37`, `targetSdk = 37`, `minSdk = 31`
  - `ndkVersion = "29.0.14206865"`; `externalNativeBuild cmake` path `src/main/cpp/CMakeLists.txt`,
    CMake `version = "4.1.2"`, `cppFlags -std=c++23 -fexceptions`, `ANDROID_STL=c++_shared`
  - ABI filter: `arm64-v8a`, `x86_64`
  - Argumen CMake: `UAPMD_ENABLE_ARA=ON`, `MIR=ON`, `BASIC_PITCH=ON`, `DEMUCS_CPP=ON`,
    `LIBROSA_CPP=ON`, `DRUM_SCRIPT=ON`, `JSFX=ON`; `AAP_DIR`; CPM cache
  - Dependency: `androidx.core-ktx`, `appcompat`, `startup-runtime`, `material`,
    `files("../external/SDL3-3.4.0.aar")`, `androidaudioplugin` 0.12.2 (+manager, +ara 0.1.2),
    `oboe` 1.11.0
  - Java compatibility 11 (host native C++ tetap butuh toolchain NDK)
- `android/gradle/libs.versions.toml`: `agp = "9.4.1"`, `androidSdkTools = "36.1"`.
- `android/.gitmodules`: submodule `external/uapmd` (core) dan `external/aap-core`;
  README Android juga membutuhkan `external/aap-ara` (di-checkout terpisah, bukan di gitmodules ini).
- Manifest: permission `RECORD_AUDIO`; `AudioPluginClientInitializer` via androidx.startup;
  `attribution audioPlayback`; activity fullscreen; receiver untuk JS automation.
- Native: `android/app/src/main/cpp/` (CMake) + SDL3 AAR di `android/external/SDL3-3.4.0.aar`.

## 4. Bukti CI upstream (`docs/research/raw/uapmd-android.yml`)

Workflow `build android` **opt-in** (`workflow_call` / `workflow_dispatch`), bukan dijalankan tiap push:

- Runner `ubuntu-24.04`; JDK 17 temurin.
- `actions/checkout@v6` dengan `submodules: recursive`.
- Checkout eksplisit `atsushieno/aap-core` → `android/external/aap-core` dan
  `atsushieno/aap-ara` → `android/external/aap-ara` (ref dapat diinput).
- Cache Gradle dan cache CPM (`~/.cache/CPM/uapmd`).
- `cd android/external/aap-core && ./gradlew publishToMavenLocal`
- `cd android/external/aap-ara && :androidaudioplugin-ara:publishToMavenLocal`
- `cd android && ./gradlew assembleDebug bundleRelease` (env `CPM_SOURCE_CACHE`)
- Release bundle ditandatangani dengan secrets `SIGNING_KEY_BASE64 / SIGNING_KEY_ALIAS /
  SIGNING_KEY_STORE_PASSWORD / SIGNING_KEY_PASSWORD`; artifacts upload `build-android`;
  log kegagalan (reports, outputs, `.cxx`) diupload saat gagal.

Implikasi: proof-of-build Android UAPMD butuh NDK 29 + CMake 4.1 + CPM dependency download
+ dua repo sibling yang dipublish ke mavenLocal. Bukan build Gradle ringan.

## 5. Penilaian awal (bukan keputusan final)

| Kriteria | Temuan |
|---|---|
| Lisensi kode | MIT (inti); modul Apache-2.0; native dependency harus diaudit |
| Kesiapan build Android | Ada workflow upstream, tapi berat: NDK, CMake C++23, submodule + sibling repo |
| Fitur inti DAW | SMF import, project save/load, offline WAV renderer (klaim upstream) |
| Beban integrasi | Tinggi kalau dijadikan fondasi UI DAWN; UI upstream berbasis SDL/ImGui + SurfaceView |
| Kesesuaian free CI | Mungkin, tapi konsumsi menit tinggi (NDK/CMake/CPM cache) dan perlu diperhitungkan kuota |
| Rekomendasi | **Spike terpisah** (ADR-0001), jangan merge buta ke shell Compose DAWN V1 |

## 6. Langkah spike berikutnya (belum dijalankan di sesi ini)

1. Fork/pin `atsushieno/uapmd` pada SHA di atas setelah token GitHub tersedia.
2. Jalankan `android.yml` lewat `workflow_dispatch` di runner publik; simpan log durasi,
   ukuran APK, dan konsumsi menit.
3. Pasang debug APK di Infinix GT 30 Pro; uji launch, import SMF contoh, save/load, WAV render.
4. Catat hasil di `docs/research/build-feasibility-report.md` dan perbarui ADR-0001 dengan bukti.
