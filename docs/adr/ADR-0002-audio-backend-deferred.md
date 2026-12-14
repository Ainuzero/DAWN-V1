# ADR-0002 — Audio backend MVP: data/MIDI dulu; native (Oboe/FluidSynth) ditunda

- Status: **Provisional**
- Tanggal: 2026-12-14

## Konteks

Blueprint: stabilitas > jumlah fitur; callback audio tidak boleh blocking; satu audio engine saja.
FluidSynth LGPL + NDK/vcpkg kompleks; Oboe Apache-2.0 tapi native; UAPMD sudah membawa jalur audio sendiri.

## Keputusan

1. MVP shell menyimpan dan mengedit data (proyek, MIDI note, Music Plan) dan menyiapkan kontrak
   renderer (`core/midi`, model clip), tanpa mengikat satu backend audio native.
2. Tidak menambahkan Oboe maupun FluidSynth ke build MVP.
3. Saat engine dipilih (UAPMD spike atau synth lain), dibungkus **satu abstraksi renderer**;
   tidak ada dua callback engine yang tumpang tindih.
4. Instrument legal opsional (SoundFont) diunduh dalam-app dengan manifest lisensi; tidak dibundel diam-diam.

## Trade-off

- Belum ada suara di MVP awal; jujur ditampilkan sebagai status "playback menunggu integrasi engine".
- Menghindari beban NDK/LGPL dan risiko underrun sebelum data stabil.

## Pemicu peninjauan

Spike engine berhasil memutar MIDI offline di perangkat; kebutuhan metering/latency terukur;
ada SoundFont dengan lisensi terverifikasi.
