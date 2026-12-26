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

package com.yunx.app.ui.items

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yunx.app.ui.theme.LocalAppDarkTheme
import com.yunx.app.R
import com.yunx.app.ui.components.LocalBlurBackdrop
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.ui.theme.effectsDefault
import com.yunx.app.ui.theme.effectsFast
import com.yunx.app.ui.theme.spatialDefault
import com.yunx.app.ui.theme.spatialFast
import com.yunx.app.util.AppStrings
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButtonDefaults
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.glass.glassPress
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.symbol.Symbol
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.itos.coui.button.Button as CouiButton
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.icon.Icon as CouiIcon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.shape.CouiShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.theme.CouiTheme
import com.yunx.app.ui.skin.LocalUiSkin
import com.yunx.app.ui.skin.UiSkin

/**
 * 浮动操作菜单项：标签 + 图标 + 可选选中态。
 */
data class FabMenuItem(
    val label: String,
    val icon: ImageVector,
    val isSelected: Boolean = false,
    val onClick: () -> Unit
)

/**
 * 浮动操作菜单（Miuix Glass 体系）：
 * - 右下角主按钮为 `GlassFloatingActionButton`，默认自动读取 [LocalBlurBackdrop]；
 * - 展开时 `Add` 图标顺滑旋转 45° 变为 `×`（消除切换图标叠加旋转导致的跳帧）；
 * - 展开菜单项全部使用 `glassPanel`（选中态叠加主色玻璃层，未选态透出薄玻璃材质）+ `glassPress` 按压缩放 + 触感反馈；
 * - 降级表面采用 `miuix-squircle` 原生 GPU SDF `squircleSurface`。
 */
@Composable
fun BoxScope.CustomFabMenu(
    expanded: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    items: List<FabMenuItem>,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    backdrop: Backdrop? = LocalBlurBackdrop.current,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiFabMenu(
            expanded = expanded,
            onCheckedChange = onCheckedChange,
            items = items,
            modifier = modifier,
            visible = visible,
        )
        return
    }
    // FAB 图标旋转：展开时 ＋ 平滑旋转 45° 变为 ✕，不中途切换图标避免跳帧
    val fabRotation by animateFloatAsState(
        targetValue = if (expanded) 45f else 0f,
        animationSpec = spatialDefault(),
        label = "fabRotation"
    )
    val haptics = rememberHaptics()
    val isDark = LocalAppDarkTheme.current
    val itemGlassShape = remember { GlassShape(16.dp) }
    val fabGlassShape = remember { GlassShape(18.dp) }
    val primaryGlassMaterial = GlassFloatingActionButtonDefaults.material()

    // 展开时覆盖全屏的透明点击层：点击菜单外区域收起
    if (expanded) {
        Box(
            modifier = Modifier
                .matchParentSize()
                // 纯手势遮罩：不产生语义节点，否则 TalkBack 会读出一个覆盖整屏的无名可点区域
                .clearAndSetSemantics { }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onCheckedChange(false) }
        )
    }

    Column(
        modifier = modifier
            .align(Alignment.BottomEnd)
            .padding(end = 16.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.Bottom
    ) {
        // ---------- 菜单项 ----------
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(effectsDefault()) + slideInVertically(spatialDefault()) { it / 2 },
            exit = fadeOut(effectsFast()) + slideOutVertically(spatialFast()) { it / 2 }
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                items.forEach { item ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val fallbackColor = if (item.isSelected) {
                        MiuixTheme.colorScheme.primary
                    } else {
                        MiuixTheme.colorScheme.surfaceContainer
                    }
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .glassPress(interactionSource)
                            .glassPanel(
                                backdrop = backdrop,
                                shape = itemGlassShape,
                                style = GlassDefaults.style(isDark),
                                material = if (item.isSelected) {
                                    primaryGlassMaterial
                                } else {
                                    GlassMaterials.puredThinGlass(isDark)
                                },
                                stroke = GlassEdgeStrokes.forTheme(isDark),
                                shadow = GlassShadows.Regular,
                                shading = false,
                                fallback = Modifier.squircleSurface(
                                    color = fallbackColor,
                                    cornerRadius = 16.dp,
                                ),
                            )
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                            ) {
                                haptics.tick()
                                item.onClick()
                                onCheckedChange(false)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        FabMenuItemContent(item = item)
                    }
                }
            }
        }

        // ---------- 主 FAB ----------
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(effectsDefault()) + scaleIn(spatialDefault(), initialScale = 0.8f),
            exit = fadeOut(effectsFast()) + scaleOut(spatialFast(), targetScale = 0.8f),
        ) {
            GlassFloatingActionButton(
                onClick = {
                    haptics.tick()
                    onCheckedChange(!expanded)
                },
                backdrop = backdrop,
                size = 52.dp,
                shape = fabGlassShape,
            ) {
                Symbol(
                    symbol = MiuixIcons.Symbol.Add,
                    contentDescription = if (expanded) {
                        AppStrings.get(R.string.content_desc_close_menu)
                    } else {
                        AppStrings.get(R.string.content_desc_open_menu)
                    },
                    weight = SymbolWeights.Medium,
                    tint = MiuixTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer { rotationZ = fabRotation }
                )
            }
        }
    }
}

