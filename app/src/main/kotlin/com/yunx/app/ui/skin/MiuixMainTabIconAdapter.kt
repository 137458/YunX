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
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import com.yunx.app.ui.navigation.MainTabIcon
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.Profile
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.toImageVector

/** 将导航图标语义适配为 Miuix 符号及静态矢量图。 */
internal object MiuixMainTabIconAdapter {

    fun symbolFor(icon: MainTabIcon): VariableSymbol = when (icon) {
        MainTabIcon.Link -> MiuixIcons.Symbol.Link
        MainTabIcon.Profile -> MiuixIcons.Symbol.Profile
        MainTabIcon.Download -> MiuixIcons.Symbol.Download
        MainTabIcon.Settings -> MiuixIcons.Symbol.Settings
    }

    @Composable
    fun imageVectorFor(icon: MainTabIcon, selected: Boolean): ImageVector {
        val weight = if (selected) SymbolWeights.Demibold else SymbolWeights.Regular
        return remember(icon, weight) { symbolFor(icon).toImageVector(weight = weight) }
    }
}
