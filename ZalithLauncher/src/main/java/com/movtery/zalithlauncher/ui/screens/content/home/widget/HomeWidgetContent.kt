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

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.cardgrid.model.CardInteraction
import com.movtery.cardgrid.model.CardSizeClass
import com.movtery.cardgrid.model.CardState
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.PlayTimeRepository
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.setting.MiscSettings
import com.movtery.zalithlauncher.utils.PlayTimeUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 点按手势：不消费指针事件，使长按调整手势仍由网格处理 */
internal fun Modifier.widgetTap(onTap: () -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        if (down.isConsumed) return@awaitEachGesture
        val startPosition = down.position
        val slopPx = viewConfiguration.touchSlop
        val longPressMillis = viewConfiguration.longPressTimeoutMillis
        val tapped = withTimeoutOrNull(longPressMillis) {
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: continue
                if ((change.position - startPosition).getDistance() > slopPx) {
                    return@withTimeoutOrNull false
                }
                if (!change.pressed) return@withTimeoutOrNull true
            }
            @Suppress("UNREACHABLE_CODE") false
        } ?: false
        if (tapped) onTap()
    }
}

/** 时钟小组件 */
@Composable
fun CardState.ClockWidgetContent(cardId: String) {
    val now by produceState(initialValue = System.currentTimeMillis(), cardId) {
        while (true) {
            value = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val dateFormat = remember { DateFormat.getDateInstance(DateFormat.FULL, Locale.getDefault()) }
    val large = sizeClass.height >= CardSizeClass.MEDIUM

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = timeFormat.format(Date(now)),
            style = if (large) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineMedium,
            maxLines = 1
        )
        if (sizeClass.height >= CardSizeClass.SMALL) {
            Text(
                modifier = Modifier.alpha(0.8f),
                text = dateFormat.format(Date(now)),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** 游玩时长小组件：今日、近 7 天、总计与每日柱状图 */
@Composable
fun CardState.PlayTimeWidgetContent(cardId: String) {
    val context = LocalContext.current
    val versions by VersionsManager.versions.collectAsStateWithLifecycle()
    val tick by produceState(initialValue = 0, cardId) {
        while (true) {
            delay(30_000L)
            value += 1
        }
    }
    val totalMs = MiscSettings.playTime.state
    val names = remember(versions) { versions.map { it.getVersionName() } }
    val todayMs = remember(names, tick, totalMs) {
        PlayTimeRepository.getDailyTotalPlayTime(PlayTimeRepository.today(), names)
    }
    val weekMs = remember(names, tick, totalMs) {
        PlayTimeRepository.getLastNDaysTotal(names, 7)
    }
    val bars = remember(names, tick, totalMs) {
        PlayTimeRepository.lastNDays(7).reversed().map { date ->
            PlayTimeRepository.getDailyTotalPlayTime(date, names)
        }
    }
    val showBars = sizeClass.height >= CardSizeClass.MEDIUM

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                modifier = Modifier.size(20.dp),
                painter = painterResource(R.drawable.ic_schedule_outlined),
                contentDescription = null
            )
            Text(
                text = stringResource(R.string.stats_play_time_title),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            WidgetStat(stringResource(R.string.stats_today), PlayTimeUtils.getPlayHours(todayMs))
            if (sizeClass.width >= CardSizeClass.MEDIUM) {
                WidgetStat(stringResource(R.string.home_widget_playtime_week), PlayTimeUtils.getPlayHours(weekMs))
                WidgetStat(stringResource(R.string.stats_all_time), PlayTimeUtils.getPlayHours(totalMs))
            }
        }
        if (showBars) {
            val maxBar = (bars.maxOrNull() ?: 0L).coerceAtLeast(1L)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                bars.forEach { ms ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight((ms.toFloat() / maxBar).coerceIn(0.04f, 1f))
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = if (ms > 0) 0.9f else 0.25f),
                                shape = RoundedCornerShape(4.dp)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetStat(label: String, hours: Double) {
    Column {
        Text(
            modifier = Modifier.alpha(0.7f),
            text = label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
        Text(
            text = "%.1f h".format(hours),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1
        )
    }
}

/** 便签小组件：点按编辑 */
@Composable
fun CardState.NoteWidgetContent(cardId: String) {
    val revision = HomeWidgetStore.revision
    val text = remember(cardId, revision) { HomeWidgetStore.getNote(cardId) }
    var editing by remember { mutableStateOf(false) }
    val currentInteraction by rememberUpdatedState(interaction)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .widgetTap {
                if (currentInteraction == CardInteraction.Idle) editing = true
            }
            .padding(12.dp)
    ) {
        if (text.isBlank()) {
            Text(
                modifier = Modifier.alpha(0.6f),
                text = stringResource(R.string.home_widget_note_hint),
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    if (editing) {
        NoteEditDialog(cardId = cardId, onDismiss = { editing = false })
    }
}

/** 链接小组件：点按打开链接，未设置时点按进行设置 */
@Composable
fun CardState.LinkWidgetContent(cardId: String) {
    val revision = HomeWidgetStore.revision
    val title = remember(cardId, revision) { HomeWidgetStore.getLinkTitle(cardId) }
    val url = remember(cardId, revision) { HomeWidgetStore.getLinkUrl(cardId) }
    var editing by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    val currentInteraction by rememberUpdatedState(interaction)
    val currentUrl by rememberUpdatedState(url)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .widgetTap {
                if (currentInteraction != CardInteraction.Idle) return@widgetTap
                val target = HomeWidgetStore.normalizeUrl(currentUrl)
                if (target == null) {
                    editing = true
                } else {
                    runCatching { uriHandler.openUri(target) }
                }
            }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            modifier = Modifier.size(28.dp),
            painter = painterResource(R.drawable.ic_link),
            contentDescription = null
        )
        Column(modifier = Modifier.weight(1f)) {
            if (url.isBlank()) {
                Text(
                    modifier = Modifier.alpha(0.6f),
                    text = stringResource(R.string.home_widget_link_empty),
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Text(
                    text = title.ifBlank { url },
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (title.isNotBlank()) {
                    Text(
                        modifier = Modifier.alpha(0.7f),
                        text = url,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (editing) {
        LinkEditDialog(cardId = cardId, onDismiss = { editing = false })
    }
}
