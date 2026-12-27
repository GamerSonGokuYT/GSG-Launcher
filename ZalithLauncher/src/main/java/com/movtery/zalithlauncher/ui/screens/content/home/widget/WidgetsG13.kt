package com.movtery.zalithlauncher.ui.screens.content.home.widget

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.movtery.cardgrid.model.CardInteraction
import com.movtery.cardgrid.model.CardSizeClass
import com.movtery.cardgrid.model.CardState
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.gsg.GsgProfiles
import com.movtery.zalithlauncher.setting.GameSettings
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.setting.enums.GsgProfile
import com.movtery.zalithlauncher.ui.screens.content.home.server.LocalServerCardQuickPlay
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardManager
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardPingStatus
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardState
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardVersionMode
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardStatus
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.util.Locale
import kotlin.random.Random

/** GSG g13: 13 yeni widget (toplam 50). */

@Composable
private fun clockTick(key: Any) = produceState(0, key) {
    while (true) {
        delay(20_000L)
        value += 1
    }
}

// ------------------------------------------------------------ zaman ilerlemesi

@Composable
fun CardState.DayProgressWidgetContent(cardId: String) {
    val tick by clockTick(cardId)
    val f = remember(tick) {
        val n = LocalDateTime.now()
        (n.hour * 3600 + n.minute * 60 + n.second) / 86_400f
    }
    InfoTile(
        R.drawable.ic_schedule_outlined,
        stringResource(R.string.gsg_g13_widget_day_progress),
        "${(f * 100).toInt()}%",
        progress = f
    )
}

@Composable
fun CardState.WeekProgressWidgetContent(cardId: String) {
    val tick by clockTick(cardId)
    val f = remember(tick) {
        val n = LocalDateTime.now()
        val dayIndex = n.dayOfWeek.value - 1 // Pazartesi = 0
        (dayIndex * 86_400f + n.hour * 3600f + n.minute * 60f) / (7 * 86_400f)
    }
    InfoTile(
        R.drawable.ic_schedule_outlined,
        stringResource(R.string.gsg_g13_widget_week_progress),
        "${(f * 100).toInt()}%",
        progress = f
    )
}

@Composable
fun CardState.YearProgressWidgetContent(cardId: String) {
    val tick by clockTick(cardId)
    val data = remember(tick) {
        val d = LocalDate.now()
        val len = d.lengthOfYear()
        Triple(d.dayOfYear, len, d.dayOfYear / len.toFloat())
    }
    InfoTile(
        R.drawable.ic_schedule_outlined,
        stringResource(R.string.gsg_g13_widget_year_progress),
        "${(data.third * 100).toInt()}%",
        "${data.first} / ${data.second}",
        progress = data.third
    )
}

@Composable
fun CardState.WorldClockWidgetContent(cardId: String) {
    val tick by produceState(0, cardId) {
        while (true) {
            delay(10_000L)
            value += 1
        }
    }
    val text = remember(tick) {
        val n = ZonedDateTime.now(ZoneOffset.UTC)
        String.format(Locale.US, "%02d:%02d", n.hour, n.minute)
    }
    InfoTile(R.drawable.ic_public, stringResource(R.string.gsg_g13_widget_world_clock), text, "UTC")
}

// ------------------------------------------------------------ eğlence

@Composable
fun CardState.CoinWidgetContent(cardId: String) {
    var side by remember { mutableIntStateOf(-1) }
    InfoTile(
        iconRes = R.drawable.ic_shuffle,
        title = stringResource(R.string.gsg_g13_widget_coin),
        value = when (side) {
            0 -> stringResource(R.string.gsg_g13_coin_heads)
            1 -> stringResource(R.string.gsg_g13_coin_tails)
            else -> "?"
        },
        sub = stringResource(R.string.gsg_g13_widget_tap_hint),
        onClick = { side = Random.nextInt(2) }
    )
}

@Composable
fun CardState.MagicBallWidgetContent(cardId: String) {
    var answer by remember { mutableIntStateOf(-1) }
    val answers = listOf(
        R.string.gsg_g13_ball_yes,
        R.string.gsg_g13_ball_no,
        R.string.gsg_g13_ball_maybe,
        R.string.gsg_g13_ball_again,
        R.string.gsg_g13_ball_sure
    )
    InfoTile(
        iconRes = R.drawable.ic_help_outlined,
        title = stringResource(R.string.gsg_g13_widget_ball),
        value = if (answer < 0) "?" else stringResource(answers[answer]),
        sub = stringResource(R.string.gsg_g13_widget_tap_hint),
        onClick = { answer = Random.nextInt(answers.size) }
    )
}

// ------------------------------------------------------------ cihaz / launcher

@Composable
fun CardState.CpuWidgetContent(cardId: String) {
    val cores = remember { Runtime.getRuntime().availableProcessors() }
    val abi = remember { Build.SUPPORTED_ABIS.firstOrNull() ?: "?" }
    InfoTile(R.drawable.ic_info_filled, stringResource(R.string.gsg_g13_widget_cpu), stringResource(R.string.gsg_g13_cpu_cores, cores), abi)
}

