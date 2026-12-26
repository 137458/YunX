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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.Layout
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
import com.itos.coui.icon.Icon as CouiIcon
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider as CouiDivider
import com.itos.coui.shape.CouiShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.text.rememberCouiTextStyle
import com.itos.coui.theme.LocalCouiContentColor
import com.itos.coui.theme.CouiTheme
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

private fun Color.orElse(fallback: Color): Color = if (this != Color.Unspecified) this else fallback

@Composable
private fun resolvedTextStyle(
    style: TextStyle,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight?,
    fontStyle: FontStyle?,
    fontFamily: FontFamily?,
    letterSpacing: TextUnit,
    textDecoration: TextDecoration?,
    textAlign: TextAlign?,
    lineHeight: TextUnit,
): TextStyle {
    val base = rememberCouiTextStyle(CouiTextKind.ItemTitle).merge(style)
    return base.copy(
        color = color.orElse(base.color).orElse(CouiTheme.contentColor),
        fontSize = if (fontSize != TextUnit.Unspecified) fontSize else base.fontSize,
        fontWeight = fontWeight ?: base.fontWeight,
        fontStyle = fontStyle ?: base.fontStyle,
        fontFamily = fontFamily ?: base.fontFamily,
        letterSpacing = if (letterSpacing != TextUnit.Unspecified) letterSpacing else base.letterSpacing,
        textDecoration = textDecoration ?: base.textDecoration,
        textAlign = textAlign ?: base.textAlign,
        lineHeight = if (lineHeight != TextUnit.Unspecified) lineHeight else base.lineHeight,
    )
}

@Composable
internal fun couiText(
    text: String,
    modifier: Modifier,
    color: Color,
    style: TextStyle,
    fontSize: TextUnit,
    fontWeight: FontWeight?,
    fontStyle: FontStyle?,
    fontFamily: FontFamily?,
    letterSpacing: TextUnit,
    textDecoration: TextDecoration?,
    textAlign: TextAlign?,
    lineHeight: TextUnit,
    overflow: TextOverflow,
    softWrap: Boolean,
    maxLines: Int,
    minLines: Int,
    onTextLayout: ((TextLayoutResult) -> Unit)?,
) {
    // COUI 的语义文本组件覆盖了常见的无自定义样式场景；自定义富文本保留完整 Compose 样式。
    if (style == TextStyle.Default && fontSize == TextUnit.Unspecified && fontWeight == null && fontStyle == null &&
        fontFamily == null && letterSpacing == TextUnit.Unspecified && textDecoration == null &&
        lineHeight == TextUnit.Unspecified && minLines == 1 && softWrap && onTextLayout == null
    ) {
        CouiText(
            text = text,
            kind = CouiTextKind.ItemTitle,
            modifier = modifier,
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow,
        )
    } else {
        BasicText(
            text = text,
            modifier = modifier,
            style = resolvedTextStyle(style, color, fontSize, fontWeight, fontStyle, fontFamily,
                letterSpacing, textDecoration, textAlign, lineHeight),
            maxLines = maxLines,
            minLines = minLines,
            softWrap = softWrap,
            overflow = overflow,
            onTextLayout = onTextLayout ?: {},
        )
    }
}

@Composable
internal fun couiText(
    text: AnnotatedString,
    modifier: Modifier,
    color: Color,
    style: TextStyle,
    fontSize: TextUnit,
    fontWeight: FontWeight?,
    fontStyle: FontStyle?,
    fontFamily: FontFamily?,
    letterSpacing: TextUnit,
    textDecoration: TextDecoration?,
    textAlign: TextAlign?,
    lineHeight: TextUnit,
    overflow: TextOverflow,
    softWrap: Boolean,
    maxLines: Int,
    minLines: Int,
    onTextLayout: ((TextLayoutResult) -> Unit)?,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = resolvedTextStyle(style, color, fontSize, fontWeight, fontStyle, fontFamily,
            letterSpacing, textDecoration, textAlign, lineHeight),
        maxLines = maxLines,
        minLines = minLines,
        softWrap = softWrap,
        overflow = overflow,
        onTextLayout = onTextLayout ?: {},
    )
}

@Composable
internal fun couiIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier,
    tint: Color,
) {
    CouiIcon(
        modifier = modifier,
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
    )
}

@Composable
internal fun couiIcon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier,
    tint: Color,
) {
    CouiIcon(
        modifier = modifier,
        painter = painter,
        contentDescription = contentDescription,
        tint = tint,
    )
}

