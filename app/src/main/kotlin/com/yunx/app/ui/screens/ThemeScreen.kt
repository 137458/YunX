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
import android.graphics.Color as AndroidColor
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.itos.coui.icon.Icon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.radiobutton.RadioButton
import com.itos.coui.segmentbutton.SegmentedControl
import com.itos.coui.shape.CouiShape
import com.itos.coui.slider.Slider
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
import com.yunx.app.ui.components.CouiSettingsRadioRow
import com.yunx.app.ui.components.CouiSettingsScaffold
import com.yunx.app.ui.components.CouiSettingsSwitchRow
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.ui.skin.UiSkin
import com.yunx.app.ui.theme.AppThemeManager
import com.yunx.app.ui.theme.readableSeedForeground
import com.yunx.app.util.AppStrings
import kotlin.math.roundToInt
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

/** 各档位说明文案（与 bottomBarStyleOptions 同序）。 */
private val bottomBarStyleHints = listOf(
    R.string.theme_bottom_bar_hint_liquid,
    R.string.theme_bottom_bar_hint_frosted,
    R.string.theme_bottom_bar_hint_standard
)

internal fun isCouiSegmentedControlSupported(apiLevel: Int): Boolean =
    apiLevel >= Build.VERSION_CODES.S

/**
 * COUI 分段控件的版本适配：应用最低 API 31 已支持默认实色模式；只有显式 backdrop 渲染器要求 API 34。
 * 此包装器不传 backdrop，因此 API 31+ 直接使用官方胶囊控件，低于应用 minSdk 才走单选行降级。
 */
@Composable
private fun CouiVersionedSegmentedControl(
    labels: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    small: Boolean = false,
) {
    if (labels.isEmpty()) return
    val safeSelectedIndex = selectedIndex.coerceIn(labels.indices)
    if (isCouiSegmentedControlSupported(Build.VERSION.SDK_INT)) {
        SegmentedControl(
            labels = labels,
            selectedIndex = safeSelectedIndex,
            onSelected = onSelected,
            small = small,
            modifier = modifier,
        )
    } else {
        Column(modifier = modifier) {
            labels.forEachIndexed { index, label ->
                if (index > 0) {
                    CouiSettingsDivider()
                }
                val position = when {
                    labels.size <= 1 -> CouiRowPosition.Single
                    index == 0 -> CouiRowPosition.First
                    index == labels.lastIndex -> CouiRowPosition.Last
                    else -> CouiRowPosition.Middle
                }
                CouiSettingsRadioRow(
                    title = label,
                    selected = index == safeSelectedIndex,
                    onClick = { onSelected(index) },
                    position = position,
                )
            }
        }
    }
}

/**
 * 主题与外观设置页：设置分组、分段选择、取色滑块及弹窗均采用 COUI 原生组件。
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
        // ---------- 界面皮肤 ----------
        val skinOptions = remember { UiSkin.entries }
        CouiSettingsGroup(
            title = AppStrings.get(R.string.theme_ui_skin_section),
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                CouiVersionedSegmentedControl(
                    labels = listOf("Miuix", "COUI"),
                    selectedIndex = skinOptions.indexOf(AppThemeManager.uiSkin).coerceAtLeast(0),
                    onSelected = { index ->
                        skinOptions.getOrNull(index)?.let { skin ->
                            if (skin != AppThemeManager.uiSkin) {
                                haptics.tick()
                                AppThemeManager.setUiSkin(context, skin)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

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
                CouiVersionedSegmentedControl(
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
                enabled = darkAppearance,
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
                            modifier = Modifier.selectableGroup(),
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
                        CouiVersionedSegmentedControl(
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
                CouiVersionedSegmentedControl(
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
                    .selectableGroup()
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

/** 当前主题实时预览：仅展示 COUI 宿主实际提供的配色与排版。 */
@Composable
private fun ThemePreviewCard() {
    val colors = CouiTheme.colorScheme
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
                        .background(color = colors.controlAccent, shape = CouiShape(14.dp))
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(color = colors.surface, shape = CouiShape(14.dp))
                        .border(width = 1.dp, color = colors.outlineVariant, shape = CouiShape(14.dp))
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
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PreviewSwatch(color = colors.container, label = AppStrings.get(R.string.theme_preview_container), modifier = Modifier.weight(1f))
                PreviewSwatch(color = colors.card, label = AppStrings.get(R.string.theme_preview_container_high), modifier = Modifier.weight(1f))
                PreviewSwatch(color = colors.menuSurface, label = AppStrings.get(R.string.theme_preview_container_highest), modifier = Modifier.weight(1f))
            }
        }
    }
}

