# ADR-0003 — Alur AI: Music Plan JSON tervalidasi → kompiler MIDI deterministik; LLM sebagai adapter opsional

- Status: **Accepted** untuk MVP generator lokal; adapter cloud opsional
- Tanggal: 2026-12-14

## Konteks

Blueprint: MIDI/struktur editable adalah pusat; text-to-audio bukan pengganti MIDI. Output AI harus
tervalidasi (rentang pitch, urutan event, durasi, tempo, ukuran, schema). Bobot MusicGen/AudioCraft
berlisensi CC-BY-NC-4.0 untuk bobot; Magenta tidak dijadikan dependency.

## Keputusan

1. Skema internal `MusicPlan` (`core/plan/MusicPlan.kt`) dengan `schemaVersion`, bpm, meter, key,
   tags gaya, sections, chord, track/note events, program instrument, provenance.
2. `PlanCompiler` deterministik mengubah plan menjadi daftar track + `MidiNote` (480 ticks/quarter).
3. `LocalPlanGenerator` membuat plan fallback offline (chord progression, bass, drum, motif) tanpa
   jaringan; selalu menghasilkan note yang lolos validasi.
4. Provider LLM (mis. Gemini) adalah **adapter opsional**: prompt → JSON plan → validasi schema →
   compiler. Gagal/kuota habis/offline → fallback lokal; prompt/provenance disimpan tanpa data sensitif.
5. Tidak membundel bobot generatif non-komersial; tidak menjanjikan kuota AI gratis tanpa batas.

## Aturan validasi (lihat `MidiValidator.kt`)

- pitch 0..127; velocity 0..127; durationTicks > 0; startTick >= 0; urutan event naik;
  per-track overlap dilaporkan sebagai peringatan; plan ditolak bila schema/tempo invalid.

## Trade-off

- Generator lokal terbatas secara musikal; fungsinya menstandarkan pipeline dan jalan offline,
  bukan menggantikan model canggih di fase lanjutan.
