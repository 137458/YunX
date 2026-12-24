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

package com.yunx.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import top.yukonga.miuix.kmp.squircle.addSquircleRect

/**
 * Miuix 风格平滑连续曲率仿超椭圆形状（Squircle Shape）。
 * 支持统一半径与四角独立半径（自动响应 RTL 镜像），替代标准 RoundedCornerShape。
 */
class SquircleShape(
    val topStart: Dp,
    val topEnd: Dp,
    val bottomEnd: Dp,
    val bottomStart: Dp,
    val squircleEnabled: Boolean = true,
) : Shape {
    constructor(
        corner: Dp,
        squircleEnabled: Boolean = true,
    ) : this(
        topStart = corner,
        topEnd = corner,
        bottomEnd = corner,
        bottomStart = corner,
        squircleEnabled = squircleEnabled,
    )

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val tl = with(density) { (if (isRtl) topEnd else topStart).toPx() }
        val tr = with(density) { (if (isRtl) topStart else topEnd).toPx() }
        val br = with(density) { (if (isRtl) bottomStart else bottomEnd).toPx() }
        val bl = with(density) { (if (isRtl) bottomEnd else bottomStart).toPx() }
        val path = Path().apply {
            if (tl == tr && tr == br && br == bl) {
                addSquircleRect(
                    width = size.width,
                    height = size.height,
                    cornerRadius = tl,
                    squircleEnabled = squircleEnabled,
                )
            } else {
                addSquircleRect(
                    width = size.width,
                    height = size.height,
                    topLeft = tl,
                    topRight = tr,
                    bottomRight = br,
                    bottomLeft = bl,
                    squircleEnabled = squircleEnabled,
                )
            }
        }
        return Outline.Generic(path)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SquircleShape) return false
        return topStart == other.topStart &&
            topEnd == other.topEnd &&
            bottomEnd == other.bottomEnd &&
            bottomStart == other.bottomStart &&
            squircleEnabled == other.squircleEnabled
    }

    override fun hashCode(): Int {
        var result = topStart.hashCode()
        result = 31 * result + topEnd.hashCode()
        result = 31 * result + bottomEnd.hashCode()
        result = 31 * result + bottomStart.hashCode()
        result = 31 * result + squircleEnabled.hashCode()
        return result
    }

    override fun toString(): String =
        "SquircleShape(topStart=$topStart, topEnd=$topEnd, bottomEnd=$bottomEnd, bottomStart=$bottomStart, squircleEnabled=$squircleEnabled)"
}

/** 响应全局 [LocalSquircleEnabled] 的统一半径平滑圆角记忆工厂。 */
@Composable
fun rememberSquircleShape(corner: Dp): SquircleShape {
    val enabled = LocalSquircleEnabled.current
    return remember(corner, enabled) {
        SquircleShape(corner = corner, squircleEnabled = enabled)
    }
}

/** 响应全局 [LocalSquircleEnabled] 的四角独立半径平滑圆角记忆工厂。 */
@Composable
fun rememberSquircleShape(
    topStart: Dp,
    topEnd: Dp,
    bottomEnd: Dp,
    bottomStart: Dp,
): SquircleShape {
    val enabled = LocalSquircleEnabled.current
    return remember(topStart, topEnd, bottomEnd, bottomStart, enabled) {
        SquircleShape(
            topStart = topStart,
            topEnd = topEnd,
            bottomEnd = bottomEnd,
            bottomStart = bottomStart,
            squircleEnabled = enabled,
        )
    }
}
