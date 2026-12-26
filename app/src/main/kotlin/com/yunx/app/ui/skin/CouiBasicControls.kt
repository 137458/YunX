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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.button.CouiButtonColors
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.checkbox.CouiCheckboxDefaults
import com.itos.coui.theme.CouiTheme
import com.itos.coui.button.Button as CouiButton
import com.itos.coui.checkbox.Checkbox as CouiCheckbox
import com.itos.coui.radiobutton.RadioButton as CouiRadioButton
import com.itos.coui.slider.Slider as CouiSlider
import com.itos.coui.switch.Switch as CouiSwitch

@Composable
internal fun CouiSkinButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    minWidth: Dp?,
    minHeight: Dp?,
    colors: CouiButtonColors?,
    primary: Boolean,
    contentPadding: PaddingValues?,
    content: @Composable RowScope.() -> Unit,
) {
    val style = if (primary) CouiButtonStyle.Primary else CouiButtonStyle.Secondary
    val resolvedColors = colors ?: CouiButtonDefaults.secondaryColors()
    val sizedModifier = modifier
        .then(if (minWidth != null) Modifier.defaultMinSize(minWidth = minWidth) else Modifier)
        .then(if (minHeight != null) Modifier.defaultMinSize(minHeight = minHeight) else Modifier)
    CouiButton(
        modifier = sizedModifier,
        onClick = onClick,
        enabled = enabled,
        style = style,
        colors = resolvedColors,
        contentPadding = contentPadding ?: CouiButtonDefaults.contentPadding,
        content = content,
    )
}

@Composable
internal fun CouiSkinTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    colors: CouiButtonColors?,
    textStyle: TextStyle?,
) {
    val resolvedColors = colors ?: CouiButtonDefaults.transparentColors()
    val contentColor = if (enabled) resolvedColors.content else resolvedColors.disabledContent
    val textColor = textStyle?.color?.takeIf { enabled && it != Color.Unspecified } ?: contentColor
    CouiButton(
        modifier = modifier,
        onClick = onClick,
        enabled = enabled,
        style = CouiButtonStyle.Transparent,
        colors = resolvedColors,
    ) {
        BasicText(
            text = text,
            style = CouiButtonDefaults.textStyle().merge(textStyle).copy(color = textColor),
        )
    }
}

/** 使用无高版本材质渲染器依赖的官方 Button，兼容最低 API 31。 */
@Composable
internal fun CouiSkinIconButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    content: @Composable () -> Unit,
) {
    CouiButton(
        modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
        onClick = onClick,
        enabled = enabled,
        style = CouiButtonStyle.Transparent,
        colors = CouiButtonDefaults.transparentColors(),
        contentPadding = PaddingValues(10.dp),
    ) {
        content()
    }
}

@Composable
internal fun CouiSkinCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier,
    enabled: Boolean,
) {
    val colors = CouiCheckboxDefaults.colors(CouiTheme.colorScheme.controlAccent, CouiTheme.isDark)
    val mixed = state == ToggleableState.Indeterminate
    val interactionModifier = if (onClick == null) {
        Modifier.semantics {
            toggleableState = state
            role = Role.Checkbox
            if (!enabled) disabled()
        }
    } else {
        Modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .triStateToggleable(state = state, enabled = enabled, role = Role.Checkbox, onClick = onClick)
    }
    Box(modifier = modifier.then(interactionModifier), contentAlignment = Alignment.Center) {
        CouiCheckbox(
            modifier = Modifier
                .clearAndSetSemantics { }
                .drawWithContent {
                    drawContent()
                    // alpha2 只有二态图形；混合态沿用原生容器，仅补充短横线。
                    if (mixed) {
                        drawLine(
                            color = if (enabled) colors.checkmark else colors.disabledCheckmark,
                            start = Offset(size.width * 0.3f, size.height * 0.5f),
                            end = Offset(size.width * 0.7f, size.height * 0.5f),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                },
            checked = state != ToggleableState.Off,
            enabled = enabled,
            colors = if (mixed) {
                colors.copy(checkmark = Color.Transparent, disabledCheckmark = Color.Transparent)
            } else {
                colors
            },
        )
    }
}

@Composable
internal fun CouiSkinSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier,
    enabled: Boolean,
) {
    CouiSwitch(
        modifier = modifier,
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
    )
}

@Composable
internal fun CouiSkinRadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier,
    enabled: Boolean,
) {
    val interactionModifier = if (onClick == null) {
        Modifier.semantics {
            this.selected = selected
            role = Role.RadioButton
            if (!enabled) disabled()
        }
    } else {
        Modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
    }
    Box(modifier = modifier.then(interactionModifier), contentAlignment = Alignment.Center) {
        CouiRadioButton(
            modifier = Modifier.clearAndSetSemantics { },
            selected = selected,
            enabled = enabled,
        )
    }
}

@Composable
internal fun CouiSkinSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChangeFinished: (() -> Unit)?,
) {
    CouiSlider(
        modifier = modifier,
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished ?: {},
    )
}
