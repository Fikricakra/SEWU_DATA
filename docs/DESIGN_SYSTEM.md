# Design System dan Riwayat UI/UX SEWU DATA


---

<!-- Sumber: PANDUAN_IDENTITAS_VISUAL_2_0_2.md -->

# SEWU DATA 2.0.2 — Identitas Visual

## Aset baru
- `sewu_brand_lockup.webp`: logo utama untuk layar login.
- `sewu_app_icon.webp`: ikon merek untuk header aplikasi.
- `sewu_pasar_pring_sewu.webp`: foto asli kegiatan Pasar Pring Sewu/Binangun pada hero Beranda.
- `sewu_launcher_foreground.png` + adaptive icon XML: ikon launcher Android.
- `mipmap-*`: ikon launcher raster untuk perangkat Android lama.

## Lokasi aset
`app/src/main/res/drawable-nodpi/`

## Lokasi pemakaian
- `LoginScreen.kt`: logo utama.
- `MainScaffold.kt`: logo di top bar.
- `DashboardScreen.kt`: foto hero menggantikan ilustrasi generik.
- `AndroidManifest.xml` menggunakan `@mipmap/ic_launcher` dan `@mipmap/ic_launcher_round`.

## Catatan
- Application ID tetap `com.example.sewu_data.batch2`.
- Nama database Room tidak diubah.
- Tidak ada perubahan pada skema database atau logika transaksi.
- Versi aplikasi dinaikkan menjadi 2.0.2 (versionCode 4).


---

<!-- Sumber: UIUX_DESIGN_SYSTEM_UPDATE.md -->

# SEWU DATA – UI/UX Design System Update

## Pembaruan

- Menyatukan warna Material 3 surface/container agar mengikuti palet krem SEWU DATA.
- Dialog logout, tambah/edit/detail pedagang, dan detail/edit/hapus transaksi menggunakan latar parchment, sudut membulat, serta elevasi tonal minimal.
- Dropdown profil menggunakan surface putih dan bentuk membulat.
- Navigasi bawah menggunakan warna ikon/teks terracotta saat aktif, muted brown saat tidak aktif, dan indikator krem-terakota.
- Dashboard: empat KPI utama (omzet, pendapatan bersih, keping, potongan) dan satu panel ringkas (pedagang aktif, total transaksi).
- Label grafik Dashboard diperbesar dan periode diringkas agar lebih mudah dibaca.
- Statistik: dua KPI utama, satu panel indikator pendukung, serta komposisi pendapatan bersih/potongan dalam satu stacked bar.
- Label grafik Statistik dibuat konsisten minimal 10sp.

## File utama yang diperbarui

- `app/src/main/java/com/example/sewu_data/ui/theme/Theme.kt`
- `app/src/main/java/com/example/sewu_data/ui/navigation/MainScaffold.kt`
- `app/src/main/java/com/example/sewu_data/ui/screens/Dashboard/DashboardScreen.kt`
- `app/src/main/java/com/example/sewu_data/ui/screens/statistics/StatisticsScreen.kt`
- `app/src/main/java/com/example/sewu_data/ui/screens/traders/TradersScreen.kt`
- `app/src/main/java/com/example/sewu_data/ui/screens/history/HistoryScreen.kt`

## Yang tidak diubah

- Skema dan isi database Room.
- DAO, Repository, dan aturan satu transaksi per pedagang/periode.
- Proses pencatatan, edit, dan hapus transaksi.
- Filter data dan perhitungan keuangan.
- Ekspor PDF dan Excel.

## Validasi

- Pemeriksaan sintaks dasar Kotlin tidak menemukan error parser.
- Build Gradle penuh belum dapat dijalankan di lingkungan penyusunan karena Gradle Wrapper harus mengunduh Gradle 9.6.0 dari `services.gradle.org`, yang tidak dapat dijangkau (DNS/network). Silakan lakukan `Build > Make Project` di Android Studio sebelum mengganti project kerja.


---

<!-- Sumber: UI_UX_REFINEMENT.md -->

# SEWU DATA — UI/UX Refinement 01

## Baseline
Project source supplied by the user in `SEWU_DATA2(2).zip`.

## Changes
- Added reusable `SewuPageHeader` for consistent eyebrow, title, and subtitle typography.
- Removed the repeated `SEWU DATA` label from the Dashboard body; app identity remains in the global app bar.
- Standardized screen content padding to 18 dp horizontal and 14 dp vertical for Dashboard, Input, History, Traders, Statistics, and Reports.
- Set nested screen Scaffolds to zero content window insets in Input, History, and Traders to avoid additional system-bar spacing within the parent Scaffold.
- Added optional page headers to Input, History, Statistics, and Reports so hub screens own their header and avoid duplicate page titles.
- Added shared Transaksi and Analisis hub headers with segmented tabs.
- Kept each tab's saveable UI state under a separate SaveableStateHolder key.
- Changed bottom navigation surface to the parchment palette for consistency with the app color system.

