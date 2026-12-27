package com.movtery.zalithlauncher.ui.screens.content.home.widget

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import com.movtery.zalithlauncher.gsg.GsgAlertDialog as AlertDialog
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.cardgrid.ui.CardAppearance
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.gsg.GsgPerfState

/**
 * GSG: widget başına görünüm ayarları. Hepsi HomeWidgetStore'da kart id'sine bağlı tutulur:
 *  opacity (0..100, kart yüzeyi), corner (dp, -1 = varsayılan), anim (0 yok, 1 belirme, 2 nabız, 3 süzülme).
 */
object WidgetAppearance {
    const val ANIM_NONE = 0
    const val ANIM_POP = 1
    const val ANIM_PULSE = 2
    const val ANIM_FLOAT = 3

    /** Kompozisyon içinde çağrılır; [HomeWidgetStore.revision] okunduğu için ayar değişince yeniden hesaplanır. */
    fun of(cardId: String): CardAppearance {
        @Suppress("UNUSED_VARIABLE") val rev = HomeWidgetStore.revision
        val opacity = HomeWidgetStore.getInt("opacity", cardId, 100).coerceIn(0, 100)
        val corner = HomeWidgetStore.getInt("corner", cardId, -1)
        return CardAppearance(alpha = opacity / 100f, cornerDp = corner.takeIf { it >= 0 }?.toFloat())
    }
}

/** Widget içeriğini seçilen animasyonla sarar. Pil tasarrufu/benchmark sırasında döngülü animasyonlar durur. */
@Composable
fun WidgetAnimated(cardId: String, content: @Composable () -> Unit) {
    val rev = HomeWidgetStore.revision
    val mode = remember(cardId, rev) { HomeWidgetStore.getInt("anim", cardId, WidgetAppearance.ANIM_NONE) }
    WidgetAnimMode(mode, content)
}

/**
 * Her widget için görünüm ayarları. İçeriği düzenlenebilen widget'larda [onEditContent] düğmesi de çıkar.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WidgetAppearanceDialog(cardId: String, onEditContent: (() -> Unit)?, onDismiss: () -> Unit) {
    var opacity by remember(cardId) { mutableIntStateOf(HomeWidgetStore.getInt("opacity", cardId, 100)) }
    var corner by remember(cardId) { mutableIntStateOf(HomeWidgetStore.getInt("corner", cardId, -1)) }
    var anim by remember(cardId) { mutableIntStateOf(HomeWidgetStore.getInt("anim", cardId, 0)) }
    val animNames = WidgetAnims.names
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.gsg_g10_appearance_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.gsg_g10_opacity, opacity), style = MaterialTheme.typography.labelLarge)
                Slider(
                    modifier = Modifier.fillMaxWidth(),
                    value = opacity.toFloat(),
                    onValueChange = { opacity = it.toInt(); HomeWidgetStore.putInt("opacity", cardId, opacity) },
                    valueRange = 0f..100f
                )
                Text(
                    if (corner < 0) stringResource(R.string.gsg_g10_corner_default)
                    else stringResource(R.string.gsg_g10_corner, corner),
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    modifier = Modifier.fillMaxWidth(),
                    value = (if (corner < 0) 28 else corner).toFloat(),
                    onValueChange = { corner = it.toInt(); HomeWidgetStore.putInt("corner", cardId, corner) },
                    valueRange = 0f..40f
                )
                Text(stringResource(R.string.gsg_g10_anim), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    animNames.forEachIndexed { i, res ->
                        FilterChip(
                            selected = anim == i,
                            onClick = { anim = i; HomeWidgetStore.putInt("anim", cardId, i) },
                            label = { Text(stringResource(res)) }
                        )
                    }
                }
                if (onEditContent != null) {
                    TextButton(onClick = onEditContent) { Text(stringResource(R.string.gsg_g10_edit_content)) }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.generic_done)) } },
        dismissButton = {
            TextButton(onClick = {
                opacity = 100; corner = -1; anim = 0
                HomeWidgetStore.putInt("opacity", cardId, 100)
                HomeWidgetStore.putInt("corner", cardId, -1)
                HomeWidgetStore.putInt("anim", cardId, 0)
            }) { Text(stringResource(R.string.generic_reset)) }
        }
    )
}
