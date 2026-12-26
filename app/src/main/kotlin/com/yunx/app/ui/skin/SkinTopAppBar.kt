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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.LocalCouiTextStyle
import com.itos.coui.topappbar.CouiTopAppBarDefaults
import com.itos.coui.topappbar.LargeTopAppBar
import com.itos.coui.topappbar.TopAppBar
import top.yukonga.miuix.kmp.basic.TopAppBar as MiuixTopAppBar
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 普通顶栏的双皮肤入口。 */
@Composable
internal fun SkinTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    expandable: Boolean = true,
    color: Color? = null,
    largeTitle: String = title,
    subtitle: String = "",
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: SkinChromeScrollBehavior? = null,
    defaultWindowInsetsPadding: Boolean = true,
    titlePadding: Dp? = null,
    navigationIconPadding: Dp? = null,
    actionIconPadding: Dp? = null,
    bottomContent: @Composable () -> Unit = {},
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        val colors = if (color == null) {
            CouiTopAppBarDefaults.colors()
        } else {
            CouiTopAppBarDefaults.colors(backgroundColor = color)
        }
        val insets = if (defaultWindowInsetsPadding) CouiTopAppBarDefaults.windowInsets else WindowInsets(0, 0, 0, 0)
        val displayedTitle = if (expandable && (scrollBehavior?.coui?.state?.collapsedFraction ?: 0f) < 1f) {
            largeTitle
        } else {
            title
        }
        val titleContent: @Composable () -> Unit = {
            BasicText(
                text = displayedTitle,
                style = LocalCouiTextStyle.current,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Column(modifier = modifier) {
            if (expandable) {
                LargeTopAppBar(
                    title = titleContent,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    scrollBehavior = scrollBehavior?.coui,
                    colors = colors,
                    windowInsets = insets,
                )
            } else {
                TopAppBar(
                    title = titleContent,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    colors = colors,
                    windowInsets = insets,
                )
            }
            if (subtitle.isNotBlank()) {
                BasicText(
                    text = subtitle,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                    style = CouiTheme.typography.body.copy(color = CouiTheme.colorScheme.onSurfaceVariant),
                )
            }
            bottomContent()
        }
    } else {
        MiuixTopAppBar(
            title = title,
            modifier = modifier,
            expandable = expandable,
            color = color ?: MiuixTheme.colorScheme.surface,
            largeTitle = largeTitle,
            subtitle = subtitle,
            navigationIcon = navigationIcon,
            actions = actions,
            scrollBehavior = scrollBehavior?.miuix,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            titlePadding = titlePadding ?: top.yukonga.miuix.kmp.basic.TopAppBarDefaults.TitlePadding,
            navigationIconPadding = navigationIconPadding
                ?: top.yukonga.miuix.kmp.basic.TopAppBarDefaults.NavigationIconPadding,
            actionIconPadding = actionIconPadding
                ?: top.yukonga.miuix.kmp.basic.TopAppBarDefaults.ActionIconPadding,
            bottomContent = bottomContent,
        )
    }
}

/** Glass 顶栏的双皮肤入口；COUI 使用原生顶栏而不是引入 Miuix Glass。 */
@Composable
internal fun SkinGlassTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    expandable: Boolean = true,
    progressiveBlur: Boolean = false,
    backdrop: Backdrop? = null,
    largeTitle: String = title,
    subtitle: String = "",
    scrollBehavior: SkinChromeScrollBehavior? = null,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: @Composable () -> Unit = {},
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        SkinTopAppBar(
            title = title,
            modifier = modifier.then(contentModifier),
            expandable = expandable,
            largeTitle = largeTitle,
            subtitle = subtitle,
            navigationIcon = navigationIcon,
            actions = actions,
            scrollBehavior = scrollBehavior,
            bottomContent = bottomContent,
        )
    } else {
        GlassTopAppBar(
            title = title,
            modifier = modifier,
            contentModifier = contentModifier,
            expandable = expandable,
            progressiveBlur = progressiveBlur,
            backdrop = backdrop,
            largeTitle = largeTitle,
            subtitle = subtitle,
            scrollBehavior = scrollBehavior?.miuix,
            navigationIcon = navigationIcon,
            actions = actions,
            bottomContent = bottomContent,
        )
    }
}
