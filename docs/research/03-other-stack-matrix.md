# Riset 03 — Matriks kandidat teknologi lain

> Inspeksi 2026-12-14 via GitHub API; SHA lengkap di `docs/research/raw/repo-metadata.json`.
> Status lisensi model/aset **terpisah** dari lisensi kode (aturan blueprint bagian C/L).

| Area | Repo | SHA / branch | License kode | Temuan ringkas | Keputusan awal DAWN V1 |
|---|---|---|---|---|---|
| Vocal synthesis | openvpi/DiffSinger | `17d8140b04…` / main | Apache-2.0 (kode) | PyTorch SVS; README melarang cloning suara tanpa persetujuan; bobot model/voicebank/vocoder punya lisensi masing-masing | Abstraksi render asinkron/cloud; **jangan bundle bobot**; audit tiap voicebank (ADR-0004) |
| Audio I/O low-latency | google/oboe | `e1ec366ce0…` / main | Apache-2.0 | Library C++ Android; prefab; sudah dipakai UAPMD Android | Integrasikan hanya bila backend native dipakai; tidak dua callback engine (ADR-0002) |
| SoundFont synth | FluidSynth/fluidsynth | `c18957085f…` / master | **LGPL-2.1** | Android via NDK+vcpkg (NDK 27.3.13750724, API 24+, arm64 dulu); static link ke app tertutup melanggar LGPL; opsi dependency GPL wajib dihindari; prebuilt artifacts tersedia | Defer sampai proof-of-build; dynamic linking/relibrary; audit flag build (ADR-0002) |
| Audio I/O ringan | mackron/miniaudio | `877ea4a7c2…` / master | MIT **atau** Unlicense (dual; `LICENSE` berisi kedua teks) | Single-header C; bukan DAW; fallback alternatif bila Oboe berlebihan | Cadangan evaluasi; bukan fondasi sequencer |
| AI audio generatif | facebookresearch/audiocraft | `896ec7c47f…` / main | Kode MIT; **bobot model CC-BY-NC-4.0** (`LICENSE_weights`) | Text/audio generation, bukan MIDI-first | Bobot non-komersial tidak di-bundle; bukan sumber MIDI (ADR-0003) |
| Riset AI musik | magenta/magenta | `c15687ebd1…` / main | Apache-2.0 | Repo rendah aktivitas; referensi riset saja | Bukan dependency wajib |
| MIDI utilitas test | mido/mido | `d261ee41db…` / main | MIT | Python; untuk tooling/test backend, bukan MIDI engine real-time Android | Tooling CI/test bila diperlukan; bukan runtime HP |
| SoundFont kandidat | mrbumpy409/GeneralUser-GS | `684543d5e5…` / main | **Tidak ada LICENSE file** | 261 preset GM/GS, 30.7 MB; distribusi sampel tidak jelas | **Jangan bundle**; hanya titik awal riset; aset wajib manifest lisensi |
| SoundFont kandidat | Meowchestra/SoundFonts (MS Basic) | `112717949a…` / main | NOASSERTION (bukan SPDX tunggal) | Berbasis FluidR3/MuseScore_General; `Sample_Sources.csv`; butuh audit per sampel | Audit per-file dulu; model unduhan opsional dalam-app |
| AI coding agent | google-github-actions/run-gemini-cli | `07d4f8d2ee…` / main | Apache-2.0 | Butuh secret `GEMINI_API_KEY`; aksi PR/issue; pin SHA; permission minimal | Dipakai di workflow ter-gate (Phase 2); secret hanya di GitHub Secrets |
| Desktop vocal referensi | openutau/OpenUtau | `5177f468ae…` / master | MIT (`LICENSE.txt`) | Win/macOS/Linux; OpenUtau.Core, phonemizer, singer system | Referensi arsitektur/format; bukan drop-in Android |

## Catatan kuota dan biaya (target Rp0)

- GitHub Actions gratis untuk repo publik (menset jam/bulan terbatas; akun private jauh lebih kecil) —
  angka kuota wajib dicek ulang sebelum tiap rencana build besar (NDK/.NET AOT).
- Gemini API free tier punya kuota dan dapat berubah; jangan diklaim unlimited; sediakan
  fallback template lokal saat offline/kuita habis (ADR-0003).
- Tidak ada kartu kredit sebagai prasyarat; service berbayar tidak digunakan.
