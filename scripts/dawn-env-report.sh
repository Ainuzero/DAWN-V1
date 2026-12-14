#!/usr/bin/env bash
# Rekam tooling host untuk laporan build. Missing SDK/Gradle tidak menggagalkan:
# APK dibangun di GitHub Actions sesuai blueprint.
set -u
out="docs/env-report.txt"
{
  echo "DAWN V1 environment report — $(date -u +%Y-%m-%dT%H:%M:%SZ)"
  echo
  for cmd in git gh java javac gradle adb sdkmanager dotnet; do
    if command -v "$cmd" >/dev/null 2>&1; then
      ver="$($cmd --version 2>/dev/null | head -1 || true)"
      echo "OK   $cmd : ${ver:-installed}"
    else
      echo "MISS $cmd : not in PATH"
    fi
  done
  echo
  echo "ANDROID_HOME=${ANDROID_HOME:-<unset>}"
  echo "Catatan: host tanpa Android SDK/Gradle -> source-only; CI JDK 17 yang merakit APK."
} | tee "$out"
