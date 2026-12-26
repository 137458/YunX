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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.itos.coui.theme.CouiColorScheme
import com.itos.coui.theme.CouiPresets
import com.itos.coui.theme.CouiTheme as CouiKitTheme
import com.itos.coui.theme.CouiTypography
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** COUI 原生主题宿主；颜色与字体从同一根 Miuix 主题派生，页面不再单独拼色。 */
@Composable
internal fun CouiSkinHost(
    dark: Boolean,
    colors: Colors,
    isAmoled: Boolean,
    content: @Composable () -> Unit,
) {
    val couiColors = remember(colors, dark, isAmoled) {
        buildCouiColorScheme(colors, dark)
    }
    val textStyles = MiuixTheme.textStyles
    val typography = remember(textStyles) {
        CouiTypography(
            body = textStyles.body1,
            label = textStyles.footnote1,
            menuItem = textStyles.body2,
            chipLabelFontFamily = textStyles.body2.fontFamily,
            dialogTitleFontFamily = textStyles.title4.fontFamily,
            dialogMessageFontFamily = textStyles.body2.fontFamily,
            dialogButtonFontFamily = textStyles.body1.fontFamily,
            dialogInputFontFamily = textStyles.body1.fontFamily,
            dialogCounterFontFamily = textStyles.footnote1.fontFamily,
        )
    }
    val materialTint = if (dark && isAmoled) Color.Transparent else colors.surface

    CouiKitTheme(
        darkTheme = dark,
        colorScheme = couiColors,
        typography = typography,
        materialTint = materialTint,
    ) {
        CouiSkinPages.provideRootBackdrop {
            CompositionLocalProvider(LocalSkinPages provides CouiSkinPages, content = content)
        }
    }
}

internal fun buildCouiColorScheme(colors: Colors, isDark: Boolean): CouiColorScheme {
    val accentOnSurface = if (isDark) colors.onPrimaryVariant else colors.primary
    return (if (isDark) CouiPresets.Dark else CouiPresets.Light).copy(
        accent = colors.primary,
        onAccent = colors.onPrimary,
        surface = colors.surface,
        container = colors.surfaceContainer,
        onSurface = colors.onSurface,
        onSurfaceVariant = colors.onSurfaceSecondary,
        outlineVariant = colors.dividerLine,
        accentOnSurface = accentOnSurface,
        menuSurface = colors.surfaceContainerHigh,
        checkboxAccent = colors.primary,
        menuCheckboxAccent = accentOnSurface,
        background = colors.background,
        card = colors.surfaceContainer,
        barMaterialBase = colors.surface,
        controlAccentOverride = resolveCouiControlAccent(colors.primary),
    )
}

internal fun resolveCouiControlAccent(accent: Color): Color {
    if (accent.luminance() <= COUI_CONTROL_ACCENT_MAX_LUMINANCE) return accent

    var low = 0f
    var high = 1f
    repeat(12) {
        val amount = (low + high) * 0.5f
        if (lerp(accent, Color.Black, amount).luminance() > COUI_CONTROL_ACCENT_TARGET_LUMINANCE) {
            low = amount
        } else {
            high = amount
        }
    }
    return lerp(accent, Color.Black, high)
}

private const val COUI_CONTROL_ACCENT_MAX_LUMINANCE = 0.18f
private const val COUI_CONTROL_ACCENT_TARGET_LUMINANCE = 0.18f
