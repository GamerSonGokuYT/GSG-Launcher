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
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.setting.enums

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.gsg.GsgThemes
import com.movtery.zalithlauncher.gsg.GsgUserThemes
import com.movtery.zalithlauncher.gsg.rememberGsgTheme
import com.movtery.zalithlauncher.gsg.resolveDark
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.theme.ColorThemeType

/**
 * 启动器UI深色主题
 */
enum class DarkMode(val textRes: Int) {
    Enable(R.string.generic_enable),
    Disable(R.string.generic_disable),

    /**
     * 跟随系统变化
     */
    FollowSystem(R.string.generic_follow_system)
}

/**
 * 当前启动器是否处于深色主题模式中，和 [isSystemInDarkTheme] 函数使用方法一致，
 * 但引入了启动器的设置系统的干预
 */
@Composable
fun isLauncherInDarkTheme(): Boolean {
    val value = LauncherSettings.launcherDarkMode.state
    //GSG: tema koyu/açık tercihi yalnızca kullanıcı "sistemi takip et" modundaysa uygulanır
    val gsgSelected = LauncherSettings.launcherColorTheme.state == ColorThemeType.GSG
    val gsgTheme = rememberGsgTheme()
    return key(value, gsgSelected, gsgTheme) {
        when (value) {
            DarkMode.Enable -> true
            DarkMode.Disable -> false
            DarkMode.FollowSystem -> {
                val systemDark = isSystemInDarkTheme()
                if (gsgSelected) gsgTheme.resolveDark(systemDark, true) else systemDark
            }
        }
    }
}