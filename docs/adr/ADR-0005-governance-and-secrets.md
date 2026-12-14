# ADR-0005 — Governance repo: MIT untuk kode baru, secret di GitHub Secrets, CI minimal permission

- Status: **Accepted**
- Tanggal: 2026-12-14

## Keputusan

1. Kode baru DAWN V1 berlisensi **MIT** (`LICENSE`); ketiga file lisensi aset/model/voicebank terpisah.
2. Branch default `main`; perubahan fitur lewat branch/PR; commit conventional (`feat:`, `fix:`,
   `docs:`, `ci:`, `chore:`, `refactor:`).
3. Secret (PAT, `GEMINI_API_KEY`, keystore signing) **hanya** GitHub Secrets; tidak pernah masuk
   kode, log, issue, atau APK. Workflow memakai permission minimal dan concurrency cancel-in-progress.
4. Visibilitas repo (publik/privat) menunggu keputusan pengguna sebelum remote dibuat;
   default autopilot privat, tetapi blueprint mencatat publik menghemat kuota Actions — lihat `SECURITY.md`.
5. Audit dependensi/lisensi berjalan terjadwal; fail closed bila registry lisensi kosong untuk dependency terdaftar.

## Konsekuensi

- Pengguna tetap wajib membuat akun/secret sendiri, mengunduh APK, dan menguji di HP fisik.
- Aksi AI (Gemini) hanya pada issue/PR yang diizinkan, bukan push langsung ke `main`.
