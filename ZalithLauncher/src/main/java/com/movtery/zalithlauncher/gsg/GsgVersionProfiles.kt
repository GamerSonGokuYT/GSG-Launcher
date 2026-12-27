package com.movtery.zalithlauncher.gsg

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.GameSettings
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.setting.RendererSettings
import com.movtery.zalithlauncher.setting.enums.GsgProfile
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.ListSettingsCard
import com.tencent.mmkv.MMKV
import org.json.JSONObject

/**
 * GSG: sürüme özel performans profili.
 * Bir sürüme profil atanırsa o sürüm başlatılırken profil uygulanır; ondan önceki genel ayarlar
 * (FPS sınırı, RAM otomasyonu, büyük çekirdek, ısınma/pil koruması, canlı cam) bir kez saklanır ve
 * profili olmayan bir sürüm başlatılınca geri yüklenir. Böylece profil yalnızca o sürüme ait kalır.
 */
object GsgVersionProfiles {
    private const val BASELINE = "__baseline__"
    private val mmkv: MMKV by lazy { MMKV.mmkvWithID("gsg_version_profiles") }

    fun get(versionName: String): GsgProfile? {
        val n = mmkv.decodeString("p_$versionName", null) ?: return null
        return GsgProfile.entries.firstOrNull { it.name == n && it != GsgProfile.CUSTOM }
    }

    fun set(versionName: String, profile: GsgProfile?) {
        if (profile == null || profile == GsgProfile.CUSTOM) mmkv.removeValueForKey("p_$versionName")
        else mmkv.encode("p_$versionName", profile.name)
    }

    private fun snapshot(): String = JSONObject()
        .put("fpsOn", RendererSettings.fpsLimitEnabled.getValue())
        .put("fps", RendererSettings.fpsLimit.getValue())
        .put("ram", GameSettings.autoRamAllocation.getValue())
        .put("big", GameSettings.forceBigCore.getValue())
        .put("thermal", GameSettings.gsgThermalGuard.getValue())
        .put("saver", GameSettings.gsgBatterySaver.getValue())
        .put("glass", LauncherSettings.gsgLiveGlass.getValue())
        .toString()

    private fun restore(json: String) {
        val o = runCatching { JSONObject(json) }.getOrNull() ?: return
        if (o.has("fpsOn")) RendererSettings.fpsLimitEnabled.save(o.getBoolean("fpsOn"))
        if (o.has("fps")) RendererSettings.fpsLimit.save(o.getInt("fps"))
        if (o.has("ram")) GameSettings.autoRamAllocation.save(o.getBoolean("ram"))
        if (o.has("big")) GameSettings.forceBigCore.save(o.getBoolean("big"))
        if (o.has("thermal")) GameSettings.gsgThermalGuard.save(o.getBoolean("thermal"))
        if (o.has("saver")) GameSettings.gsgBatterySaver.save(o.getBoolean("saver"))
        if (o.has("glass")) LauncherSettings.gsgLiveGlass.save(o.getBoolean("glass"))
    }

    /** Oyun başlatılmadan hemen önce çağrılır. */
    fun beforeLaunch(versionName: String?) {
        val profile = versionName?.let(::get)
        val hasBaseline = mmkv.containsKey(BASELINE)
        if (profile != null) {
            if (!hasBaseline) mmkv.encode(BASELINE, snapshot())
            GsgProfiles.apply(profile)
        } else if (hasBaseline) {
            restore(mmkv.decodeString(BASELINE, "") ?: "")
            mmkv.removeValueForKey(BASELINE)
        }
    }
}

private class ProfOpt(val id: String, val textRes: Int)

/** Sürüm ayarları ekranındaki "bu sürüm için profil" kartı. */
@Composable
fun GsgVersionProfileCard(versionName: String, position: CardPosition) {
    val items = listOf(
        ProfOpt("", R.string.gsg_g13_vprofile_global),
        ProfOpt(GsgProfile.LOW.name, R.string.gsg_g10_profile_low),
        ProfOpt(GsgProfile.BALANCED.name, R.string.gsg_g10_profile_balanced),
        ProfOpt(GsgProfile.HIGH.name, R.string.gsg_g10_profile_high)
    )
    ListSettingsCard(
        modifier = Modifier.fillMaxWidth(),
        position = position,
        items = items,
        currentId = GsgVersionProfiles.get(versionName)?.name ?: "",
        defaultId = "",
        title = stringResource(R.string.gsg_g13_vprofile_title),
        summary = stringResource(R.string.gsg_g13_vprofile_summary),
        getItemText = { stringResource(it.textRes) },
        getItemId = { it.id },
        onValueChange = { opt ->
            GsgVersionProfiles.set(versionName, GsgProfile.entries.firstOrNull { it.name == opt.id })
        }
    )
}
