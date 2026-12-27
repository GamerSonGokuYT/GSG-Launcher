package com.movtery.zalithlauncher.ui.screens.content.home.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.cardgrid.model.CardInteraction
import com.movtery.cardgrid.model.CardSizeClass
import com.movtery.cardgrid.model.CardState
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.gsg.GsgModUpdateCache
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardManager
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardPingStatus

/** GSG: geçerli sürüm için son bilinen mod güncelleme sayısı (mod ekranı kontrol ettikçe güncellenir). */
@Composable
fun CardState.ModUpdatesWidgetContent(cardId: String) {
    val nav = LocalHomeWidgetNav.current
    val current by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val rev by GsgModUpdateCache.revision.collectAsStateWithLifecycle()
    val name = current?.getVersionName()
    val info = remember(name, rev) { name?.let { GsgModUpdateCache.get(it) } }
    val value = when {
        name == null -> "–"
        info == null -> "?"
        else -> info.first.toString()
    }
    val sub = when {
        name == null -> null
        info == null -> stringResource(R.string.gsg_g10_widget_mod_updates_unknown)
        info.first == 0 -> stringResource(R.string.gsg_g10_widget_mod_updates_none)
        else -> stringResource(R.string.gsg_g10_widget_mod_updates_some, info.first)
    }
    InfoTile(
        R.drawable.ic_download,
        stringResource(R.string.gsg_g10_widget_mod_updates),
        value,
        sub = sub,
        onClick = nav.toVersionSettings
    )
}

/** GSG: ana ekrandaki sunucu kartlarının durumunu tek listede gösterir; dokununca hepsini yeniler. */
@Composable
fun CardState.ServerListWidgetContent(cardId: String) {
    val cards by ServerCardManager.cards.collectAsStateWithLifecycle()
    val currentInteraction by rememberUpdatedState(interaction)
    LaunchedEffect(cards.size) {
        cards.forEach { ServerCardManager.refresh(it.record.cardId) }
    }
    val rows = when {
        sizeClass.height >= CardSizeClass.LARGE -> 6
        sizeClass.height >= CardSizeClass.MEDIUM -> 4
        else -> 2
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widgetTap {
                if (currentInteraction == CardInteraction.Idle) {
                    ServerCardManager.cards.value.forEach { ServerCardManager.refresh(it.record.cardId, manual = true) }
                }
            }
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(R.string.gsg_g10_widget_servers),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.alpha(0.8f)
        )
        if (cards.isEmpty()) {
            Text(
                text = stringResource(R.string.gsg_g10_widget_servers_empty),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.alpha(0.7f)
            )
        }
        cards.take(rows).forEach { card ->
            val ping = card.ping
            val dot = when (ping) {
                is ServerCardPingStatus.Loaded -> Color(0xFF3DDC84)
                is ServerCardPingStatus.Failed -> Color(0xFFE5484D)
                else -> Color(0xFF9AA0A6)
            }
            val detail = when (ping) {
                is ServerCardPingStatus.Loaded -> {
                    val pl = ping.result.status.players
                    val players = if (pl.online >= 0) (if (pl.max > 0) "${pl.online}/${pl.max}" else "${pl.online}") else "?"
                    "$players · ${ping.result.pingMs} ms"
                }
                is ServerCardPingStatus.Failed -> stringResource(R.string.gsg_g10_widget_servers_offline)
                else -> "…"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                androidx.compose.foundation.layout.Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(dot))
                Text(
                    modifier = Modifier.weight(1f),
                    text = card.record.name.ifBlank { card.record.cardId },
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    modifier = Modifier.alpha(0.8f)
                )
            }
        }
    }
}
