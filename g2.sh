#!/usr/bin/env bash
# GSG Launcher g2: Ely.by girişi + GPU Benchmark (ZalithLauncher 2 Plus kaynaklı)
# Kullanım: proje köküne (settings.gradle.kts olan klasör) gir ve: bash g2.sh   (veya bash g2.sh /proje/yolu)
set -euo pipefail
ROOT="${1:-.}"
[ -d "$ROOT/ZalithLauncher/src/main" ] || { echo "HATA: $ROOT proje kökü değil (ZalithLauncher/src/main yok)"; exit 1; }
ROOT="$(cd "$ROOT" && pwd)"
SELF="$(cd "$(dirname "$0")" && pwd)/$(basename "$0")"
T="$(mktemp -d)"; trap 'rm -rf "$T"' EXIT
sed -n '/^#PAYLOAD_BEGIN$/,/^#PAYLOAD_END$/p' "$SELF" | sed '1d;$d' | base64 -d | tar xz -C "$T"
MAIN="$ROOT/ZalithLauncher/src/main"
cp "$T/java/BenchmarkGLRenderer.kt" "$T/java/RendererBenchmarkOverlay.kt" "$MAIN/java/com/movtery/zalithlauncher/ui/screens/content/settings/"
for d in "$T"/res/*/; do n="$(basename "$d")"; mkdir -p "$MAIN/res/$n"; cp "$d"gsg_benchmark_strings.xml "$MAIN/res/$n/"; done
python3 - "$ROOT" <<'PY'
import sys,re,os
root=sys.argv[1]
base=root+'/ZalithLauncher/src/main/java/com/movtery/zalithlauncher/'
def edit(path,fn):
    t=open(path,encoding='utf8').read(); n=fn(t)
    if n!=t: open(path,'w',encoding='utf8').write(n); print('edited',os.path.basename(path))
    else: print('unchanged',os.path.basename(path))
def must(t,old,new,mark):
    if mark in t: return t
    assert old in t,'anchor missing: '+old[:50]
    return t.replace(old,new,1)
def addimps(t,imps):
    for i in imps:
        if i not in t:
            m=re.search(r'^import .*$',t,re.M); t=t[:m.start()]+i+'\n'+t[m.start():]
    return t
# --- AccountUtils
def f(t):
    t=must(t,'fun Account.isMicrosoftAccount()','fun Account.isElyByAccount(): Boolean {\n    return isAuthServerAccount() && otherBaseUrl == ELY_BY_AUTH_SERVER_URL\n}\n\nfun Account.isMicrosoftAccount()','isElyByAccount')
    return addimps(t,['import com.movtery.zalithlauncher.game.account.auth_server.ELY_BY_AUTH_SERVER_URL'])
edit(base+'game/account/AccountUtils.kt',f)
# --- AccountElements
def f(t):
    old='''                            items(authServers) { server ->
                                LoginItem('''
    new='''                            item {
                                //Ely.by 快速登录
                                LoginItem(
                                    title = stringResource(R.string.account_add_server_quick_ely_by),
                                    onClick = {
                                        onAuthServerLogin(
                                            AuthServer(
                                                baseUrl = ELY_BY_AUTH_SERVER_URL,
                                                serverName = "Ely.by",
                                                register = "https://account.ely.by/register"
                                            )
                                        )
                                        onDismissRequest()
                                    }
                                )
                            }

                            items(authServers) { server ->
                                LoginItem('''
    t=must(t,old,new,'Ely.by 快速登录')
    return addimps(t,['import com.movtery.zalithlauncher.game.account.auth_server.ELY_BY_AUTH_SERVER_URL'])
edit(base+'ui/screens/content/elements/AccountElements.kt',f)
# --- RendererSettingsScreen
def f(t):
    t=must(t,'''                    val currentRendererId = RendererSettings.renderer.state''','''                    var showBenchmark by remember { mutableStateOf(false) }
                    if (showBenchmark) {
                        Dialog(
                            onDismissRequest = { showBenchmark = false },
                            properties = DialogProperties(usePlatformDefaultWidth = false)
                        ) {
                            RendererBenchmarkOverlay(
                                availableRenderers = Renderers.getRenderers(),
                                onDismiss = { showBenchmark = false }
                            )
                        }
                    }
                    RunBenchmarkPill(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        onClick = { showBenchmark = true }
                    )

                    val currentRendererId = RendererSettings.renderer.state''','showBenchmark')
    if 'private fun RunBenchmarkPill' not in t:
        t=t.rstrip('\n')+'''

@Composable
private fun RunBenchmarkPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val gradient = remember(colorScheme) {
        Brush.horizontalGradient(
            listOf(colorScheme.primary, colorScheme.tertiary)
        )
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = Color.Transparent,
        shadowElevation = 3.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .background(brush = gradient, shape = CircleShape)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_rocket_launch_filled),
                contentDescription = null,
                tint = colorScheme.onPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                modifier = Modifier.padding(start = 10.dp),
                text = stringResource(R.string.benchmark_run),
                style = MaterialTheme.typography.titleSmall,
                color = colorScheme.onPrimary
            )
        }
    }
}
'''
    return addimps(t,['import androidx.compose.foundation.background','import androidx.compose.foundation.layout.size','import androidx.compose.foundation.shape.CircleShape','import androidx.compose.material3.Surface','import androidx.compose.ui.graphics.Brush','import androidx.compose.ui.graphics.Color','import androidx.compose.ui.window.Dialog','import androidx.compose.ui.window.DialogProperties','import androidx.compose.runtime.mutableStateOf','import androidx.compose.runtime.getValue','import androidx.compose.runtime.setValue','import androidx.compose.runtime.remember','import androidx.compose.ui.unit.dp','import androidx.compose.ui.Alignment','import androidx.compose.material3.MaterialTheme','import androidx.compose.material3.Text','import androidx.compose.material3.Icon','import androidx.compose.ui.res.painterResource','import androidx.compose.ui.res.stringResource','import androidx.compose.foundation.layout.Arrangement','import androidx.compose.foundation.layout.Row','import androidx.compose.foundation.layout.padding','import androidx.compose.foundation.layout.fillMaxWidth'])
edit(base+'ui/screens/content/settings/RendererSettingsScreen.kt',f)
PY
echo 'g2 tamam: Ely.by girişi + GPU Benchmark eklendi.'
exit 0
#PAYLOAD_BEGIN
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

#PAYLOAD_END
