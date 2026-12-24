/*
 * YunX (云析) - A network drive share-link parser and high-speed downloader for Android.
 * Copyright (C) 2026 CYQawa
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.yunx.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yunx.app.R
import com.yunx.app.util.AppStrings
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.PageUp
import top.yukonga.miuix.kmp.symbol.Symbol
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 返回顶部按钮（Miuix Glass 规范）：
 * - 列表上滑离开顶部后，右下角淡入+缩放出现；
 * - 使用 `GlassFloatingActionButton`：支持同级列表 [backdrop] 实时玻璃折射、原生按压缩放回弹与内置投影，
 *   无 [backdrop] 时自动回退主题主色填充；
 * - 回到顶部（第一个可见项为 0 且无偏移）后自动淡出。
 * 放置位置由调用方通过 modifier 指定（如 Box.align(BottomEnd)）。
 */
@Composable
internal fun ScrollToTopButton(
    listState: LazyListState,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = null,
) {
    val coroutineScope = rememberCoroutineScope()
    // 上滑离开顶部（首项不是 0，或首项有偏移）即显示
    val showButton by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }
    // 滚动过程中淡出：悬浮按钮不该在用户拖动列表时一直挡内容
    val isScrolling by rememberScrollActivityState(listState)
    AnimatedVisibility(
        visible = showButton && !isScrolling,
        enter = fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.8f),
        exit = fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.8f),
        modifier = modifier
    ) {
        GlassFloatingActionButton(
            onClick = { coroutineScope.launch { listState.animateScrollToItem(0) } },
            backdrop = backdrop,
            size = 52.dp,
        ) {
            Symbol(
                symbol = MiuixIcons.Symbol.PageUp,
                contentDescription = AppStrings.get(R.string.content_desc_scroll_to_top),
                weight = SymbolWeights.Medium,
                tint = MiuixTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(bottom = 1.dp)
            )
        }
    }
}
