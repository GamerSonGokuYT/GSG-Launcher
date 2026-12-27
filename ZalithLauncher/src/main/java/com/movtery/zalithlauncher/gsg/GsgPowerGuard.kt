package com.movtery.zalithlauncher.gsg

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.widget.Toast
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.bridge.ZLBridge
import com.movtery.zalithlauncher.setting.GameSettings
import com.movtery.zalithlauncher.setting.RendererSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * GSG: ısınma koruması ve pil tasarruf modu.
 *  - Oyunda: ısı yüksekse / pil azsa FPS sınırı [THROTTLE_FPS]'e düşer, durum düzelince kullanıcının değeri geri gelir.
 *  - Başlatıcıda: pil azsa animasyonlu arka plan (video/GIF) durur.
 * Her iki özellik de ayarlardan kapalıyken hiçbir şey yapmaz.
 */
object GsgPowerGuard {
    const val THROTTLE_FPS = 30
    private const val TEMP_HOT_TENTHS = 430   // 43.0 °C
    private const val TEMP_COOL_TENTHS = 410  // 41.0 °C
    private const val LOW_BATTERY_PCT = 20

    private fun battery(context: Context): Intent? =
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

    private fun batteryPct(i: Intent?): Int {
        i ?: return 100
        val level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        return if (level < 0 || scale <= 0) 100 else level * 100 / scale
    }

    private fun isCharging(i: Intent?): Boolean {
        val s = i?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: return false
        return s == BatteryManager.BATTERY_STATUS_CHARGING || s == BatteryManager.BATTERY_STATUS_FULL
    }

    private fun thermalStatus(context: Context): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching { (context.getSystemService(Context.POWER_SERVICE) as PowerManager).currentThermalStatus }.getOrDefault(0)
        } else 0

    /** Pil tasarrufu gerekli mi (ayar açıksa)? */
    fun batterySaverNeeded(context: Context): Boolean {
        if (!GameSettings.gsgBatterySaver.getValue()) return false
        val i = battery(context)
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return (batteryPct(i) <= LOW_BATTERY_PCT && !isCharging(i)) || pm.isPowerSaveMode
    }

    /**
     * Oyun sırasında çağrılır. Dönen iş, [scope] iptal edilene kadar 5 sn'de bir kontrol eder.
     * [activity] yalnızca Context ve Toast için kullanılır.
     */
    fun startInGame(context: Context, scope: CoroutineScope) {
        scope.launch {
            var throttled = false
            while (isActive) {
                delay(5000)
                val wantThermal = GameSettings.gsgThermalGuard.getValue()
                val i = battery(context)
                val temp = i?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
                val thermal = thermalStatus(context)
                val hot = wantThermal && (thermal >= 3 || temp >= TEMP_HOT_TENTHS)
                val cooled = !wantThermal || (thermal < 2 && temp < TEMP_COOL_TENTHS)
                val lowBattery = batterySaverNeeded(context)

                val shouldThrottle = if (throttled) !(cooled && !lowBattery) else (hot || lowBattery)
                if (shouldThrottle == throttled) continue
                throttled = shouldThrottle

                val userLimit = if (RendererSettings.fpsLimitEnabled.getValue()) RendererSettings.fpsLimit.getValue() else 0
                val fps = if (throttled) {
                    if (userLimit in 1 until THROTTLE_FPS) userLimit else THROTTLE_FPS
                } else userLimit
                ZLBridge.fpsLimitSet(fps)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        context.getString(
                            if (throttled) {
                                if (lowBattery && !hot) R.string.gsg_g10_toast_battery_on else R.string.gsg_g10_toast_thermal_on
                            } else R.string.gsg_g10_toast_off,
                            THROTTLE_FPS
                        ),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    /** Başlatıcıda pil durumuna göre animasyonlu arka planı durdurur. */
    class LauncherWatcher(private val context: Context) : DefaultLifecycleObserver {
        private val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                GsgPerfState.batterySaverActive = batterySaverNeeded(context)
            }
        }
        private var registered = false

        override fun onStart(owner: LifecycleOwner) {
            val f = IntentFilter().apply {
                addAction(Intent.ACTION_BATTERY_CHANGED)
                addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
            }
            context.registerReceiver(receiver, f)
            registered = true
            GsgPerfState.batterySaverActive = batterySaverNeeded(context)
        }

        override fun onStop(owner: LifecycleOwner) {
            if (registered) runCatching { context.unregisterReceiver(receiver) }
            registered = false
        }
    }
}
