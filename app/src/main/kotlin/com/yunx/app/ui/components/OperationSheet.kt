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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.glassBottomSheetSurface
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet

internal val LocalFileOperationBusy = staticCompositionLocalOf { false }

/** 「busy 期间禁止关闭」的句柄：[hide] 收起面板（退场动画由 show=false 驱动），供动作执行前调用。 */
internal class OperationSheetState {
    internal var hideCallback: (() -> Unit)? = null

    /** 先收起面板再执行动作（避免弹窗瞬间消失、与紧接着弹出的下一个弹窗叠在一起） */
    fun hide() {
        hideCallback?.invoke()
    }
}

/** 创建操作抽屉收起句柄。 */
@Composable
internal fun rememberOperationSheetState(): OperationSheetState =
    remember { OperationSheetState() }

/** 兼容旧签名重载。 */
@Composable
internal fun rememberOperationSheetState(busy: Boolean): OperationSheetState =
    rememberOperationSheetState()

/**
 * 常驻型操作抽屉外壳（Miuix `OverlayBottomSheet` + `miuix-glass` `glassBottomSheetSurface`）：
 * - 调用处保持常驻并由 [show] 驱动入/退场弹簧动画，不再因 `if (show)` 提前卸载丢失退场动画；
 * - API 33+ 且存在页面 [backdrop] 时自动呈现玻璃模糊材质与辉光描边，否则无感回退不透明容器色；
 * - [busy] 期间禁止下滑、返回键与点外部关闭，并经 [LocalFileOperationBusy] 下发给行级操作项。
 */
@Composable
internal fun OperationSheet(
    show: Boolean,
    busy: Boolean = false,
    onDismiss: () -> Unit,
    onDismissFinished: (() -> Unit)? = null,
    title: String? = null,
    backdrop: Backdrop? = LocalBlurBackdrop.current,
    content: @Composable ColumnScope.() -> Unit,
) {
    OverlayBottomSheet(
        show = show,
        title = title,
        allowDismiss = !busy,
        onDismissRequest = { if (!busy) onDismiss() },
        onDismissFinished = onDismissFinished,
        surface = glassBottomSheetSurface(backdrop = backdrop),
    ) {
        CompositionLocalProvider(LocalFileOperationBusy provides busy) {
            Column { content() }
        }
    }
}

/**
 * 兼容既有条件挂载调用方的操作抽屉外壳（如 `ResolveFileActionSheet`）。
 * 内部接入 [glassBottomSheetSurface]，并经 `onDismissFinished` 确保程序调用 [OperationSheetState.hide] 后完整收尾。
 */
@Composable
internal fun OperationSheet(
    busy: Boolean,
    onDismiss: () -> Unit,
    sheetState: OperationSheetState = rememberOperationSheetState(),
    backdrop: Backdrop? = LocalBlurBackdrop.current,
    content: @Composable ColumnScope.() -> Unit,
) {
    val currentBusy by rememberUpdatedState(busy)
    var visible by remember { mutableStateOf(true) }

    DisposableEffect(sheetState) {
        sheetState.hideCallback = {
            if (!currentBusy) visible = false
        }
        onDispose { sheetState.hideCallback = null }
    }

    OverlayBottomSheet(
        show = visible,
        allowDismiss = !busy,
        onDismissRequest = {
            if (!busy) {
                visible = false
                onDismiss()
            }
        },
        onDismissFinished = {
            if (!visible) onDismiss()
        },
        surface = glassBottomSheetSurface(backdrop = backdrop),
    ) {
        CompositionLocalProvider(LocalFileOperationBusy provides busy) {
            Column { content() }
        }
    }
}
