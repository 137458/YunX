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

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Badge as MiuixBadge
import top.yukonga.miuix.kmp.basic.BadgedBox as MiuixBadgedBox
import top.yukonga.miuix.kmp.basic.HorizontalDivider as MiuixHorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.SmallTitle as MiuixSmallTitle
import top.yukonga.miuix.kmp.basic.Surface as MiuixSurface
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.LocalContentColor as MiuixContentColor

private fun Color.orElse(fallback: Color): Color = if (this != Color.Unspecified) this else fallback

private val useCoui: Boolean
    @Composable get() = LocalUiSkin.current == UiSkin.COUI

private val skinContentColor: Color
    @Composable get() = if (useCoui) com.itos.coui.theme.CouiTheme.contentColor else MiuixContentColor.current

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    fontStyle: FontStyle? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = TextStyle.Default,
) {
    if (useCoui) {
        couiText(text, modifier, color, style, fontSize, fontWeight, fontStyle, fontFamily,
            letterSpacing, textDecoration, textAlign, lineHeight, overflow, softWrap, maxLines, minLines, onTextLayout)
    } else {
        MiuixText(text = text, modifier = modifier, color = color,
            fontSize = fontSize, fontWeight = fontWeight, fontStyle = fontStyle,
            fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration,
            textAlign = textAlign, lineHeight = lineHeight, style = MiuixTheme.textStyles.main.merge(style), maxLines = maxLines,
            minLines = minLines, softWrap = softWrap, overflow = overflow, onTextLayout = onTextLayout ?: {})
    }
}

@Composable
fun Text(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    fontStyle: FontStyle? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = TextStyle.Default,
) {
    if (useCoui) {
        couiText(text, modifier, color, style, fontSize, fontWeight, fontStyle, fontFamily,
            letterSpacing, textDecoration, textAlign, lineHeight, overflow, softWrap,
            maxLines, minLines, onTextLayout)
    } else {
        MiuixText(text = text, modifier = modifier, color = color,
            fontSize = fontSize, fontWeight = fontWeight, fontStyle = fontStyle,
            fontFamily = fontFamily, letterSpacing = letterSpacing, textDecoration = textDecoration,
            textAlign = textAlign, lineHeight = lineHeight, style = MiuixTheme.textStyles.main.merge(style),
            maxLines = maxLines, minLines = minLines, softWrap = softWrap, overflow = overflow,
            onTextLayout = onTextLayout ?: {})
    }
}

@Composable
fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = skinContentColor,
) {
    if (useCoui) couiIcon(imageVector, contentDescription, modifier, tint)
    else MiuixIcon(imageVector = imageVector, contentDescription = contentDescription, modifier = modifier, tint = tint)
}

@Composable
fun Icon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = skinContentColor,
) {
    if (useCoui) couiIcon(painter, contentDescription, modifier, tint)
    else MiuixIcon(painter = painter, contentDescription = contentDescription, modifier = modifier, tint = tint)
}

@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    color: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    border: BorderStroke? = null,
    shadowElevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    if (useCoui) {
        couiSurface(modifier, shape ?: RectangleShape, color, contentColor, border, shadowElevation, onClick, content)
    } else {
        val resolvedShape = shape ?: RectangleShape
        val resolvedColor = color.orElse(MiuixTheme.colorScheme.surface)
        val resolvedContentColor = contentColor.orElse(MiuixTheme.colorScheme.onSurface)
        if (onClick == null) {
            MiuixSurface(modifier = modifier, shape = resolvedShape, color = resolvedColor, contentColor = resolvedContentColor,
                border = border, shadowElevation = shadowElevation, content = content)
        } else {
            MiuixSurface(onClick = onClick, modifier = modifier, shape = resolvedShape, color = resolvedColor,
                contentColor = resolvedContentColor, border = border, shadowElevation = shadowElevation, content = content)
        }
    }
}

@Composable
fun Card(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = Dp.Unspecified,
    insideMargin: PaddingValues? = null,
    colors: SkinCardColors? = null,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (useCoui) {
        couiCard(modifier, cornerRadius, insideMargin ?: PaddingValues(), colors?.color ?: Color.Unspecified,
            colors?.contentColor ?: Color.Unspecified, onClick, onLongPress, content)
    } else {
        val resolvedRadius = if (cornerRadius == Dp.Unspecified) CardDefaults.CornerRadius else cornerRadius
        val resolvedColors = colors?.toMiuix() ?: top.yukonga.miuix.kmp.basic.CardDefaults.defaultColors(
            color = SkinTheme.colorScheme.surfaceContainer,
            contentColor = SkinTheme.colorScheme.onSurfaceContainer,
        )
        val resolvedInsideMargin = insideMargin ?: CardDefaults.InsideMargin
        if (onClick == null && onLongPress == null) {
            MiuixCard(modifier = modifier, cornerRadius = resolvedRadius, insideMargin = resolvedInsideMargin,
                colors = resolvedColors, content = content)
        } else {
            MiuixCard(modifier = modifier, cornerRadius = resolvedRadius, insideMargin = resolvedInsideMargin, colors = resolvedColors,
                onClick = onClick, onLongPress = onLongPress, content = content)
        }
    }
}

@Composable
private fun SkinCardColors.toMiuix() = top.yukonga.miuix.kmp.basic.CardDefaults.defaultColors(
    color = color,
    contentColor = contentColor,
)

@Composable
fun SmallTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    insideMargin: PaddingValues? = null,
) {
    if (useCoui) couiSmallTitle(text, modifier, color, insideMargin)
    else MiuixSmallTitle(text = text, modifier = modifier,
        textColor = color.orElse(MiuixTheme.colorScheme.onBackgroundVariant),
        insideMargin = insideMargin ?: top.yukonga.miuix.kmp.basic.SmallTitleDefaults.InsideMargin)
}

@Composable
fun HorizontalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = Dp.Unspecified,
    color: Color = Color.Unspecified,
) {
    if (useCoui) couiHorizontalDivider(modifier, thickness, color)
    else if (thickness == Dp.Unspecified) {
        if (color == Color.Unspecified) MiuixHorizontalDivider(modifier = modifier)
        else MiuixHorizontalDivider(modifier = modifier, color = color)
    } else if (color == Color.Unspecified) MiuixHorizontalDivider(modifier = modifier, thickness = thickness)
    else MiuixHorizontalDivider(modifier = modifier, thickness = thickness, color = color)
}

@Composable
fun Badge(
    modifier: Modifier = Modifier,
    containerColor: Color = SkinTheme.colorScheme.error,
    contentColor: Color = SkinTheme.colorScheme.onError,
    content: (@Composable RowScope.() -> Unit)? = null,
) {
    if (useCoui) couiBadge(modifier, containerColor, contentColor, content)
    else MiuixBadge(modifier = modifier, containerColor = containerColor, contentColor = contentColor, content = content)
}

@Composable
fun BadgedBox(
    badge: @Composable BoxScope.() -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    if (useCoui) couiBadgedBox(badge, modifier, content)
    else MiuixBadgedBox(badge = badge, modifier = modifier, content = content)
}
