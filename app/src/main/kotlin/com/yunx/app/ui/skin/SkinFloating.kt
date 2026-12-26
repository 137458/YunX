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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.TextFieldColors
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassFloatingToolbar as MiuixGlassFloatingToolbar
import top.yukonga.miuix.kmp.glass.GlassFloatingToolbarDefaults as MiuixGlassFloatingToolbarDefaults
import top.yukonga.miuix.kmp.glass.GlassIconButton as MiuixGlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTextFieldDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.material.EdgeStroke
import top.yukonga.miuix.kmp.material.EdgeLightSource
import top.yukonga.miuix.kmp.material.EdgePeak
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassMaterial
import top.yukonga.miuix.kmp.material.GlassShadow
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.GlassStyle

private val DeferredEdgeStroke = EdgeStroke(
    width = 0.dp,
    bevel = 0.dp,
    color = Color.Transparent,
    primary = EdgeLightSource(
        x = 0f,
        y = 0f,
        z = 0f,
        color = Color.Transparent,
        intensity = 0f,
    ),
    secondary = EdgeLightSource(
        x = 0f,
        y = 0f,
        z = 0f,
        color = Color.Transparent,
        intensity = 0f,
    ),
    peak = EdgePeak.Vertical,
)

/** 只在 Miuix 分支构造玻璃输入框颜色，避免 COUI 调用方触发 Miuix 主题工厂。 */
object SkinTextFieldDefaults {
    @Composable
    fun glassTextFieldColors(): TextFieldColors? =
        if (LocalUiSkin.current == UiSkin.COUI) null else GlassTextFieldDefaults.textFieldColors()
}
/** 玻璃图标按钮的双皮肤入口。COUI 使用其原生透明按钮，不复用 Miuix 玻璃绘制链。 */
@Composable
fun SkinGlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    inheritTopBarMaterial: Boolean = true,
    backdrop: Backdrop? = null,
    surfaceAlpha: Float = 1f,
    style: GlassStyle = GlassDefaults.Style,
    material: GlassMaterial? = null,
    // Miuix 默认值为 44dp；写成纯数值，避免 COUI 分支触发 Miuix 默认对象初始化。
    size: Dp = 44.dp,
    shape: GlassShape = remember(size) { GlassShape(size / 2) },
    fill: Color = Color.Unspecified,
    stroke: EdgeStroke? = DeferredEdgeStroke,
    shadow: GlassShadow? = top.yukonga.miuix.kmp.material.GlassShadows.Regular,
    content: @Composable () -> Unit,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        IconButton(
            onClick = onClick,
            modifier = modifier.defaultMinSize(minWidth = size, minHeight = size),
            content = content,
        )
    } else {
        val resolvedFill = fill.takeUnless { it == Color.Unspecified } ?: GlassTopAppBarDefaults.buttonFill()
        val resolvedStroke = if (stroke === DeferredEdgeStroke) {
            GlassTopAppBarDefaults.buttonStroke()
        } else {
            stroke
        }
        MiuixGlassIconButton(
            onClick = onClick,
            modifier = modifier,
            inheritTopBarMaterial = inheritTopBarMaterial,
            backdrop = backdrop,
            surfaceAlpha = surfaceAlpha,
            style = style,
            material = material,
            size = size,
            shape = shape,
            fill = resolvedFill,
            stroke = resolvedStroke,
            shadow = shadow,
            content = content,
        )
    }
}

/** 玻璃悬浮工具栏默认值；保持 Miuix 调用方的尺寸约定。 */
object SkinGlassFloatingToolbarDefaults {
    // 保持 Miuix 0.9.5-rc06 的数值契约，但不在 COUI 调用路径初始化 Miuix 默认对象。
    val CornerRadius: Dp = 50.dp
    val OutSidePadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 8.dp)

    @Composable
    fun material(): GlassMaterial = MiuixGlassFloatingToolbarDefaults.material()

    @Composable
    @ReadOnlyComposable
    fun stroke(): EdgeStroke = MiuixGlassFloatingToolbarDefaults.stroke()

    @Composable
    @ReadOnlyComposable
    fun fill(): Color = MiuixGlassFloatingToolbarDefaults.fill()
}

/**
 * 悬浮工具栏的双皮肤入口。
 *
 * COUI 没有与 Miuix GlassFloatingToolbar 同名的玻璃组件；此分支使用 COUI 主题 Surface
 * 和 Foundation 容器承载内容，按钮与文字仍由 skin facade 分派到 COUI 原语。
 */
@Composable
fun SkinGlassFloatingToolbar(
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = null,
    cornerRadius: Dp = SkinGlassFloatingToolbarDefaults.CornerRadius,
    shape: GlassShape = remember(cornerRadius) { GlassShape(cornerRadius) },
    outSidePadding: PaddingValues = SkinGlassFloatingToolbarDefaults.OutSidePadding,
    surfaceAlpha: Float = 1f,
    style: GlassStyle = GlassDefaults.Style,
    material: GlassMaterial? = null,
    fill: Color = Color.Unspecified,
    stroke: EdgeStroke? = DeferredEdgeStroke,
    shadow: GlassShadow? = top.yukonga.miuix.kmp.material.GlassShadows.Regular,
    content: @Composable () -> Unit,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        Surface(
            modifier = modifier.padding(outSidePadding),
            shape = SkinFloatingShapes.rounded(cornerRadius),
            color = SkinTheme.colorScheme.surfaceContainerHigh.copy(alpha = surfaceAlpha.coerceIn(0f, 1f)),
            content = content,
        )
    } else {
        val resolvedMaterial = material ?: SkinGlassFloatingToolbarDefaults.material()
        val resolvedFill = fill.takeUnless { it == Color.Unspecified } ?: SkinGlassFloatingToolbarDefaults.fill()
        val resolvedStroke = if (stroke === DeferredEdgeStroke) {
            SkinGlassFloatingToolbarDefaults.stroke()
        } else {
            stroke
        }
        MiuixGlassFloatingToolbar(
            modifier = modifier,
            backdrop = backdrop,
            cornerRadius = cornerRadius,
            shape = shape,
            outSidePadding = outSidePadding,
            surfaceAlpha = surfaceAlpha,
            style = style,
            material = resolvedMaterial,
            fill = resolvedFill,
            stroke = resolvedStroke,
            shadow = shadow,
            content = content,
        )
    }
}

private object SkinFloatingShapes {
    @Composable
    fun rounded(radius: Dp) = androidx.compose.foundation.shape.RoundedCornerShape(radius)
}
