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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.itos.coui.chip.Chip
import com.itos.coui.chip.CouiChipColors
import com.itos.coui.chip.CouiChipDefaults
import com.itos.coui.icon.Icon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Footer
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.switch.Switch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme

private const val DisabledAlpha = 0.38f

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
