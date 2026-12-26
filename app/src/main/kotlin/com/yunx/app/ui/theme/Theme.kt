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

package com.yunx.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.findViewTreeNavigationEventDispatcherOwner
import com.itos.coui.theme.LocalCouiDarkTheme
import com.yunx.app.ui.skin.CouiSkinHost
import com.yunx.app.ui.skin.CouiSkinPages
import com.yunx.app.ui.skin.LocalSkinPages
import com.yunx.app.ui.skin.LocalUiSkin
import com.yunx.app.ui.skin.UiSkin
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme

/** AMOLED 深色方案中的容器灰阶：背景纯黑，只保留高/最高容器灰阶以维持卡片分组边界 */
private val AmoledSurfaceVariant = Color(0xFF121212)
private val AmoledSurfaceContainerHigh = Color(0xFF1E1E1E)
private val AmoledSurfaceContainerHighest = Color(0xFF2C2C2C)

/** 应用明暗状态的唯一 UI 来源；组件库适配器在主题根节点读取该状态。 */
val LocalAppDarkTheme = compositionLocalOf { false }

/**
 * AMOLED 纯黑覆盖：把背景/表面压到纯黑，仅保留容器高层的灰阶用于区分分组。
 * 以传入的基准方案（默认深色或动态取色结果）为底，只替换表面相关角色，
 * 主色/强调色/文字色保持不变，因此不会因为纯黑而丢失主题色。
 */
fun amoledColors(base: Colors): Colors = base.copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceVariant = AmoledSurfaceVariant,
    surfaceContainer = Color.Black,
    surfaceContainerHigh = AmoledSurfaceContainerHigh,
    surfaceContainerHighest = AmoledSurfaceContainerHighest
)

/**
 * 解析明暗模式与色彩模式对应的 Miuix 调色板模式。
 *
 * colorMode 0=动态色彩（Monet，从系统壁纸取色）；1=默认固定调色板；2=自定义种子色。
 * **自定义种子色必须走 Monet 分支**：miuix 只在 Monet* 模式下消费 keyColor，
 * 走 Light/Dark/System 时种子色会被直接忽略（这是「自定义主题色不生效」的根因）。
 */
fun resolveColorSchemeMode(darkMode: Int, colorMode: Int): ColorSchemeMode {
    val monet = colorMode == 0 || colorMode == 2
    return when (darkMode) {
        1 -> if (monet) ColorSchemeMode.MonetLight else ColorSchemeMode.Light
        2 -> if (monet) ColorSchemeMode.MonetDark else ColorSchemeMode.Dark
        else -> if (monet) ColorSchemeMode.MonetSystem else ColorSchemeMode.System
    }
}

/**
 * 构建 Miuix 主题控制器（纯函数，无 Compose 上下文，便于单元测试）：
 * - paletteStyleIndex 越界（脏持久化数据）时回退到默认 TonalSpot，绝不抛异常；
 * - colorMode=2 时把种子色交给控制器（同时按 resolveColorSchemeMode 走 Monet 分支才生效）；
 *   （非 Monet 模式下 ThemeController 会直接采用该 darkColors）。
 */
fun buildMiuixThemeController(
    darkMode: Int,
    colorMode: Int,
    seedColor: Long,
    isAmoled: Boolean,
    paletteStyleIndex: Int,
    useSpec2025: Boolean
): ThemeController {
    val paletteStyle = ThemePaletteStyle.entries.getOrNull(paletteStyleIndex)
        ?: ThemePaletteStyle.TonalSpot
    val colorSpec = if (useSpec2025) ThemeColorSpec.Spec2025 else ThemeColorSpec.Spec2021
    val keyColor = if (colorMode == 2) Color(seedColor) else null
    return ThemeController(
        colorSchemeMode = resolveColorSchemeMode(darkMode, colorMode),
        keyColor = keyColor,
        colorSpec = colorSpec,
        paletteStyle = paletteStyle,
        darkColors = if (isAmoled) amoledColors(miuixDarkColorScheme()) else miuixDarkColorScheme()
    )
}