/** COUI 皮肤的浮动菜单：使用 COUI Button 与 COUI 图标，保留同一组业务回调。 */
@Composable
private fun BoxScope.CouiFabMenu(
    expanded: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    items: List<FabMenuItem>,
    modifier: Modifier,
    visible: Boolean,
) {
    if (expanded) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clearAndSetSemantics { }
                .clickable { onCheckedChange(false) },
        )
    }
    Column(
        modifier = modifier
            .align(Alignment.BottomEnd)
            .padding(end = 16.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AnimatedVisibility(visible = expanded) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items.forEach { item ->
                    CouiButton(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(CouiShape(16.dp)),
                        onClick = {
                            item.onClick()
                            onCheckedChange(false)
                        },
                        style = if (item.isSelected) CouiButtonStyle.Primary else CouiButtonStyle.Secondary,
                        colors = if (item.isSelected) {
                            CouiButtonDefaults.primaryColors()
                        } else {
                            CouiButtonDefaults.secondaryColors()
                        },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        CouiIcon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = if (item.isSelected) CouiTheme.colorScheme.onAccent else CouiTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        CouiText(
                            text = item.label,
                            kind = CouiTextKind.ItemTitle,
                            color = if (item.isSelected) CouiTheme.colorScheme.onAccent else CouiTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
        AnimatedVisibility(visible = visible) {
            CouiButton(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CouiShape(18.dp)),
                onClick = { onCheckedChange(!expanded) },
                style = CouiButtonStyle.Primary,
                colors = CouiButtonDefaults.primaryColors(),
                contentPadding = PaddingValues(0.dp),
            ) {
                CouiIcon(
                    imageVector = if (expanded) CouiIcons.Outlined.Close else CouiIcons.Outlined.Add,
                    contentDescription = null,
                    tint = CouiTheme.colorScheme.onAccent,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun FabMenuItemContent(item: FabMenuItem) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = if (item.isSelected) {
                MiuixTheme.colorScheme.onPrimary
            } else {
                MiuixTheme.colorScheme.onSurface
            }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = item.label,
            style = MiuixTheme.textStyles.button,
            fontWeight = if (item.isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (item.isSelected) {
                MiuixTheme.colorScheme.onPrimary
            } else {
                MiuixTheme.colorScheme.onSurface
            }
        )
        if (item.isSelected) {
            Spacer(modifier = Modifier.width(8.dp))
            Symbol(
                symbol = MiuixIcons.Symbol.Ok,
                contentDescription = AppStrings.get(R.string.content_desc_selected),
                weight = SymbolWeights.Medium,
                modifier = Modifier.size(16.dp),
                tint = MiuixTheme.colorScheme.onPrimary
            )
        }
    }
}
