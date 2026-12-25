# Walkthrough - ServisKu Ganyong Motor Works

Berikut adalah ringkasan fitur lengkap yang telah berhasil dibangun dan disempurnakan pada aplikasi **ServisKu** untuk **Ganyong Motor Works**:

## 1. Fitur Utama yang Telah Selesai
- **Autentikasi & Sesi Aman (SHA-256)**: Peran terpisah untuk **Pelanggan**, **Admin Bengkel**, dan **Pemilik Bengkel**. Sesi tersimpan otomatis sehingga pengguna langsung masuk saat membuka aplikasi kembali (kecuali melakukan logout).
- **Form Service Advisor (Lembar Kerja Tindakan)**:
  - Data Pelanggan & Kendaraan (Nama, No HP, Plat Nomor, Merek/Tipe Motor, Tahun, KM).
  - Sketsa Diagram Motor Interaktif (Sentuh gambar untuk menandai area kerusakan seperti *Lecet, Penyok, Retak, Pecah* beserta catatan).
  - Lampiran Foto Kondisi Kendaraan (Maksimal 4 foto).
  - Keluhan Pelanggan & Estimasi Biaya (Pilihan layanan/oli, jumlah, harga satuan, dan total otomatis).
  - Tanda Tangan Digital on-screen (*Canvas touch signature*).
  - Cetak Lembar Kerja A4 (Kop surat *Ganyong Motor Works*, nomor otomatis `LK-GMW-...`, bersih dan hitam putih).
  - Tombol **Kirim ke WhatsApp** dengan format pesan otomatis dan penyesuaian nomor HP (`08xx` ➔ `628xx`).
- **Isolasi Akun Pelanggan & Arsip Otomatis**:
  - Setiap pelanggan hanya melihat pesanan aktif miliknya sendiri.
  - Pesanan yang diselesaikan/diambil oleh admin bengkel otomatis hilang dari layar pelanggan dan terarsip di laporan owner.
  - Fitur **Daftar Antrian** *live* bagi pelanggan untuk memantau antrian di bengkel.
- **Manajemen Pembayaran & Rekening Owner**:
  - Pilihan pembayaran (DANA, QRIS, BNI, BCA) dengan informasi rekening atas nama **REIKI INDI PRABUDITA**.
  - Khusus **Pemilik Bengkel (`PEMILIK`)**, tersedia menu *Kelola Rekening & Pembayaran* untuk menambah, mengubah, atau menghapus rekening tujuan transfer.
- **Laporan & Ekspor Otomatis**:
  - Laporan keuangan khusus Pemilik Bengkel dengan filter *Hari Ini, Bulan Ini, Tahun Ini, 7 Hari Terakhir*, serta *Filter Kalender interaktif (DatePicker)* dan pengurutan tanggal terbaru.
  - Tombol unduh laporan dengan opsi **PDF, Excel, Spreadsheets, dan Word** yang langsung menyimpan file ke folder *Download* perangkat via MediaStore.

## 2. Cetak Biru KMP (Android & iOS)
- Rencana arsitektur **Kotlin Multiplatform + Compose Multiplatform** telah disiapkan dalam [research_notes.artifact.md](file:///C:/Users/ASUS/AppData/Local/Google/AndroidStudio2026.2.1/projects/servisku.7394b81a/.artifacts/9f5a0fe8-c258-4fae-b41e-aa898f7e09c2/research_notes.artifact.md) untuk penyatuan kode Android dan iOS serta sinkronisasi Cloud menggunakan **Firebase Firestore**.
