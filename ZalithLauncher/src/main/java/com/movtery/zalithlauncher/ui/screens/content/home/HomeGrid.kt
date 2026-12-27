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
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.movtery.zalithlauncher.ui.screens.content.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.movtery.cardgrid.model.CardRect
import com.movtery.cardgrid.state.CardGridState
import com.movtery.cardgrid.state.CardSeed
import com.movtery.cardgrid.ui.CardGrid
import com.movtery.cardgrid.ui.CardGridAutoScroll
import com.movtery.zalithlauncher.R
import com.movtery.zalithlauncher.setting.LauncherSettings
import com.movtery.zalithlauncher.gsg.gsgGlassRim
import com.movtery.zalithlauncher.ui.screens.content.elements.backgroundGlass
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardManager
import com.movtery.zalithlauncher.ui.screens.content.home.server.ServerCardSettingsHost
import com.movtery.zalithlauncher.ui.screens.content.home.version.VersionCardManager
import com.movtery.zalithlauncher.ui.screens.content.home.widget.WidgetStudio
import com.movtery.zalithlauncher.ui.screens.content.home.widget.HomeWidgetStore
import com.movtery.zalithlauncher.ui.screens.content.home.widget.HomeWidgets
import com.movtery.zalithlauncher.ui.screens.content.home.widget.WidgetAppearance
import com.movtery.zalithlauncher.ui.screens.content.home.widget.WidgetEditHost
import com.movtery.zalithlauncher.ui.theme.cardColor
import com.movtery.zalithlauncher.ui.theme.onCardColor
import kotlinx.coroutines.flow.distinctUntilChanged

/** 主页网格的卡片操作 */
private sealed interface HomeCardOperation {
    data object None : HomeCardOperation
    /** 打开服务器卡片的设置对话框 */
    data class ServerCardSettings(val cardId: String) : HomeCardOperation
    /** 编辑小组件（便签、链接）的内容 */
    data class WidgetEdit(val cardId: String, val typeId: String) : HomeCardOperation
}

/**
 * 主页网格：系统卡片列 + 卡片网格库容器，
 * 负责布局的播种、持久化、卡片记录同步与服务器卡片的可见性上报。
 */
@Composable
fun HomeGrid(
    state: CardGridState,
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    //长按调整工具栏触发的卡片操作
    var operation by remember { mutableStateOf<HomeCardOperation>(HomeCardOperation.None) }
    //“添加小组件”对话框
    var showAddWidget by remember { mutableStateOf(false) }

    // 播种持久化的用户卡片布局
    LaunchedEffect(Unit) {
        val snapshot = HomeGridStore.load()
        state.seed(
            types = HomeCards.userCardTypes,
            seeds = snapshot?.cards?.map { entry ->
                CardSeed(
                    id = entry.id,
                    typeId = entry.type,
                    layout = CardRect(
                        id = entry.id,
                        x = entry.x,
                        y = entry.y,
                        width = entry.width,
                        height = entry.height
                    )
                )
            } ?: emptyList(),
            storedColumns = snapshot?.columns ?: 0
        )
    }

    // 布局结算后持久化
    LaunchedEffect(Unit) {
        state.onLayoutCommitted = {
            HomeGridStore.save(
                cards = state.cards,
                columns = state.geometry.columns
            )
        }
    }

    // 卡片移除回调：同步各卡片管理器的记录
    LaunchedEffect(Unit) {
        state.onCardRemoved = { cardId ->
            VersionCardManager.removeCard(cardId)
            ServerCardManager.removeCard(cardId)
            HomeWidgetStore.remove(cardId)
        }
    }

    // 与版本卡片记录保持同步：记录存在而网格缺卡时补齐
    LaunchedEffect(Unit) {
        VersionCardManager.cards.collect { states ->
            states.forEach { cardState ->
                if (state.cards.none { it.id == cardState.record.cardId }) {
                    state.addCard(HomeCards.versionCardType(), cardState.record.cardId)
                }
            }
        }
    }

    // 与服务器卡片记录保持同步：记录存在而网格缺卡时补齐
    LaunchedEffect(Unit) {
        ServerCardManager.cards.collect { states ->
            states.forEach { cardState ->
                if (state.cards.none { it.id == cardState.record.cardId }) {
                    state.addCard(HomeCards.serverCardType(), cardState.record.cardId)
                }
            }
        }
    }

    // 服务器卡片可见性：可见 = 屏幕可见 ∧ App 前台 ∧ 卡片矩形与滚动视口相交，
    // 新进入可见集合的卡片会触发一次静默刷新（15s 冷却由管理器约束）
    val isVisibleState = rememberUpdatedState(isVisible)
    val lifecycleOwner = LocalLifecycleOwner.current
    var resumed by remember { mutableStateOf(false) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            resumed = event == Lifecycle.Event.ON_RESUME
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(state) {
        snapshotFlow {
            val top = state.viewportTopPx
            val bottom = top + state.viewportHeightPx
            if (!isVisibleState.value || !resumed || bottom <= 0f) {
                emptySet()
            } else {
                state.cards.mapNotNullTo(mutableSetOf()) { card ->
                    if (card.type.typeId != HomeCards.SERVER_CARD_TYPE_ID) return@mapNotNullTo null
                    val rect = state.rootRectOf(card)
                    if (rect.bottom >= top && rect.top <= bottom) card.id else null
                }
            }
        }.distinctUntilChanged().collect { ids ->
            ServerCardManager.onVisibleCardsChanged(ids)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                state.onViewportPositioned(
                    topPx = coordinates.positionInRoot().y,
                    heightPx = coordinates.size.height.toFloat()
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val systemCards = HomeCards.systemCards()
            if (!systemCards.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    systemCards.forEach { systemCard ->
                        key(systemCard.id) {
                            Box(modifier = Modifier.padding(horizontal = 6.dp)) {
                                systemCard.content()
                            }
                        }
                    }
                }
            }

            CardGrid(
                state = state,
                containerColor = cardColor(),
                contentColor = onCardColor(),
                cardAppearance = { id -> WidgetAppearance.of(id) },
                cardBackground = { base ->
                    base.backgroundGlass(
                        blur = LauncherSettings.backgroundBlur.state,
                        color = cardColor(),
                        enabled = true
                    ).gsgGlassRim(MaterialTheme.shapes.extraLarge)
                },
            )
        }
        CardGridAutoScroll(
            state = state,
            scrollState = scrollState
        )

        //调整态底部操作栏
        AnimatedVisibility(
            visible = state.isAdjusting,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 9.dp)
        ) {
            AdjustingBar(
                state = state,
                onShowSettings = { cardId ->
                    val typeId = state.cards.firstOrNull { it.id == cardId }?.type?.typeId
                    operation = if (typeId == HomeCards.SERVER_CARD_TYPE_ID) {
                        HomeCardOperation.ServerCardSettings(cardId)
                    } else {
                        HomeCardOperation.WidgetEdit(cardId, typeId ?: "")
                    }
                }
            )
        }

        //添加小组件按钮（调整态时隐藏）
        AnimatedVisibility(
            visible = !state.isAdjusting,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 12.dp, bottom = 12.dp)
        ) {
            SmallFloatingActionButton(
                onClick = { showAddWidget = true },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.home_widget_add)
                )
            }
        }
    }

    if (showAddWidget) {
        // GSG g13: tam ekran widget stüdyosu (ekle / düzenle / düzenler)
        WidgetStudio(state = state, onDismiss = { showAddWidget = false })
    }

    HomeCardOperation(
        operation = operation,
        onChange = { operation = it }
    )
}

