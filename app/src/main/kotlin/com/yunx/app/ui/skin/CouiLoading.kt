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

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.itos.coui.progressbar.ProgressBar
import com.itos.coui.progressbar.CouiProgressBarDefaults
import com.itos.coui.theme.CouiTheme
import com.yunx.app.util.PermissionState
import kotlin.math.min

/** COUI 17.0.3-alpha2 的加载实现，不能依赖 Miuix 或 Material 3。 */
internal object CouiLoading {
    @Composable
    fun circularProgressIndicator(
        modifier: Modifier,
        progress: Float?,
        strokeWidth: Dp,
        colors: SkinProgressIndicatorColors,
    ) {
        val normalizedProgress = normalizeSkinProgress(progress)
        val phase = if (normalizedProgress == null) {
            val transition = rememberInfiniteTransition(label = "couiCircularProgress")
            val animatedPhase by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(900, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "couiCircularProgressPhase",
            )
            animatedPhase
        } else {
            0f
        }
        Canvas(
            modifier = if (normalizedProgress == null) {
                modifier.defaultMinSize(minWidth = 40.dp, minHeight = 40.dp).progressSemantics()
            } else {
                modifier.defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
                    .progressSemantics(normalizedProgress)
            }
        ) {
            val stroke = strokeWidth.toPx().coerceAtLeast(1f)
            val diameter = min(size.width, size.height) - stroke
            if (diameter <= 0f) return@Canvas
            val topLeft = Offset(
                x = (size.width - diameter) / 2f,
                y = (size.height - diameter) / 2f,
            )
            val arcSize = androidx.compose.ui.geometry.Size(diameter, diameter)
            drawArc(
                color = colors.background,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            if (normalizedProgress == null) {
                drawArc(
                    color = colors.foreground,
                    startAngle = phase * 360f - 90f,
                    sweepAngle = 100f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            } else {
                drawArc(
                    color = colors.foreground,
                    startAngle = -90f,
                    sweepAngle = 360f * normalizedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
    }

    @Composable
    fun linearProgressIndicator(
        modifier: Modifier,
        progress: Float?,
        height: Dp,
        colors: SkinProgressIndicatorColors,
    ) {
        val normalizedProgress = normalizeSkinProgress(progress)
        if (normalizedProgress != null && PermissionState.supportsCouiApi33Ui()) {
            // COUI 的公开 ProgressBar 只支持确定进度，且最低 API 为 33。
            ProgressBar(
                modifier = modifier.height(height),
                progress = normalizedProgress,
                playing = false,
                bufferedProgress = null,
                onSeek = null,
                enabled = true,
                showConicLight = false,
                expandBackgroundOnPress = false,
                renderer = null,
                dark = CouiTheme.isDark,
                thickness = height,
                color = colors.foreground,
                trackColor = colors.background,
                bufferedColor = colors.background,
                textStyle = CouiProgressBarDefaults.textStyle(CouiTheme.colorScheme.onSurface),
                elapsedText = null,
                durationText = null,
            )
        } else {
            val offset = if (normalizedProgress == null) {
                val transition = rememberInfiniteTransition(label = "couiLinearProgress")
                val animatedOffset by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(900, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart,
                    ),
                    label = "couiLinearProgressOffset",
                )
                animatedOffset
            } else {
                0f
            }
            Canvas(
                modifier = modifier
                    .fillMaxWidth()
                    .height(height)
                    .clip(RoundedCornerShape(percent = 50))
                    .let {
                        if (normalizedProgress == null) it.progressSemantics()
                        else it.progressSemantics(normalizedProgress)
                    }
            ) {
                val radius = size.height / 2f
                drawRoundRect(
                    color = colors.background,
                    cornerRadius = CornerRadius(radius, radius),
                )
                if (normalizedProgress == null) {
                    // COUI 没有公开不确定横向进度 API，使用独立 Canvas 动画保留语义。
                    val segmentWidth = size.width * 0.3f
                    val start = (size.width + segmentWidth) * offset - segmentWidth
                    val left = if (layoutDirection == LayoutDirection.Rtl) {
                        size.width - start - segmentWidth
                    } else {
                        start
                    }
                    drawRoundRect(
                        color = colors.foreground,
                        topLeft = Offset(left, 0f),
                        size = androidx.compose.ui.geometry.Size(segmentWidth, size.height),
                        cornerRadius = CornerRadius(radius, radius),
                    )
                } else {
                    val width = size.width * normalizedProgress
                    drawRoundRect(
                        color = colors.foreground,
                        topLeft = Offset(
                            x = if (layoutDirection == LayoutDirection.Rtl) size.width - width else 0f,
                            y = 0f,
                        ),
                        size = androidx.compose.ui.geometry.Size(
                            width,
                            size.height,
                        ),
                        cornerRadius = CornerRadius(radius, radius),
                    )
                }
            }
        }
    }
}
