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

package com.yunx.app.ui.items

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.yunx.app.R
import com.yunx.app.ui.components.LocalBlurBackdrop
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.util.AppStrings
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassFloatingToolbar
import top.yukonga.miuix.kmp.glass.GlassFloatingToolbarDefaults
import top.yukonga.miuix.kmp.glass.glassPress
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.MoveFile
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Save
import top.yukonga.miuix.kmp.icon.symbol.SelectAll
import top.yukonga.miuix.kmp.symbol.Symbol
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.itos.coui.button.Button as CouiButton
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.icon.Icon as CouiIcon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.shape.CouiShape
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.theme.CouiTheme
import com.yunx.app.ui.components.couiVectorForSymbol
import com.yunx.app.ui.skin.LocalUiSkin
import com.yunx.app.ui.skin.UiSkin
import com.yunx.app.ui.skin.SkinTheme

/**
 * 多选底部批量操作项。
 *
 * @param destructive 危险操作（删除等）用 error 角色色呈现；
 *   不能用 label 字符串判断——改文案或做多语言时会立刻失效。
 * @param symbol 优先使用可变字重符号直出渲染，避免退化为静态 `ImageVector`。
 */
internal data class MultiSelectAction(
    val label: String,
    val icon: ImageVector? = null,
    val tint: Color = Color.Unspecified,
    val destructive: Boolean = false,
    val symbol: VariableSymbol? = null,
    val symbolWeight: Float = SymbolWeights.Regular,
    val onClick: () -> Unit,
)

/**
 * 多选模式悬浮玻璃胶囊工具栏（Miuix `GlassFloatingToolbar`）：
 * - 默认自动读取 [LocalBlurBackdrop]，API 33+ 上实时呈现玻璃模糊、边缘描边与悬浮阴影；
 * - 每个操作项接入 `Modifier.glassPress` 按压缩放与 `rememberHaptics()` 触感反馈；
 * - 支持直接渲染 `VariableSymbol` 可变字重符号。
 *
 * @param busy 批量操作执行中：禁用全部按钮，防止连点重复入队
 */
@Composable
internal fun MultiSelectBar(
    actions: List<MultiSelectAction>,
    busy: Boolean = false,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = LocalBlurBackdrop.current,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiMultiSelectBar(actions = actions, busy = busy, modifier = modifier)
        return
    }
    val haptics = rememberHaptics()
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        GlassFloatingToolbar(
            modifier = Modifier.padding(horizontal = 16.dp),
            backdrop = backdrop,
            cornerRadius = GlassFloatingToolbarDefaults.CornerRadius,
            outSidePadding = PaddingValues(0.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                actions.forEach { action ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val itemTint = when {
                        action.destructive -> MiuixTheme.colorScheme.error
                        action.tint != Color.Unspecified -> action.tint
                        else -> MiuixTheme.colorScheme.primary
                    }
                    val textTint = if (action.destructive) {
                        MiuixTheme.colorScheme.error
                    } else {
                        MiuixTheme.colorScheme.onSurfaceVariantActions
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            // 保证 48dp 命中区：2 字标签时实际宽度约 44dp，低于无障碍下限
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .glassPress(interactionSource, enabled = !busy)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                enabled = !busy,
                                onClick = {
                                    if (action.destructive) haptics.confirm() else haptics.tick()
                                    action.onClick()
                                }
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .alpha(if (busy) 0.38f else 1f)
                    ) {
                        if (action.symbol != null) {
                            Symbol(
                                symbol = action.symbol,
                                contentDescription = action.label,
                                weight = action.symbolWeight,
                                tint = itemTint,
                                modifier = Modifier.size(20.dp)
                            )
                        } else if (action.icon != null) {
                            Icon(
                                imageVector = action.icon,
                                contentDescription = action.label,
                                tint = itemTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = action.label,
                            style = MiuixTheme.textStyles.footnote2,
                            color = textTint
                        )
                    }
                }
            }
        }
    }
}

