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

package com.yunx.app.ui.screens

import android.content.ComponentName
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.input.then
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.itos.coui.chip.CouiChipDefaults
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.segmentbutton.SegmentedControl
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.textfield.CouiTextFieldDefaults
import com.itos.coui.textfield.UnderlinedTextField
import com.itos.coui.theme.CouiTheme
import com.yunx.app.R
import com.yunx.app.data.prefs.SettingsRepository
import com.yunx.app.ui.components.CouiAdaptiveDialog
import com.yunx.app.ui.components.CouiRowPosition
import com.yunx.app.ui.components.CouiSettingsChip
import com.yunx.app.ui.components.CouiSettingsDivider
import com.yunx.app.ui.components.CouiSettingsGroup
import com.yunx.app.ui.components.CouiSettingsScaffold
import com.yunx.app.ui.components.CouiSettingsSwitchRow
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.ui.theme.AppThemeManager
import com.yunx.app.ui.theme.readableSeedForeground
import com.yunx.app.util.AppStrings
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import top.yukonga.miuix.kmp.basic.ColorPalette
import top.yukonga.miuix.kmp.basic.ColorPicker
import top.yukonga.miuix.kmp.basic.ColorSpace
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Theme
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.symbol.Symbol
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle

/** 预置主题色（Material 风格种子色） */
private val presetColors = listOf(
    R.string.color_blue to 0xFF415F91L,
    R.string.color_indigo to 0xFF3F51B5L,
    R.string.color_purple to 0xFF6750A4L,
    R.string.color_rose to 0xFFC2185BL,
    R.string.color_red to 0xFFB3261EL,
    R.string.color_orange to 0xFFF4631CL,
    R.string.color_gold to 0xFFF9A825L,
    R.string.color_green to 0xFF38761DL,
    R.string.color_cyan to 0xFF00897BL,
    R.string.color_sky to 0xFF0288D1L,
)

/** 底部导航栏样式选项（顺序与 BottomBarStyle.ordinal 一一对应，不可调序） */
private val bottomBarStyleOptions = listOf(
    R.string.theme_bottom_bar_liquid,
    R.string.theme_bottom_bar_frosted,
    R.string.theme_bottom_bar_standard
)

/** 各档位说明文案（与 bottomBarStyleOptions 同序；模糊与折射均依赖 miuix-blur 的 RuntimeShader） */
private val bottomBarStyleHints = listOf(
    R.string.theme_bottom_bar_hint_liquid,
    R.string.theme_bottom_bar_hint_frosted,
    R.string.theme_bottom_bar_hint_standard
)

/**
 * 主题与外观设置页（COUI-Kit 原生设置域体系 + Miuix 0.9.5-rc06 色彩引擎与 GPU SDF 平滑圆角）：
 * - 外观模式、底栏样式、色彩规范采用 COUI `SegmentedControl` 与分组官方 `footer`；
 * - 调色盘采用 COUI `CouiAdaptiveDialog` + `UnderlinedTextField` + Miuix `ColorPicker(OKHSV)` / `ColorPalette` 双模式；
 * - 色块、图标预览采用 GPU SDF `squircleSurface` / `squircleBorder` + `couiButtonFeedback` + 轻触感反馈。
 */
