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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.tencent.mmkv.MMKV

/**
 * GSG：主页小组件（便签、链接）的每卡片数据存储。
 * 使用独立的 MMKV 实例，键由卡片 id 派生；[revision] 在数据改变后递增，用于触发界面刷新。
 */
object HomeWidgetStore {
    private val mmkv: MMKV by lazy { MMKV.mmkvWithID("home_widgets") }

    /** 数据版本号，Compose 读取后会在变化时重组 */
    var revision by mutableIntStateOf(0)
        private set

    fun getNote(cardId: String): String = mmkv.decodeString("note_$cardId", "") ?: ""

    fun setNote(cardId: String, text: String) {
        mmkv.encode("note_$cardId", text)
        revision++
    }

    fun getLinkTitle(cardId: String): String = mmkv.decodeString("link_title_$cardId", "") ?: ""

    fun getLinkUrl(cardId: String): String = mmkv.decodeString("link_url_$cardId", "") ?: ""

    fun setLink(cardId: String, title: String, url: String) {
        mmkv.encode("link_title_$cardId", title)
        mmkv.encode("link_url_$cardId", url)
        revision++
    }

    /** 卡片被移除时清理其数据 */
    fun remove(cardId: String) {
        mmkv.removeValuesForKeys(
            arrayOf("note_$cardId", "link_title_$cardId", "link_url_$cardId")
        )
        revision++
    }

    /** 仅允许 http/https 链接，缺少协议时补全为 https，非法返回 null */
    fun normalizeUrl(raw: String): String? {
        val text = raw.trim()
        if (text.isEmpty()) return null
        val withScheme = if (text.contains("://")) text else "https://$text"
        val lower = withScheme.lowercase()
        return if (lower.startsWith("https://") || lower.startsWith("http://")) withScheme else null
    }
}