/**
 * 从 Miuix 最终色板完整派生 Material 3 ColorScheme（纯函数，便于单测验证）：
 * - 补齐 `CouiMaterial3Style.themeDefaults()` 实际读取的 `inversePrimary`、`surfaceBright`、`outlineVariant`；
 * - 同步补齐 `surfaceContainer*`、`secondaryContainer`、`tertiaryContainer`、`errorContainer` 等角色，
 *   避免 AMOLED 纯黑或自定义 Monet 种子色下回退到 Material3 默认紫色。
 */
fun buildMd3ColorScheme(colors: Colors, isDark: Boolean): ColorScheme {
    val primary = colors.primary
    val onPrimary = colors.onPrimary
    val surface = colors.surface
    val onSurface = colors.onSurface
    val background = colors.background
    val onBackground = colors.onBackground
    val surfaceVariant = colors.surfaceVariant
    val onSurfaceVariant = colors.onSurfaceSecondary
    val outline = colors.outline
    val outlineVariant = colors.dividerLine
    val surfaceBright = if (isDark) colors.surfaceContainerHigh else colors.surfaceContainer
    val surfaceDim = if (isDark) colors.background else colors.surfaceVariant
    val inversePrimary = if (isDark) colors.primaryVariant else colors.primaryContainer

    return if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = colors.primaryContainer,
            onPrimaryContainer = colors.onPrimaryContainer,
            inversePrimary = inversePrimary,
            secondary = colors.secondary,
            onSecondary = colors.onSecondary,
            secondaryContainer = colors.secondaryContainer,
            onSecondaryContainer = colors.onSecondaryContainer,
            tertiary = colors.tertiaryContainerVariant,
            onTertiary = colors.onTertiaryContainer,
            tertiaryContainer = colors.tertiaryContainer,
            onTertiaryContainer = colors.onTertiaryContainer,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            surfaceBright = surfaceBright,
            surfaceDim = surfaceDim,
            inverseSurface = colors.onSurface,
            inverseOnSurface = colors.surface,
            scrim = colors.windowDimming,
            surfaceContainerLowest = background,
            surfaceContainerLow = surface,
            surfaceContainer = colors.surfaceContainer,
            surfaceContainerHigh = colors.surfaceContainerHigh,
            surfaceContainerHighest = colors.surfaceContainerHighest,
            outline = outline,
            outlineVariant = outlineVariant,
            error = colors.error,
            onError = colors.onError,
            errorContainer = colors.errorContainer,
            onErrorContainer = colors.onErrorContainer,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = colors.primaryContainer,
            onPrimaryContainer = colors.onPrimaryContainer,
            inversePrimary = inversePrimary,
            secondary = colors.secondary,
            onSecondary = colors.onSecondary,
            secondaryContainer = colors.secondaryContainer,
            onSecondaryContainer = colors.onSecondaryContainer,
            tertiary = colors.tertiaryContainerVariant,
            onTertiary = colors.onTertiaryContainer,
            tertiaryContainer = colors.tertiaryContainer,
            onTertiaryContainer = colors.onTertiaryContainer,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            surfaceBright = surfaceBright,
            surfaceDim = surfaceDim,
            inverseSurface = colors.onSurface,
            inverseOnSurface = colors.surface,
            scrim = colors.windowDimming,
            surfaceContainerLowest = surface,
            surfaceContainerLow = colors.surfaceVariant,
            surfaceContainer = colors.surfaceContainer,
            surfaceContainerHigh = colors.surfaceContainerHigh,
            surfaceContainerHighest = colors.surfaceContainerHighest,
            outline = outline,
            outlineVariant = outlineVariant,
            error = colors.error,
            onError = colors.onError,
            errorContainer = colors.errorContainer,
            onErrorContainer = colors.onErrorContainer,
        )
    }
}

