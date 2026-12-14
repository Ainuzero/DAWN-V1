# ADR-0001 — Fondasi UI shell: Kotlin/Compose greenfield; UAPMD & OpenUtau Mobile sebagai spike terpisah

- Status: **Provisional** (menunggu bukti build Phase 1)
- Tanggal: 2026-12-14
- Pemutus: tim DAWN V1 (autopilot), berdasarkan `docs/research/`

## Konteks

Blueprint mengunci pilihan berdasarkan bukti: build success, runtime, audio, MIDI, save/load,
memori, lisensi, durasi build, ukuran APK, kenyamanan sentuh. Saat inspeksi:

- UAPMD Android memerlukan NDK 29, CMake 4.1 C++23, CPM, dan publish `aap-core` + `aap-ara` ke
  mavenLocal; workflow hanya opt-in (`docs/research/01-uapmd-inspection.md`).
- OpenUtau Mobile adalah .NET MAUI, README sendiri menyatakan tidak stabil dan bermasalah memori;
  V2 rewrite aktif di branch `dev` (`docs/research/02-openutau-mobile-inspection.md`).
- Host tidak memiliki SDK/Gradle; belum ada satu pun APK terbukti di sesi ini.

## Keputusan

1. Shell aplikasi DAWN V1 dibangun **greenfield Kotlin + Jetpack Compose**, satu modul `:app`,
   data MIDI-first, offline-first untuk inti DAW.
2. UAPMD dievaluasi sebagai **spike engine terisolasi** (fork/spike repo atau workflow terpisah);
   tidak menggabungkan kode native-nya ke shell sebelum build/runtime terbukti.
3. OpenUtau Mobile dievaluasi sebagai **kandidat vocal editor terpisah / sumber format USTX**;
   tidak mencampur solusi MAUI ke kode Kotlin.
4. Keputusan final engine ditunda sampai ada metrik build dan uji perangkat (feasibility report §4).

## Konsekuensi positif

- Iterasi UI cepat, ukuran APK kecil, dependency Apache/MIT ringan; cocok free CI.
- Model data milik sendiri (project manifest, MIDI note, Music Plan) tidak terkunci ke framework satu vendor.

## Konsekuensi negatif / trade-off

- Fitur engine matang UAPMD (plugin host, offline renderer) tidak langsung ada; dibangun/terintegrasi bertahap.
- Butuh disiplin ADR saat spike membuktikan UAPMD unggul: migrasi dapat dilakukan via adapter, bukan rewrite besar.

## Bukti yang akan mengubah keputusan

- Spike UAPMD hijau di free CI + uji playback/save-load di GT 30 Pro dengan biaya menit wajar →
  naik prioritas sebagai engine di balik Compose UI (ADR baru).
- OpenUtau Mobile `dev` stabil di uji memori/USTX → opsi aplikasi vokal terpisah dengan protokol USTX.
