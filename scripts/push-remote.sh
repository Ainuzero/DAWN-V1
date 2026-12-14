#!/usr/bin/env bash
# Pasang remote SSH ke repo publik kosong yang dibuat manual di GitHub dan push main.
# Pemakaian: bash scripts/push-remote.sh <github-username> <repo-name>
# Contoh:    bash scripts/push-remote.sh budi12 dawn-v1-studio
set -euo pipefail

USERNAME="${1:-}"
REPO="${2:-dawn-v1-studio}"

if [ -z "$USERNAME" ]; then
  echo "Usage: bash scripts/push-remote.sh <github-username> <repo-name>" >&2
  exit 1
fi

cd "$(dirname "$0")/.."

echo "== Cek koneksi SSH ke GitHub =="
ssh -o StrictHostKeyChecking=accept-new -T git@github.com || {
  echo "GAGAL: SSH belum dikenali GitHub."
  echo "1) Buka https://github.com/settings/ssh/new"
  echo "2) Tambahkan public key: ~/.ssh/id_ed25519_dawnv1.pub"
  echo "3) Buat repo kosong (Public, tanpa README/license/gitignore), lalu jalankan ulang."
  exit 1
}

REMOTE="git@github.com:${USERNAME}/${REPO}.git"
echo "== Remote: $REMOTE =="

git remote remove origin 2>/dev/null || true
git remote add origin "$REMOTE"

echo "== Branch dan status =="
git branch --show-current
git status --short

echo "== Push main =="
git push -u origin main

cat <<'EOF'

Selesai push. Langkah berikut:
1. Buka tab Actions di repo.
2. Tunggu android-ci (push main memicu otomatis).
3. Jalankan manual workflow android-debug-apk; unduh APK + apk-sha256.txt dari artifact.
4. Pasang di HP: adb install -r app-debug.apk atau salin file ke HP dan tap.
5. Bila ingin agent Gemini otomatis, tambah secret GEMINI_API_KEY (lihat GEMINI.md); tidak wajib untuk build.
EOF
