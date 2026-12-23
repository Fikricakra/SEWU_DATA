# Dokumentasi Fungsi dan Pengujian SEWU DATA Batch 2

## 1. Gambaran sistem

SEWU DATA Batch 2 adalah aplikasi Android berbasis Kotlin dan Jetpack Compose untuk mencatat transaksi mingguan pedagang Pasar Pring Sewu. Penyimpanan lokal menggunakan Room Database.

## 2. Modul aplikasi

| Modul | Fungsi |
|---|---|
| Beranda | Ilustrasi pasar, aktivitas transaksi terbaru, rekap keping/omzet/pendapatan bersih, pedagang dengan omzet tertinggi, dan pintasan input transaksi. |
| Transaksi — Input | Memilih pedagang aktif, bulan, tahun, minggu, memasukkan jumlah keping, menghitung omzet/potongan/pendapatan bersih, dan menyimpan ke Room. |
| Transaksi — Riwayat | Pencarian, filter pedagang/periode/minggu, pengurutan, detail, edit, dan hapus transaksi. |
| Pedagang | Daftar, pencarian, tambah, edit, detail transaksi, dan aktivasi/nonaktivasi pedagang. |
| Analisis — Statistik | Filter tahun dan pedagang, ringkasan keuangan, perkembangan omzet, peringkat pedagang, dan komposisi hasil. |
| Analisis — Laporan | Rekap mingguan, bulanan, tahunan, atau per pedagang; ekspor PDF dan Excel. |

## 3. Aturan bisnis

- Nilai 1 keping bambu adalah Rp2.000.
- Omzet = jumlah keping × Rp2.000.
- Potongan pengelola = 20% × omzet.
- Pendapatan bersih pedagang = omzet − potongan (80% dari omzet).
- Untuk satu pedagang hanya diperbolehkan satu transaksi pada bulan, tahun, dan minggu yang sama. Jika perlu mengoreksi catatan yang sudah dibuat, gunakan fungsi Edit pada Riwayat.
- Jumlah keping yang dapat dicatat adalah 1 sampai 999.999.999.
- Pedagang nonaktif tidak tersedia pada pilihan pedagang di form transaksi, tetapi data dan transaksi lamanya tetap dapat dilihat.

## 4. Akun demo lokal

| Peran | Username | Password |
|---|---|---|
| Admin | `admin` | `[disamarkan]` |
| Manajer | `manajer` | `[disamarkan]` |

Akun tersebut hanya untuk demonstrasi/prototipe. Jangan gunakan password tersebut untuk sistem produksi.

## 5. Skenario uji penerimaan

### A. Login dan navigasi
1. Jalankan aplikasi melalui **Run 'app'** (bukan Debug saat pemeriksaan tampilan).
2. Login dengan akun Admin dan pastikan halaman Beranda muncul.
3. Buka tab Transaksi, Pedagang, dan Analisis.
4. Logout dan pastikan aplikasi kembali ke halaman login.

### B. Input transaksi
1. Pilih Pedagang 01.
2. Pilih Desember 2026, Minggu 3.
3. Masukkan 10 keping.
4. Hasil yang diharapkan: omzet Rp20.000, potongan Rp4.000, pendapatan bersih Rp16.000.
5. Tekan Catat Transaksi dan pastikan pesan berhasil tampil.

### C. Validasi input
1. Coba simpan tanpa memilih pedagang: harus ditolak dengan pesan validasi.
2. Coba jumlah kosong atau nol: harus ditolak.
3. Coba input lebih dari batas sembilan digit: karakter tambahan tidak diterima.
4. Coba simpan pedagang/periode/minggu yang sama dua kali: penyimpanan kedua harus ditolak sebagai duplikasi.
5. Coba periode minggu berbeda untuk pedagang yang sama: transaksi baru boleh tersimpan.

### D. Riwayat
1. Buka tab Riwayat dan pastikan transaksi yang disimpan muncul.
2. Cari nama pedagang atau periode.
3. Uji filter pedagang, periode, dan minggu.
4. Uji pengurutan terbaru/terlama/omzet tertinggi/terendah.
5. Buka Detail dan cocokkan perhitungan.
6. Edit jumlah keping lalu simpan; nilai pada daftar dan ringkasan harus berubah.
7. Hapus transaksi dengan konfirmasi; transaksi harus hilang dan total harus diperbarui.

### E. Pedagang
1. Tambahkan pedagang baru.
2. Coba tambah nama yang sama (termasuk beda kapitalisasi): harus ditolak.
3. Edit nama/telepon/alamat.
4. Nonaktifkan lalu aktifkan kembali dari chip status.
5. Pastikan pedagang nonaktif tidak muncul pada dropdown input transaksi.
6. Pastikan riwayat transaksi pedagang tetap tersimpan setelah nonaktif.

### F. Statistik dan laporan
1. Pastikan filter statistik memperbarui ringkasan, grafik, dan peringkat.
2. Uji semua tahun dan satu tahun tertentu.
3. Uji filter satu pedagang.
4. Pada Laporan, uji jenis mingguan/bulanan/tahunan/per pedagang.
5. Ekspor PDF dan pastikan file dapat dibuka.
6. Ekspor Excel dan pastikan file `.xlsx` dapat dibuka di Microsoft Excel atau LibreOffice Calc.

### G. Persistensi data
1. Simpan satu transaksi.
2. Tutup aplikasi sepenuhnya dan buka kembali.
3. Pastikan transaksi tetap muncul di Riwayat dan ringkasan Beranda/Statistik.

## 6. Status pengujian pada saat paket disiapkan

- Source code dan konfigurasi proyek telah diperiksa dari arsip terbaru.
- Jalur kode input transaksi, repository, DAO Room, riwayat, data pedagang, statistik, dan ekspor telah diaudit secara statis.
- Gradle Build release candidate ini belum terverifikasi di lingkungan penyusunan karena Gradle 9.6.0 harus diunduh dari internet. Build dan pengujian skenario di atas harus dijalankan pada Android Studio pengguna.
