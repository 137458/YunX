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

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.itos.coui.textfield.CouiTextFieldDefaults
import com.itos.coui.textfield.TextField
import com.itos.coui.textfield.UnderlinedTextField
import com.itos.coui.theme.CouiTheme

@Composable
internal fun couiTextFieldTextStyle(): TextStyle = CouiTextFieldDefaults.textStyle()

/** 只接收共享编辑状态，避免皮肤切换重建输入状态或绕过外部值同步。 */
@Composable
internal fun CouiTextFieldState(
    state: TextFieldState,
    modifier: Modifier,
    label: String,
    useLabelAsPlaceholder: Boolean,
    enabled: Boolean,
    readOnly: Boolean,
    inputTransformation: InputTransformation?,
    outputTransformation: OutputTransformation?,
    textStyle: TextStyle,
    keyboardOptions: KeyboardOptions,
    onKeyboardAction: KeyboardActionHandler?,
    lineLimits: TextFieldLineLimits,
    leading: @Composable (() -> Unit)?,
    trailing: @Composable (() -> Unit)?,
    interactionSource: MutableInteractionSource?,
    underlined: Boolean = false,
) {
    val multiline = lineLimits as? TextFieldLineLimits.MultiLine
    val minLines = multiline?.minHeightInLines ?: 1
    val maxLines = multiline?.maxHeightInLines ?: 1
    val title = label.takeIf { !useLabelAsPlaceholder && it.isNotEmpty() }
    val placeholder = label.takeIf { useLabelAsPlaceholder && it.isNotEmpty() }

    if (underlined) {
        UnderlinedTextField(
            modifier = modifier,
            state = state,
            enabled = enabled,
            readOnly = readOnly,
            clearable = false,
            minLines = minLines,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            inputTransformation = inputTransformation,
            outputTransformation = outputTransformation,
            interactionSource = interactionSource,
            dark = CouiTheme.isDark,
            textStyle = textStyle,
            title = title,
            placeholder = placeholder,
            leading = leading,
            trailing = trailing,
        )
    } else {
        TextField(
            modifier = modifier,
            state = state,
            enabled = enabled,
            readOnly = readOnly,
            minLines = minLines,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            inputTransformation = inputTransformation,
            outputTransformation = outputTransformation,
            interactionSource = interactionSource,
            dark = CouiTheme.isDark,
            textStyle = textStyle,
            title = title,
            placeholder = placeholder,
            leading = leading,
            trailing = trailing,
        )
    }
}

/** COUI 尚无公开的安全密码组件，只替换外壳，不以显示掩码代替安全编辑内核。 */
@Composable
internal fun CouiPasswordFieldState(
    state: TextFieldState,
    visible: Boolean,
    modifier: Modifier,
    label: String,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    onKeyboardAction: KeyboardActionHandler?,
    leading: @Composable (() -> Unit)?,
    trailing: @Composable (() -> Unit)?,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val colors = CouiTextFieldDefaults.underlinedColors(CouiTheme.isDark)
    val textStyle = CouiTextFieldDefaults.textStyle()
    val indicatorColor = when {
        !enabled -> colors.disabled
        focused -> colors.focusedIndicator
        else -> colors.indicator
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CouiTextFieldDefaults.minHeight)
            .drawBehind {
                val strokeWidth = (if (enabled && focused) 2.dp else 1.dp).toPx()
                val y = size.height - strokeWidth / 2f
                drawLine(
                    color = indicatorColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokeWidth,
                )
            }
            .padding(CouiTextFieldDefaults.underlinedContentPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (state.text.isEmpty() && label.isNotEmpty()) {
                BasicText(
                    text = label,
                    style = textStyle.copy(color = if (enabled) colors.placeholder else colors.disabled),
                    maxLines = 1,
                    modifier = Modifier.clearAndSetSemantics { },
                )
            }
            BasicSecureTextField(
                state = state,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        if (label.isNotEmpty()) contentDescription = label
                    },
                enabled = enabled,
                textObfuscationMode = if (visible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
                textStyle = textStyle.copy(color = if (enabled) colors.text else colors.disabled),
                keyboardOptions = keyboardOptions,
                onKeyboardAction = onKeyboardAction,
                interactionSource = interactionSource,
                cursorBrush = SolidColor(colors.cursor),
            )
        }
        trailing?.invoke()
    }
}