@Composable
fun CardState.AndroidVersionWidgetContent(cardId: String) {
    InfoTile(
        R.drawable.ic_android_filled,
        stringResource(R.string.gsg_g13_widget_android),
        "Android ${Build.VERSION.RELEASE}",
        "API ${Build.VERSION.SDK_INT}"
    )
}

@Composable
fun CardState.BatteryTempWidgetContent(cardId: String) {
    val context = LocalContext.current
    val temp by produceState(Float.NaN, cardId) {
        while (true) {
            val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val raw = i?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE
            value = if (raw == Int.MIN_VALUE) Float.NaN else raw / 10f
            delay(15_000L)
        }
    }
    InfoTile(
        R.drawable.ic_android_filled,
        stringResource(R.string.gsg_g13_widget_battery_temp),
        if (temp.isNaN()) "—" else String.format(Locale.US, "%.1f °C", temp),
        progress = if (temp.isNaN()) null else ((temp - 20f) / 30f).coerceIn(0f, 1f)
    )
}

@Composable
fun CardState.LauncherVersionWidgetContent(cardId: String) {
    val context = LocalContext.current
    val name = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "?"
    }
    InfoTile(R.drawable.ic_info_filled, stringResource(R.string.gsg_g13_widget_launcher_version), name, "GSG Launcher")
}

// ------------------------------------------------------------ kısayol düğmeleri

@Composable
fun CardState.ProfileSwitchWidgetContent(cardId: String) {
    val current = GameSettings.gsgProfile.state
    InfoTile(
        iconRes = R.drawable.ic_rocket_launch_filled,
        title = stringResource(R.string.gsg_g10_profile_title),
        value = stringResource(current.textRes),
        sub = stringResource(R.string.gsg_g13_widget_tap_switch),
        onClick = {
            val next = when (current) {
                GsgProfile.LOW -> GsgProfile.BALANCED
                GsgProfile.BALANCED -> GsgProfile.HIGH
                GsgProfile.HIGH -> GsgProfile.LOW
                GsgProfile.CUSTOM -> GsgProfile.BALANCED
            }
            GameSettings.gsgProfile.save(next)
            GsgProfiles.apply(next)
        }
    )
}

@Composable
fun CardState.TouchToggleWidgetContent(cardId: String) {
    val on = LauncherSettings.gsgTouchEffect.state
    InfoTile(
        iconRes = R.drawable.ic_touch_app_filled,
        title = stringResource(R.string.gsg_g13_widget_touch),
        value = stringResource(if (on) R.string.gsg_g13_on else R.string.gsg_g13_off),
        sub = stringResource(R.string.gsg_g13_widget_tap_switch),
        onClick = { LauncherSettings.gsgTouchEffect.save(!on) }
    )
}

// ------------------------------------------------------------ sunucuya hızlı katılma

private fun quickJoin(card: ServerCardState, onQuickPlay: (com.movtery.zalithlauncher.game.version.installed.Version?, String) -> Unit) {
    val record = card.record
    when (record.versionMode) {
        ServerCardVersionMode.SPECIFIC -> {
            val available = card.versionStatus as? VersionCardStatus.Available
            onQuickPlay(available?.version?.takeIf { it.isValid() }, record.cardId)
        }
        ServerCardVersionMode.CURRENT -> onQuickPlay(null, record.cardId)
    }
}

/** Ana ekrandaki sunucu kartlarını tek dokunuşla katılma düğmeleri olarak listeler. */
@Composable
fun CardState.QuickJoinWidgetContent(cardId: String) {
    val cards by ServerCardManager.cards.collectAsStateWithLifecycle()
    val onQuickPlay = LocalServerCardQuickPlay.current
    val currentInteraction by rememberUpdatedState(interaction)
    val rows = when {
        sizeClass.height >= CardSizeClass.LARGE -> 5
        sizeClass.height >= CardSizeClass.MEDIUM -> 3
        else -> 1
    }
    val joinable = remember(cards) { cards.filter { it.record.quickLaunchEnabled } }
    Column(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = stringResource(R.string.gsg_g13_widget_quick_join),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.alpha(0.8f)
        )
        if (joinable.isEmpty()) {
            Text(
                text = stringResource(R.string.gsg_g10_widget_servers_empty),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.alpha(0.7f)
            )
        }
        joinable.take(rows).forEach { card ->
            val ping = card.ping
            val detail = when (ping) {
                is ServerCardPingStatus.Loaded -> {
                    val pl = ping.result.status.players
                    if (pl.online >= 0) (if (pl.max > 0) "${pl.online}/${pl.max}" else "${pl.online}") else "${ping.result.pingMs} ms"
                }
                is ServerCardPingStatus.Failed -> stringResource(R.string.gsg_g10_widget_servers_offline)
                else -> "…"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .widgetTap { if (currentInteraction == CardInteraction.Idle) quickJoin(card, onQuickPlay) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    painter = painterResource(R.drawable.ic_play_arrow_filled),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    modifier = Modifier.weight(1f),
                    text = card.record.name.ifBlank { card.record.cardId },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1
                )
            }
        }
    }
}
