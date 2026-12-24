/*
 * YunX (云析) - A network drive share-link parser and high-speed downloader for Android.
 * Copyright (C) 2026 CYQawa
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.yunx.app.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import com.itos.coui.chip.Chip
import com.itos.coui.chip.CouiChipColors
import com.itos.coui.chip.CouiChipDefaults
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.CouiDialogPlacement
import com.itos.coui.dialog.Dialog
import com.itos.coui.icon.Icon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Footer
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.sheet.BottomSheet
import com.itos.coui.sheet.CouiSheetButton
import com.itos.coui.switch.Switch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme

private const val DisabledAlpha = 0.38f

/**
 * 大屏（当前窗口宽 ≥ 600dp）返回 `CouiDialogPlacement.Center`，否则贴底。
 * 遵循 COUI-Kit 17.0.3-alpha2 官方建议：由宿主按实际窗口宽度判断，分屏缩放自动响应。
 */
@Composable
fun rememberCouiDialogPlacement(): CouiDialogPlacement {
    val wide = LocalWindowInfo.current.containerDpSize.width >= 600.dp
    return if (wide) CouiDialogPlacement.Center else CouiDialogPlacement.Bottom
}

/**
 * COUI-Kit 17.0.3-alpha2 自适应 BottomSheet 封装。
 *
 * 严格遵循官方红线：调用处保持常驻组合，仅通过 [visible] 控制显隐（切勿外包 `if (visible.value)`）；
 * 在已安装 `ProvideCouiMenuBackdrop` 的宿主下，API 33+ 自动启用模糊材质与轮廓光。
 */
@Composable
fun CouiAdaptiveBottomSheet(
    visible: MutableState<Boolean>,
    title: String,
    modifier: Modifier = Modifier,
    leadingButton: CouiSheetButton? = null,
    trailingButton: CouiSheetButton? = null,
    scrollableContent: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val placement = rememberCouiDialogPlacement()
    BottomSheet(
        visible = visible,
        modifier = modifier,
        placement = placement,
        leadingButton = leadingButton,
        titleContent = {
            Text(text = title, kind = CouiTextKind.SheetTitle)
        },
        trailingButton = trailingButton,
        scrollableContent = scrollableContent,
        onDismissRequest = onDismissRequest,
        content = content,
    )
}

/**
 * COUI-Kit 自适应确认弹窗封装：
 * - 自动按窗口宽度切换大屏居中 / 小屏贴底；
 * - API 33+ 且有窗口背景源时显式开启模糊材质，低版本自动退回不透明表面；
 * - 调用处保持常驻组合，仅通过 [visible] 控制显隐以保留退场动画。
 */
@Composable
fun CouiAdaptiveDialog(
    visible: Boolean,
    title: String,
    message: String,
    confirmAction: CouiDialogAction,
    dismissAction: CouiDialogAction? = null,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backdrop = rememberCouiWindowBackdrop()
    val dark = CouiTheme.isDark
    val material = if (CouiDialogDefaults.isMaterialSupported() && backdrop != null) {
        CouiDialogDefaults.material(dark)
    } else {
        null
    }
    Dialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        title = title,
        message = message,
        placement = rememberCouiDialogPlacement(),
        confirmAction = confirmAction,
        dismissAction = dismissAction,
        dark = dark,
        material = material,
        backdrop = backdrop,
        modifier = modifier,
    )
}

/** COUI-Kit 的设置分组，统一标题、可选底部说明、卡片圆角和页边距。 */
@Composable
fun CouiSettingsGroup(
    title: String,
    modifier: Modifier = Modifier,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Group(
        modifier = modifier,
        title = title,
        footer = footer,
        content = content,
    )
}

/** COUI-Kit 分组底部辅助说明，复用官方 `GroupFooter` 排版与留白。 */
@Composable
fun CouiSettingsFooter(
    text: String,
    modifier: Modifier = Modifier,
) {
    Footer(
        text = text,
        modifier = modifier,
    )
}

/** COUI-Kit 17.0.3 新增的操作标签（默认平滑胶囊与拖动形变回弹）。 */
@Composable
fun CouiSettingsChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: CouiChipColors = CouiChipDefaults.colors(),
    icon: (@Composable () -> Unit)? = null,
) {
    Chip(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        icon = icon,
    ) {
        Text(
            text = text,
            kind = CouiTextKind.Chip,
        )
    }
}

/** COUI-Kit 设置行之间的官方细分隔。 */
@Composable
fun CouiSettingsDivider(modifier: Modifier = Modifier) {
    Divider(modifier = modifier)
}

/** COUI-Kit 设置开关行：整行和开关都可操作，状态仍由宿主持有。 */
@Composable
fun CouiSettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = CouiPageDefaults.rowPadding,
        vertical = CouiPageDefaults.contentPadding,
    ),
) {
    CouiSettingsRow(
        title = title,
        summary = summary,
        modifier = modifier,
        enabled = enabled,
        contentPadding = contentPadding,
        onClick = { onCheckedChange(!checked) },
        trailing = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
            )
        },
    )
}

/** COUI-Kit 设置跳转行，末端使用库内主题色和无障碍装饰图标。 */
@Composable
fun CouiSettingsNavigationRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    contentDescription: String? = null,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = CouiPageDefaults.rowPadding,
        vertical = CouiPageDefaults.contentPadding,
    ),
) {
    CouiSettingsRow(
        title = title,
        summary = summary,
        modifier = modifier,
        enabled = enabled,
        contentPadding = contentPadding,
        onClick = onClick,
        trailing = {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = CouiIcons.Filled.Next,
                contentDescription = contentDescription,
                tint = CouiTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
}

@Composable
private fun CouiSettingsRow(
    title: String,
    modifier: Modifier,
    summary: String?,
    enabled: Boolean,
    contentPadding: PaddingValues,
    onClick: (() -> Unit)?,
    trailing: @Composable () -> Unit,
) {
    val textAlpha = if (enabled) 1f else DisabledAlpha
    val summaryContent: (@Composable () -> Unit)? = summary?.let { value ->
        {
            Text(
                text = value,
                kind = CouiTextKind.ItemSummary,
                color = CouiTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.alpha(textAlpha),
                textAlign = androidx.compose.ui.text.style.TextAlign.Start,
            )
        }
    }
    Item(
        modifier = modifier
            .fillMaxWidth(),
        summary = summaryContent,
        trailing = trailing,
        onClick = if (enabled) onClick else null,
        enabled = enabled,
        contentPadding = contentPadding,
        title = {
            Text(
                text = title,
                kind = CouiTextKind.ItemTitle,
                modifier = Modifier.alpha(textAlpha),
                textAlign = androidx.compose.ui.text.style.TextAlign.Start,
            )
        },
    )
}
