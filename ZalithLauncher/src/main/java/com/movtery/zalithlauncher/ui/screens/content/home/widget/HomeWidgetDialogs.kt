/*
 * Zalith Launcher 2
 * Copyright (C) 2025-2026 MovTery <movtery228@qq.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/gpl-3.0.html>.
 */

package com.movtery.zalithlauncher.ui.screens.content.home.widget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.movtery.zalithlauncher.gsg.GsgAlertDialog as AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.movtery.cardgrid.model.CardType
import com.movtery.zalithlauncher.R

/** 便签编辑对话框 */
@Composable
fun NoteEditDialog(cardId: String, onDismiss: () -> Unit) {
    var text by remember(cardId) { mutableStateOf(HomeWidgetStore.getNote(cardId)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_widget_note_edit_title)) },
        text = {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = text,
                onValueChange = { text = it },
                label = { Text(stringResource(R.string.home_widget_note_label)) },
                minLines = 3
            )
        },
        confirmButton = {
            TextButton(onClick = {
                HomeWidgetStore.setNote(cardId, text)
                onDismiss()
            }) { Text(stringResource(R.string.generic_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.generic_cancel)) }
        }
    )
}

/** 链接编辑对话框，仅接受 http/https 链接 */
@Composable
fun LinkEditDialog(cardId: String, onDismiss: () -> Unit) {
    var title by remember(cardId) { mutableStateOf(HomeWidgetStore.getLinkTitle(cardId)) }
    var url by remember(cardId) { mutableStateOf(HomeWidgetStore.getLinkUrl(cardId)) }
    val invalid = url.isNotBlank() && HomeWidgetStore.normalizeUrl(url) == null
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_widget_link_edit_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.home_widget_link_title_label)) },
                    singleLine = true
                )
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(stringResource(R.string.home_widget_link_url_label)) },
                    isError = invalid,
                    supportingText = if (invalid) {
                        { Text(stringResource(R.string.home_widget_link_invalid)) }
                    } else null,
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !invalid,
                onClick = {
                    HomeWidgetStore.setLink(
                        cardId = cardId,
                        title = title.trim(),
                        url = HomeWidgetStore.normalizeUrl(url) ?: ""
                    )
                    onDismiss()
                }
            ) { Text(stringResource(R.string.generic_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.generic_cancel)) }
        }
    )
}

/** 调整态工具栏“设置”按钮触发的小组件编辑 */
@Composable
fun WidgetEditHost(typeId: String, cardId: String, onDismiss: () -> Unit) {
    // GSG: önce görünüm ayarları (şeffaflık/köşe/animasyon); içeriği olan widget'larda "içeriği düzenle" düğmesi
    var editContent by remember(cardId) { mutableStateOf(false) }
    if (!editContent) {
        WidgetAppearanceDialog(
            cardId = cardId,
            onEditContent = if (HomeWidgets.hasContentEditor(typeId)) ({ editContent = true }) else null,
            onDismiss = onDismiss
        )
        return
    }
    when (typeId) {
        HomeWidgets.NOTE -> NoteEditDialog(cardId, onDismiss)
        HomeWidgets.LINK -> LinkEditDialog(cardId, onDismiss)
        HomeWidgets.CHECKLIST -> ChecklistEditDialog(cardId, onDismiss)
        HomeWidgets.CUSTOM, HomeWidgets.MEDIA -> CustomWidgetEditDialog(cardId, onDismiss)
        else -> onDismiss()
    }
}

/** “添加小组件”对话框：列出所有可用小组件类型 */
@Composable
fun AddWidgetDialog(onPick: (CardType) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_widget_add_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HomeWidgets.entries.forEach { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(entry.type) }
                            .padding(horizontal = 4.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            modifier = Modifier.size(24.dp),
                            painter = painterResource(entry.iconRes),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(entry.nameRes),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.generic_cancel)) }
        }
    )
}
