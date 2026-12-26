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

import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.yunx.app.ui.skin.CouiPasswordFieldState
import com.yunx.app.ui.skin.CouiTextFieldState
import com.yunx.app.ui.skin.LocalUiSkin
import com.yunx.app.ui.skin.UiSkin
import com.yunx.app.ui.skin.couiTextFieldTextStyle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TextFieldColors
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.glass.GlassTextFieldDefaults
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 将外部受控的 `(value, onValueChange)` 安全桥接到 Compose 1.13 / Miuix 0.9.5 推荐的
 * [TextFieldState] 上：
 * - 外部值变动且与当前文本不一致时才回写，避免用户输入回传时重置光标；
 * - 内部变更跳过首帧初始值，避免无意义触发 `onValueChange`；
 * - 保持 ViewModel / 调用方既有签名不变。
 */
@Composable
fun rememberSyncedTextFieldState(
    value: String,
    onValueChange: (String) -> Unit,
): TextFieldState {
    val state = rememberTextFieldState(initialText = value)
    val latestValue by rememberUpdatedState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)

    LaunchedEffect(value) {
        if (state.text.toString() != value) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .drop(1)
            .distinctUntilChanged()
            .collect { current ->
                if (current != latestValue) {
                    latestOnValueChange(current)
                }
            }
    }

    return state
}

/**
 * 双皮肤 State-based 输入框；分派前创建同步状态，两套组件不额外复制文本与光标。
 */
@Composable
fun SyncedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize? = null,
    colors: TextFieldColors? = null,
    cornerRadius: Dp? = null,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    textStyle: TextStyle = if (LocalUiSkin.current == UiSkin.COUI) {
        couiTextFieldTextStyle()
    } else {
        MiuixTheme.textStyles.main
    },
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
) {
    val state = rememberSyncedTextFieldState(value = value, onValueChange = onValueChange)
    val lineLimits = if (singleLine || maxLines == 1) {
        TextFieldLineLimits.SingleLine
    } else {
        TextFieldLineLimits.MultiLine(
            minHeightInLines = minLines.coerceAtLeast(1),
            maxHeightInLines = maxLines.coerceAtLeast(minLines.coerceAtLeast(1)),
        )
    }
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiTextFieldState(
            state = state,
            modifier = modifier,
            label = label,
            useLabelAsPlaceholder = useLabelAsPlaceholder,
            enabled = enabled,
            readOnly = readOnly,
            inputTransformation = inputTransformation,
            outputTransformation = outputTransformation,
            textStyle = textStyle,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            lineLimits = lineLimits,
            leading = leadingIcon,
            trailing = trailingIcon,
            interactionSource = interactionSource,
        )
        return
    }
    TextField(
        state = state,
        modifier = modifier,
        insideMargin = insideMargin ?: TextFieldDefaults.InsideMargin,
        colors = colors ?: TextFieldDefaults.textFieldColors(),
        cornerRadius = cornerRadius ?: TextFieldDefaults.CornerRadius,
        label = label,
        useLabelAsPlaceholder = useLabelAsPlaceholder,
        enabled = enabled,
        readOnly = readOnly,
        inputTransformation = inputTransformation,
        outputTransformation = outputTransformation,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        interactionSource = interactionSource,
    )
}

/**
 * 浮层输入框：Miuix 使用 GlassTextField，COUI 使用原生 UnderlinedTextField。
 */
@Composable
fun SyncedGlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize? = null,
    colors: TextFieldColors? = null,
    cornerRadius: Dp? = null,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    textStyle: TextStyle = if (LocalUiSkin.current == UiSkin.COUI) {
        couiTextFieldTextStyle()
    } else {
        MiuixTheme.textStyles.main
    },
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
) {
    val state = rememberSyncedTextFieldState(value = value, onValueChange = onValueChange)
    val lineLimits = if (singleLine || maxLines == 1) {
        TextFieldLineLimits.SingleLine
    } else {
        TextFieldLineLimits.MultiLine(
            minHeightInLines = minLines.coerceAtLeast(1),
            maxHeightInLines = maxLines.coerceAtLeast(minLines.coerceAtLeast(1)),
        )
    }
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiTextFieldState(
            state = state,
            modifier = modifier,
            label = label,
            useLabelAsPlaceholder = useLabelAsPlaceholder,
            enabled = enabled,
            readOnly = readOnly,
            inputTransformation = inputTransformation,
            outputTransformation = outputTransformation,
            textStyle = textStyle,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            lineLimits = lineLimits,
            leading = leadingIcon,
            trailing = trailingIcon,
            interactionSource = interactionSource,
            underlined = true,
        )
        return
    }
    GlassTextField(
        state = state,
        modifier = modifier,
        insideMargin = insideMargin ?: GlassTextFieldDefaults.InsideMargin,
        colors = colors ?: GlassTextFieldDefaults.textFieldColors(),
        cornerRadius = cornerRadius ?: GlassTextFieldDefaults.CornerRadius,
        label = label,
        useLabelAsPlaceholder = useLabelAsPlaceholder,
        enabled = enabled,
        readOnly = readOnly,
        inputTransformation = inputTransformation,
        outputTransformation = outputTransformation,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        interactionSource = interactionSource,
    )
}

/**
 * 密码输入框：基于 Compose Foundation 官方 `BasicSecureTextField`（取代已弃用的
 * `PasswordVisualTransformation`），复用 [rememberSyncedTextFieldState] 消除重复同步样板，
 * 并通过 [colors] 支持常规表面或玻璃浮层（传入 `GlassTextFieldDefaults.textFieldColors()`）。
 */
@Composable
fun SyncedPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    modifier: Modifier = Modifier,
    label: String = "",
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    cornerRadius: Dp? = null,
    colors: TextFieldColors? = null,
) {
    val state = rememberSyncedTextFieldState(value = value, onValueChange = onValueChange)
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiPasswordFieldState(
            state = state,
            visible = visible,
            modifier = modifier,
            label = label,
            enabled = enabled,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            leading = leadingIcon,
            trailing = trailingIcon,
        )
        return
    }
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val resolvedColors = colors ?: TextFieldDefaults.textFieldColors()
    val resolvedCornerRadius = cornerRadius ?: TextFieldDefaults.CornerRadius

    // 使用 miuix-squircle 原生 GPU SDF 修饰符（API 33+ 着色器平滑抗锯齿，低版本与关闭时自动回退）
    Row(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(color = resolvedColors.backgroundColor, cornerRadius = resolvedCornerRadius)
            .then(
                if (focused) Modifier.squircleBorder(
                    width = 1.5.dp,
                    color = resolvedColors.borderColor,
                    cornerRadius = resolvedCornerRadius,
                ) else Modifier
            )
            .padding(
                start = if (leadingIcon != null) 0.dp else 16.dp,
                end = if (trailingIcon != null) 4.dp else 16.dp,
                top = 12.dp,
                bottom = 12.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leadingIcon?.invoke()
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (state.text.isEmpty() && label.isNotEmpty()) {
                Text(
                    text = label,
                    style = MiuixTheme.textStyles.main,
                    color = resolvedColors.labelColor,
                    maxLines = 1,
                )
            }
            BasicSecureTextField(
                state = state,
                enabled = enabled,
                textObfuscationMode = if (visible) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
                textStyle = MiuixTheme.textStyles.main.copy(color = MiuixTheme.colorScheme.onSurface),
                keyboardOptions = keyboardOptions,
                onKeyboardAction = onKeyboardAction,
                interactionSource = interactionSource,
                cursorBrush = SolidColor(resolvedColors.borderColor),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        trailingIcon?.invoke()
    }
}
