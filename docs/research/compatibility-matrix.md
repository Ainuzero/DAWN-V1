# Matriks kompatibilitas toolchain (Android / NDK / Gradle / .NET)

> Sumber: file build yang diambil 2026-12-14 (`docs/research/raw/`). Versi dapat berubah;
> verifikasi ulang sebelum spike. Kolom "DAWN shell" = aplikasi Kotlin/Compose yang dibuat di sesi ini.

## A. Shell DAWN V1 (greenfield Kotlin/Compose)

| Komponen | Versi dipakai | Alasan |
|---|---|---|
| Bahasa | Kotlin 1.9.24 | Stabil, cocok Compose compiler 1.5.14 |
| AGP | 8.5.2 | JDK 17, compileSdk 34; jalur standar CI |
| JDK build (CI) | 17 (Temurin) | AGP 8.x wajib JDK 17 |
| Host VM saat ini | JDK 11, tanpa SDK/Gradle/adb | Build = source-only; APK dibangun CI (lihat `docs/REPORT.md`) |
| compileSdk / targetSdk | 34 / 34 | Cukup untuk MVP; bukan wajib mengikuti SDK 37 UAPMD |
| minSdk | 24 (Android 7.0) | Cakupan luas; di bawah minSdk UAPMD (31) tapi bukan fork UAPMD |
| UI | Jetpack Compose Material3, Navigation-Compose | Touch-first; keputusan ADR-0001 |
| Native NDK | Tidak dipakai di MVP | ADR-0002; menambah NDK hanya saat instrument/synth native masuk |

## B. Spike UAPMD Android (jika dijalankan terpisah)

| Komponen | Versi upstream | Catatan |
|---|---|---|
| AGP | 9.4.1 (`libs.versions.toml`) | Sangat baru; pastikan runner Gradle/Android build tools mendukung |
| compileSdk / targetSdk | 37 | SdkTools 36.1; SDK 37 perlu diaccept di CI |
| minSdk | 31 | Tidak menjangkau HP lama; target DAWN awal minSdk 24 (beda proyek/spike) |
| NDK | 29.0.14206865 | CMake 4.1.2; C++23; STL `c++_shared` |
| CMake flags | ARA, MIR, BasicPitch, Demucs.cpp, Librosa.cpp, DrumScript, JSFX | Fitur berat; spike awal boleh mematikan flag non-esensial untuk mengurangi waktu build |
| Repo sibling | aap-core 0.12.2, aap-ara 0.1.2, publishToMavenLocal | Tidak ada di Maven Central; wajib checkout + publish tiap build CI |
| ABI | arm64-v8a, x86_64 | Target uji utama HP arm64 |
| Runner | ubuntu-24.04, JDK 17 | Sesuai `android.yml` upstream |
| Waktu/kuota | Belum diukur | Ukur sebagai metrik gate Phase 1; cache CPM + Gradle wajib |

## C. Spike OpenUtau Mobile (.NET MAUI)

| Komponen | Versi teramati | Catatan |
|---|---|---|
| .NET SDK | 9 (csproj `net9.0-android`); workflow canary `net10.0-android36.0` via global.json | `dotnet workload install android` wajib |
| Min Android | 21 | Lebih rendah; tapi aplikasi tidak stabil menurut README |
| Build release | AOT on, R8, per-ABI; FAQ: release 20–40 menit; workflow menambah swap 6 GB | Berat untuk free runner; debug lebih ringan |
| Native `.so` | `libworldline.so` 4 ABI sudah dikomit | Audit provenance sebelum reuse |
| Hubungan ke Kotlin | Tidak kompatibel langsung | Jalur: aplikasi terpisah / format USTX (ADR-0001, ADR-0004) |

## D. Native instrument (ruang lingkup Phase 4, belum dipakai)

| Komponen | Persyaratan | Risiko |
|---|---|---|
| FluidSynth | NDK 27.x (dok upstream), API 24+, vcpkg dependencies (oboe, libsndfile), CMake/Ninja | LGPL-2.1: dynamic linking; hindari flag dependency GPL; build arm64 dulu |
| Oboe | Prefab Android library, Apache-2.0 | Hanya bila path audio native dipakai |
| SoundFont | File `.sf2`/`.sf3` bukan kode; lisensi sampel terpisah | Jangan bundle tanpa manifest (ASSET_LICENSES.md) |

## E. Aturan kompabilitas yang dikunci

1. Jangan menganggap solusi desktop otomatis Android-compatible (OpenUtau desktop, DiffSinger training).
2. Jangan mencampur dua audio callback engine (mis. Oboe + backend UAPMD) dalam satu proses tanpa desain.
3. File proyek DAWN harus bisa dibuka meski aset hilang (referensi + checksum, bukan embedding sampel).
4. Build utama di GitHub Actions (JDK 17 untuk shell; toolchain spike tercatat terpisah), bukan mensyaratkan Android Studio di HP pengguna.
