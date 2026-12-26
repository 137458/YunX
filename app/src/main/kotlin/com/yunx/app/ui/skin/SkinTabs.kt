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

import androidx.annotation.RequiresApi
import androidx.compose.foundation.Indication
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.chip.ChipTabRow
import com.itos.coui.chip.CouiChipTabItem
import com.itos.coui.shape.CouiCapsuleShape
import com.yunx.app.util.PermissionState
import top.yukonga.miuix.kmp.basic.TabRow as MiuixTabRow
import top.yukonga.miuix.kmp.basic.TabRowDefaults as MiuixTabRowDefaults
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults
import top.yukonga.miuix.kmp.glass.GlassScrollableTabRow

/** 选中项滚动请求使用的包内 seam；调用方只需要提供恢复后的索引和列表长度。 */
internal fun selectedTabScrollIndex(selectedIndex: Int, itemCount: Int): Int? =
    if (itemCount == 0) null else selectedIndex.coerceIn(0, itemCount - 1)

private val CouiNativeTabHeight = 32.dp
private val CouiNativeTabMinWidth = 52.dp
private val CouiNativeTabMaxWidth = 240.dp

// Miuix 0.9.5-rc06 的 TabRow 默认尺寸；写成纯数值，避免 COUI 调用方触发 Miuix 默认对象初始化。
private val SkinTabRowMinWidth = 76.dp
private val SkinTabRowMaxWidth = 98.dp
private val SkinTabRowHeight = 42.dp
private val SkinTabRowCornerRadius = 12.dp

/** 分类栏共享的四色接口，避免在皮肤间读取库内私有颜色字段。 */
@Immutable
data class SkinTabRowColors(
    val backgroundColor: Color,
    val contentColor: Color,
    val selectedBackgroundColor: Color,
    val selectedContentColor: Color,
)

object SkinTabRowDefaults {
    @Composable
    fun tabRowColors(
        backgroundColor: Color = SkinTheme.colorScheme.surface,
        contentColor: Color = SkinTheme.colorScheme.onSurfaceVariantSummary,
        selectedBackgroundColor: Color = SkinTheme.colorScheme.surfaceContainer,
        selectedContentColor: Color = SkinTheme.colorScheme.onBackground,
    ): SkinTabRowColors = SkinTabRowColors(
        backgroundColor = backgroundColor,
        contentColor = contentColor,
        selectedBackgroundColor = selectedBackgroundColor,
        selectedContentColor = selectedContentColor,
    )
}

/** 固定分类栏的双皮肤入口。 */
@Composable
internal fun SkinTabRow(
    tabs: List<String>,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    colors: SkinTabRowColors = SkinTabRowDefaults.tabRowColors(),
    minWidth: Dp = SkinTabRowMinWidth,
    maxWidth: Dp = SkinTabRowMaxWidth,
    height: Dp = SkinTabRowHeight,
    cornerRadius: Dp = SkinTabRowCornerRadius,
    itemSpacing: Dp = 9.dp,
    contentAlignment: Alignment = Alignment.Center,
    listState: LazyListState? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = null,
) {
    val normalizedIndex = selectedTabScrollIndex(selectedTabIndex, tabs.size) ?: return
    if (LocalUiSkin.current == UiSkin.MIUIX) {
        MiuixTabRow(
            tabs = tabs,
            selectedTabIndex = normalizedIndex,
            onTabSelected = onTabSelected,
            modifier = modifier,
            colors = MiuixTabRowDefaults.tabRowColors(
                backgroundColor = colors.backgroundColor,
                contentColor = colors.contentColor,
                selectedBackgroundColor = colors.selectedBackgroundColor,
                selectedContentColor = colors.selectedContentColor,
            ),
            minWidth = minWidth,
            maxWidth = maxWidth,
            height = height,
            cornerRadius = cornerRadius,
            itemSpacing = itemSpacing,
            contentAlignment = contentAlignment,
            listState = listState,
            interactionSource = interactionSource,
            indication = indication,
        )
    } else {
        CouiTabRow(
            tabs = tabs,
            selectedIndex = normalizedIndex,
            onSelect = onTabSelected,
            modifier = modifier,
            minWidth = minWidth,
            maxWidth = maxWidth,
            height = height,
            itemSpacing = itemSpacing,
            contentPadding = PaddingValues(horizontal = 12.dp),
            colors = colors,
        )
    }
}

