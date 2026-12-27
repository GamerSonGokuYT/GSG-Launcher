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
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.IntOffset
import com.movtery.cardgrid.model.CardState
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
 * GSG：主页小组件注册表。50 hazır widget; hepsi ızgarada kart olarak eklenir, uzun basınca taşınır/boyutlandırılır/silinir.
 */
object HomeWidgets {
    const val CLOCK = "widget_clock"
    const val PLAYTIME = "widget_playtime"
    const val NOTE = "widget_note"
    const val LINK = "widget_link"
    const val CHECKLIST = "widget_checklist"
    const val CUSTOM = "widget_custom"
    const val MEDIA = "widget_media"

    private fun entry(
        id: String,
        @StringRes name: Int,
        @DrawableRes icon: Int,
        w: Int = 10,
        h: Int = 5,
        minW: Int = 5,
        minH: Int = 3,
        maxH: Int = 12,
        content: @Composable CardState.(String) -> Unit
    ) = HomeWidgetEntry(
        type = CardType(
            typeId = id,
            defaultSpan = IntOffset(w, h),
            limits = CardLimits(minWidth = minW, minHeight = minH, maxHeight = maxH),
            content = { cardId -> WidgetAnimated(cardId) { content(cardId) } }
        ),
        nameRes = name,
        iconRes = icon
    )

