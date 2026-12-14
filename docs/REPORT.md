# REPORT.md — Laporan eksekusi autopilot DAWN V1

Tanggal laporan: 2026-12-14 (WIB). Mode: Phase 0 + Phase 1 lokal; build APK menunggu CI.

## 1. Yang dikerjakan

### Phase 0 — Governance

- Struktur repo `DAWN-V1/` sesuai blueprint yang disesuaikan (tanpa folder kosong).
- `README.md`, `LICENSE` (MIT untuk kode baru), `SECURITY.md`, `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md`,
  `GEMINI.md`, `THIRD_PARTY_NOTICES.md`, `DEPENDENCIES.md`, `ASSET_LICENSES.md`,
  `MODEL_LICENSES.md`, `VOICEBANK_LICENSES.md`.
- ADR-0001…0005 di `docs/adr/`, threat model di `docs/architecture/threat-model.md`.
- Template issue/bug/fitur dan PR template; registry lisensi fail-closed via `scripts/dependency-audit.sh`.

### Phase 1 — Riset dan bukti upstream

Inspeksi GitHub API dengan commit SHA tersimpan (`docs/research/raw/repo-metadata.json`):

| Repo | SHA | Lisensi | Temuan utama |
|---|---|---|---|
| atsushieno/uapmd | `56bc1b9e5b…` (main, 2026-12-13) | MIT inti; modul Apache-2.0 | Android Gradle + NDK 29/CMake C++23; butuh publish `aap-core`/`aap-ara`; workflow opt-in |
| vocoder712/OpenUtauMobile | `11a8cf62bb…` (master; dev aktif) | Apache-2.0 | .NET 9/10 MAUI; README: tidak stabil/memori; prebuilt `.so`; USTX |
| openutau/OpenUtau | `5177f468ae…` (master) | MIT (`LICENSE.txt`) | Desktop referensi, bukan Android drop-in |
| openvpi/DiffSinger | `17d8140b04…` | Apache-2.0 kode | Bobot/voicebank terpisah; larangan cloning tanpa izin |
| google/oboe | `e1ec366ce0…` | Apache-2.0 | Opsional native |
| FluidSynth/fluidsynth | `c18957085f…` | LGPL-2.1 | NDK+vcpkg; dynamic linking; hindari flag GPL |
| mackron/miniaudio | `877ea4a7c2…` | MIT/Unlicense | Cadangan ringan |
| facebookresearch/audiocraft | `896ec7c47f…` | MIT kode; bobot CC-BY-NC-4.0 | Bobot tidak dibundel |
| magenta/magenta | `c15687ebd1…` | Apache-2.0 | Riset saja |
| mido/mido | `d261ee41db…` | MIT | Tooling Python |
| mrbumpy409/GeneralUser-GS | `684543d5e5…` | Tanpa LICENSE | Jangan bundle |
| Meowchestra/SoundFonts | `112717949a…` | NOASSERTION | Audit per sampel |
| google-github-actions/run-gemini-cli | `07d4f8d2ee…` | Apache-2.0 | Workflow ter-gate `GEMINI_API_KEY` |

Dokumen: `docs/research/01-uapmd-inspection.md`, `02-openutau-mobile-inspection.md`,
`03-other-stack-matrix.md`, `compatibility-matrix.md`, `license-matrix.md`, `build-feasibility-report.md`.

### Rintisan shell Phase 3 (data backbone, bukan klaim audio)

- Modul `:app` Kotlin/Compose: Home, Timeline, Piano Roll, Mixer, AI Director, Credits.
- Model `ProjectManifest/Track/Clip/MidiNote/VocalNote/MusicPlan` + validasi rentang.
- `PlanCompiler` deterministik (480 ticks/quarter); `LocalPlanGenerator` fallback offline;
  `SmfWriter` SMF Type 1 minimal; `ProjectRepository` JSON privat + validasi sebelum simpan.
- Unit test JVM: validator, SMF writer, compiler, generator, repository round-trip/invalid rejection.

### CI yang disiapkan (belum dieksekusi tanpa remote)

- `android-ci.yml`: JDK 17 + Android SDK + Gradle; `testDebugUnitTest` + `assembleDebug`.
- `android-debug-apk.yml`: manual dispatch; APK debug + SHA-256 artifact.
- `dependency-audit.yml`: mingguan + manual; menjalankan `scripts/dependency-audit.sh`.
- `android-release.yml`: gated keystore Secrets; tidak menerbitkan APK unsigned.
- `gemini-dispatch.yml`, `gemini-review.yml`, `gemini-issue-task.yml`: gated `GEMINI_API_KEY`,
  permission minimal, action dipin SHA, tanpa `pull_request_target` untuk kode tak tepercaya.

