# Riset 02 — OpenUtau Mobile (kandidat vocal editor Android terpisah)

> Tanggal inspeksi: 2026-12-14. File mentah: `docs/research/raw/om-*.yml`, `om-csproj-mobile`,
> `om-README.md`.

## 1. Identitas repo

| Item | Nilai |
|---|---|
| URL | https://github.com/vocoder712/OpenUtauMobile |
| Default branch (API) | `master` (README: **legacy**; pengembangan aktif di `dev`) |
| SHA `master` | `11a8cf62bbaec7c8317a228121318be2a0c3d73d` (2026-12-04T14:49:41Z) |
| Pushed at | 2026-12-05T15:18:14Z |
| License | **Apache-2.0** (`LICENSE.txt`) |
| Stack | **.NET 9 MAUI** (`OpenUtauMobile.sln`, `OpenUtauMobile/OpenUtauMobile.csproj`), C#/XAML |
| ApplicationId | `pers.vocoder712.openutaumobile`; versi aplikasi 1.1.7 (csproj) |
| Status resmi README | "currently very unstable … memory management issues may occur frequently. Remember to save often"; file recovery `.autosave.ustx` |

README secara eksplisit: **V2 rewrite in progress**, `master` legacy, aktif di `dev`;
nightly tersedia via nightly.link dari workflow `main` branch `dev`.

## 2. Struktur dan target build

- Solution: `OpenUtauMobile.sln`; project `OpenUtauMobile` (`UseMaui=true`, `SingleProject=true`).
- `TargetFrameworks`: `net9.0-android; net9.0-ios`; di Windows tambahan `net9.0-windows...`.
- SupportedOSPlatformVersion Android: **21.0**; iOS 15.0.
- Reference project: `../OpenUtau.Core/OpenUtau.Core.csproj` dan
  `../OpenUtau.Plugin.Builtin/OpenUtau.Plugin.Builtin.csproj` (patch OpenUtau desktop core).
- Native: prebuilt `libworldline.so` untuk `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`
  di `Platforms/Android/Lib/` (binary sudah dikomit; provenance build-nya harus ditanyakan/ditelusuri).
- Nuget penting: `Microsoft.Maui.Controls` 9.0.100, `CommunityToolkit.Maui` 11.2.0,
  `ReactiveUI.Maui` 20.2.45, `SkiaSharp.Views.Maui.Controls` 3.119.0-stable.1,
  `SharpCompress` 0.38.0, `Serilog.*`, `Vapolia.Svg` 1.0.5.
- Singer types didukung (klaim README): **DiffSinger, UTAU, Vogen**; format proyek **USTX**.
- Workflow `main.yml` (canary push ke `dev`): setup .NET dari `global.json`,
  `dotnet workload install android`, Java 17, **swap 6 GB** di runner,
  `dotnet publish OpenUtauMobile.Android/OpenUtauMobile.Android.csproj -c Release
  -f net10.0-android36.0 -p:AndroidPackageFormat=apk` dengan secrets keystore;
  artifact APK signed ARM64. Workflow `build-all-platforms.yml` untuk build full multi-platform.
- Catatan: tree `master` yang diperiksa punya `OpenUtauMobile/Platforms/Android`; workflow
  menyebut project `OpenUtauMobile.Android/...csproj` (kemungkinan struktur V2 di `dev`).
  Spike berikutnya **wajib checkout branch `dev`** dan memetakan struktur sebenarnya.

## 3. Penilaian terhadap DAWN V1

| Aspek | Temuan | Konsekuensi |
|---|---|---|
| Lisensi | Apache-2.0; tetap wajib attribution + NOTICE; bukan aplikasi resmi OpenUtau | Boleh dipelajari/diintegrasi terbatas; jangan klaim produk resmi |
| Bahasa/UI | C# MAUI/XAML, bukan Kotlin/Compose | Tidak bisa dijadikan komponen UI Kotlin tanpa jembatan; evaluasi sebagai aplikasi/engine terpisah |
| Stabilitas | README sendiri menyatakan tidak stabil + masalah memori | Tidak layak menjadi fondasi produksi v1; jadilah kandidat spike terisolasi |
| Vocal value | USTX, singer management, phonemizer, DiffSinger/UTAU/Vogen | Nilai tinggi sebagai **referensi format** dan kandidat proses terpisah |
| Beban CI | .NET MAUI workload + AOT release 20–40 menit (FAQ README) + swap besar | Kuota menit GitHub gratis perlu dicermat; debug build lebih ringan |
| Aset binary | `.so` prebuilt dikomit | Audit asal/build/lisensi `.so` sebelum dipakai ulang |

## 4. Keputusan parsial (ADR-0001, ADR-0004)

- Jangan menggabungkan seluruh solusi MAUI ke shell Kotlin DAWN V1.
- Jalur yang dievaluasi, sesuai blueprint:
  1. aplikasi/vocal engine terpisah yang di-launch DAWN (sharing via file USTX), atau
  2. memakai **format USTX sebagai interchange** saat mengembangkan editor vokal DAWN sendiri,
  3. mengadaptasi komponen inti tertentu hanya setelah lisensi transitif diaudit,
  4. mempelajari arsitektur editor (lyrics→note, phoneme, curves) tanpa menyalin kode mentah.
- Spike: checkout branch `dev`; `dotnet workload install android`; `dotnet publish` debug APK;
  ukur ukuran, memori, crash, durasi build, impor/ekspor USTX minimal. Catat ke feasibility report.

## 5. Rujukan terkait

- OpenUtau desktop referensi: https://github.com/openutau/OpenUtau (MIT, `LICENSE.txt`;
  SHA `5177f468ae50e19205981de7fd11a84cbb718eec`, 2026-12-13). Platform resmi Windows/macOS/Linux;
  **bukan Android**; UI desktop tidak boleh diasumsikan pindah langsung ke HP.
