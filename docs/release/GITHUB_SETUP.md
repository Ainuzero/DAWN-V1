# Setup GitHub (jalur SSH, repo publik)

Keputusan sesi: repo **publik**, push lewat **SSH**. `gh` tidak diberi token, jadi repo dibuat
manual di web; kunci SSH hanya untuk transport git. Bila nanti ingin PR/issue agent penuh, tambahkan
PAT sesuai `SECURITY.md` dan `GEMINI.md` (opsional, tidak wajib untuk build APK).

## 1. Tambahkan kunci publik

1. Buka <https://github.com/settings/ssh/new>.
2. Title: `dawn-v1-vm`.
3. Salin isi file `~/.ssh/id_ed25519_dawnv1.pub` (kunci ini hanya public; file private
   `~/.ssh/id_ed25519_dawnv1` tidak dibagikan ke mana pun).
4. Klik **Add SSH key**, lalu uji:

```bash
ssh -T git@github.com
# Harinya menyapa "Hi <username>! You've successfully authenticated..."
```

Fingerprint kunci:

```text
SHA256:EiB0CqwjOvvDCgALS7oGXoavOd5ndmKsYycVN+oI4ro dawn-v1-autopilot (ED25519)
```

## 2. Buat repo publik kosong

1. Buka <https://github.com/new>.
2. Owner: akun Anda. Repository name: `dawn-v1-studio` (boleh `dawn-v1`/`dawn-studio`).
3. Visibility: **Public**.
4. **Jangan** mencentang Add README, Add .gitignore, atau license — repo harus kosong agar
   commit lokal tidak konflik pada push pertama.
5. Klik **Create repository**. Jangan menyalin perintah `git remote add` dari halaman ini;
   script di bawah memakai SSH.

## 3. Push dari sesi ini

Remote `Ainuzero/DAWN-V1` ternyata sudah berisi sejarah lain (lihat
`docs/research/local-vs-remote-comparison.md`). Script tidak menimpa `main` secara diam-diam;
default-nya push ke branch aman:

```bash
bash scripts/push-remote.sh Ainuzero DAWN-V1 autopilot/local-phase0-shell
```

Bila setelah evaluasi Anda sengaja ingin menjadikan sejarah lokal sebagai `main` (menimpa
8 commit remote dari branch utama), gunakan secara sadar:

```bash
FORCE_MAIN=1 bash scripts/push-remote.sh Ainuzero DAWN-V1 main
```

Langkah script: verifikasi SSH, pasang remote SSH, detik ketidaksamaan sejarah, lalu push
`main` lokal ke branch tujuan. Tidak ada token yang ditulis ke file mana pun.

## 4. Bangun APK pertama

1. Buka tab **Actions** pada repo.
2. `android-ci` terpicu otomatis saat push `main`: unit test JVM + `assembleDebug`.
3. Pilih workflow **android-debug-apk** → **Run workflow** (manual, hemat menit):
   artifact `dawn-v1-debug-apk-build<N>` berisi APK debug dan `apk-sha256.txt`.
4. Verifikasi checksum lalu pasang sesuai `docs/release/install-guide.md`; target uji:
   Infinix GT 30 Pro.

## 5. Secret opsional (belum wajib)

| Secret | Kapan dipakai |
|---|---|
| `GEMINI_API_KEY` | Mengaktifkan workflow Gemini (dispatch/review/issue-task); workflow lain dilewati bila kosong |
| `ANDROID_KEYSTORE_BASE64` + `ANDROID_KEYSTORE_PASSWORD`/`KEY_ALIAS`/`KEY_PASSWORD` | Rilis signed APK pada Phase 11; debug APK tidak memerlukan ini |

Jangan pernah menaruh secret di file yang di-commit; `.gitignore` sudah menutup `*.jks`,
`*.keystore`, dan `secrets.properties`.

## Troubleshooting cepat

| Gejala | Perbaikan |
|---|---|
| `Permission denied (publickey)` di `ssh -T` | Public key belum tertambah/benar; ulangi langkah 1 |
| `Repository not found` | Username salah, repo belum dibuat, atau visibility salah untuk kredensial |
| `refusing to merge unrelated histories` | Repo tidak kosong; buat ulang kosong atau sinkronkan manual sebelum push |
| Actions tidak muncul di repo publik | Refresh tab; workflows terbaca setelah file `.github/workflows/` ter-push |
| Build gagal di CI | Unduh artifact `ci-failure-reports`, tempel log ke issue bug template (tanpa secret) |
