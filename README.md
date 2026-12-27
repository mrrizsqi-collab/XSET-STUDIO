# SET STUDIO (XSET STUDIO)

Aplikasi Android native (**Kotlin + Jetpack Compose + Material 3**) untuk pencatatan operasional harian supir, kasbon crew, lampiran foto nota, laporan keuangan lengkap, serta backup & restore data lokal dalam format `.json`.

## Fitur Utama

- **Halaman Login & Manajemen Akun Lokal**: Setup akun admin pertama kali, masuk/daftar akun baru, tombol keluar (logout), dan penyimpanan kata sandi terenkripsi (*salted PBKDF2-HMAC-SHA256*).
- **Menu Catatan**
  - **Pengeluaran Supir**: Input tanggal, supir, kategori (`BBM`, `Tol`, `Parkir`, `Makan`, `Lainnya`), nominal Rupiah otomatis, catatan, dan foto nota (kamera/galeri tanpa izin penyimpanan luas, otomatis dikompres ke Base64 ringan). Lengkap dengan pencarian, filter tanggal, popup lihat nota, edit, dan hapus.
  - **Kasbon Crew**: Input tanggal, crew, nominal Rupiah, status (`Belum Lunas` / `Lunas`), dan catatan. Dilengkapi badge warna, tombol aksi cepat 1 klik ubah status, filter status, edit, dan hapus.
- **Menu Laporan**: Grafik donat kategori pengeluaran, ringkasan angka (*Total Pengeluaran Supir*, *Kasbon Aktif*, *Kasbon Lunas*), filter periode (`Hari Ini`, `Bulan Ini`, `Semua Waktu`, `Rentang Tanggal`), tabel rekap per Supir & Crew, **Unduh CSV/Excel**, dan **Cetak / Simpan PDF**.
- **Menu Nama & Kelola Data**: Tambah/edit/hapus master Supir & Crew, **Export Backup (.json)**, **Import Backup (.json)**, **Reset Data**, serta informasi sesi akun aktif.

## Build Otomatis di GitHub Actions (APK)

Repository ini sudah dilengkapi workflow **`.github/workflows/android-build.yml`**.

1. Push kode ke branch `main` (atau `master`).
2. Buka tab **Actions** di repository GitHub Anda.
3. Pilih run workflow **Build Android APK (SET STUDIO)** yang selesai (centang hijau).
4. Unduh file **`SET-STUDIO-debug`** di bagian **Artifacts**, ekstrak ZIP, lalu pasang `SET-STUDIO-debug.apk` di perangkat Android.

### Opsional: Build Release APK dengan Keystore Sendiri

Tambahkan 3 secret berikut di **Settings → Secrets and variables → Actions**:
- `KEYSTORE_BASE64`: isi file keystore `.jks` yang sudah di-encode ke Base64
- `STORE_PASSWORD`: password keystore
- `KEY_PASSWORD`: password alias `upload`

Lalu jalankan workflow secara manual dari tab **Actions → Run workflow**.

## Build Secara Lokal

- **Prasyarat**: JDK 21 & Android SDK (atau Android Studio terbaru).
- **Perintah Terminal**:
  ```bash
  # Generate debug.keystore jika belum ada
  keytool -genkeypair -v -keystore debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"

  # Build Debug APK
  chmod +x gradlew
  ./gradlew :app:assembleDebug
  ```
- Output APK berada di `app/build/outputs/apk/debug/app-debug.apk`.

## Arsitektur Penyimpanan

Layer data dipisahkan di `app/src/main/java/com/example/data/SetStudioRepository.kt` menggunakan interface `SetStudioStorage` dengan implementasi default `LocalRoomStorage` (Room SQLite offline zero-setup). Arsitektur ini memudahkan integrasi ke **Firebase Firestore** atau **Supabase** di masa depan tanpa mengubah layar UI.
