#!/usr/bin/env bash
# GSG Launcher g12.sh — g3..g11'in ÜSTÜNE uygulanır (sırayla g3 ... g12).
# Ekler: dialog/menü/widget için Liquid Glass görünümü, dokunma cam merceği + kıvılcım, vurgu tonu seçici. Gradle/PetLib'e dokunmaz.
# Kullanım: bash g12.sh [proje_klasoru]    (derleme yapmaz)
set -uo pipefail
P="${1:-.}"; P="$(cd "$P" 2>/dev/null && pwd)" || { echo "HATA: klasör yok"; exit 1; }
M="$P/ZalithLauncher/src/main"
ok(){ echo "  [OK]   $*"; }; warn(){ echo "  [UYARI] $*"; }; fail(){ echo "  [HATA] $*"; exit 1; }
echo "== GSG g12: ortam kontrolü =="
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
step(){ n="$1"; echo "== GSG g12: $n =="; bash "$T/$n.sh" "$P" || { echo "  [HATA] $n başarısız (çıkış $?)"; RC=1; }; }
[ -f "$P/.gsg-backup/g3-e/.tamam" ] || fail "önce g3.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g4-g/.tamam" ] || fail "önce g4.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g5-g5/.tamam" ] || fail "önce g5.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g6-g6/.tamam" ] || fail "önce g6.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g7-g7/.tamam" ] || fail "önce g7.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g8-g8/.tamam" ] || fail "önce g8.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g9-g9/.tamam" ] || fail "önce g9.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g10-g10/.tamam" ] || fail "önce g10.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g11-g11/.tamam" ] || fail "önce g11.sh çalıştırılmalı"
echo "== GSG g12: özellik paketi g12 =="
if [ -f "$P/.gsg-backup/g12-g12/.tamam" ]; then echo "  zaten uygulanmış (atlandı)"; else
  python3 "$T/applier.py" "$P" "$T/packs/g12" "g12-g12" && { mkdir -p "$P/.gsg-backup/g12-g12"; : > "$P/.gsg-backup/g12-g12/.tamam"; } || fail "paket g12 uygulanamadı"
fi
python3 - "$P" <<'PY' || exit 1
import sys,glob,xml.dom.minidom as md
M=sys.argv[1]+'/ZalithLauncher/src/main'; bad=0
for f in glob.glob(M+'/res/values*/*.xml'):
    try: md.parse(f)
    except Exception as x: print('  [HATA] XML',f,x); bad+=1
t=open(M+'/java/com/movtery/zalithlauncher/ui/screens/game/GameScreen.kt',encoding='utf8').read()
import os
if not os.path.exists(M+'/java/com/movtery/zalithlauncher/gsg/GsgTouchEffect.kt'): print('  [HATA] g12 özellikleri yerinde değil'); bad+=1
else: print('  [OK]   g12 özellikleri yerinde, XML geçerli')
sys.exit(1 if bad else 0)
PY
echo "g12 TAMAM. Derleme yapılmadı; sonuç doğrulanmadı."
exit 0
#PAYLOAD_BEGIN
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
#PAYLOAD_END