@Composable
internal fun couiSurface(
    modifier: Modifier,
    shape: Shape,
    color: Color,
    contentColor: Color,
    border: BorderStroke?,
    shadowElevation: Dp,
    onClick: (() -> Unit)?,
    content: @Composable () -> Unit,
) {
    val resolvedColor = color.orElse(CouiTheme.colorScheme.surface)
    val resolvedContentColor = contentColor.orElse(couiContentColorFor(resolvedColor))
    val surfaceModifier = modifier
        .then(if (shadowElevation > 0.dp) Modifier.shadow(shadowElevation, shape) else Modifier)
        .then(if (border != null) Modifier.border(border, shape) else Modifier)
        .clip(shape)
        .background(resolvedColor)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    CompositionLocalProvider(LocalCouiContentColor provides resolvedContentColor) {
        androidx.compose.foundation.layout.Box(surfaceModifier, propagateMinConstraints = true) { content() }
    }
}

@Composable
internal fun couiCard(
    modifier: Modifier,
    cornerRadius: Dp,
    insideMargin: PaddingValues,
    color: Color,
    contentColor: Color,
    onClick: (() -> Unit)?,
    onLongPress: (() -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = if (cornerRadius == Dp.Unspecified) CouiPageDefaults.shape else CouiShape(cornerRadius, 3f)
    val resolvedColor = color.orElse(CouiTheme.colorScheme.card)
    val resolvedContentColor = contentColor.orElse(couiContentColorFor(resolvedColor))
    val gestureModifier = when {
        onClick != null -> Modifier.combinedClickable(
            role = Role.Button,
            onClick = onClick,
            onLongClick = onLongPress,
        )
        onLongPress != null -> Modifier
            .pointerInput(onLongPress) {
                detectTapGestures(onLongPress = { onLongPress() })
            }
            .semantics {
                role = Role.Button
                onLongClick(action = { onLongPress(); true })
            }
        else -> Modifier
    }
    val cardModifier = modifier
        .clip(shape)
        .background(resolvedColor)
        .then(gestureModifier)
    CompositionLocalProvider(LocalCouiContentColor provides resolvedContentColor) {
        Column(cardModifier.padding(insideMargin), content = content)
    }
}

@Composable
internal fun couiSmallTitle(text: String, modifier: Modifier, color: Color, insideMargin: PaddingValues?) {
    CouiText(
        text = text,
        modifier = modifier.padding(insideMargin ?: PaddingValues(horizontal = 32.dp, vertical = 8.dp)),
        kind = CouiTextKind.GroupTitle,
        color = color.orElse(CouiTheme.colorScheme.onSurfaceVariant),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
internal fun couiHorizontalDivider(modifier: Modifier, thickness: Dp, color: Color) {
    CouiDivider(
        modifier = if (thickness == Dp.Unspecified) modifier else modifier.height(thickness),
        startIndent = 0.dp,
        endIndent = 0.dp,
        color = color.orElse(CouiTheme.colorScheme.outlineVariant),
    )
}

@Composable
private fun couiContentColorFor(background: Color): Color = with(CouiTheme.colorScheme) {
    when (background) {
        accent, controlAccent, checkboxAccent -> onAccent
        surface, container, card, menuSurface, this.background -> onSurface
        else -> CouiTheme.contentColor
    }
}

@Composable
internal fun couiBadge(
    modifier: Modifier,
    containerColor: Color,
    contentColor: Color,
    content: (@Composable RowScope.() -> Unit)?,
) {
    val size = if (content == null) 6.dp else 16.dp
    CompositionLocalProvider(LocalCouiContentColor provides contentColor) {
        Row(
            modifier = modifier.defaultMinSize(minWidth = size, minHeight = size)
                .background(containerColor, CircleShape)
                .then(if (content != null) Modifier.padding(horizontal = 4.dp) else Modifier),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            content?.invoke(this)
        }
    }
}

@Composable
internal fun couiBadgedBox(
    badge: @Composable BoxScope.() -> Unit,
    modifier: Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Layout(
        modifier = modifier,
        content = {
            Box(propagateMinConstraints = true, content = content)
            Box(content = badge)
        },
    ) { measurables, constraints ->
        val anchor = measurables[0].measure(constraints)
        val indicator = measurables[1].measure(constraints.copy(minWidth = 0, minHeight = 0))
        layout(anchor.width, anchor.height) {
            anchor.placeRelative(0, 0)
            indicator.placeRelative(anchor.width - indicator.width / 2, -indicator.height / 2)
        }
    }
}
