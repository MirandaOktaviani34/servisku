# Migrasi ServisKu ke Kotlin Multiplatform (KMP) & Compose Multiplatform (Android & iOS)

Dokumen ini merancang arsitektur dan langkah-langkah implementasi migrasi proyek **ServisKu** dari Android Native (Kotlin) ke **Kotlin Multiplatform (KMP) dengan Compose Multiplatform (CMP)** agar dapat berjalan di perangkat Android dan iOS dengan satu basis kode serta tersinkronisasi secara *cloud*.

## User Review Required

> [!IMPORTANT]
> **Arsitektur Cloud Database (Pilihan: Firebase Firestore vs Supabase)**:
> Kami merekomendasikan **Firebase Firestore** karena integrasinya yang sangat matang dengan Compose Multiplatform (melalui *GitLive Firebase SDK* atau *KMP-Firebase*), memiliki dukungan *offline persistence* bawaan yang handal, serta sinkronisasi *real-time* lintas perangkat (Android ⇄ iOS) secara instan tanpa perlu membangun server backend terpisah.

> [!CAUTION]
> **Persyaratan Perangkat untuk iOS**:
> Untuk melakukan *build*, *run*, dan *release* aplikasi ke iOS / App Store Connect, Anda memerlukan komputer **macOS** yang terinstal **Xcode** terbaru (iOS Simulator / iPhone fisik).

## Open Questions

1. Apakah Anda ingin langsung menggunakan **Firebase Firestore** sebagai database cloud utama untuk sinkronisasi Android & iOS?
2. Apakah Anda sudah memiliki akun **Apple Developer Program** ($99/tahun) untuk rilis resmi ke App Store Connect?

## Proposed Changes

### 1. Struktur Modul Kotlin Multiplatform (KMP)
Memecah proyek menjadi:
- `shared`: Modul KMP yang berisi logika bisnis, ViewModel, model data (Pesanan, Layanan, User), dan repositori.
- `composeApp`: Modul UI berbasis Compose Multiplatform untuk tampilan bersama (Android & iOS).
- `iosApp`: Proyek Xcode entry point untuk menjalankan aplikasi di iOS.

### 2. Cloud Sinkronisasi & Mode Offline
- Menggantikan atau melengkapi Room DB lokal dengan **Firebase Firestore KMP SDK** untuk *Single Source of Truth*.
- Mengaktifkan `persistenceEnabled()` untuk mode offline (bisa isi data saat sinyal buruk, otomatis sinkron saat online).
- Penanganan ID Unik menggunakan UUID / Firestore Auto-ID untuk mencegah nomor lembar kerja ganda.

### 3. Integrasi Perangkat & UI Adaptif (Android & iOS)
- **Tanda Tangan & Sketsa Kerusakan**: Canvas bersama di Compose Multiplatform.
- **Cetak & Ekspor PDF**: Pola *expect/actual* (`PlatformPrinter` untuk AirPrint di iOS dan PrintManager di Android).
- **Kirim ke WhatsApp**: URL Scheme universal `https://api.whatsapp.com/send?phone=...` yang berfungsi di Android dan iOS.

### 4. Panduan Rilis Resmi (Google Play & App Store)
- Panduan penyiapan Signing Key, AAB, dan Google Play Console.
- Panduan penyiapan Xcode Project, Provisioning Profile, TestFlight, dan App Store Connect.
- Template Kebijakan Privasi (*Privacy Policy*).

## Verification Plan

### Automated Tests
- Menjalankan unit test pada modul `shared` untuk logika perhitungan estimasi biaya dan validasi nomor WhatsApp.

### Manual Verification
- Uji coba lintas perangkat (Android Emulator & iOS Simulator): Input data di Android, pastikan langsung muncul di iOS secara *real-time*.
- Uji coba mode offline & sinkronisasi ulang saat koneksi tersambung kembali.
- Uji coba fitur cetak PDF dan pengiriman WhatsApp di kedua platform.
