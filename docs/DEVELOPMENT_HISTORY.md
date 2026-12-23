# Catatan Pengembangan SEWU DATA

Dokumen ini menggabungkan catatan implementasi dan perbaikan historis yang relevan.


---

<!-- Sumber: README_BATCH_2.md -->

# SEWU DATA — Batch 2 (Release Candidate 2.0.1)

Batch 2 adalah salinan pengembangan terpisah dari proyek SEWU DATA sebelumnya. Folder dan `applicationId` baru dipakai agar aplikasi ini dapat dibuka dan diuji berdampingan dengan versi lama.

## Fokus Batch 2

- Identitas visual pasar tradisional dengan warna Espresso, Terracotta, Parchment, Bamboo Green, dan Bamboo Gold.
- Beranda editorial: sapaan, ilustrasi pasar vektor, aktivitas transaksi terakhir, catatan kas, dan pedagang pilihan.
- Navigasi bawah untuk ponsel dan navigation rail untuk tablet (lebar layar 840 dp ke atas).
- Alur Input Transaksi, Riwayat, Pedagang, Statistik, dan Laporan terhubung ke Room Database; lihat `DOKUMENTASI_FUNGSI_DAN_PENGUJIAN.md` dan `CHANGELOG_RELEASE_2_0_1.md`.
- Database lokal Batch 2 dipisahkan menggunakan nama `sewu_data_batch2_database`.

## Menjalankan di Android Studio

1. Ekstrak `SEWU_DATA_BATCH_2.zip` ke folder kerja.
2. Buka folder `SEWU_DATA_BATCH_2` melalui **File → Open** di Android Studio.
3. Tunggu proses Gradle Sync. Pastikan Android SDK yang diminta oleh `app/build.gradle.kts` sudah terpasang.
4. Pilih emulator atau perangkat Android, kemudian tekan **Run**.

Tidak perlu menyalin file Batch 2 ke folder proyek lama. Buka proyek hasil ekstrak ini secara terpisah.

## Akun demo

| Peran | Username | Password |
|---|---|---|
| Admin | `admin` | `[disamarkan]` |
| Manajer | `manajer` | `[disamarkan]` |

Kredensial tersebut adalah kredensial demo lokal dari implementasi sebelumnya, bukan autentikasi server produksi.

## Aturan perhitungan

- 1 keping bambu = Rp2.000
- Potongan kas pengelola = 20% dari omzet
- Pendapatan bersih pedagang = 80% dari omzet

## Versi aplikasi

- Version code: `3`
- Version name: `2.0.1`
- Application ID tetap: `com.example.sewu_data.batch2`
- Nama database Room tetap: `sewu_data_batch2_database`

## Catatan status

- Batch 2 dibuat dari salinan arsip proyek SEWU_DATA2 terakhir yang tersedia pada percakapan ini.
- Perubahan hanya dilakukan di folder ini; file sumber/arsip sebelumnya tidak diedit.
- Gradle Build untuk release candidate ini belum dapat diverifikasi di lingkungan penyusunan karena wrapper perlu mengunduh Gradle 9.6.0 dan akses jaringan tidak tersedia. Lakukan **Gradle Sync**, **Build**, dan **Run** di Android Studio lokal.
- Data transaksi dan pedagang tersimpan lokal di perangkat/emulator. Belum ada sinkronisasi server pada paket ini.

## Dokumentasi dan pengujian

- `CHANGELOG_RELEASE_2_0_1.md`: perubahan pada kandidat rilis terbaru.
- `DOKUMENTASI_FUNGSI_DAN_PENGUJIAN.md`: daftar modul, aturan bisnis, akun demo, dan skenario uji penerimaan.


---

<!-- Sumber: README_BUILD_FIX.md -->

# SEWU_DATA — build fix 2.0.3.1

This package resolves duplicate Kotlin declarations found during the 2.0.3 build.

## Duplicate cleanup
- Kept `app/src/main/java/com/example/sewu_data/data/di/AppContainer.kt` because `SewuDataApp.kt` imports this exact package and this version performs the historical JSON import.
- Removed the obsolete duplicate `app/src/main/java/com/example/sewu_data/di/AppContainer.kt`.
- Kept only `ui/screens/traders/TradersScreen.kt`; the project source package does not include the duplicate `ui/traders/TradersScreen.kt`.

