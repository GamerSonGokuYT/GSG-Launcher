package com.movtery.zalithlauncher.gsg

import android.content.Context
import android.view.WindowManager
import kotlin.math.roundToInt

/** GSG: ekranın güncel yenileme hızı (Hz). Alınamazsa 60. */
@Suppress("DEPRECATION")
fun currentRefreshRateHz(context: Context): Int = try {
    val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    wm.defaultDisplay.refreshRate.roundToInt().coerceIn(15, 240)
} catch (_: Throwable) {
    60
}
