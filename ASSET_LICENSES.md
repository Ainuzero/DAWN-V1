# ASSET_LICENSES.md — SoundFont, sampel, gambar, font

Prinsip: lisensi kode tidak mencakup aset biner. Setiap aset punya baris tersendiri.
**Default: tidak ada aset suara/gambar yang dibundel di APK awal.**

## SoundFont / instrument bank

| Aset | Sumber | Lisensi teramati | Status | Keputusan |
|---|---|---|---|---|
| GeneralUser GS | github.com/mrbumpy409/GeneralUser-GS @ `684543d5e5…` | **Tidak ada LICENSE file** | Default all-rights reserved; sampel GM/GS 30.7 MB | Jangan bundle; hanya rujukan riset |
| MS Basic (Meowchestra/SoundFonts) | github.com/Meowchestra/SoundFonts @ `112717949a…` | NOASSERTION; berbasis FluidR3/MuseScore_General; `Sample_Sources.csv` | Audit per sampel belum dilakukan | Jangan bundle sebelum audit; kandidat unduhan in-app |
| SoundFont lain (kontribusi komunitas) | TBD | Wajib file lisensi/izin distribusi | Kosong | Unduh sadar + manifest sebelum pakai |

Aturan SoundFont:
- Prefer paket unduhan opsional di dalam aplikasi dengan halaman lisensi dan tombol hapus.
- Catat checksum SHA-256, versi, pembuat, izin komersial/non-komersial, atribusi yang diminta.
- Jangan mengandalkan deskripsi "freeware" sebagai bukti lisensi sampel.

## Gambar, ikon, font

| Kategori | Kebijakan |
|---|---|
| Ikon launcher/vektor | Vektor netral buatan sendiri/Compose Material; tidak meniru logo produk lain |
| Screenshot/ilustrasi | Buatan sendiri; tidak mengangkut gambar dari repo upstream berlisensi tidak jelas |
| Font | Hanya font OFL/Apache yang terdaftar; sertakan file lisensi font |
| Aset merek (BandLab, FL Studio Mobile, Vocaloid, OpenUtau, dsb.) | Dilarang dipakai/ditiru |

## Template catatan aset saat menambah nanti

```
- Nama:
- URL unduhan:
- Commit/tag/checksum SHA-256:
- Penulis/hak cipta:
- Lisensi (SPDX atau teks izin):
- Izin komersial: ya/tidak/butuh konfirmasi
- Atribusi wajib:
- Tanggal verifikasi:
- Pemilik keputusan:
```
