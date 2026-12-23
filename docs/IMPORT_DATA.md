# SEWU DATA Batch 2 — Impor Rekap Penjualan 2025–2026

Versi proyek: **2.0.3**  
Application ID: `com.example.sewu_data.batch2`  
Database Room: `sewu_data_batch2_database`  
Versi skema Room: `3`

## Isi rekap yang disiapkan

Sumber: `REKAP PENJUALAN KEPING PASAR PRING SEWU.xlsx`

- Periode yang ditemukan: Oktober 2025 sampai Oktober 2026.
- Sesi pasar: 44.
- Sheet Maret 2026 kosong sehingga tidak menghasilkan transaksi/sesi impor.
- Pedagang unik: 46.
- Baris kehadiran pedagang per sesi: 1.190.
- Transaksi dengan jumlah keping positif dan terbaca: 920.
- Total keping terverifikasi: 174.556.
- Omzet hasil perhitungan: Rp349.112.000.
- Potongan pengelola 20%: Rp69.822.400.
- Pendapatan bersih 80%: Rp279.289.600.

## Aturan pengolahan

1. Hanya baris dengan jumlah keping positif yang dimasukkan ke tabel `transactions`.
2. Omzet dihitung ulang dari `keping × Rp2.000`; potongan dihitung 20%; bersih adalah omzet dikurangi potongan. Ini mengikuti aturan kalkulasi aplikasi.
3. Setiap baris pedagang pada sesi pasar dimasukkan ke tabel `merchant_attendance`:
   - `ON`: jumlah keping positif tercatat.
   - `UNKNOWN`: jumlah keping kosong/tidak cukup bukti. Tidak disimpulkan OFF.
   - `INCOMPLETE`: omzet positif ada, tetapi jumlah keping tidak tersedia.
   - `ZERO_RECORDED`: jumlah keping secara eksplisit nol.
   - `OFF`: hanya dipakai jika sumber secara eksplisit menulis OFF/tidak hadir.
4. Dalam file rekap ini tidak ditemukan penanda OFF eksplisit. Terdapat 265 baris UNKNOWN dan 5 baris INCOMPLETE.
5. Ada perbedaan angka omzet/potongan/bersih pada sejumlah baris sumber. Database memakai hasil hitung dari jumlah keping; seluruh perbedaan dicantumkan dalam `REKAP_SEWU_DATA_IMPORT_REVIEW.xlsx`.
6. Nomor minggu mengikuti penanda `MINGGU KE (n)` pada ringkasan tiap sheet. Agustus 2026 mencantumkan 20 Agustus sebagai Minggu 1 dan 16 Agustus sebagai Minggu 2; urutan tanggal tersebut tidak kronologis dan perlu dikonfirmasi bila ada koreksi sumber.
7. Nama disatukan hanya jika perbedaannya kapitalisasi/spasi. Variasi ejaan yang mungkin mengacu pada orang sama tetap dipisah agar tidak salah menggabungkan pedagang.

## Cara menjalankan impor

Aplikasi akan membuat dan mengisi database Room melalui aset:

`app/src/main/assets/sewu_rekap_import_2025_10_2026_10.json`

Impor awal berjalan **hanya ketika tabel `traders` masih kosong**. Ini sengaja untuk mencegah data pengguna yang sudah ada ditimpa otomatis.

Untuk menjalankan dataset rekap ini sebagai data awal di emulator/perangkat:

1. Cadangkan file PDF/Excel ekspor dan data lain yang masih diperlukan.
2. Pada emulator, buka **Settings → Apps → SEWU DATA → Storage → Clear storage** atau uninstall aplikasi lama.
3. Buka proyek 2.0.3 di Android Studio, lakukan Gradle Sync, lalu Build dan Run.
4. Saat aplikasi pertama kali dibuka, Room membuat database dan proses impor mengisi master pedagang, transaksi, serta kehadiran mingguan.
5. Tunggu beberapa saat sampai daftar pedagang dan transaksi muncul. Karena impor 920 transaksi dan 1.190 baris kehadiran dijalankan di background pada satu transaksi database, jangan menutup aplikasi tepat setelah pertama dibuka.

**Peringatan:** Clear storage/uninstall menghapus database lokal versi sebelumnya. Lakukan hanya setelah memastikan data uji yang diperlukan telah diekspor/dicadangkan.

## Catatan kompilasi

Source project dan aset JSON telah disiapkan serta struktur XML/JSON diperiksa. Full Gradle Build versi 2.0.3 belum dapat diverifikasi di lingkungan penyusunan karena `services.gradle.org` tidak dapat diakses. Jalankan `Build → Make Project` di Android Studio sebelum penggunaan final.
