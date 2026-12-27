package com.movtery.zalithlauncher.ui.screens.content.home.widget

import android.content.Context
import android.net.Uri
import androidx.compose.ui.unit.IntOffset
import com.movtery.cardgrid.state.CardGridState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** Hazır düzenin tek öğesi; w/h <= 0 ise widget'ın varsayılan boyutu. */
class PresetItem(val typeId: String, val w: Int = -1, val h: Int = -1)

class WidgetPreset(val id: String, val nameRes: Int, val items: List<PresetItem>)

/** Ayrıştırılmış tek widget kaydı (dışa aktarılan dosyadan). */
class LayoutCard(
    val typeId: String,
    val x: Int,
    val y: Int,
    val w: Int,
    val h: Int,
    val ints: Map<String, Int>,
    val strs: Map<String, String>
)

class ParsedLayout(val columns: Int, val cards: List<LayoutCard>)

/**
 * GSG: widget düzenini dışa/içe aktarma ve hazır düzenler.
 * Yalnızca widget kartlarına dokunur; sürüm ve sunucu kartları (ve hesaplar) bu işlemlerde yer almaz.
 * Dışa aktarılan: yerleşim + görünüm (şeffaflık/köşe/animasyon) + not/bağlantı metinleri. Medya dosyaları dahil değildir.
 */
object WidgetLayouts {
    private const val KIND = "gsg-widget-layout"
    private val INT_KEYS = listOf("opacity", "corner", "anim")
    private val STR_KEYS = listOf("note", "link_title", "link_url")

    val presets: List<WidgetPreset> = listOf(
        WidgetPreset(
            "minimal", com.movtery.zalithlauncher.R.string.gsg_g13_preset_minimal,
            listOf(PresetItem("widget_play"), PresetItem("widget_clock"), PresetItem("widget_play_today"))
        ),
        WidgetPreset(
            "gamer", com.movtery.zalithlauncher.R.string.gsg_g13_preset_gamer,
            listOf(
                PresetItem("widget_play"), PresetItem("widget_quick_join"), PresetItem("widget_playtime"),
                PresetItem("widget_mod_updates"), PresetItem("widget_last_played"), PresetItem("widget_most_played"),
                PresetItem("widget_profile_switch")
            )
        ),
        WidgetPreset(
            "system", com.movtery.zalithlauncher.R.string.gsg_g13_preset_system,
            listOf(
                PresetItem("widget_battery"), PresetItem("widget_battery_temp"), PresetItem("widget_ram"),
                PresetItem("widget_storage"), PresetItem("widget_cpu"), PresetItem("widget_device"),
                PresetItem("widget_android_version"), PresetItem("widget_uptime")
            )
        ),
        WidgetPreset(
            "productive", com.movtery.zalithlauncher.R.string.gsg_g13_preset_productive,
            listOf(
                PresetItem("widget_clock"), PresetItem("widget_calendar"), PresetItem("widget_checklist"),
                PresetItem("widget_note"), PresetItem("widget_countdown"), PresetItem("widget_day_progress")
            )
        ),
        WidgetPreset(
            "fun", com.movtery.zalithlauncher.R.string.gsg_g13_preset_fun,
            listOf(
                PresetItem("widget_coin"), PresetItem("widget_magic_ball"), PresetItem("widget_dice"),
                PresetItem("widget_counter"), PresetItem("widget_tip"), PresetItem("widget_world_clock")
            )
        ),
        WidgetPreset(
            "all", com.movtery.zalithlauncher.R.string.gsg_g13_preset_all,
            HomeWidgets.entries.map { PresetItem(it.type.typeId) }
        )
    )

    private fun isWidget(typeId: String) = HomeWidgets.isEditable(typeId)

    /** Ekrandaki tüm widget kartlarını kaldırır (sürüm/sunucu kartlarına dokunmaz). */
    fun clearWidgets(state: CardGridState) {
        state.cards.filter { isWidget(it.type.typeId) }.map { it.id }.forEach { state.removeCard(it) }
    }

