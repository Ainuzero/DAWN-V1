# DAWN V1 — Voicebank & Language Strategy Plan (Phase 7)

Tanggal: 2026-12-13  
Versi: 1.0.0

## 1. Prinsip Utama Voicebank & Hak Cipta
- **Persetujuan Tertulis Wajib:** Tidak ada kloning suara selebritas, artis, atau orang tanpa izin tertulis yang mencakup perekaman, pelatihan AI, distribusi, dan monetisasi.
- **Pembedaan Gender Asli:** Jangan mensimulasikan gender dengan satu slider pitch/formant. Karakter suara pria dan wanita harus berasal dari rekaman voicebank terpisah yang dilatih secara legal.
- **Ekspresi Vokal:** Integrasi kurva dinamika, gender, tension, dan vibrato disesuaikan dengan kapabilitas engine (DiffSinger / OpenUtau).

---

## 2. Status Bahasa & Kesiapan Produksi

### A. Bahasa Jepang (JP)
- **Status:** **Tersedia (Kompatibilitas Penuh)**
- **Phonemizer:** Hiragana / Romaji kana-to-phoneme standar OpenUtau / UTAU.
- **Kandidat Voicebank:** Voicebank open/legal (misal UTAU permissive voicebanks dengan izin non-komersial/komersial jelas).
- **Gate Kualitas:** Mora timing, konsonan ganda (sokuon), dan vokal panjang (chōonpu).

### B. Bahasa Inggris (EN)
- **Status:** **Tersedia (Evaluasi Diphthong)**
- **Phonemizer:** ARPABET / X-SAMPA standar.
- **Kandidat Voicebank:** DiffSinger EN dataset berlisensi terbuka.
- **Gate Kualitas:** Stress alignment, consonant clusters, dan naturalness.

### C. Bahasa Indonesia (ID)
- **Status:** **Prototype / Tahap Fondasi G2P**
- **Phonemizer:** Modul `IndonesianG2p.kt` menyediakan konversi ortografi Indonesia ke fonem (termasuk diftong `ai, au, oi` dan digraf `ng, ny, sy, kh`).
- **Kebutuhan Rekaman Baru:** Belum ada dataset bernyanyi bahasa Indonesia open-source berskala besar yang terbukti legal untuk DiffSinger/UTAU. Proyek DAWN merencanakan perekaman bersama vokalis berizin resmi (minimal 200–400 kalimat beranotasi fonem).
- **Gate Kualitas:** Uji ejaan EYD, imbuhan (me-, ber-, -kan), dan evaluasi oleh penutur asli Indonesia.

---

## 3. Workflow Render Vokal
1. Penulisan Lirik & Notasi di `VocalStudioScreen`.
2. G2P otomatis mengubah suku kata menjadi fonem.
3. Export / interchange via format `USTX` (`UstxCodec.kt`).
4. Eksekusi render asynchronous di latar belakang melalui `VocalRenderEngine.kt` dengan fallback offline formant synthesis atau cloud/DiffSinger engine saat terhubung.
