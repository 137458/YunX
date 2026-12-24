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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.symbol.Symbol
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 图标槽固定尺寸：各页面空态不再按 28 / 40 / 48 自由取值 */
private val EmptyStateIconSize = 48.dp

/**
 * 统一空状态：图标 + 标题 + 可选说明 + 可选操作。
 *
 * 下载 / 收藏 / 公告 / 预览四处空态只传内容，尺寸、字重、颜色与留白都在这里固定，
 * 不再各写一套。需要占满页面时给 [modifier] 传 `fillMaxSize`，内容会垂直居中。
 */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    hint: String? = null,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    EmptyStateLayout(
        iconContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(EmptyStateIconSize),
                tint = MiuixTheme.colorScheme.onSurfaceSecondary
            )
        },
        title = title,
        hint = hint,
        modifier = modifier,
        action = action,
    )
}

/** 支持直接传入 Miuix `VariableSymbol` 的空状态重载，避免调用方先转静态 `ImageVector`。 */
@Composable
fun EmptyState(
    symbol: VariableSymbol,
    title: String,
    hint: String? = null,
    modifier: Modifier = Modifier,
    weight: Float = SymbolWeights.Regular,
    action: (@Composable () -> Unit)? = null,
) {
    EmptyStateLayout(
        iconContent = {
            Symbol(
                symbol = symbol,
                contentDescription = null,
                weight = weight,
                modifier = Modifier.size(EmptyStateIconSize),
                tint = MiuixTheme.colorScheme.onSurfaceSecondary
            )
        },
        title = title,
        hint = hint,
        modifier = modifier,
        action = action,
    )
}

@Composable
private fun EmptyStateLayout(
    iconContent: @Composable () -> Unit,
    title: String,
    hint: String?,
    modifier: Modifier,
    action: (@Composable () -> Unit)?,
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        iconContent()
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MiuixTheme.textStyles.body1,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurface
        )
        if (hint != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = hint,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                textAlign = TextAlign.Center
            )
        }
        if (action != null) {
            Spacer(modifier = Modifier.height(16.dp))
            action()
        }
    }
}
