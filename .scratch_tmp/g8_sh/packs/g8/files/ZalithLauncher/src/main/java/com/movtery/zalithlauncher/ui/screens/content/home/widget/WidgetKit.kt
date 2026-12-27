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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.cardgrid.model.CardInteraction
import com.movtery.cardgrid.model.CardSizeClass
import com.movtery.cardgrid.model.CardState
import com.movtery.zalithlauncher.R

/**
 * GSG: ana ekran widget'larının başlatıcı içi gezinme kısayolları.
 * LauncherScreen tarafından sağlanır; sağlanmadıysa hiçbir şey yapmaz.
 */
class HomeWidgetNav(
    val toAccount: () -> Unit = {},
    val toVersions: () -> Unit = {},
    val toVersionSettings: () -> Unit = {},
    val toSettings: () -> Unit = {},
    val toDownload: () -> Unit = {},
    val toRecordings: () -> Unit = {},
    val toStats: () -> Unit = {}
)

val LocalHomeWidgetNav = staticCompositionLocalOf { HomeWidgetNav() }

/**
 * Basit bilgi karosu: üstte ikon + başlık, ortada büyük değer, altında alt metin ve isteğe bağlı ilerleme.
 * [onClick] verilirse dokunuş çalışır (uzun basma ayarlama hareketi bozulmaz).
 */
@Composable
internal fun CardState.InfoTile(
    iconRes: Int,
    title: String,
    value: String,
    sub: String? = null,
    progress: Float? = null,
    onClick: (() -> Unit)? = null
) {
    val currentInteraction by rememberUpdatedState(interaction)
    val currentClick by rememberUpdatedState(onClick)
    val large = sizeClass.height >= CardSizeClass.MEDIUM
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (onClick != null) {
                    Modifier.widgetTap { if (currentInteraction == CardInteraction.Idle) currentClick?.invoke() }
                } else Modifier
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                modifier = Modifier.size(18.dp),
                painter = painterResource(iconRes),
                contentDescription = null
            )
            Text(
                modifier = Modifier.alpha(0.8f),
                text = title,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = value,
            style = if (large) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
            maxLines = 2,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis
        )
        if (progress != null) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                progress = { progress.coerceIn(0f, 1f) }
            )
        }
        if (sub != null && sizeClass.height >= CardSizeClass.SMALL) {
            Text(
                modifier = Modifier.alpha(0.7f),
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Süreyi (ms) "2s 5dk" biçiminde yazar (mevcut play_time_* dizgeleriyle). */
@Composable
internal fun formatDurationMs(ms: Long): String {
    val context = LocalContext.current
    val totalMinutes = (ms / 60_000L).toInt()
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) context.getString(R.string.play_time_hours_minutes, hours, minutes)
    else context.getString(R.string.play_time_minutes, minutes)
}
