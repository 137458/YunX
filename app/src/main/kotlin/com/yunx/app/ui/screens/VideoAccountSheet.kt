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

package com.yunx.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yunx.app.data.db.VideoAccountEntity
import com.yunx.app.data.network.video.VideoPlatform
import com.yunx.app.R
import com.yunx.app.ui.components.GlassOverlayDialog
import com.yunx.app.ui.components.LocalBlurBackdrop
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.ui.components.rememberSymbolVector
import com.yunx.app.ui.items.logoRes
import com.yunx.app.util.AppStrings
import com.yunx.app.ui.skin.Card
import com.yunx.app.ui.skin.Icon
import com.yunx.app.ui.skin.SmallTitle
import com.yunx.app.ui.skin.Text
import com.yunx.app.ui.skin.SkinGlassBottomSheet as GlassBottomSheet
import com.yunx.app.ui.skin.SkinGlassDialogButton as GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import com.yunx.app.ui.skin.SkinTheme as MiuixTheme

/**
 * 已登录视频平台的账号弹窗：账号列表（设主账号 / 改备注 / 退出）+ 添加账号 + 退出全部账号。
 *
 * 常驻型液态玻璃抽屉（GlassBottomSheet）+ 常驻确认玻璃弹窗（GlassOverlayDialog）。
 *
 * @param accounts 该平台的全部账号（主账号在前，由 DAO 排序保证）
 * @param onRemoveAll 退出该平台全部账号（本机凭证全清）
 */
@Composable
internal fun VideoAccountSheet(
    platform: VideoPlatform,
    accounts: List<VideoAccountEntity>,
    onSetPrimary: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onRemove: (String) -> Unit,
    onRemoveAll: () -> Unit,
    onAddAccount: () -> Unit,
    onDismiss: () -> Unit,
    show: Boolean = true
) {
    val haptics = rememberHaptics()
    var showRemoveAll by remember { mutableStateOf(false) }

    // 仅在抽屉展开且最后一个账号被退出后自动关闭，避免常驻隐藏态误触发
    LaunchedEffect(show, accounts.isEmpty()) { if (show && accounts.isEmpty()) onDismiss() }

    GlassBottomSheet(
        show = show,
        backdrop = LocalBlurBackdrop.current,
        onDismissRequest = onDismiss
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(top = 4.dp, bottom = 32.dp)
        ) {
            // 头部：平台 Logo + 平台名 + 登录态
            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(platform.logoRes()),
                    contentDescription = null,
                    modifier = Modifier.size(52.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = platform.displayName,
                        style = MiuixTheme.textStyles.title3,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(MiuixTheme.colorScheme.primary, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (accounts.size > 1) {
                                AppStrings.get(R.string.sh_logged_in_accounts, accounts.size)
                            } else {
                                AppStrings.get(R.string.csb_drive_logged_in)
                            },
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SmallTitle(text = AppStrings.get(R.string.sh_accounts_count, accounts.size))
            Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                accounts.forEach { account ->
                    AccountRow(
                        account = account,
                        onSetPrimary = onSetPrimary,
                        onRename = onRename,
                        onRemove = onRemove
                    )
                }
                // 添加账号：作为 Card 直接子项，Miuix 自动处理圆角与分割线
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button, onClick = onAddAccount)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = rememberSymbolVector(MiuixIcons.Symbol.Add),
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = AppStrings.get(R.string.sh_add_account),
                        style = MiuixTheme.textStyles.body1,
                        color = MiuixTheme.colorScheme.primary
                    )
                }
                // 退出全部：多账号一键清空入口
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button) { showRemoveAll = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.get(R.string.sh_logout_all_accounts),
                        style = MiuixTheme.textStyles.body1,
                        color = MiuixTheme.colorScheme.error
                    )
                }
            }

            // 「登录后能得到什么」说明
            if (platform.loginBenefit.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = platform.loginBenefit,
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    }

    // 常驻：退出全部账号确认玻璃弹窗（保留完整退场弹簧动画）
    GlassOverlayDialog(
        show = showRemoveAll,
        onDismissRequest = { showRemoveAll = false },
        title = AppStrings.get(R.string.sh_logout_all_accounts)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = AppStrings.get(R.string.sh_logout_all_confirm, platform.displayName, accounts.size),
                style = MiuixTheme.textStyles.body1,
                color = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassDialogButton(
                    onClick = { showRemoveAll = false },
                    role = GlassDialogButtonRole.Normal,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.csa_cancel), style = MiuixTheme.textStyles.button)
                }
                GlassDialogButton(
                    onClick = {
                        haptics.confirm()
                        showRemoveAll = false
                        onRemoveAll()
                    },
                    role = GlassDialogButtonRole.Destructive,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.sh_logout_all), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}
