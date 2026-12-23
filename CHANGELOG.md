# Changelog — SEWU DATA Batch 2

Riwayat perubahan proyek yang dikonsolidasikan dari catatan pengembangan dan rilis.


---

<!-- Sumber catatan: CHANGELOG_BATCH_2.md -->

# Changelog — SEWU DATA Batch 2

## UI foundation
- Mengganti beranda KPI-grid menjadi pengalaman editorial yang berpusat pada cerita dan aktivitas Pasar Pring Sewu.
- Menambahkan ilustrasi pasar berbasis Compose Canvas sehingga tidak membutuhkan gambar eksternal.
- Menyajikan transaksi terbaru, catatan kas agregat, dan pedagang teratas berdasarkan data Room yang tersedia.
- Memperbarui top app bar dengan identitas Espresso dan lokasi Pasar Pring Sewu.
- Menggunakan bottom navigation untuk ponsel dan NavigationRail untuk tablet.

## Isolasi proyek
- `applicationId`: `com.example.sewu_data.batch2`
- `versionName`: `2.0.0`
- Nama database: `sewu_data_batch2_database`
- Label aplikasi: `SEWU DATA Batch 2`

## Dipertahankan
- Login demo lokal.
- Room entities, DAO, repository, validasi transaksi, input, riwayat, pedagang, statistik dan ekspor laporan dari snapshot sebelumnya.


---

<!-- Sumber catatan: CHANGELOG_HYBRID_STAGE_02_DASHBOARD.md -->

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

<!-- Sumber catatan: CHANGELOG_HYBRID_STAGE_03_INPUT.md -->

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

<!-- Sumber catatan: CHANGELOG_HYBRID_STAGE_04_PEDAGANG.md -->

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

<!-- Sumber catatan: CHANGELOG_HYBRID_STAGE_05_ANALYSIS.md -->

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


---

<!-- Sumber catatan: CHANGELOG_RELEASE_2_0_1.md -->

# SEWU DATA Batch 2 — Release Candidate 2.0.1

## Ringkasan perubahan

Paket ini dibuat dari arsip proyek terbaru `SEWU_DATA_BATCH_2Cek(1).rar`. Perubahan dilakukan pada salinan kerja, bukan pada arsip sumber.

### Perbaikan aplikasi utama
- Mengembalikan `MainActivity` dari layar diagnostik `BATCH 2 - RENDER TEST` ke alur login SEWU DATA.
- Menyambungkan kembali login lokal Admin/Manajer ke `MainScaffold`.
- Menggunakan `rememberSaveable` untuk mempertahankan status sesi saat perubahan konfigurasi Activity.
- Logout mengembalikan pengguna ke halaman login dan mengosongkan identitas sesi.

### Transaksi
- Input transaksi menggunakan daftar pedagang aktif dari Room.
- Nilai awal bulan, tahun, dan minggu mengikuti tanggal perangkat.
- Perhitungan otomatis: 1 keping = Rp2.000, potongan pengelola 20%, pendapatan bersih 80%.
- Input keping dibatasi maksimal 9 digit.
- Repository memvalidasi pedagang, periode, jumlah keping, harga, potongan, omzet, dan pendapatan bersih.
- Satu pedagang hanya dapat memiliki satu catatan per kombinasi bulan/tahun/minggu. Duplikasi dicegah pada repository dan indeks unik Room.
- Riwayat transaksi menyediakan pencarian, filter, pengurutan, detail, edit, dan hapus.
- Input pada dialog edit riwayat sekarang dibatasi maksimal 9 digit, konsisten dengan batas repository.

### Pedagang
- Tambah dan edit pedagang memakai repository Room.
- Nama pedagang tidak boleh kosong dan sekarang diperiksa agar tidak duplikat (tanpa membedakan huruf besar/kecil).
- Status Aktif/Nonaktif dapat diubah dari chip status. Pesan keberhasilan/kegagalan ditampilkan melalui snackbar.
- Penonaktifan tidak menghapus transaksi historis pedagang.

### Metadata rilis
- `versionCode`: 3
- `versionName`: 2.0.1
- `applicationId`: tetap `com.example.sewu_data.batch2`
- Nama database Room: tetap `sewu_data_batch2_database`
- Versi skema Room: tetap 2

Identitas aplikasi dan nama database tidak diubah agar pembaruan dapat dipasang di atas Batch 2 yang sama dan data Room yang telah ada tetap dipertahankan.

## Batasan yang diketahui
- Login masih autentikasi demo lokal, belum memakai backend atau hashing/password server.
- Data tersimpan lokal di perangkat/emulator dan belum tersinkron ke server.
- Build Gradle rilis ini belum dapat diverifikasi di lingkungan penyusunan karena Gradle Wrapper perlu mengunduh Gradle 9.6.0 dan akses ke `services.gradle.org` tidak tersedia. Jalankan Build/Run pada Android Studio yang memiliki SDK dan Gradle JDK proyek.
- Layar hitam sebelumnya belum dinyatakan selesai diverifikasi pada emulator. Paket ini mengembalikan alur login dari layar tes, tetapi pengujian visual tetap wajib dilakukan.


