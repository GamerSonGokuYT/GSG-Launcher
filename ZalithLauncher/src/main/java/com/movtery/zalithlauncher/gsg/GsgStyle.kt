package com.movtery.zalithlauncher.gsg

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import com.movtery.zalithlauncher.setting.LauncherSettings

/** Uygulama genelinde cam modu + kenarlık stili. */
@Immutable
class GsgStyle(
    val theme: GsgTheme,
    val glassMode: GsgGlassMode,
    val border: GsgBorderStyle,
    /** Yalnızca Full modda RGB/Chroma için dolu; draw aşamasında okunur (yeniden kompozisyon yok). */
    val chromaHue: State<Float>?,
) {
    companion object {
        val Default = GsgStyle(
            theme = GsgThemes.byId(GsgThemes.DEFAULT_ID),
            glassMode = GsgGlassMode.FULL,
            border = GsgBorderStyle.NONE,
            chromaHue = null,
        )
    }
}

val LocalGsgStyle = compositionLocalOf { GsgStyle.Default }

private fun styleByName(name: String): PaletteStyle? {
    val key = when (name) {
        "TONAL_SPOT" -> "TonalSpot"
        "VIBRANT" -> "Vibrant"
        "EXPRESSIVE" -> "Expressive"
        "NEUTRAL" -> "Neutral"
        "MONOCHROME" -> "Monochrome"
        "FIDELITY" -> "Fidelity"
        "CONTENT" -> "Content"
        "RAINBOW" -> "Rainbow"
        "FRUIT_SALAD" -> "FruitSalad"
        else -> "TonalSpot"
    }
    return PaletteStyle.entries.firstOrNull { it.name.equals(key, ignoreCase = true) }
}

/** Temadan Material 3 renk şeması üretir; böylece renkler tüm ekranlara uygulanır. */
fun GsgTheme.toColorScheme(dark: Boolean): ColorScheme =
    dynamicColorScheme(
        primary = Color(seed),
        isDark = dark,
        style = styleByName(palette.name) ?: PaletteStyle.TonalSpot,
    )

/** Tema koyu/açık tercihi yalnızca kullanıcı "sistemi takip et" modundaysa uygulanır. */
fun GsgTheme.resolveDark(requestedDark: Boolean, userFollowsSystem: Boolean): Boolean {
    if (!userFollowsSystem) return requestedDark
    return when (brightness) {
        GsgBrightness.DARK -> true
        GsgBrightness.LIGHT -> false
        GsgBrightness.FOLLOW_USER -> requestedDark
    }
}

fun readGsgDeviceProfile(context: Context): GsgDeviceProfile {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val info = ActivityManager.MemoryInfo()
    am.getMemoryInfo(info)
    return GsgDeviceProfile(
        totalRamMb = (info.totalMem / (1024L * 1024L)).toInt(),
        memoryClassMb = am.memoryClass,
        sdkInt = Build.VERSION.SDK_INT,
        isLowRamDevice = am.isLowRamDevice,
        cpuCores = Runtime.getRuntime().availableProcessors(),
    )
}

private fun isPowerSave(context: Context): Boolean = try {
    (context.getSystemService(Context.POWER_SERVICE) as PowerManager).isPowerSaveMode
} catch (_: Exception) {
    false
}

/** Seçili temayı (hazır + kullanıcı) çözer. */
@Composable
fun rememberGsgTheme(): GsgTheme {
    val id = LauncherSettings.gsgThemeId.state
    val raw = LauncherSettings.gsgUserThemes.state
    val accentOverride = LauncherSettings.gsgAccentOverride.state
    return remember(id, raw, accentOverride) {
        val base = GsgThemes.byId(id, GsgUserThemes.parse(raw))
        if (accentOverride == 0L) base
        else base.copy(seed = accentOverride, accent = accentOverride, accent2 = shiftHue(accentOverride, 40f))
    }
}

