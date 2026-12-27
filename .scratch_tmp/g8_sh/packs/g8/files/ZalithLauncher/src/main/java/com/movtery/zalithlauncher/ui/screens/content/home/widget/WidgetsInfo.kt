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

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.cardgrid.model.CardState
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.account.AccountsManager
import com.movtery.zalithlauncher.game.version.installed.PlayTimeRepository
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.gsg.currentRefreshRateHz
import com.movtery.zalithlauncher.setting.MiscSettings
import com.movtery.zalithlauncher.ui.screens.content.elements.PlayerFace
import com.movtery.zalithlauncher.ui.screens.content.elements.VersionIconImage
import com.movtery.zalithlauncher.ui.screens.content.home.version.LocalHomeCardLauncher
import com.movtery.zalithlauncher.utils.PlayTimeUtils
import kotlinx.coroutines.delay
import java.util.Locale

private const val GIB = 1024.0 * 1024.0 * 1024.0

@Composable
private fun versionNames(): List<String> {
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    return remember(versions) { versions.map { it.getVersionName() } }
}

@Composable
private fun minuteTick(key: Any) = produceState(0, key) {
    while (true) {
        delay(30_000L)
        value += 1
    }
}

// ---------------------------------------------------------------- oyun istatistikleri

@Composable
fun CardState.PlayTodayWidgetContent(cardId: String) {
    val names = versionNames()
    val tick by minuteTick(cardId)
    val total = MiscSettings.playTime.state
    val ms = remember(names, tick, total) { PlayTimeRepository.getDailyTotalPlayTime(PlayTimeRepository.today(), names) }
    InfoTile(R.drawable.ic_schedule_outlined, stringResource(R.string.stats_today), formatDurationMs(ms))
}

@Composable
fun CardState.PlayTotalWidgetContent(cardId: String) {
    val total = MiscSettings.playTime.state
    InfoTile(
        R.drawable.ic_sports_esports_filled,
        stringResource(R.string.stats_all_time),
        "%.1f h".format(PlayTimeUtils.getPlayHours(total))
    )
}

@Composable
fun CardState.PlayMonthWidgetContent(cardId: String) {
    val names = versionNames()
    val tick by minuteTick(cardId)
    val total = MiscSettings.playTime.state
    val ms = remember(names, tick, total) { PlayTimeRepository.getLastNDaysTotal(names, 30) }
    InfoTile(R.drawable.ic_schedule_outlined, stringResource(R.string.home_widget_play_month), formatDurationMs(ms))
}

@Composable
private fun relativeAgo(whenMs: Long): String {
    val context = LocalContext.current
    val diff = System.currentTimeMillis() - whenMs
    return when {
        diff < 60_000L -> context.getString(R.string.just_now)
        diff < 3_600_000L -> context.getString(R.string.minutes_ago, (diff / 60_000L).toInt())
        diff < 86_400_000L -> context.getString(R.string.hours_ago, (diff / 3_600_000L).toInt())
        diff < 2_592_000_000L -> context.getString(R.string.days_ago, (diff / 86_400_000L).toInt())
        diff < 31_536_000_000L -> context.getString(R.string.months_ago, (diff / 2_592_000_000L).toInt())
        else -> context.getString(R.string.years_ago, (diff / 31_536_000_000L).toInt())
    }
}

@Composable
fun CardState.LastPlayedWidgetContent(cardId: String) {
    val names = versionNames()
    val tick by minuteTick(cardId)
    val total = MiscSettings.playTime.state
    val last = remember(names, tick, total) {
        names.map { it to PlayTimeRepository.getLastPlayed(it) }.filter { it.second > 0L }.maxByOrNull { it.second }
    }
    if (last == null) {
        InfoTile(R.drawable.ic_schedule_outlined, stringResource(R.string.home_widget_last_played), stringResource(R.string.home_widget_no_data))
    } else {
        InfoTile(R.drawable.ic_schedule_outlined, stringResource(R.string.home_widget_last_played), last.first, relativeAgo(last.second))
    }
}

@Composable
fun CardState.MostPlayedWidgetContent(cardId: String) {
    val names = versionNames()
    val tick by minuteTick(cardId)
    val total = MiscSettings.playTime.state
    val most = remember(names, tick, total) { PlayTimeRepository.getMostPlayedVersion(names) }
    if (most == null || most.second <= 0L) {
        InfoTile(R.drawable.ic_star_filled, stringResource(R.string.home_widget_most_played), stringResource(R.string.home_widget_no_data))
    } else {
        InfoTile(R.drawable.ic_star_filled, stringResource(R.string.home_widget_most_played), most.first, formatDurationMs(most.second))
    }
}

@Composable
fun CardState.VersionCountWidgetContent(cardId: String) {
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    val nav = LocalHomeWidgetNav.current
    InfoTile(
        R.drawable.ic_folder_filled,
        stringResource(R.string.home_widget_version_count),
        versions.size.toString(),
        onClick = nav.toVersions
    )
}

// ---------------------------------------------------------------- cihaz

