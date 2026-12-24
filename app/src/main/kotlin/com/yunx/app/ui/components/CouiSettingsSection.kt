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

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.checkbox.Checkbox
import com.itos.coui.chip.Chip
import com.itos.coui.chip.CouiChipColors
import com.itos.coui.chip.CouiChipDefaults
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.CouiDialogPlacement
import com.itos.coui.dialog.Dialog
import com.itos.coui.dialog.LoadingDialog
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.icon.Icon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.input.CouiHapticFeedback
import com.itos.coui.input.performCouiHapticFeedback
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Footer
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.radiobutton.RadioButton
import com.itos.coui.sheet.BottomSheet
import com.itos.coui.sheet.CouiSheetButton
import com.itos.coui.slider.Slider
import com.itos.coui.switch.Switch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import com.yunx.app.ui.theme.isWideWindow

private const val DisabledAlpha = 0.38f
private val GroupEdgeExtraPadding = 2.dp

/**
 * COUI 多项分组内条目的位置：
 * 遵循 COUI-Kit 官方规范 —— 非单项 `Group`（可见项 > 1）的首项顶部、尾项底部各补 2.dp，
 * 且必须并入 `Item.contentPadding` 与 `defaultMinSize`，严禁在外层加 `Spacer` 留按压白缝。
 */
enum class CouiRowPosition {
    Single,
    First,
    Middle,
    Last,
}

/** 按下标与总项数计算 COUI 分组行位置。 */
fun couiRowPositionOf(index: Int, count: Int): CouiRowPosition = when {
    count <= 1 -> CouiRowPosition.Single
    index <= 0 -> CouiRowPosition.First
    index >= count - 1 -> CouiRowPosition.Last
    else -> CouiRowPosition.Middle
}

private fun couiRowContentPadding(position: CouiRowPosition): PaddingValues {
    val baseV = CouiPageDefaults.contentPadding
    val top = if (position == CouiRowPosition.First) baseV + GroupEdgeExtraPadding else baseV
    val bottom = if (position == CouiRowPosition.Last) baseV + GroupEdgeExtraPadding else baseV
    return PaddingValues(
        start = CouiPageDefaults.rowPadding,
        end = CouiPageDefaults.rowPadding,
        top = top,
        bottom = bottom,
    )
}

private fun couiRowMinHeight(position: CouiRowPosition): Dp = when (position) {
    CouiRowPosition.First, CouiRowPosition.Last -> CouiPageDefaults.rowMinHeight + GroupEdgeExtraPadding
    CouiRowPosition.Single, CouiRowPosition.Middle -> CouiPageDefaults.rowMinHeight
}

/**
 * 大屏（复用 `WindowLayout.isWideWindow` 唯一宽度判据，≥ 600dp）返回 `CouiDialogPlacement.Center`，
 * 否则贴底。遵循 COUI-Kit 17.0.3-alpha2 官方建议：由宿主按实际窗口宽度判断，分屏缩放自动响应。
 */
