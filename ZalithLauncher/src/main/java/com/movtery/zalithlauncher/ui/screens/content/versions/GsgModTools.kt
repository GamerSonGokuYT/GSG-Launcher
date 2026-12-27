package com.movtery.zalithlauncher.ui.screens.content.versions

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.movtery.zalithlauncher.gsg.GsgAlertDialog as AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.mod.DISABLED_MOD_SUFFIX
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** GSG: mod profilleri (hangi mod açık/kapalı) — mods klasörünün yanındaki gsg_mod_profiles.json dosyasında tutulur. */
object GsgModProfiles {
    private fun file(modsDir: File) = File(modsDir.parentFile ?: modsDir, "gsg_mod_profiles.json")

    private fun readRoot(modsDir: File): JSONObject =
        runCatching { JSONObject(file(modsDir).readText()) }.getOrDefault(JSONObject())

    fun names(modsDir: File): List<String> =
        readRoot(modsDir).optJSONObject("profiles")?.keys()?.asSequence()?.sorted()?.toList() ?: emptyList()

    private fun modFiles(modsDir: File): List<File> =
        modsDir.listFiles { f -> f.isFile && (f.name.endsWith(".jar") || f.name.endsWith(".jar$DISABLED_MOD_SUFFIX")) }
            ?.toList() ?: emptyList()

    fun saveCurrent(modsDir: File, name: String) {
        val enabled = JSONArray()
        val disabled = JSONArray()
        modFiles(modsDir).forEach { f ->
            if (f.name.endsWith(DISABLED_MOD_SUFFIX)) disabled.put(f.name.removeSuffix(DISABLED_MOD_SUFFIX)) else enabled.put(f.name)
        }
        val root = readRoot(modsDir)
        val profiles = root.optJSONObject("profiles") ?: JSONObject().also { root.put("profiles", it) }
        profiles.put(name, JSONObject().put("enabled", enabled).put("disabled", disabled))
        file(modsDir).writeText(root.toString(2))
    }

    fun delete(modsDir: File, name: String) {
        val root = readRoot(modsDir)
        root.optJSONObject("profiles")?.remove(name)
        file(modsDir).writeText(root.toString(2))
    }

    /** @return (değişen, bulunamayan) */
    fun apply(modsDir: File, name: String): Pair<Int, Int> {
        val p = readRoot(modsDir).optJSONObject("profiles")?.optJSONObject(name) ?: return 0 to 0
        var changed = 0
        var missing = 0
        val en = p.optJSONArray("enabled") ?: JSONArray()
        val dis = p.optJSONArray("disabled") ?: JSONArray()
        fun safe(n: String) = n.isNotBlank() && !n.contains('/') && !n.contains("..")
        for (i in 0 until en.length()) {
            val n = en.getString(i).takeIf(::safe) ?: continue
            val on = File(modsDir, n)
            val off = File(modsDir, n + DISABLED_MOD_SUFFIX)
            when {
                on.isFile -> {}
                off.isFile -> if (off.renameTo(on)) changed++
                else -> missing++
            }
        }
        for (i in 0 until dis.length()) {
            val n = dis.getString(i).takeIf(::safe) ?: continue
            val on = File(modsDir, n)
            val off = File(modsDir, n + DISABLED_MOD_SUFFIX)
            when {
                off.isFile -> {}
                on.isFile -> if (on.renameTo(off)) changed++
                else -> missing++
            }
        }
        return changed to missing
    }
}

/** GSG: oyun klasörü yedeği (seçilen bölümler) — kullanıcının seçtiği zip dosyasına yazar / ondan geri yükler. */
object GsgBackup {
    enum class Part(val dirs: List<String>, val files: List<String>, val labelRes: Int) {
        MODS(listOf("mods"), emptyList(), R.string.gsg_g10_bk_mods),
        CONFIG(listOf("config"), emptyList(), R.string.gsg_g10_bk_config),
        SAVES(listOf("saves"), emptyList(), R.string.gsg_g10_bk_saves),
        PACKS(listOf("resourcepacks", "shaderpacks"), emptyList(), R.string.gsg_g10_bk_packs),
        OTHER(emptyList(), listOf("options.txt", "servers.dat"), R.string.gsg_g10_bk_other)
    }

    private val ALLOWED_TOP = Part.entries.flatMap { it.dirs + it.files }.toSet()

    /** @return yedeklenen dosya sayısı, hata olursa -1 */
    suspend fun backup(context: Context, gameDir: File, uri: Uri, parts: Set<Part>): Int = withContext(Dispatchers.IO) {
        runCatching {
            var count = 0
            val out = context.contentResolver.openOutputStream(uri, "wt") ?: error("açılamadı")
            ZipOutputStream(out.buffered()).use { zip ->
                parts.flatMap { it.dirs + it.files }.forEach { top ->
                    val root = File(gameDir, top)
                    if (!root.exists()) return@forEach
                    root.walkTopDown().filter { it.isFile }.forEach { f ->
                        val rel = f.relativeTo(gameDir).invariantSeparatorsPath
                        zip.putNextEntry(ZipEntry(rel))
                        f.inputStream().use { it.copyTo(zip) }
                        zip.closeEntry()
                        count++
                    }
                }
            }
            count
        }.getOrDefault(-1)
    }

