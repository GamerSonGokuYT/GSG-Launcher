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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.movtery.zalithlauncher.gsg.GsgAlertDialog as AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.cardgrid.model.CardInteraction
import com.movtery.cardgrid.model.CardState
import com.movtery.zalithlauncher.R
import java.util.Calendar
import kotlin.random.Random

// ---------------------------------------------------------------- yapılacaklar listesi

/** "[x] metin" / "[ ] metin" / "metin" satırları */
private fun parseChecklist(raw: String): List<Pair<Boolean, String>> =
    raw.lines().map { it.trimEnd() }.filter { it.isNotBlank() }.map { line ->
        when {
            line.startsWith("[x] ") -> true to line.removePrefix("[x] ")
            line.startsWith("[ ] ") -> false to line.removePrefix("[ ] ")
            else -> false to line
        }
    }

private fun encodeChecklist(items: List<Pair<Boolean, String>>): String =
    items.joinToString("\n") { (done, text) -> (if (done) "[x] " else "[ ] ") + text }

@Composable
fun CardState.ChecklistWidgetContent(cardId: String) {
    val revision = HomeWidgetStore.revision
    val items = remember(cardId, revision) { parseChecklist(HomeWidgetStore.getStr("check", cardId)) }
    val currentInteraction by rememberUpdatedState(interaction)
    var editing by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        if (items.isEmpty()) {
            Text(
                modifier = Modifier
                    .alpha(0.6f)
                    .padding(4.dp)
                    .widgetTap { if (currentInteraction == CardInteraction.Idle) editing = true },
                text = stringResource(R.string.home_widget_checklist_hint),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        items.take(10).forEachIndexed { index, (done, text) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    modifier = Modifier.size(36.dp),
                    checked = done,
                    onCheckedChange = { checked ->
                        val updated = items.toMutableList()
                        updated[index] = checked to text
                        HomeWidgetStore.putStr("check", cardId, encodeChecklist(updated))
                    }
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (done) TextDecoration.LineThrough else null,
                    modifier = Modifier.alpha(if (done) 0.5f else 1f)
                )
            }
        }
    }
    if (editing) ChecklistEditDialog(cardId) { editing = false }
}

@Composable
fun ChecklistEditDialog(cardId: String, onDismiss: () -> Unit) {
    val old = remember(cardId) { parseChecklist(HomeWidgetStore.getStr("check", cardId)) }
    var text by remember(cardId) { mutableStateOf(old.joinToString("\n") { it.second }) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_widget_checklist)) },
        text = {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = text,
                onValueChange = { text = it },
                label = { Text(stringResource(R.string.home_widget_checklist_label)) },
                minLines = 4
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val state = old.associate { it.second to it.first }
                val items = text.lines().map { it.trim() }.filter { it.isNotEmpty() }.map { (state[it] ?: false) to it }
                HomeWidgetStore.putStr("check", cardId, encodeChecklist(items))
                onDismiss()
            }) { Text(stringResource(R.string.generic_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.generic_cancel)) }
        }
    )
}

// ---------------------------------------------------------------- sayaç

@Composable
fun CardState.CounterWidgetContent(cardId: String) {
    val revision = HomeWidgetStore.revision
    val value = remember(cardId, revision) { HomeWidgetStore.getInt("counter", cardId, 0) }
    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.displaySmall,
            maxLines = 1
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { HomeWidgetStore.putInt("counter", cardId, value - 1) }) { Text("−") }
            TextButton(onClick = { HomeWidgetStore.putInt("counter", cardId, 0) }) { Text(stringResource(R.string.home_widget_reset)) }
            TextButton(onClick = { HomeWidgetStore.putInt("counter", cardId, value + 1) }) { Text("+") }
        }
    }
}

// ---------------------------------------------------------------- günün ipucu

@Composable
fun CardState.TipWidgetContent(cardId: String) {
    val context = LocalContext.current
    val tips = remember { context.resources.getStringArray(R.array.home_widget_tips) }
    val day = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    var shift by remember { mutableIntStateOf(0) }
    val currentInteraction by rememberUpdatedState(interaction)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widgetTap { if (currentInteraction == CardInteraction.Idle) shift++ }
            .padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            androidx.compose.material3.Icon(
                modifier = Modifier.size(18.dp),
                painter = androidx.compose.ui.res.painterResource(R.drawable.ic_lightbulb),
                contentDescription = null
            )
            Text(
                modifier = Modifier.alpha(0.8f),
                text = stringResource(R.string.home_widget_tip),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
        Text(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            text = if (tips.isEmpty()) "" else tips[(day + shift).mod(tips.size)],
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
    }
}

// ---------------------------------------------------------------- zar

@Composable
fun CardState.DiceWidgetContent(cardId: String) {
    var value by remember { mutableIntStateOf(Random.nextInt(1, 7)) }
    InfoTile(
        iconRes = R.drawable.ic_sports_esports_outlined,
        title = stringResource(R.string.home_widget_dice),
        value = value.toString(),
        sub = stringResource(R.string.home_widget_dice_hint),
        onClick = { value = Random.nextInt(1, 7) }
    )
}
