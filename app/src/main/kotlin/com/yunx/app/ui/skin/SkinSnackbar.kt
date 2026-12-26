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

package com.yunx.app.ui.skin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button as CouiButton
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.icon.Icon as CouiIcon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.shape.CouiShape
import com.itos.coui.theme.CouiTheme
import com.yunx.app.R
import com.yunx.app.util.AppStrings
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Snackbar
import top.yukonga.miuix.kmp.basic.SnackbarData

/** 根据当前皮肤渲染提示条，外层 SnackbarHost 仍负责队列、动画和滑动关闭。 */
@Composable
fun SkinSnackbar(
    data: SnackbarData,
    modifier: Modifier = Modifier,
) {
    if (LocalUiSkin.current == UiSkin.MIUIX) {
        Snackbar(data = data, modifier = modifier)
    } else {
        CouiSnackbar(data = data, modifier = modifier)
    }
}

/**
 * COUI 没有对应的 Snackbar 原语，因此复用 COUI 的主题、文字和按钮原语组合出提示条。
 * SnackbarData 仍由 Miuix 宿主提供，保证动作回调、无障碍播报和滑动关闭行为一致。
 */
@Composable
private fun CouiSnackbar(
    data: SnackbarData,
    modifier: Modifier = Modifier,
) {
    val visuals = data.visuals
    val scope = rememberCoroutineScope()
    val scheme = CouiTheme.colorScheme
    val shape = CouiShape(18.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(horizontal = 16.dp)
            .shadow(elevation = 6.dp, shape = shape)
            .clip(shape)
            .background(scheme.card)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CouiText(
                modifier = Modifier.weight(1f),
                text = visuals.message,
                kind = CouiTextKind.ItemSummary,
                color = scheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (visuals.withDismissAction) {
                CouiSkinIconButton(
                    modifier = Modifier.size(48.dp),
                    onClick = { scope.launch { data.dismiss() } },
                    enabled = true,
                ) {
                    CouiIcon(
                        imageVector = CouiIcons.Outlined.Close,
                        contentDescription = AppStrings.get(R.string.action_close),
                        modifier = Modifier.size(24.dp),
                        tint = scheme.onSurface,
                    )
                }
            }
        }
        visuals.actionLabel?.let { actionLabel ->
            CouiButton(
                modifier = Modifier.align(Alignment.End).widthIn(max = 136.dp),
                onClick = { scope.launch { data.performAction() } },
                style = CouiButtonStyle.Transparent,
                colors = CouiButtonDefaults.transparentColors().copy(
                    content = scheme.accent,
                    disabledContent = scheme.accent,
                ),
                content = {
                    CouiText(
                        modifier = Modifier.fillMaxWidth(),
                        text = actionLabel,
                        kind = CouiTextKind.Button,
                        color = scheme.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
}
