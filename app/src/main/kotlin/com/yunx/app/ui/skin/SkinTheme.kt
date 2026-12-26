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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.slider.CouiSliderDefaults
import com.itos.coui.theme.CouiTheme
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.TextStyles

/**
 * 共享页面读取的语义主题接缝。
 *
 * 业务页面仍可暂时使用 `SkinTheme as MiuixTheme`，但 COUI 皮肤下返回的并不是
 * Miuix 默认色板，而是由同一根 [CouiSkinHost] 提供的 COUI 色板映射。这样迁移
 * 期间不需要复制页面状态，也不会让页面在 COUI 皮肤里继续读取固定的 Miuix 颜色。
 * 只有这个接缝允许同时依赖两套主题类型。
 */
internal object SkinTheme {
    val colorScheme: Colors
        @Composable get() {
            val miuixColors = MiuixTheme.colorScheme
            if (LocalUiSkin.current != UiSkin.COUI) return miuixColors

            val couiColors = CouiTheme.colorScheme
            val dark = CouiTheme.isDark
            val primaryButton = CouiButtonDefaults.primaryColors(dark)
            val secondaryButton = CouiButtonDefaults.secondaryColors(dark)
            val dialog = CouiDialogDefaults.themeColors(dark)
            val slider = CouiSliderDefaults.colors(couiColors.controlAccent, dark)
            val disabledSlider = CouiSliderDefaults.colors(couiColors.controlAccent, dark, false)
            return remember(couiColors, primaryButton, secondaryButton, dialog, slider, disabledSlider) {
                val accentContainer = couiColors.accent.copy(alpha = 0.14f).compositeOver(couiColors.card)
                val errorContainer = dialog.destructive.copy(alpha = 0.14f).compositeOver(couiColors.card)
                // Colors 仅作迁移期的数据载体，全部角色均在这里取自当前 COUI 主题。
                miuixColors.copy(
                    primary = primaryButton.surface,
                    onPrimary = primaryButton.content,
                    primaryVariant = accentContainer,
                    onPrimaryVariant = couiColors.accentOnSurface,
                    error = dialog.destructive,
                    onError = primaryButton.content,
                    errorContainer = errorContainer,
                    onErrorContainer = dialog.destructive,
                    disabledPrimary = primaryButton.disabledSurface,
                    disabledOnPrimary = primaryButton.disabledContent,
                    disabledPrimaryButton = primaryButton.disabledSurface,
                    disabledOnPrimaryButton = primaryButton.disabledContent,
                    disabledPrimarySlider = disabledSlider.activeTrack,
                    primaryContainer = accentContainer,
                    onPrimaryContainer = couiColors.accentOnSurface,
                    secondary = secondaryButton.surface,
                    onSecondary = secondaryButton.content,
                    secondaryVariant = secondaryButton.surface,
                    onSecondaryVariant = secondaryButton.content,
                    disabledSecondary = secondaryButton.disabledSurface,
                    disabledOnSecondary = secondaryButton.disabledContent,
                    disabledSecondaryVariant = secondaryButton.disabledSurface,
                    disabledOnSecondaryVariant = secondaryButton.disabledContent,
                    secondaryContainer = couiColors.container,
                    onSecondaryContainer = couiColors.onSurface,
                    secondaryContainerVariant = couiColors.menuSurface,
                    onSecondaryContainerVariant = couiColors.onSurfaceVariant,
                    tertiaryContainer = couiColors.container,
                    onTertiaryContainer = couiColors.onSurface,
                    tertiaryContainerVariant = couiColors.menuSurface,
                    background = couiColors.background,
                    onBackground = couiColors.onSurface,
                    onBackgroundVariant = couiColors.onSurfaceVariant,
                    surface = couiColors.surface,
                    onSurface = couiColors.onSurface,
                    surfaceVariant = couiColors.container,
                    onSurfaceSecondary = couiColors.onSurfaceVariant,
                    onSurfaceVariantSummary = couiColors.onSurfaceVariant,
                    onSurfaceVariantActions = couiColors.accentOnSurface,
                    disabledOnSurface = secondaryButton.disabledContent,
                    surfaceContainer = couiColors.card,
                    onSurfaceContainer = couiColors.onSurface,
                    onSurfaceContainerVariant = couiColors.onSurfaceVariant,
                    surfaceContainerHigh = couiColors.menuSurface,
                    onSurfaceContainerHigh = couiColors.onSurface,
                    surfaceContainerHighest = couiColors.container,
                    onSurfaceContainerHighest = couiColors.onSurface,
                    outline = couiColors.outlineVariant,
                    dividerLine = couiColors.outlineVariant,
                    windowDimming = Color.Black.copy(alpha = dialog.dimAmount),
                    sliderKeyPoint = slider.inactiveTick,
                    sliderKeyPointForeground = slider.activeTick,
                    sliderBackground = slider.inactiveTrack,
                )
            }
        }

    val textStyles: TextStyles
        @Composable get() {
            val miuixStyles = MiuixTheme.textStyles
            if (LocalUiSkin.current != UiSkin.COUI) return miuixStyles

            val typography = CouiTheme.typography
            return remember(miuixStyles, typography) {
                val body = typography.body
                val menu = typography.menuItem
                val label = typography.label
                miuixStyles.copy(
                    main = body,
                    paragraph = body,
                    body1 = body,
                    body2 = menu,
                    button = menu,
                    footnote1 = label,
                    footnote2 = label,
                    headline1 = body.copy(fontSize = 30.sp, fontWeight = FontWeight.Bold),
                    headline2 = body.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                    subtitle = menu.copy(fontWeight = FontWeight.Medium),
                    title1 = menu.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                    title2 = menu.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                    title3 = menu.copy(fontSize = 18.sp, fontWeight = FontWeight.Medium),
                    title4 = menu.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium),
                )
            }
        }
}
