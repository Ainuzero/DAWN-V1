# Matriks lisensi dan dependency

> Aturan utama (blueprint C/L): lisensi **kode** ≠ lisensi model, voicebank, dataset, SoundFont,
> sampel, font, atau plugin. Setiap aset diaudit terpisah sebelum dibundel.

## 1. Kode (library/repo)

| Komponen | SPDX | Kewajiban bila dipakai | Putusan |
|---|---|---|---|
| DAWN V1 kode baru | **MIT** (file `LICENSE`) | Pertahankan copyright notice | Dipakai |
| AndroidX / Compose / Material3 / Navigation / Lififecycle | Apache-2.0 | NOTICES, attribution di Credits screen | Dipakai di shell |
| kotlinx.serialization | Apache-2.0 | Notices | Dipakai (model JSON) |
| DataStore Preferences | Apache-2.0 | Notices | Dipakai (pengaturan) |
| JUnit | EPL-1.0 / BSD-3-Clause (dual) | Test scope; notice bila didistribusikan | Test saja |
| atsushieno/uapmd | MIT inti; modul opt-in Apache-2.0 | Keep LICENSE/NOTICE; catat modifikasi; audit transitif | **Spike terpisah**, belum di-bundle |
| atsushieno/aap-core / aap-ara | Periksa LICENSE tiap checkout (README menyebut SDK kompatibel MIT/Apache) | Audit sebelum dipublish ke build | Dependency spike UAPMD |
| vocoder712/OpenUtauMobile | Apache-2.0 | LICENSE.txt + NOTICE; tidak menyebut produk resmi OpenUtau | Spike terisolasi / format USTX |
| openutau/OpenUtau (desktop) | MIT (`LICENSE.txt`) | Notice; referensi arsitektur | Riset saja |
| openvpi/DiffSinger | Apache-2.0 kode | Notices; **model/voicebank terpisah** | Abstraksi render; tidak bundle bobot |
| google/oboe | Apache-2.0 | Notices | Opsional native |
| FluidSynth/fluidsynth | **LGPL-2.1** | Relinkable library (dynamic), keep LGPL notice; hindari dependency GPL; jangan static-link ke app tertutup | Defer; proof-build dulu |
| mackron/miniaudio | MIT **atau** Unlicense (pilih salah satu) | Unlicense: tanpa syarat; MIT: notice | Cadangan |
| facebookresearch/audiocraft | Kode MIT | — | Tidak dipakai sebagai dependency |
| magenta/magenta | Apache-2.0 | — | Tidak dipakai dependency |
| mido/mido | MIT | Tooling Python terpisah | Opsional test backend |
| google-github-actions/run-gemini-cli | Apache-2.0 | Pin SHA; catalog actions; notices | Workflow ter-gate |

## 2. Model, bobot, dataset, voicebank, sampel (BUKAN otomatis bebas)

| Aset | Status lisensi | Aturan DAWN V1 |
|---|---|---|
| Bobot AudioCraft/MusicGen (`LICENSE_weights`) | **CC-BY-NC-4.0** (non-komersial) | Tidak di-bundle ke APK; tidak dijadikan aset wajib |
| Bobot/model DiffSinger | Berkas model/voicebank punya lisensi masing-masing; README DiffSinger: dilarang cloning suara tanpa izin | Registry `VOICEBANK_LICENSES.md`; butuh bukti izin tertulis rekaman, pelatihan, distribusi, output |
| Voicebank DiffSinger/UTAU/Vogen pihak ketiga | Bervariasi; banyak tidak jelas | Unduh sadar (ZIP), jangan bundle; tampilkan lisensi sebelum install |
| GeneralUser-GS SoundFont | **Tanpa LICENSE file** di repo | Default "all rights reserved"; dilarang reuse/bundle; hanya rujukan |
| MS Basic (Meowchestra/SoundFonts) | NOASSERTION; berbasis FluidR3; `Sample_Sources.csv` | Audit per sampel/sumber sebelum dipakai; lebih baik download-in-app |
| Font, ikon, screenshot upstream | Aset dapat melanggar merek | Jangan saling merek/logo OpenUtau/FL/BandLab; pakai ikon Compose/vektor netral |

## 3. Tabel dependency aktif shell (akan diperbarui `DEPENDENCIES.md` saat build CI pertama)

| Dependency | Versi | Lisensi | Tujuan | Sumber |
|---|---|---|---|---|
| androidx.core:core-ktx | 1.13.1 | Apache-2.0 | Runtime Kotlin | Google Maven |
| androidx.activity:activity-compose | 1.9.0 | Apache-2.0 | Entry Compose | Google Maven |
| compose-bom | 2024.06.00 | Apache-2.0 | UI toolkit | Google Maven |
| material3 | (BOM) | Apache-2.0 | Material You | Google Maven |
| navigation-compose | 2.7.7 | Apache-2.0 | Navigasi layar | Google Maven |
| lifecycle-viewmodel-compose | 2.8.2 | Apache-2.0 | ViewModel | Google Maven |
| kotlinx-serialization-json | 1.6.3 | Apache-2.0 | Proyek/MusicPlan JSON | Maven Central |
| datastore-preferences | 1.1.1 | Apache-2.0 | Pengaturan/offline flag | Google Maven |
| junit | 4.13.2 | EPL-1.0/BSD | Unit test | Maven Central |

## 4. Prosedur audit saat menambah dependency/asset (wajib)

1. Catat repo URL, versi/tag/commit SHA, lisensi SPDX, tujuan, platform (`DEPENDENCIES.md` / aset registry).
2. Verifikasi file LICENSE di commit yang dipin; bukan hanya badge README.
3. Untuk binary native/voicebank/SoundFont: simpan provenance (download URL, checksum SHA-256, tanggal).
4. Fail closed: workflow audit gagal bila aset terdaftar tanpa baris lisensi (`dependency-audit.yml`).
5. Tidak ada token/keystore di git; secret hanya di GitHub Secrets (lihat `SECURITY.md`).
