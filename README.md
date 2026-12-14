# DAWN V1 — AI-Powered Android Music Production Studio (DAW)

DAWN V1 adalah Digital Audio Workstation (DAW) berbasis MIDI untuk Android: pengguna membuat
proyek multi-track, mengedit note di piano roll, memutar instrumen, dan (tahap lanjutan) menghasilkan
vokal sintetis. Desain mengikuti blueprint riset (lampiran `DAWN_V1_DEVELOPMENT_BLUEPRINT.pdf`
dan `DAWN_V1_MASTER_PROMPT.txt`). Nama teknis boleh bahasa Inggris; dokumentasi utama dicampur Indonesia/Inggris.

> **Status jujur (2026-12-14):** Phase 0 (governance) dan Phase 1 (riset/spike desain) diselesaikan;
> shell Compose berisi model data, validasi, kompiler MIDI deterministik, dan unit test. **Belum ada
> APK jadi dari sesi ini** (host tanpa Android SDK; build ditetapkan di GitHub Actions). Jangan
> mengklaim fitur audio/vokal sebelum ada bukti build dan uji perangkat.

## Prinsip produk

- Hybrid AI: cloud opsional + generator lokal deterministik; inti DAW tetap jalan offline.
- MIDI/struktur musik editable menjadi pusat; output audio AI bukan pengganti MIDI.
- Lisensi terbukti untuk kode, model, voicebank, dan sampel; tidak membundel aset tanpa izin.
- Target biaya Rp0: free tier dipakai dengan kuota yang dijelaskan, tanpa klaim unlimited.
- Pengembangan terkendali dari HP; APK dibangun di cloud CI, bukan mewajibkan Android Studio.

## Peta fase (gate wajib blueprint)

| Fase | Gate utama | Status saat ini |
|---|---|---|
| 0 Governance & repo | README, LICENSE, notices, ADR, threat model, templates | Selesai lokal |
| 1 Build feasibility spike | Bukti build fondasi; ADR berbasis bukti | Riset selesai; build CI/spike menunggu eksekusi |
| 2 CI/CD & agent | Build/test artifact tanpa secret berlebih | Workflow disiapkan; secret belum diisi |
| 3 DAW MVP | Project simpan/buka, piano roll, MIDI, playback, WAV export | Shell + model + test disiapkan; fitur audio menyusul |
| 4 Audio & instrumen | Engine stabil, SoundFont legal, gain/pan/mute/solo | Belum mulai (ADR-0002) |
| 5 AI Music Director | Plan JSON tervalidasi → multitrack MIDI editable | Generator lokal + skema disiapkan |
| 6 Vocal editor | Lyric→note, phoneme, render async | Model `VocalNote` disiapkan; render belum |
| 7 Voicebank & bahasa JP/EN/ID | Registry izin + uji fonetik | Registry kosong (belum ada voicebank disetujui) |
| 8 Mixer, mastering, export | WAV/stems tervalidasi | Belum mulai |
| 9 Offline & reliabilitas | Airplane mode, recovery, storage | Desain offline-first; pengujian menunggu |
| 10 Security, lisensi, QA | SBOM, audit lisensi, uji HP | Pipeline audit dasar disiapkan |
| 11 Release candidate | Signed APK, checksum, release notes | Belum |
| 12 Maintenance | Dependency patch, review kuota, crash report | Belum |

## Struktur repository (disesuaikan dari blueprint; tidak ada folder kosong)

```
DAWN-V1/
├── app/                         # Modul Android tunggal (Kotlin + Compose)
│   ├── build.gradle.kts
│   └── src/
│       ├── main/java/com/dawnv1/studio/
│       │   ├── ui/              # Home, Timeline, PianoRoll, Mixer, AI, Credits
│       │   ├── core/model/      # Project, Track, MidiNote, VocalNote, MusicPlan
│       │   ├── core/midi/       # Penulis SMF minimal + validasi
│       │   ├── core/plan/       # Skema MusicPlan + compiler ke MIDI
│       │   └── core/ai/         # Generator fallback lokal (offline)
│       └── test/java/...        # Unit test JVM murni
├── docs/
│   ├── spec.md, plan.md, REPORT.md
│   ├── adr/                     # ADR-0001 … 0005
│   ├── research/                # Inspeksi upstream + matriks + feasibility
│   └── architecture/           # Threat model
├── .github/
│   ├── workflows/               # CI, debug APK, audit, release (gated), Gemini (gated)
│   ├── ISSUE_TEMPLATE/
│   └── PULL_REQUEST_TEMPLATE.md
├── scripts/
├── LICENSE (MIT, kode baru)
├── THIRD_PARTY_NOTICES.md, DEPENDENCIES.md
├── ASSET_LICENSES.md, MODEL_LICENSES.md, VOICEBANK_LICENSES.md
├── GEMINI.md, SECURITY.md, CONTRIBUTING.md, CODE_OF_CONDUCT.md
└── README.md
```

## Build

### Di GitHub Actions (jalur utama; pengguna tidak perlu SDK lokal)

1. Push ke `main` atau buka PR → `android-ci.yml` menjalankan unit test + assemble debug.
2. Jalankan `android-debug-apk.yml` (workflow_dispatch) → unduh artifact APK debug + checksum SHA-256.
3. Pasang APK di HP: salin file dan tap (izinkan sumber tak dikenal untuk installer itu), atau
   `adb install app-debug.apk` bila adb tersambung.

### Lokal (opsional, untuk yang punya SDK)

- JDK 17, Android SDK compileSdk 34; buka di Android Studio atau:
  `gradle wrapper --gradle-version 8.9` lalu `./gradlew :app:assembleDebug`.
- Host ber-JDK 11 tanpa SDK hanya menghasilkan source; tidak dipaksa build di mesin tersebut.

## Lisensi dan kredit

- Kode baru: MIT (`LICENSE`).
- Dependensi AndroidX/Compose: Apache-2.0 (lihat `THIRD_PARTY_NOTICES.md`).
- Riset upstream (belum tentu dipakai): UAPMD MIT; OpenUtau Mobile Apache-2.0; OpenUtau MIT;
  DiffSinger Apache-2.0 (kode); Oboe Apache-2.0; FluidSynth LGPL-2.1; miniaudio MIT/Unlicense.
- Detail dan status aset/model/voicebank ada di file registry lisensi. Jangan menganggap kode
  berlisensi berarti model/sampel juga bebas.

## Roadmap backlog (kecil, actionable)

1. Menghubungkan repo ke akun GitHub (token) dan memilih visibilitas; push `main`.
2. Memastikan `android-ci.yml` hijau di CI pertama; simpan log dan ukuran APK.
3. Implementasi penyimpanan proyek JSON nyata di `filesDir` + daftar proyek di Home.
4. Piano roll interaksi sentuh (gambar grid, tambah/geser/ubah durasi note, velocity lane).
5. Pilih spike engine (UAPMD vs synthsizer ringan) berdasarkan metrik Phase 1.
6. Adapter AI cloud dengan schema MusicPlan + fallback lokal; indikator status offline.
7. Vocal track: lyrics→note editor; integrasi render async; registry voicebank berizin.
8. Mixer/export WAV/stem dengan validasi durasi, kanal, sample rate.