@Composable
fun rememberCouiDialogPlacement(): CouiDialogPlacement {
    val widthDp = LocalWindowInfo.current.containerDpSize.width.value.toInt()
    return if (isWideWindow(widthDp)) CouiDialogPlacement.Center else CouiDialogPlacement.Bottom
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
 * COUI-Kit 自适应弹窗封装（支持纯文本说明或自定义 [content] 槽位）：
 * - 自动按窗口宽度切换大屏居中 / 小屏贴底；
 * - API 33+ 且有窗口背景源时显式开启模糊材质，低版本自动退回不透明表面；
 * - 调用处保持常驻组合，仅通过 [visible] 控制显隐以保留退场动画。
 */
@Composable
fun CouiAdaptiveDialog(
    visible: Boolean,
    title: String,
    confirmAction: CouiDialogAction,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    message: String? = null,
    dismissAction: CouiDialogAction? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val backdrop = rememberCouiWindowBackdrop()
    val dark = CouiTheme.isDark
    val material = if (CouiDialogDefaults.isMaterialSupported() && backdrop != null) {
        CouiDialogDefaults.material(dark)
    } else {
        null
    }
    if (content != null) {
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
            content = content,
        )
    } else {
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
}

/** COUI-Kit 自适应加载弹窗（固定居中，API 33+ 自动启用窗口模糊材质，调用处保持常驻组合）。 */
@Composable
fun CouiAdaptiveLoadingDialog(
    visible: Boolean,
    message: String,
    onDismissRequest: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val backdrop = rememberCouiWindowBackdrop()
    val material = if (CouiDialogDefaults.isMaterialSupported() && backdrop != null) {
        CouiDialogDefaults.material(CouiTheme.isDark)
    } else {
        null
    }
    LoadingDialog(
        visible = visible,
        message = message,
        onDismissRequest = onDismissRequest,
        material = material,
        backdrop = backdrop,
        modifier = modifier,
    )
}

/** COUI-Kit 的设置分组，统一标题、可选底部说明、卡片圆角和页边距。 */
@Composable
fun CouiSettingsGroup(
    title: String? = null,
    modifier: Modifier = Modifier,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Group(
        modifier = modifier,
        title = title,
        footer = footer,
        colors = CouiPageDefaults.themeColors(),
        content = content,
    )
}

/** COUI-Kit 分组底部辅助说明，复用官方 `Footer` 排版与留白。 */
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

/**
 * COUI-Kit 官方规范设置开关行：
 * - 整行通过 `couiButtonFeedback` + `toggleable` 管理点击反馈与无障碍语义（省略 `Item.onClick` 防双重反馈）；
 * - 尾部 `Switch` 共享同一 `MutableInteractionSource` 并保留拖动吸附切换；
 * - 切换时触发 COUI 原生 `CouiHapticFeedback.Switch` 触感反馈；
 * - 支持 [position] 自动应用多项分组首尾 2.dp 规范与异步 [loading] 态。
 */
@Composable
fun CouiSettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingDescription: String? = null,
    position: CouiRowPosition = CouiRowPosition.Middle,
    contentPadding: PaddingValues = couiRowContentPadding(position),
) {
    val view = LocalView.current
    val source = remember { MutableInteractionSource() }
    val interactive = enabled && !loading
    val onToggle: (Boolean) -> Unit = { target ->
        view.performCouiHapticFeedback(CouiHapticFeedback.Switch)
        onCheckedChange(target)
    }
    CouiSettingsRow(
        title = title,
        summary = summary,
        modifier = modifier
            .defaultMinSize(minHeight = couiRowMinHeight(position))
            .couiButtonFeedback(CouiTheme.isDark, source, interactive, list = true)
            .toggleable(
                value = checked,
                interactionSource = source,
                indication = null,
                enabled = interactive,
                role = Role.Switch,
                onValueChange = onToggle,
            ),
        enabled = enabled,
        contentPadding = contentPadding,
        onClick = null,
        trailing = {
            Switch(
                checked = checked,
                onCheckedChange = null,
                onDragCheckedChange = onToggle,
                interactionSource = source,
                enabled = enabled,
                loading = loading,
                loadingDescription = loadingDescription,
            )
        },
    )
}

/**
 * COUI-Kit 官方规范设置单选行（整行 `selectable` + `couiButtonFeedback` + `RadioButton`）。
 */
@Composable
fun CouiSettingsRadioRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    position: CouiRowPosition = CouiRowPosition.Middle,
    contentPadding: PaddingValues = couiRowContentPadding(position),
) {
    val source = remember { MutableInteractionSource() }
    CouiSettingsRow(
        title = title,
        summary = summary,
        modifier = modifier
            .defaultMinSize(minHeight = couiRowMinHeight(position))
            .couiButtonFeedback(CouiTheme.isDark, source, enabled, list = true)
            .selectable(
                selected = selected,
                interactionSource = source,
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            ),
        enabled = enabled,
        contentPadding = contentPadding,
        onClick = null,
        trailing = {
            RadioButton(
                selected = selected,
                enabled = enabled,
            )
        },
    )
}

/**
 * COUI-Kit 官方规范设置复选行（整行 `toggleable` + `couiButtonFeedback` + `Checkbox`）。
 */
@Composable
fun CouiSettingsCheckboxRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    position: CouiRowPosition = CouiRowPosition.Middle,
    contentPadding: PaddingValues = couiRowContentPadding(position),
) {
    val source = remember { MutableInteractionSource() }
    CouiSettingsRow(
        title = title,
        summary = summary,
        modifier = modifier
            .defaultMinSize(minHeight = couiRowMinHeight(position))
            .couiButtonFeedback(CouiTheme.isDark, source, enabled, list = true)
            .toggleable(
                value = checked,
                interactionSource = source,
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            ),
        enabled = enabled,
        contentPadding = contentPadding,
        onClick = null,
        trailing = {
            Checkbox(
                checked = checked,
                enabled = enabled,
            )
        },
    )
}

/**
 * COUI-Kit 设置滑块行：使用 COUI 原生 `Slider`（带分段步进吸附与触感反馈 `hapticEnabled = true`），
 * 顶部对齐标题与当前数值，避免跨库混用 Miuix SliderPreference 导致圆角与控件风格割裂。
 */