/** Glass 滚动分类栏的双皮肤入口。 */
@Composable
internal fun SkinGlassScrollableTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    backdrop: Backdrop?,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    height: Dp = 48.dp,
    tabGap: Dp = 8.dp,
    minTabWidth: Dp = 56.dp,
) {
    val normalizedIndex = selectedTabScrollIndex(selectedIndex, tabs.size) ?: return
    if (LocalUiSkin.current == UiSkin.MIUIX) {
        GlassScrollableTabRow(
            tabs = tabs,
            selectedIndex = normalizedIndex,
            onSelect = onSelect,
            backdrop = backdrop,
            modifier = modifier,
            contentPadding = contentPadding,
            style = GlassDefaults.Style,
            alpha = 1f,
            surfaceAlpha = 1f,
            stroke = GlassTabRowDefaults.stroke(),
            shadow = GlassShadows.Float,
            material = GlassTabRowDefaults.material(),
            height = height,
            tabGap = tabGap,
            minTabWidth = minTabWidth,
            colors = GlassTabRowDefaults.primaryColors(),
        )
    } else {
        CouiTabRow(
            tabs = tabs,
            selectedIndex = normalizedIndex,
            onSelect = onSelect,
            modifier = modifier,
            minWidth = minTabWidth,
            maxWidth = 240.dp,
            height = height,
            itemSpacing = tabGap,
            contentPadding = contentPadding,
            colors = SkinTabRowDefaults.tabRowColors(),
        )
    }
}

@Composable
private fun CouiTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
    minWidth: Dp,
    maxWidth: Dp,
    height: Dp,
    itemSpacing: Dp,
    contentPadding: PaddingValues,
    colors: SkinTabRowColors,
) {
    if (tabs.isEmpty()) return
    val index = selectedIndex.coerceIn(0, tabs.lastIndex)
    // ChipTabRow alpha2 不暴露单项尺寸；只有调用者要求其原生尺寸时才走官方 chip，
    // 其它尺寸必须保留 fallback 的 min/max/height 契约。
    val useNativeChipRow = PermissionState.supportsCouiApi34Ui() &&
        height == CouiNativeTabHeight &&
        minWidth == CouiNativeTabMinWidth &&
        maxWidth == CouiNativeTabMaxWidth
    if (useNativeChipRow) {
        CouiNativeChipTabRow(
            tabs = tabs,
            selectedIndex = index,
            onSelect = onSelect,
            modifier = modifier,
            itemSpacing = itemSpacing,
            contentPadding = contentPadding,
            colors = colors,
        )
    } else {
        CouiFallbackTabRow(
            tabs = tabs,
            selectedIndex = index,
            onSelect = onSelect,
            modifier = modifier,
            minWidth = minWidth,
            maxWidth = maxWidth,
            height = height,
            itemSpacing = itemSpacing,
            contentPadding = contentPadding,
            colors = colors,
        )
    }
}

@RequiresApi(34)
@Composable
private fun CouiNativeChipTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
    itemSpacing: Dp,
    contentPadding: PaddingValues,
    colors: SkinTabRowColors,
) {
    val items = remember(tabs) {
        tabs.mapIndexed { index, label ->
            CouiChipTabItem(key = index, label = label)
        }
    }
    ChipTabRow(
        modifier = modifier
            .height(CouiNativeTabHeight)
            .background(colors.backgroundColor)
            .padding(contentPadding),
        items = items,
        selectedKey = selectedIndex,
        onSelectedKeyChange = { key ->
            (key as? Int)?.let(onSelect)
        },
        itemSpacing = itemSpacing,
        contentColor = colors.contentColor,
        selectedColor = colors.selectedBackgroundColor,
        selectedContentColor = colors.selectedContentColor,
    )
}

@Composable
private fun CouiFallbackTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
    minWidth: Dp,
    maxWidth: Dp,
    height: Dp,
    itemSpacing: Dp,
    contentPadding: PaddingValues,
    colors: SkinTabRowColors,
) {
    val listState = rememberLazyListState()
    val scrollIndex = selectedTabScrollIndex(selectedIndex, tabs.size)
    LaunchedEffect(tabs, scrollIndex) {
        scrollIndex?.let { listState.animateScrollToItem(it) }
    }
    LazyRow(
        modifier = modifier
            .background(colors.backgroundColor)
            .height(height)
            .selectableGroup(),
        state = listState,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(itemSpacing),
    ) {
        itemsIndexed(tabs, key = { index, _ -> index }) { index, label ->
            val selected = index == selectedIndex
            val source = remember(index) { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = minWidth)
                    .widthIn(max = maxWidth)
                    .fillMaxHeight()
                    .clip(CouiCapsuleShape)
                    .background(if (selected) colors.selectedBackgroundColor else colors.backgroundColor)
                    .selectable(
                        selected = selected,
                        interactionSource = source,
                        indication = null,
                        role = Role.Tab,
                        onClick = { onSelect(index) },
                    )
                    .semantics { role = Role.Tab }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = label,
                    style = com.itos.coui.theme.LocalCouiTextStyle.current.copy(
                        color = if (selected) colors.selectedContentColor else colors.contentColor,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}
