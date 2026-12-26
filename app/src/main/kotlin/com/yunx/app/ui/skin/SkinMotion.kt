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
 */

package com.yunx.app.ui.skin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import top.yukonga.miuix.kmp.utils.overScrollVertical as miuixOverScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic as miuixScrollEndHaptic

/**
 * 为两套皮肤提供统一的纵向越界修饰符入口。
 *
 * Miuix 使用其原生边界回弹；COUI 的边界回弹必须由
 * `couiVerticalScroll` 与独占的 `CouiOverscrollEffect` 装配，不能在这里
 * 把 Miuix 节点叠加到 COUI 滚动容器上，因此 COUI 保留当前 Modifier。
 */
@Composable
internal fun Modifier.overScrollVertical(): Modifier =
    if (LocalUiSkin.current == UiSkin.MIUIX) {
        this.miuixOverScrollVertical()
    } else {
        this
    }

/** 为两套皮肤提供统一的滚动边界触感入口。 */
@Composable
internal fun Modifier.scrollEndHaptic(): Modifier =
    if (LocalUiSkin.current == UiSkin.MIUIX) {
        this.miuixScrollEndHaptic()
    } else {
        this
    }
