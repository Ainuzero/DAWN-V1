# ADR-0004 — Vocal: editor lyrics→note di data model; render neural async/cloud; voicebank berlisensi terdaftar

- Status: **Provisional**
- Tanggal: 2026-12-14

## Konteks

DiffSinger Apache-2.0 (kode) tapi bobot/voicebank terpisah dan butuh GPU; OpenUtau Mobile belum
stabil; bahasa JP/EN/ID belum ada voicebank berizin yang terverifikasi untuk rilis pertama.

## Keputusan

1. Model `VocalNote` menyimpan syllable lirik, urutan fonem, timing fonem, kurva pitch/dynamics,
   vibrato, dan referensi singer/voicebank (bukan audio besar di file proyek).
2. Render vokal diperlakukan sebagai **job asinkron** (status, cache WAV, cancel/retry/timeout/offline);
   tidak memblokir UI thread; tidak menjanjikan neural real-time di HP.
3. Voicebank tidak pernah dibundel tanpa registry: `VOICEBANK_LICENSES.md` mencatat penyanyi, bahasa,
   izin rekam/pelatihan/distribusi/output, checksum, dan status bahasa.
4. Jalur interchange USTX dievaluasi saat spike OpenUtau Mobile; editor DAWN dapat mengimpor/ekspor
   USTX setelah format terdokumentasi dan lisensi transitif diaudit.
5. Status bahasa dilaporkan jujur: belum ada klaim dukungan penuh JP/EN/ID sampai diuji penutur kompeten.

## Aturan etik

Tidak mengkloning suara siapa pun tanpa persetujuan tertulis; dokumentasikan atribusi dan hak output;
dataset/model harus sesuai tujuan distribusi.