## Naming
- Gradle project name: `SEWU_DATA`
- Android launcher label: `SEWU_DATA`
- Namespace and applicationId are unchanged.
- Room database filename is unchanged: `sewu_data_batch2_database`.

## Build
Open this folder in Android Studio, Sync Gradle, then run `Build > Make Project`.

Version: 2.0.3.1 (versionCode 6). Full Android Gradle build must still be verified in Android Studio.


---

<!-- Sumber: README-PERBAIKAN.md -->

# SEWU DATA — Paket Perbaikan

## Yang diperbaiki
- Form Input Data menggunakan daftar pedagang aktif dari Room, bukan daftar statis.
- Dropdown pedagang, bulan, dan minggu menggunakan komponen Material 3.
- Tombol Catat Transaksi menyimpan `TransactionEntity` ke Room.
- Validasi transaksi dilakukan sebelum penyimpanan melalui `TransactionRepository`.
- Nilai omzet, potongan 20%, dan pendapatan bersih dihitung otomatis.
- Dashboard membaca total keping, omzet, pendapatan bersih, jumlah pedagang aktif, dan top performer dari database.
- Halaman Pedagang mendukung pencarian, tambah, edit, aktif/nonaktif, serta ringkasan transaksi per pedagang.
- Menonaktifkan pedagang tidak menghapus riwayat transaksi.
- Halaman Statistik menampilkan rekap dan peringkat pedagang berdasarkan transaksi tersimpan.
- Navigasi bawah sudah mengarah ke seluruh halaman tersebut.

## Aturan perhitungan
- 1 keping = Rp2.000
- Omzet = jumlah keping × Rp2.000
- Potongan pengelola = 20% dari omzet
- Pendapatan bersih = omzet − potongan

## Akun demo yang masih digunakan
- Admin: `admin` / `[disamarkan]`
- Manajer: `manajer` / `[disamarkan]`

Login saat ini masih validasi lokal untuk kebutuhan pengujian, belum autentikasi server.

## Catatan penting
- Data disimpan secara lokal pada database Room di perangkat.
- Paket ini belum mengimplementasikan sinkronisasi cloud/API. Retrofit masih sebatas dependency.
- Database baru akan diisi otomatis dengan lima data awal `Pedagang 01` sampai `Pedagang 05` oleh `TraderRepository.seedDefaultTraders()`.
- Tahun transaksi masih dikunci ke 2026 sesuai implementasi awal.
- Data awal pedagang merupakan data contoh; ubah melalui halaman Pedagang sesuai data nyata.
- Build belum dapat diverifikasi di lingkungan penyusunan paket karena Gradle Wrapper perlu mengunduh Gradle 9.6.0, sedangkan akses jaringan lingkungan ini tidak tersedia.

## Cara membuka
1. Ekstrak ZIP.
2. Buka folder `SEWU_DATA2_FIXED` melalui Android Studio.
3. Pastikan Android SDK terpasang dan Gradle JDK menggunakan JDK 17 atau versi yang kompatibel dengan konfigurasi Android Gradle Plugin proyek.
4. Tunggu Gradle Sync selesai.
5. Jalankan `Build > Make Project`.
6. Jika berhasil, jalankan aplikasi pada emulator atau perangkat Android.

Jika sebelumnya aplikasi sudah terpasang dan memiliki data uji, jangan menghapus data aplikasi sebelum melakukan backup karena data Room tersimpan di perangkat.


---

<!-- Sumber: README-PEDAGANG-DETAIL.md -->

# Pembaruan Modul Manajemen Pedagang

## Perubahan
- Menambahkan tombol **Detail** pada setiap kartu pedagang.
- Dialog detail menampilkan nama, telepon, alamat, dan status pedagang.
- Ringkasan transaksi: jumlah transaksi, total keping, omzet, potongan pengelola, dan pendapatan bersih.
- Filter riwayat transaksi berdasarkan bulan atau seluruh periode.
- Daftar riwayat menampilkan bulan/tahun, minggu, keping, omzet, potongan, dan hasil bersih.
- Data dibaca dari Room melalui aliran transaksi yang sudah digunakan oleh layar pedagang.

## File yang diubah
`app/src/main/java/com/example/sewu_data/ui/screens/traders/TradersScreen.kt`