@Composable
fun CouiSettingsSliderRow(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    showTickMarks: Boolean = false,
    summary: String? = null,
    valueText: String? = null,
    enabled: Boolean = true,
    hapticEnabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    position: CouiRowPosition = CouiRowPosition.Middle,
) {
    val colors = CouiPageDefaults.themeColors()
    val baseV = CouiPageDefaults.contentPadding
    val topPad = if (position == CouiRowPosition.First) baseV + GroupEdgeExtraPadding else baseV
    val bottomPad = if (position == CouiRowPosition.Last) baseV + GroupEdgeExtraPadding else baseV
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = CouiPageDefaults.rowPadding,
                end = CouiPageDefaults.rowPadding,
                top = topPad,
                bottom = bottomPad,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                kind = CouiTextKind.ItemTitle,
                color = if (enabled) colors.title else colors.disabled,
                textAlign = TextAlign.Start,
                modifier = Modifier.weight(1f),
            )
            if (!valueText.isNullOrBlank()) {
                Text(
                    text = valueText,
                    kind = CouiTextKind.ItemSummary,
                    color = if (enabled) CouiTheme.colorScheme.controlAccent else colors.disabled,
                )
            }
        }
        if (!summary.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(CouiPageDefaults.summarySpacing))
            Text(
                text = summary,
                kind = CouiTextKind.ItemSummary,
                color = if (enabled) colors.summary else colors.disabled,
                textAlign = TextAlign.Start,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished ?: {},
            valueRange = valueRange,
            steps = steps,
            showTickMarks = showTickMarks,
            enabled = enabled,
            hapticEnabled = hapticEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = title },
        )
    }
}

/**
 * COUI-Kit 设置跳转行，末端使用官方 `CouiIcons.Filled.Next` 图标；
 * 支持可选 [onLongClick]（如长按「关于云析」进入开发调试、长按「QQ 群」复制群号），
 * 并在传了 [onLongClick] 时走 `couiButtonFeedback` + `combinedClickable`（省略 `Item.onClick` 防双重反馈）。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CouiSettingsNavigationRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    contentDescription: String? = null,
    position: CouiRowPosition = CouiRowPosition.Middle,
    contentPadding: PaddingValues = couiRowContentPadding(position),
) {
    val rowModifier = if (onLongClick != null) {
        val source = remember { MutableInteractionSource() }
        modifier
            .defaultMinSize(minHeight = couiRowMinHeight(position))
            .couiButtonFeedback(CouiTheme.isDark, source, enabled, list = true)
            .combinedClickable(
                interactionSource = source,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
    } else {
        modifier.defaultMinSize(minHeight = couiRowMinHeight(position))
    }

    CouiSettingsRow(
        title = title,
        summary = summary,
        modifier = rowModifier,
        enabled = enabled,
        contentPadding = contentPadding,
        onClick = if (onLongClick == null) onClick else null,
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
    val colors = CouiPageDefaults.themeColors()
    val textAlpha = if (enabled) 1f else DisabledAlpha
    val summaryContent: (@Composable () -> Unit)? = summary?.let { value ->
        {
            Text(
                text = value,
                kind = CouiTextKind.ItemSummary,
                color = if (enabled) colors.summary else colors.disabled,
                modifier = Modifier.alpha(textAlpha),
                textAlign = TextAlign.Start,
            )
        }
    }
    val titleContent: @Composable () -> Unit = {
        Text(
            text = title,
            kind = CouiTextKind.ItemTitle,
            color = if (enabled) colors.title else colors.disabled,
            modifier = Modifier.alpha(textAlpha),
            textAlign = TextAlign.Start,
        )
    }
    when {
        onClick != null && enabled && summaryContent != null -> Item(
            modifier = modifier.fillMaxWidth(),
            summary = summaryContent,
            trailing = trailing,
            onClick = onClick,
            enabled = true,
            contentPadding = contentPadding,
            title = titleContent,
        )
        onClick != null && enabled -> Item(
            modifier = modifier.fillMaxWidth(),
            trailing = trailing,
            onClick = onClick,
            enabled = true,
            contentPadding = contentPadding,
            title = titleContent,
        )
        summaryContent != null -> Item(
            modifier = modifier.fillMaxWidth(),
            summary = summaryContent,
            trailing = trailing,
            enabled = enabled,
            contentPadding = contentPadding,
            title = titleContent,
        )
        else -> Item(
            modifier = modifier.fillMaxWidth(),
            trailing = trailing,
            enabled = enabled,
            contentPadding = contentPadding,
            title = titleContent,
        )
    }
}
