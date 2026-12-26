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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import com.yunx.app.data.backup.AuthBackupManager
import com.yunx.app.ui.components.liquid.BottomBarStyle
import com.yunx.app.ui.navigation.MainTab

/** 设置主页跨皮肤共享的业务动作；页面视觉由各皮肤 adapter 决定。 */
internal data class SettingsHomeActions(
    val onThemeClick: () -> Unit,
    val onAboutClick: () -> Unit,
    val onSupportClick: () -> Unit,
    val linkOpenRowModifier: Modifier = Modifier,
    val multiAccountRowModifier: Modifier = Modifier,
    val onLinkOpenClick: () -> Unit,
    val onMultiAccountDownloadClick: () -> Unit,
    val onLanguageClick: () -> Unit,
    val backupManager: AuthBackupManager,
    val onCheckUpdate: () -> Unit,
    val onPreviewUpdateDialog: () -> Unit,
)

/**
 * 两套系统皮肤之间的唯一页面接缝。
 *
 * COUI 皮肤通过这里委托 COUI 页面；MIUIX 路由在导航宿主中回退到独立的 Miuix adapter。
 * 页面只传业务回调，不传皮肤对象，避免业务页到处判断当前皮肤。
 */
internal interface SkinPages {

    /** 渲染设置主页；业务动作由 [SettingsHomeActions] 共享，控件由皮肤 adapter 实现。 */
    @Composable
    fun settingsHome(
        actions: SettingsHomeActions,
        modifier: Modifier = Modifier,
    )

    /** 关于页。业务回调由导航宿主传入，页面原语由皮肤实现。 */
    @Composable
    fun about(
        onBack: () -> Unit,
        onPreviewOnboarding: () -> Unit,
        modifier: Modifier = Modifier,
    )

    /** 支持开发页。 */
    @Composable
    fun support(
        onBack: () -> Unit,
        modifier: Modifier = Modifier,
    )

    /** 主题与外观页。 */
    @Composable
    fun theme(
        onBack: () -> Unit,
        modifier: Modifier = Modifier,
    )

    /** 界面语言页。 */
    @Composable
    fun language(
        onBack: () -> Unit,
        modifier: Modifier = Modifier,
    )

    /** 链接唤起页。 */
    @Composable
    fun linkOpen(
        onBack: () -> Unit,
        modifier: Modifier = Modifier,
    )

    /** 多账号下载页。 */
    @Composable
    fun multiAccountDownload(
        onBack: () -> Unit,
        modifier: Modifier = Modifier,
    )

    /**
     * 为根导航内容提供 COUI 菜单/弹层的窗口级采样层。
     * MIUIX 皮肤不提供 [SkinPages]，调用方自然走原有内容。
     */
    @Composable
    fun provideRootBackdrop(content: @Composable () -> Unit)

    /**
     * 渲染当前皮肤的主底栏。
     * [style] 只表达用户选择的浮动/贴底形态，具体实现由皮肤决定。
     */
    @Composable
    fun bottomBar(
        currentTab: MainTab,
        onTabSelected: (MainTab) -> Unit,
        modifier: Modifier = Modifier,
        style: BottomBarStyle = BottomBarStyle.Default,
    )
}

/** COUI 皮肤关闭时为空，调用方以 null 回退到 MIUIX 实现。 */
internal val LocalSkinPages = staticCompositionLocalOf<SkinPages?> { null }
