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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.theme.CouiTheme
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator as MiuixCircularProgressIndicator
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator as MiuixInfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults as MiuixProgressIndicatorDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 进度值的统一预处理接缝；NaN 归零，避免进度语义接收非法 current。 */
internal fun normalizeSkinProgress(progress: Float?): Float? = progress?.let {
    if (it.isNaN()) 0f else it.coerceIn(0f, 1f)
}

/** 进度指示器的最小跨皮肤接口。颜色只在此处定义，具体绘制由各皮肤实现负责。 */
data class SkinProgressIndicatorColors(
    val foreground: Color,
    val background: Color,
)

/**
 * 统一的加载/进度组件接缝。
 *
 * Miuix 直接使用官方进度组件；COUI 的确定型横向进度在 API 33+ 使用官方
 * `ProgressBar`，圆形和不确定态在 COUI 私有原语缺位时由独立 Canvas 实现。
 */
object SkinLoading {
    object ProgressIndicatorDefaults {
        @Composable
        fun progressIndicatorColors(
            foregroundColor: Color = Color.Unspecified,
            backgroundColor: Color = Color.Unspecified,
        ): SkinProgressIndicatorColors {
            val defaultForeground = if (LocalUiSkin.current == UiSkin.COUI) {
                CouiTheme.colorScheme.accent
            } else {
                MiuixTheme.colorScheme.primary
            }
            val defaultBackground = if (LocalUiSkin.current == UiSkin.COUI) {
                CouiTheme.colorScheme.outlineVariant
            } else {
                MiuixTheme.colorScheme.surfaceContainerHighest
            }
            return SkinProgressIndicatorColors(
                foreground = if (foregroundColor == Color.Unspecified) defaultForeground else foregroundColor,
                background = if (backgroundColor == Color.Unspecified) defaultBackground else backgroundColor,
            )
        }
    }

    @Composable
    fun CircularProgressIndicator(
        modifier: Modifier = Modifier,
        progress: Float? = null,
        strokeWidth: Dp = 4.dp,
        colors: SkinProgressIndicatorColors? = null,
    ) {
        val normalizedProgress = normalizeSkinProgress(progress)
        val resolvedColors = colors ?: ProgressIndicatorDefaults.progressIndicatorColors()
        if (LocalUiSkin.current == UiSkin.COUI) {
            CouiLoading.circularProgressIndicator(
                modifier = modifier,
                progress = normalizedProgress,
                strokeWidth = strokeWidth,
                colors = resolvedColors,
            )
        } else {
            MiuixCircularProgressIndicator(
                modifier = modifier,
                progress = normalizedProgress,
                colors = MiuixProgressIndicatorDefaults.progressIndicatorColors(
                    foregroundColor = resolvedColors.foreground,
                    backgroundColor = resolvedColors.background,
                ),
                strokeWidth = strokeWidth,
            )
        }
    }

    @Composable
    fun LinearProgressIndicator(
        progress: Float? = null,
        modifier: Modifier = Modifier,
        height: Dp = 4.dp,
        colors: SkinProgressIndicatorColors? = null,
    ) {
        val normalizedProgress = normalizeSkinProgress(progress)
        val resolvedColors = colors ?: ProgressIndicatorDefaults.progressIndicatorColors()
        if (LocalUiSkin.current == UiSkin.COUI) {
            CouiLoading.linearProgressIndicator(
                modifier = modifier,
                progress = normalizedProgress,
                height = height,
                colors = resolvedColors,
            )
        } else {
            MiuixLinearProgressIndicator(
                progress = normalizedProgress,
                modifier = modifier,
                height = height,
                colors = MiuixProgressIndicatorDefaults.progressIndicatorColors(
                    foregroundColor = resolvedColors.foreground,
                    backgroundColor = resolvedColors.background,
                ),
            )
        }
    }
}

/** 顶层别名，便于逐个替换现有 `CircularProgressIndicator` 调用。 */
@Composable
fun SkinCircularProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    strokeWidth: Dp = 4.dp,
    colors: SkinProgressIndicatorColors? = null,
) = SkinLoading.CircularProgressIndicator(modifier, progress, strokeWidth, colors)

/** 顶层别名，便于逐个替换现有 `LinearProgressIndicator` 调用。 */
@Composable
fun SkinLinearProgressIndicator(
    progress: Float? = null,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    colors: SkinProgressIndicatorColors? = null,
) = SkinLoading.LinearProgressIndicator(progress, modifier, height, colors)

/** 兼容现有 `CircularProgressIndicator` import 的顶层皮肤入口。 */
@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    strokeWidth: Dp = 4.dp,
    colors: SkinProgressIndicatorColors? = null,
) = SkinLoading.CircularProgressIndicator(modifier, progress, strokeWidth, colors)

/** 兼容现有 `LinearProgressIndicator` import 的顶层皮肤入口。 */
@Composable
fun LinearProgressIndicator(
    progress: Float? = null,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    colors: SkinProgressIndicatorColors? = null,
) = SkinLoading.LinearProgressIndicator(progress, modifier, height, colors)

/** 与旧调用点对应的默认颜色入口。 */
object SkinProgressIndicatorDefaults {
    @Composable
    fun progressIndicatorColors(
        foregroundColor: Color = Color.Unspecified,
        backgroundColor: Color = Color.Unspecified,
    ): SkinProgressIndicatorColors = SkinLoading.ProgressIndicatorDefaults.progressIndicatorColors(
        foregroundColor = foregroundColor,
        backgroundColor = backgroundColor,
    )
}

/** 兼容现有 `ProgressIndicatorDefaults` 调用形状的顶层名称。 */
object ProgressIndicatorDefaults {
    @Composable
    fun progressIndicatorColors(
        foregroundColor: Color = Color.Unspecified,
        backgroundColor: Color = Color.Unspecified,
    ): SkinProgressIndicatorColors = SkinLoading.ProgressIndicatorDefaults.progressIndicatorColors(
        foregroundColor = foregroundColor,
        backgroundColor = backgroundColor,
    )
}

/**
 * 兼容 Miuix `InfiniteProgressIndicator` 的无限圆形加载入口。
 *
 * COUI alpha2 没有同名控件，复用跨皮肤圆形指示器的 `progress = null` 不确定态，
 * 保留调用点的尺寸和前景色语义，不把 Miuix 组件带入 COUI 皮肤。
 */
@Composable
fun InfiniteProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    strokeWidth: Dp = 4.dp,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        SkinLoading.CircularProgressIndicator(
            modifier = modifier,
            progress = null,
            strokeWidth = strokeWidth,
            colors = ProgressIndicatorDefaults.progressIndicatorColors(foregroundColor = color),
        )
    } else {
        MiuixInfiniteProgressIndicator(
            modifier = modifier,
            color = if (color == Color.Unspecified) MiuixTheme.colorScheme.primary else color,
            strokeWidth = strokeWidth,
        )
    }
}
