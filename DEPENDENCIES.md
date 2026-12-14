# DEPENDENCIES.md — Inventaris dependensi kode

Format: nama, koordinat/versi, lisensi, tujuan, sumber, status. Status: `used` (dipakai build),
`evaluated` (riset saja), `spike` (percobaan terpisah). Audit: `scripts/dependency-audit.sh`
menolak build bila baris dependency di `app/build.gradle.kts` tidak tercatat di bawah.

## Dependensi aktif shell (modul `:app`)

| Dependensi | Versi | Lisensi | Tujuan | Sumber | Status |
|---|---|---|---|---|---|
| com.android.application (AGP) | 8.5.2 | Apache-2.0 | Plugin Android | Google Maven / Gradle Plugin Portal | used (build tool) |
| org.jetbrains.kotlin.android | 1.9.24 | Apache-2.0 | Plugin Kotlin | Maven Central | used (build tool) |
| androidx.core:core-ktx | 1.13.1 | Apache-2.0 | Runtime Kotlin | Google Maven | used |
| androidx.activity:activity-compose | 1.9.0 | Apache-2.0 | Entry Compose | Google Maven | used |
| androidx.compose:compose-bom | 2024.06.00 | Apache-2.0 | Versi UI | Google Maven | used |
| androidx.compose.ui:ui / ui-graphics / ui-tooling-preview | BOM | Apache-2.0 | UI toolkit | Google Maven | used |
| androidx.compose.material3:material3 | BOM | Apache-2.0 | Material3 | Google Maven | used |
| androidx.compose.material:material-icons-outlined | BOM | Apache-2.0 | Ikon navigasi | Google Maven | used |
| androidx.navigation:navigation-compose | 2.7.7 | Apache-2.0 | Navigasi | Google Maven | used |
| androidx.lifecycle:lifecycle-viewmodel-compose | 2.8.2 | Apache-2.0 | ViewModel | Google Maven | used |
| org.jetbrains.kotlinx:kotlinx-serialization-json | 1.6.3 | Apache-2.0 | Model JSON | Maven Central | used |
| androidx.datastore:datastore-preferences | 1.1.1 | Apache-2.0 | Pengaturan | Google Maven | used |
| junit:junit | 4.13.2 | EPL-1.0 / BSD-3-Clause | Unit test | Maven Central | used (test) |

## Dievaluasi untuk integrasi berikutnya (belum di build shell)

| Item | Versi/commit | Lisensi | Rencana | Status |
|---|---|---|---|---|
| atsushieno/uapmd Android app | `56bc1b9e5b9c40af7a032cfb085e87eb3cd10b6b` (main, 2026-12-13) | MIT inti; modul Apache-2.0 | Spike engine terisolasi | spike |
| atsushieno/aap-core | 0.12.2 (per libs.versions.toml) | diaudit saat spike | Syarat build UAPMD Android | spike |
| atsushieno/aap-ara | 0.1.2 | diaudit saat spike | ARA syarat build UAPMD | spike |
| vocoder712/OpenUtauMobile | `11a8cf62bbaec7c8317a228121318be2a0c3d73d` (master; dev aktif) | Apache-2.0 | Spike vocal terpisah / USTX | evaluated |
| openutau/OpenUtau | `5177f468ae50e19205981de7fd11a84cbb718eec` (master) | MIT | Referensi arsitektur | evaluated |
| openvpi/DiffSinger | `17d8140b04baf8ad0cff8338bb59d3c6325e3ead` (main) | Apache-2.0 kode | Render async/cloud abstraction | evaluated |
| google/oboe | `e1ec366ce03864d4b2bbe67e2f499035c8dc4e0b` (main) | Apache-2.0 | Native audio bila diperlukan | evaluated |
| FluidSynth/fluidsynth | `c18957085f37a3213fb31f4a6a38c5174259df37` (master) | LGPL-2.1 | Synth SoundFont Phase 4 | evaluated |
| mackron/miniaudio | `877ea4a7c2601c7b0f2a44e83dfac42e6470fea6` (master) | MIT/Unlicense | Cadangan audio I/O | evaluated |
| facebookresearch/audiocraft | `896ec7c47f5e5d1e5aa1e4b260c4405328bf009d` (main) | MIT kode; bobot CC-BY-NC-4.0 | Tidak dipakai runtime | evaluated |
| magenta/magenta | `c15687ebd1c1cc12658cd468c737d3c24c02b918` (main) | Apache-2.0 | Riset saja | evaluated |
| mido/mido | `d261ee41db32717fb73dfaa14162159fb6529ef5` (main) | MIT | Test/backend Python | evaluated |
| google-github-actions/run-gemini-cli | `07d4f8d2ee4a891b5e2541e0ea2c78536ed7147d` (main) | Apache-2.0 | Aksi agent ter-gate | spike (workflow template) |

## Aturan penambahan

1. Tambahkan baris bersamaan dengan PR yang memperkenalkan koordinatnya.
2. Untuk repo eksternal: cantumkan commit SHA yang dipin, bukan hanya tag mengambang.
3. Hapus baris saat dependensi dihapus; sinkronkan dengan `THIRD_PARTY_NOTICES.md`.