    val entries: List<HomeWidgetEntry> = listOf(
        // ---- Launcher kısayolları
        entry("widget_play", R.string.home_widget_play_button, R.drawable.ic_play_arrow_filled, 10, 4, 7, 3, 6) { PlayWidgetContent(it) },
        entry("widget_account", R.string.home_widget_account, R.drawable.ic_person_filled, 8, 5) { AccountWidgetContent(it) },
        entry("widget_sc_versions", R.string.home_widget_shortcut_versions, R.drawable.ic_folder_filled, 8, 4) {
            val nav = LocalHomeWidgetNav.current
            ShortcutWidget(R.drawable.ic_folder_filled, R.string.home_widget_shortcut_versions, nav.toVersions)
        },
        entry("widget_sc_version_settings", R.string.home_widget_shortcut_version_settings, R.drawable.ic_settings_filled, 8, 4) {
            val nav = LocalHomeWidgetNav.current
            ShortcutWidget(R.drawable.ic_settings_filled, R.string.home_widget_shortcut_version_settings, nav.toVersionSettings)
        },
        entry("widget_sc_settings", R.string.home_widget_shortcut_settings, R.drawable.ic_settings_filled, 8, 4) {
            val nav = LocalHomeWidgetNav.current
            ShortcutWidget(R.drawable.ic_settings_filled, R.string.home_widget_shortcut_settings, nav.toSettings)
        },
        entry("widget_sc_download", R.string.home_widget_shortcut_download, R.drawable.ic_download, 8, 4) {
            val nav = LocalHomeWidgetNav.current
            ShortcutWidget(R.drawable.ic_download, R.string.home_widget_shortcut_download, nav.toDownload)
        },
        entry("widget_sc_recordings", R.string.home_widget_shortcut_recordings, R.drawable.ic_videocam_outlined, 8, 4) {
            val nav = LocalHomeWidgetNav.current
            ShortcutWidget(R.drawable.ic_videocam_outlined, R.string.home_widget_shortcut_recordings, nav.toRecordings)
        },
        entry("widget_sc_stats", R.string.home_widget_shortcut_stats, R.drawable.ic_schedule_outlined, 8, 4) {
            val nav = LocalHomeWidgetNav.current
            ShortcutWidget(R.drawable.ic_schedule_outlined, R.string.home_widget_shortcut_stats, nav.toStats)
        },
        // ---- Zaman
        entry(CLOCK, R.string.home_widget_clock, R.drawable.ic_schedule_outlined, 10, 5, 6, 3) { ClockWidgetContent(it) },
        entry("widget_analog_clock", R.string.home_widget_analog_clock, R.drawable.ic_schedule_outlined, 8, 8, 5, 5) { AnalogClockWidgetContent(it) },
        entry("widget_date", R.string.home_widget_date, R.drawable.ic_schedule_outlined, 8, 7, 5, 4) { DateWidgetContent(it) },
        entry("widget_calendar", R.string.home_widget_calendar, R.drawable.ic_schedule_outlined, 12, 10, 8, 8, 14) { CalendarWidgetContent(it) },
        entry("widget_stopwatch", R.string.home_widget_stopwatch, R.drawable.ic_schedule_outlined, 10, 5, 7, 4) { StopwatchWidgetContent(it) },
        entry("widget_countdown", R.string.home_widget_countdown, R.drawable.ic_schedule_outlined, 10, 5, 7, 4) { CountdownWidgetContent(it) },
        // ---- Oyun istatistikleri
        entry(PLAYTIME, R.string.home_widget_playtime, R.drawable.ic_sports_esports_filled, 10, 7, 6, 4) { PlayTimeWidgetContent(it) },
        entry("widget_play_today", R.string.home_widget_play_today, R.drawable.ic_schedule_outlined) { PlayTodayWidgetContent(it) },
        entry("widget_play_total", R.string.home_widget_play_total, R.drawable.ic_sports_esports_filled) { PlayTotalWidgetContent(it) },
        entry("widget_play_month", R.string.home_widget_play_month, R.drawable.ic_schedule_outlined) { PlayMonthWidgetContent(it) },
        entry("widget_last_played", R.string.home_widget_last_played, R.drawable.ic_schedule_outlined) { LastPlayedWidgetContent(it) },
        entry("widget_most_played", R.string.home_widget_most_played, R.drawable.ic_star_filled) { MostPlayedWidgetContent(it) },
        entry("widget_mod_updates", R.string.gsg_g10_widget_mod_updates, R.drawable.ic_download) { ModUpdatesWidgetContent(it) },
        entry("widget_server_list", R.string.gsg_g10_widget_servers, R.drawable.ic_info_filled, 10, 8, 6, 4) { ServerListWidgetContent(it) },
        entry("widget_version_count", R.string.home_widget_version_count, R.drawable.ic_folder_filled) { VersionCountWidgetContent(it) },
        // ---- Cihaz
        entry("widget_battery", R.string.home_widget_battery, R.drawable.ic_android_filled) { BatteryWidgetContent(it) },
        entry("widget_ram", R.string.home_widget_ram, R.drawable.ic_info_filled) { RamWidgetContent(it) },
        entry("widget_storage", R.string.home_widget_storage, R.drawable.ic_folder_filled) { StorageWidgetContent(it) },
        entry("widget_device", R.string.home_widget_device, R.drawable.ic_android_filled, 10, 6) { DeviceWidgetContent(it) },
        entry("widget_screen", R.string.home_widget_screen, R.drawable.ic_info_outlined) { ScreenWidgetContent(it) },
        entry("widget_uptime", R.string.home_widget_uptime, R.drawable.ic_schedule_outlined) { UptimeWidgetContent(it) },
        // ---- Üretkenlik / eğlence
        entry(NOTE, R.string.home_widget_note, R.drawable.ic_edit_outlined, 10, 6, 6, 3) { NoteWidgetContent(it) },
        entry(LINK, R.string.home_widget_link, R.drawable.ic_link, 10, 4, 6, 3, 8) { LinkWidgetContent(it) },
        entry(CHECKLIST, R.string.home_widget_checklist, R.drawable.ic_check, 10, 8, 6, 4) { ChecklistWidgetContent(it) },
        entry("widget_counter", R.string.home_widget_counter, R.drawable.ic_add, 8, 5, 6, 4) { CounterWidgetContent(it) },
        entry("widget_tip", R.string.home_widget_tip, R.drawable.ic_lightbulb, 10, 5, 6, 4) { TipWidgetContent(it) },
        entry("widget_dice", R.string.home_widget_dice, R.drawable.ic_sports_esports_outlined, 8, 5) { DiceWidgetContent(it) },
        // ---- g13: yeni widget'lar (toplam 50)
        entry("widget_quick_join", R.string.gsg_g13_widget_quick_join, R.drawable.ic_play_arrow_filled, 10, 8, 6, 3, 14) { QuickJoinWidgetContent(it) },
        entry("widget_profile_switch", R.string.gsg_g13_widget_profile_switch, R.drawable.ic_rocket_launch_filled) { ProfileSwitchWidgetContent(it) },
        entry("widget_touch_toggle", R.string.gsg_g13_widget_touch, R.drawable.ic_touch_app_filled) { TouchToggleWidgetContent(it) },
        entry("widget_day_progress", R.string.gsg_g13_widget_day_progress, R.drawable.ic_schedule_outlined) { DayProgressWidgetContent(it) },
        entry("widget_week_progress", R.string.gsg_g13_widget_week_progress, R.drawable.ic_schedule_outlined) { WeekProgressWidgetContent(it) },
        entry("widget_year_progress", R.string.gsg_g13_widget_year_progress, R.drawable.ic_schedule_outlined) { YearProgressWidgetContent(it) },
        entry("widget_world_clock", R.string.gsg_g13_widget_world_clock, R.drawable.ic_public) { WorldClockWidgetContent(it) },
        entry("widget_battery_temp", R.string.gsg_g13_widget_battery_temp, R.drawable.ic_android_filled) { BatteryTempWidgetContent(it) },
        entry("widget_cpu", R.string.gsg_g13_widget_cpu, R.drawable.ic_info_filled) { CpuWidgetContent(it) },
        entry("widget_android_version", R.string.gsg_g13_widget_android, R.drawable.ic_android_filled) { AndroidVersionWidgetContent(it) },
        entry("widget_launcher_version", R.string.gsg_g13_widget_launcher_version, R.drawable.ic_info_filled) { LauncherVersionWidgetContent(it) },
        entry("widget_coin", R.string.gsg_g13_widget_coin, R.drawable.ic_shuffle, 8, 5) { CoinWidgetContent(it) },
        entry("widget_magic_ball", R.string.gsg_g13_widget_ball, R.drawable.ic_help_outlined, 8, 5) { MagicBallWidgetContent(it) },
        // ---- Kendi widget'ın
        entry(CUSTOM, R.string.home_widget_custom, R.drawable.ic_edit_outlined, 10, 6, 4, 3) { CustomWidgetContent(it) },
        entry(MEDIA, R.string.home_widget_media, R.drawable.ic_image_outlined, 10, 8, 4, 3, 16) { CustomWidgetContent(it) },
    )

    /** 所有小组件的卡片类型 */
    val cardTypes: List<CardType> = entries.map { it.type }

    /** 该类型是否有可编辑的内容（调整态工具栏会显示“设置”按钮） */
    fun isEditable(typeId: String?): Boolean = typeId != null && entries.any { it.type.typeId == typeId }

    /** İçeriği ayrıca düzenlenebilen widget'lar */
    fun hasContentEditor(typeId: String?): Boolean =
        typeId == NOTE || typeId == LINK || typeId == CHECKLIST || typeId == CUSTOM || typeId == MEDIA
}
