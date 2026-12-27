package com.movtery.zalithlauncher.gsg

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * GSG: performans için küresel bayraklar.
 * [pauseAnimatedBackground] true iken video/GIF arka planlar durdurulur (ör. GPU benchmark sırasında,
 * ölçümün arka plan çözme ve cam işleme yüzünden bozulmaması için).
 */
object GsgPerfState {
    var pauseAnimatedBackground by mutableStateOf(false)

    /** Pil tasarruf modu etkin (bkz. GsgPowerGuard) */
    var batterySaverActive by mutableStateOf(false)

    /** Animasyonlu arka planlar/widget'lar durdurulmalı mı */
    val animatedPaused: Boolean get() = pauseAnimatedBackground || batterySaverActive
}