## Preserved
- Room entities, DAOs, repositories, and database schema.
- Transaction calculations and uniqueness rules.
- Existing Dashboard, Input, History, Traders, Statistics, Reports, and export behavior.
- Four primary navigation items and profile/logout flow.

## Build verification
A local Gradle build could not be run in this environment because the Gradle 9.6.0 wrapper distribution was not cached and `services.gradle.org` could not be resolved (DNS/network restriction). Run Gradle Sync and `:app:assembleDebug` in Android Studio to verify against the local SDK/dependency cache.


---

<!-- Sumber: CHANGELOG_UIUX_REFINEMENT_02.md -->

# SEWU DATA — UI/UX Refinement 02

## Perubahan

1. Riwayat transaksi sekarang memakai satu `LazyColumn` untuk seluruh konten: header (bila berdiri sendiri), pencarian, filter, ringkasan, judul daftar, dan semua kartu transaksi. Dengan begitu area gulir mencakup halaman, bukan hanya ruang kecil di bawah filter.
2. Tab Laporan tidak lagi mengulang kartu `Ringkasan Keuangan` yang sudah tersedia di tab Statistik.
3. Kartu `TOTAL REKAPITULASI` tambahan di layar Laporan dihilangkan agar tidak menggandakan metrik yang sama. Total agregat tetap dihitung dan disertakan dalam ekspor PDF/Excel; rincian per kelompok tetap ditampilkan pada layar.
4. Komposisi keuangan di tab Statistik sekarang menampilkan persentase dan progress bar, bukan mengulang nominal omzet/potongan/bersih yang sudah ada di kartu ringkasan.

## Tidak diubah

- Struktur database Room, entity, DAO, dan repository.
- Aturan satu transaksi per pedagang untuk kombinasi bulan, tahun, dan minggu.
- Proses edit/hapus transaksi.
- Isi payload ekspor PDF dan Excel.
- Navigasi 4 menu dan tab gabungan.

## Validasi

- Struktur ZIP diperiksa setelah dibuat.
- Perubahan sumber dibatasi pada `HistoryScreen.kt`, `ReportsScreen.kt`, dan `StatisticsScreen.kt`.
- Build Gradle penuh belum dijalankan di lingkungan pembuatan arsip karena distribusi Gradle 9.6.0 tidak tersedia secara lokal dan unduhan Gradle tidak dapat dipastikan.


---

<!-- Sumber: CHANGELOG_UIUX_REFINEMENT_03.md -->

# UI/UX Refinement 03 — Statistik Minimalis

## Perubahan utama

- Ringkasan Statistik disederhanakan menjadi dua KPI utama: Total Omzet dan Pendapatan Bersih.
- Jumlah Transaksi dan Total Keping dipindahkan ke satu panel indikator pendukung.
- Potongan Pengelola (20%) ditampilkan sebagai satu baris ringkas di panel yang sama.
- Komposisi Keuangan tidak lagi menampilkan baris nominal yang mengulang ringkasan; visualisasi diubah menjadi satu stacked bar 80% pendapatan bersih dan 20% potongan.
- Ukuran judul dan jarak antar elemen pada bagian ringkasan sedikit dipadatkan.

## Yang tidak diubah

- Perhitungan omzet, potongan, dan pendapatan bersih.
- Filter tahun dan pedagang.
- Grafik perkembangan omzet.
- Peringkat pedagang.
- Database Room, DAO, Repository, dan data transaksi.
- Tab Laporan dan mekanisme ekspor PDF/Excel.

## Pengujian

- ZIP diperiksa integritasnya setelah dibuat.
- Build Android harus dijalankan kembali di Android Studio pengguna.


---

<!-- Sumber: CHANGELOG_UIUX_REFINEMENT_04.md -->

# UI/UX Refinement 04 — Form & Filter Fields

## Perubahan
- Menambahkan komponen reusable `SewuDropdownField` untuk dropdown pada formulir transaksi, filter statistik, dan pengaturan laporan.
- Menyamakan warna latar krem, border tipis CardBorder, radius 12 dp, label sekunder, dan indikator dropdown terracotta.
- Mengganti dropdown pedagang, bulan, tahun, dan minggu pada Input Transaksi dengan komponen desain bersama.
- Memperhalus input Jumlah Keping dengan latar Parchment, border CardBorder, fokus Terracotta, dan satuan Keping.
- Menggunakan komponen dropdown yang sama pada Filter Statistik dan Pengaturan Laporan.
- Merapikan padding dan jarak vertikal pada panel filter.

