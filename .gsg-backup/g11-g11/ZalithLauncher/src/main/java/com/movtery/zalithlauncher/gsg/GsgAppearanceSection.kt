package com.movtery.zalithlauncher.gsg

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.components.SimpleAlertDialog
import com.movtery.zalithlauncher.ui.components.TitleAndSummary
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.ListSettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SwitchSettingsCard
import com.movtery.zalithlauncher.ui.theme.ColorThemeType
import com.movtery.zalithlauncher.viewmodel.BackgroundViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Paketli arka plan videoları: asset dosyası + eşleşen tema. */
private data class GsgWallpaper(val assetPath: String, val themeId: String, val nameRes: Int)

private val gsgWallpapers = listOf(
    GsgWallpaper("gsg_wallpapers/blue_event_horizon.mp4", "blue_event_horizon", R.string.gsg_wallpaper_blue_event_horizon),
    GsgWallpaper("gsg_wallpapers/white_singularity.mp4", "white_singularity", R.string.gsg_wallpaper_white_singularity),
    GsgWallpaper("gsg_wallpapers/crimson_ronin.mp4", "crimson_ronin", R.string.gsg_wallpaper_crimson_ronin),
    GsgWallpaper("gsg_wallpapers/monochrome_nebula.mp4", "monochrome_nebula", R.string.gsg_wallpaper_monochrome_nebula),
)

private fun borderNameRes(style: GsgBorderStyle): Int = when (style) {
    GsgBorderStyle.MINIMAL -> R.string.gsg_border_minimal
    GsgBorderStyle.METALLIC_SILVER -> R.string.gsg_border_metallic_silver
    GsgBorderStyle.RGB_CHROMA -> R.string.gsg_border_rgb_chroma
    GsgBorderStyle.GRADIENT -> R.string.gsg_border_gradient
    GsgBorderStyle.NEON -> R.string.gsg_border_neon
    GsgBorderStyle.GOLD -> R.string.gsg_border_gold
    GsgBorderStyle.FROST -> R.string.gsg_border_frost
    GsgBorderStyle.NONE -> R.string.gsg_border_none
}

private fun glassNameRes(mode: GsgGlassMode): Int = when (mode) {
    GsgGlassMode.AUTO -> R.string.gsg_glass_auto
    GsgGlassMode.LITE -> R.string.gsg_glass_lite
    GsgGlassMode.FULL -> R.string.gsg_glass_full
}

private fun themeNameRes(id: String): Int? = when (id) {
    "blue_event_horizon" -> R.string.gsg_wallpaper_blue_event_horizon
    "white_singularity" -> R.string.gsg_wallpaper_white_singularity
    "crimson_ronin" -> R.string.gsg_wallpaper_crimson_ronin
    "monochrome_nebula" -> R.string.gsg_wallpaper_monochrome_nebula
    "aurora_green" -> R.string.gsg_theme_name_aurora_green
    "sunset_orange" -> R.string.gsg_theme_name_sunset_orange
    "violet_dream" -> R.string.gsg_theme_name_violet_dream
    "ocean_deep" -> R.string.gsg_theme_name_ocean_deep
    "emerald_forest" -> R.string.gsg_theme_name_emerald_forest
    "sakura_pink" -> R.string.gsg_theme_name_sakura_pink
    "gold_rush" -> R.string.gsg_theme_name_gold_rush
    "cyber_neon" -> R.string.gsg_theme_name_cyber_neon
    "rgb_chroma" -> R.string.gsg_theme_name_rgb_chroma
    "midnight_ink" -> R.string.gsg_theme_name_midnight_ink
    "amoled_black" -> R.string.gsg_theme_name_amoled_black
    "arctic_frost" -> R.string.gsg_theme_name_arctic_frost
    "lava_core" -> R.string.gsg_theme_name_lava_core
    "royal_purple" -> R.string.gsg_theme_name_royal_purple
    "mint_breeze" -> R.string.gsg_theme_name_mint_breeze
    "desert_dune" -> R.string.gsg_theme_name_desert_dune
    "steel_titan" -> R.string.gsg_theme_name_steel_titan
    "candy_pop" -> R.string.gsg_theme_name_candy_pop
    "toxic_lime" -> R.string.gsg_theme_name_toxic_lime
    "rose_gold" -> R.string.gsg_theme_name_rose_gold
    "paper_light" -> R.string.gsg_theme_name_paper_light
    "graphite_pro" -> R.string.gsg_theme_name_graphite_pro
    else -> null
}

