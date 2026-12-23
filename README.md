# SEWU DATA — Android Application

Aplikasi manajemen operasional Pasar Pring Sewu untuk pencatatan transaksi pedagang, data pedagang, kehadiran, statistik, dan laporan.

## Teknologi
- Kotlin
- Jetpack Compose
- MVVM
- Room Database
- Gradle Kotlin DSL

## Versi proyek
- **Version name:** `2.0.4`
- **Version code:** `7`
- **Application ID:** `com.example.sewu_data.batch2`
- **Minimum SDK:** API 24
- **Target SDK:** API 37

## Menjalankan proyek
1. Buka folder repository ini melalui Android Studio.
2. Pastikan Android SDK yang sesuai sudah terpasang.
3. Tunggu Gradle Sync selesai.
4. Pilih emulator/perangkat Android, lalu jalankan konfigurasi `app`.

## Dokumentasi
- [Dokumentasi fungsi dan pengujian](docs/DOCUMENTATION.md)
- [Panduan impor data historis](docs/IMPORT_DATA.md)
- [Design system dan riwayat UI/UX](docs/DESIGN_SYSTEM.md)
- [Catatan pengembangan](docs/DEVELOPMENT_HISTORY.md)
- [Riwayat perubahan](CHANGELOG.md)

## Data dan keamanan
- Data aplikasi disimpan secara lokal menggunakan Room Database.
- Kredensial demo, jika digunakan, hanya untuk demonstrasi lokal dan bukan untuk produksi.
- Jangan commit signing key (`.jks`/`.keystore`), password, token, atau file konfigurasi lokal.
- Untuk pembaruan aplikasi yang sudah terpasang, gunakan signing key yang sama dengan rilis sebelumnya.

## Status rilis
Source code ini menggunakan konfigurasi versi `2.0.4`. APK Release harus dibangun dan ditandatangani melalui Android Studio/Gradle pada lingkungan pengembang.