## Catatan pengujian
Build belum dapat diverifikasi di lingkungan ini karena Gradle Wrapper perlu mengunduh Gradle 9.6.0 dari `services.gradle.org`, sedangkan koneksi DNS ke host tersebut tidak tersedia. Silakan lakukan Gradle Sync dan Build di Android Studio.


---

<!-- Sumber: PANDUAN_REVISI_LAYOUT_NAV_LOGOUT.md -->

# SEWU DATA - Revisi Layout, Navigasi, dan Logout

## Perubahan
1. Bottom navigation diringkas menjadi 4 item: Beranda, Input Data, Riwayat, Lainnya.
2. Menu Lainnya berisi Data Pedagang, Statistik, Laporan, dan Keluar.
3. Keluar menampilkan dialog konfirmasi, lalu mengembalikan aplikasi ke LoginScreen.
4. Pengguna dapat memilih hak akses Admin atau Manajer dan login kembali.
5. Pengelolaan inset status bar diseragamkan agar area konten ant halaman lebih konsisten.
6. Data Room tidak dihapus dan struktur database tidak diubah.

## Pengujian
- Build/Sync project.
- Periksa posisi header pada Dashboard, Input, Riwayat, Pedagang, Statistik, dan Laporan.
- Buka Lainnya dan navigasikan ke Pedagang, Statistik, Laporan.
- Pilih Keluar lalu Batal; pastikan tetap di aplikasi.
- Pilih Keluar lalu konfirmasi; pastikan kembali ke Login.
- Login kembali sebagai Admin dan Manajer.

Catatan: kompilasi belum diverifikasi di lingkungan pembuat arsip karena Gradle 9.6.0 tidak dapat diunduh (UnknownHostException services.gradle.org).


---

<!-- Sumber: PANDUAN_REVISI_NAVIGASI_TERPADU.md -->

# SEWU DATA – Navigasi Terpadu

## Perubahan
- Navigasi bawah disederhanakan menjadi Beranda, Transaksi, Pedagang, dan Analisis.
- Transaksi menggabungkan Input Transaksi dan Riwayat melalui dua tab.
- Analisis menggabungkan Statistik dan Laporan melalui dua tab.
- Header aplikasi bersama menampilkan identitas SEWU DATA dan menu profil.
- Menu profil menampilkan nama pengguna/peran, Ganti Pengguna, dan Keluar dari Akun.
- Dialog konfirmasi ditampilkan sebelum Keluar dari Akun.
- Informasi username dan role login diteruskan dari MainActivity ke header.
- Padding status bar yang sebelumnya tersebar pada masing-masing layar dipusatkan pada header utama untuk menyamakan posisi konten.

## File utama yang diubah
- `ui/navigation/MainScaffold.kt`
- `MainActivity.kt`
- `ui/screens/Dashboard/DashboardScreen.kt`
- `ui/screens/input/InputScreen.kt`
- `ui/screens/history/HistoryScreen.kt`
- `ui/screens/traders/TradersScreen.kt`
- `ui/screens/statistics/StatisticsScreen.kt`
- `ui/screens/reports/ReportsScreen.kt`

## Catatan
- Fungsi CRUD dan perhitungan pada layar yang sudah ada dipertahankan; layar hanya dikelompokkan melalui tab.
- Login saat ini tetap menggunakan kredensial lokal/demo yang sudah ada di MainActivity, belum autentikasi server.
- Build belum dapat diverifikasi di lingkungan ini karena Gradle Wrapper memerlukan unduhan Gradle 9.6.0 dan koneksi ke `services.gradle.org` gagal (UnknownHostException). Jalankan Sync Project with Gradle Files lalu Build > Make Project di Android Studio.


---

<!-- Sumber: PANDUAN_UPDATE_LAPORAN.md -->

# Panduan Update Modul Laporan SEWU DATA

## Fitur
- Laporan mingguan, bulanan, tahunan, dan per pedagang.
- Filter tahun dan pedagang; filter bulan pada laporan bulanan/mingguan; filter minggu pada laporan mingguan.
- Ringkasan jumlah transaksi, keping, omzet, potongan pengelola, dan pendapatan bersih.
- Ekspor PDF melalui penyimpanan dokumen Android.
- Ekspor Excel `.xlsx` berbasis Office Open XML tanpa library eksternal.
- Semua data laporan berasal dari Room Database lokal.

