#!/usr/bin/env bash
# Audit dependency coordinates vs DEPENDENCIES.md dan keberadaan registry lisensi.
# Dipakai oleh dependency-audit.yml; fail closed bila ada yang tidak tercatat.
set -u
cd "$(dirname "$0")/.."

fail=0
required=(
  "DEPENDENCIES.md"
  "THIRD_PARTY_NOTICES.md"
  "ASSET_LICENSES.md"
  "MODEL_LICENSES.md"
  "VOICEBANK_LICENSES.md"
)
for f in "${required[@]}"; do
  if [ ! -s "$f" ]; then
    echo "FAIL: registry kosong/tidak ada: $f"
    fail=1
  else
    echo "PASS: registry $f"
  fi
done

python3 - <<'PY'
import re, sys, pathlib
build_path = pathlib.Path("app/build.gradle.kts")
depdoc = pathlib.Path("DEPENDENCIES.md").read_text(encoding="utf-8")
text = build_path.read_text(encoding="utf-8")
coords = re.findall(
    r'(?:implementation|testImplementation|debugImplementation|androidTestImplementation)\("([^"]+)"\)',
    text,
)
missing = []
for coord in coords:
    parts = coord.split(":")
    token = parts[-1]
    if token not in depdoc:
        missing.append(coord)
if missing:
    print("FAIL: dependency tanpa baris di DEPENDENCIES.md:")
    for m in missing:
        print(" -", m)
    sys.exit(1)
print(f"PASS: {len(coords)} dependency coordinate tercatat di DEPENDENCIES.md")
PY
[ "$fail" -eq 0 ] || exit 1
