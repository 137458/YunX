/*
 * YunX (云析) - A network drive share-link parser and high-speed downloader for Android.
 * Copyright (C) 2026 CYQawa
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.yunx.app.ui.skin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.LocalContentColor as MaterialContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.dialog
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button as CouiButton
import com.itos.coui.button.CouiButtonColors
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.CouiDialogPlacement
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.sheet.BottomSheet as CouiBottomSheet
import com.itos.coui.sheet.CouiSheetDefaults
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.theme.CouiTheme
import top.yukonga.miuix.kmp.basic.ButtonColors
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassBottomSheetDefaults
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButtonDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.EdgeLightSource
import top.yukonga.miuix.kmp.material.EdgePeak
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.theme.LocalContentColor as MiuixContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 退场回调的最小状态机。初始隐藏不派发，真实显示后只对第一次隐藏派发一次，重新打开后可再次派发。
 * 业务层的 show 状态仍是唯一真源，这里只负责原生窗口退场完成后的回调去重。
 */
internal class SkinDismissTracker(initiallyVisible: Boolean) {
    private var visible = initiallyVisible

    fun onVisibilityChanged(nextVisible: Boolean): Boolean {
        if (nextVisible) {
            visible = true
            return false
        }
        if (!visible) return false
        visible = false
        return true
    }
}

// 仅作为默认参数哨兵；真正的 Miuix 描边在 MIUIX 分支内按当前主题延迟构造。
private val DeferredBottomSheetStroke = EdgeStroke(
    width = 0.dp,
    bevel = 0.dp,
    color = Color.Transparent,
    primary = EdgeLightSource(
        x = 0f,
        y = 0f,
        z = 0f,
        color = Color.Transparent,
        intensity = 0f,
    ),
    secondary = EdgeLightSource(
        x = 0f,
        y = 0f,
        z = 0f,
        color = Color.Transparent,
        intensity = 0f,
    ),
    peak = EdgePeak.Vertical,
)

/**
 * 兼容 Miuix `GlassBottomSheet` 的皮肤适配器。
 *
 * MIUIX 路径原样转发全部参数；COUI 路径使用原生 `sheet.BottomSheet`，并保持常驻组合、忙态禁
 * 止拖拽/外部关闭及退场回调语义。COUI 没有 Miuix 的 `Backdrop` 类型，因此只消费 COUI 根宿主
 * 提供的窗口采样源，调用者传入的 Miuix backdrop 仅用于保持旧调用签名。
 */
