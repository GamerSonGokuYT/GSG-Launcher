#!/usr/bin/env bash
# GSG Launcher g15.sh — g3..g14'ün ÜSTÜNE uygulanır (sırayla g3 ... g15).
# Ekler: Hakkında ekranının altına Liquid Glass 'Resmi olmayan değiştirilmiş sürüm' bildirimi. Gradle/PetLib'e dokunmaz.
# Kullanım: bash g15.sh [proje_klasoru]    (derleme yapmaz)
set -uo pipefail
P="${1:-.}"; P="$(cd "$P" 2>/dev/null && pwd)" || { echo "HATA: klasör yok"; exit 1; }
M="$P/ZalithLauncher/src/main"
ok(){ echo "  [OK]   $*"; }; warn(){ echo "  [UYARI] $*"; }; fail(){ echo "  [HATA] $*"; exit 1; }
echo "== GSG g15: ortam kontrolü =="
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
step(){ n="$1"; echo "== GSG g15: $n =="; bash "$T/$n.sh" "$P" || { echo "  [HATA] $n başarısız (çıkış $?)"; RC=1; }; }
[ -f "$P/.gsg-backup/g3-e/.tamam" ] || fail "önce g3.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g4-g/.tamam" ] || fail "önce g4.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g5-g5/.tamam" ] || fail "önce g5.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g6-g6/.tamam" ] || fail "önce g6.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g7-g7/.tamam" ] || fail "önce g7.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g8-g8/.tamam" ] || fail "önce g8.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g9-g9/.tamam" ] || fail "önce g9.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g10-g10/.tamam" ] || fail "önce g10.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g11-g11/.tamam" ] || fail "önce g11.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g12-g12/.tamam" ] || fail "önce g12.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g13-g13/.tamam" ] || fail "önce g13.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g14-g14/.tamam" ] || fail "önce g14.sh çalıştırılmalı"
echo "== GSG g15: özellik paketi g15 =="
if [ -f "$P/.gsg-backup/g15-g15/.tamam" ]; then echo "  zaten uygulanmış (atlandı)"; else
  python3 "$T/applier.py" "$P" "$T/packs/g15" "g15-g15" && { mkdir -p "$P/.gsg-backup/g15-g15"; : > "$P/.gsg-backup/g15-g15/.tamam"; } || fail "paket g15 uygulanamadı"
fi
python3 - "$P" <<'PY' || exit 1
import sys,glob,xml.dom.minidom as md
M=sys.argv[1]+'/ZalithLauncher/src/main'; bad=0
for f in glob.glob(M+'/res/values*/*.xml'):
    try: md.parse(f)
    except Exception as x: print('  [HATA] XML',f,x); bad+=1
t=open(M+'/java/com/movtery/zalithlauncher/ui/screens/game/GameScreen.kt',encoding='utf8').read()
import os
if not os.path.exists(M+'/java/com/movtery/zalithlauncher/gsg/GsgDisclaimerCard.kt'): print('  [HATA] g15 özellikleri yerinde değil'); bad+=1
else: print('  [OK]   g15 özellikleri yerinde, XML geçerli')
sys.exit(1 if bad else 0)
PY
echo "g15 TAMAM. Derleme yapılmadı; sonuç doğrulanmadı."
exit 0
#PAYLOAD_BEGIN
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
#PAYLOAD_END
