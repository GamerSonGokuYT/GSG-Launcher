# GSG Launcher 26.0.1 — Derleme

Varsayılan çıktı: **Universal APK** (arm64-v8a, armeabi-v7a, x86, x86_64; ABI bölmesi yok).

## Linux / WSL2 (x86_64) — tek komut
    bash build.sh
Kurar: JDK 17+, Android cmdline-tools, platform-tools, NDK 25.2.9519653, Rust (rustup), 4 Android hedefi, cargo-ndk 4.1.2; sonra `./gradlew build -x test -x lint -Darch=all`. APK: `artifacts/`.
Küçük (bootstrap) ZIP'ten çalıştırırsanız `build.sh` önce upstream kaynağı sabit commit'ten (455008b) indirir, `gsg_patch/` yamasını uygular. İnternet gerekir.

## Windows 11 + Android Studio
1. Android Studio (JDK 17+), SDK Manager: Platform 37, NDK 25.2.9519653.
2. Rust: https://rustup.rs
3. `build.bat` (veya Android Studio'da projeyi açıp Build > Build APK).

## Termux
Desteklenmez (SDK/NDK araçları x86_64 Linux ikilileridir).

## Seçenekler
- Yalnızca arm64: `./gradlew assembleRelease -Darch=arm64`
- Kendi imzanız: `GSG_KEYSTORE`, `GSG_KEY_ALIAS`, `STORE_PASSWORD`, `KEY_PASSWORD` ortam değişkenleri. Verilmezse upstream'in herkese açık debug anahtarı kullanılır (yalnızca test; gizli anahtar pakette yoktur).
- İsteğe bağlı: `OAUTH_CLIENT_ID`, `CURSEFORGE_API_KEY` (yoksa uyarı verir, derleme sürer).
