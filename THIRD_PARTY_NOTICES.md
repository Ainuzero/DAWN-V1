# Third-Party Notices

Kode baru DAWN V1 dilisensikan MIT (`LICENSE`). Berikut ringkasan dependensi dan upstream yang
dievaluasi/terpakai. Pendaftaran lengkap versi/SHA ada di `DEPENDENCIES.md`; status aset non-kode
ada di `ASSET_LICENSES.md`, `MODEL_LICENSES.md`, `VOICEBANK_LICENSES.md`.

## Dependensi runtime shell (Apache-2.0 kecuali disebut lain)

| Library | Pemegang hak / sumber | Lisensi | Tujuan |
|---|---|---|---|
| AndroidX Core, Activity Compose, AppCompat | Google | Apache-2.0 | Runtime Android |
| Jetpack Compose (UI, Graphics, Tooling, Material3) | Google | Apache-2.0 | UI toolkit |
| Navigation Compose | Google | Apache-2.0 | Navigasi layar |
| Lifecycle ViewModel Compose | Google | Apache-2.0 | State UI |
| kotlinx.serialization (JSON) | JetBrains | Apache-2.0 | Serialisasi proyek/MusicPlan |
| DataStore Preferences | Google | Apache-2.0 | Pengaturan lokal |
| JUnit | JUnit Team | EPL-1.0 / BSD-3-Clause | Unit test (tidak dikirim ke APK runtime) |

Teks Apache License 2.0: https://www.apache.org/licenses/LICENSE-2.0 . JUnit EPL:
https://www.eclipse.org/legal/epl-2.0/ (BSD alternatif pada distribusi resminya).

## Upstream yang dievaluasi (belum tentu dikandung)

| Proyek | Lisensi kode | Catatan kepatuhan |
|---|---|---|
| atsushieno/uapmd | MIT; modul opt-in Apache-2.0 (mis. ARA) | Bila dipakai: pertahankan `LICENSE`/NOTICE, catat modifikasi, audit dependensi native/CPM |
| vocoder712/OpenUtauMobile | Apache-2.0 | Bila dipakai: pertahankan `LICENSE.txt`, Jangan mengklaim aplikasi resmi OpenUtau; audit `.so` |
| openutau/OpenUtau | MIT | Referensi desktop; pertahankan notice bila diadaptasi kode |
| openvpi/DiffSinger | Apache-2.0 (kode) | Bobot/voicebank terpisah; hormati larangan cloning suara tanpa izin |
| google/oboe | Apache-2.0 | Notices bila native dipakai |
| FluidSynth/fluidsynth | LGPL-2.1 | Relinkable/dynamic; hindari opsi build GPL; pertahankan notice LGPL |
| mackron/miniaudio | MIT atau Unlicense (pilih salah satu) | Pilih Unlicense/MIT sesuai berkas yang dipakai; simpan teks lisensi |
| facebookresearch/audiocraft | Kode MIT; bobot CC-BY-NC-4.0 | Bobot **tidak** di-bundle |
| magenta/magenta | Apache-2.0 | Referensi riset; bukan dependency runtime |
| mido/mido | MIT | Tooling Python terpisah |

## Aset yang TIDAK dibundel secara default

- GeneralUser-GS (tanpa LICENSE di repo) dan SoundFont lain berlisensi tidak jelas: audit dulu.
- Voicebank pihak ketiga: diunduh sadar oleh pengguna dengan tampilan lisensi, bukan di APK dasar.
- Ikon/logo merek pihak ketiga tidak dipakai.

Notices ditampilkan juga di dalam aplikasi: layar **Credits & Licenses** (`ui/credits`).
