package com.movtery.zalithlauncher.gsg

import android.content.Context
import android.net.Uri
import com.movtery.zalithlauncher.setting.ControlSettings
import com.movtery.zalithlauncher.setting.GameSettings
import com.movtery.zalithlauncher.setting.GameUiSettings
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.setting.MiscSettings
import com.movtery.zalithlauncher.setting.RendererSettings
import com.movtery.zalithlauncher.setting.launcherMMKV
import com.movtery.zalithlauncher.setting.unit.AbstractSettingUnit
import com.movtery.zalithlauncher.setting.unit.BooleanSettingUnit
import com.movtery.zalithlauncher.setting.unit.EnumSettingUnit
import com.movtery.zalithlauncher.setting.unit.FloatSettingUnit
import com.movtery.zalithlauncher.setting.unit.IntSettingUnit
import com.movtery.zalithlauncher.setting.unit.LongSettingUnit
import com.movtery.zalithlauncher.setting.unit.NullableIntSettingUnit
import com.movtery.zalithlauncher.setting.unit.StringSettingUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * GSG: yalnızca ayarları dışa/içe aktarır.
 * Hesap, oturum belirteci (token), şifre ve API anahtarı ASLA dosyaya yazılmaz; içe aktarmada da yok sayılır.
 * Dosya yolu kullanıcıdan (SAF) gelir, sabit yol yoktur.
 */
object GsgSettingsTransfer {
    private const val FORMAT = 1
    private val SENSITIVE = listOf("token", "password", "passwd", "secret", "apikey", "api_key", "accesskey", "session", "account")

    private fun isSensitive(key: String): Boolean {
        val k = key.lowercase()
        return SENSITIVE.any { k.contains(it) }
    }

    private fun units(): List<AbstractSettingUnit<*>> =
        LauncherSettings.allUnits + GameSettings.allUnits + GameUiSettings.allUnits +
            MiscSettings.allUnits + RendererSettings.allUnits + ControlSettings.allUnits

    /** @return yazılan ayar sayısı, hata olursa -1 */
    suspend fun export(context: Context, uri: Uri): Int = withContext(Dispatchers.IO) {
        runCatching {
            val settings = JSONObject()
            units().forEach { u ->
                if (isSensitive(u.key)) return@forEach
                when (u) {
                    is BooleanSettingUnit -> settings.put(u.key, u.getValue())
                    is IntSettingUnit -> settings.put(u.key, u.getValue())
                    is LongSettingUnit -> settings.put(u.key, u.getValue())
                    is FloatSettingUnit -> settings.put(u.key, u.getValue().toDouble())
                    is StringSettingUnit -> settings.put(u.key, u.getValue())
                    is NullableIntSettingUnit -> u.getValue()?.let { settings.put(u.key, it) }
                    is EnumSettingUnit<*> -> settings.put(u.key, u.getValue().name)
                    else -> {}
                }
            }
            val root = JSONObject().put("format", FORMAT).put("settings", settings)
            val out = context.contentResolver.openOutputStream(uri, "wt") ?: error("açılamadı")
            out.bufferedWriter().use { it.write(root.toString(2)) }
            settings.length()
        }.getOrDefault(-1)
    }

    /** @return uygulanan ayar sayısı, hata olursa -1 */
    suspend fun import(context: Context, uri: Uri): Int = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("okunamadı")
            val settings = JSONObject(text).getJSONObject("settings")
            var applied = 0
            units().forEach { u ->
                val key = u.key
                if (isSensitive(key) || !settings.has(key) || settings.isNull(key)) return@forEach
                runCatching {
                    when (u) {
                        is BooleanSettingUnit -> u.save(settings.getBoolean(key))
                        is IntSettingUnit -> u.save(settings.getInt(key))
                        is LongSettingUnit -> u.save(settings.getLong(key))
                        is FloatSettingUnit -> u.save(settings.getDouble(key).toFloat())
                        is StringSettingUnit -> u.save(settings.getString(key))
                        is NullableIntSettingUnit -> u.save(settings.getInt(key))
                        is EnumSettingUnit<*> -> {
                            launcherMMKV().putString(key, settings.getString(key)).apply()
                            u.init()
                        }
                        else -> return@runCatching false
                    }
                    true
                }.getOrDefault(false).let { if (it) applied++ }
            }
            applied
        }.getOrDefault(-1)
    }
}
