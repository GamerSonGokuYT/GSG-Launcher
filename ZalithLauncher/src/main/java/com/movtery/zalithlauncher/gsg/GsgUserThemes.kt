package com.movtery.zalithlauncher.gsg

import com.movtery.zalithlauncher.setting.LauncherSettings

/** Kullanıcı temalarının kalıcı saklanması (ayar anahtarında JSON). */
object GsgUserThemes {
    fun parse(raw: String): List<GsgTheme> =
        if (raw.isBlank()) emptyList() else GsgThemeJson.parseAll(raw).map { it.copy(builtIn = false) }

    fun current(): List<GsgTheme> = parse(LauncherSettings.gsgUserThemes.getValue())

    fun all(): List<GsgTheme> = GsgThemes.builtIn + current()

    /** Aynı kimlik hazır temayla çakışırsa "_user" eki alır. */
    fun add(theme: GsgTheme): GsgTheme {
        val builtInIds = GsgThemes.builtIn.map { it.id }.toSet()
        var id = theme.id
        if (id in builtInIds) id += "_user"
        val fixed = theme.copy(id = id, builtIn = false)
        val list = current().filterNot { it.id == fixed.id } + fixed
        LauncherSettings.gsgUserThemes.save(GsgThemeJson.listToJsonString(list))
        return fixed
    }

    /** @return eklenen tema sayısı */
    fun importText(text: String): Int {
        val parsed = GsgThemeJson.parseAll(text)
        parsed.forEach { add(it) }
        return parsed.size
    }

    fun exportText(): String = GsgThemeJson.listToJsonString(current().ifEmpty { GsgThemes.builtIn })

    fun delete(id: String) {
        val list = current().filterNot { it.id == id }
        LauncherSettings.gsgUserThemes.save(if (list.isEmpty()) "" else GsgThemeJson.listToJsonString(list))
        if (LauncherSettings.gsgThemeId.getValue() == id) {
            LauncherSettings.gsgThemeId.save(GsgThemes.DEFAULT_ID)
        }
    }

    fun resetToDefault() {
        LauncherSettings.gsgThemeId.save(GsgThemes.DEFAULT_ID)
        LauncherSettings.gsgBorderOverride.save("")
        LauncherSettings.gsgGlassMode.save(GsgGlassMode.AUTO)
    }
}
