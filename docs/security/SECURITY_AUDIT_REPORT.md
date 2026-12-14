# DAWN V1 — Security & Privacy Audit Report (Phase 10)

Tanggal: 2026-12-14  
Versi Target: 1.0.0-alpha01  
Device Target: Infinix GT 30 Pro (Android 14+, ARM64)

## 1. Audit Izin Aplikasi (Permissions)
- `android.permission.INTERNET` (Opsional untuk fitur Cloud AI Director).
- **Zero Sensitive Permissions:** Tidak meminta `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`, atau `ACCESS_FINE_LOCATION`. Semua berkas proyek, cache audio, dan SoundFont disimpan dalam storage privat aplikasi (`context.filesDir` dan `context.cacheDir`) atau diekspor melalui Android Storage Access Framework (SAF).

## 2. Audit Kredensial & Secrets
- `GEMINI_API_KEY`: Disimpan eksklusif di GitHub Secrets, tidak pernah di-hardcode di kode Kotlin, commit git, atau log Android.
- Keystore Signing Release: Disimpan sebagai Base64 di GitHub Secrets (`RELEASE_KEYSTORE`), tidak di-commit ke repositori publik.

## 3. Ketahanan Memori & Stabilitas
- Audio Engine menggunakan buffer non-blocking `AudioTrack` dengan streaming chunk ringan (< 8KB per callback).
- Sintesis formant vokal dijalankan asinkron pada background thread untuk mencegah UI freezes atau ANR (Application Not Responding).
- Caching WAV di disk memastikan heap memori RAM tetap rendah (< 60MB).
