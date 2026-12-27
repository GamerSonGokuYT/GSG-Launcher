package com.movtery.zalithlauncher.gsg

import android.content.Context
import android.net.Uri
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.theme.ColorThemeType
import com.movtery.zalithlauncher.viewmodel.BackgroundViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray

/**
 * GSG animasyonlu tema koleksiyonu.
 *
 * Koleksiyon, assets/gsg_wallpapers/ klasöründeki tüm .mp4 dosyalarından otomatik oluşur; yeni video eklemek için
 * dosyayı o klasöre koymak yeterli. İsteğe bağlı assets/gsg_wallpapers/collection.json ile ad ve eşleşen renk teması verilir:
 *   [{"file":"gece_sehri.mp4","tr":"Gece Şehri","en":"Night City","theme":"crimson_ronin"}]
 * Dosya adı listede yoksa başlık dosya adından üretilir ve renk teması değişmez.
 */
data class GsgGalleryItem(
    val assetPath: String,
    val titleTr: String,
    val titleEn: String,
    val themeId: String?
)

private const val DIR = "gsg_wallpapers"

private val KNOWN = mapOf(
    "blue_event_horizon.mp4" to Triple("blue_event_horizon", R.string.gsg_wallpaper_blue_event_horizon, null),
    "white_singularity.mp4" to Triple("white_singularity", R.string.gsg_wallpaper_white_singularity, null),
    "crimson_ronin.mp4" to Triple("crimson_ronin", R.string.gsg_wallpaper_crimson_ronin, null),
    "monochrome_nebula.mp4" to Triple("monochrome_nebula", R.string.gsg_wallpaper_monochrome_nebula, null)
)

private fun prettify(file: String): String =
    file.removeSuffix(".mp4").replace('_', ' ').replace('-', ' ').trim()
        .split(' ').filter { it.isNotEmpty() }
        .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
        .ifBlank { file }

fun loadGsgGallery(context: Context): List<GsgGalleryItem> {
    val files = runCatching { context.assets.list(DIR)?.toList() ?: emptyList() }.getOrDefault(emptyList())
        .filter { it.endsWith(".mp4", ignoreCase = true) }
        .sorted()
    val meta = runCatching {
        val text = context.assets.open("$DIR/collection.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(text)
        (0 until arr.length()).associate { i ->
            val o = arr.getJSONObject(i)
            o.getString("file") to Triple(o.optString("tr"), o.optString("en"), o.optString("theme").ifBlank { null })
        }
    }.getOrDefault(emptyMap())
    return files.map { f ->
        val m = meta[f]
        val known = KNOWN[f]
        val fallback = prettify(f)
        GsgGalleryItem(
            assetPath = "$DIR/$f",
            titleTr = m?.first?.ifBlank { null } ?: known?.let { context.getString(it.second) } ?: fallback,
            titleEn = m?.second?.ifBlank { null } ?: known?.let { context.getString(it.second) } ?: fallback,
            themeId = m?.third ?: known?.first
        )
    }
}

/** Tam ekran önizlemeli koleksiyon: kartlara basınca aşağı doğru açılır, video önizlenir, seçenekler görünür. */
@Composable
fun GsgWallpaperGalleryDialog(backgroundViewModel: BackgroundViewModel?, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val turkish = LocalConfiguration.current.locales.get(0)?.language == "tr"
    val items = remember { loadGsgGallery(context) }
    var expanded by remember { mutableStateOf<String?>(null) }
    val failedText = stringResource(R.string.gsg_toast_wallpaper_failed)
    val appliedText = stringResource(R.string.gsg_gallery_applied)
    val currentTheme = LauncherSettings.gsgThemeId.state

    fun apply(item: GsgGalleryItem, withTheme: Boolean) {
        val vm = backgroundViewModel ?: return
        scope.launch {
            val ok = runCatching { vm.importAsset(context, item.assetPath) }.isSuccess
            if (ok) {
                if (withTheme && item.themeId != null) {
                    LauncherSettings.gsgThemeId.save(item.themeId)
                    LauncherSettings.launcherColorTheme.save(ColorThemeType.GSG)
                }
                Toast.makeText(context, appliedText, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, failedText, Toast.LENGTH_LONG).show()
            }
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.generic_close)) }
                    Text(
                        modifier = Modifier.weight(1f).padding(start = 8.dp),
                        text = stringResource(R.string.gsg_gallery_title, items.size),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (items.isEmpty()) {
                    Text(
                        modifier = Modifier.padding(24.dp),
                        text = stringResource(R.string.gsg_gallery_empty),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items, key = { it.assetPath }) { item ->
                        val isOpen = expanded == item.assetPath
                        val theme = item.themeId?.let { id -> GsgThemes.builtIn.firstOrNull { it.id == id } }
                        Card(
                            modifier = Modifier.fillMaxWidth().animateContentSize(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expanded = if (isOpen) null else item.assetPath }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    modifier = Modifier.weight(1f),
                                    text = if (turkish) item.titleTr else item.titleEn,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (theme != null) {
                                    listOf(theme.seed, theme.accent, theme.accent2).forEach { argb ->
                                        Box(Modifier.size(12.dp).clip(CircleShape).background(Color(argb)))
                                    }
                                }
                                Text(if (isOpen) "▲" else "▼", style = MaterialTheme.typography.labelMedium)
                            }
                            AnimatedVisibility(
                                visible = isOpen,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.Black)
                                    ) {
                                        // oynatıcı yalnızca kart açıkken oluşur; kapanınca serbest bırakılır
                                        GalleryPreviewPlayer(item.assetPath)
                                    }
                                    FilledTonalButton(
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = backgroundViewModel != null,
                                        onClick = { apply(item, withTheme = false) }
                                    ) { Text(stringResource(R.string.gsg_gallery_apply_wallpaper)) }
                                    if (item.themeId != null) {
                                        FilledTonalButton(
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = backgroundViewModel != null,
                                            onClick = { apply(item, withTheme = true) }
                                        ) {
                                            Text(
                                                stringResource(
                                                    if (currentTheme == item.themeId) R.string.gsg_gallery_apply_both_active
                                                    else R.string.gsg_gallery_apply_both
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun GalleryPreviewPlayer(assetPath: String) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val player = remember(assetPath) {
        ExoPlayer.Builder(context).build().apply {
            volume = 0f
            repeatMode = Player.REPEAT_MODE_ONE
            setMediaItem(MediaItem.fromUri(Uri.parse("asset:///$assetPath")))
            prepare()
        }
    }
    DisposableEffect(player, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME -> player.playWhenReady = true
                Lifecycle.Event.ON_STOP -> player.playWhenReady = false
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        player.playWhenReady = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.release()
        }
    }
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            }
        }
    )
}