## File yang ditambahkan
- `app/src/main/java/com/example/sewu_data/ui/screens/reports/ReportsScreen.kt`
- `app/src/main/java/com/example/sewu_data/data/export/ReportExportData.kt`
- `app/src/main/java/com/example/sewu_data/data/export/ReportExporter.kt`

## File yang diperbarui
- `app/src/main/java/com/example/sewu_data/ui/navigation/MainScaffold.kt` — menambahkan menu Laporan.

## Cara menggunakan
1. Buka menu **Laporan** pada navigasi bawah.
2. Pilih jenis laporan: Mingguan, Bulanan, Tahunan, atau Per Pedagang.
3. Atur tahun, pedagang, dan filter periode yang tersedia.
4. Periksa ringkasan dan rincian rekapitulasi.
5. Tekan **Ekspor PDF** atau **Ekspor Excel**.
6. Pilih lokasi penyimpanan melalui pemilih dokumen Android.

## Catatan teknis
- Tidak ada perubahan skema Room atau migrasi database.
- Tidak ada transaksi atau data pedagang yang dihapus.
- File `.xlsx` dibuat menggunakan ZIP dan XML standar Office Open XML.
- Ekspor menggunakan Storage Access Framework; aplikasi tidak memerlukan izin penyimpanan umum.
- Kompilasi final perlu diuji melalui Android Studio pada komputer pengembang.


---

<!-- Sumber: PANDUAN_UPDATE_RIWAYAT.md -->

# SEWU DATA — Pembaruan Riwayat Transaksi

## Perubahan
- Detail transaksi melalui tombol Detail.
- Edit transaksi dengan hitung ulang omzet, potongan pengelola, dan pendapatan bersih.
- Hapus transaksi dengan dialog konfirmasi.
- Filter berdasarkan pedagang, bulan/tahun, dan minggu.
- Pengurutan terbaru, terlama, omzet tertinggi, dan omzet terendah.
- Ringkasan jumlah transaksi, keping, omzet, potongan, dan pendapatan bersih mengikuti filter aktif.
- Validasi satu transaksi untuk setiap kombinasi pedagang, bulan, tahun, dan minggu.
- Room database dinaikkan ke versi 2 dengan migrasi 1 ke 2 dan unique index.

## Aturan transaksi unik
Kunci unik: `traderId + month + year + week`.
Jika periode yang sama sudah terisi, transaksi baru ditolak. Perbaikan dilakukan melalui Edit.

## Catatan migrasi
Migrasi tidak menghapus data transaksi lama. Jika database versi sebelumnya ternyata sudah memiliki data duplikat pada kombinasi pedagang/bulan/tahun/minggu, pembuatan unique index akan gagal daripada menghapus data secara otomatis. Dalam kondisi tersebut, data duplikat perlu ditinjau dan diselesaikan terlebih dahulu.

## Pengujian
Build belum dapat diverifikasi di lingkungan pembuatan karena Gradle Wrapper perlu mengunduh Gradle 9.6.0 dari `services.gradle.org`, tetapi koneksi DNS tidak tersedia. Jalankan Sync Project, Build, lalu uji pada emulator/perangkat.


---

<!-- Sumber: PANDUAN_UPDATE_STATISTIK.md -->

# Pembaruan Modul Statistik SEWU DATA

## Fitur
- Filter statistik berdasarkan tahun dan pedagang.
- Ringkasan jumlah transaksi, total keping, omzet, potongan pengelola, dan pendapatan bersih.
- Grafik omzet per bulan untuk tahun terpilih.
- Grafik perbandingan omzet per tahun saat filter Semua Tahun dipilih.
- Penanda periode dengan omzet tertinggi.
- Peringkat lima pedagang berdasarkan omzet pada filter yang sedang aktif.
- Komposisi omzet, potongan pengelola, dan pendapatan bersih.
- Tampilan keadaan kosong ketika belum ada transaksi sesuai filter.

## Sumber data dan perhitungan
Semua data dibaca secara reaktif dari `TransactionRepository.allTransactions` dan `TraderRepository.allTraders` yang bersumber dari Room. Filter tidak mengubah atau menghapus data transaksi.

Ringkasan menggunakan jumlah nilai yang telah tersimpan pada transaksi:
- Omzet: penjumlahan `omzet`.
- Potongan: penjumlahan `deductionAmount`.
- Pendapatan bersih: penjumlahan `netIncome`.

## File yang diperbarui
- `app/src/main/java/com/example/sewu_data/ui/screens/statistics/StatisticsScreen.kt`