/** COUI 皮肤的批量操作栏：保留同一动作列表，使用 COUI Button/Icon/Text。 */
@Composable
private fun CouiMultiSelectBar(
    actions: List<MultiSelectAction>,
    busy: Boolean,
    modifier: Modifier,
) {
    if (actions.isEmpty()) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .horizontalScroll(rememberScrollState()),
        // 动作较多时允许横向滚动，避免小屏把末尾操作裁掉；内容较少时仍保持居中。
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        actions.forEach { action ->
            val tint = if (action.destructive) SkinTheme.colorScheme.error else CouiTheme.colorScheme.controlAccent
            CouiButton(
                modifier = Modifier
                    .defaultMinSize(minWidth = 52.dp, minHeight = 52.dp)
                    .clip(CouiShape(16.dp))
                    .alpha(if (busy) 0.38f else 1f),
                onClick = action.onClick,
                enabled = !busy,
                style = CouiButtonStyle.Secondary,
                colors = CouiButtonDefaults.secondaryColors(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
            ) {
                val symbol = action.symbol
                val icon = if (symbol != null) couiVectorForSymbol(symbol) else action.icon ?: CouiIcons.Outlined.Info
                CouiIcon(
                    imageVector = icon,
                    // 按钮内已有可访问文本，图标不再重复播报动作名称。
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.height(2.dp))
                CouiText(
                    text = action.label,
                    kind = CouiTextKind.ItemSummary,
                    color = tint,
                )
            }
        }
    }
}

/**
 * 多选模式标准悬浮胶囊工具栏快捷重载：
 * 预置全选、下载、移动、转存、删除（错误色），全量直出 `miuix-icons-symbol` 可变字重符号。
 */
@Composable
internal fun MultiSelectBar(
    onSelectAll: (() -> Unit)? = null,
    isAllSelected: Boolean = false,
    onDownload: (() -> Unit)? = null,
    onMove: (() -> Unit)? = null,
    onSave: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    busy: Boolean = false,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = LocalBlurBackdrop.current,
) {
    val actions = buildList {
        if (onSelectAll != null) {
            add(
                MultiSelectAction(
                    label = if (isAllSelected) AppStrings.get(R.string.csa_deselect_all) else AppStrings.get(R.string.csa_select_all),
                    symbol = if (isAllSelected) MiuixIcons.Symbol.Ok else MiuixIcons.Symbol.SelectAll,
                    symbolWeight = if (isAllSelected) SymbolWeights.Demibold else SymbolWeights.Regular,
                    tint = MiuixTheme.colorScheme.primary,
                    onClick = onSelectAll
                )
            )
        }
        if (onDownload != null) {
            add(
                MultiSelectAction(
                    label = AppStrings.get(R.string.csa_download),
                    symbol = MiuixIcons.Symbol.Download,
                    tint = MiuixTheme.colorScheme.primary,
                    onClick = onDownload
                )
            )
        }
        if (onMove != null) {
            add(
                MultiSelectAction(
                    label = AppStrings.get(R.string.csa_move),
                    symbol = MiuixIcons.Symbol.MoveFile,
                    tint = MiuixTheme.colorScheme.primary,
                    onClick = onMove
                )
            )
        }
        if (onSave != null) {
            add(
                MultiSelectAction(
                    label = AppStrings.get(R.string.rs_transfer),
                    symbol = MiuixIcons.Symbol.Save,
                    tint = MiuixTheme.colorScheme.primary,
                    onClick = onSave
                )
            )
        }
        if (onDelete != null) {
            add(
                MultiSelectAction(
                    label = AppStrings.get(R.string.csa_delete),
                    symbol = MiuixIcons.Symbol.Delete,
                    tint = MiuixTheme.colorScheme.error,
                    destructive = true,
                    onClick = onDelete
                )
            )
        }
    }
    MultiSelectBar(actions = actions, busy = busy, modifier = modifier, backdrop = backdrop)
}