## Yang tidak diubah
- Perhitungan omzet, potongan pengelola 20%, dan pendapatan bersih.
- Penyimpanan transaksi ke Room.
- Logika filter statistik/laporan dan proses ekspor PDF/Excel.

## Validasi
- Percobaan `:app:compileDebugKotlin` belum dapat dijalankan sampai selesai karena Gradle Wrapper perlu mengunduh Gradle 9.6.0 dan lingkungan tidak dapat mengakses `services.gradle.org` (UnknownHostException).
- Silakan Sync Project with Gradle Files dan jalankan Build > Make Project di Android Studio.


---

<!-- Sumber: CHANGELOG_HYBRID_STAGE_02_DASHBOARD.md -->

# SEWU DATA — Hybrid Senior-Friendly Stage 02 (Dashboard)

## Changes
- Reduced Dashboard summary to four key metrics: Total Omzet, Pendapatan Bersih, Total Keping, and Pedagang Aktif.
- Moved Potongan Pengelola and Total Transaksi out of the Dashboard summary; detailed figures remain in Analisis.
- Added a prominent, 60 dp minimum-height **Catat Transaksi** action on the Dashboard.
- The action opens the Transaksi section and explicitly selects the Input Transaksi tab.
- Increased Dashboard KPI card minimum height and label/value typography for readability.
- Increased ranking rows, latest transaction details, and chart labels where the compact chart layout permits.
- Kept the six latest monthly data points, all calculations, Room data streams, ranking logic, and latest transaction logic unchanged.

## Data and behavior
- No Room entities, DAO queries, migrations, or stored records were changed.
- No financial formulas were changed.
- The dashboard action only changes navigation state to the Input Transaksi tab.

## Validation
- Source changes and navigation call sites were inspected.
- A full Gradle/Kotlin build was not run in this environment; please run Build > Make Project in Android Studio.


---

<!-- Sumber: CHANGELOG_HYBRID_STAGE_03_INPUT.md -->

# SEWU DATA — Hybrid Senior-Friendly Stage 03: Input Transaksi

## Perubahan UI/UX
- Form input transaksi disusun menjadi tiga langkah: pilih pedagang/periode, masukkan jumlah keping, dan periksa hasil transaksi.
- Ukuran dropdown pada formulir input diperbesar melalui opsi `seniorFriendly` tanpa memaksa filter Statistik/Laporan ikut berubah.
- Input jumlah keping menggunakan angka 24sp, tinggi minimum 68dp, dan satuan yang lebih jelas.
- Tahun 2026 ditampilkan sebagai informasi tetap, bukan dropdown nonaktif.
- Tombol Simpan Transaksi diperbesar menjadi 62dp dan tetap dapat ditekan agar validasi dapat memberi petunjuk yang jelas.
- Aturan satu transaksi per pedagang untuk kombinasi bulan/tahun/minggu ditampilkan sebelum penyimpanan.
- Setelah transaksi berhasil disimpan, tersedia tombol untuk membuka tab Riwayat.
- Pesan error duplikasi diterjemahkan menjadi instruksi yang mudah dipahami.

## File yang diubah
- `app/src/main/java/com/example/sewu_data/ui/screens/input/InputScreen.kt`
- `app/src/main/java/com/example/sewu_data/ui/components/SewuDropdownField.kt`
- `app/src/main/java/com/example/sewu_data/ui/navigation/MainScaffold.kt`

## Logika yang dipertahankan
- Harga per keping Rp2.000.
- Potongan pengelola 20%.
- Pendapatan bersih 80% dari omzet.
- Satu transaksi per pedagang untuk satu kombinasi bulan, tahun, dan minggu.
- Penyimpanan transaksi tetap melalui Room/TransactionRepository.
- Tidak ada perubahan skema database.

## Validasi
- Integritas arsip ZIP diperiksa setelah dibuat.
- Build Gradle penuh perlu dijalankan di Android Studio pengguna untuk memastikan kompilasi pada konfigurasi lokal.


---

<!-- Sumber: CHANGELOG_HYBRID_STAGE_04_PEDAGANG.md -->

# SEWU DATA — Hybrid Senior-Friendly Stage 04: Pedagang

