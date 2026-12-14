# VOICEBANK_LICENSES.md — Penyanyi sintetis, suara, dan bahasa

Kondisi jujur saat ini: **belum ada voicebank yang disetujui untuk distribusi.** DAWN V1 memuat
arsitektur male/female dan model `VocalNote`, tetapi ketersediaan suara nyata tidak boleh diklaim
sebelum registry ini terisi dengan bukti izin.

## Status bahasa (honest status)

| Bahasa | Phonemizer/G2P | Voicebank legal | Status |
|---|---|---|---|
| Jepang (JP) | Belum diimplementasi | Belum terdaftar | Tidak diklaim; uji mora/kana/romaji saat ada kandidat |
| Inggris (EN) | Belum diimplementasi | Belum terdaftar | Tidak diklaim; uji vokal diftong/cluster konsonan |
| Indonesia (ID) | Perlu inventaris fonem + G2P | Belum ada rekaman berizin | Tidak diklaim; rencanakan rekaman penyanyi dengan persetujuan tertulis |

## Registry voicebank (kosong sampai ada bukti)

| ID voicebank | Gender | Bahasa | Engine (DiffSinger/UTAU/Vogen) | Sumber | Checksum | Izin rekam | Izin latih | Izin distribusi | Izin output | Atribusi | Status |
|---|---|---|---|---|---|---|---|---|---|---|---|
| _(kosong)_ | — | — | — | — | — | — | — | — | — | — | Belum diverifikasi |

## Persetujuan tertulis minimum untuk voicebank buatan sendiri

1. Identitas penyanyi dan sampel yang direkam.
2. Hak penggunaan untuk pelatihan model, distribusi model, dan output yang dibuat pengguna.
3. Batas komersial/non-komersial, periode, dan cara pencabutan.
4. Atribusi yang diminta (atau konfirmasi tidak diperlukan).
5. Larangan melakukan cloning identitas pihak lain tanpa izin; tidak memakai selebriti/Politikus.

## Alur teknis terdaftar di model

- `VocalNote`: syllable lirik, urutan fonem, timing fonem, kurva pitch/dynamics, vibrato, referensi singer.
- Render job: status antrean, cache WAV, cancel/retry/timeout, tampilkan offline/kuota habis.
- File proyek menyimpan referensi voicebank, bukan audio/berkas model besar; proyek tetap terbuka
  dengan pesan relink bila voicebank hilang.

## Saat mengimpor voicebank pihak ketiga

- Tampilkan lisensi sebelum instalasi; simpan manifest di folder voicebank privat.
- Verifikasi tiap file: lisensi, asal sampel, checksum, ukuran ABI/model.
- Hapus voicebank melalui manajer; jangan menghapus file proyek pengguna.
