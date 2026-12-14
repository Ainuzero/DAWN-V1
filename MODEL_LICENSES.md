# MODEL_LICENSES.md — Model bobot, vocoder, embedding, dataset audio

Kode berlisensi Apache/MIT **tidak** membuat bobot model bebas distribusi. Setiap model/vocoder
didaftar terpisah; default: tidak dibundel.

| Model / komponen | Repo / sumber | Lisensi kode | Lisensi bobot/model | Status keputusan |
|---|---|---|---|---|
| DiffSinger acoustic/variance | github.com/openvpi/DiffSinger @ `17d8140b04…` | Apache-2.0 | Per bobot/voicebank masing-masing; README melarang cloning suara tanpa izin | Abstraksi render; tidak bundle bobot |
| Vocoder (HiFi-GAN / NSF / pc-ddsp yang dipakai DiffSinger) | Dependensi riset | Cek repo masing-masing saat spike | Wajib audit sebelum dipakai | evaluated |
| AudioCraft/MusicGen weights | github.com/facebookresearch/audiocraft `LICENSE_weights` | MIT kode | **CC-BY-NC-4.0 (non-komersial)** | Tidak di-bundle; bukan sumber MIDI |
| RMVPE / pitch extraction | repo upstream saat integrasi | audit | audit | evaluated |
| Dataset latih suara | Tidak ada di repo ini | — | Wajib izin rekaman/persetujuan penyanyi | Belum ada |

## Aturan

1. Model tidak disimpan di file proyek; hanya referensi (id, versi, checksum, lisensi, lokasi cache).
2. Render neural jalan asinkron/cloud bila memungkinkan; tidak menjanjikan inferensi real-time di HP.
3. Tidak membuat klon suara seseorang tanpa persetujuan tertulis; atur hak output dan komersial.
4. Free tier/cloud dapat berubah kuota; sediakan fallback dan status offline yang jelas.
5. Setiap PR yang menambahkan referensi model wajib menambah baris tabel ini + bukti lisensi.

## Template referensi model (saat diimplementasi)

```
- Nama model/versi:
- URL + commit/tag:
- Checksum SHA-256 bobot:
- Lisensi bobot (SPDX/teks):
- Penggunaan diizinkan (komersial/non-komersial/penelitian):
- Dataset asal + izin:
- Bentuk deploy (cloud / on-device / tidak dipakai):
- Tanggal verifikasi dan auditor:
```