## Perubahan UI/UX
- Daftar pedagang memakai nama 18sp, informasi sekunder 14sp, dan metrik 16sp.
- Kolom pencarian memiliki area input minimum 60dp, ikon pencarian, dan tombol hapus pencarian.
- Pencarian mendukung nama dan nomor telepon pedagang.
- Tombol tambah menggunakan Extended FAB dengan label "Tambah Pedagang" agar fungsi mudah dikenali.
- Kartu pedagang menampilkan status, total keping, total omzet, serta tiga aksi yang diberi label jelas.
- Status aktif/nonaktif tidak lagi menjadi chip yang dapat ditekan sekaligus memiliki tombol tindakan terpisah; status ditampilkan sebagai informasi dan tindakan tersedia pada tombol tersendiri.
- Aksi Aktifkan/Nonaktifkan meminta konfirmasi dan menjelaskan dampaknya terhadap transaksi baru serta keamanan riwayat lama.
- Dialog Tambah dan Ubah memakai field lebih besar, tipografi 16sp, keyboard sesuai jenis data, alamat multi-baris, dan tombol Simpan yang lebih jelas.
- Dialog Detail menampilkan ringkasan dan riwayat transaksi dengan tipografi lebih mudah dibaca serta filter bulan berukuran besar.
- Empty state pencarian/data dibuat lebih jelas.

## Data dan aturan bisnis
- Tidak ada perubahan pada `TraderEntity`, `TraderDao`, `TraderRepository`, `TransactionEntity`, atau skema Room.
- Pedagang tidak dihapus permanen melalui layar ini.
- Menonaktifkan pedagang hanya mengubah `isActive`; riwayat transaksi tetap dipertahankan.
- Perhitungan transaksi dan hubungan pedagang-transaksi tidak diubah.

## Validasi
- Struktur arsip ZIP diperiksa setelah dibuat.
- File Kotlin diperiksa untuk kesalahan sintaks dasar menggunakan compiler Kotlin lokal tanpa classpath Android/Compose; pemeriksaan ini bukan pengganti kompilasi Gradle Android.
- Build Android penuh belum diverifikasi di lingkungan pembuatan karena Gradle Wrapper membutuhkan distribusi Gradle 9.6.0 yang tidak tersedia secara lokal.


---

<!-- Sumber: CHANGELOG_HYBRID_STAGE_05_ANALYSIS.md -->

# SEWU DATA — Hybrid Senior-Friendly Stage 05: Analisis & Laporan

## Fokus perubahan
Meningkatkan keterbacaan Statistik dan Laporan untuk pengguna senior tanpa menghilangkan fungsi analisis, filter, rekapitulasi, maupun ekspor.

## StatisticsScreen.kt
- Filter statistik menggunakan `SewuDropdownField` dalam mode `seniorFriendly` (tinggi sentuh lebih besar, label dan nilai lebih mudah dibaca).
- Judul bagian diperbesar dan teks bantuan menggunakan ukuran yang lebih terbaca.
- Dua KPI utama tetap dipertahankan: Total Omzet dan Pendapatan Bersih.
- Jumlah transaksi, total keping, dan potongan pengelola diubah menjadi daftar metrik vertikal agar nominal tidak terjepit dalam tiga kolom kecil.
- Label periode grafik diperbesar dan area grafik diberi ruang lebih tinggi.
- Nama pedagang, metrik pendukung, nominal omzet, serta progress bar peringkat diperbesar.
- Bar komposisi keuangan diperbesar dan label persentase diperjelas.

## ReportsScreen.kt
- Semua dropdown memakai mode senior-friendly.
- Filter Tahun dan Pedagang ditumpuk vertikal agar target sentuh lebih lebar pada ponsel.
- Tombol Ekspor PDF dan Excel memiliki tinggi minimum 56 dp, ikon dan label lebih besar.
- Judul rekapitulasi, nama kelompok, jumlah transaksi, jumlah keping, dan rincian nilai keuangan diperbesar.
- Tidak menambahkan kartu ringkasan agregat baru pada tab Laporan; total tetap dihitung dan dicantumkan pada file PDF/Excel.

## Yang tidak diubah
- Room Database, entity, DAO, dan repository.
- Formula omzet, potongan 20%, dan pendapatan bersih 80%.
- Logika filter Statistik dan Laporan.
- Struktur pengelompokan laporan.
- Proses ekspor PDF dan Excel.

## Validasi
- Arsip ZIP diuji integritasnya.
- Kompilasi Gradle penuh belum terverifikasi di lingkungan penyusunan karena Gradle Wrapper 9.6.0 tidak dapat mengunduh `services.gradle.org` (UnknownHostException). Jalankan Build di Android Studio sebelum mengganti project aktif.

## Perbaikan inspeksi editor pada TradersScreen
- Menghapus import eksplisit `androidx.compose.foundation.layout.weight` dan `androidx.compose.material3.ExposedDropdownMenu`; kedua API dipanggil dari scope `Row`/`Column` dan `ExposedDropdownMenuBox` masing-masing. Ini menyingkirkan import yang ditandai merah pada screenshot editor.
