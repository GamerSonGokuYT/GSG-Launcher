package com.movtery.zalithlauncher.gsg

import android.content.Context
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.game.crash_analysis.CrashAction
import com.movtery.zalithlauncher.game.crash_analysis.CrashContext
import com.movtery.zalithlauncher.game.crash_analysis.CrashTip
import com.movtery.zalithlauncher.game.crash_analysis.Severity
import com.movtery.zalithlauncher.game.version.installed.VersionsManager
import com.movtery.zalithlauncher.game.version.mod.DISABLED_MOD_SUFFIX
import com.movtery.zalithlauncher.setting.GameSettings
import com.movtery.zalithlauncher.utils.platform.getAutoRamAllocation
import com.movtery.zalithlauncher.utils.platform.getMaxMemoryForSettings
import com.movtery.zalithlauncher.utils.platform.getTotalMemory
import org.json.JSONObject
import java.io.File

/**
 * GSG: çökme günlüğünden RAM kaynaklı sorunları ve uyumsuz/şüpheli modları algılar,
 * tek dokunuşla uygulanabilir öneriler üretir. Hiçbir şeyi kendiliğinden değiştirmez;
 * değişiklik yalnızca kullanıcı düğmeye basınca yapılır.
 */
object GsgCrashAdvisor {
    private val IGNORED_IDS = setOf(
        "minecraft", "java", "fabricloader", "fabric", "forge", "neoforge", "quilt_loader", "quilt",
        "mixinextras", "mixin", "mod", "loader", "main", "client", "server"
    )
    private val MOD_LEVEL_HINTS = listOf(
        "mixin", "unmet dependency", "missing dependency", "requires version", "incompatible modset",
        "modresolutionexception", "mod resolution failed", "could not execute entrypoint",
        "incompatible mod", "missing mods", "requires any version"
    )
    private val ERRORISH = listOf(
        "exception", "error", "mixin", "requires", "incompatible", "failed", "missing", "conflict", "unmet"
    )

    private fun round256(v: Int) = (v / 256) * 256

    fun advise(context: Context, ctx: CrashContext): List<CrashTip> {
        val tips = mutableListOf<CrashTip>()
        val log = ctx.logContent
        val lower = log.lowercase()
        val alloc = ctx.allocatedRamMb
        val maxRam = getMaxMemoryForSettings(context)
        val totalMb = (getTotalMemory(context) / (1024L * 1024L)).toInt()

        val heap = log.contains("OutOfMemoryError: Java heap space") || log.contains("GC overhead limit exceeded")
        val reserve = log.contains("Could not reserve enough space")
        val killed = ctx.exitCode == 137 || ctx.exitCode == 134

        if (heap && alloc > 0) {
            if (alloc < maxRam - 256) {
                val target = round256(minOf(maxRam, maxOf(alloc + 1024, alloc * 3 / 2)))
                tips += CrashTip(
                    Severity.ERROR,
                    context.getString(R.string.gsg_g10_ram_low_title),
                    context.getString(R.string.gsg_g10_ram_low_desc, alloc, maxRam),
                    context.getString(R.string.gsg_g10_ram_suggest, target),
                    CrashAction.SET_RAM, target.toString(),
                    context.getString(R.string.gsg_g10_btn_set_ram, target)
                )
            } else {
                tips += CrashTip(
                    Severity.WARNING,
                    context.getString(R.string.gsg_g10_ram_maxed_title),
                    context.getString(R.string.gsg_g10_ram_maxed_desc, alloc, maxRam),
                    context.getString(R.string.gsg_g10_ram_maxed_sol)
                )
            }
        } else if (reserve || (killed && totalMb > 0 && alloc * 100 > totalMb * 55)) {
            val auto = getAutoRamAllocation(context)
            val target = round256(maxOf(1024, minOf(alloc * 3 / 4, maxOf(auto, 1024))))
            if (alloc > 0 && target < alloc) {
                tips += CrashTip(
                    Severity.ERROR,
                    context.getString(R.string.gsg_g10_ram_high_title),
                    context.getString(R.string.gsg_g10_ram_high_desc, alloc, totalMb),
                    context.getString(R.string.gsg_g10_ram_suggest, target),
                    CrashAction.SET_RAM, target.toString(),
                    context.getString(R.string.gsg_g10_btn_set_ram, target)
                )
            }
            if (!GameSettings.autoRamAllocation.getValue()) {
                tips += CrashTip(
                    Severity.INFO,
                    context.getString(R.string.gsg_g10_auto_ram_title),
                    context.getString(R.string.gsg_g10_auto_ram_desc),
                    context.getString(R.string.gsg_g10_auto_ram_sol),
                    CrashAction.AUTO_RAM, "",
                    context.getString(R.string.gsg_g10_btn_auto_ram)
                )
            }
        }

        // Uyumsuz / şüpheli mod tespiti
        if (MOD_LEVEL_HINTS.any { lower.contains(it) } && ctx.mods.isNotEmpty()) {
            val errorLines = lower.lineSequence().filter { line -> ERRORISH.any { line.contains(it) } }.toList()
            val suspects = ctx.mods
                .filter { it.fileName.isNotBlank() && it.id.length >= 4 && it.id.lowercase() !in IGNORED_IDS }
                .mapNotNull { mod ->
                    val re = Regex("(?<![a-z0-9])" + Regex.escape(mod.id.lowercase()) + "(?![a-z0-9])")
                    val hits = errorLines.count { re.containsMatchIn(it) }
                    if (hits > 0) mod to hits else null
                }
                .sortedByDescending { it.second }
                .take(5)
                .map { it.first }
                .filter { File(File(ctx.gameHome, "mods"), it.fileName).isFile }
            if (suspects.isNotEmpty()) {
                val names = suspects.joinToString(", ") { it.name }
                tips += CrashTip(
                    Severity.WARNING,
                    context.getString(R.string.gsg_g10_suspect_title),
                    context.getString(R.string.gsg_g10_suspect_desc, names),
                    context.getString(R.string.gsg_g10_suspect_sol),
                    CrashAction.DISABLE_MODS, suspects.joinToString("|") { it.fileName },
                    context.getString(R.string.gsg_g10_btn_disable_mods, suspects.size)
                )
            }
        }
        return tips
    }

