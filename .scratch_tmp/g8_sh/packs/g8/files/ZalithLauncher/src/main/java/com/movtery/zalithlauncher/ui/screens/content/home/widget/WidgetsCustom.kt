/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/gpl-3.0.html>.
 */

package com.movtery.zalithlauncher.ui.screens.content.home.widget

import android.net.Uri
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.movtery.cardgrid.model.CardInteraction
import com.movtery.cardgrid.model.CardState
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.gsg.GsgPerfState
import com.movtery.zalithlauncher.ui.components.LocalImage
import com.movtery.zalithlauncher.ui.components.rememberLocalImageModel
import com.movtery.zalithlauncher.ui.screens.content.home.version.LocalHomeCardLauncher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Özel widget'ın medya türü */
private object MediaKind {
    const val NONE = 0
    const val IMAGE = 1
    const val GIF = 2
    const val VIDEO = 3
}

/** Dokununca yapılacak eylem */
private object WidgetAction {
    const val NONE = 0
    const val LINK = 1
    const val PLAY = 2
    const val ACCOUNT = 3
    const val SETTINGS = 4
    const val DOWNLOAD = 5
}

private const val MAX_MEDIA_BYTES = 64L * 1024 * 1024

@Composable
private fun accentColor(index: Int): Color = when (index) {
    1 -> MaterialTheme.colorScheme.primary
    2 -> MaterialTheme.colorScheme.secondary
    3 -> MaterialTheme.colorScheme.tertiary
    4 -> MaterialTheme.colorScheme.error
    else -> Color.Unspecified
}

/**
 * Özel / medya widget'ı: kullanıcı başlık, metin, arka plan resmi / GIF / video ve dokunma eylemi seçer.
 * Video sessiz ve döngülüdür; uygulama arka plana gidince veya benchmark sırasında durur.
 */
