#!/usr/bin/env bash
# GSG Launcher g6.sh — g3, g4 ve g5'in ÜSTÜNE uygulanır (sırayla g3, g4, g5, g6).
# Ekler: sürüm kartlarında oyun süresi bilgisi (son oynama + toplam süre). Gradle/PetLib'e dokunmaz.
# Kullanım: bash g6.sh [proje_klasoru]    (derleme yapmaz)
set -uo pipefail
P="${1:-.}"; P="$(cd "$P" 2>/dev/null && pwd)" || { echo "HATA: klasör yok"; exit 1; }
M="$P/ZalithLauncher/src/main"
ok(){ echo "  [OK]   $*"; }; warn(){ echo "  [UYARI] $*"; }; fail(){ echo "  [HATA] $*"; exit 1; }
echo "== GSG g6: ortam kontrolü =="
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
step(){ n="$1"; echo "== GSG g6: $n =="; bash "$T/$n.sh" "$P" || { echo "  [HATA] $n başarısız (çıkış $?)"; RC=1; }; }
[ -f "$P/.gsg-backup/g3-e/.tamam" ] || fail "önce g3.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g4-g/.tamam" ] || fail "önce g4.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g5-g5/.tamam" ] || fail "önce g5.sh çalıştırılmalı"
echo "== GSG g6: özellik paketi g6 =="
if [ -f "$P/.gsg-backup/g6-g6/.tamam" ]; then echo "  zaten uygulanmış (atlandı)"; else
  python3 "$T/applier.py" "$P" "$T/packs/g6" "g6-g6" && { mkdir -p "$P/.gsg-backup/g6-g6"; : > "$P/.gsg-backup/g6-g6/.tamam"; } || fail "paket g6 uygulanamadı"
fi
python3 - "$P" <<'PY' || exit 1
import sys,glob,xml.dom.minidom as md
M=sys.argv[1]+'/ZalithLauncher/src/main'; bad=0
for f in glob.glob(M+'/res/values*/*.xml'):
    try: md.parse(f)
    except Exception as x: print('  [HATA] XML',f,x); bad+=1
t=open(M+'/java/com/movtery/zalithlauncher/ui/screens/game/GameScreen.kt',encoding='utf8').read()
import os
if 'PlayTimeInfoRow' not in open(M+'/java/com/movtery/zalithlauncher/ui/screens/content/elements/VersionsManageElements.kt',encoding='utf8').read(): print('  [HATA] g6 özellikleri yerinde değil'); bad+=1
else: print('  [OK]   g6 özellikleri yerinde, XML geçerli')
sys.exit(1 if bad else 0)
PY
echo "g6 TAMAM. Derleme yapılmadı; sonuç doğrulanmadı."
exit 0
#PAYLOAD_BEGIN
H4sIAAAAAAAAA+1dz2/byBX2WX/FrHazErE09cuiUtlyNmt0dwM420VibNEmgTASR9JY1JCYIe3Iga9F0UOL9rJAgaLYU1Gghx6K
IujurUD/jwDdFHvqv9A3JGVRki2LtMmgyXw5SCRn5r2Z7803b0aWYlS2MkcV0Go2g1fA8mvwvtZs1Bo7Zs1smXC/1ao3t1Aze9e2
tnzhYY7QFnccb125657/n8KouLg/FplGQWL+a7Vq3VT854EZ/0MzuxBIwX9jp674zwMx/gfUJpkIQXL+6zs7O4r/PLDC/8+xTb3R
IfZZf0T4rYRDcv6bDbOm+M8D1/EveP/GMZCcf7PWrCr+88Am/E8wZTcJguT8t6otpf+5YGP+efrcIAX/pqn2f7kgEf8n2PaJ2B47
ySIhMf/1WrPVUPzngZT8D8WwO2x2XRtPPTohXeFxyobCeD6xV21Igk1I6K/if6dpLvHfqjVh/1fNYwDecf737gFl6IRwQR3WKdaM
ahER1ncsoLNT9L3B9t3ivf3CHtDv+LxPxH4BAfZCwhHDE9IpyjDoBnFgY+EFUUGs4v4hXKDwoo3uiL1KWGl9C57jYbu4/yXcQPLG
5jVH4KDoTijzPSKK+3dqH1gjdKf+gTXZrP68ZrzGXiXW9TfN1u0jzfynXg76r87/ckFK/rPX/6bS/zyg9F/pf9L5n3QnmEr/1flf
LkjJf/b6X1X6nweU/iv9T5z/JTwNTqX/6vw/F6TkP3P932kp/c8DSv+V/iec/4k/Bkqh/zVTff6XC9Lwn0j8t9Lov9ncaSj9zwNK
/5X+J83/Tmjm+b9ZVfl/LkjJ/+3m/63mSv5vqvOfXJCl/h+M/vUNRfarf/yJob7/6tvf0sTLwNHo1bd/oGhIMTQhm1PLwe0izfx3
vW3+yaPN14Dk+l+vq/OffHAD/jdeA1Kc/5jq/CcfqPz/HRP8JaSZ/17Cr4Wkyv9bSv/zQEr+bzf/N3dW83/19z+5IEv9f+ww5Eyh
CE4s/z8JqiHxz+/A8M2SfhGsAdY48SIQr/LWrgJp5j8UTLQApND/VkOd/+eCtPwnWQBS5P9wofQ/D6j8X+X/Sec/97PP/2vq/CcX
pOQ/87//MdX5Ty5Q+q/0P+n8Pxtt84Mvsj3/N9X3f3PBDfi/tfP/ZrWxcv7fUPl/LshS///98lev//LN65cv//PrP//3u98nXAHC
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
#PAYLOAD_END
