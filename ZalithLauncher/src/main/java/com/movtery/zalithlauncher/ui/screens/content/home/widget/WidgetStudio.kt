package com.movtery.zalithlauncher.ui.screens.content.home.widget

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.movtery.cardgrid.state.CardGridState
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.gsg.GsgAlertDialog as AlertDialog
import com.movtery.zalithlauncher.gsg.gsgGlassContainer
import com.movtery.zalithlauncher.gsg.gsgGlassRim
import kotlinx.coroutines.launch
import java.util.UUID

/** Widget kategorileri (galeri filtreleri). */
private enum class WCat(val nameRes: Int, val ids: Set<String>) {
    ALL(R.string.gsg_g13_cat_all, emptySet()),
    LAUNCHER(
        R.string.gsg_g13_cat_launcher,
        setOf(
            "widget_play", "widget_account", "widget_sc_versions", "widget_sc_version_settings", "widget_sc_settings",
            "widget_sc_download", "widget_sc_recordings", "widget_sc_stats", "widget_quick_join",
            "widget_profile_switch", "widget_touch_toggle", "widget_launcher_version"
        )
    ),
    TIME(
        R.string.gsg_g13_cat_time,
        setOf(
            "widget_clock", "widget_analog_clock", "widget_date", "widget_calendar", "widget_stopwatch",
            "widget_countdown", "widget_day_progress", "widget_week_progress", "widget_year_progress", "widget_world_clock"
        )
    ),
    STATS(
        R.string.gsg_g13_cat_stats,
        setOf(
            "widget_playtime", "widget_play_today", "widget_play_total", "widget_play_month", "widget_last_played",
            "widget_most_played", "widget_mod_updates", "widget_server_list", "widget_version_count"
        )
    ),
    DEVICE(
        R.string.gsg_g13_cat_device,
        setOf(
            "widget_battery", "widget_ram", "widget_storage", "widget_device", "widget_screen", "widget_uptime",
            "widget_battery_temp", "widget_cpu", "widget_android_version"
        )
    ),
    TOOLS(R.string.gsg_g13_cat_tools, setOf("widget_note", "widget_link", "widget_checklist", "widget_counter", "widget_tip")),
    FUN(R.string.gsg_g13_cat_fun, setOf("widget_dice", "widget_coin", "widget_magic_ball")),
    CUSTOM(R.string.gsg_g13_cat_custom, setOf("widget_custom", "widget_media"))
}

/**
 * GSG: tam ekran "Widget stüdyosu" (Liquid Glass görünümlü).
 * Üç sekme: widget ekle (galeri + boyut/görünüm/animasyon ayarlı ekleme paneli), ekrandakileri düzenle
 * (büyüt/küçült/sil/görünüm), düzenler (hazır düzenler + dışa/içe aktarma).
 */
@Composable
fun WidgetStudio(state: CardGridState, onDismiss: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<HomeWidgetEntry?>(null) }
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary

    Dialog(
        onDismissRequest = { if (picked != null) picked = null else onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .background(
                    Brush.radialGradient(
                        colors = listOf(primary.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(150f, 200f),
                        radius = 900f
                    )
                )
                .background(
                    Brush.radialGradient(
                        colors = listOf(tertiary.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(900f, 1800f),
                        radius = 1000f
                    )
                )
                .systemBarsPadding()
        ) {
            Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = stringResource(R.string.gsg_g13_studio_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    GlassIconButton(R.drawable.ic_close, onClick = onDismiss)
                }
                StudioTabs(tab) { tab = it }
                Spacer(Modifier.height(10.dp))
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (tab) {
                        0 -> GalleryTab(state) { picked = it }
                        1 -> PlacedTab(state)
                        else -> LayoutsTab(state)
                    }
                }
            }

            AnimatedVisibility(
                visible = picked != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                picked?.let { entry ->
                    WidgetConfigurator(
                        entry = entry,
                        state = state,
                        onClose = { picked = null }
                    )
                }
            }
        }
    }
}

// ------------------------------------------------------------------ ortak parçalar

