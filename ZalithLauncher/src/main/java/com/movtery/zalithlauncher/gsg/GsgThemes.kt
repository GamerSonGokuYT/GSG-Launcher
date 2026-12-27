package com.movtery.zalithlauncher.gsg

/** Uygulamayla gelen hazır temalar (26 adet). */
object GsgThemes {
    const val DEFAULT_ID = "blue_event_horizon"

    private fun t(
        id: String, tr: String, en: String, seed: Long, a1: Long, a2: Long,
        palette: GsgPalette = GsgPalette.TONAL_SPOT,
        brightness: GsgBrightness = GsgBrightness.FOLLOW_USER,
        border: GsgBorderStyle = GsgBorderStyle.GRADIENT,
        wallpaper: String? = null,
    ) = GsgTheme(id, tr, en, seed, a1, a2, palette, brightness, border, true, wallpaper)

    val builtIn: List<GsgTheme> = listOf(
        // --- Arka plan videolarıyla eşleşenler ---
        t("blue_event_horizon", "Mavi Olay Ufku", "Blue Event Horizon", 0xFF1E6BFF, 0xFF4FA3FF, 0xFF7B5CFF,
            GsgPalette.VIBRANT, GsgBrightness.DARK, GsgBorderStyle.NEON, "blue_event_horizon"),
        t("white_singularity", "Beyaz Tekillik", "White Singularity", 0xFF8A94A6, 0xFFFFFFFF, 0xFFBFC8D8,
            GsgPalette.NEUTRAL, GsgBrightness.LIGHT, GsgBorderStyle.METALLIC_SILVER, "white_singularity"),
        t("crimson_ronin", "Kızıl Ronin", "Crimson Ronin", 0xFFD1202F, 0xFFFF4D5E, 0xFFFF9A3C,
            GsgPalette.EXPRESSIVE, GsgBrightness.DARK, GsgBorderStyle.GRADIENT, "crimson_ronin"),
        t("monochrome_nebula", "Monokrom Bulutsu", "Monochrome Nebula", 0xFF6B6B73, 0xFFE6E6EE, 0xFF9A9AA8,
            GsgPalette.MONOCHROME, GsgBrightness.DARK, GsgBorderStyle.MINIMAL, "monochrome_nebula"),
        // --- Genel temalar ---
        t("aurora_green", "Kutup Işığı", "Aurora Green", 0xFF19C37D, 0xFF5CFFB0, 0xFF3AA6FF, GsgPalette.VIBRANT, GsgBrightness.DARK, GsgBorderStyle.NEON),
        t("sunset_orange", "Gün Batımı", "Sunset Orange", 0xFFFF6B2C, 0xFFFFA24D, 0xFFFF4D7A, GsgPalette.EXPRESSIVE, GsgBrightness.FOLLOW_USER, GsgBorderStyle.GRADIENT),
        t("violet_dream", "Mor Rüya", "Violet Dream", 0xFF7B3FE4, 0xFFB388FF, 0xFFFF7AD9, GsgPalette.VIBRANT, GsgBrightness.DARK, GsgBorderStyle.GRADIENT),
        t("ocean_deep", "Derin Okyanus", "Ocean Deep", 0xFF0A6C94, 0xFF35C2E8, 0xFF2D6BFF, GsgPalette.TONAL_SPOT, GsgBrightness.DARK, GsgBorderStyle.FROST),
        t("emerald_forest", "Zümrüt Orman", "Emerald Forest", 0xFF1F7A4D, 0xFF4CD08A, 0xFFB6E36B, GsgPalette.CONTENT, GsgBrightness.FOLLOW_USER, GsgBorderStyle.MINIMAL),
        t("sakura_pink", "Sakura", "Sakura Pink", 0xFFE0568F, 0xFFFF9EC4, 0xFFFFD1E3, GsgPalette.TONAL_SPOT, GsgBrightness.LIGHT, GsgBorderStyle.GRADIENT),
        t("gold_rush", "Altın Hücum", "Gold Rush", 0xFFC79A1B, 0xFFFFD257, 0xFFFFF0B0, GsgPalette.FIDELITY, GsgBrightness.DARK, GsgBorderStyle.GOLD),
        t("cyber_neon", "Siber Neon", "Cyber Neon", 0xFF00E5FF, 0xFF00E5FF, 0xFFFF2BD6, GsgPalette.VIBRANT, GsgBrightness.DARK, GsgBorderStyle.NEON),
        t("rgb_chroma", "RGB Chroma", "RGB Chroma", 0xFF5B5BFF, 0xFFFF3B3B, 0xFF3BFF6A, GsgPalette.RAINBOW, GsgBrightness.DARK, GsgBorderStyle.RGB_CHROMA),
        t("midnight_ink", "Gece Mürekkebi", "Midnight Ink", 0xFF2A3A6B, 0xFF6C8CFF, 0xFF9AA9D9, GsgPalette.TONAL_SPOT, GsgBrightness.DARK, GsgBorderStyle.MINIMAL),
        t("amoled_black", "AMOLED Siyah", "AMOLED Black", 0xFF303030, 0xFFBDBDBD, 0xFF757575, GsgPalette.MONOCHROME, GsgBrightness.DARK, GsgBorderStyle.METALLIC_SILVER),
        t("arctic_frost", "Kutup Buzu", "Arctic Frost", 0xFF4FB3D9, 0xFFBDEBFF, 0xFFFFFFFF, GsgPalette.TONAL_SPOT, GsgBrightness.LIGHT, GsgBorderStyle.FROST),
        t("lava_core", "Lav Çekirdeği", "Lava Core", 0xFFE2430B, 0xFFFF7A1A, 0xFFFFC21A, GsgPalette.EXPRESSIVE, GsgBrightness.DARK, GsgBorderStyle.NEON),
        t("royal_purple", "Kraliyet Moru", "Royal Purple", 0xFF5A2FA0, 0xFFB69CFF, 0xFFFFD257, GsgPalette.FIDELITY, GsgBrightness.DARK, GsgBorderStyle.GOLD),
        t("mint_breeze", "Nane Esintisi", "Mint Breeze", 0xFF2DB5A0, 0xFF8FF2DF, 0xFFD8FFF6, GsgPalette.TONAL_SPOT, GsgBrightness.LIGHT, GsgBorderStyle.FROST),
        t("desert_dune", "Çöl Kumulu", "Desert Dune", 0xFFB8803F, 0xFFE8B873, 0xFFFFE3B3, GsgPalette.CONTENT, GsgBrightness.FOLLOW_USER, GsgBorderStyle.MINIMAL),
        t("steel_titan", "Çelik Titan", "Steel Titan", 0xFF5C7080, 0xFFB5C7D6, 0xFFE3ECF3, GsgPalette.NEUTRAL, GsgBrightness.DARK, GsgBorderStyle.METALLIC_SILVER),
        t("candy_pop", "Şeker Pop", "Candy Pop", 0xFFFF5CAA, 0xFF5CE1FF, 0xFFFFE45C, GsgPalette.FRUIT_SALAD, GsgBrightness.LIGHT, GsgBorderStyle.GRADIENT),
        t("toxic_lime", "Zehirli Limon", "Toxic Lime", 0xFF7FD000, 0xFFC8FF3D, 0xFF3DFFB0, GsgPalette.VIBRANT, GsgBrightness.DARK, GsgBorderStyle.NEON),
        t("rose_gold", "Roz Altın", "Rose Gold", 0xFFC9807A, 0xFFF2B8AE, 0xFFFFE0D6, GsgPalette.FIDELITY, GsgBrightness.FOLLOW_USER, GsgBorderStyle.GOLD),
        t("paper_light", "Kâğıt Aydınlık", "Paper Light", 0xFF3D5AFE, 0xFF8C9EFF, 0xFFC5CAE9, GsgPalette.TONAL_SPOT, GsgBrightness.LIGHT, GsgBorderStyle.MINIMAL),
        t("graphite_pro", "Grafit Pro", "Graphite Pro", 0xFF455A64, 0xFF90A4AE, 0xFFCFD8DC, GsgPalette.NEUTRAL, GsgBrightness.FOLLOW_USER, GsgBorderStyle.METALLIC_SILVER),
    )

    fun byId(id: String?, extra: List<GsgTheme> = emptyList()): GsgTheme =
        (builtIn + extra).firstOrNull { it.id == id } ?: builtIn.first { it.id == DEFAULT_ID }
}
