# Security Policy

## Secret yang tidak boleh masuk repo

- GitHub PAT / token (`ghp_…`, `github_pat_…`), `GEMINI_API_KEY`, signing keystore dan
  password/alias, `google-services.json` produksi, dan data pribadi pengguna.
- Simpan secret **hanya** di GitHub → Settings → Secrets and variables → Actions, atau variabel
  lingkungan sesi. Jangan tulis ke kode, `local.properties`, commit message, issue, log, atau APK.

## Permissions workflow

- `android-ci.yml`: `contents: read`; tidak mengakses secret.
- `android-debug-apk.yml`: `contents: read`; artifact APK debug tanpa signing rahasia.
- `android-release.yml`: hanya jalan pada tag `v*` dan **berhenti aman** bila keystore secret kosong.
- Workflow Gemini: `workflow_dispatch` / event issue-PR tepercaya; permission minimal
  (`issues: write`, `pull-requests: write`, `contents: write` hanya saat diperlukan);
  tidak memberi secret ke `pull_request_target` dari fork.
- Semua workflow memakai `concurrency` dengan `cancel-in-progress`; action dipin ke SHA yang ditinjau.

## Pelaporan kerentanan

Buka privasi (Security → Report vulnerability) atau issue berlabel `security`. Jangan mempublikasikan
detail secret/kelainan eksploitasi sebelum perbaikan tersedia. Tempel log tanpa nilai secret.

## Keystore rilis

- Dibuat terpisah oleh pemilik; disimpan di Secrets dan cadangan aman di luar repo.
- Tidak pernah diupload ke artifact/log; rilis hanya memuat APK dan checksum SHA-256.

## Aset dan dependency

Lihat `docs/research/license-matrix.md` dan registry lisensi aset/model/voicebank. Dependensi baru
wajib tercatat URL + versi/commit + lisensi sebelum di-merge (`scripts/dependency-audit.sh`).

## Aturan agent (ringkas)

Agent tidak push langsung ke `main`; hasil berupa PR dengan tes, ringkasan, dan risiko yang diketahui.
Tidak menghapus atribusi/lisensi, tidak menambah dependency tanpa rationale lisensi, tidak
menyembunyikan kegagalan build.
