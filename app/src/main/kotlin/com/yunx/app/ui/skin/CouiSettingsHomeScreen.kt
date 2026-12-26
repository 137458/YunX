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

import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.itos.coui.scroll.couiVerticalScroll
import com.yunx.app.ui.screens.SettingsScreenContent

/** COUI 设置主页 adapter；只负责 COUI 的滚动容器，业务状态仍由共享页面实现维护。 */
@Composable
internal fun CouiSettingsHomeScreen(
    actions: SettingsHomeActions,
    modifier: Modifier = Modifier,
) {
    SettingsScreenContent(
        onThemeClick = actions.onThemeClick,
        onAboutClick = actions.onAboutClick,
        onSupportClick = actions.onSupportClick,
        linkOpenRowModifier = actions.linkOpenRowModifier,
        multiAccountRowModifier = actions.multiAccountRowModifier,
        onLinkOpenClick = actions.onLinkOpenClick,
        onMultiAccountDownloadClick = actions.onMultiAccountDownloadClick,
        onLanguageClick = actions.onLanguageClick,
        backupManager = actions.backupManager,
        onCheckUpdate = actions.onCheckUpdate,
        onPreviewUpdateDialog = actions.onPreviewUpdateDialog,
        modifier = modifier.couiVerticalScroll(rememberScrollState()),
    )
}
