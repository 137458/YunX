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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.layout.DialogDefaults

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
 * 常驻型玻璃操作抽屉外壳（基于 Miuix 0.9.5-rc06 原生 `GlassBottomSheet`）：
 * - 自带 `SheetMotion.Glass` HyperOS 启动器原生弹簧入/退场动效与 `LocalGlassSheetOpaqueCards` 卡片联动；
 * - API 33+ 且存在页面 [backdrop] 时自动呈现玻璃模糊材质与辉光描边，否则无感回退不透明容器色；
 * - 调用处保持常驻并由 [show] 驱动入/退场动画，不再因 `if (show)` 提前卸载丢失退场动画；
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
    GlassBottomSheet(
        show = show,
        backdrop = backdrop,
        title = title,
        allowDismiss = !busy,
        onDismissRequest = { if (!busy) onDismiss() },
        onDismissFinished = onDismissFinished,
    ) { _ ->
        CompositionLocalProvider(LocalFileOperationBusy provides busy) {
            Column { content() }
        }
    }
}

/**
 * 兼容既有条件挂载调用方的玻璃操作抽屉外壳（如 `ResolveFileActionSheet`）。
 * 仅在退场动画结束后通过 `onDismissFinished` 派发一次 [onDismiss]，避免原实现中双重回调导致提前卸载丢动画。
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
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    var visible by remember { mutableStateOf(true) }
    var dismissed by remember { mutableStateOf(false) }

    DisposableEffect(sheetState) {
        sheetState.hideCallback = {
            if (!currentBusy) visible = false
        }
        onDispose { sheetState.hideCallback = null }
    }

    GlassBottomSheet(
        show = visible,
        backdrop = backdrop,
        allowDismiss = !busy,
        onDismissRequest = {
            if (!busy) visible = false
        },
        onDismissFinished = {
            if (!visible && !dismissed) {
                dismissed = true
                currentOnDismiss()
            }
        },
    ) { _ ->
        CompositionLocalProvider(LocalFileOperationBusy provides busy) {
            Column { content() }
        }
    }
}

/**
 * 全仓统一常驻型玻璃弹窗封装（基于 Miuix 0.9.5-rc06 原生 `GlassDialog`）：
 * - 自带 `DialogMotion.Glass` 缩放淡入/退场弹簧动画与预测性返回；
 * - 默认读取当前页面 [LocalBlurBackdrop]，API 33+ 呈现实时玻璃模糊与边缘辉光，低版本自动退回不透明容器色；
 * - 调用处务必保持常驻组合，仅通过 [show] 控制显隐以保留完整退场动画。
 */
@Composable
fun GlassOverlayDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    onDismissFinished: (() -> Unit)? = null,
    backdrop: Backdrop? = LocalBlurBackdrop.current,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    insideMargin: DpSize = DialogDefaults.insideMargin,
    content: @Composable () -> Unit,
) {
    GlassDialog(
        show = show,
        onDismissRequest = onDismissRequest,
        backdrop = backdrop,
        modifier = modifier,
        title = title,
        summary = summary,
        onDismissFinished = onDismissFinished,
        maxWidth = maxWidth,
        insideMargin = insideMargin,
        content = content,
    )
}
