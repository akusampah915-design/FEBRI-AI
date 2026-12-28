# KING FEBRI — Aplikasi Chat AI Android (`com.kingfebri.febriai`)

Aplikasi chat asisten AI Android berbasis **Kotlin, Jetpack Compose, dan Material 3** dengan identitas **KING FEBRI** dan tata letak minimalis bergaya modern ala aplikasi chat populer.

## Fitur Utama

- **Branding "KING FEBRI" (tanpa label layanan eksternal di UI)**:
  - Seluruh judul, sapaan, placeholder, dan pesan error menggunakan identitas **KING FEBRI**.
  - Integrasi backend tetap berjalan otomatis di balik layar menggunakan `BuildConfig.GEMINI_API_KEY` dari `local.properties`.
- **Antarmuka Minimalis & Pengalaman Chat Modern**:
  - **Top bar ringkas**: tombol menu riwayat obrolan (kiri), judul **KING FEBRI** (tengah), dan tombol obrolan baru (kanan).
  - **Drawer riwayat multi-sesi**: simpan banyak percakapan, buka ulang, hapus per sesi, hapus semua dengan konfirmasi, serta toggle tema **Otomatis / Terang / Gelap**.
  - **Halaman awal bersih**: logo dan judul **KING FEBRI** di tengah layar dengan 4 kartu saran prompt 2×2 di bagian bawah yang langsung mengirim pesan saat diketuk.
  - **Format teks rapi**: respons AI mendukung paragraf, heading, poin daftar, daftar bernomor, teks tebal, inline code, serta blok kode gelap dengan tombol **Salin** dan `SelectionContainer`.
  - **Composer modern**: input membulat otomatis menyesuaikan tinggi hingga 5 baris, tombol kirim solid bulat, dan `imePadding()`.
- **Penyimpanan Lokal & Penanganan Error**:
  - Riwayat obrolan multi-sesi & tema tersimpan lokal via DataStore Preferences (termasuk migrasi otomatis dari riwayat tunggal versi sebelumnya).
  - Penanganan error koneksi internet, timeout, kunci API belum diisi/salah, dan batas kuota dengan pesan ramah serta tombol **Coba lagi** tanpa force close.

## Struktur File Kotlin

```text
app/src/main/java/com/kingfebri/febriai/
├── MainActivity.kt                  # Entry point edge-to-edge & penghubung drawer/session actions
├── data/
│   ├── model/
│   │   └── ChatMessage.kt           # Model ChatMessage, ChatSession, Sender, dan ThemeMode
│   ├── local/
│   │   └── ChatStorage.kt           # Penyimpanan multi-sesi & tema via DataStore (dengan migrasi)
│   ├── remote/
│   │   └── GeminiApiClient.kt       # Klien HTTP OkHttp di balik layar + pesan error ramah KING FEBRI
│   └── repository/
│       └── ChatRepository.kt        # Koordinasi sumber data remote & lokal
└── ui/
    ├── theme/
    │   ├── Color.kt                 # Palet monokrom minimalis terang/gelap + token blok kode
    │   ├── Type.kt                  # Skala tipografi Material 3 yang nyaman dibaca
    │   └── Theme.kt                 # FebriAiTheme (Otomatis / Terang / Gelap)
    └── chat/
        ├── ChatUiState.kt           # State multi-sesi UI & 4 saran prompt default
        ├── ChatViewModel.kt         # StateFlow, manajemen sesi, retry, reset & tema
        ├── FormattedMessageText.kt  # Renderer markdown ringan (daftar, tebal, blok kode + salin)
        └── ChatScreen.kt            # Layar chat + logo resmi + drawer riwayat + 2×2 prompt + composer
```

### Resource Ikon & Logo (`app/src/main/res/`)
- `drawable-nodpi/febri_ai_logo.png` — logo utama (512×512) untuk header, drawer, layar awal, avatar AI, dan indikator berpikir.
- `mipmap-mdpi/` hingga `mipmap-xxxhdpi/` — berisi `ic_launcher.png`, `ic_launcher_round.png`, dan `ic_launcher_foreground.png` (proporsional di zona aman adaptive icon).
- `drawable/ic_launcher_background.xml` — latar hitam `#000000` agar menyatu mulus dengan bentuk ikon Android.
- `mipmap-anydpi-v26/ic_launcher.xml` & `ic_launcher_round.xml` — konfigurasi adaptive icon Android 8+.

## Cara Menjalankan di Android Studio

1. Buka folder repository ini di **Android Studio** dan tunggu Gradle Sync selesai.
2. Pastikan file `local.properties` tersedia di root proyek (atau salin dari `local.properties.example`).
3. Tambahkan kunci API Anda ke `local.properties` (jangan commit ke Git):
   ```properties
   GEMINI_API_KEY=MASUKKAN_API_KEY_ANDA
   ```
   *(Opsional)* override model di balik layar dengan `GEMINI_MODEL=gemini-helium`.
4. Klik **Sync Project with Gradle Files** lalu jalankan di emulator atau perangkat Android (**minSdk 24**, **targetSdk 35**).

## Build APK Otomatis via GitHub Actions

Repository ini sudah dilengkapi workflow `.github/workflows/build-apk.yml`:

1. Push/upload proyek ini ke repository GitHub Anda (branch `main` atau `master`).
2. *(Opsional tetapi disarankan agar balasan AI aktif di APK)* Buka **Settings → Secrets and variables → Actions → New repository secret**, lalu tambahkan:
   - Name: `GEMINI_API_KEY` — Value: API key Anda
   - *(Opsional)* Name: `GEMINI_MODEL` — Value: `gemini-helium`
3. Buka tab **Actions** → pilih workflow **Build Android APK** (otomatis jalan saat push, atau klik **Run workflow** secara manual).
4. Setelah status berubah hijau, buka hasil run tersebut lalu unduh file APK pada bagian **Artifacts → `KING-FEBRI-debug-apk`** (`app-debug.apk`).