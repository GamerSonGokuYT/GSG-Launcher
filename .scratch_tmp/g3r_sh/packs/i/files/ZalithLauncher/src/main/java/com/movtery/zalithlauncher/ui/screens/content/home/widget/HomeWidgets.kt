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

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.unit.IntOffset
import com.movtery.cardgrid.model.CardLimits
import com.movtery.cardgrid.model.CardType
import com.movtery.zalithlauncher.R

/** 主页小组件的注册信息 */
class HomeWidgetEntry(
    val type: CardType,
    @param:StringRes val nameRes: Int,
    @param:DrawableRes val iconRes: Int
)

/**
 * GSG：主页小组件注册表（时钟、游玩时长、便签、链接）。
 * 它们与版本卡片、服务器卡片一样是网格里的用户卡片，可被添加、长按调整（移动/缩放）与删除。
 */
object HomeWidgets {
    const val CLOCK = "widget_clock"
    const val PLAYTIME = "widget_playtime"
    const val NOTE = "widget_note"
    const val LINK = "widget_link"

    val entries: List<HomeWidgetEntry> = listOf(
        HomeWidgetEntry(
            type = CardType(
                typeId = CLOCK,
                defaultSpan = IntOffset(10, 5),
                limits = CardLimits(minWidth = 6, minHeight = 3, maxHeight = 12),
                content = { cardId -> ClockWidgetContent(cardId) }
            ),
            nameRes = R.string.home_widget_clock,
            iconRes = R.drawable.ic_schedule_outlined
        ),
        HomeWidgetEntry(
            type = CardType(
                typeId = PLAYTIME,
                defaultSpan = IntOffset(10, 7),
                limits = CardLimits(minWidth = 6, minHeight = 4, maxHeight = 12),
                content = { cardId -> PlayTimeWidgetContent(cardId) }
            ),
            nameRes = R.string.home_widget_playtime,
            iconRes = R.drawable.ic_sports_esports_filled
        ),
        HomeWidgetEntry(
            type = CardType(
                typeId = NOTE,
                defaultSpan = IntOffset(10, 6),
                limits = CardLimits(minWidth = 6, minHeight = 3, maxHeight = 12),
                content = { cardId -> NoteWidgetContent(cardId) }
            ),
            nameRes = R.string.home_widget_note,
            iconRes = R.drawable.ic_edit_outlined
        ),
        HomeWidgetEntry(
            type = CardType(
                typeId = LINK,
                defaultSpan = IntOffset(10, 4),
                limits = CardLimits(minWidth = 6, minHeight = 3, maxHeight = 8),
                content = { cardId -> LinkWidgetContent(cardId) }
            ),
            nameRes = R.string.home_widget_link,
            iconRes = R.drawable.ic_link
        ),
    )

    /** 所有小组件的卡片类型 */
    val cardTypes: List<CardType> = entries.map { it.type }

    /** 该类型是否有可编辑的内容（调整态工具栏会显示“设置”按钮） */
    fun isEditable(typeId: String?): Boolean = typeId == NOTE || typeId == LINK
}
