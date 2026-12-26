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

package com.yunx.app.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.icon.Icon as CouiIcon
import com.yunx.app.ui.skin.LocalUiSkin
import com.yunx.app.ui.skin.UiSkin
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.symbol.Symbol
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 按字重缓存静态 `ImageVector`（供只接收 `ImageVector` 的槽位复用 `miuix-icons-symbol`）。 */
@Composable
fun rememberSymbolVector(
    symbol: VariableSymbol,
    weight: Float = SymbolWeights.Regular,
): ImageVector = if (LocalUiSkin.current == UiSkin.COUI) {
    couiVectorForSymbol(symbol)
} else {
    remember(symbol, weight) { symbol.toImageVector(weight = weight) }
}

/**
 * 统一的 Miuix `miuix-icons-symbol` 返回图标（可变字重，HyperOS 原生视觉）。
 */
@Composable
fun SymbolBackIcon(
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    weight: Float = SymbolWeights.Medium,
    tint: Color = MiuixTheme.colorScheme.onBackground,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiIcon(
            imageVector = com.itos.coui.icons.CouiIcons.Outlined.Back,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier.size(size),
        )
    } else {
        Symbol(
            symbol = MiuixIcons.Symbol.Back,
            contentDescription = contentDescription,
            weight = weight,
            tint = tint,
            modifier = modifier.size(size),
        )
    }
}
