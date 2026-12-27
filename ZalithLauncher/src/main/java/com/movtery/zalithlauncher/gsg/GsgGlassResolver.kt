package com.movtery.zalithlauncher.gsg

/** AUTO modu için cihaz özeti. */
data class GsgDeviceProfile(
    val totalRamMb: Int,
    val memoryClassMb: Int,
    val sdkInt: Int,
    val isLowRamDevice: Boolean,
    val cpuCores: Int,
)

/**
 * AUTO karar mekanizması.
 *
 * - Puan cihaz özelliklerinden hesaplanır ve ilk çözümde saklanır; her açılışta yeniden
 *   değerlendirilse bile "ölü bölge" (histerezis) sayesinde önceki karar ancak puan
 *   eşikten [HYSTERESIS] kadar uzaklaşırsa değişir. Böylece mod sürekli gidip gelmez.
 * - Pil tasarrufu açıkken geçici olarak Lite uygulanır (kalıcı karar değiştirilmez).
 */
object GsgGlassResolver {
    const val FULL_THRESHOLD = 60
    const val HYSTERESIS = 8

    fun score(p: GsgDeviceProfile): Int {
        var s = 0
        s += when {
            p.totalRamMb >= 10_000 -> 40
            p.totalRamMb >= 7_000 -> 30
            p.totalRamMb >= 5_000 -> 18
            p.totalRamMb >= 3_500 -> 8
            else -> 0
        }
        s += when {
            p.memoryClassMb >= 512 -> 20
            p.memoryClassMb >= 384 -> 15
            p.memoryClassMb >= 256 -> 8
            else -> 0
        }
        s += if (p.sdkInt >= 31) 15 else if (p.sdkInt >= 29) 6 else 0
        s += if (p.cpuCores >= 8) 15 else if (p.cpuCores >= 6) 8 else 0
        s += 10 // taban: arm64 hedef cihazlar
        if (p.isLowRamDevice) s -= 40
        return s.coerceIn(0, 100)
    }

    /**
     * @param previous daha önce kaydedilmiş AUTO kararı (null: ilk kez)
     * @return Lite veya Full (asla AUTO döndürmez)
     */
    fun resolveAuto(p: GsgDeviceProfile, previous: GsgGlassMode?): GsgGlassMode {
        val s = score(p)
        return when (previous) {
            GsgGlassMode.FULL -> if (s < FULL_THRESHOLD - HYSTERESIS) GsgGlassMode.LITE else GsgGlassMode.FULL
            GsgGlassMode.LITE -> if (s >= FULL_THRESHOLD + HYSTERESIS) GsgGlassMode.FULL else GsgGlassMode.LITE
            else -> if (s >= FULL_THRESHOLD) GsgGlassMode.FULL else GsgGlassMode.LITE
        }
    }

    fun effective(
        selected: GsgGlassMode,
        autoDecision: GsgGlassMode,
        powerSave: Boolean,
    ): GsgGlassMode {
        val base = if (selected == GsgGlassMode.AUTO) autoDecision else selected
        return if (selected == GsgGlassMode.AUTO && powerSave) GsgGlassMode.LITE else base
    }

    /** Lite modunda blur yarıçapı sınırlanır; Full modda kullanıcı değeri aynen kullanılır. */
    fun effectiveBlur(userBlur: Int, mode: GsgGlassMode): Int =
        if (mode == GsgGlassMode.LITE) userBlur.coerceAtMost(LITE_MAX_BLUR) else userBlur

    const val LITE_MAX_BLUR = 8
}
