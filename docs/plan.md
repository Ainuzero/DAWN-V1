# plan.md — Pemetaan fitur → berkas dan urutan build

## Struktur kode aktif

| Area | Berkas |
|---|---|
| Entry | `app/src/main/java/com/dawnv1/studio/MainActivity.kt` |
| Tema | `ui/theme/Theme.kt` |
| Navigasi | `ui/nav/Destinations.kt`, `ui/nav/AppNav.kt` |
| Home + ViewModel | `ui/home/HomeScreen.kt`, `ui/home/ProjectsViewModel.kt` |
| Timeline | `ui/timeline/TimelineScreen.kt` |
| Piano Roll | `ui/pianoroll/PianoRollScreen.kt` |
| Mixer | `ui/mixer/MixerScreen.kt` |
| AI Director | `ui/ai/AiDirectorScreen.kt` |
| Credits | `ui/credits/CreditsScreen.kt` |
| Model proyek/MIDI/vokal | `core/model/DawnProject.kt`, `core/model/MidiValidator.kt` |
| Skema MusicPlan + kompiler | `core/plan/MusicPlan.kt`, `core/plan/PlanCompiler.kt` |
| Generator fallback offline | `core/ai/LocalPlanGenerator.kt` |
| Penulis SMF minimal | `core/midi/SmfWriter.kt` |
| Penyimpanan proyek | `core/project/ProjectRepository.kt` |
| Unit test | `app/src/test/java/com/dawnv1/studio/**` |

## Urutan fase dan artefak

1. **Phase 0 governance**: README, LICENSE, SECURITY, CONTRIBUTING, registry lisensi, ADR, threat model, template issue/PR. ✅
2. **Phase 1 riset**: inspeksi 13 repo dengan SHA, matriks lisensi/kompatibilitas, feasibility report. ✅ (build spike menunggu CI)
3. **Phase 2 CI**: `android-ci.yml`, `android-debug-apk.yml`, `dependency-audit.yml`, release + Gemini gated; verifikasi pertama kali CI dijalankan. 🟡
4. **Phase 3 DAW MVP**: repo file persistensi di Home; piano roll interaksi; MIDI import/export SMF; undo/redo; metronome; playback setelah engine dipilih. ⬜
5. **Phase 4 audio/instrumen**: bukti engine (spike UAPMD atau synth ringan); SoundFont legal; gain/pan/mute/solo fungsional. ⬜
6. **Phase 5 AI**: adapter cloud LLM (schema validation, retry/quota, preview, regenerate); fallback lokal sudah ada. ⬜
7. **Phase 6 vokal**: editor lyric→note, fonem, render async; evaluasi USTX/OpenUtau Mobile. ⬜
8. **Phase 7 bahasa/voicebank**: JP/EN/ID G2P; registry izin; uji penutur. ⬜
9. **Phase 8 mixer/export**: WAV PCM + stems, validasi durasi/kanal/sample rate. ⬜
10. **Phase 9 offline/reliabilitas**: airplane mode, recovery, migration schema, interupsi audio. ⬜
11. **Phase 10 QA/keamanan**: SBOM, scan lisensi, uji HP target, accessibility. ⬜
12. **Phase 11 release**: signed APK via Secrets, checksum, GitHub Release, smoke test. ⬜

## Dependensi kunci dan keputusan

- Kotlin 1.9.24 + AGP 8.5.2 + Compose compiler 1.5.14; compileSdk 34; minSdk 24.
- kotlinx.serialization untuk JSON proyek/plan; DataStore untuk preferensi nanti.
- Tidak ada Room/Retrofit native pada rintisan (belum ada kebutuhan tabel/API).
- Test murni JVM untuk model, validator, compiler, SMF writer, repository file.
