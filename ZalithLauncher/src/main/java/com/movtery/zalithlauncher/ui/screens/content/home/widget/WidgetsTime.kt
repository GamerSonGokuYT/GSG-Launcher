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

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.movtery.cardgrid.model.CardSizeClass
import com.movtery.cardgrid.model.CardState
import com.movtery.zalithlauncher.R
import kotlinx.coroutines.delay
import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
private fun secondTicker(key: Any, periodMs: Long = 1000L) = produceState(System.currentTimeMillis(), key) {
    while (true) {
        value = System.currentTimeMillis()
        delay(periodMs)
    }
}

/** Analog saat */
@Composable
fun CardState.AnalogClockWidgetContent(cardId: String) {
    val now by secondTicker(cardId)
    val face = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        val r = min(size.width, size.height) / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = face.copy(alpha = 0.25f), radius = r, center = c, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
        for (i in 0 until 12) {
            val a = Math.toRadians(i * 30.0 - 90.0)
            val inner = r * if (i % 3 == 0) 0.82f else 0.9f
            drawLine(
                color = face.copy(alpha = 0.8f),
                start = Offset(c.x + (cos(a) * inner).toFloat(), c.y + (sin(a) * inner).toFloat()),
                end = Offset(c.x + (cos(a) * r * 0.97f).toFloat(), c.y + (sin(a) * r * 0.97f).toFloat()),
                strokeWidth = if (i % 3 == 0) 4f else 2f,
                cap = StrokeCap.Round
            )
        }
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        val sec = cal.get(Calendar.SECOND)
        val minute = cal.get(Calendar.MINUTE) + sec / 60.0
        val hour = (cal.get(Calendar.HOUR) % 12) + minute / 60.0
        fun hand(angleDeg: Double, len: Float, w: Float, color: androidx.compose.ui.graphics.Color) {
            val a = Math.toRadians(angleDeg - 90.0)
            drawLine(
                color = color,
                start = c,
                end = Offset(c.x + (cos(a) * r * len).toFloat(), c.y + (sin(a) * r * len).toFloat()),
                strokeWidth = w,
                cap = StrokeCap.Round
            )
        }
        hand(hour * 30.0, 0.5f, 8f, face)
        hand(minute * 6.0, 0.75f, 5f, face)
        hand(sec * 6.0, 0.85f, 2.5f, accent)
        drawCircle(color = accent, radius = 6f, center = c)
    }
}

/** Büyük tarih widget'ı */
@Composable
fun CardState.DateWidgetContent(cardId: String) {
    val now by secondTicker(cardId, 30_000L)
    val locale = Locale.getDefault()
    val date = Date(now)
    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            modifier = Modifier.alpha(0.8f),
            text = SimpleDateFormat("MMMM yyyy", locale).format(date),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
        Text(
            text = SimpleDateFormat("d", locale).format(date),
            style = if (sizeClass.height >= CardSizeClass.MEDIUM) MaterialTheme.typography.displayLarge else MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1
        )
        Text(
            text = SimpleDateFormat("EEEE", locale).format(date),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1
        )
    }
}

/** Aylık takvim */
@Composable
fun CardState.CalendarWidgetContent(cardId: String) {
    val now by secondTicker(cardId, 60_000L)
    val locale = Locale.getDefault()
    val cal = remember(now / 3_600_000L) { Calendar.getInstance().apply { timeInMillis = now } }
    val today = cal.get(Calendar.DAY_OF_MONTH)
    val first = (cal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
    val firstDow = first.get(Calendar.DAY_OF_WEEK)
    val startOffset = (firstDow - cal.firstDayOfWeek + 7) % 7
    val days = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val symbols = remember(locale) { DateFormatSymbols(locale).shortWeekdays }
    val order = (0 until 7).map { ((cal.firstDayOfWeek - 1 + it) % 7) + 1 }
    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = SimpleDateFormat("MMMM yyyy", locale).format(Date(now)),
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Row(modifier = Modifier.fillMaxWidth()) {
            order.forEach { d ->
                Text(
                    modifier = Modifier.weight(1f).alpha(0.6f),
                    text = symbols[d].take(2),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
        val rows = (startOffset + days + 6) / 7
        for (row in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
                for (col in 0 until 7) {
                    val day = row * 7 + col - startOffset + 1
                    Box(
                        modifier = Modifier.weight(1f).fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (day in 1..days) {
                            Box(
                                modifier = if (day == today) {
                                    Modifier.background(MaterialTheme.colorScheme.primary, CircleShape).padding(horizontal = 5.dp, vertical = 1.dp)
                                } else Modifier,
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (day == today) MaterialTheme.colorScheme.onPrimary else androidx.compose.ui.graphics.Color.Unspecified,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun fmtStopwatch(ms: Long): String {
    val total = ms / 10
    val cs = total % 100
    val s = (total / 100) % 60
    val m = (total / 6000) % 60
    val h = total / 360000
    return if (h > 0) "%d:%02d:%02d.%02d".format(h, m, s, cs) else "%02d:%02d.%02d".format(m, s, cs)
}

/** Kronometre */
@Composable
fun CardState.StopwatchWidgetContent(cardId: String) {
    var running by remember { mutableStateOf(false) }
    var accumulated by remember { mutableLongStateOf(0L) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var shown by remember { mutableLongStateOf(0L) }
    LaunchedEffect(running) {
        while (running) {
            shown = accumulated + (System.currentTimeMillis() - startedAt)
            delay(50)
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = fmtStopwatch(shown),
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 1
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = {
                if (running) {
                    accumulated += System.currentTimeMillis() - startedAt
                    shown = accumulated
                    running = false
                } else {
                    startedAt = System.currentTimeMillis()
                    running = true
                }
            }) {
                Text(stringResource(if (running) R.string.home_widget_pause else R.string.home_widget_start))
            }
            TextButton(onClick = {
                running = false
                accumulated = 0L
                shown = 0L
            }) { Text(stringResource(R.string.home_widget_reset)) }
        }
    }
}

/** Geri sayım */
@Composable
fun CardState.CountdownWidgetContent(cardId: String) {
    var minutes by remember { mutableLongStateOf(25L) }
    var running by remember { mutableStateOf(false) }
    var endAt by remember { mutableLongStateOf(0L) }
    var left by remember { mutableLongStateOf(0L) }
    LaunchedEffect(running) {
        while (running) {
            left = (endAt - System.currentTimeMillis()).coerceAtLeast(0L)
            if (left == 0L) running = false
            delay(250)
        }
    }
    val shown = if (running || left > 0L) left else minutes * 60_000L
    val total = shown / 1000
    Column(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "%02d:%02d".format(total / 60, total % 60),
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 1
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!running) {
                TextButton(onClick = { minutes = (minutes - 5).coerceAtLeast(1); left = 0L }) { Text("-5") }
            }
            TextButton(onClick = {
                if (running) {
                    running = false
                    left = 0L
                } else {
                    endAt = System.currentTimeMillis() + minutes * 60_000L
                    left = minutes * 60_000L
                    running = true
                }
            }) {
                Text(stringResource(if (running) R.string.home_widget_stop else R.string.home_widget_start))
            }
            if (!running) {
                TextButton(onClick = { minutes = (minutes + 5).coerceAtMost(180); left = 0L }) { Text("+5") }
            }
        }
    }
}
