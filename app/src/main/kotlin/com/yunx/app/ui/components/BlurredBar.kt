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

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.yunx.app.ui.theme.LocalAppDarkTheme
import com.yunx.app.ui.skin.LocalUiSkin
import com.yunx.app.ui.skin.SkinChromeScrollBehavior
import com.yunx.app.ui.skin.UiSkin
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.ProgressiveBlur
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.progressiveTextureBlur
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 当前页面正文层的共享 Backdrop（不含顶栏、底栏与悬浮玻璃浮层自身）。
 * 供 `miuix-glass` 悬浮控件（`GlassFloatingActionButton`、`GlassFloatingToolbar`、`OperationSheet`、
 * `glassBottomSheetSurface`、`glassDialogSurface` 等）自动采样；未提供或低版本时为 `null`，组件自动回退纯色填充。
 */
val LocalBlurBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/**
 * 带有底色保护与平台着色器能力检测的 Backdrop 采样源。
 *
 * 1. 运行时熔断：若硬件/平台不支持 RuntimeShader (Android < API 33) 或主动禁用模糊，返回 null；
 * 2. 底色注入：使用 miuix-blur 0.9.5+ 的 `backgroundColor` 参数填充透明区域，
 *    确保采样源有不透明背景支撑，杜绝高斯模糊边缘采样透明导致的暗黑伪影与噪点。
 *
 * @param enableBlur 是否启用模糊采样
 */
@Composable
fun rememberBlurBackdrop(enableBlur: Boolean = true): LayerBackdrop? {
    if (LocalUiSkin.current == UiSkin.COUI || !enableBlur || !isRuntimeShaderSupported()) return null
    val surfaceColor = MiuixTheme.colorScheme.surface
    return rememberLayerBackdrop(backgroundColor = surfaceColor)
}

/**
 * 安全挂载 layerBackdrop 采样源的扩展 Modifier。
 * 当 backdrop 为非 null 时注册为 Backdrop 图层采样源，为 null 时保持原样。
 */
fun Modifier.blurBackdropSource(backdrop: LayerBackdrop?): Modifier =
    if (backdrop != null) this.layerBackdrop(backdrop) else this

/**
 * Xiaomi HyperOS / MIUIX 规范沉浸式顶部渐变毛玻璃包装器。
 *
 * 直接使用 `miuix-blur` 原生 `progressiveTextureBlur(ProgressiveBlur.Top)`：
 * 1. 动态尺寸自适应：使用 `matchParentSize()` 自动适应顶栏展开与折叠时的实时高度；
 * 2. 动态滚动涌现：初始停靠在页面顶部时透明度为 0，随着页面滚动在 48dp 阈值内平滑淡入（graphicsLayer 内消费，零重组）；
 * 3. 真渐进模糊：过渡带中段为真实中等模糊，底端保持全分辨率锐利，取代旧版 `DstIn` 透明度渐变遮罩；
 * 4. 优雅降级：在不支持模糊的环境或 backdrop 为 null 时，自动降级为普通顶栏。
 *
 * @param backdrop 跨图层采样的 Backdrop，若为 null 则自动降级不显示毛玻璃
 * @param modifier 外部修饰符
 * @param blurEnabled 是否启用毛玻璃效果
 * @param scrollBehavior 顶栏滚动行为控制器，用于根据 contentOffset 动态驱动毛玻璃平滑淡入
 * @param content 顶栏主体内容（通常为设置了透明背景色的 TopAppBar 或 SmallTopAppBar）
 */
@Composable
fun BlurredBar(
    backdrop: Backdrop? = null,
    modifier: Modifier = Modifier,
    blurEnabled: Boolean = true,
    scrollBehavior: ScrollBehavior? = null,
    content: @Composable () -> Unit,
) {
    // COUI TopAppBar 自带原生采样表面，不能在外层再叠一层 Miuix 模糊。
    if (LocalUiSkin.current == UiSkin.COUI) {
        Box(modifier = modifier) { content() }
        return
    }
    Box(modifier = modifier) {
        if (backdrop != null && blurEnabled) {
            val surfaceColor = MiuixTheme.colorScheme.surface
            val isDark = LocalAppDarkTheme.current
            // 深色模式降低叠色透明度避免顶栏发灰，浅色模式保持较高遮罩以保证标题对比度
            val blendAlpha = if (isDark) 0.34f else 0.52f
            val blendEntries = remember(surfaceColor, blendAlpha) {
                listOf(BlendColorEntry(color = surfaceColor.copy(alpha = blendAlpha)))
            }
            val blurColors = BlurDefaults.blurColors(blendColors = blendEntries)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        alpha = scrollBehavior?.state
                            ?.let { (-it.contentOffset / 48.dp.toPx()).coerceIn(0f, 1f) }
                            ?: 1f
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .progressiveTextureBlur(
                        backdrop = backdrop,
                        shape = RectangleShape,
                        blurRadius = 20f,
                        gradient = ProgressiveBlur.Top,
                        colors = blurColors,
                    ),
            )
        }
        content()
    }
}

/** 共享页面使用双皮肤句柄，Miuix 专属页面仍可沿用原重载。 */
@Composable
internal fun BlurredBar(
    backdrop: Backdrop? = null,
    modifier: Modifier = Modifier,
    blurEnabled: Boolean = true,
    scrollBehavior: SkinChromeScrollBehavior,
    content: @Composable () -> Unit,
) {
    BlurredBar(
        backdrop = backdrop,
        modifier = modifier,
        blurEnabled = blurEnabled,
        scrollBehavior = scrollBehavior.miuix,
        content = content,
    )
}