---

<!-- Sumber catatan: CHANGELOG_RELEASE_2_0_2.md -->

# SEWU DATA — Release 2.0.2

## Identitas visual resmi
- Logo utama SEWU DATA ditambahkan pada layar login.
- Ikon merek ditampilkan pada app bar utama.
- Foto asli kegiatan/komunitas Pasar Pring Sewu menggantikan ilustrasi generik pada hero Beranda.
- Ikon launcher Android (adaptive dan density raster) diperbarui menggunakan identitas SEWU DATA.
- Nama aplikasi pada launcher diperbarui menjadi `SEWU DATA`.
- Header laporan PDF kini menampilkan ikon merek.

## Kompatibilitas
- Application ID tetap `com.example.sewu_data.batch2`.
- Room database filename tetap `sewu_data_batch2_database`.
- Tidak ada perubahan skema database atau aturan transaksi.
- `versionCode = 4`, `versionName = 2.0.2`.

## Pengujian yang perlu dilakukan di Android Studio
1. Gradle Sync dan `:app:assembleDebug`.
2. Periksa logo layar login, top bar, ikon launcher, dan foto hero Beranda.
3. Ekspor ulang PDF untuk memeriksa logo pada header laporan.
4. Ekspor Excel dan periksa isi workbook seperti pengujian sebelumnya.

Build Gradle belum dapat diverifikasi dalam lingkungan penyusunan ini karena Gradle 9.6.0 tidak dapat diunduh.


---

<!-- Sumber catatan: CHANGELOG_RELEASE_2_0_3.md -->

# Changelog — SEWU DATA Batch 2 v2.0.3

## Impor data historis Pasar Pring Sewu

- Menambahkan aset impor rekap Oktober 2025–Oktober 2026.
- Menambahkan entity dan DAO `MerchantAttendanceEntity` / `MerchantAttendanceDao` untuk menyimpan status pedagang per sesi mingguan.
- Menambahkan Room migration 2 → 3 untuk tabel `merchant_attendance`.
- Mengganti seed pedagang demo pada database kosong dengan impor historis 46 pedagang, 920 transaksi, dan 1.190 baris kehadiran.
- Database yang sudah berisi data tidak ditimpa otomatis.
- Menjaga aturan transaksi: Rp2.000/keping, potongan 20%, pendapatan bersih 80%.
- Version code dinaikkan ke 5 dan version name ke 2.0.3.

## Aturan status kehadiran

- `ON`: keping positif.
- `UNKNOWN`: data keping kosong/ambigu.
- `INCOMPLETE`: omzet ada tetapi keping tidak ada.
- `ZERO_RECORDED`: keping tertulis nol.
- `OFF`: hanya untuk penanda OFF eksplisit dari sumber.

Rekap sumber tidak memiliki penanda OFF eksplisit sehingga baris kosong tidak pernah dikonversi menjadi OFF.


---

<!-- Sumber catatan: CHANGELOG_TRANSACTION_STEP_01.md -->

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

<!-- Sumber catatan: CHANGELOG_UIUX_REFINEMENT_02.md -->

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

<!-- Sumber catatan: CHANGELOG_UIUX_REFINEMENT_03.md -->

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

<!-- Sumber catatan: CHANGELOG_UIUX_REFINEMENT_04.md -->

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

<!-- Sumber catatan: CHANGELOG_WARNING_CLEANUP.md -->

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


---

<!-- Sumber catatan: PATCH_NOTES_2_0_4.txt -->

SEWU DATA - PATCH AUTENTIKASI DAN RILIS 2.0.4

Perubahan:
1. Menambahkan AuthViewModel untuk mempertahankan status sesi saat Activity dibuat ulang
   (misalnya rotasi layar). Status sesi tidak disimpan ke disk dan akan kembali login
   setelah proses aplikasi dimulai ulang.
2. Mencegah login diproses berulang saat autentikasi sebelumnya masih berjalan.
3. Menampilkan indikator "Memeriksa..." dan menonaktifkan tombol login selama verifikasi.
4. Menaikkan versionName menjadi 2.0.4 dan versionCode menjadi 7.

Tidak diubah:
- applicationId
- nama database Room
- versi Room dan migrasi
- entitas, DAO, serta data historis
- SharedPreferences dan kunci penyimpanan hash password

PENTING:
- Arsip ini belum berisi APK release yang sudah teruji.
- Build belum dapat dijalankan di lingkungan pemeriksaan karena Gradle 9.6.0
  belum tersedia dan unduhan Gradle tidak dapat diakses.
- Buka proyek di Android Studio, lakukan Gradle Sync, lalu jalankan Build > Make Project.
- Setelah berhasil, buat APK melalui Build > Generate Signed Bundle / APK > APK.
- Gunakan signing key yang sama dengan versi aplikasi sebelumnya agar APK dapat
  memperbarui instalasi yang sudah ada.
- Jangan uninstall aplikasi, jangan Clear Data, dan jangan hapus database.
- Uji pembaruan pada salinan/perangkat uji terlebih dahulu dan pastikan data lama tetap ada.