/** Tema + cam modu + kenarlık stilini tek yerde hesaplar. ZalithLauncherTheme içinde sağlanır. */
@Composable
fun rememberGsgStyle(): GsgStyle {
    val context = LocalContext.current
    val theme = rememberGsgTheme()
    val selectedMode = LauncherSettings.gsgGlassMode.state
    val storedAuto = LauncherSettings.gsgAutoGlassDecision.state
    val borderOverride = LauncherSettings.gsgBorderOverride.state

    val profile = remember { readGsgDeviceProfile(context) }
    val previous = remember(storedAuto) { GsgGlassMode.entries.firstOrNull { it.name == storedAuto } }
    val autoDecision = remember(profile, previous) { GsgGlassResolver.resolveAuto(profile, previous) }

    // Karar değiştiyse kalıcı olarak sakla (histerezis bir sonraki açılışta korunur).
    LaunchedEffect(autoDecision) {
        if (autoDecision.name != LauncherSettings.gsgAutoGlassDecision.getValue()) {
            LauncherSettings.gsgAutoGlassDecision.save(autoDecision.name)
        }
    }

    val powerSave = remember(selectedMode) { isPowerSave(context) }
    val effective = GsgGlassResolver.effective(selectedMode, autoDecision, powerSave)
    val border = GsgBorderStyle.entries.firstOrNull { it.name == borderOverride } ?: theme.border

    val hue: State<Float>? = if (border == GsgBorderStyle.RGB_CHROMA && effective == GsgGlassMode.FULL) {
        rememberInfiniteTransition(label = "gsgChroma").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(durationMillis = 8000, easing = LinearEasing), RepeatMode.Restart),
            label = "gsgChromaHue",
        )
    } else null

    return remember(theme, effective, border, hue) { GsgStyle(theme, effective, border, hue) }
}

@Composable
fun gsgEffectiveBlur(userBlur: Int): Int =
    GsgGlassResolver.effectiveBlur(userBlur, LocalGsgStyle.current.glassMode)

private fun c(argb: Long) = Color(argb)

/**
 * Tema uyumlu kenarlık. Kenarlık animasyonu yalnızca Full modda ve yalnızca çizim aşamasında çalışır.
 */
@Composable
fun Modifier.gsgBorder(shape: Shape, width: Dp = 1.dp): Modifier {
    val style = LocalGsgStyle.current
    if (style.border == GsgBorderStyle.NONE) return this
    val theme = style.theme
    return this.drawWithContent {
        drawContent()
        val w = width.toPx()
        val outline = shape.createOutline(size, layoutDirection, this)
        val end = Offset(size.width, size.height)
        val full = style.glassMode == GsgGlassMode.FULL
        when (style.border) {
            GsgBorderStyle.MINIMAL ->
                drawOutline(outline, SolidColor(c(theme.accent).copy(alpha = 0.28f)), style = Stroke(w * 0.75f))
            GsgBorderStyle.METALLIC_SILVER ->
                drawOutline(
                    outline,
                    Brush.linearGradient(
                        listOf(c(0xFFF7F9FB), c(0xFF9AA3AD), c(0xFFE9EDF1), c(0xFF6F7882), c(0xFFF7F9FB)),
                        start = Offset.Zero, end = end,
                    ),
                    style = Stroke(w),
                )
            GsgBorderStyle.GOLD ->
                drawOutline(
                    outline,
                    Brush.linearGradient(
                        listOf(c(0xFFFFE9A6), c(0xFFC99A22), c(0xFFFFF3C4), c(0xFF9C7410), c(0xFFFFE9A6)),
                        start = Offset.Zero, end = end,
                    ),
                    style = Stroke(w),
                )
            GsgBorderStyle.FROST ->
                drawOutline(
                    outline,
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.60f), Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.35f)),
                        start = Offset.Zero, end = end,
                    ),
                    style = Stroke(w),
                )
            GsgBorderStyle.NEON -> {
                if (full) {
                    drawOutline(outline, SolidColor(c(theme.accent).copy(alpha = 0.22f)), style = Stroke(w * 4f))
                }
                drawOutline(outline, SolidColor(c(theme.accent).copy(alpha = 0.95f)), style = Stroke(w))
            }
            GsgBorderStyle.RGB_CHROMA -> {
                val h = style.chromaHue?.value ?: 0f
                val colors = List(7) { i -> Color.hsv(((h + i * 60f) % 360f), 0.85f, 1f) }
                drawOutline(
                    outline,
                    Brush.sweepGradient(colors, center = Offset(size.width / 2f, size.height / 2f)),
                    style = Stroke(w * 1.2f),
                )
            }
            else ->
                drawOutline(
                    outline,
                    Brush.linearGradient(listOf(c(theme.accent), c(theme.accent2)), start = Offset.Zero, end = end),
                    style = Stroke(w),
                )
        }
    }
}

/** Rengin tonunu [degrees] derece kaydırır (ikincil vurgu için). */
private fun shiftHue(argb: Long, degrees: Float): Long {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(argb.toInt(), hsv)
    hsv[0] = (hsv[0] + degrees) % 360f
    return android.graphics.Color.HSVToColor(hsv).toLong() and 0xFFFFFFFFL
}