@Composable
fun CardState.BatteryWidgetContent(cardId: String) {
    val context = LocalContext.current
    val info by produceState(Pair(-1, false), cardId) {
        while (true) {
            val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            if (i != null) {
                val level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                val status = i.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                value = Pair(if (level < 0) -1 else level * 100 / scale, charging)
            }
            delay(20_000L)
        }
    }
    val (pct, charging) = info
    InfoTile(
        R.drawable.ic_android_filled,
        stringResource(R.string.home_widget_battery),
        if (pct < 0) "—" else "$pct%",
        if (charging) stringResource(R.string.home_widget_charging) else null,
        progress = if (pct < 0) null else pct / 100f
    )
}

@Composable
fun CardState.RamWidgetContent(cardId: String) {
    val context = LocalContext.current
    val mem by produceState(Pair(0L, 0L), cardId) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        while (true) {
            val mi = ActivityManager.MemoryInfo()
            am.getMemoryInfo(mi)
            value = Pair(mi.totalMem - mi.availMem, mi.totalMem)
            delay(4_000L)
        }
    }
    val (used, total) = mem
    InfoTile(
        R.drawable.ic_info_filled,
        stringResource(R.string.home_widget_ram),
        if (total == 0L) "—" else "%.1f / %.1f GB".format(used / GIB, total / GIB),
        progress = if (total == 0L) null else used.toFloat() / total
    )
}

@Composable
fun CardState.StorageWidgetContent(cardId: String) {
    val st = remember(cardId) {
        runCatching {
            val s = StatFs(Environment.getDataDirectory().path)
            Pair(s.totalBytes - s.availableBytes, s.totalBytes)
        }.getOrDefault(Pair(0L, 0L))
    }
    InfoTile(
        R.drawable.ic_folder_filled,
        stringResource(R.string.home_widget_storage),
        if (st.second == 0L) "—" else "%.1f GB".format((st.second - st.first) / GIB),
        stringResource(R.string.home_widget_free),
        progress = if (st.second == 0L) null else st.first.toFloat() / st.second
    )
}

@Composable
fun CardState.DeviceWidgetContent(cardId: String) {
    val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "?"
    val model = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}"
    InfoTile(
        R.drawable.ic_android_filled,
        stringResource(R.string.home_widget_device),
        model,
        "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) · $abi · ${Runtime.getRuntime().availableProcessors()} CPU"
    )
}

@Composable
fun CardState.ScreenWidgetContent(cardId: String) {
    val context = LocalContext.current
    val dm = context.resources.displayMetrics
    val hz = remember(cardId) { currentRefreshRateHz(context) }
    InfoTile(
        R.drawable.ic_info_outlined,
        stringResource(R.string.home_widget_screen),
        "${dm.widthPixels}×${dm.heightPixels}",
        "$hz Hz · ${(dm.density * 160).toInt()} dpi"
    )
}

@Composable
fun CardState.UptimeWidgetContent(cardId: String) {
    val up by produceState(SystemClock.elapsedRealtime(), cardId) {
        while (true) {
            value = SystemClock.elapsedRealtime()
            delay(30_000L)
        }
    }
    InfoTile(R.drawable.ic_schedule_outlined, stringResource(R.string.home_widget_uptime), formatDurationMs(up))
}

// ---------------------------------------------------------------- başlatıcı kısayolları

/** Oyna: geçerli sürümü başlatır */
@Composable
fun CardState.PlayWidgetContent(cardId: String) {
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val launch = LocalHomeCardLauncher.current
    val nav = LocalHomeWidgetNav.current
    val v = version
    Row(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (v != null) {
            VersionIconImage(modifier = Modifier.size(40.dp), version = v)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = v?.getVersionName() ?: stringResource(R.string.home_widget_no_version),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Button(onClick = { if (v != null) launch(v) else nav.toVersions() }) {
            Icon(
                modifier = Modifier.size(20.dp),
                painter = painterResource(R.drawable.ic_play_arrow_filled),
                contentDescription = null
            )
            Text(stringResource(R.string.main_launch_game))
        }
    }
}

/** Hesap: geçerli hesap, dokununca hesap yöneticisi */
@Composable
fun CardState.AccountWidgetContent(cardId: String) {
    val account by AccountsManager.currentAccountFlow.collectAsStateWithLifecycle()
    val nav = LocalHomeWidgetNav.current
    val a = account
    if (a == null) {
        InfoTile(R.drawable.ic_person_filled, stringResource(R.string.home_widget_account), stringResource(R.string.account_add_new_account), onClick = nav.toAccount)
    } else {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val tap = nav.toAccount
            val currentInteraction by androidx.compose.runtime.rememberUpdatedState(interaction)
            Column(
                modifier = Modifier.widgetTap {
                    if (currentInteraction == com.movtery.cardgrid.model.CardInteraction.Idle) tap()
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PlayerFace(account = a, avatarSize = 44.dp)
                Text(
                    text = a.username,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CardState.ShortcutWidget(iconRes: Int, labelRes: Int, action: () -> Unit) {
    InfoTile(iconRes, stringResource(R.string.home_widget_shortcut), stringResource(labelRes), onClick = action)
}
