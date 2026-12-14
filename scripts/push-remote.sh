#!/usr/bin/env bash
# Push sejarah lokal ke remote GitHub lewat SSH.
# Pemakaian:
#   bash scripts/push-remote.sh <github-username> [repo-name] [branch]
# Contoh:
#   bash scripts/push-remote.sh Ainuzero DAWN-V1 autopilot/local-phase0-shell
#
# Default branch BUKAN main bila remote main sudah berisi sejarah lain (aman, tanpa force).
# Untuk menimpa main secara sengaja: FORCE_MAIN=1 bash scripts/push-remote.sh ... main
set -euo pipefail

USERNAME="${1:-}"
REPO="${2:-DAWN-V1}"
BRANCH="${3:-autopilot/local-phase0-shell}"

if [ -z "$USERNAME" ]; then
  echo "Usage: bash scripts/push-remote.sh <github-username> [repo-name] [branch]" >&2
  exit 1
fi

cd "$(dirname "$0")/.."

echo "== Cek koneksi SSH ke GitHub =="
ssh -o StrictHostKeyChecking=accept-new -T git@github.com || {
  echo "GAGAL: SSH belum dikenali GitHub. Tambahkan ~/.ssh/id_ed25519_dawnv1.pub di:"
  echo "https://github.com/settings/ssh/new"
  exit 1
}

REMOTE="git@github.com:${USERNAME}/${REPO}.git"
echo "== Remote: $REMOTE ==> branch: $BRANCH =="

git remote remove origin 2>/dev/null || true
git remote add origin "$REMOTE"
git fetch origin main:refs/remotes/origin-main 2>/dev/null || true

if [ "$BRANCH" = "main" ] && git rev-parse --verify refs/remotes/origin-main >/dev/null 2>&1; then
  if ! git merge-base main refs/remotes/origin-main >/dev/null 2>&1; then
    echo "ABORT: remote main punya sejarah berbeda dan tidak berbagi ancestor dengan lokal."
    echo "Jangan menimpa tanpa keputusan sadar. Opsi lain:"
    echo "  1) Push ke branch: bash scripts/push-remote.sh $USERNAME $REPO <branch>"
    echo "  2) Paksa menimpa (destruktif): FORCE_MAIN=1 bash scripts/push-remote.sh $USERNAME $REPO main"
    [ "${FORCE_MAIN:-0}" = "1" ] || exit 2
  fi
fi

git push -u origin "main:${BRANCH}"

cat <<'EOF'

Push selesai. Bila branch baru, buka PR secara manual di halaman repo:
  Compare & pull request -> branch ini -> base main.
Lihat docs/research/local-vs-remote-comparison.md sebelum menggabungkan dua sejarah.
EOF
