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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yunx.app.R
import com.yunx.app.util.AppStrings
import top.yukonga.miuix.kmp.squircle.squircleBackground
import com.yunx.app.ui.skin.LocalUiSkin
import com.yunx.app.ui.skin.SkinTheme as MiuixTheme
import com.yunx.app.ui.skin.Text
import com.yunx.app.ui.skin.UiSkin

/**
 * 功能标识小徽标（默认「实验性」）：主色平滑超椭圆胶囊，使用 `miuix-squircle` 原生 GPU SDF 修饰符。
 */
@Composable
internal fun ExperimentalBadge(
    text: String = AppStrings.get(R.string.dl_badge_experimental),
    modifier: Modifier = Modifier
) {
    val badgeBackground = if (LocalUiSkin.current == UiSkin.COUI) {
        modifier.background(
            color = MiuixTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(6.dp),
        )
    } else {
        modifier.squircleBackground(
            color = MiuixTheme.colorScheme.primaryContainer,
            cornerRadius = 6.dp,
        )
    }
    Box(
        modifier = badgeBackground
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = MiuixTheme.colorScheme.onPrimaryContainer,
            style = MiuixTheme.textStyles.footnote2,
        )
    }
}