    fun applyPreset(state: CardGridState, preset: WidgetPreset): Int {
        clearWidgets(state)
        var n = 0
        preset.items.forEach { item ->
            val entry = HomeWidgets.entries.firstOrNull { it.type.typeId == item.typeId } ?: return@forEach
            val span = if (item.w > 0 && item.h > 0) IntOffset(item.w, item.h) else null
            if (state.addCard(entry.type, span = span) != null) n++
        }
        return n
    }

    fun toJson(state: CardGridState): Pair<String, Int> {
        val arr = JSONArray()
        state.cards.filter { isWidget(it.type.typeId) }.forEach { card ->
            val o = JSONObject()
                .put("type", card.type.typeId)
                .put("x", card.layout.x).put("y", card.layout.y)
                .put("w", card.layout.width).put("h", card.layout.height)
            INT_KEYS.forEach { k ->
                val v = HomeWidgetStore.getInt(k, card.id, Int.MIN_VALUE)
                if (v != Int.MIN_VALUE) o.put(k, v)
            }
            STR_KEYS.forEach { k ->
                val v = HomeWidgetStore.getStr(k, card.id, "")
                if (v.isNotEmpty()) o.put(k, v)
            }
            arr.put(o)
        }
        val root = JSONObject()
            .put("kind", KIND)
            .put("format", 1)
            .put("columns", state.geometry.columns)
            .put("cards", arr)
        return root.toString(2) to arr.length()
    }

    fun parse(text: String): ParsedLayout? = runCatching {
        val root = JSONObject(text)
        if (root.optString("kind") != KIND) return null
        val arr = root.getJSONArray("cards")
        val cards = (0 until arr.length()).mapNotNull { i ->
            val o = arr.getJSONObject(i)
            val type = o.optString("type")
            if (!isWidget(type)) return@mapNotNull null
            LayoutCard(
                typeId = type,
                x = o.optInt("x", 0), y = o.optInt("y", 0),
                w = o.optInt("w", -1), h = o.optInt("h", -1),
                ints = INT_KEYS.filter { o.has(it) }.associateWith { o.getInt(it) },
                strs = STR_KEYS.filter { o.has(it) }.associateWith { o.getString(it) }
            )
        }
        ParsedLayout(root.optInt("columns", 0), cards)
    }.getOrNull()

    /** Mevcut widget'ları siler, dosyadaki düzeni uygular. Ana iş parçacığında çağrılmalı. */
    fun applyParsed(state: CardGridState, layout: ParsedLayout): Int {
        clearWidgets(state)
        val sameGrid = layout.columns == state.geometry.columns
        // okuma sırasına göre (önce üst, sonra sol) ekle ki sığmayanlar düzgün sıralansın
        var n = 0
        layout.cards.sortedWith(compareBy({ it.y }, { it.x })).forEach { c ->
            val entry = HomeWidgets.entries.firstOrNull { it.type.typeId == c.typeId } ?: return@forEach
            val id = UUID.randomUUID().toString()
            c.ints.forEach { (k, v) -> HomeWidgetStore.putInt(k, id, v) }
            c.strs.forEach { (k, v) -> HomeWidgetStore.putStr(k, id, v) }
            val span = if (c.w > 0 && c.h > 0) IntOffset(c.w, c.h) else null
            val at = if (sameGrid) IntOffset(c.x, c.y) else null
            if (state.addCard(entry.type, id, span, at) != null) n++ else HomeWidgetStore.remove(id)
        }
        return n
    }

    suspend fun writeTo(context: Context, uri: Uri, json: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val out = context.contentResolver.openOutputStream(uri, "wt") ?: error("açılamadı")
            out.bufferedWriter().use { it.write(json) }
            true
        }.getOrDefault(false)
    }

    suspend fun readFrom(context: Context, uri: Uri): ParsedLayout? = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("okunamadı")
            parse(text)
        }.getOrNull()
    }
}
