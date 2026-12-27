#!/usr/bin/env bash
# GSG Launcher: CurseForge API anahtari ayari ekler. Kullanim:  bash cf.sh [proje_klasoru]
# (proje klasoru = gradlew'in oldugu yer; verilmezse bulundugunuz klasor). Tekrar calistirmak zararsizdir.
set -euo pipefail
P="${1:-.}"; P="$(cd "$P" && pwd)"
[ -f "$P/gradlew" ] && [ -d "$P/ZalithLauncher/src/main" ] || { echo "HATA: $P bir GSG proje koku degil (gradlew / ZalithLauncher yok)"; exit 1; }
command -v python3 >/dev/null || { echo "HATA: python3 gerekli"; exit 1; }
export GSG_P="$P"
python3 - <<'PY'
import os, re, xml.dom.minidom as m
P=os.environ['GSG_P']; M=P+'/ZalithLauncher/src/main/'; J=M+'java/com/movtery/zalithlauncher/'
def rd(p): return open(p,encoding='utf-8').read()
def wr(p,s): open(p,'w',encoding='utf-8').write(s)
def need(c,msg):
    if not c: raise SystemExit('HATA: '+msg)

# 1) ayar
p=J+'setting/LauncherSettings.kt'; s=rd(p)
if 'curseforgeApiKey' not in s:
    a='    val gsgBorderOverride = stringSetting("gsgBorderOverride", "")\n'
    need(a in s,'LauncherSettings.kt icinde gsgBorderOverride yok')
    s=s.replace(a,a+'\n    /** GSG: kullanicinin kendi CurseForge API anahtari. Bossa derleme anahtari (varsa) kullanilir */\n    val curseforgeApiKey = stringSetting("curseforgeApiKey", "")\n',1)
    wr(p,s); print('ayar eklendi')

# 2) istek basligi
p=J+'path/UrlManager.kt'; s=rd(p)
if 'effectiveCurseForgeApiKey' not in s:
    need(s.count('val apiKey = BuildKeys.CURSEFORGE_API')==2,'UrlManager.kt beklenen sekilde degil')
    s=s.replace('val apiKey = BuildKeys.CURSEFORGE_API','val apiKey = effectiveCurseForgeApiKey()')
    s=s.replace('private fun isCurseForgeHost','''/** GSG: ayarlardaki kullanici anahtari oncelikli; yoksa derleme anahtari */
fun effectiveCurseForgeApiKey(): String {
    val user = LauncherSettings.curseforgeApiKey.getValue().trim()
    return if (user.isNotEmpty()) user else BuildKeys.CURSEFORGE_API
}

private fun isCurseForgeHost''',1)
    if 'import com.movtery.zalithlauncher.setting.LauncherSettings\n' not in s:
        s=s.replace('import com.movtery.zalithlauncher.BuildKeys\n','import com.movtery.zalithlauncher.BuildKeys\nimport com.movtery.zalithlauncher.setting.LauncherSettings\n',1)
    wr(p,s); print('UrlManager guncellendi')

# 3) arayuz karti
wr(J+'gsg/GsgCurseForgeKeyCard.kt','''package com.movtery.zalithlauncher.gsg

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.components.TitleAndSummary
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard

private const val URL_CURSEFORGE_CONSOLE = "https://console.curseforge.com/"

/**
 * GSG: CurseForge API anahtari ayari. Anahtar yoksa console.curseforge.com adresinden alinabilir.
 * Anahtar yalnizca cihazdaki ayarlarda tutulur, kaynak koda yazilmaz.
 */
@Composable
fun ColumnScope.GsgCurseForgeKeyCard() {
    val saved = LauncherSettings.curseforgeApiKey.state
    var text by remember(saved) { mutableStateOf(saved) }
    var visible by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    val hasBuildKey = BuildKeys.CURSEFORGE_API.isNotBlank()

    SettingsCard(
        modifier = Modifier.fillMaxWidth(),
        position = CardPosition.Bottom
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TitleAndSummary(
                title = stringResource(R.string.gsg_curseforge_key_title),
                summary = stringResource(
                    if (saved.isNotBlank() || hasBuildKey) R.string.gsg_curseforge_key_summary_set
                    else R.string.gsg_curseforge_key_summary_missing
                )
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = text,
                onValueChange = { text = it.trim() },
                singleLine = true,
                label = { Text(stringResource(R.string.gsg_curseforge_key_label)) },
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation()
            )
            FilledTonalButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { visible = !visible }
            ) {
                Text(stringResource(R.string.gsg_curseforge_key_show))
            }
            FilledTonalButton(
                modifier = Modifier.fillMaxWidth(),
                enabled = text != saved,
                onClick = { LauncherSettings.curseforgeApiKey.save(text.trim()) }
            ) {
                Text(stringResource(R.string.gsg_curseforge_key_save))
            }
            FilledTonalButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { uriHandler.openUri(URL_CURSEFORGE_CONSOLE) }
            ) {
                Text(stringResource(R.string.gsg_curseforge_key_get))
            }
        }
    }
}
''')