@Composable
fun SkinGlassBottomSheet(
    onDismissRequest: () -> Unit,
    show: Boolean,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    enableWindowDim: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    renderInRootScaffold: Boolean = true,
    progressiveBlur: Boolean = false,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    headerBottomContent: @Composable () -> Unit = {},
    cornerRadius: Dp? = null,
    // Miuix 0.9.5-rc06 的默认值；保持 COUI 的宽度/内边距契约而不触发 Miuix 默认对象。
    sheetMaxWidth: Dp = 640.dp,
    outsideMargin: DpSize = DpSize(0.dp, 0.dp),
    insideMargin: DpSize = DpSize(24.dp, 0.dp),
    dragHandleColor: Color? = null,
    material: GlassMaterial? = null,
    stroke: EdgeStroke? = DeferredBottomSheetStroke,
    containerColor: Color? = null,
    dimColor: Color? = null,
    onDismissFinished: (() -> Unit)? = null,
    scrollOffset: (() -> Float)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    if (LocalUiSkin.current == UiSkin.MIUIX) {
        val resolvedCornerRadius = cornerRadius ?: BottomSheetDefaults.cornerRadius
        val resolvedDragHandleColor = dragHandleColor ?: BottomSheetDefaults.dragHandleColor()
        val resolvedMaterial = material ?: GlassBottomSheetDefaults.material()
        val resolvedStroke = if (stroke === DeferredBottomSheetStroke) {
            GlassBottomSheetDefaults.stroke()
        } else {
            stroke
        }
        val resolvedContainerColor = containerColor ?: if (backdrop != null) {
            MiuixTheme.colorScheme.background
        } else {
            GlassBottomSheetDefaults.containerColor()
        }
        val resolvedDimColor = dimColor ?: GlassBottomSheetDefaults.ScrimColor
        GlassBottomSheet(
            onDismissRequest = onDismissRequest,
            show = show,
            backdrop = backdrop,
            modifier = modifier,
            enableWindowDim = enableWindowDim,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            allowDismiss = allowDismiss,
            enableNestedScroll = enableNestedScroll,
            renderInRootScaffold = renderInRootScaffold,
            progressiveBlur = progressiveBlur,
            title = title,
            startAction = startAction,
            endAction = endAction,
            headerBottomContent = headerBottomContent,
            cornerRadius = resolvedCornerRadius,
            sheetMaxWidth = sheetMaxWidth,
            outsideMargin = outsideMargin,
            insideMargin = insideMargin,
            dragHandleColor = resolvedDragHandleColor,
            material = resolvedMaterial,
            stroke = resolvedStroke,
            containerColor = resolvedContainerColor,
            dimColor = resolvedDimColor,
            onDismissFinished = onDismissFinished,
            scrollOffset = scrollOffset,
            content = content,
        )
        return
    }

    val visibleState = remember { mutableStateOf(show) }
    val tracker = remember { SkinDismissTracker(show) }
    val couiBackdrop = rememberCouiWindowBackdrop()
    val dark = CouiTheme.isDark
    val currentShow = rememberUpdatedState(show)
    val onDismissRequestState = rememberUpdatedState(onDismissRequest)
    val onDismissFinishedState = rememberUpdatedState(onDismissFinished)

    LaunchedEffect(show) {
        visibleState.value = show
        if (show) tracker.onVisibilityChanged(true)
    }

    val requestDismiss = {
        if (allowDismiss) onDismissRequestState.value()
    }
    CouiBottomSheet(
        visible = visibleState,
        modifier = modifier.widthIn(max = sheetMaxWidth),
        onDismissRequest = requestDismiss,
        dark = dark,
        dismissOnClickOutside = allowDismiss,
        draggable = allowDismiss,
        nestedScrollEnabled = enableNestedScroll && allowDismiss,
        backdrop = couiBackdrop,
        material = if (couiBackdrop != null && CouiDialogDefaults.isMaterialSupported()) {
            CouiSheetDefaults.material(dark)
        } else {
            null
        },
        colors = CouiDialogDefaults.themeColors(dark).let {
            if (enableWindowDim) it else it.copy(dimAmount = 0f)
        },
        showDragHandle = true,
        scrollableContent = false,
        titleContent = if (title != null || startAction != null || endAction != null) {
            {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    startAction?.invoke()
                    if (title != null) {
                        CouiText(
                            text = title,
                            kind = CouiTextKind.SheetTitle,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    endAction?.invoke()
                }
            }
        } else {
            null
        },
        content = {
            // COUI 会在原生退场结束后卸载正文；以此为准，避免固定延时截断弹簧动画。
            DisposableEffect(Unit) {
                onDispose {
                    if (!currentShow.value && tracker.onVisibilityChanged(false)) {
                        onDismissFinishedState.value?.invoke()
                    }
                }
            }
            val contentColor = CouiTheme.contentColor
            CompositionLocalProvider(
                MaterialContentColor provides contentColor,
                MiuixContentColor provides contentColor,
            ) {
                headerBottomContent()
                content(PaddingValues(horizontal = insideMargin.width, vertical = insideMargin.height))
            }
        },
    )
}

/**
 * 兼容 Miuix `GlassDialogButton` 的皮肤适配器。调用者仍可继续使用 Miuix 的 role、颜色与
 * content 槽；COUI 皮肤只替换按钮容器为原生 `button.Button`，不复制业务动作。
 */
@Composable
fun SkinGlassDialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: GlassDialogButtonRole = GlassDialogButtonRole.Normal,
    cornerRadius: Dp? = null,
    minWidth: Dp? = null,
    minHeight: Dp? = null,
    colors: ButtonColors? = null,
    pressedColor: Color? = null,
    insideMargin: PaddingValues? = null,
    interactionSource: androidx.compose.foundation.interaction.MutableInteractionSource? = null,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    if (LocalUiSkin.current == UiSkin.MIUIX) {
        top.yukonga.miuix.kmp.glass.GlassDialogButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            role = role,
            cornerRadius = cornerRadius ?: GlassDialogButtonDefaults.CornerRadius,
            minWidth = minWidth ?: GlassDialogButtonDefaults.MinWidth,
            minHeight = minHeight ?: GlassDialogButtonDefaults.MinHeight,
            colors = colors ?: GlassDialogButtonDefaults.buttonColors(role),
            pressedColor = pressedColor ?: GlassDialogButtonDefaults.pressedColor(),
            insideMargin = insideMargin ?: GlassDialogButtonDefaults.InsideMargin,
            interactionSource = interactionSource,
            content = content,
        )
        return
    }

    val buttonStyle = when (role) {
        GlassDialogButtonRole.Primary -> CouiButtonStyle.Primary
        GlassDialogButtonRole.Normal -> CouiButtonStyle.Secondary
        GlassDialogButtonRole.Destructive -> CouiButtonStyle.Transparent
    }
    val nativeColors = when (role) {
        GlassDialogButtonRole.Primary -> CouiButtonDefaults.primaryColors()
        GlassDialogButtonRole.Normal -> CouiButtonDefaults.secondaryColors()
        GlassDialogButtonRole.Destructive -> {
            val destructive = CouiDialogDefaults.themeColors(CouiTheme.isDark).destructive
            CouiButtonDefaults.transparentColors().copy(
                content = destructive,
                disabledContent = destructive.copy(alpha = 0.38f),
            )
        }
    }
    val buttonColors = if (colors == null) {
        nativeColors
    } else {
        CouiButtonColors(
            surface = colors.color,
            content = colors.contentColor,
            disabledSurface = colors.disabledColor,
            disabledContent = colors.disabledContentColor,
        )
    }
    val contentColor = if (enabled) buttonColors.content else buttonColors.disabledContent
    CouiButton(
        modifier = modifier.defaultMinSize(
            minWidth = minWidth ?: Dp.Unspecified,
            minHeight = minHeight ?: Dp.Unspecified,
        ),
        onClick = onClick,
        enabled = enabled,
        style = buttonStyle,
        colors = buttonColors,
        contentPadding = insideMargin ?: PaddingValues(),
    ) {
        // 自由内容槽仍可能使用 Miuix/Material 的 Text 或 Icon，统一继承原生按钮的当前前景色。
        CompositionLocalProvider(
            MaterialContentColor provides contentColor,
            MiuixContentColor provides contentColor,
        ) {
            content()
        }
    }
}

