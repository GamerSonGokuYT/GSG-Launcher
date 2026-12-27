#!/usr/bin/env bash
# GSG Launcher 26.0.1 - tek komutla derleme (Linux / WSL / macOS değil).
# Yapar: (gerekirse) kaynağı indirip GSG yamasını uygular -> JDK, Android SDK, NDK, Rust, cargo-ndk kurar
#        -> "gradlew build" ile Universal APK üretir -> artifacts/ klasörüne koyar.
# Kullanım:  bash build.sh
# Ortam değişkenleri (isteğe bağlı): ANDROID_HOME, GSG_PROJECT_DIR, GSG_GRADLE_ARGS, GSG_ONLY_PREPARE=1 (yalnızca kaynağı hazırla)
set -euo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
UPSTREAM_URL="https://github.com/ZalithLauncher/ZalithLauncher2.git"
UPSTREAM_COMMIT="455008b42691d41df598ca62fad0b505155a7d31"
NDK_VERSION="25.2.9519653"
CARGO_NDK_VERSION="4.1.2"
CMDLINE_TOOLS_URL="https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"
RUST_TARGETS="aarch64-linux-android armv7-linux-androideabi i686-linux-android x86_64-linux-android"

log()  { printf '\n\033[1;36m==> %s\033[0m\n' "$*"; }
die()  { printf '\n\033[1;31mHATA: %s\033[0m\n' "$*" >&2; exit 1; }
have() { command -v "$1" >/dev/null 2>&1; }
SUDO=""; if [ "$(id -u)" -ne 0 ] && have sudo; then SUDO="sudo"; fi

# --- Ortam kontrolü -----------------------------------------------------------------
if [ -n "${TERMUX_VERSION:-}" ] || [[ "${PREFIX:-}" == *com.termux* ]]; then
  die "Termux desteklenmez: Android SDK/NDK araçları x86_64 Linux ikilileridir (daha önce yaşanan 'clang: Syntax error' sorunu). Windows (build.bat), Linux, WSL2 veya bir bilgisayar/CI kullanın."
fi
[ "$(uname -s)" = "Linux" ] || die "Bu betik Linux/WSL içindir. Windows için build.bat kullanın."
[ "$(uname -m)" = "x86_64" ] || die "Android SDK/NDK için x86_64 Linux gerekir (bulunan: $(uname -m))."

# --- 1) Proje kaynağı ---------------------------------------------------------------
if [ -f "$HERE/gradlew" ]; then
  PROJ="$HERE"
else
  PROJ="${GSG_PROJECT_DIR:-$HERE/GSGLauncher}"
  if [ ! -f "$PROJ/gradlew" ]; then
    log "Upstream kaynak indiriliyor (sabit commit ${UPSTREAM_COMMIT:0:7})"
    have git || { have apt-get && $SUDO apt-get update -y && $SUDO apt-get install -y git; }
    have git || die "git gerekli."
    mkdir -p "$PROJ"
    git -C "$PROJ" init -q
    git -C "$PROJ" remote add origin "$UPSTREAM_URL"
    git -C "$PROJ" fetch -q --depth 1 origin "$UPSTREAM_COMMIT"
    git -C "$PROJ" checkout -q FETCH_HEAD
    rm -rf "$PROJ/.git"
    [ -d "$HERE/gsg_patch/files" ] || die "gsg_patch/ klasörü bulunamadı (ZIP'i eksiksiz açtınız mı?)."
    log "GSG yaması uygulanıyor"
    cp -a "$HERE/gsg_patch/files/." "$PROJ/"
    if [ -s "$HERE/gsg_patch/deleted.txt" ]; then
      while IFS= read -r f; do [ -n "$f" ] && rm -rf "$PROJ/$f"; done < "$HERE/gsg_patch/deleted.txt"
    fi
  fi
fi
[ "${GSG_ONLY_PREPARE:-0}" = "1" ] && { log "Kaynak hazır: $PROJ"; exit 0; }
cd "$PROJ"

# --- 2) Sistem paketleri + JDK ------------------------------------------------------
java_major() { java -version 2>&1 | sed -n '1s/.*version "\([0-9]*\)\(\.[0-9]*\)*.*/\1/p'; }
if ! have java || [ "$(java_major || echo 0)" -lt 17 ]; then
  log "JDK 17+ kuruluyor"
  have apt-get || die "JDK 17+ bulunamadı ve apt-get yok. Elle kurun (ör. Temurin 21) ve tekrar çalıştırın."
  $SUDO apt-get update -y
  $SUDO apt-get install -y openjdk-21-jdk-headless || $SUDO apt-get install -y openjdk-17-jdk-headless
