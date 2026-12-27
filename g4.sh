#!/usr/bin/env bash
# GSG Launcher g4.sh — g3'ün ÜSTÜNE uygulanır (önce g3.sh çalıştırılmış olmalı).
# Ekler: oyun menüsünde "Yükleme penceresini kapat" ve "Yüklenirken kontrolleri gizle" ayarları. PetLib/Gradle'a dokunmaz.
# Kullanım: bash g4.sh [proje_klasoru]    (derleme yapmaz)
set -uo pipefail
P="${1:-.}"; P="$(cd "$P" 2>/dev/null && pwd)" || { echo "HATA: klasör yok"; exit 1; }
M="$P/ZalithLauncher/src/main"
ok(){ echo "  [OK]   $*"; }; warn(){ echo "  [UYARI] $*"; }; fail(){ echo "  [HATA] $*"; exit 1; }
echo "== GSG g4: ortam kontrolü =="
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
step(){ n="$1"; echo "== GSG g4: $n =="; bash "$T/$n.sh" "$P" || { echo "  [HATA] $n başarısız (çıkış $?)"; RC=1; }; }
[ -f "$P/.gsg-backup/g3-e/.tamam" ] || fail "önce g3.sh çalıştırılmalı"
echo "== GSG g4: özellik paketi g =="
if [ -f "$P/.gsg-backup/g4-g/.tamam" ]; then echo "  zaten uygulanmış (atlandı)"; else
  python3 "$T/applier.py" "$P" "$T/packs/g" "g4-g" && { mkdir -p "$P/.gsg-backup/g4-g"; : > "$P/.gsg-backup/g4-g/.tamam"; } || fail "paket g uygulanamadı"
fi
python3 - "$P" <<'PY' || exit 1
import sys,glob,xml.dom.minidom as md
M=sys.argv[1]+'/ZalithLauncher/src/main'; bad=0
for f in glob.glob(M+'/res/values*/*.xml'):
    try: md.parse(f)
    except Exception as x: print('  [HATA] XML',f,x); bad+=1
t=open(M+'/java/com/movtery/zalithlauncher/ui/screens/game/GameScreen.kt',encoding='utf8').read()
if 'hideControlsDuringLoading' not in t: print('  [HATA] GameScreen bağlanmamış'); bad+=1
else: print('  [OK]   g4 özellikleri yerinde, XML geçerli')
sys.exit(1 if bad else 0)
PY
echo "g4 TAMAM. Derleme yapılmadı; sonuç doğrulanmadı."
exit 0
#PAYLOAD_BEGIN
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
#PAYLOAD_END
