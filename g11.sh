#!/usr/bin/env bash
# GSG Launcher g11.sh — g3..g10'un ÜSTÜNE uygulanır (sırayla g3 ... g11).
# Ekler: önizlemeli animasyonlu tema koleksiyonu (assets/gsg_wallpapers/*.mp4 otomatik listelenir). Gradle/PetLib'e dokunmaz.
# Kullanım: bash g11.sh [proje_klasoru]    (derleme yapmaz)
set -uo pipefail
P="${1:-.}"; P="$(cd "$P" 2>/dev/null && pwd)" || { echo "HATA: klasör yok"; exit 1; }
M="$P/ZalithLauncher/src/main"
ok(){ echo "  [OK]   $*"; }; warn(){ echo "  [UYARI] $*"; }; fail(){ echo "  [HATA] $*"; exit 1; }
echo "== GSG g11: ortam kontrolü =="
[ -f "$P/gradlew" ] && [ -d "$M" ] || fail "$P bir GSG proje kökü değil (gradlew / ZalithLauncher/src/main yok)"
ok "proje: $P"
command -v python3 >/dev/null || fail "python3 gerekli"; ok "python3 var"
command -v java >/dev/null && ok "java: $(java -version 2>&1 | grep -m1 version)" || warn "java PATH'te yok (Android Studio kendi JDK'sını kullanır)"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
[ -z "$SDK" ] && [ -f "$P/local.properties" ] && SDK="$(grep '^sdk.dir=' "$P/local.properties" | head -1 | cut -d= -f2-)"
[ -n "$SDK" ] && ok "Android SDK: $SDK" || warn "SDK yolu bulunamadı (Android Studio local.properties yazar)"
command -v cargo >/dev/null && ok "cargo var" || warn "cargo PATH'te yok (PetLib/Rust için gerekli)"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
sed -n '/^#PAYLOAD_BEGIN$/,/^#PAYLOAD_END$/p' "$0" | sed '1d;$d' | base64 -d | tar xz -C "$T" || fail "gömülü paket açılamadı (dosya bozuk/yarım indirilmiş olabilir)"
RC=0
step(){ n="$1"; echo "== GSG g11: $n =="; bash "$T/$n.sh" "$P" || { echo "  [HATA] $n başarısız (çıkış $?)"; RC=1; }; }
[ -f "$P/.gsg-backup/g3-e/.tamam" ] || fail "önce g3.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g4-g/.tamam" ] || fail "önce g4.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g5-g5/.tamam" ] || fail "önce g5.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g6-g6/.tamam" ] || fail "önce g6.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g7-g7/.tamam" ] || fail "önce g7.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g8-g8/.tamam" ] || fail "önce g8.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g9-g9/.tamam" ] || fail "önce g9.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g10-g10/.tamam" ] || fail "önce g10.sh çalıştırılmalı"
echo "== GSG g11: özellik paketi g11 =="
if [ -f "$P/.gsg-backup/g11-g11/.tamam" ]; then echo "  zaten uygulanmış (atlandı)"; else
  python3 "$T/applier.py" "$P" "$T/packs/g11" "g11-g11" && { mkdir -p "$P/.gsg-backup/g11-g11"; : > "$P/.gsg-backup/g11-g11/.tamam"; } || fail "paket g11 uygulanamadı"
fi
python3 - "$P" <<'PY' || exit 1
import sys,glob,xml.dom.minidom as md
M=sys.argv[1]+'/ZalithLauncher/src/main'; bad=0
for f in glob.glob(M+'/res/values*/*.xml'):
    try: md.parse(f)
    except Exception as x: print('  [HATA] XML',f,x); bad+=1
t=open(M+'/java/com/movtery/zalithlauncher/ui/screens/game/GameScreen.kt',encoding='utf8').read()
import os
if not os.path.exists(M+'/java/com/movtery/zalithlauncher/gsg/GsgWallpaperGallery.kt'): print('  [HATA] g11 özellikleri yerinde değil'); bad+=1
else: print('  [OK]   g11 özellikleri yerinde, XML geçerli')
sys.exit(1 if bad else 0)
PY
echo "g11 TAMAM. Derleme yapılmadı; sonuç doğrulanmadı."
exit 0
#PAYLOAD_BEGIN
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
#PAYLOAD_END
