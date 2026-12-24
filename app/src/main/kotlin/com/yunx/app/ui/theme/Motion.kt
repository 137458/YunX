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

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val AppMotionScheme: MotionScheme = MotionScheme.expressive()

/**
 * 全项目动效规格（Material 3 Expressive 弹簧）：位移/尺寸用 spatial，透明度/颜色用 effects。
 *
 * **为什么不直接写 `MaterialTheme.motionScheme`**：它是 `@Composable` 属性，只能出现在 composable 作用域里；
 * 而 `AnimatedContent` 的 `transitionSpec`、`remember {}` 内的动画等位置是**普通 lambda**，
 * 在那里读它会直接编译失败（`@Composable invocations can only happen from the context of a @Composable function`）。
 * `MotionScheme` 本身是普通对象、取规格的方法也不是 composable，因此这里做成顶层函数：
 * composable 与普通 lambda 都能调用，省掉每处都要「先 hoist 成局部变量」的样板。
 *
 * **单一来源**：[AppMotionScheme] 同时被主题与本文件使用，
 * 所以组件内部动效与页面自定义动效永远同源；改一处即可全局切换风格（expressive ↔ standard）。
 *
 * **选型约定**：`spatial*` = 位置/尺寸/缩放/旋转；`effects*` = 透明度/颜色。
 * `*Default` = 进入与常规变化；`*Fast` = 退出与小范围变化。
 */

/** 移位/尺寸/缩放/旋转的默认规格（进入） */
fun <T> spatialDefault(): FiniteAnimationSpec<T> = AppMotionScheme.defaultSpatialSpec()

/** 移位/尺寸/缩放/旋转的快速规格（退出、小范围变化） */
fun <T> spatialFast(): FiniteAnimationSpec<T> = AppMotionScheme.fastSpatialSpec()

/** 透明度/颜色的默认规格（进入） */
fun <T> effectsDefault(): FiniteAnimationSpec<T> = AppMotionScheme.defaultEffectsSpec()

/** 透明度/颜色的快速规格（退出、小范围变化） */
fun <T> effectsFast(): FiniteAnimationSpec<T> = AppMotionScheme.fastEffectsSpec()

internal enum class ListGroupPos { FIRST, MIDDLE, LAST, SINGLE }
internal val ListGroupGap = 3.dp
private val CornerLarge = 16.dp
private val ListGroupInnerCorner = 2.dp

/** 分组列表行圆角（接入 miuix-squircle 四角独立平滑圆角，响应 LocalSquircleEnabled） */
@Composable
internal fun listGroupShape(pos: ListGroupPos): Shape {
    val top = if (pos == ListGroupPos.FIRST || pos == ListGroupPos.SINGLE) CornerLarge else ListGroupInnerCorner
    val bottom = if (pos == ListGroupPos.LAST || pos == ListGroupPos.SINGLE) CornerLarge else ListGroupInnerCorner
    return rememberSquircleShape(topStart = top, topEnd = top, bottomEnd = bottom, bottomStart = bottom)
}

@Composable
internal fun listGroupShape(index: Int, count: Int): Shape = listGroupShape(
    when {
        count <= 1 -> ListGroupPos.SINGLE
        index <= 0 -> ListGroupPos.FIRST
        index >= count - 1 -> ListGroupPos.LAST
        else -> ListGroupPos.MIDDLE
    }
)