## 2. Status gate blueprint

| Gate | Status | Bukti / blocker |
|---|---|---|
| 0 Governance | Selesai lokal | Repo remote menunggu token + keputusan visibilitas |
| 1 Build feasibility | Riset selesai; **build proof belum jalan** | Host tanpa SDK/Gradle; spike UAPMD/OpenUtau menunggu CI dan akun |
| 2 CI/CD agent | Workflow siap; secret belum diisi | `GEMINI_API_KEY`, keystore ditambah saat fase relevan |
| 3 DAW MVP | Data + test siap; UI shell | Playback/editing interaktif menyusul; belum ada APK teruji |
| 4 Audio/instrumen | Ditunda (ADR-0002) | Menunggu spike engine |
| 5 AI Music Director | Skema + compiler + fallback lokal | Adapter cloud opsional belum dikonfigurasi |
| 6 Vocal editor | Model `VocalNote` | Render/phonemizer/USTX menunggu ADR-0004 lanjutan |
| 7 Voicebank/bahasa | Registry kosong, status jujur | Belum ada voicebank berizin |
| 8–11 | Belum mulai | Sesuai urutan fase |

## 3. Perintah yang dijalankan

- `android-autopilot-builder/scripts/check_android_env.sh` → git/gh/java OK; gradle/SDK/adb MISSING.
- GitHub REST API (tanpa token) untuk metadata + file build upstream; disimpan di `docs/research/raw/`.
- `scripts/dependency-audit.sh` → PASS 13 coordinate.
- `scripts/dawn-env-report.sh` → `docs/env-report.txt`.

## 4. Keputusan yang diambil

- ADR-0001: shell Compose greenfield; UAPMD dan OpenUtau Mobile spike terpisah.
- ADR-0002: audio native ditunda; satu abstraksi renderer saat engine dipilih.
- ADR-0003: MusicPlan JSON tervalidasi → compiler MIDI; LLM adapter opsional; tanpa bobot NC.
- ADR-0004: vocal data model + render async; voicebank berizin wajib terdaftar.
- ADR-0005: MIT untuk kode; secret hanya di Secrets; CI permission minimal.

## 5. Blocker dan langkah berikutnya

Keputusan pengguna (sesi ini): visibilitas repo **publik**; transport git **SSH**.
`gh` API tetap tanpa token, jadi pembuatan remote dilakukan manual oleh pengguna di web GitHub,
lalu push memakai kunci ed25519 `~/.ssh/id_ed25519_dawnv1` (public key dipasang di
Settings → SSH and GPG keys).

1. **Akses GitHub (jalur SSH):** pengguna menambah public key dan membuat repo publik kosong
   (tanpa README/LICENSE agar tidak konflik dengan commit lokal); saya set remote SSH dan push `main`.
2. **Build pertama CI:** pastikan `android-ci.yml` hijau; catat durasi, ukuran APK, hasil test;
   jalankan manual `android-debug-apk.yml` untuk artifact APK + SHA-256.
3. **Spike UAPMD:** workflow upstream dijalankan pada fork; ukur menit CI, ukuran APK, uji launch
   di GT 30 Pro; perbarui ADR-0001 dengan bukti, bukan asumsi.
4. **Spike OpenUtau Mobile branch `dev`:** struktur proyek `.NET`, stabilitas memori, USTX round-trip.
5. Phase 3 lanjutan: piano roll interaksi, undo/redo, metronome, SMF import/export terhubung UI.
6. Tambahkan signing release config hanya saat Phase 11; keystore tetap di Secrets.

> Catatan: SSH hanya mengangkut git. Tanpa token, `gh` tidak membuat repo atau membaca Actions API;
> pengguna memantau tab Actions di browser. Bila nanti automation penuh (PR/issue agent) diinginkan,
> tambahkan PAT `repo` + `workflow` (atau fine-grained Contents/Issues/PRs/Workflows write).

## 6. Catatan kejujuran

Belum ada APK jadi dari sesi ini; tidak ada klaim audio/synth/vokal. Semua fitur non-data
ditandai sebagai backlog; status bahasa dan voicebank ditulis apa adanya.
