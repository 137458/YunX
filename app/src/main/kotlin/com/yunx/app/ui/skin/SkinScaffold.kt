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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import com.itos.coui.layout.Scaffold as CouiScaffold
import com.itos.coui.theme.CouiTheme
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 页面级容器门面。业务页面只依赖这一处，COUI 不再套 Miuix Scaffold。
 * Snackbar 在 COUI 分支作为内容兄弟放置，避免把 Miuix 的 Popup 宿主带入 COUI。
 */
@Composable
internal fun SkinScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    containerColor: Color? = null,
    contentWindowInsets: WindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
    snackbarHost: @Composable () -> Unit = {},
    scrollBehavior: SkinChromeScrollBehavior? = null,
    floatingActionButton: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        val density = LocalDensity.current
        val couiBehavior = scrollBehavior?.coui
        CouiScaffold(
            modifier = modifier,
            topBar = topBar,
            bottomBar = bottomBar,
            containerColor = containerColor ?: CouiTheme.colorScheme.background,
            windowInsets = contentWindowInsets,
            floatingActionButton = floatingActionButton,
        ) { padding ->
            val contentPadding = if (couiBehavior == null) {
                padding
            } else {
                remember(couiBehavior.state, padding, density) {
                    couiBehavior.state.contentPadding(padding, density)
                }
            }
            Box(Modifier.fillMaxSize()) {
                content(contentPadding)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = padding.calculateBottomPadding()),
                ) {
                    snackbarHost()
                }
            }
        }
    } else {
        val fab = floatingActionButton
        MiuixScaffold(
            modifier = modifier,
            topBar = topBar,
            bottomBar = bottomBar,
            containerColor = containerColor ?: MiuixTheme.colorScheme.surface,
            contentWindowInsets = contentWindowInsets,
            snackbarHost = snackbarHost,
            floatingActionButton = { if (fab != null) Box(content = fab) },
            content = content,
        )
    }
}