fi
if have apt-get; then
  $SUDO apt-get install -y curl unzip zip git build-essential pkg-config >/dev/null
fi
[ "$(java_major || echo 0)" -ge 17 ] || die "JDK 17+ gerekli (bulunan: $(java_major || echo yok))."
for t in curl unzip; do have "$t" || die "$t gerekli."; done
have cc || die "C derleyici (gcc/cc) gerekli (cargo-ndk derlemesi için): sudo apt install build-essential"

# --- 3) Android SDK / NDK -----------------------------------------------------------
export ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
mkdir -p "$ANDROID_HOME"
SDKMANAGER="$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager"
if [ ! -x "$SDKMANAGER" ]; then
  log "Android cmdline-tools indiriliyor"
  TMP="$(mktemp -d)"; curl -fL "$CMDLINE_TOOLS_URL" -o "$TMP/clt.zip"
  unzip -q "$TMP/clt.zip" -d "$TMP"; mkdir -p "$ANDROID_HOME/cmdline-tools"
  rm -rf "$ANDROID_HOME/cmdline-tools/latest"; mv "$TMP/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest"; rm -rf "$TMP"
fi
log "Android SDK lisansları kabul ediliyor"
yes | "$SDKMANAGER" --sdk_root="$ANDROID_HOME" --licenses >/dev/null 2>&1 || true
log "SDK bileşenleri kuruluyor (platform-tools, platform 37, NDK $NDK_VERSION)"
"$SDKMANAGER" --sdk_root="$ANDROID_HOME" "platform-tools" "ndk;$NDK_VERSION" || die "NDK $NDK_VERSION kurulamadı."
# compileSdk 37 (minör sürüm 2): paket adı SDK sürümüne göre değişebilir; bulunanı kurmayı dene, kalanını Gradle tamamlar.
PLAT="$("$SDKMANAGER" --sdk_root="$ANDROID_HOME" --list 2>/dev/null | grep -o 'platforms;android-37[^ ]*' | sort -u | head -n 5 || true)"
for p in $PLAT; do "$SDKMANAGER" --sdk_root="$ANDROID_HOME" "$p" || true; done
export ANDROID_NDK_HOME="$ANDROID_HOME/ndk/$NDK_VERSION"
[ -d "$ANDROID_NDK_HOME" ] || die "NDK klasörü yok: $ANDROID_NDK_HOME"
[ -f local.properties ] || echo "sdk.dir=$ANDROID_HOME" > local.properties

# --- 4) Rust + cargo-ndk (PetLib) ---------------------------------------------------
if ! have cargo; then
  log "Rust (rustup) kuruluyor"
  curl -fsSL https://sh.rustup.rs | sh -s -- -y --profile minimal || true
fi
# shellcheck disable=SC1091
[ -f "$HOME/.cargo/env" ] && . "$HOME/.cargo/env"
if have rustup; then
  log "Rust Android hedefleri kuruluyor"
  # shellcheck disable=SC2086
  rustup target add $RUST_TARGETS || true
  if ! cargo ndk --version >/dev/null 2>&1; then
    log "cargo-ndk $CARGO_NDK_VERSION kuruluyor"
    cargo install cargo-ndk --version "$CARGO_NDK_VERSION" --locked || true
  fi
else
  log "Uyarı: rustup bulunamadı. PetLib Rust derlemesi atlanacak."
fi

# --- 5) Derleme: gradlew build ------------------------------------------------------
chmod +x gradlew
log "Gradle derlemesi başlıyor (Universal APK). Bu işlem ilk seferde uzun sürebilir."
# build = assemble + check; yalnızca APK için gereksiz olan lint ve testler hariç tutulur.
# shellcheck disable=SC2086
./gradlew build -x test -x lint -Darch=all --stacktrace ${GSG_GRADLE_ARGS:-}

# --- 6) APK'ları topla --------------------------------------------------------------
mkdir -p artifacts
FOUND=0
for f in ZalithLauncher/build/outputs/apk/debug/*.apk ZalithLauncher/build/outputs/apk/release/*.apk; do
  [ -f "$f" ] || continue
  case "$f" in
    */release/*) out="artifacts/GSGLauncher-26.0.1-universal-release-testsigned.apk" ;;
    *)           out="artifacts/GSGLauncher-26.0.1-universal-debug.apk" ;;
  esac
  cp -f "$f" "$out"; FOUND=1
done
[ "$FOUND" = 1 ] || die "APK üretilmedi. Yukarıdaki Gradle hata çıktısına bakın."
log "Tamam. APK dosyaları:"; ls -la artifacts/*.apk
echo "Not: release APK, kendi anahtarınızı vermediyseniz upstream'in herkese açık debug anahtarıyla imzalanır (yalnızca test)."