Tidak ada perubahan skema Room atau data transaksi untuk pembaruan ini.


---

<!-- Sumber: CHANGELOG_TRANSACTION_STEP_01.md -->

# SEWU DATA Batch 2 — Perbaikan Transaksi Step 01

## Fokus
Menyempurnakan alur input dan penyimpanan transaksi tanpa mengubah identitas visual utama.

## Perubahan
- Tahun transaksi tidak lagi dikunci pada 2026; pilihan tahun tersedia dari 2000 sampai tahun berjalan.
- Nilai awal bulan, tahun, dan minggu mengikuti tanggal perangkat.
- ID pedagang disimpan sebagai state form, bukan menyimpan objek entity secara langsung.
- State form input memakai `rememberSaveable` agar lebih tahan terhadap perubahan konfigurasi/rekomposisi.
- Tombol Catat Transaksi tetap dapat ditekan saat data belum lengkap (kecuali ketika proses simpan berlangsung) agar validasi memberi umpan balik.
- Ditambahkan petunjuk ketika belum ada pedagang aktif dan keterangan aturan satu transaksi per pedagang per periode mingguan.
- Input keping dibatasi sampai 9 digit dan diberi validasi jumlah harus lebih dari nol.
- Validasi repository diperketat: bulan, tahun, minggu, jumlah keping, harga Rp2.000/keping, potongan 20%, dan seluruh hasil perhitungan harus konsisten.
- Penanganan duplikasi dibuat lebih ramah saat pemeriksaan repository maupun saat indeks unik Room menolak penyimpanan.
- Menggunakan `Calendar` agar pemilihan tanggal kompatibel dengan minSdk 24 tanpa bergantung pada API `java.time`.

## Aturan bisnis yang dipertahankan
- 1 keping bambu = Rp2.000.
- Potongan pengelola = 20% dari omzet.
- Pendapatan bersih = 80% dari omzet.
- Satu pedagang hanya memiliki satu catatan untuk kombinasi bulan, tahun, dan minggu yang sama; perubahan catatan dilakukan melalui Riwayat.
- Data tetap disimpan lokal menggunakan Room.

## File yang diubah
- `app/src/main/java/com/example/sewu_data/ui/screens/input/InputScreen.kt`
- `app/src/main/java/com/example/sewu_data/data/repository/TransactionRepository.kt`

## Status pengujian
- Pemeriksaan isi arsip dilakukan setelah paket dibuat.
- Gradle build belum dapat dijalankan di lingkungan penyusunan karena Gradle Wrapper harus mengambil distribusi Gradle dari internet. Build harus diverifikasi melalui Android Studio pada perangkat pengguna.


---

<!-- Sumber: CHANGELOG_WARNING_CLEANUP.md -->

# SEWU DATA - Warning Cleanup

Pembaruan ini membersihkan warning deprecated yang muncul pada hasil `:app:compileDebugKotlin`.

## Perubahan

1. Ikon `ReceiptLong` pada navigasi menggunakan `Icons.AutoMirrored.Filled.ReceiptLong`.
2. Semua pembuatan `Locale("id", "ID")` diganti dengan `Locale.forLanguageTag("id-ID")` dan dipakai ulang melalui konstanta locale per screen/exporter.
3. Semua `Modifier.menuAnchor()` tanpa argumen diganti dengan `menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)` karena seluruh field dropdown terkait bersifat read-only.

## File yang diperbarui

- `ui/navigation/MainScaffold.kt`
- `ui/screens/Dashboard/DashboardScreen.kt`
- `ui/screens/history/HistoryScreen.kt`
- `ui/screens/input/InputScreen.kt`
- `ui/screens/reports/ReportsScreen.kt`
- `ui/screens/statistics/StatisticsScreen.kt`
- `ui/screens/traders/TradersScreen.kt`
- `data/export/ReportExporter.kt`

Tidak ada perubahan skema Room, data transaksi, atau aturan bisnis.

## Validasi

Pencarian statis memastikan pola deprecated yang disebut pada log build tidak lagi ditemukan di source Kotlin. Kompilasi penuh belum dapat dijalankan di lingkungan penyusunan arsip karena Gradle Wrapper perlu mengunduh Gradle 9.6.0 dari `services.gradle.org`, yang tidak dapat diakses akibat DNS.