/**
 * 应用全局主题入口：
 * - 以 MiuixTheme 为核心主题根节点；
 * - 动态映射构建 Material 3 ColorScheme，保证 COUI-Material3 适配与 Expressive 组件与 Miuix 色彩严格一致；
 * - 响应 AppThemeManager 状态（明暗模式、色彩模式、自定义种子色、AMOLED 纯黑）。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ComposeEmptyActivityTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    AppThemeManager.init(context)
    // 应用语言状态（首次从 SharedPreferences 加载；真正的资源切换在 Activity.attachBaseContext）
    LocaleController.init(context)
    // 订阅设置写入版本号：设置页绕过 AppThemeManager 直接写 SettingsRepository 时，
    // 这里会重新同步内存状态并触发重组，避免「设置写完主题不刷新」。
    AppThemeManager.syncFromSettings(context)

    val isDark = when (AppThemeManager.darkMode) {
        1 -> false
        2 -> true
        else -> darkTheme
    }

    // 1. Miuix 调色板模式与控制器配置（越界参数由 buildMiuixThemeController 兜底）
    val darkMode = AppThemeManager.darkMode
    val colorMode = AppThemeManager.colorMode
    val seedColor = AppThemeManager.seedColor
    val isAmoled = AppThemeManager.isAmoled
    val paletteStyleIndex = AppThemeManager.paletteStyleIndex
    val useSpec2025 = AppThemeManager.useSpec2025
    val squircleEnabled = AppThemeManager.squircleEnabled
    val uiSkin = AppThemeManager.uiSkin
    val miuixController = remember(darkMode, colorMode, seedColor, isAmoled, paletteStyleIndex, useSpec2025) {
        buildMiuixThemeController(
            darkMode = darkMode,
            colorMode = colorMode,
            seedColor = seedColor,
            isAmoled = isAmoled,
            paletteStyleIndex = paletteStyleIndex,
            useSpec2025 = useSpec2025
        )
    }

    // 2. 在根层解析 Miuix 实际色彩方案（Monet 动态取色、种子色在此阶段求值）
    val baseColors = miuixController.currentColors()
    // AMOLED：直接以完整 baseColors 为 key，避免仅监听 surface 字段时切换种子色漏刷 primary 等强调色
    val colors = remember(baseColors, isAmoled, isDark) {
        if (isAmoled && isDark) amoledColors(baseColors) else baseColors
    }

    val md3Colors = remember(colors, isDark) {
        buildMd3ColorScheme(colors = colors, isDark = isDark)
    }

    // 3. 将 MiuixTheme 作为唯一全局主题根节点，单根传递最终 colors，彻底消除双层嵌套
    MiuixTheme(colors = colors) {
        // 返回事件派发器必须与 Activity 同源：activity 1.13 起 ComponentActivity 自身实现
        // NavigationEventDispatcherOwner 并把 owner 挂到 decorView 的 ViewTree 上，这里直接取用；
        // 不能再 parent = null 新建独立 root dispatcher，否则 Miuix 弹窗的预测性返回接不到系统手势。
        val view = LocalView.current
        val navOwner = remember(view) { view.findViewTreeNavigationEventDispatcherOwner() }
        val themedContent: @Composable () -> Unit = {
            MaterialTheme(
                colorScheme = md3Colors,
                motionScheme = AppMotionScheme,
                typography = Typography,
                content = {
                    // 提供宿主的明暗状态、平滑圆角总开关和稳定的皮肤内容接缝。
                    // COUI 宿主固定存在以保持组合树位置，实际页面接缝仍由当前皮肤值决定。
                    CompositionLocalProvider(
                        LocalAppDarkTheme provides isDark,
                        LocalCouiDarkTheme provides isDark,
                        LocalSquircleEnabled provides squircleEnabled,
                        LocalUiSkin provides uiSkin,
                        // 固定根内容的组合位置；切换皮肤只替换页面接缝的值，不再把业务内容
                        // 放到两个不同的宿主分支中，避免 NavHost 与弹窗 remember 状态被销毁。
                    ) {
                        val skinPages = if (uiSkin == UiSkin.COUI) CouiSkinPages else null
                        CouiSkinHost(
                            dark = isDark,
                            colors = colors,
                            isAmoled = isAmoled,
                        ) {
                            CompositionLocalProvider(
                                LocalSkinPages provides skinPages,
                                content = content,
                            )
                        }
                    }
                }
            )
        }
        if (navOwner != null) {
            CompositionLocalProvider(
                LocalNavigationEventDispatcherOwner provides navOwner,
                content = themedContent
            )
        } else {
            // 预览 / 非 Activity 宿主没有 ViewTree owner：不提供，避免引入与系统脱钩的派发器
            themedContent()
        }
    }
}
