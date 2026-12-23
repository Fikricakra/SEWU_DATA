SEWU DATA - Patch autentikasi password awal

File:
- MainActivity.kt (ganti file lama)
- data/auth/LocalAuthManager.kt (file baru)
- ui/screens/auth/InitialPasswordSetupScreen.kt (file baru)

Penting:
1. Patch ini tidak mengubah Room, database, entitas, DAO, versi database, maupun dataset.
2. Pastikan package dan nama warna di project sama dengan yang digunakan source saat ini.
3. Build dan uji pada emulator/perangkat sebelum membuat APK release.
4. Pengaturan password disimpan di SharedPreferences lokal terpisah dari Room.
5. Jika data aplikasi dihapus/uninstall, pengaturan password lokal juga dapat hilang. Jangan clear data aplikasi.
6. Mekanisme ini adalah autentikasi lokal pada satu perangkat, bukan autentikasi server atau sinkronisasi multi-perangkat.
7. Simpan password admin/manajer di tempat aman; tidak tersedia pemulihan otomatis jika keduanya terlupa.
