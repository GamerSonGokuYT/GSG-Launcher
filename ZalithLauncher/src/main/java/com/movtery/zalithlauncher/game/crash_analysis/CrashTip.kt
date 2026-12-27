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

package com.movtery.zalithlauncher.game.crash_analysis

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CrashTip(
    val severity: Severity,
    val title: String,
    val description: String,
    val solution: String,
    /** GSG: tek dokunuşluk düzeltme (yoksa NONE) */
    val action: CrashAction = CrashAction.NONE,
    val actionArg: String = "",
    val actionLabel: String = ""
) : Parcelable

/** GSG: çökme önerisi düğmelerinin yapabildiği işlemler */
enum class CrashAction {
    NONE,
    /** actionArg = yeni RAM (MB) */
    SET_RAM,
    /** otomatik RAM'i aç */
    AUTO_RAM,
    /** actionArg = "|" ile ayrılmış mod dosya adları */
    DISABLE_MODS
}

enum class Severity {
    INFO,
    WARNING,
    ERROR
}

data class ModInfo(
    val id: String,
    val name: String,
    val version: String,
    /** GSG: mods klasöründeki jar dosya adı */
    val fileName: String = ""
)

data class CrashContext(
    val exitCode: Int,
    val isSignal: Boolean,
    val allocatedRamMb: Int,
    val renderer: String,
    val javaVersion: String,
    val gameHome: String,
    val logContent: String,
    val mods: List<ModInfo>
)
