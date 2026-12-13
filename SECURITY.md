# Security Policy

## Pelaporan Kerentanan & Kebocoran Secret
Jika Anda menemukan celah keamanan atau kebocoran kredensial (seperti API key atau signing keystore), **jangan** buka issue publik. Laporkan langsung ke pemilik repository.

## Aturan GitHub Actions
- Gunakan `permissions` seminimal mungkin.
- Pin semua GitHub Actions ke versi/commit SHA yang telah ditinjau.
- Jangan pernah mengekspos `secrets` ke Pull Request dari fork eksternal.
