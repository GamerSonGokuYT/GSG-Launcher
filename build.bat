@echo off
rem GSG Launcher 26.0.1 - Windows derleme (Universal APK). Android Studio + JDK 17+ + Rust gerekir.
rem Gerekenler: ANDROID_HOME (SDK, NDK 25.2.9519653 kurulu), rustup + 4 Android hedefi + cargo-ndk 4.1.2
setlocal
cd /d "%~dp0"
if "%ANDROID_HOME%"=="" set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
if not exist "%ANDROID_HOME%\ndk\25.2.9519653" (echo HATA: NDK 25.2.9519653 kurulu degil. Android Studio ^> SDK Manager ^> SDK Tools ^> NDK ^(Side by side^) ^> 25.2.9519653 & exit /b 1)
set "ANDROID_NDK_HOME=%ANDROID_HOME%\ndk\25.2.9519653"
where cargo >nul 2>nul || (echo HATA: Rust yok. https://rustup.rs & exit /b 1)
rustup target add aarch64-linux-android armv7-linux-androideabi i686-linux-android x86_64-linux-android || exit /b 1
cargo ndk --version >nul 2>nul || cargo install cargo-ndk --version 4.1.2 --locked || exit /b 1
if not exist local.properties echo sdk.dir=%ANDROID_HOME:\=/%> local.properties
call gradlew.bat build -x test -x lint -Darch=all --stacktrace || exit /b 1
if not exist artifacts mkdir artifacts
copy /y ZalithLauncher\build\outputs\apk\debug\*.apk artifacts\ >nul 2>nul
copy /y ZalithLauncher\build\outputs\apk\release\*.apk artifacts\ >nul 2>nul
echo Tamam: artifacts\ klasorune bakin.
