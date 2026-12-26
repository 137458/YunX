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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState as rememberMaterialPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button as CouiButton
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.theme.CouiTheme
import top.yukonga.miuix.kmp.basic.BreadcrumbBar as MiuixBreadcrumbBar
import top.yukonga.miuix.kmp.basic.BreadcrumbItem
import top.yukonga.miuix.kmp.basic.PullToRefresh as MiuixPullToRefresh
import top.yukonga.miuix.kmp.basic.PullToRefreshState
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState as rememberMiuixPullToRefreshState

/** Miuix 的面包屑数据模型本身不负责绘制，作为两套皮肤共用的路径值对象。 */
typealias SkinBreadcrumbItem = BreadcrumbItem

/**
 * 面包屑视觉接缝。
 *
 * COUI alpha2 没有等价的独立 BreadcrumbBar；COUI 皮肤在这里使用 COUI 原生文本与
 * 按钮实现（见 [CouiBreadcrumbBar]），而不是把 Miuix 的整条组件带入 COUI 页面。
 */
@Composable
fun BreadcrumbBar(
    items: List<BreadcrumbItem>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiBreadcrumbBar(items = items, onItemClick = onItemClick, modifier = modifier)
    } else {
        MiuixBreadcrumbBar(items = items, onItemClick = onItemClick, modifier = modifier)
    }
}

@Composable
private fun CouiBreadcrumbBar(
    items: List<BreadcrumbItem>,
    onItemClick: (Int) -> Unit,
    modifier: Modifier,
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(items, scrollState.maxValue) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items.forEachIndexed { index, item ->
            if (index > 0) {
                CouiText(
                    text = "/",
                    kind = CouiTextKind.GroupFooter,
                    color = CouiTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(horizontal = 2.dp, vertical = 8.dp)
                        .clearAndSetSemantics {},
                )
            }
            CouiButton(
                onClick = { onItemClick(index) },
                style = CouiButtonStyle.Transparent,
                colors = CouiButtonDefaults.transparentColors(),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
            ) {
                CouiText(
                    text = item.text.orEmpty(),
                    kind = CouiTextKind.GroupFooter,
                    color = if (index == items.lastIndex) {
                        CouiTheme.colorScheme.onSurface
                    } else {
                        CouiTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                )
            }
        }
    }
}

/** 保留既有列表的状态入口；COUI 分支在内部管理非视觉刷新手势状态。 */
@Composable
fun rememberPullToRefreshState(): PullToRefreshState = rememberMiuixPullToRefreshState()

@Composable
internal fun PullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    pullToRefreshState: PullToRefreshState = rememberPullToRefreshState(),
    contentPadding: PaddingValues = PaddingValues(),
    topAppBarScrollBehavior: SkinChromeScrollBehavior? = null,
    content: @Composable () -> Unit,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiPullToRefresh(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = modifier,
            contentPadding = contentPadding,
            content = content,
        )
    } else {
        MiuixPullToRefresh(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = modifier,
            pullToRefreshState = pullToRefreshState,
            contentPadding = contentPadding,
            topAppBarScrollBehavior = topAppBarScrollBehavior?.miuix,
            content = content,
        )
    }
}

/** COUI alpha2 无独立刷新控件，仅复用 Material3 的非视觉嵌套滚动手势。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CouiPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier,
    contentPadding: PaddingValues,
    content: @Composable () -> Unit,
) {
    val state = rememberMaterialPullToRefreshState()
    val pullProgress = state.distanceFraction.coerceIn(0f, 1f)
    val indicatorAlpha = animateFloatAsState(
        targetValue = if (isRefreshing) 1f else pullProgress,
        label = "couiRefreshIndicator",
    ).value
    Box(
        modifier = modifier.pullToRefresh(
            isRefreshing = isRefreshing,
            state = state,
            onRefresh = onRefresh,
        ),
    ) {
        content()
        if (indicatorAlpha > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = contentPadding.calculateTopPadding() + 8.dp)
                    .size(40.dp)
                    .alpha(indicatorAlpha)
                    .background(CouiTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                SkinLoading.CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    progress = if (isRefreshing) null else pullProgress,
                    strokeWidth = 2.dp,
                )
            }
        }
    }
}
