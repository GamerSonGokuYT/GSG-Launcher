package com.movtery.zalithlauncher.ui.screens.content.home.widget

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.gsg.GsgPerfState

/**
 * GSG: widget animasyonları. Mod numarası = [names] sırası; HomeWidgetStore'da "anim_<kartId>" olarak saklanır.
 * 0 yok, 1 belirme, 2 nabız, 3 süzülme (g10) — 4.. yeni (g13).
 * Döngülü animasyonlar pil tasarrufu/benchmark sırasında ([GsgPerfState.animatedPaused]) durur.
 */
object WidgetAnims {
    const val NONE = 0
    const val POP = 1
    const val PULSE = 2
    const val FLOAT = 3
    const val HEARTBEAT = 4
    const val SHIMMER = 5
    const val WOBBLE = 6
    const val GLOW = 7
    const val SLIDE = 8
    const val FLIP = 9
    const val BREATHE = 10

    val names: List<Int> = listOf(
        R.string.gsg_g10_anim_none,
        R.string.gsg_g10_anim_pop,
        R.string.gsg_g10_anim_pulse,
        R.string.gsg_g10_anim_float,
        R.string.gsg_g13_anim_heartbeat,
        R.string.gsg_g13_anim_shimmer,
        R.string.gsg_g13_anim_wobble,
        R.string.gsg_g13_anim_glow,
        R.string.gsg_g13_anim_slide,
        R.string.gsg_g13_anim_flip,
        R.string.gsg_g13_anim_breathe
    )
}

/** İçeriği verilen animasyon moduyla sarar. */
@Composable
fun WidgetAnimMode(mode: Int, content: @Composable () -> Unit) {
    val paused = GsgPerfState.animatedPaused
    when (mode) {
        WidgetAnims.POP, WidgetAnims.SLIDE, WidgetAnims.FLIP -> OneShotWrap(mode, content)
        WidgetAnims.PULSE, WidgetAnims.FLOAT, WidgetAnims.HEARTBEAT, WidgetAnims.SHIMMER,
        WidgetAnims.WOBBLE, WidgetAnims.GLOW, WidgetAnims.BREATHE ->
            if (paused) content() else LoopWrap(mode, content)
        else -> content()
    }
}

@Composable
private fun OneShotWrap(mode: Int, content: @Composable () -> Unit) {
    val p = remember { Animatable(0f) }
    val density = LocalDensity.current
    LaunchedEffect(Unit) { p.animateTo(1f, tween(if (mode == WidgetAnims.FLIP) 650 else 480, easing = FastOutSlowInEasing)) }
    val slidePx = with(density) { 40.dp.toPx() }
    Box(
        Modifier.fillMaxSize().graphicsLayer {
            val v = p.value
            when (mode) {
                WidgetAnims.POP -> {
                    alpha = v
                    scaleX = 0.85f + 0.15f * v
                    scaleY = 0.85f + 0.15f * v
                }
                WidgetAnims.SLIDE -> {
                    alpha = v
                    translationY = (1f - v) * slidePx
                }
                else -> {
                    cameraDistance = 12f * density.density
                    rotationY = (1f - v) * 90f
                    alpha = (v * 2f).coerceAtMost(1f)
                }
            }
        }
    ) { content() }
}

@Composable
private fun LoopWrap(mode: Int, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val primary = MaterialTheme.colorScheme.primary
    val t = rememberInfiniteTransition(label = "gsgWidgetAnim")
    // yansıtmalı (ileri-geri) 0..1
    val rev by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(if (mode == WidgetAnims.BREATHE) 2000 else if (mode == WidgetAnims.WOBBLE) 900 else 1600,
                easing = if (mode == WidgetAnims.WOBBLE || mode == WidgetAnims.BREATHE) FastOutSlowInEasing else LinearEasing),
            RepeatMode.Reverse
        ),
        label = "gsgRev"
    )
    // baştan başlayan 0..1 (parıltı)
    val sweep by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "gsgSweep"
    )
    // çift atım için 1.5 sn'lik doğrusal döngü
    val cycle by t.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "gsgBeat"
    )
    val beat = (bump(cycle, 0.10f, 0.10f) + bump(cycle, 0.32f, 0.12f)).coerceAtMost(1f)
    val base = Modifier.fillMaxSize()
    val mod = when (mode) {
        WidgetAnims.PULSE -> base.graphicsLayer {
            val s = 1f + 0.04f * rev
            scaleX = s
            scaleY = s
        }
        WidgetAnims.FLOAT -> base.graphicsLayer { translationY = with(density) { (-4.dp).toPx() } * rev }
        WidgetAnims.HEARTBEAT -> base.graphicsLayer {
            val s = 1f + 0.06f * beat
            scaleX = s
            scaleY = s
        }
        WidgetAnims.WOBBLE -> base.graphicsLayer { rotationZ = (rev - 0.5f) * 3.2f }
        WidgetAnims.BREATHE -> base.graphicsLayer { alpha = 0.72f + 0.28f * rev }
        WidgetAnims.SHIMMER -> base.drawWithContent {
            drawContent()
            val w = size.width
            val x = -w * 0.5f + sweep * w * 2f
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.22f), Color.Transparent),
                    start = Offset(x, 0f),
                    end = Offset(x + w * 0.5f, size.height * 0.5f)
                )
            )
        }
        WidgetAnims.GLOW -> base.drawWithContent {
            drawContent()
            val stroke = 3.dp.toPx()
            drawRoundRect(
                color = primary.copy(alpha = 0.15f + 0.55f * rev),
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(size.width - stroke, size.height - stroke),
                cornerRadius = CornerRadius(26.dp.toPx()),
                style = Stroke(width = stroke)
            )
        }
        else -> base
    }
    Box(mod) { content() }
}

/** [c] merkezli, [w] yarı genişlikli üçgen tümsek (0..1). */
private fun bump(x: Float, c: Float, w: Float): Float = (1f - kotlin.math.abs(x - c) / w).coerceAtLeast(0f)