private const val MAX_IMPORT_BYTES = 1_000_000

/**
 * GSG görünüm ayarları: tema, Liquid Glass modu, kenarlık, paketli arka planlar, tema yönetimi.
 * SettingsCardColumn içinde çağrılır.
 */
@Composable
fun ColumnScope.GsgAppearanceCards(
    backgroundViewModel: BackgroundViewModel?,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val turkish = LocalConfiguration.current.locales.get(0)?.language == "tr"

    val userRaw = LauncherSettings.gsgUserThemes.state
    val userThemes = remember(userRaw) { GsgUserThemes.parse(userRaw) }
    val allThemes = remember(userThemes) { GsgThemes.builtIn + userThemes }
    val currentId = LauncherSettings.gsgThemeId.state

    var showCreate by remember { mutableStateOf(false) }

    // --- Tema seçimi ---
    ListSettingsCard(
        modifier = Modifier.fillMaxWidth(),
        position = CardPosition.Top,
        unit = LauncherSettings.gsgThemeId,
        items = allThemes,
        title = stringResource(R.string.gsg_theme_title),
        summary = stringResource(R.string.gsg_theme_summary),
        getItemText = { theme ->
            val res = if (theme.builtIn) themeNameRes(theme.id) else null
            if (res != null) stringResource(res) else theme.displayName(turkish)
        },
        getItemId = { it.id },
        getItemSummary = { theme ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(theme.seed, theme.accent, theme.accent2).forEach { argb ->
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(argb))
                    )
                }
            }
        },
        onValueChange = {
            // Bir GSG teması seçildiğinde renk teması GSG'ye geçer
            LauncherSettings.launcherColorTheme.save(ColorThemeType.GSG)
        }
    )

    // --- Liquid Glass modu ---
    ListSettingsCard(
        modifier = Modifier.fillMaxWidth(),
        position = CardPosition.Middle,
        unit = LauncherSettings.gsgGlassMode,
        items = GsgGlassMode.entries,
        title = stringResource(R.string.gsg_glass_title),
        summary = stringResource(R.string.gsg_glass_summary),
        getItemText = { stringResource(glassNameRes(it)) }
    )

    // --- Canlı cam (animasyonlu arka planda kare başına cam) ---
    SwitchSettingsCard(
        modifier = Modifier.fillMaxWidth(),
        position = CardPosition.Middle,
        unit = LauncherSettings.gsgLiveGlass,
        title = stringResource(R.string.gsg_live_glass_title),
        summary = stringResource(R.string.gsg_live_glass_summary)
    )

    // --- Kenarlık ---
    val followTheme = stringResource(R.string.gsg_border_follow_theme)
    ListSettingsCard(
        modifier = Modifier.fillMaxWidth(),
        position = CardPosition.Middle,
        unit = LauncherSettings.gsgBorderOverride,
        items = listOf("") + GsgBorderStyle.entries.map { it.name },
        title = stringResource(R.string.gsg_border_title),
        summary = stringResource(R.string.gsg_border_summary),
        getItemText = { name ->
            val style = GsgBorderStyle.entries.firstOrNull { it.name == name }
            if (style == null) followTheme else stringResource(borderNameRes(style))
        },
        getItemId = { it }
    )

    // --- Paketli arka planlar ---
    SettingsCard(
        modifier = Modifier.fillMaxWidth(),
        position = CardPosition.Middle
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TitleAndSummary(
                title = stringResource(R.string.gsg_wallpapers_title),
                summary = stringResource(R.string.gsg_wallpapers_summary)
            )
            val failedText = stringResource(R.string.gsg_toast_wallpaper_failed)
            gsgWallpapers.forEach { wp ->
                FilledTonalButton(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = backgroundViewModel != null,
                    onClick = {
                        val vm = backgroundViewModel ?: return@FilledTonalButton
                        scope.launch {
                            val ok = runCatching { vm.importAsset(context, wp.assetPath) }.isSuccess
                            if (ok) {
                                LauncherSettings.gsgThemeId.save(wp.themeId)
                                LauncherSettings.launcherColorTheme.save(ColorThemeType.GSG)
                            } else {
                                Toast.makeText(context, failedText, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                ) {
                    Text(stringResource(wp.nameRes))
                }
            }
        }
    }

    // --- Tema yönetimi: oluştur / içe aktar / dışa aktar / sil / sıfırla ---
    val importedFmt = stringResource(R.string.gsg_toast_imported)
    val importFailed = stringResource(R.string.gsg_toast_import_failed)
    val exportedText = stringResource(R.string.gsg_toast_exported)

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            val bytes = input.readBytes()
                            if (bytes.size > MAX_IMPORT_BYTES) null else String(bytes, Charsets.UTF_8)
                        }
                    }.getOrNull()
                }
                val count = if (text != null) GsgUserThemes.importText(text) else 0
                val msg = if (count > 0) importedFmt.format(count) else importFailed
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
        }
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(GsgUserThemes.exportText().toByteArray(Charsets.UTF_8))
                        } != null
                    }.getOrDefault(false)
                }
                Toast.makeText(context, if (ok) exportedText else importFailed, Toast.LENGTH_LONG).show()
            }
        }
    }

    SettingsCard(
        modifier = Modifier.fillMaxWidth(),
        position = CardPosition.Middle
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TitleAndSummary(
                title = stringResource(R.string.gsg_manage_title),
                summary = stringResource(R.string.gsg_manage_summary)
            )
            FilledTonalButton(modifier = Modifier.fillMaxWidth(), onClick = { showCreate = true }) {
                Text(stringResource(R.string.gsg_theme_create))
            }
            FilledTonalButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
            ) {
                Text(stringResource(R.string.gsg_theme_import))
            }
            FilledTonalButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { exportLauncher.launch("gsg_themes.json") }
            ) {
                Text(stringResource(R.string.gsg_theme_export))
            }
            val deletable = userThemes.any { it.id == currentId }
            FilledTonalButton(
                modifier = Modifier.fillMaxWidth(),
                enabled = deletable,
                onClick = { GsgUserThemes.delete(currentId) }
            ) {
                Text(stringResource(R.string.gsg_theme_delete))
            }
            FilledTonalButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { GsgUserThemes.resetToDefault() }
            ) {
                Text(stringResource(R.string.gsg_theme_reset))
            }
        }
    }

    if (showCreate) {
        CreateThemeDialog(
            onDismiss = { showCreate = false },
            onCreated = { theme ->
                val saved = GsgUserThemes.add(theme)
                LauncherSettings.gsgThemeId.save(saved.id)
                LauncherSettings.launcherColorTheme.save(ColorThemeType.GSG)
                showCreate = false
            }
        )
    }
}