@Composable
private fun GlassIconButton(iconRes: Int, onClick: () -> Unit) {
    val shape = CircleShape
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(shape)
            .background(gsgGlassContainer(MaterialTheme.colorScheme.surfaceContainerHigh))
            .gsgGlassRim(shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun GlassPanel(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(24.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(gsgGlassContainer(MaterialTheme.colorScheme.surfaceContainer))
            .gsgGlassRim(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) { content() }
}

@Composable
private fun StudioTabs(selected: Int, onSelect: (Int) -> Unit) {
    val names = listOf(R.string.gsg_g13_tab_add, R.string.gsg_g13_tab_placed, R.string.gsg_g13_tab_layouts)
    val shape = CircleShape
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(gsgGlassContainer(MaterialTheme.colorScheme.surfaceContainerHigh))
            .gsgGlassRim(shape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        names.forEachIndexed { i, res ->
            val on = i == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (on) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable { onSelect(i) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(res),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

// ------------------------------------------------------------------ sekme 1: galeri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GalleryTab(state: CardGridState, onPick: (HomeWidgetEntry) -> Unit) {
    var query by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf(WCat.ALL) }
    val q = query.trim().lowercase()
    val context = LocalContext.current
    val shown = HomeWidgets.entries.filter { e ->
        (cat == WCat.ALL || e.type.typeId in cat.ids) &&
            (q.isEmpty() || context.getString(e.nameRes).lowercase().contains(q))
    }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            shape = CircleShape,
            placeholder = { Text(stringResource(R.string.gsg_g13_search_hint)) },
            leadingIcon = {
                Icon(painter = painterResource(R.drawable.ic_search), contentDescription = null, modifier = Modifier.size(20.dp))
            }
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(WCat.entries.toList()) { c ->
                FilterChip(
                    selected = cat == c,
                    onClick = { cat = c },
                    label = { Text(stringResource(c.nameRes)) }
                )
            }
        }
        LazyVerticalGrid(
            modifier = Modifier.fillMaxSize(),
            columns = GridCells.Adaptive(150.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(shown, key = { it.type.typeId }) { entry ->
                val count = state.cards.count { it.type.typeId == entry.type.typeId }
                GlassPanel(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 118.dp),
                    onClick = { onPick(entry) }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                painter = painterResource(entry.iconRes),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = stringResource(entry.nameRes),
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            modifier = Modifier.alpha(0.7f),
                            text = if (count > 0) stringResource(R.string.gsg_g13_on_screen, count)
                            else "${entry.type.defaultSpan.x} × ${entry.type.defaultSpan.y}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ ekleme paneli (boyut + görünüm + animasyon)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WidgetConfigurator(entry: HomeWidgetEntry, state: CardGridState, onClose: () -> Unit) {
    val context = LocalContext.current
    val lim = remember(entry) { entry.type.limits.clampedFor(state.geometry.columns) }
    val def = entry.type.defaultSpan
    var w by remember(entry) { mutableIntStateOf(def.x.coerceIn(lim.minWidth, lim.maxWidth)) }
    var h by remember(entry) { mutableIntStateOf(def.y.coerceIn(lim.minHeight, lim.maxHeight)) }
    var opacity by remember(entry) { mutableIntStateOf(100) }
    var corner by remember(entry) { mutableIntStateOf(-1) }
    var anim by remember(entry) { mutableIntStateOf(WidgetAnims.NONE) }
    val shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.88f)
            .clip(shape)
            .background(gsgGlassContainer(MaterialTheme.colorScheme.surfaceContainerHigh))
            .gsgGlassRim(shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(
                modifier = Modifier.size(26.dp),
                painter = painterResource(entry.iconRes),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(entry.nameRes),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            GlassIconButton(R.drawable.ic_close, onClose)
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ---- canlı önizleme: boyut oranı + köşe + şeffaflık + animasyon
            Box(Modifier.fillMaxWidth().height(170.dp), contentAlignment = Alignment.Center) {
                val ratio = (w.toFloat() / h.toFloat()).coerceIn(0.4f, 3f)
                val previewShape = RoundedCornerShape((if (corner < 0) 28 else corner).dp)
                WidgetAnimMode(anim) {
                  Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .heightIn(max = 160.dp)
                            .widthIn(max = 280.dp)
                            .aspectRatio(ratio)
                            .alpha(0.35f + 0.65f * opacity / 100f)
                            .clip(previewShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .gsgGlassRim(previewShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                modifier = Modifier.size(30.dp),
                                painter = painterResource(entry.iconRes),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "$w × $h",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                  }
                }
            }

            // ---- boyut
            Text(stringResource(R.string.gsg_g13_size_title), style = MaterialTheme.typography.titleSmall)
            Stepper(stringResource(R.string.gsg_g13_width), w, lim.minWidth, lim.maxWidth) { w = it }
            Stepper(stringResource(R.string.gsg_g13_height), h, lim.minHeight, lim.maxHeight) { h = it }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = false,
                    onClick = { w = lim.minWidth; h = lim.minHeight },
                    label = { Text(stringResource(R.string.gsg_g13_size_small)) }
                )
                FilterChip(
                    selected = false,
                    onClick = {
                        w = def.x.coerceIn(lim.minWidth, lim.maxWidth)
                        h = def.y.coerceIn(lim.minHeight, lim.maxHeight)
                    },
                    label = { Text(stringResource(R.string.gsg_g13_size_medium)) }
                )
                FilterChip(
                    selected = false,
                    onClick = {
                        w = (def.x * 3 / 2).coerceIn(lim.minWidth, lim.maxWidth)
                        h = (def.y * 3 / 2).coerceIn(lim.minHeight, lim.maxHeight)
                    },
                    label = { Text(stringResource(R.string.gsg_g13_size_large)) }
                )
            }

            // ---- görünüm
            Text(stringResource(R.string.gsg_g10_opacity, opacity), style = MaterialTheme.typography.labelLarge)
            Slider(
                modifier = Modifier.fillMaxWidth(),
                value = opacity.toFloat(),
                onValueChange = { opacity = it.toInt() },
                valueRange = 0f..100f
            )
            Text(
                if (corner < 0) stringResource(R.string.gsg_g10_corner_default) else stringResource(R.string.gsg_g10_corner, corner),
                style = MaterialTheme.typography.labelLarge
            )
            Slider(
                modifier = Modifier.fillMaxWidth(),
                value = (if (corner < 0) 28 else corner).toFloat(),
                onValueChange = { corner = it.toInt() },
                valueRange = 0f..40f
            )
            Text(stringResource(R.string.gsg_g10_anim), style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WidgetAnims.names.forEachIndexed { i, res ->
                    FilterChip(
                        selected = anim == i,
                        onClick = { anim = i },
                        label = { Text(stringResource(res)) }
                    )
                }
            }
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val id = UUID.randomUUID().toString()
                if (opacity != 100) HomeWidgetStore.putInt("opacity", id, opacity)
                if (corner >= 0) HomeWidgetStore.putInt("corner", id, corner)
                if (anim != WidgetAnims.NONE) HomeWidgetStore.putInt("anim", id, anim)
                state.addCard(entry.type, id, IntOffset(w, h))
                Toast.makeText(context, context.getString(R.string.gsg_g13_added), Toast.LENGTH_SHORT).show()
                onClose()
            }
        ) { Text(stringResource(R.string.gsg_g13_add_button)) }
    }
}

/** − değer + denetimi. */
@Composable
private fun Stepper(label: String, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(modifier = Modifier.weight(1f), text = label, style = MaterialTheme.typography.bodyMedium)
        FilledTonalButton(
            onClick = { onChange((value - 1).coerceAtLeast(min)) },
            enabled = value > min,
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) { Text("−") }
        Text(
            modifier = Modifier.widthIn(min = 34.dp),
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        FilledTonalButton(
            onClick = { onChange((value + 1).coerceAtMost(max)) },
            enabled = value < max,
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) { Text("+") }
    }
}

// ------------------------------------------------------------------ sekme 2: ekrandakiler

@Composable
private fun PlacedTab(state: CardGridState) {
    val widgets = state.cards.filter { HomeWidgets.isEditable(it.type.typeId) }
    var editing by remember { mutableStateOf<Pair<String, String>?>(null) }
    if (widgets.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.gsg_g13_placed_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(widgets, key = { it.id }) { card ->
                val entry = HomeWidgets.entries.firstOrNull { it.type.typeId == card.type.typeId }
                GlassPanel(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (entry != null) {
                                Icon(
                                    modifier = Modifier.size(24.dp),
                                    painter = painterResource(entry.iconRes),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = entry?.let { stringResource(it.nameRes) } ?: card.type.typeId,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    modifier = Modifier.alpha(0.7f),
                                    text = "${card.layout.width} × ${card.layout.height}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            IconButton(onClick = { state.removeCard(card.id) }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_delete_filled),
                                    contentDescription = stringResource(R.string.generic_delete),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            SizeButton("↔ −") { state.resizeCard(card.id, -1, 0) }
                            SizeButton("↔ +") { state.resizeCard(card.id, 1, 0) }
                            SizeButton("↕ −") { state.resizeCard(card.id, 0, -1) }
                            SizeButton("↕ +") { state.resizeCard(card.id, 0, 1) }
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { editing = card.type.typeId to card.id }) {
                                Text(stringResource(R.string.gsg_g13_placed_look))
                            }
                        }
                    }
                }
            }
        }
    }
    editing?.let { (typeId, cardId) ->
        WidgetEditHost(typeId = typeId, cardId = cardId, onDismiss = { editing = null })
    }
}

@Composable
private fun SizeButton(label: String, onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

// ------------------------------------------------------------------ sekme 3: düzenler

private sealed interface PendingLayout {
    data class Preset(val preset: WidgetPreset) : PendingLayout
    data class Imported(val layout: ParsedLayout) : PendingLayout
    data object Clear : PendingLayout
}

@Composable
private fun LayoutsTab(state: CardGridState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf<PendingLayout?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            val (json, n) = WidgetLayouts.toJson(state)
            val ok = WidgetLayouts.writeTo(context, uri, json)
            Toast.makeText(
                context,
                if (ok) context.getString(R.string.gsg_g13_export_done, n) else context.getString(R.string.gsg_g13_transfer_failed),
                Toast.LENGTH_LONG
            ).show()
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val parsed = WidgetLayouts.readFrom(context, uri)
            if (parsed == null) {
                Toast.makeText(context, context.getString(R.string.gsg_g13_transfer_failed), Toast.LENGTH_LONG).show()
            } else pending = PendingLayout.Imported(parsed)
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.gsg_g13_presets_title),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        WidgetLayouts.presets.forEach { preset ->
            GlassPanel(Modifier.fillMaxWidth(), onClick = { pending = PendingLayout.Preset(preset) }) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        painter = painterResource(R.drawable.ic_dashboard_filled),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(preset.nameRes), style = MaterialTheme.typography.titleSmall)
                        Text(
                            modifier = Modifier.alpha(0.7f),
                            text = stringResource(R.string.gsg_g13_preset_count, preset.items.size),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Text(stringResource(R.string.gsg_g13_preset_apply), color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Text(
            modifier = Modifier.padding(top = 6.dp),
            text = stringResource(R.string.gsg_g13_transfer_title),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        GlassPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { exportLauncher.launch("gsg-widget-layout.json") }
                ) { Text(stringResource(R.string.gsg_g13_export_file)) }
                FilledTonalButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val (json, _) = WidgetLayouts.toJson(state)
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, json)
                        }
                        runCatching { context.startActivity(Intent.createChooser(send, null)) }
                    }
                ) { Text(stringResource(R.string.gsg_g13_export_share)) }
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
                ) { Text(stringResource(R.string.gsg_g13_import_file)) }
                TextButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { pending = PendingLayout.Clear }
                ) { Text(stringResource(R.string.gsg_g13_clear_all), color = MaterialTheme.colorScheme.error) }
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    pending?.let { p ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.gsg_g13_confirm_title)) },
            text = { Text(stringResource(R.string.gsg_g13_confirm_msg)) },
            confirmButton = {
                TextButton(onClick = {
                    when (p) {
                        is PendingLayout.Preset -> WidgetLayouts.applyPreset(state, p.preset)
                        is PendingLayout.Imported -> {
                            val n = WidgetLayouts.applyParsed(state, p.layout)
                            Toast.makeText(context, context.getString(R.string.gsg_g13_import_done, n), Toast.LENGTH_LONG).show()
                        }
                        PendingLayout.Clear -> WidgetLayouts.clearWidgets(state)
                    }
                    pending = null
                }) { Text(stringResource(R.string.generic_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) { Text(stringResource(R.string.generic_cancel)) }
            }
        )
    }
}