/** 预览色块：使用 COUI 形状展示容器配色。 */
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
                .background(color = color, shape = CouiShape(8.dp))
                .border(
                    width = 1.dp,
                    color = CouiTheme.colorScheme.outlineVariant,
                    shape = CouiShape(8.dp),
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

/** 预置色选项：整项单选语义与 COUI 按压反馈共用同一交互源。 */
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
                .clip(CouiShape(14.dp))
                .background(Color(color.toInt()))
                .couiButtonFeedback(CouiTheme.isDark, source, enabled = true)
                .border(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) CouiTheme.colorScheme.controlAccent else CouiTheme.colorScheme.outlineVariant,
                    shape = CouiShape(14.dp),
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                RadioButton(
                    selected = true,
                    modifier = Modifier
                        .background(CouiTheme.colorScheme.surface, CouiShape(14.dp))
                        .padding(2.dp),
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

/** 自定义颜色入口：使用 COUI 原生编辑图标。 */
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
        val fillColor = if (isSelected) Color(customColor.toInt()) else CouiTheme.colorScheme.menuSurface
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CouiShape(14.dp))
                .background(fillColor)
                .couiButtonFeedback(CouiTheme.isDark, source, enabled = true)
                .border(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) CouiTheme.colorScheme.controlAccent else CouiTheme.colorScheme.outlineVariant,
                    shape = CouiShape(14.dp),
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = CouiIcons.Filled.Pen,
                contentDescription = null,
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

// ================= 调色盘 Dialog =================

@Composable
internal fun ColorPickerDialog(
    show: Boolean = true,
    initialColor: Long,
    onDismiss: () -> Unit,
    onColorSelected: (Long) -> Unit
) {
    var currentColor by remember(show, initialColor) { mutableStateOf(Color(initialColor.toInt())) }
    var hexText by remember(show, initialColor) { mutableStateOf(colorToHex(currentColor).removePrefix("#")) }
    val dark = CouiTheme.isDark
    var hsv by remember(show, initialColor) {
        mutableStateOf(FloatArray(3).also { AndroidColor.colorToHSV(initialColor.toInt(), it) })
    }
    val updateHsv: (Int, Float) -> Unit = { channel, value ->
        val channels = hsv.copyOf()
        channels[channel] = value
        hsv = channels
        currentColor = Color(AndroidColor.HSVToColor(channels))
        hexText = colorToHex(currentColor).removePrefix("#")
    }

    CouiAdaptiveDialog(
        visible = show,
        title = AppStrings.get(R.string.theme_custom_color_title),
        onDismissRequest = onDismiss,
        confirmAction = CouiDialogAction(
            text = AppStrings.get(R.string.action_apply),
            style = CouiDialogActionStyle.Primary,
            enabled = hexText.length == 6,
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
            // 顶部：HEX 输入与实时色块预览
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UnderlinedTextField(
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = AppStrings.get(R.string.color_hex_desc) },
                    value = hexText,
                    onValueChange = { input ->
                        hexText = input
                            .filter { it in '0'..'9' || it.uppercaseChar() in 'A'..'F' }
                            .take(6)
                            .uppercase()
                        if (hexText.length == 6) {
                            val color = hexToColor(hexText)
                            if (color != currentColor) {
                                currentColor = color
                                hsv = FloatArray(3).also { AndroidColor.colorToHSV(color.toArgb(), it) }
                            }
                        }
                    },
                    clearable = false,
                    minLines = 1,
                    maxLines = 1,
                    counter = "${hexText.length}/6",
                    counterIsError = hexText.length < 6,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        keyboardType = KeyboardType.Ascii
                    ),
                    textStyle = CouiTextFieldDefaults.textStyle().copy(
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
                        .clip(CouiShape(12.dp))
                        .background(currentColor)
                        .border(width = 1.dp, color = CouiTheme.colorScheme.outlineVariant, shape = CouiShape(12.dp))
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            ColorSlider(
                label = AppStrings.get(R.string.color_hue),
                value = hsv[0],
                valueRange = 0f..360f,
                onValueChange = { value -> updateHsv(0, value) },
            )
            ColorSlider(
                label = AppStrings.get(R.string.color_saturation),
                value = hsv[1],
                valueRange = 0f..1f,
                onValueChange = { value -> updateHsv(1, value) },
            )
            ColorSlider(
                label = AppStrings.get(R.string.color_value),
                value = hsv[2],
                valueRange = 0f..1f,
                onValueChange = { value -> updateHsv(2, value) },
            )
        }
    }
}

@Composable
private fun ColorSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CouiText(text = label, kind = CouiTextKind.ItemTitle, color = CouiTheme.colorScheme.onSurface)
            CouiText(
                text = if (valueRange.endInclusive > 1f) value.roundToInt().toString() else "${(value * 100).roundToInt()}%",
                kind = CouiTextKind.ItemSummary,
                color = CouiTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = label },
            value = value.coerceIn(valueRange),
            onValueChange = onValueChange,
            valueRange = valueRange,
            hapticEnabled = true,
        )
    }
}

// ================= 桌面图标选项 =================

/** 桌面图标选项：整项单选语义与 COUI 原生形状、图标保持一致。 */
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
                .clip(CouiShape(18.dp))
                .couiButtonFeedback(CouiTheme.isDark, source, enabled = true)
                .border(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) CouiTheme.colorScheme.controlAccent else CouiTheme.colorScheme.outlineVariant,
                    shape = CouiShape(18.dp),
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = name,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CouiShape(14.dp))
            )
            if (isSelected) {
                RadioButton(
                    selected = true,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(20.dp)
                        .background(CouiTheme.colorScheme.surface, CouiShape(999.dp, 2f)),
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

private fun colorToHex(color: Color): String {
    return "#%06X".format(color.toArgb() and 0xFFFFFF)
}

private fun hexToColor(hex: String): Color {
    val clean = hex.removePrefix("#")
    return Color(
        red = clean.substring(0, 2).toInt(16) / 255f,
        green = clean.substring(2, 4).toInt(16) / 255f,
        blue = clean.substring(4, 6).toInt(16) / 255f
    )
}
