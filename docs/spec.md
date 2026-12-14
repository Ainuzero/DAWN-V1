# spec.md — DAWN V1 (Phase 0/1 scope)

## Masalah

Musik digital di HP sering terhenti di pemutar/loop sederhana; pengguna ingin membuat komposisi
multi-track berbasis MIDI yang dapat diedit, dengan bantuan AI yang tetap menghasilkan note,
bukan sekadar file audio jadi. Blueprint lengkap: `DAWN_V1_DEVELOPMENT_BLUEPRINT.pdf` + master prompt.

## Pengguna

- Produser musik mobile pemula–menengah, target uji utama: Infinix GT 30 Pro.
- Kolaborator open-source via GitHub; agent AI membantu lewat PR, bukan push langsung.

## Layar pada rintisan ini

| Layar | Fungsi sekarang | Fungsi target (gate berikutnya) |
|---|---|---|
| Home | Daftar proyek JSON, buat proyek lokal, status offline, pintu Credits | Autosave, recent, open/recover |
| Timeline | Baris track Lead/Bass/Drums/Vocal + kontrol gain/mute/solo | Clip arrangement, marker section, drag |
| Piano Roll | Grid + note dari demo plan; visualisasi | Tambah/geser/resize/velocity/snap/undo |
| Mixer | Strip gain; catatan engine belum aktif | Metering, efek, pan, mute/solo fungsional |
| AI Director | Generator plan offline → track + jumlah note | Adapter LLM cloud, preview, regenerate per section |
| Credits & Licenses | Daftar dependensi + riset upstream + status jujur | Dynamic license screen dari registry |

## Data yang dikelola

- `ProjectManifest` (schema v1): tempo, meter, key, tracks, clips, markers, render settings.
- `MidiNote`: pitch/startTick/durationTicks/velocity/channel/lyric.
- `VocalNote`: syllable, fonem, timing, kurva pitch/dynamics, vibrato, referensi singer.
- `MusicPlan`: bpm, meter, key, tags, sections, tracks/notes, provenance.
- File proyek JSON privat; aset audio/model/voicebank hanya referensi (checksum + lisensi).

## Non-goals pada rintisan ini

- Belum ada playback audio, synthesizer, render vokal, atau ekspor WAV (ADR-0002/0004).
- Tidak mengintegrasikan UAPMD/OpenUtau Mobile ke kode shell; keduanya spike terpisah.
- Tidak membundel bobot model non-komersial, SoundFont tanpa lisensi, atau voicebank tak terverifikasi.
- Tidak menerbitkan ke Google Play; tidak ada keystore di repo.

## Batasan biaya & perangkat

- Target Rp0; free tier GitHub/Gemini dipakai dengan batas yang dicatat, tanpa klaim unlimited.
- Build APK di GitHub Actions JDK 17; host tanpa SDK hanya menghasilkan source.