/**
 * 皮肤感知的 GlassDialog。
 *
 * COUI 原生 `Dialog` 要求至少一个结构化操作行，而现有 YunX 调用点的按钮位于自由内容槽，
 * 无法在不复制业务状态的前提下转换成 `CouiDialogAction`。因此 COUI 皮肤使用同一套原生
 * `BottomSheet` 窗口的居中 placement，保留弹窗语义、遮罩、返回键、大屏定位与退场动画，
 * 不再塞入透明占位操作制造额外空白。
 */
@Composable
internal fun SkinGlassDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    onDismissFinished: (() -> Unit)? = null,
    backdrop: Backdrop? = null,
    // Miuix 0.9.5-rc06 的默认值；COUI 分支直接使用相同尺寸而不初始化 Miuix Defaults。
    maxWidth: Dp = 420.dp,
    insideMargin: DpSize = DpSize(24.dp, 24.dp),
    content: @Composable () -> Unit,
) {
    if (LocalUiSkin.current == UiSkin.MIUIX) {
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
        return
    }

    val couiBackdrop = rememberCouiWindowBackdrop()
    val dark = CouiTheme.isDark
    val visibleState = remember { mutableStateOf(show) }
    val tracker = remember { SkinDismissTracker(show) }
    val currentShow = rememberUpdatedState(show)
    val onDismissRequestState = rememberUpdatedState(onDismissRequest)
    val onDismissFinishedState = rememberUpdatedState(onDismissFinished)

    LaunchedEffect(show) {
        visibleState.value = show
        if (show) tracker.onVisibilityChanged(true)
    }

    val requestDismiss = { onDismissRequestState.value() }
    CouiBottomSheet(
        modifier = modifier.widthIn(max = maxWidth),
        visible = visibleState,
        onDismissRequest = requestDismiss,
        dark = dark,
        dismissOnClickOutside = true,
        draggable = false,
        nestedScrollEnabled = false,
        backdrop = couiBackdrop,
        material = if (couiBackdrop != null && CouiDialogDefaults.isMaterialSupported()) {
            CouiDialogDefaults.material(dark)
        } else {
            null
        },
        showDragHandle = false,
        scrollableContent = false,
        placement = CouiDialogPlacement.Center,
        titleContent = if (title != null) {
            { CouiText(text = title, kind = CouiTextKind.SheetTitle) }
        } else {
            null
        },
        content = {
            DisposableEffect(Unit) {
                onDispose {
                    if (!currentShow.value && tracker.onVisibilityChanged(false)) {
                        onDismissFinishedState.value?.invoke()
                    }
                }
            }
            val contentColor = CouiTheme.contentColor
            CompositionLocalProvider(
                MaterialContentColor provides contentColor,
                MiuixContentColor provides contentColor,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            dialog()
                            if (!title.isNullOrBlank()) paneTitle = title
                        }
                        .padding(horizontal = insideMargin.width, vertical = insideMargin.height),
                ) {
                    if (!summary.isNullOrBlank()) {
                        CouiText(
                            text = summary,
                            kind = CouiTextKind.ItemSummary,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        )
                    }
                    content()
                }
            }
        },
    )
}