@Composable
private fun HomeCardOperation(
    operation: HomeCardOperation,
    onChange: (HomeCardOperation) -> Unit
) {
    when (operation) {
        is HomeCardOperation.None -> {}
        is HomeCardOperation.ServerCardSettings -> {
            ServerCardSettingsHost(
                cardId = operation.cardId,
                onDismiss = { onChange(HomeCardOperation.None) }
            )
        }
        is HomeCardOperation.WidgetEdit -> {
            WidgetEditHost(
                typeId = operation.typeId,
                cardId = operation.cardId,
                onDismiss = { onChange(HomeCardOperation.None) }
            )
        }
    }
}

/**
 * 调整态底部操作栏
 */
@Composable
private fun AdjustingBar(
    state: CardGridState,
    onShowSettings: (String) -> Unit
) {
    val adjustingId = state.adjustingCardId
    val isServerCard = remember(state.cards, adjustingId) {
        val typeId = state.cards.firstOrNull { it.id == adjustingId }?.type?.typeId
        typeId == HomeCards.SERVER_CARD_TYPE_ID || HomeWidgets.isEditable(typeId)
    }

    Surface(
        modifier = Modifier.padding(all = 3.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier.padding(all = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedVisibility(visible = isServerCard && adjustingId != null) {
                IconButton(
                    modifier = Modifier.size(34.dp),
                    onClick = { adjustingId?.let(onShowSettings) }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings_filled),
                        contentDescription = stringResource(R.string.generic_setting)
                    )
                }
                Spacer(Modifier.width(2.dp))
            }

            // GSG g13: seçili kartı bir hücre büyüt / küçült
            AnimatedVisibility(visible = adjustingId != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    listOf("↔−" to (-1 to 0), "↔+" to (1 to 0), "↕−" to (0 to -1), "↕+" to (0 to 1)).forEach { (label, d) ->
                        Text(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable { adjustingId?.let { state.resizeCard(it, d.first, d.second) } }
                                .wrapContentSize(Alignment.Center),
                            text = label,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Spacer(Modifier.width(2.dp))
                }
            }

            IconButton(
                modifier = Modifier.size(34.dp),
                enabled = adjustingId != null,
                onClick = { adjustingId?.let(state::removeCard) }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete_filled),
                    tint = MaterialTheme.colorScheme.error,
                    contentDescription = stringResource(R.string.generic_delete)
                )
            }

            Spacer(Modifier.width(2.dp))

            IconButton(
                modifier = Modifier.size(34.dp),
                onClick = { state.exitAdjusting() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = stringResource(R.string.generic_done)
                )
            }
        }
    }
}