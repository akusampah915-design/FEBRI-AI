# KING FEBRI — Aplikasi Chat AI Android (`com.kingfebri.febriai`)

Aplikasi chat asisten AI Android berbasis **Kotlin, Jetpack Compose, dan Material 3** dengan identitas **KING FEBRI**, desain elegan minimalis, riwayat obrolan multi-sesi tersimpan lokal, dan workflow **GitHub Actions** lengkap untuk build APK otomatis.

## Struktur File Proyek

```text
├── gradlew                              # Script Gradle Wrapper (Linux/macOS)
├── gradlew.bat                          # Script Gradle Wrapper (Windows)
├── gradle/
│   ├── libs.versions.toml               # Katalog versi dependensi Compose/OkHttp/DataStore
│   └── wrapper/
│       ├── gradle-wrapper.jar           # Binary Gradle Wrapper 8.10.2
│       └── gradle-wrapper.properties    # Konfigurasi distribusi Gradle 8.10.2
├── .github/workflows/
│   └── build-apk.yml                    # Build APK otomatis -> Artifact app-debug.apk
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── local.properties.example
└── app/
    ├── build.gradle.kts                 # Baca GEMINI_API_KEY dari local.properties ke BuildConfig
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml          # Izin INTERNET & icon launcher resmi
        ├── res/
        │   ├── drawable-nodpi/febri_ai_logo.png
        │   ├── drawable/ic_launcher_background.xml
        │   ├── mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/
        │   │   ├── ic_launcher.png
        │   │   ├── ic_launcher_round.png
        │   │   └── ic_launcher_foreground.png
        │   ├── mipmap-anydpi-v26/
        │   │   ├── ic_launcher.xml
        │   │   └── ic_launcher_round.xml
        │   └── values/{strings.xml, themes.xml}
        └── java/com/kingfebri/febriai/
            ├── MainActivity.kt
            ├── data/
            │   ├── model/ChatMessage.kt
            │   ├── local/ChatStorage.kt
            │   ├── remote/GeminiApiClient.kt
            │   └── repository/ChatRepository.kt
            └── ui/
                ├── theme/{Color.kt, Type.kt, Theme.kt}
                └── chat/{ChatUiState.kt, ChatViewModel.kt, FormattedMessageText.kt, ChatScreen.kt}
```

## Cara Mendapatkan File APK via GitHub Actions

1. Upload / push seluruh file repository ini ke GitHub (branch `main` atau `master`).
2. Di repository GitHub, buka **Settings → Secrets and variables → Actions → New repository secret**, lalu tambahkan:
   - **Name**: `GEMINI_API_KEY`
   - **Secret**: isi API key Anda
   - *(Opsional)* **Name**: `GEMINI_MODEL` (default: `gemini-3.5-flash-lite`)
3. Buka tab **Actions** → pilih workflow **Build Android APK** (jalan otomatis saat push, atau klik **Run workflow**).
4. Setelah build selesai (centang hijau), buka hasil run tersebut dan unduh file **`app-debug.apk`** pada bagian **Artifacts → `KING-FEBRI-debug-apk`**.