    /** @return geri yüklenen dosya sayısı, hata olursa -1 */
    suspend fun restore(context: Context, gameDir: File, uri: Uri): Int = withContext(Dispatchers.IO) {
        runCatching {
            var count = 0
            val base = gameDir.canonicalFile
            val input = context.contentResolver.openInputStream(uri) ?: error("okunamadı")
            ZipInputStream(input.buffered()).use { zip ->
                var e = zip.nextEntry
                while (e != null) {
                    val name = e.name
                    val top = name.substringBefore('/')
                    if (!e.isDirectory && top in ALLOWED_TOP) {
                        val target = File(base, name).canonicalFile
                        // zip-slip koruması
                        if (target.path.startsWith(base.path + File.separator)) {
                            target.parentFile?.mkdirs()
                            target.outputStream().use { zip.copyTo(it) }
                            count++
                        }
                    }
                    zip.closeEntry()
                    e = zip.nextEntry
                }
            }
            count
        }.getOrDefault(-1)
    }
}

@Composable
fun GsgModToolsButton(modsDir: File, refresh: () -> Unit) {
    var show by remember { mutableStateOf(false) }
    TextButton(onClick = { show = true }) {
        Text(stringResource(R.string.gsg_g10_tools_button))
    }
    if (show) GsgModToolsDialog(modsDir, refresh) { show = false }
}

@Composable
private fun GsgModToolsDialog(modsDir: File, refresh: () -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val gameDir = remember(modsDir) { modsDir.parentFile ?: modsDir }
    val profiles = remember { mutableStateListOf<String>().also { it.addAll(GsgModProfiles.names(modsDir)) } }
    var newName by remember { mutableStateOf("") }
    val parts = remember { mutableStateListOf(GsgBackup.Part.MODS, GsgBackup.Part.CONFIG) }
    var confirmRestore by remember { mutableStateOf<Uri?>(null) }

    fun toast(text: String) = Toast.makeText(context, text, Toast.LENGTH_LONG).show()

    val createLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) scope.launch {
            val n = GsgBackup.backup(context, gameDir, uri, parts.toSet())
            toast(if (n >= 0) context.getString(R.string.gsg_g10_bk_done, n) else context.getString(R.string.gsg_g10_op_failed))
        }
    }
    val openLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) confirmRestore = uri
    }

    confirmRestore?.let { uri ->
        AlertDialog(
            onDismissRequest = { confirmRestore = null },
            title = { Text(stringResource(R.string.generic_warning)) },
            text = { Text(stringResource(R.string.gsg_g10_bk_restore_warn)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmRestore = null
                    scope.launch {
                        val n = GsgBackup.restore(context, gameDir, uri)
                        toast(if (n >= 0) context.getString(R.string.gsg_g10_bk_restored, n) else context.getString(R.string.gsg_g10_op_failed))
                        refresh()
                    }
                }) { Text(stringResource(R.string.generic_confirm)) }
            },
            dismissButton = { TextButton(onClick = { confirmRestore = null }) { Text(stringResource(R.string.generic_cancel)) } }
        )
    }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.gsg_g10_tools_title)) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(stringResource(R.string.gsg_g10_profiles_header), style = MaterialTheme.typography.titleSmall)
                if (profiles.isEmpty()) {
                    Text(stringResource(R.string.gsg_g10_profiles_empty), style = MaterialTheme.typography.bodySmall)
                }
                profiles.toList().forEach { name ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = {
                            val (c, m) = GsgModProfiles.apply(modsDir, name)
                            toast(context.getString(R.string.gsg_g10_profile_applied, c, m))
                            refresh()
                        }) { Text(stringResource(R.string.gsg_g10_apply)) }
                        TextButton(onClick = {
                            GsgModProfiles.delete(modsDir, name)
                            profiles.remove(name)
                        }) { Text(stringResource(R.string.generic_delete)) }
                    }
                }
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = newName,
                    onValueChange = { newName = it.take(40) },
                    singleLine = true,
                    label = { Text(stringResource(R.string.gsg_g10_profile_name)) }
                )
                TextButton(
                    enabled = newName.isNotBlank(),
                    onClick = {
                        val n = newName.trim()
                        runCatching { GsgModProfiles.saveCurrent(modsDir, n) }
                            .onSuccess {
                                if (n !in profiles) { profiles.add(n); profiles.sort() }
                                newName = ""
                                toast(context.getString(R.string.gsg_g10_profile_saved))
                            }
                            .onFailure { toast(context.getString(R.string.gsg_g10_op_failed)) }
                    }
                ) { Text(stringResource(R.string.gsg_g10_profile_save)) }

                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

                Text(stringResource(R.string.gsg_g10_bk_header), style = MaterialTheme.typography.titleSmall)
                GsgBackup.Part.entries.forEach { part ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = part in parts,
                            onCheckedChange = { if (it) parts.add(part) else parts.remove(part) }
                        )
                        Text(stringResource(part.labelRes), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Row {
                    TextButton(
                        enabled = parts.isNotEmpty(),
                        onClick = {
                            val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
                            createLauncher.launch("gsg-backup-$stamp.zip")
                        }
                    ) { Text(stringResource(R.string.gsg_g10_bk_create)) }
                    TextButton(onClick = { openLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) }) {
                        Text(stringResource(R.string.gsg_g10_bk_restore))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.generic_close)) } }
    )
}
