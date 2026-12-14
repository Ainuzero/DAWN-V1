# Petunjuk build dan pasang (sementara Phase 0/1)

## Jalur utama: build di GitHub Actions (tanpa Android Studio)

1. Push repo ke GitHub (lihat `SECURITY.md` dan `docs/REPORT.md` blocker #1).
2. Tab **Actions** → **android-debug-apk** → **Run workflow**.
3. Unduh artifact `dawn-v1-debug-apk-build<N>` berisi APK debug + `apk-sha256.txt`.
4. Verifikasi checksum:
   ```bash
   sha256sum -c apk-sha256.txt
   ```
5. Pasang ke HP Infinix GT 30 Pro:
   - Salin APK via kabel/cloud, tap file, izinkan instalasi dari sumber itu sekali; atau
   - `adb install -r app-debug.apk` (USB debugging / adb Wi-Fi).
6. Smoke test: launch, buka Home, buat proyek, buka Credits, muat demo plan di AI/Piano Roll.

## Build lokal (opsional)

Prasyarat: JDK 17, Android SDK platform 34, Gradle 8.9+:

```bash
gradle wrapper --gradle-version 8.9
./gradlew :app:assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
```

Host ber-JDK 11 tanpa SDK hanya menghasilkan source; jangan paksa build di mesin tersebut.

## Rilis bertanda (Phase 11, belum aktif)

- Secret `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`,
  `ANDROID_KEY_PASSWORD` di Settings → Secrets and variables → Actions.
- Workflow `android-release.yml` hanya bekerja bila keystore ada; jangan meng-commit keystore.
- APK rilis, SHA-256, dan catatan rilis dibundel di GitHub Release; bukan di history git.

## Masalah umum

| Gejala | Tindakan |
|---|---|
| Workflow gagal `SDK location not found` | Pastikan `android-actions/setup-android@v3` jalan sebelum Gradle |
| AGP butuh JDK 17 | CI memakai Temurin 17; jangan build dengan JDK 11 untuk AGP 8.x |
| Sisa cache dependency | Jalankan ulang dengan `--refresh-dependencies` pada fork/branch uji |
| APK terpasang tapi crash | Laporkan via template bug dengan logcat; sertakan commit SHA, tanpa secret |
| Kuota Actions terbatas | Hanya dispatch manual untuk build berat; biarkan `android-ci` ringan di PR |
