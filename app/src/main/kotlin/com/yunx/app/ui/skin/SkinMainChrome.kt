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

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import com.itos.coui.topappbar.CouiTopAppBarScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.ScrollBehavior

/** COUI 顶栏在根层统一消费滚动，子页保留原接口但不再驱动不可见的 Miuix 顶栏。 */
@Composable
internal fun rememberMainContentScrollBehavior(miuixBehavior: ScrollBehavior): ScrollBehavior {
    val skin = LocalUiSkin.current
    return remember(skin, miuixBehavior) {
        if (skin == UiSkin.MIUIX) {
            miuixBehavior
        } else {
            object : ScrollBehavior by miuixBehavior {
                override val nestedScrollConnection = object : NestedScrollConnection { }
            }
        }
    }
}

/** 仅分派窗口壳；四个 Tab、导航回调和全局弹层均由 MainScreen 共享。 */
@Composable
internal fun SkinMainScaffold(
    modifier: Modifier,
    couiScrollBehavior: CouiTopAppBarScrollBehavior?,
    useLargeTitle: Boolean,
    topBar: @Composable () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiMainScaffold(
            modifier = modifier,
            scrollBehavior = requireNotNull(couiScrollBehavior),
            useLargeTitle = useLargeTitle,
            topBar = topBar,
            content = content,
        )
    } else {
        Scaffold(modifier = modifier, topBar = topBar, content = content)
    }
}
