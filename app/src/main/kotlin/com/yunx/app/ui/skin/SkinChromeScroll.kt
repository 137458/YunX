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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import com.itos.coui.topappbar.CouiTopAppBarDefaults
import com.itos.coui.topappbar.CouiTopAppBarScrollBehavior
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.ScrollBehavior

/**
 * 两套皮肤共用的滚动句柄。
 *
 * 页面只保存这一份句柄，具体的折叠状态由当前皮肤持有；这样切换皮肤时不会让页面
 * 继续引用上一套顶栏的 NestedScrollConnection。
 */
@Stable
internal class SkinChromeScrollBehavior internal constructor(
    internal val miuix: ScrollBehavior?,
    internal val coui: CouiTopAppBarScrollBehavior?,
) {
    internal val nestedScrollConnection: NestedScrollConnection
        get() = coui?.nestedScrollConnection ?: miuix?.nestedScrollConnection
        ?: EmptyNestedScrollConnection
}

private object EmptyNestedScrollConnection : NestedScrollConnection

/** 生成与当前皮肤匹配的顶栏滚动状态。 */
@Composable
internal fun rememberSkinChromeScrollBehavior(
    canScroll: () -> Boolean = { true },
): SkinChromeScrollBehavior {
    return if (LocalUiSkin.current == UiSkin.COUI) {
        val coui = CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior(canScroll)
        remember(coui) { SkinChromeScrollBehavior(miuix = null, coui = coui) }
    } else {
        val miuix = MiuixScrollBehavior(canScroll = canScroll)
        remember(miuix) { SkinChromeScrollBehavior(miuix = miuix, coui = null) }
    }
}
