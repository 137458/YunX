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

package com.yunx.app.ui.skin

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.effect.CouiFloatingRenderer
import com.itos.coui.effect.couiNavigationFeedback
import com.itos.coui.icon.Icon
import com.itos.coui.menu.ProvideCouiMenuBackdrop
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.navigation.CouiNavigationItem
import com.itos.coui.navigation.NavigationBar
import com.itos.coui.shape.CouiCapsuleShape
import com.itos.coui.icons.CouiIcons
import com.itos.coui.theme.CouiTheme
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.ui.components.liquid.BottomBarStyle
import com.yunx.app.ui.navigation.MainTab
import com.yunx.app.util.PermissionState

/** 根级 COUI 采样源；只有 [CouiSkinPages.provideRootBackdrop] 组合时才有值。 */
private val LocalCouiRootBackdrop = staticCompositionLocalOf<CouiBackdrop?> { null }

/** COUI 皮肤的窄接缝实现。 */
internal object CouiSkinPages : SkinPages {

    @Composable
    override fun settingsHome(
        actions: SettingsHomeActions,
        modifier: Modifier,
    ) {
        CouiSettingsHomeScreen(actions = actions, modifier = modifier)
    }

    @Composable
    override fun about(
        onBack: () -> Unit,
        onPreviewOnboarding: () -> Unit,
        modifier: Modifier,
    ) {
        com.yunx.app.ui.screens.AboutScreen(
            onBack = onBack,
            onPreviewOnboarding = onPreviewOnboarding,
            modifier = modifier,
        )
    }

    @Composable
    override fun support(
        onBack: () -> Unit,
        modifier: Modifier,
    ) {
        com.yunx.app.ui.screens.SupportScreen(onBack = onBack, modifier = modifier)
    }

    @Composable
    override fun theme(
        onBack: () -> Unit,
        modifier: Modifier,
    ) {
        com.yunx.app.ui.screens.ThemeScreen(onBack = onBack, modifier = modifier)
    }

    @Composable
    override fun language(
        onBack: () -> Unit,
        modifier: Modifier,
    ) {
        com.yunx.app.ui.screens.LanguageScreen(onBack = onBack, modifier = modifier)
    }

    @Composable
    override fun linkOpen(
        onBack: () -> Unit,
        modifier: Modifier,
    ) {
        com.yunx.app.ui.screens.LinkOpenScreen(onBack = onBack, modifier = modifier)
    }

    @Composable
    override fun multiAccountDownload(
        onBack: () -> Unit,
        modifier: Modifier,
    ) {
        com.yunx.app.ui.screens.MultiAccountDownloadScreen(onBack = onBack, modifier = modifier)
    }

    @Composable
    override fun provideRootBackdrop(content: @Composable () -> Unit) {
        // COUI 菜单会从该窗口源采样被覆盖的完整页面；根层只登记一次，避免每个页面重复录制。
        ProvideCouiMenuBackdrop { windowSource ->
            val backdrop = rememberCouiWindowBackdrop()
            CompositionLocalProvider(LocalCouiRootBackdrop provides backdrop) {
                Box(modifier = Modifier.fillMaxSize().then(windowSource)) {
                    content()
                }
            }
        }
    }

    @Composable
    @Suppress("UNUSED_PARAMETER")
    override fun bottomBar(
        currentTab: MainTab,
        onTabSelected: (MainTab) -> Unit,
        modifier: Modifier,
        style: BottomBarStyle,
    ) {
        val tabs = remember { MainTab.entries.toList() }
        val selectedIndex = tabs.indexOf(currentTab).coerceIn(0, tabs.lastIndex)
        val couiBackdrop = LocalCouiRootBackdrop.current
        val items = tabs.map { tab ->
            val (icon, selectedIcon) = tab.couiNavigationIcons()
            CouiNavigationItem(
                title = stringResource(tab.titleRes),
                icon = icon,
                selectedIcon = selectedIcon,
            )
        }

        if (style.isFloating && PermissionState.supportsCouiApi34Ui()) {
            // 官方 NavigationBar 绘制左右附件与中间胶囊共三层，不能传单层 standalone renderer。
            val renderer = remember { runCatching { CouiFloatingRenderer() }.getOrNull() }
            if (renderer != null && couiBackdrop != null) {
                NavigationBar(
                    modifier = modifier.fillMaxWidth(),
                    backdrop = couiBackdrop,
                    renderer = renderer,
                    items = items,
                    selectedIndex = selectedIndex,
                    dark = CouiTheme.isDark,
                    lightColor = Color.White,
                    onSelection = { index -> tabs.getOrNull(index)?.let(onTabSelected) },
                )
                return
            }
        }

        CouiDockedBottomBar(
            tabs = tabs,
            selectedIndex = selectedIndex,
            onTabSelected = onTabSelected,
            modifier = modifier,
        )
    }
}

@Composable
private fun MainTab.couiNavigationIcons(): Pair<androidx.compose.ui.graphics.vector.ImageVector, androidx.compose.ui.graphics.vector.ImageVector> =
    when (this) {
        MainTab.Resolve -> CouiIcons.Outlined.CloudLink to CouiIcons.Filled.CloudLink
        MainTab.Drive -> CouiIcons.Outlined.CloudData to CouiIcons.Filled.CloudData
        MainTab.Download -> CouiIcons.Filled.Transfer to CouiIcons.Filled.Transfer
        MainTab.Settings -> CouiIcons.Outlined.Setting to CouiIcons.Filled.Setting
    }

/** API 34 以下或官方浮动材质不可用时的 COUI 贴底降级栏。 */
@Composable
private fun CouiDockedBottomBar(
    tabs: List<MainTab>,
    selectedIndex: Int,
    onTabSelected: (MainTab) -> Unit,
    modifier: Modifier,
) {
    val haptics = rememberHaptics()
    val scheme = CouiTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(scheme.surface)
            .windowInsetsPadding(
                WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(scheme.outlineVariant),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 4.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                val source = remember { MutableInteractionSource() }
                val tint = if (selected) scheme.accent else scheme.onSurfaceVariant
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CouiCapsuleShape)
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
                        imageVector = tab.couiNavigationIcons().let { if (selected) it.second else it.first },
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.height(2.dp))
                    BasicText(
                        text = stringResource(tab.titleRes),
                        style = TextStyle(
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = tint,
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