@Composable
private fun CreateThemeDialog(
    onDismiss: () -> Unit,
    onCreated: (GsgTheme) -> Unit,
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var seed by remember { mutableStateOf("#1E6BFF") }
    var accent by remember { mutableStateOf("#4FA3FF") }
    var accent2 by remember { mutableStateOf("#7B5CFF") }
    val invalidText = stringResource(R.string.gsg_toast_invalid_color)

    SimpleAlertDialog(
        title = stringResource(R.string.gsg_theme_create),
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text(stringResource(R.string.gsg_field_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = seed,
                    onValueChange = { seed = it.take(9) },
                    label = { Text(stringResource(R.string.gsg_field_seed)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = accent,
                    onValueChange = { accent = it.take(9) },
                    label = { Text(stringResource(R.string.gsg_field_accent)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = accent2,
                    onValueChange = { accent2 = it.take(9) },
                    label = { Text(stringResource(R.string.gsg_field_accent2)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        onConfirm = {
            val s = GsgThemeJson.parseColor(seed)
            val a = GsgThemeJson.parseColor(accent)
            val b = GsgThemeJson.parseColor(accent2)
            val title = name.trim()
            if (s == null || a == null || b == null || title.isEmpty()) {
                Toast.makeText(context, invalidText, Toast.LENGTH_LONG).show()
            } else {
                val id = GsgThemeJson.sanitizeId(title).ifEmpty { "user_theme" }
                onCreated(
                    GsgTheme(
                        id = id,
                        nameTr = title,
                        nameEn = title,
                        seed = s,
                        accent = a,
                        accent2 = b,
                        palette = GsgPalette.TONAL_SPOT,
                        brightness = GsgBrightness.FOLLOW_USER,
                        border = GsgBorderStyle.GRADIENT,
                        builtIn = false,
                    )
                )
            }
        },
        onCancel = onDismiss,
        onDismissRequest = onDismiss
    )
}
