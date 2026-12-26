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
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 皮肤无关的按钮颜色描述；仅在 Miuix 实现内部转换为 Miuix 类型。 */
data class SkinButtonColors(
    val color: Color,
    val disabledColor: Color,
    val contentColor: Color,
    val disabledContentColor: Color,
    val primary: Boolean = false,
)

/** 皮肤无关的文字按钮颜色描述。 */
data class SkinTextButtonColors(
    val color: Color,
    val disabledColor: Color,
    val textColor: Color,
    val disabledTextColor: Color,
)

/** 皮肤无关的卡片颜色描述。 */
data class SkinCardColors(
    val color: Color,
    val contentColor: Color,
)

/**
 * 两套皮肤共用的按钮默认值。
 *
 * 颜色描述不再暴露 Miuix 类型。这样调用方在 COUI 皮肤下不会为了组装参数而
 * 提前触碰 Miuix 的默认工厂；只有 Miuix 原生实现真正需要渲染时才做转换。
 */
object ButtonDefaults {
    // Miuix 0.9.5-rc06 的尺寸契约；纯数值可避免 COUI 调用方初始化 Miuix 默认对象。
    val MinWidth: Dp = 58.dp

    val MinHeight: Dp = 40.dp

    val CornerRadius: Dp = 16.dp

    val InsideMargin: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 13.dp)

    @Composable
    fun buttonColors(
        color: Color = SkinTheme.colorScheme.secondaryVariant,
        disabledColor: Color = SkinTheme.colorScheme.disabledSecondaryVariant,
        contentColor: Color = SkinTheme.colorScheme.onSecondaryVariant,
        disabledContentColor: Color = SkinTheme.colorScheme.disabledOnSecondaryVariant,
    ): SkinButtonColors = SkinButtonColors(
        color = color,
        disabledColor = disabledColor,
        contentColor = contentColor,
        disabledContentColor = disabledContentColor,
    )

    @Composable
    fun buttonColorsPrimary(
        color: Color = SkinTheme.colorScheme.primary,
        disabledColor: Color = SkinTheme.colorScheme.disabledPrimaryButton,
        contentColor: Color = SkinTheme.colorScheme.onPrimary,
        disabledContentColor: Color = SkinTheme.colorScheme.disabledOnPrimaryButton,
    ): SkinButtonColors = SkinButtonColors(
        color = color,
        disabledColor = disabledColor,
        contentColor = contentColor,
        disabledContentColor = disabledContentColor,
        primary = true,
    )

    @Composable
    fun textButtonColors(
        color: Color = SkinTheme.colorScheme.secondaryVariant,
        disabledColor: Color = SkinTheme.colorScheme.disabledSecondaryVariant,
        textColor: Color = SkinTheme.colorScheme.onSecondaryVariant,
        disabledTextColor: Color = SkinTheme.colorScheme.disabledOnSecondaryVariant,
    ): SkinTextButtonColors = SkinTextButtonColors(
        color = color,
        disabledColor = disabledColor,
        textColor = textColor,
        disabledTextColor = disabledTextColor,
    )

    @Composable
    fun textButtonColorsPrimary(
        color: Color = SkinTheme.colorScheme.primary,
        disabledColor: Color = SkinTheme.colorScheme.disabledPrimaryButton,
        textColor: Color = SkinTheme.colorScheme.onPrimary,
        disabledTextColor: Color = SkinTheme.colorScheme.disabledOnPrimaryButton,
    ): SkinTextButtonColors = SkinTextButtonColors(
        color = color,
        disabledColor = disabledColor,
        textColor = textColor,
        disabledTextColor = disabledTextColor,
    )
}

/** 文字按钮的独立别名，便于调用方按组件名称迁移。 */
object TextButtonDefaults {
    @Composable
    fun textButtonColors(
        color: Color = SkinTheme.colorScheme.secondaryVariant,
        disabledColor: Color = SkinTheme.colorScheme.disabledSecondaryVariant,
        textColor: Color = SkinTheme.colorScheme.onSecondaryVariant,
        disabledTextColor: Color = SkinTheme.colorScheme.disabledOnSecondaryVariant,
    ): SkinTextButtonColors = ButtonDefaults.textButtonColors(
        color = color,
        disabledColor = disabledColor,
        textColor = textColor,
        disabledTextColor = disabledTextColor,
    )

    @Composable
    fun textButtonColorsPrimary(
        color: Color = SkinTheme.colorScheme.primary,
        disabledColor: Color = SkinTheme.colorScheme.disabledPrimaryButton,
        textColor: Color = SkinTheme.colorScheme.onPrimary,
        disabledTextColor: Color = SkinTheme.colorScheme.disabledOnPrimaryButton,
    ): SkinTextButtonColors = ButtonDefaults.textButtonColorsPrimary(
        color = color,
        disabledColor = disabledColor,
        textColor = textColor,
        disabledTextColor = disabledTextColor,
    )
}

/** 两套皮肤共用的卡片默认值。 */
object CardDefaults {
    val CornerRadius: Dp = 16.dp

    val InsideMargin: PaddingValues = PaddingValues(0.dp)

    @Composable
    fun defaultColors(
        color: Color = SkinTheme.colorScheme.surfaceContainer,
        contentColor: Color = SkinTheme.colorScheme.onSurfaceContainer,
    ): SkinCardColors = SkinCardColors(
        color = color,
        contentColor = contentColor,
    )
}
