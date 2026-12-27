package com.movtery.zalithlauncher.gsg

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser

/** Tema içe/dışa aktarma (JSON). Hatalı girdi hiçbir zaman çökme üretmez; null döner. */
object GsgThemeJson {
    const val FORMAT = "gsg-theme"
    const val VERSION = 1

    fun toJson(theme: GsgTheme): JsonObject = JsonObject().apply {
        addProperty("format", FORMAT)
        addProperty("version", VERSION)
        addProperty("id", theme.id)
        addProperty("nameTr", theme.nameTr)
        addProperty("nameEn", theme.nameEn)
        addProperty("seed", hex(theme.seed))
        addProperty("accent", hex(theme.accent))
        addProperty("accent2", hex(theme.accent2))
        addProperty("palette", theme.palette.name)
        addProperty("brightness", theme.brightness.name)
        addProperty("border", theme.border.name)
        theme.wallpaperId?.let { addProperty("wallpaperId", it) }
    }

    fun toJsonString(theme: GsgTheme): String = toJson(theme).toString()

    fun listToJsonString(themes: List<GsgTheme>): String {
        val arr = JsonArray()
        themes.forEach { arr.add(toJson(it)) }
        return JsonObject().apply {
            addProperty("format", FORMAT)
            addProperty("version", VERSION)
            add("themes", arr)
        }.toString()
    }

    /** Tek tema veya "themes" dizisi içeren dosyayı çözer. */
    fun parseAll(text: String): List<GsgTheme> = try {
        val root = JsonParser.parseString(text)
        if (!root.isJsonObject) emptyList()
        else {
            val obj = root.asJsonObject
            if (obj.has("themes") && obj.get("themes").isJsonArray)
                obj.getAsJsonArray("themes").mapNotNull { if (it.isJsonObject) parseObject(it.asJsonObject) else null }
            else listOfNotNull(parseObject(obj))
        }
    } catch (_: Exception) {
        emptyList()
    }

    private fun parseObject(o: JsonObject): GsgTheme? {
    return try {
        val rawId = o.str("id") ?: return null
        val id = sanitizeId(rawId)
        if (id.isEmpty()) return null
        val nameTr = o.str("nameTr") ?: o.str("nameEn") ?: id
        val nameEn = o.str("nameEn") ?: nameTr
        GsgTheme(
            id = id,
            nameTr = nameTr.take(40),
            nameEn = nameEn.take(40),
            seed = parseColor(o.str("seed")) ?: return null,
            accent = parseColor(o.str("accent")) ?: parseColor(o.str("seed")) ?: return null,
            accent2 = parseColor(o.str("accent2")) ?: parseColor(o.str("accent")) ?: parseColor(o.str("seed")) ?: return null,
            palette = enumOr(o.str("palette"), GsgPalette.TONAL_SPOT),
            brightness = enumOr(o.str("brightness"), GsgBrightness.FOLLOW_USER),
            border = enumOr(o.str("border"), GsgBorderStyle.GRADIENT),
            builtIn = false,
            wallpaperId = o.str("wallpaperId"),
        )
    } catch (_: Exception) {
        null
    }
    }

    private fun JsonObject.str(key: String): String? =
        if (has(key) && get(key).isJsonPrimitive) get(key).asString else null

    private inline fun <reified E : Enum<E>> enumOr(raw: String?, def: E): E =
        enumValues<E>().firstOrNull { it.name == raw } ?: def

    fun sanitizeId(raw: String): String =
        raw.lowercase().map { if (it.isLetterOrDigit() || it == '_' || it == '-') it else '_' }.joinToString("").take(48)

    fun hex(argb: Long): String = "#%08X".format(argb and 0xFFFFFFFFL)

    /** "#RRGGBB" veya "#AARRGGBB". */
    fun parseColor(raw: String?): Long? {
        val s = raw?.trim()?.removePrefix("#") ?: return null
        if (s.length != 6 && s.length != 8) return null
        val v = s.toLongOrNull(16) ?: return null
        return if (s.length == 6) 0xFF000000L or v else v
    }
}