@Composable
fun ThemeScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showColorPicker by remember { mutableStateOf(false) }

    val effectiveColorMode = if (AppThemeManager.colorMode == 0 && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        1
    } else {
        AppThemeManager.colorMode
    }

    val darkAppearance = when (AppThemeManager.darkMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }

    val settingsRepo = remember { SettingsRepository(context) }
    var appIconVariant by remember { mutableStateOf(settingsRepo.appIconVariant) }
    var imageScroll by remember { mutableStateOf(settingsRepo.videoImageInfiniteScroll) }
    val switchAppIcon: (Int) -> Unit = { variant ->
        val pm = context.packageManager
        val main = ComponentName(context, "com.yunx.app.MainActivity")
        val alias = ComponentName(context, "com.yunx.app.MainActivityIcon2")
        if (variant == 1) {
            pm.setComponentEnabledSetting(alias, PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
            pm.setComponentEnabledSetting(main, PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
        } else {
            pm.setComponentEnabledSetting(main, PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
            pm.setComponentEnabledSetting(alias, PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
        }
        settingsRepo.appIconVariant = variant
    }

    val pageColors = CouiPageDefaults.themeColors()
    val haptics = rememberHaptics()
    val currentBottomBarHint = bottomBarStyleHints.getOrNull(AppThemeManager.bottomBarStyle)
        ?.let { stringResource(it) }

    CouiSettingsScaffold(
        title = AppStrings.get(R.string.theme_title),
        onBack = onBack,
        modifier = modifier,
        overlays = {
            ColorPickerDialog(
                show = showColorPicker,
                initialColor = AppThemeManager.seedColor,
                onDismiss = { showColorPicker = false },
                onColorSelected = { color ->
                    AppThemeManager.setSeedColor(context, color)
                    showColorPicker = false
                }
            )
        },
    ) {
        // ---------- 外观模式 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.section_appearance_mode),
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                CouiText(
                    text = AppStrings.get(R.string.appearance_mode_hint),
                    kind = CouiTextKind.ItemSummary,
                    color = pageColors.summary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                val modes = listOf(
                    AppStrings.get(R.string.language_follow_system),
                    AppStrings.get(R.string.appearance_light),
                    AppStrings.get(R.string.appearance_dark)
                )
                SegmentedControl(
                    labels = modes,
                    selectedIndex = AppThemeManager.darkMode.coerceIn(0, modes.lastIndex),
                    onSelected = {
                        haptics.tick()
                        AppThemeManager.setDarkMode(context, it)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            CouiSettingsDivider()
            CouiSettingsSwitchRow(
                checked = AppThemeManager.isAmoled,
                onCheckedChange = { AppThemeManager.setAmoled(context, it) },
                title = AppStrings.get(R.string.theme_amoled_switch),
                summary = if (darkAppearance) {
                    AppStrings.get(R.string.theme_amoled_on_desc)
                } else {
                    AppStrings.get(R.string.theme_amoled_off_desc)
                },
                enabled = darkAppearance
            )
            CouiSettingsDivider()
            CouiSettingsSwitchRow(
                checked = AppThemeManager.squircleEnabled,
                onCheckedChange = { AppThemeManager.setSquircleEnabled(context, it) },
                title = AppStrings.get(R.string.theme_squircle_switch),
                summary = AppStrings.get(R.string.theme_squircle_desc),
                position = CouiRowPosition.Last,
            )
        }

        // ---------- 当前主题实时预览 ----------
        ThemePreviewCard()

        // ---------- 主题色彩 ----------
        val showMonetTuning = effectiveColorMode == 0 || effectiveColorMode == 2
        CouiSettingsGroup(
            title = AppStrings.get(R.string.theme_color_palette_label),
            footer = if (showMonetTuning) AppStrings.get(R.string.theme_color_spec_hint) else null,
            modifier = Modifier.padding(bottom = 16.dp),
        ) {
            CouiSettingsSwitchRow(
                title = AppStrings.get(R.string.theme_color_dynamic_switch),
                summary = AppStrings.get(R.string.theme_color_dynamic_hint),
                checked = AppThemeManager.colorMode == 0,
                position = CouiRowPosition.First,
                onCheckedChange = { on ->
                    AppThemeManager.setColorMode(context, if (on) 0 else 1)
                }
            )

            AnimatedVisibility(visible = effectiveColorMode != 0) {
                Column {
                    CouiSettingsDivider()
                    Column(modifier = Modifier.padding(16.dp)) {
                        CouiText(
                            text = AppStrings.get(R.string.theme_recommended_colors),
                            kind = CouiTextKind.GroupTitle,
                            color = CouiTheme.colorScheme.controlAccent,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(top = 6.dp, bottom = 6.dp)
                        ) {
                            itemsIndexed(presetColors) { _, (nameRes, color) ->
                                val isSelected = (effectiveColorMode == 1 && color == 0xFF415F91L) ||
                                    (effectiveColorMode == 2 && AppThemeManager.seedColor == color)
                                ColorSelectionItem(
                                    color = color,
                                    name = stringResource(nameRes),
                                    isSelected = isSelected,
                                    onClick = { AppThemeManager.setSeedColor(context, color) }
                                )
                            }
                            item {
                                val isCustomSelected = effectiveColorMode == 2 &&
                                    AppThemeManager.seedColor !in presetColors.map { it.second }
                                CustomColorButton(
                                    isSelected = isCustomSelected,
                                    customColor = AppThemeManager.seedColor,
                                    onClick = {
                                        AppThemeManager.setColorMode(context, 2)
                                        showColorPicker = true
                                    }
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showMonetTuning) {
                Column {
                    CouiSettingsDivider()
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        CouiText(
                            text = AppStrings.get(R.string.theme_palette_style_label),
                            kind = CouiTextKind.GroupTitle,
                            color = CouiTheme.colorScheme.controlAccent,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val paletteEntries = remember { ThemePaletteStyle.entries }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            itemsIndexed(paletteEntries) { index, style ->
                                val selected = AppThemeManager.paletteStyleIndex == index
                                CouiSettingsChip(
                                    text = style.name,
                                    onClick = { AppThemeManager.setPaletteStyleIndex(context, index) },
                                    colors = if (selected) {
                                        CouiChipDefaults.colors().copy(
                                            container = CouiTheme.colorScheme.controlAccent,
                                            content = CouiTheme.colorScheme.onAccent,
                                        )
                                    } else {
                                        CouiChipDefaults.colors()
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        CouiText(
                            text = AppStrings.get(R.string.theme_color_spec_label),
                            kind = CouiTextKind.GroupTitle,
                            color = CouiTheme.colorScheme.controlAccent,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SegmentedControl(
                            labels = listOf("Spec 2021", "Spec 2025"),
                            selectedIndex = if (AppThemeManager.useSpec2025) 1 else 0,
                            onSelected = {
                                haptics.tick()
                                AppThemeManager.setUseSpec2025(context, it == 1)
                            },
                            small = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // ---------- 底部导航栏 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.theme_bottom_bar_section),
            footer = currentBottomBarHint,
            modifier = Modifier.padding(bottom = 16.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                CouiText(
                    text = AppStrings.get(R.string.theme_bottom_bar_desc),
                    kind = CouiTextKind.ItemSummary,
                    color = pageColors.summary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                val styleLabels = bottomBarStyleOptions.map { stringResource(it) }
                SegmentedControl(
                    labels = styleLabels,
                    selectedIndex = AppThemeManager.bottomBarStyle.coerceIn(0, styleLabels.lastIndex),
                    onSelected = {
                        haptics.tick()
                        AppThemeManager.setBottomBarStyle(context, it)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // ---------- 图片展示 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.section_image_display),
            modifier = Modifier.padding(bottom = 12.dp),
        ) {
            CouiSettingsSwitchRow(
                checked = imageScroll,
                onCheckedChange = {
                    imageScroll = it
                    settingsRepo.videoImageInfiniteScroll = it
                },
                title = AppStrings.get(R.string.image_scroll_title),
                summary = AppStrings.get(R.string.image_scroll_desc),
                position = CouiRowPosition.Single,
            )
        }

        // ---------- 桌面图标 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.section_desktop_icon),
            footer = AppStrings.get(R.string.icon_apply_hint),
            modifier = Modifier.padding(bottom = 12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                AppIconOption(
                    iconRes = R.drawable.icon,
                    name = AppStrings.get(R.string.icon_classic),
                    isSelected = appIconVariant == 0,
                    onClick = {
                        appIconVariant = 0
                        switchAppIcon(0)
                    }
                )
                AppIconOption(
                    iconRes = R.drawable.icon2,
                    name = AppStrings.get(R.string.icon_new),
                    isSelected = appIconVariant == 1,
                    onClick = {
                        appIconVariant = 1
                        switchAppIcon(1)
                    }
                )
            }
        }
    }
}

/** 当前主题实时预览卡片：使用 GPU SDF 平滑圆角与 COUI 排版实时反馈当前配色。 */
@Composable
private fun ThemePreviewCard() {
    val colors = MiuixTheme.colorScheme
    val pageColors = CouiPageDefaults.themeColors()
    CouiSettingsGroup(
        title = AppStrings.get(R.string.theme_preview_title),
        modifier = Modifier.padding(bottom = 16.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            CouiText(
                text = AppStrings.get(R.string.theme_preview_desc),
                kind = CouiTextKind.ItemSummary,
                color = pageColors.summary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .squircleBackground(color = colors.primary, cornerRadius = 14.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .squircleBackground(color = colors.surface, cornerRadius = 14.dp)
                        .squircleBorder(width = 1.dp, color = colors.dividerLine, cornerRadius = 14.dp)
                        .padding(12.dp)
                ) {
                    Column {
                        CouiText(
                            text = AppStrings.get(R.string.theme_preview_body),
                            kind = CouiTextKind.ItemTitle,
                            color = colors.onSurface,
                        )
                        CouiText(
                            text = AppStrings.get(R.string.theme_preview_caption),
                            kind = CouiTextKind.ItemSummary,
                            color = colors.onSurfaceSecondary,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PreviewSwatch(color = colors.surfaceContainer, label = AppStrings.get(R.string.theme_preview_container), modifier = Modifier.weight(1f))
                PreviewSwatch(color = colors.surfaceContainerHigh, label = AppStrings.get(R.string.theme_preview_container_high), modifier = Modifier.weight(1f))
                PreviewSwatch(color = colors.surfaceContainerHighest, label = AppStrings.get(R.string.theme_preview_container_highest), modifier = Modifier.weight(1f))
            }
        }
    }
}

/** 预览色块：GPU SDF 平滑圆角展示容器分层灰阶 */
@Composable
private fun PreviewSwatch(
    color: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .squircleBackground(color = color, cornerRadius = 8.dp)
                .squircleBorder(
                    width = 1.dp,
                    color = MiuixTheme.colorScheme.dividerLine,
                    cornerRadius = 8.dp,
                )
        )
        Spacer(modifier = Modifier.height(4.dp))
        CouiText(
            text = label,
            kind = CouiTextKind.GroupFooter,
            color = CouiPageDefaults.themeColors().summary,
            textAlign = TextAlign.Center,
        )
    }
}

/** 预置色圆点（单层无障碍 selectable + COUI 按压反馈 + GPU SDF 平滑圆角） */
@Composable
internal fun ColorSelectionItem(
    color: Long,
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val source = remember { MutableInteractionSource() }
    val haptics = rememberHaptics()
    Column(
        modifier = modifier
            .selectable(
                selected = isSelected,
                interactionSource = source,
                indication = null,
                role = Role.RadioButton,
                onClick = {
                    haptics.tick()
                    onClick()
                },
            )
            .semantics(mergeDescendants = true) { contentDescription = name },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .squircleSurface(color = Color(color.toInt()), cornerRadius = 14.dp)
                .couiButtonFeedback(CouiTheme.isDark, source, enabled = true)
                .squircleBorder(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) CouiTheme.colorScheme.controlAccent else MiuixTheme.colorScheme.dividerLine,
                    cornerRadius = 14.dp,
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Symbol(
                    symbol = MiuixIcons.Symbol.Ok,
                    contentDescription = null,
                    weight = SymbolWeights.Demibold,
                    tint = readableSeedForeground(Color(color.toInt())),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        CouiText(
            text = name,
            kind = CouiTextKind.GroupFooter,
            color = if (isSelected) CouiTheme.colorScheme.controlAccent else CouiPageDefaults.themeColors().summary,
            textAlign = TextAlign.Center,
        )
    }
}

/** 自定义颜色按钮（单层 selectable + COUI 按压反馈 + GPU SDF 平滑圆角） */
@Composable
private fun CustomColorButton(
    isSelected: Boolean,
    customColor: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val source = remember { MutableInteractionSource() }
    val haptics = rememberHaptics()
    Column(
        modifier = modifier
            .selectable(
                selected = isSelected,
                interactionSource = source,
                indication = null,
                role = Role.RadioButton,
                onClick = {
                    haptics.tick()
                    onClick()
                },
            )
            .semantics(mergeDescendants = true) { contentDescription = AppStrings.get(R.string.rs_custom) },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val fillColor = if (isSelected) Color(customColor.toInt()) else MiuixTheme.colorScheme.surfaceContainerHigh
        Box(
            modifier = Modifier
                .size(48.dp)
                .squircleSurface(color = fillColor, cornerRadius = 14.dp)
                .couiButtonFeedback(CouiTheme.isDark, source, enabled = true)
                .squircleBorder(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) CouiTheme.colorScheme.controlAccent else MiuixTheme.colorScheme.dividerLine,
                    cornerRadius = 14.dp,
                ),
            contentAlignment = Alignment.Center
        ) {
            Symbol(
                symbol = MiuixIcons.Symbol.Theme,
                contentDescription = null,
                weight = if (isSelected) SymbolWeights.Demibold else SymbolWeights.Regular,
                tint = if (isSelected) {
                    readableSeedForeground(Color(customColor.toInt()))
                } else {
                    CouiPageDefaults.themeColors().summary
                },
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        CouiText(
            text = AppStrings.get(R.string.rs_custom),
            kind = CouiTextKind.GroupFooter,
            color = if (isSelected) CouiTheme.colorScheme.controlAccent else CouiPageDefaults.themeColors().summary,
            textAlign = TextAlign.Center,
        )
    }
}

// ================= 调色盘 Dialog（COUI 自适应 Dialog + UnderlinedTextField + Miuix ColorPicker/ColorPalette） =================

@Composable
internal fun ColorPickerDialog(
    show: Boolean = true,
    initialColor: Long,
    onDismiss: () -> Unit,
    onColorSelected: (Long) -> Unit
) {
    var currentColor by remember(show, initialColor) { mutableStateOf(Color(initialColor.toInt())) }
    // 0 = OKHSV 精细滑条，1 = HSV 色板网格快选
    var pickerMode by remember(show) { mutableIntStateOf(0) }
    val hexState = rememberTextFieldState(initialText = colorToHex(currentColor).removePrefix("#"))
    val haptics = rememberHaptics()
    val dark = CouiTheme.isDark

    // 外部拖动取色器时回写 HEX 输入框；用户手输满 6 位时反向更新色块
    LaunchedEffect(currentColor) {
        val hex = colorToHex(currentColor).removePrefix("#")
        if (hexState.text.toString() != hex) {
            hexState.setTextAndPlaceCursorAtEnd(hex)
        }
    }
    LaunchedEffect(hexState) {
        snapshotFlow { hexState.text.toString() }
            .drop(1)
            .distinctUntilChanged()
            .collect { filtered ->
                if (filtered.length == 6) {
                    runCatching { hexToColor(filtered) }.onSuccess { currentColor = it }
                }
            }
    }

    CouiAdaptiveDialog(
        visible = show,
        title = AppStrings.get(R.string.theme_custom_color_title),
        onDismissRequest = onDismiss,
        confirmAction = CouiDialogAction(
            text = AppStrings.get(R.string.action_apply),
            style = CouiDialogActionStyle.Primary,
            onClick = { onColorSelected(currentColor.toArgb().toLong() and 0xFFFFFFFFL) },
        ),
        dismissAction = CouiDialogAction(
            text = AppStrings.get(R.string.csa_cancel),
            onClick = onDismiss,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CouiDialogDefaults.contentPadding)
                .padding(top = 4.dp, bottom = 16.dp),
        ) {
            // 顶部：COUI UnderlinedTextField（HEX 输入） + 实时色块预览
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UnderlinedTextField(
                    modifier = Modifier.weight(1f),
                    state = hexState,
                    clearable = false,
                    minLines = 1,
                    maxLines = 1,
                    inputTransformation = InputTransformation.maxLengthTrim(6).then {
                        val filtered = asCharSequence().filter { it.isLetterOrDigit() }.toString().uppercase()
                        if (filtered != asCharSequence().toString()) {
                            replace(0, length, filtered)
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        keyboardType = KeyboardType.Ascii
                    ),
                    textStyle = MiuixTheme.textStyles.title3.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                    ),
                    dark = dark,
                    colors = CouiTextFieldDefaults.underlinedColors(dark),
                    contentPadding = PaddingValues(vertical = 10.dp),
                    leading = {
                        CouiText(
                            text = "#",
                            kind = CouiTextKind.TopBar,
                            color = CouiPageDefaults.themeColors().summary,
                        )
                    },
                )
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .squircleBackground(color = currentColor, cornerRadius = 12.dp)
                        .squircleBorder(width = 1.dp, color = MiuixTheme.colorScheme.dividerLine, cornerRadius = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 模式切换：OKHSV 精细滑条 vs HSV 网格快选（Miuix 0.9.5-rc06 双取色组件并用）
            SegmentedControl(
                labels = listOf("OKHSV", "Palette"),
                selectedIndex = pickerMode,
                onSelected = {
                    haptics.tick()
                    pickerMode = it
                },
                small = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (pickerMode == 0) {
                ColorPicker(
                    color = currentColor,
                    onColorChanged = { currentColor = it },
                    colorSpace = ColorSpace.OKHSV,
                    showPreview = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                ColorPalette(
                    color = currentColor,
                    onColorChanged = { currentColor = it },
                    showPreview = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

// ================= 桌面图标选项 =================

/** 桌面图标选项（单层 selectable + COUI 按压反馈 + GPU SDF 平滑圆角） */
@Composable
private fun AppIconOption(
    iconRes: Int,
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val haptics = rememberHaptics()
    Column(
        modifier = Modifier
            .selectable(
                selected = isSelected,
                interactionSource = source,
                indication = null,
                role = Role.RadioButton,
                onClick = {
                    haptics.tick()
                    onClick()
                },
            )
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .squircleClip(18.dp)
                .couiButtonFeedback(CouiTheme.isDark, source, enabled = true)
                .squircleBorder(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) CouiTheme.colorScheme.controlAccent else MiuixTheme.colorScheme.dividerLine,
                    cornerRadius = 18.dp,
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = name,
                modifier = Modifier
                    .size(64.dp)
                    .squircleClip(14.dp)
            )
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .background(CouiTheme.colorScheme.controlAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Symbol(
                        symbol = MiuixIcons.Symbol.Ok,
                        contentDescription = AppStrings.get(R.string.content_desc_selected),
                        weight = SymbolWeights.Demibold,
                        tint = CouiTheme.colorScheme.onAccent,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        CouiText(
            text = name,
            kind = CouiTextKind.GroupFooter,
            color = if (isSelected) CouiTheme.colorScheme.controlAccent else CouiPageDefaults.themeColors().summary,
            textAlign = TextAlign.Center,
        )
    }
}

private fun colorToHex(color: Color): String {
    val red = (color.red * 255).toInt()
    val green = (color.green * 255).toInt()
    val blue = (color.blue * 255).toInt()
    return "#%02X%02X%02X".format(red, green, blue)
}

private fun hexToColor(hex: String): Color {
    val clean = hex.removePrefix("#")
    return Color(
        red = clean.substring(0, 2).toInt(16) / 255f,
        green = clean.substring(2, 4).toInt(16) / 255f,
        blue = clean.substring(4, 6).toInt(16) / 255f
    )
}
