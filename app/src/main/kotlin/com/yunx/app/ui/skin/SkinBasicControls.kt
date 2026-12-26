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

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.itos.coui.button.CouiButtonColors
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.theme.LocalCouiContentColor
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.RadioButton as MiuixRadioButton
import top.yukonga.miuix.kmp.basic.Slider as MiuixSlider
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.theme.LocalContentColor as MiuixLocalContentColor

/**
 * 仅暴露两套皮肤都支持的公共交互参数。圆角属于 Miuix 外观，COUI 使用官方胶囊形状。
 * 不接收无法向 COUI 原语传递的 interactionSource 或 indication，避免静默丢弃交互配置。
 */
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp? = null,
    minWidth: Dp? = null,
    minHeight: Dp? = null,
    colors: SkinButtonColors? = null,
    insideMargin: PaddingValues? = null,
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiSkinButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            minWidth = minWidth,
            minHeight = minHeight,
            colors = couiButtonColors(colors),
            primary = colors?.primary == true,
            contentPadding = insideMargin,
        ) {
            CompositionLocalProvider(MiuixLocalContentColor provides LocalCouiContentColor.current) {
                content()
            }
        }
    } else {
        MiuixButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            cornerRadius = cornerRadius ?: ButtonDefaults.CornerRadius,
            minWidth = minWidth ?: ButtonDefaults.MinWidth,
            minHeight = minHeight ?: ButtonDefaults.MinHeight,
            colors = colors?.toMiuix() ?: top.yukonga.miuix.kmp.basic.ButtonDefaults.buttonColors(
                color = SkinTheme.colorScheme.secondaryVariant,
                disabledColor = SkinTheme.colorScheme.disabledSecondaryVariant,
                contentColor = SkinTheme.colorScheme.onSecondaryVariant,
                disabledContentColor = SkinTheme.colorScheme.disabledOnSecondaryVariant,
            ),
            insideMargin = insideMargin ?: ButtonDefaults.InsideMargin,
            content = content,
        )
    }
}

@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SkinTextButtonColors? = null,
    textStyle: TextStyle? = null,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiSkinTextButton(
            text = text,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            colors = couiTextButtonColors(colors),
            textStyle = textStyle,
        )
    } else {
        MiuixTextButton(
            text = text,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            colors = colors?.toMiuix() ?: top.yukonga.miuix.kmp.basic.ButtonDefaults.textButtonColors(
                color = SkinTheme.colorScheme.secondaryVariant,
                disabledColor = SkinTheme.colorScheme.disabledSecondaryVariant,
                textColor = SkinTheme.colorScheme.onSecondaryVariant,
                disabledTextColor = SkinTheme.colorScheme.disabledOnSecondaryVariant,
            ),
            textStyle = textStyle,
        )
    }
}

@Composable
private fun couiButtonColors(colors: SkinButtonColors?): CouiButtonColors? {
    if (colors == null) return null
    val base = if (colors.primary) {
        CouiButtonDefaults.primaryColors()
    } else {
        CouiButtonDefaults.secondaryColors()
    }
    return base.copy(
        surface = colors.color,
        content = colors.contentColor,
        disabledSurface = colors.disabledColor,
        disabledContent = colors.disabledContentColor,
    )
}

@Composable
private fun couiTextButtonColors(colors: SkinTextButtonColors?): CouiButtonColors? {
    if (colors == null) return null
    return CouiButtonDefaults.transparentColors().copy(
        surface = colors.color,
        content = colors.textColor,
        disabledSurface = colors.disabledColor,
        disabledContent = colors.disabledTextColor,
    )
}

@Composable
private fun SkinButtonColors.toMiuix() = top.yukonga.miuix.kmp.basic.ButtonDefaults.buttonColors(
    color = color,
    disabledColor = disabledColor,
    contentColor = contentColor,
    disabledContentColor = disabledContentColor,
)

@Composable
private fun SkinTextButtonColors.toMiuix() = top.yukonga.miuix.kmp.basic.ButtonDefaults.textButtonColors(
    color = color,
    disabledColor = disabledColor,
    textColor = textColor,
    disabledTextColor = disabledTextColor,
)

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiSkinIconButton(onClick, modifier, enabled) {
            CompositionLocalProvider(MiuixLocalContentColor provides LocalCouiContentColor.current) {
                content()
            }
        }
    } else {
        MiuixIconButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
    }
}

@Composable
fun Checkbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiSkinCheckbox(state, onClick, modifier, enabled)
    } else {
        MiuixCheckbox(state = state, onClick = onClick, modifier = modifier, enabled = enabled)
    }
}

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiSkinSwitch(checked, onCheckedChange, modifier, enabled)
    } else {
        MiuixSwitch(checked = checked, onCheckedChange = onCheckedChange, modifier = modifier, enabled = enabled)
    }
}

@Composable
fun RadioButton(
    selected: Boolean,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiSkinRadioButton(selected, onClick, modifier, enabled)
    } else {
        MiuixRadioButton(selected = selected, onClick = onClick, modifier = modifier, enabled = enabled)
    }
}

@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiSkinSlider(value, onValueChange, modifier, enabled, valueRange, steps, onValueChangeFinished)
    } else {
        MiuixSlider(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
        )
    }
}
