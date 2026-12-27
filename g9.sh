#!/usr/bin/env bash
# GSG Launcher g9.sh — g3..g8'in ÜSTÜNE uygulanır (sırayla g3 ... g9).
# Ekler: ayarları (hesap/token olmadan) dışa/içe aktarma + mod güncelleme rozetine dokununca tümünü güncelle akışı. Gradle/PetLib'e dokunmaz.
# Kullanım: bash g9.sh [proje_klasoru]    (derleme yapmaz)
set -uo pipefail
P="${1:-.}"; P="$(cd "$P" 2>/dev/null && pwd)" || { echo "HATA: klasör yok"; exit 1; }
M="$P/ZalithLauncher/src/main"
ok(){ echo "  [OK]   $*"; }; warn(){ echo "  [UYARI] $*"; }; fail(){ echo "  [HATA] $*"; exit 1; }
echo "== GSG g9: ortam kontrolü =="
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
step(){ n="$1"; echo "== GSG g9: $n =="; bash "$T/$n.sh" "$P" || { echo "  [HATA] $n başarısız (çıkış $?)"; RC=1; }; }
[ -f "$P/.gsg-backup/g3-e/.tamam" ] || fail "önce g3.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g4-g/.tamam" ] || fail "önce g4.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g5-g5/.tamam" ] || fail "önce g5.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g6-g6/.tamam" ] || fail "önce g6.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g7-g7/.tamam" ] || fail "önce g7.sh çalıştırılmalı"
[ -f "$P/.gsg-backup/g8-g8/.tamam" ] || fail "önce g8.sh çalıştırılmalı"
echo "== GSG g9: özellik paketi g9 =="
if [ -f "$P/.gsg-backup/g9-g9/.tamam" ]; then echo "  zaten uygulanmış (atlandı)"; else
  python3 "$T/applier.py" "$P" "$T/packs/g9" "g9-g9" && { mkdir -p "$P/.gsg-backup/g9-g9"; : > "$P/.gsg-backup/g9-g9/.tamam"; } || fail "paket g9 uygulanamadı"
fi
python3 - "$P" <<'PY' || exit 1
import sys,glob,xml.dom.minidom as md
M=sys.argv[1]+'/ZalithLauncher/src/main'; bad=0
for f in glob.glob(M+'/res/values*/*.xml'):
    try: md.parse(f)
    except Exception as x: print('  [HATA] XML',f,x); bad+=1
t=open(M+'/java/com/movtery/zalithlauncher/ui/screens/game/GameScreen.kt',encoding='utf8').read()
import os
if not os.path.exists(M+'/java/com/movtery/zalithlauncher/gsg/GsgSettingsTransfer.kt'): print('  [HATA] g9 özellikleri yerinde değil'); bad+=1
else: print('  [OK]   g9 özellikleri yerinde, XML geçerli')
sys.exit(1 if bad else 0)
PY
echo "g9 TAMAM. Derleme yapılmadı; sonuç doğrulanmadı."
exit 0
#PAYLOAD_BEGIN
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
p2CTJY/0EEbKW9HI85Hd8zxBLHQQbmWKCgq2SuFnvFMq1HupYKcYsjO44QQxAkNGlNmu7xDHuoFw4RIzHtzzwbKDi9qPB/fCwyDY
eEwd7g1AzGgjD5ZkanyTQYVCexLG5oMybiRxpE7HY2NrAN8/OzmkDnkcRKvFBAsLwbIXJhAI1iMTU4GFBCEIuy6YB7MuETcRWEZb
5qcdDIN3yvvHwBNW0xxLcE4UlkL2ySAOUQd5HNapau2slgmBvsxJJ3vVhMd+7Un2O6Y88Z/KAvB/R+N/EZTT/qvH/7rG/yJI47/G
f43/d5fyxP9ld4Jy4b/+/b9CKKf9V47/jR2N/0WQxn+N/xr/7y7lWv8t+dvAufBf//5XIZTT/qvH/4bG/yJI47/Gf43/d5dyxP+l
PwPJgf+1hj7/oxDKY/+lwP9eHvzfaajznzT+r540/mv81/h/dynP+u+crn79r89/KYZy2n/17//1+r8Q0viv8V/j/92lPPF/KDf4
o9c3zwGWx/+tLb3/Xwzdwv43zgFy4P+O3v8vhjT+a/zX+H93KU/8l0v+WYBc6/9djf9FUE77f9H1/3a9PrP+393S+F8ErQ7/D1Ln
vIXnr+VIAx7h335xsQyOY5ucHsfgRpDPv0p69QtlqE35+OC3Ph4BqBNuxQfJBQnB/FPjsHDVmXA96iLiUHdALpdPCCajnZw1lyMr
eJJQlTq8Tt2G43Kic3HCTkafP/Xd8QihDAagzovx1Xl3SycHAOjBkTvOdO9wu2yKEHOKzvIBDhY6/vxpgBwCZgID9F2qBFdaUlZL
mHakhkUYdQgM9POvuRKGq/8BPzII+KohiKuPl8jogpsoB78E04N7ROfqjEChgWbvdNaQJ/5DxaUSgBz4v7ul3/8XQnntv0wCkGP9
X9/S7/8LIb3+1+t/vf6/u5Qn/nN/5ev/nU29/18I5bT/yt//7+r9/0JI47/Gf43/d5fyxP/L3gZ//Gq17/8b+vy/QugW9l/t+399
/l8hpPFf47/G/7tLeeP/8Y8rxX/99z8LolvYf5X4v7up3/8XQhr/Nf5r/L+7lOv7r14B5/9o/C+Ectp/9b//p/G/ENL4r/Ff4//d
pTzxHxfw/b8+/6cYymn/1Z//p7//K4Q0/mv81/h/dylP/D/Dq8f/bY3/hVBO+68c/7c1/hdCGv81/mv8v7uUiP9D9TfEwVJnwmNf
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
0qRJkyZNfxz6P8amsMMA8AAA
#PAYLOAD_END
