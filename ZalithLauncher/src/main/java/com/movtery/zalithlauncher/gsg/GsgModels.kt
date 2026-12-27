/*
 * GSG Launcher
 * Zalith Launcher 2 tabanlı türev çalışmadır; GPL-3.0 lisansı geçerlidir.
 */

package com.movtery.zalithlauncher.gsg

/** Cam efekti modu. AUTO: cihaza göre Lite/Full seçilir. */
enum class GsgGlassMode { AUTO, LITE, FULL }

/** Kart/panel kenarlık stilleri. */
enum class GsgBorderStyle {
    MINIMAL, METALLIC_SILVER, RGB_CHROMA, GRADIENT, NEON, GOLD, FROST, NONE
}

/** Palet stilleri (materialkolor PaletteStyle ile birebir eşlenir). */
enum class GsgPalette {
    TONAL_SPOT, VIBRANT, EXPRESSIVE, NEUTRAL, MONOCHROME, FIDELITY, CONTENT, RAINBOW, FRUIT_SALAD
}

/** Koyu/açık tercih. */
enum class GsgBrightness { DARK, LIGHT, FOLLOW_USER }

/**
 * GSG teması. Renkler ARGB Long olarak tutulur (saf Kotlin, test edilebilir).
 * [seed] Material renk şemasını üretir; [accent]/[accent2] kenarlık ve parlama renkleridir.
 */
data class GsgTheme(
    val id: String,
    val nameTr: String,
    val nameEn: String,
    val seed: Long,
    val accent: Long,
    val accent2: Long,
    val palette: GsgPalette = GsgPalette.TONAL_SPOT,
    val brightness: GsgBrightness = GsgBrightness.FOLLOW_USER,
    val border: GsgBorderStyle = GsgBorderStyle.GRADIENT,
    val builtIn: Boolean = true,
    /** Bu temayla eşleşen paket arka plan kimliği (isteğe bağlı). */
    val wallpaperId: String? = null,
) {
    fun displayName(turkish: Boolean) = if (turkish) nameTr else nameEn
}
