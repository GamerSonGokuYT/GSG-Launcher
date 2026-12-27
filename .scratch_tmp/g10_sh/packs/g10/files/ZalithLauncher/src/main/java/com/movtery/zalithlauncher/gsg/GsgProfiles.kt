package com.movtery.zalithlauncher.gsg

import com.movtery.zalithlauncher.setting.GameSettings
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.setting.RendererSettings
import com.movtery.zalithlauncher.setting.enums.GsgProfile

/**
 * GSG: profil = birkaç mevcut ayarın hazır kombinasyonu. Yeni bir motor değil; yalnızca ayarları yazar.
 */
object GsgProfiles {
    fun apply(profile: GsgProfile) {
        when (profile) {
            GsgProfile.CUSTOM -> return
            GsgProfile.LOW -> {
                RendererSettings.fpsLimitEnabled.save(true)
                RendererSettings.fpsLimit.save(30)
                GameSettings.autoRamAllocation.save(true)
                GameSettings.forceBigCore.save(false)
                GameSettings.gsgThermalGuard.save(true)
                GameSettings.gsgBatterySaver.save(true)
                LauncherSettings.gsgLiveGlass.save(false)
            }
            GsgProfile.BALANCED -> {
                RendererSettings.fpsLimitEnabled.save(true)
                RendererSettings.fpsLimit.save(60)
                GameSettings.autoRamAllocation.save(true)
                GameSettings.forceBigCore.save(false)
                GameSettings.gsgThermalGuard.save(true)
                GameSettings.gsgBatterySaver.save(false)
            }
            GsgProfile.HIGH -> {
                RendererSettings.fpsLimitEnabled.save(false)
                GameSettings.autoRamAllocation.save(true)
                GameSettings.forceBigCore.save(true)
                GameSettings.gsgThermalGuard.save(true)
                GameSettings.gsgBatterySaver.save(false)
            }
        }
    }
}
