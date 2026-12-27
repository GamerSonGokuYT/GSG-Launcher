package com.movtery.zalithlauncher.gsg

import com.movtery.zalithlauncher.setting.launcherMMKV
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * GSG: sürüm başına son bilinen "güncellemesi olan mod sayısı". Mod ekranındaki sessiz kontrol yazar,
 * ana ekrandaki widget okur. Değer ağ kontrolünün sonucudur; mod ekranı açılınca yenilenir.
 */
object GsgModUpdateCache {
    private fun key(version: String) = "gsgModUpd_$version"
    private val _revision = MutableStateFlow(0)
    val revision: StateFlow<Int> get() = _revision

    fun put(version: String, count: Int) {
        launcherMMKV().putString(key(version), "$count|${System.currentTimeMillis()}").apply()
        _revision.value = _revision.value + 1
    }

    /** @return (sayı, zaman ms) ya da hiç kontrol edilmediyse null */
    fun get(version: String): Pair<Int, Long>? {
        val raw = launcherMMKV().getString(key(version), null) ?: return null
        val p = raw.split("|")
        val c = p.getOrNull(0)?.toIntOrNull() ?: return null
        val t = p.getOrNull(1)?.toLongOrNull() ?: 0L
        return c to t
    }
}
