package com.movtery.zalithlauncher.gsg

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.BuildKeys
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.ui.components.TitleAndSummary
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.CardPosition
import com.movtery.zalithlauncher.ui.screens.content.settings.layouts.SettingsCard

private const val URL_CURSEFORGE_CONSOLE = "https://console.curseforge.com/"

/**
 * GSG: CurseForge API anahtari ayari. Anahtar yoksa console.curseforge.com adresinden alinabilir.
 * Anahtar yalnizca cihazdaki ayarlarda tutulur, kaynak koda yazilmaz.
 */
@Composable
fun ColumnScope.GsgCurseForgeKeyCard() {
    val saved = LauncherSettings.curseforgeApiKey.state
    var text by remember(saved) { mutableStateOf(saved) }
    var visible by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    val hasBuildKey = BuildKeys.CURSEFORGE_API.isNotBlank()

    SettingsCard(
        modifier = Modifier.fillMaxWidth(),
        position = CardPosition.Bottom
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TitleAndSummary(
                title = stringResource(R.string.gsg_curseforge_key_title),
                summary = stringResource(
                    if (saved.isNotBlank() || hasBuildKey) R.string.gsg_curseforge_key_summary_set
                    else R.string.gsg_curseforge_key_summary_missing
                )
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = text,
                onValueChange = { text = it.trim() },
                singleLine = true,
                label = { Text(stringResource(R.string.gsg_curseforge_key_label)) },
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation()
            )
            FilledTonalButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { visible = !visible }
            ) {
                Text(stringResource(R.string.gsg_curseforge_key_show))
            }
            FilledTonalButton(
                modifier = Modifier.fillMaxWidth(),
                enabled = text != saved,
                onClick = { LauncherSettings.curseforgeApiKey.save(text.trim()) }
            ) {
                Text(stringResource(R.string.gsg_curseforge_key_save))
            }
            FilledTonalButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { uriHandler.openUri(URL_CURSEFORGE_CONSOLE) }
            ) {
                Text(stringResource(R.string.gsg_curseforge_key_get))
            }
        }
    }
}