# 4) gorunum bolumunun son karti artik Middle, yeni kart Bottom
p=J+'gsg/GsgAppearanceSection.kt'; s=rd(p)
if 'GsgCurseForgeKeyCard' not in s and s.count('position = CardPosition.Bottom')>=1 and not os.path.exists(P+'/.cf_applied'):
    i=s.rfind('position = CardPosition.Bottom')
    s=s[:i]+'position = CardPosition.Middle'+s[i+len('position = CardPosition.Bottom'):]
    wr(p,s); open(P+'/.cf_applied','w').write('1'); print('kart konumu ayarlandi')

# 5) ayarlar ekranina ekle
p=J+'ui/screens/content/settings/LauncherSettingsScreen.kt'; s=rd(p)
if 'GsgCurseForgeKeyCard()' not in s:
    r=re.search(r'^([ \t]*)GsgAppearanceCards\([^\n]*\)\n',s,re.M)
    need(r,'LauncherSettingsScreen.kt icinde GsgAppearanceCards cagrisi bulunamadi')
    s=s[:r.end()]+r.group(1)+'GsgCurseForgeKeyCard()\n'+s[r.end():]
    s=s.replace('import com.movtery.zalithlauncher.gsg.GsgAppearanceCards\n','import com.movtery.zalithlauncher.gsg.GsgAppearanceCards\nimport com.movtery.zalithlauncher.gsg.GsgCurseForgeKeyCard\n',1)
    wr(p,s); print('ayarlar ekranina eklendi')

# 6) metinler
EN='''    <string name="gsg_curseforge_key_title">CurseForge API key</string>
    <string name="gsg_curseforge_key_summary_set">A key is set. Mod and modpack search/download from CurseForge is enabled. You can replace it below.</string>
    <string name="gsg_curseforge_key_summary_missing">No key is set, so CurseForge downloads will not work. If you do not have a key, you can get one for free at console.curseforge.com.</string>
    <string name="gsg_curseforge_key_label">API key</string>
    <string name="gsg_curseforge_key_show">Show / hide key</string>
    <string name="gsg_curseforge_key_save">Save key</string>
    <string name="gsg_curseforge_key_get">Get a key (console.curseforge.com)</string>
'''
TR='''    <string name="gsg_curseforge_key_title">CurseForge API anahtarı</string>
    <string name="gsg_curseforge_key_summary_set">Anahtar ayarlı. CurseForge'tan mod ve modpack arama/indirme etkin. Aşağıdan değiştirebilirsiniz.</string>
    <string name="gsg_curseforge_key_summary_missing">Anahtar ayarlı değil, bu yüzden CurseForge indirmeleri çalışmaz. Anahtarınız yoksa console.curseforge.com adresinden ücretsiz alabilirsiniz.</string>
    <string name="gsg_curseforge_key_label">API anahtarı</string>
    <string name="gsg_curseforge_key_show">Anahtarı göster / gizle</string>
    <string name="gsg_curseforge_key_save">Anahtarı kaydet</string>
    <string name="gsg_curseforge_key_get">Anahtar al (console.curseforge.com)</string>
'''.replace("'","\\'")
for rel,t in (('res/values/gsg_strings.xml',EN),('res/values-tr/gsg_strings.xml',TR)):
    p=M+rel; s=rd(p)
    if 'gsg_curseforge_key_title' not in s:
        s=s.replace('</resources>',t+'</resources>'); wr(p,s)
    m.parse(p)
print('metinler tamam (XML gecerli)')
PY
rm -f "$P/.cf_applied"
echo "Bitti. Simdi derleyin: cd $P && gradle build -x test -x lint -Darch=all"