@Composable
fun CardState.CustomWidgetContent(cardId: String) {
    val revision = HomeWidgetStore.revision
    val title = remember(cardId, revision) { HomeWidgetStore.getStr("ctitle", cardId) }
    val text = remember(cardId, revision) { HomeWidgetStore.getStr("ctext", cardId) }
    val mediaName = remember(cardId, revision) { HomeWidgetStore.getStr("cmedia", cardId) }
    val kind = remember(cardId, revision) { HomeWidgetStore.getInt("ckind", cardId, MediaKind.NONE) }
    val sizeIdx = remember(cardId, revision) { HomeWidgetStore.getInt("csize", cardId, 1) }
    val colorIdx = remember(cardId, revision) { HomeWidgetStore.getInt("ccolor", cardId, 0) }
    val action = remember(cardId, revision) { HomeWidgetStore.getInt("caction", cardId, WidgetAction.NONE) }
    val url = remember(cardId, revision) { HomeWidgetStore.getStr("curl", cardId) }

    val mediaFile = remember(mediaName, revision) {
        mediaName.takeIf { it.isNotBlank() }?.let { File(HomeWidgetStore.mediaDir(), it) }?.takeIf { it.exists() }
    }
    val nav = LocalHomeWidgetNav.current
    val launch = LocalHomeCardLauncher.current
    val uriHandler = LocalUriHandler.current
    val currentInteraction by rememberUpdatedState(interaction)
    var editing by remember { mutableStateOf(false) }
    val hasMedia = mediaFile != null && kind != MediaKind.NONE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .widgetTap {
                if (currentInteraction != CardInteraction.Idle) return@widgetTap
                when (action) {
                    WidgetAction.LINK -> HomeWidgetStore.normalizeUrl(url)?.let { runCatching { uriHandler.openUri(it) } }
                    WidgetAction.PLAY -> VersionsManager.currentVersion.value?.let(launch) ?: nav.toVersions()
                    WidgetAction.ACCOUNT -> nav.toAccount()
                    WidgetAction.SETTINGS -> nav.toSettings()
                    WidgetAction.DOWNLOAD -> nav.toDownload()
                    else -> if (title.isBlank() && text.isBlank() && !hasMedia) editing = true
                }
            }
    ) {
        if (hasMedia && mediaFile != null) {
            when (kind) {
                MediaKind.VIDEO -> WidgetVideo(file = mediaFile)
                MediaKind.GIF -> WidgetGif(file = mediaFile)
                else -> LocalImage(
                    model = rememberLocalImageModel(mediaFile),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        if (title.isNotBlank() || text.isNotBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (hasMedia) Modifier.background(Color.Black.copy(alpha = 0.30f)) else Modifier)
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val tint = if (hasMedia) Color.White else accentColor(colorIdx)
                if (title.isNotBlank()) {
                    Text(
                        text = title,
                        color = tint,
                        style = when (sizeIdx) {
                            0 -> MaterialTheme.typography.titleSmall
                            2 -> MaterialTheme.typography.headlineMedium
                            else -> MaterialTheme.typography.titleLarge
                        },
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (text.isNotBlank()) {
                    Text(
                        text = text,
                        color = tint,
                        style = when (sizeIdx) {
                            0 -> MaterialTheme.typography.bodySmall
                            2 -> MaterialTheme.typography.titleMedium
                            else -> MaterialTheme.typography.bodyMedium
                        },
                        textAlign = TextAlign.Center,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else if (!hasMedia) {
            Text(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(12.dp),
                text = stringResource(R.string.home_widget_custom_empty),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }

    if (editing) CustomWidgetEditDialog(cardId) { editing = false }
}

@Composable
private fun WidgetGif(file: File) {
    // GIF kareleri çizim döngüsüyle ilerler; kare saati görünür olduğu sürece çalışır
    val frameTick = remember { mutableIntStateOf(0) }
    val paused = GsgPerfState.pauseAnimatedBackground
    if (!paused) {
        LaunchedEffect(Unit) {
            while (isActive) {
                androidx.compose.runtime.withFrameNanos { }
                frameTick.intValue++
            }
        }
    }
    LocalImage(
        model = rememberLocalImageModel(file),
        modifier = Modifier
            .fillMaxSize()
            .drawBehind { frameTick.intValue },
        contentScale = ContentScale.Crop,
        crossfade = false
    )
}

@OptIn(UnstableApi::class)
@Composable
private fun WidgetVideo(file: File) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val player = remember(file.absolutePath) {
        ExoPlayer.Builder(context).build().apply {
            volume = 0f
            repeatMode = Player.REPEAT_MODE_ONE
            setMediaItem(MediaItem.fromUri(Uri.fromFile(file)))
            prepare()
        }
    }
    val paused = GsgPerfState.pauseAnimatedBackground
    DisposableEffect(player, lifecycleOwner, paused) {
        var started = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME -> if (!paused) {
                    player.playWhenReady = true
                    started = true
                }
                Lifecycle.Event.ON_STOP -> player.playWhenReady = false
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        player.playWhenReady = !paused && lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.playWhenReady = false
            if (started) player.pause()
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        }
    )
}

/** Özel widget ayar penceresi */
@Composable
fun CustomWidgetEditDialog(cardId: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember(cardId) { mutableStateOf(HomeWidgetStore.getStr("ctitle", cardId)) }
    var text by remember(cardId) { mutableStateOf(HomeWidgetStore.getStr("ctext", cardId)) }
    var size by remember(cardId) { mutableIntStateOf(HomeWidgetStore.getInt("csize", cardId, 1)) }
    var color by remember(cardId) { mutableIntStateOf(HomeWidgetStore.getInt("ccolor", cardId, 0)) }
    var action by remember(cardId) { mutableIntStateOf(HomeWidgetStore.getInt("caction", cardId, WidgetAction.NONE)) }
    var url by remember(cardId) { mutableStateOf(HomeWidgetStore.getStr("curl", cardId)) }
    var mediaName by remember(cardId) { mutableStateOf(HomeWidgetStore.getStr("cmedia", cardId)) }
    var kind by remember(cardId) { mutableIntStateOf(HomeWidgetStore.getInt("ckind", cardId, MediaKind.NONE)) }
    var busy by remember { mutableStateOf(false) }
    val originalMedia = remember(cardId) { HomeWidgetStore.getStr("cmedia", cardId) }
    //iptal/kapatma: kaydedilmemiş yeni dosyayı sil
    val dismiss = {
        if (mediaName.isNotBlank() && mediaName != originalMedia) {
            File(HomeWidgetStore.mediaDir(), mediaName).delete()
        }
        onDismiss()
    }
    val invalidUrl = action == WidgetAction.LINK && HomeWidgetStore.normalizeUrl(url) == null

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        busy = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val mime = context.contentResolver.getType(uri) ?: ""
                    val newKind = when {
                        mime.startsWith("video/") -> MediaKind.VIDEO
                        mime == "image/gif" -> MediaKind.GIF
                        mime.startsWith("image/") -> MediaKind.IMAGE
                        else -> return@runCatching null
                    }
                    val ext = when (newKind) {
                        MediaKind.VIDEO -> "mp4"
                        MediaKind.GIF -> "gif"
                        else -> "img"
                    }
                    val dir = HomeWidgetStore.mediaDir()
                    //önceki kaydı eski sürüm temizliğiyle uyumlu tut: yeni dosya adı her seferinde farklı
                    val out = File(dir, "$cardId-${System.currentTimeMillis()}.$ext")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        out.outputStream().use { input.copyTo(it) }
                    } ?: return@runCatching null
                    if (out.length() > MAX_MEDIA_BYTES) {
                        out.delete()
                        return@runCatching null
                    }
                    newKind to out.name
                }.getOrNull()
            }
            busy = false
            if (result == null) {
                Toast.makeText(context, context.getString(R.string.home_widget_custom_media_failed), Toast.LENGTH_SHORT).show()
            } else {
                //önceki (kaydedilmemiş) seçimi sil, kayıtlı olanı koru
                if (mediaName.isNotBlank() && mediaName != originalMedia) {
                    File(HomeWidgetStore.mediaDir(), mediaName).delete()
                }
                kind = result.first
                mediaName = result.second
            }
        }
    }

    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(stringResource(R.string.home_widget_custom_edit_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.home_widget_custom_title)) },
                    singleLine = true
                )
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(stringResource(R.string.home_widget_custom_text)) },
                    minLines = 2
                )
                Text(stringResource(R.string.home_widget_custom_size), style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("S", "M", "L").forEachIndexed { i, label ->
                        FilterChip(selected = size == i, onClick = { size = i }, label = { Text(label) })
                    }
                }
                Text(stringResource(R.string.home_widget_custom_color), style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        R.string.home_widget_color_default,
                        R.string.home_widget_color_primary,
                        R.string.home_widget_color_secondary,
                        R.string.home_widget_color_tertiary,
                        R.string.home_widget_color_error
                    ).forEachIndexed { i, res ->
                        FilterChip(selected = color == i, onClick = { color = i }, label = { Text(stringResource(res), maxLines = 1) })
                    }
                }
                Text(stringResource(R.string.home_widget_custom_media), style = MaterialTheme.typography.labelMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        enabled = !busy,
                        onClick = { picker.launch(arrayOf("image/*", "video/*")) }
                    ) { Text(stringResource(R.string.home_widget_custom_pick_media)) }
                    if (mediaName.isNotBlank()) {
                        TextButton(onClick = {
                            if (mediaName != originalMedia) File(HomeWidgetStore.mediaDir(), mediaName).delete()
                            mediaName = ""
                            kind = MediaKind.NONE
                        }) { Text(stringResource(R.string.home_widget_custom_remove_media)) }
                    }
                }
                Text(
                    text = stringResource(
                        when (kind) {
                            MediaKind.VIDEO -> R.string.home_widget_custom_kind_video
                            MediaKind.GIF -> R.string.home_widget_custom_kind_gif
                            MediaKind.IMAGE -> R.string.home_widget_custom_kind_image
                            else -> R.string.home_widget_custom_kind_none
                        }
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(stringResource(R.string.home_widget_custom_action), style = MaterialTheme.typography.labelMedium)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    listOf(
                        WidgetAction.NONE to R.string.home_widget_action_none,
                        WidgetAction.LINK to R.string.home_widget_action_link,
                        WidgetAction.PLAY to R.string.home_widget_action_play,
                        WidgetAction.ACCOUNT to R.string.home_widget_action_account,
                        WidgetAction.SETTINGS to R.string.home_widget_action_settings,
                        WidgetAction.DOWNLOAD to R.string.home_widget_action_download
                    ).forEach { (value, res) ->
                        FilterChip(selected = action == value, onClick = { action = value }, label = { Text(stringResource(res)) })
                    }
                }
                if (action == WidgetAction.LINK) {
                    OutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = url,
                        onValueChange = { url = it },
                        label = { Text(stringResource(R.string.home_widget_link_url_label)) },
                        isError = invalidUrl,
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy && !invalidUrl,
                onClick = {
                    HomeWidgetStore.putStr("ctitle", cardId, title.trim())
                    HomeWidgetStore.putStr("ctext", cardId, text.trim())
                    HomeWidgetStore.putInt("csize", cardId, size)
                    HomeWidgetStore.putInt("ccolor", cardId, color)
                    HomeWidgetStore.putInt("caction", cardId, action)
                    HomeWidgetStore.putStr("curl", cardId, HomeWidgetStore.normalizeUrl(url) ?: "")
                    HomeWidgetStore.putStr("cmedia", cardId, mediaName)
                    HomeWidgetStore.putInt("ckind", cardId, kind)
                    if (originalMedia.isNotBlank() && originalMedia != mediaName) {
                        File(HomeWidgetStore.mediaDir(), originalMedia).delete()
                    }
                    onDismiss()
                }
            ) { Text(stringResource(R.string.generic_save)) }
        },
        dismissButton = {
            TextButton(onClick = dismiss) { Text(stringResource(R.string.generic_cancel)) }
        }
    )
}
