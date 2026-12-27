package com.movtery.zalithlauncher.gsg

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.setting.LauncherSettings
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * GSG dokunma efekti: parmak basılıyken parmağın altında iOS "Liquid Glass" benzeri cam bir mercek
 * (şeffaf dolgu + parlak kenar + üstte ışık yansıması) belirir ve gezdirdiğin yolda kıvılcımlar saçılır.
 *
 * - Olayları tüketmez (Initial geçişinde yalnızca gözlemler); alttaki arayüz normal çalışır.
 * - Yalnızca çizim aşamasında çalışır; parmak kalkıp parçacıklar sönünce kare döngüsü durur.
 * - Pil tasarrufu / benchmark sırasında ([GsgPerfState.animatedPaused]) ve ayar kapalıyken çalışmaz.
 * - Üst sınır [MAX_PARTICLES] parçacık.
 */
private const val MAX_PARTICLES = 90
private const val LIFE_SECONDS = 0.7f

private class Spark(
    var x: Float, var y: Float,
    var vx: Float, var vy: Float,
    var life: Float, val size: Float,
    val tint: Int
)

@Composable
fun GsgTouchEffectLayer(content: @Composable () -> Unit) {
    val enabled = LauncherSettings.gsgTouchEffect.state
    val paused = GsgPerfState.animatedPaused
    val active = enabled && !paused

    val density = LocalDensity.current
    val sparks = remember { ArrayList<Spark>(MAX_PARTICLES) }
    var finger by remember { mutableStateOf<Offset?>(null) }
    var lens by remember { mutableStateOf(0f) }       // 0..1 mercek görünürlüğü
    var tick by remember { mutableIntStateOf(0) }     // yeniden çizim tetikleyici
    var lastPos by remember { mutableStateOf(Offset.Zero) }
    val activeNow by rememberUpdatedState(active)

    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val colors = remember(primary, tertiary) { listOf(Color.White, primary, tertiary) }

    // Kare döngüsü: parmak basma/kalkma geçişinde yeniden başlar; her şey sönünce kendiliğinden biter
    LaunchedEffect(finger != null, active) {
        if (!active) {
            sparks.clear(); lens = 0f
            return@LaunchedEffect
        }
        var last = 0L
        while (true) {
            val now: Long = androidx.compose.runtime.withFrameNanos { frameTimeNanos: Long -> frameTimeNanos }
            val dt = if (last == 0L) 0.016f else ((now - last) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            last = now
            val f = finger
            // mercek yaklaşma/sönme
            lens = if (f != null) (lens + dt * 8f).coerceAtMost(1f) else (lens - dt * 6f).coerceAtLeast(0f)
            // kıvılcım üretimi (parmak basılıyken)
            if (f != null && sparks.size < MAX_PARTICLES) {
                repeat(2) {
                    val ang = Random.nextFloat() * 6.2831855f
                    val sp = (30f + Random.nextFloat() * 90f) * density.density
                    val dy = 20f * density.density
                    val sz = (1.2f + Random.nextFloat() * 2.2f) * density.density
                    sparks.add(
                        Spark(
                            f.x, f.y, cos(ang) * sp, sin(ang) * sp - dy,
                            LIFE_SECONDS, sz,
                            Random.nextInt(colors.size)
                        )
                    )
                }
            }
            // parçacıkları ilerlet
            val it = sparks.iterator()
            val g = 160f * density.density
            while (it.hasNext()) {
                val s = it.next()
                s.life -= dt
                if (s.life <= 0f) { it.remove(); continue }
                s.vy += g * dt
                s.x += s.vx * dt
                s.y += s.vy * dt
            }
            tick++
            if (finger == null && sparks.isEmpty() && lens <= 0.01f) break
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val ev = awaitPointerEvent(PointerEventPass.Initial)
                        if (!activeNow) { finger = null; continue }
                        val p = ev.changes.firstOrNull { it.pressed }
                        finger = p?.position
                        if (p != null) lastPos = p.position
                    }
                }
            }
    ) {
        content()
        if (active) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                @Suppress("UNUSED_EXPRESSION") tick
                val f = finger
                // cam mercek
                if (f != null || lens > 0.01f) {
                    val c = f ?: lastPos
                    val r = 34.dp.toPx() * (0.7f + 0.3f * lens)
                    val a = lens
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to Color.White.copy(alpha = 0.20f * a),
                            0.75f to Color.White.copy(alpha = 0.07f * a),
                            1f to Color.White.copy(alpha = 0.16f * a),
                            center = c, radius = r
                        ),
                        radius = r, center = c
                    )
                    drawCircle(
                        brush = Brush.linearGradient(
                            0f to Color.White.copy(alpha = 0.85f * a),
                            0.5f to Color.White.copy(alpha = 0.10f * a),
                            1f to Color.White.copy(alpha = 0.45f * a),
                            start = Offset(c.x - r, c.y - r), end = Offset(c.x + r, c.y + r)
                        ),
                        radius = r, center = c, style = Stroke(width = 1.5.dp.toPx())
                    )
                    // üstte küçük ışık yansıması
                    drawCircle(
                        color = Color.White.copy(alpha = 0.55f * a),
                        radius = r * 0.16f,
                        center = Offset(c.x - r * 0.38f, c.y - r * 0.42f)
                    )
                }
                // kıvılcımlar
                for (s in sparks) {
                    val t = (s.life / LIFE_SECONDS).coerceIn(0f, 1f)
                    val col = colors[s.tint]
                    drawCircle(color = col.copy(alpha = 0.25f * t), radius = s.size * 2.6f, center = Offset(s.x, s.y))
                    drawCircle(color = col.copy(alpha = 0.95f * t), radius = s.size * t.coerceAtLeast(0.3f), center = Offset(s.x, s.y))
                }
            }
        }
    }
}
