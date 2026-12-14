# Model ancaman singkat — secret, build agent, dan aset (Phase 0)

Rujukan blueprint F Phase 0.7 dan I (aturan AI agent). Dokumen ini hidup; diperbarui tiap penambahan
dependency atau workflow.

## Aset yang dilindungi

| Aset | Nilai | Penyimpanan yang diizinkan |
|---|---|---|
| GitHub PAT / token | Akses akun, repo, PR | GitHub Secrets / env sesi; **bukan** repo, log, commit, chat, APK |
| `GEMINI_API_KEY` | Kuota/akun AI; biaya | Secrets `GEMINI_API_KEY`; workflow mem-bind ke env, tidak echo |
| Signing keystore + alias/password | Identitas rilis APK | Secrets (`ANDROID_KEYSTORE_BASE64`, dsb.); tidak dikomit; tidak di artifact log |
| File proyek pengguna (MIDI/lirik) | Pribadi | Storage privat aplikasi di HP; export via SAF eksplisi |
| Voicebank/sampel berizin | Lisensi distribusi | Unduhan sadar + manifest lisensi; bukan bundle diam-diam |

## Skenario ancaman dan mitigasi

1. **Token bocor lewat kode/commit/log**
   - Mitigasi: `.gitignore` menutup `local.properties`, build dir; audit pre-push pola `ghp_`,
     `BEGIN PRIVATE KEY`, `api_key=`; secret hanya di Secrets; rotasi token bila tersangkut.
2. **PR dari fork dieksekusi dengan secret**
   - Mitigasi: tidak memakai `pull_request_target` untuk menjalankan kode tak tepercaya;
     workflow PR hanya `contents: read`; job AI butuh secret hanya pada event issue/PR tepercaya
     dengan `permissions` minimal; tidak menjalankan perintah tak terverifikasi dari komentar fork.
3. **Prompt injection melalui issue/PR teks**
   - Mitigasi: agent baca `GEMINI.md`; aksi terbaca: tidak menghapus lisensi/atribusi, tidak menambah
     dependency tanpa URL+lisensi, tidak push ke `main`, tidak mengubah arsitektur terpilih diam-diam;
     hasil selalu berupa PR untuk review manusia.
4. **Workflow berlebihan / boros kuota gratis**
   - Mitigasi: concurrency `cancel-in-progress`; build berat (NDK/.NET) hanya `workflow_dispatch`;
     bukan tiap commit; tidak memicu panggilan AI pada setiap push.
5. **Keystore di artifact atau history**
   - Mitigasi: decode ke file sementara saat job, tidak diupload artifact; rilis memuat APK + checksums,
     bukan keystore; backup keystore oleh pemilik di luar repo.
6. **Aset berlisensi tidak jelas dibundel**
   - Mitigasi: `dependency-audit.yml` fail closed bila dependency/aset tanpa baris lisensi;
     SoundFont/model/voicebank punya registry sendiri; sampel tanpa lisensi = tidak dipakai.
7. **Audio/mic permission berlebihan**
   - Mitigasi: hanya deklarasi permission yang dipakai; `RECORD_AUDIO` ditambahkan pada fase rekaman
     dengan justifikasi, lalu diminta runtime.
8. **Aset proyek rusak saat cloud gagal**
   - Mitigasi: draft lokal aman; status offline ditampilkan jelas; cloud failure tidak menghapus proyek;
     simpan proyek sebagai JSON/MIDI di storage privat.

## Prinsip

- Permission terendah yang cukup; pin action ke SHA yang ditinjau; audit log terbaca;
  tidak ada klaim "gratis tanpa batas"; kegagalan build dilaparkan dengan kutipan log, bukan disembunyikan.