    /** @return işlem başarılıysa true */
    fun apply(ctx: CrashContext, tip: CrashTip): Boolean = runCatching {
        when (tip.action) {
            CrashAction.SET_RAM -> {
                val n = tip.actionArg.toInt()
                GameSettings.ramAllocation.save(n)
                updateVersionRam(ctx.gameHome, n)
                true
            }
            CrashAction.AUTO_RAM -> {
                GameSettings.autoRamAllocation.save(true)
                // sürümün kendi RAM değeri varsa otomatik ayarı ezmesin
                updateVersionRam(ctx.gameHome, -1)
                true
            }
            CrashAction.DISABLE_MODS -> {
                val dir = File(ctx.gameHome, "mods")
                var ok = false
                tip.actionArg.split("|").filter { it.isNotBlank() && !it.contains('/') && !it.contains("..") }.forEach { name ->
                    val f = File(dir, name)
                    if (f.isFile && f.renameTo(File(dir, name + DISABLED_MOD_SUFFIX))) ok = true
                }
                ok
            }
            CrashAction.NONE -> false
        }
    }.getOrDefault(false)

    /**
     * Çöken sürümün RAM değerini günceller ([newRam] = -1: sürümün kendi değerini kaldır).
     * Yalnızca sürümün kendi RAM değeri (>= 256) varsa dokunur.
     */
    private fun updateVersionRam(gameHome: String, newRam: Int) {
        if (gameHome.isBlank()) return
        val home = File(gameHome).absoluteFile
        var matched = false
        runCatching {
            VersionsManager.versions.value
                .filter { it.getGameDir().absoluteFile == home }
                .forEach { v ->
                    matched = true
                    val cfg = v.getVersionConfig()
                    if (cfg.ramAllocation >= 256) {
                        cfg.ramAllocation = newRam
                        cfg.save()
                    }
                }
        }
        if (matched) return
        // sürüm listesi yüklü değilse: yalıtılmış sürümde gameHome sürüm klasörüdür
        runCatching {
            val f = File(com.movtery.zalithlauncher.game.version.installed.getZalithVersionPath(home), "version.config")
            if (f.isFile) {
                val json = JSONObject(f.readText())
                if (json.optInt("ramAllocation", -1) >= 256) {
                    json.put("ramAllocation", newRam)
                    f.writeText(json.toString())
                }
            }
        }
    }
}
