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

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.effect.couiNavigationFeedback
import com.itos.coui.icon.Icon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.layout.Scaffold
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.LocalCouiTextStyle
import com.itos.coui.topappbar.CouiTopAppBarDefaults
import com.itos.coui.topappbar.CouiTopAppBarScrollBehavior
import com.itos.coui.topappbar.LargeTopAppBar
import com.itos.coui.topappbar.TopAppBar
import com.itos.coui.topappbar.TopAppBarButton
import com.yunx.app.R
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.ui.navigation.MainTab
import com.yunx.app.util.AppStrings
import com.yunx.app.util.PermissionState

internal val CouiMainRailWidth = 96.dp

@Composable
internal fun rememberCouiMainScrollBehavior(): CouiTopAppBarScrollBehavior =
    CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior({ true })

/** 原生 COUI Scaffold 负责采样和折叠标题避让，业务内容仍只有一份。 */
@Composable
internal fun CouiMainScaffold(
    modifier: Modifier,
    scrollBehavior: CouiTopAppBarScrollBehavior,
    useLargeTitle: Boolean,
    topBar: @Composable () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    Scaffold(
        // 子页的真实滚动容器负责消费同一连接；根壳只提供标题和动态避让，避免重复 settle。
        modifier = modifier,
        containerColor = CouiTheme.colorScheme.background,
        topBar = topBar,
    ) { padding ->
        val contentPadding = if (useLargeTitle) {
            remember(scrollBehavior.state, padding, density) {
                scrollBehavior.state.contentPadding(padding, density)
            }
        } else {
            padding
        }
        content(contentPadding)
    }
}

@Composable
internal fun CouiMainTopBar(
    currentTab: MainTab,
    isWideScreen: Boolean,
    scrollBehavior: CouiTopAppBarScrollBehavior,
    title: String,
    unreadAnnouncementCount: Int,
    showDriveSort: Boolean,
    onAnnouncement: () -> Unit,
    onHistory: () -> Unit,
    onBookmarks: () -> Unit,
    onDriveSort: () -> Unit,
) {
    val actions: @Composable () -> Unit = {
        CouiChromeActions(
            currentTab = currentTab,
            unreadAnnouncementCount = unreadAnnouncementCount,
            showDriveSort = showDriveSort,
            onAnnouncement = onAnnouncement,
            onHistory = onHistory,
            onBookmarks = onBookmarks,
            onDriveSort = onDriveSort,
        )
    }
    if (isWideScreen) {
        TopAppBar(
            title = { BasicText(text = title, style = LocalCouiTextStyle.current) },
            actions = { actions() },
        )
    } else {
        LargeTopAppBar(
            title = { BasicText(text = title, style = LocalCouiTextStyle.current) },
            actions = { actions() },
            scrollBehavior = scrollBehavior,
        )
    }
}

