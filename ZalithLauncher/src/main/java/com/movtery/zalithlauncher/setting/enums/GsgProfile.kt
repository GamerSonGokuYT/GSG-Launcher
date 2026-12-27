package com.movtery.zalithlauncher.setting.enums

import com.movtery.zalithlauncher.R

/**
 * GSG: hazır performans profilleri. Seçilince ilgili genel ayarlar topluca değişir
 * (bkz. [com.movtery.zalithlauncher.gsg.GsgProfiles.apply]). CUSTOM = elle ayarlanmış.
 */
enum class GsgProfile(val textRes: Int) {
    CUSTOM(R.string.gsg_g10_profile_custom),
    LOW(R.string.gsg_g10_profile_low),
    BALANCED(R.string.gsg_g10_profile_balanced),
    HIGH(R.string.gsg_g10_profile_high)
}