@Composable
private fun CouiChromeActions(
    currentTab: MainTab,
    unreadAnnouncementCount: Int,
    showDriveSort: Boolean,
    onAnnouncement: () -> Unit,
    onHistory: () -> Unit,
    onBookmarks: () -> Unit,
    onDriveSort: () -> Unit,
) {
    val announcementLabel = if (unreadAnnouncementCount > 0) {
        AppStrings.get(R.string.vm_main_announcements_unread, unreadAnnouncementCount)
    } else {
        AppStrings.get(R.string.vm_announcements_title)
    }
    Box {
        CouiChromeActionButton(onClick = onAnnouncement, label = announcementLabel) {
            Icon(
                imageVector = CouiIcons.Filled.Bell,
                contentDescription = null,
                tint = CouiTheme.contentColor,
                modifier = Modifier.size(24.dp),
            )
        }
        if (unreadAnnouncementCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .clip(CircleShape)
                    .background(CouiTheme.colorScheme.accent)
                    .defaultMinSize(minWidth = 16.dp, minHeight = 16.dp)
                    .padding(horizontal = 3.dp)
                    .clearAndSetSemantics { },
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = if (unreadAnnouncementCount > 99) "99+" else unreadAnnouncementCount.toString(),
                    style = LocalCouiTextStyle.current.copy(
                        color = CouiTheme.colorScheme.onAccent,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
    if (currentTab == MainTab.Resolve) {
        val historyLabel = AppStrings.get(R.string.rs_history_title)
        CouiChromeActionButton(onClick = onHistory, label = historyLabel) {
            BasicText(
                text = historyLabel,
                style = LocalCouiTextStyle.current.copy(color = CouiTheme.contentColor),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val bookmarkLabel = AppStrings.get(R.string.rs_bookmark)
        CouiChromeActionButton(onClick = onBookmarks, label = bookmarkLabel) {
            Icon(
                imageVector = CouiIcons.Outlined.Favorite,
                contentDescription = null,
                tint = CouiTheme.contentColor,
                modifier = Modifier.size(24.dp),
            )
        }
    }
    if (currentTab == MainTab.Drive && showDriveSort) {
        CouiChromeActionButton(onClick = onDriveSort, label = AppStrings.get(R.string.vm_main_sort)) {
            Icon(
                imageVector = CouiIcons.Filled.ListFilter,
                contentDescription = null,
                tint = CouiTheme.contentColor,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

/** API 31-33 保留同等热区和 COUI 按压反馈，不实例化 API 34 材质渲染器。 */
@Composable
private fun CouiChromeActionButton(
    onClick: () -> Unit,
    label: String,
    content: @Composable () -> Unit,
) {
    val semanticsModifier = Modifier.semantics(mergeDescendants = true) { contentDescription = label }
    if (PermissionState.supportsCouiApi34Ui()) {
        TopAppBarButton(modifier = semanticsModifier, onClick = onClick) { content() }
    } else {
        val source = remember { MutableInteractionSource() }
        Box(
            modifier = semanticsModifier
                .height(44.dp)
                .widthIn(min = 44.dp, max = 96.dp)
                .clip(CouiCapsuleShape)
                .couiButtonFeedback(CouiTheme.isDark, source, enabled = true)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

/** alpha2 未提供原生 rail；宽屏使用 COUI 图标和反馈，不借用 Miuix Glass。 */
@Composable
internal fun CouiNavigationRail(
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = CouiTheme.colorScheme
    val haptics = rememberHaptics()
    Box(
        modifier = modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical))
            .width(CouiMainRailWidth)
            .background(scheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 16.dp)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val source = remember { MutableInteractionSource() }
                val tint = if (selected) scheme.controlAccent else scheme.onSurfaceVariant
                Column(
                    modifier = Modifier
                        .width(72.dp)
                        .height(64.dp)
                        .clip(CouiCapsuleShape)
                        .background(if (selected) scheme.controlAccent.copy(alpha = 0.12f) else scheme.background)
                        .couiNavigationFeedback(CouiTheme.isDark, source)
                        .selectable(
                            selected = selected,
                            interactionSource = source,
                            indication = null,
                            role = Role.Tab,
                            onClick = {
                                haptics.tick()
                                onTabSelected(tab)
                            },
                        )
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = tab.couiMainIcon(selected),
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.height(2.dp))
                    BasicText(
                        text = AppStrings.get(tab.titleRes),
                        style = LocalCouiTextStyle.current.copy(
                            color = tint,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun MainTab.couiMainIcon(selected: Boolean) = when (this) {
    MainTab.Resolve -> if (selected) CouiIcons.Filled.CloudLink else CouiIcons.Outlined.CloudLink
    MainTab.Drive -> if (selected) CouiIcons.Filled.CloudData else CouiIcons.Outlined.CloudData
    MainTab.Download -> CouiIcons.Filled.Transfer
    MainTab.Settings -> if (selected) CouiIcons.Filled.Setting else CouiIcons.Outlined.Setting
}
