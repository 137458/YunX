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

import androidx.compose.foundation.clickable
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import com.yunx.app.ui.components.rememberSymbolVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.More
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yunx.app.data.db.MultiAccountEntity
import com.yunx.app.R
import com.yunx.app.ui.components.GlassOverlayDialog
import com.yunx.app.ui.components.SyncedGlassTextField
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.util.AccountNames
import com.yunx.app.util.AppStrings
import com.yunx.app.ui.skin.Card
import com.yunx.app.ui.skin.Icon
import com.yunx.app.ui.skin.IconButton
import com.yunx.app.ui.skin.DropdownImpl
import com.yunx.app.ui.skin.ListPopupColumn
import com.yunx.app.ui.skin.SmallTitle
import com.yunx.app.ui.skin.Surface
import com.yunx.app.ui.skin.Text
import com.yunx.app.ui.skin.SkinGlassDialogButton as GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import com.yunx.app.ui.skin.SkinTheme as MiuixTheme
import com.yunx.app.ui.skin.WindowListPopup

/**
 * 账号列表（多账号）：同一平台的多个账号、设主账号 / 改备注 / 退出，以及「添加账号」。
 *
 * ★ 10 个平台的账号弹窗共用这一段：这些操作只关心公共字段，所以参数用 [MultiAccountEntity]
 *   而不是各自的实体类型（各弹窗自己的凭证详情卡仍展示主账号那一条）。
 *
 * @param onSetPrimary 点某个非主账号行时调用（把它设为主账号）
 * @param onRename 改备注（传空串 = 清掉备注，回退显示昵称）
 * @param onRemove 退出单个账号
 * @param onEmpty 账号被清空时回调 —— 弹窗已经没有内容可展示，由调用方关掉它
 */
@Composable
internal fun AccountListSection(
    accounts: List<MultiAccountEntity>,
    onSetPrimary: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onRemove: (String) -> Unit,
    onAddAccount: () -> Unit,
    onEmpty: () -> Unit,
    active: Boolean = true,
    @StringRes defaultNameRes: Int? = null
) {
    // 仅在抽屉展开且最后一个账号被退出后自动关闭，避免常驻隐藏态误触发
    LaunchedEffect(active, accounts.isEmpty()) { if (active && accounts.isEmpty()) onEmpty() }

    SmallTitle(text = AppStrings.get(R.string.sh_accounts_count, accounts.size))
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        accounts.forEach { account ->
            AccountRow(
                account = account,
                onSetPrimary = onSetPrimary,
                onRename = onRename,
                onRemove = onRemove,
                defaultNameRes = defaultNameRes
            )
        }
        // 添加账号：复用该平台原来的登录入口（网页登录 / 账号密码登录），作为 Card 的直接子项自动带分割线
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
                style = MiuixTheme.textStyles.title4,
                color = MiuixTheme.colorScheme.primary
            )
        }
    }
    Text(
        text = AppStrings.get(R.string.csa_primary_account_hint),
        style = MiuixTheme.textStyles.footnote1,
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp)
    )
}

/** 单条账号：昵称/备注 + 主账号徽标（点整行可切换），右侧菜单改名 / 退出 */
@Composable
internal fun AccountRow(
    account: MultiAccountEntity,
    onSetPrimary: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onRemove: (String) -> Unit,
    @StringRes defaultNameRes: Int? = null
) {
    val haptics = rememberHaptics()
    var menuExpanded by remember { mutableStateOf(false) }
    var showRename by remember { mutableStateOf(false) }
    var showRemove by remember { mutableStateOf(false) }
    var renameInput by remember(account.id) { mutableStateOf(account.remark) }
    LaunchedEffect(showRename, account.remark) {
        if (showRename) renameInput = account.remark
    }
    val displayName = account.displayName(defaultNameRes)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .selectable(selected = account.isPrimary, role = Role.RadioButton) {
                if (!account.isPrimary) {
                    haptics.tick()
                    onSetPrimary(account.id)
                }
            }
            .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = CircleShape,
            color = MiuixTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = displayName.take(1),
                    style = MiuixTheme.textStyles.title4,
                    fontWeight = FontWeight.SemiBold,
                    color = MiuixTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = displayName, style = MiuixTheme.textStyles.body1)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (account.isPrimary) AppStrings.get(R.string.sh_primary_account) else AppStrings.get(R.string.sh_tap_to_set_primary),
                style = MiuixTheme.textStyles.footnote1,
                color = if (account.isPrimary) {
                    MiuixTheme.colorScheme.primary
                } else {
                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                }
            )
        }
        Box {
            IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = rememberSymbolVector(MiuixIcons.Symbol.More),
                    contentDescription = AppStrings.get(R.string.sh_account_actions),
                    tint = MiuixTheme.colorScheme.onSurfaceSecondary
                )
            }
            WindowListPopup(
                show = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                ListPopupColumn {
                    DropdownImpl(
                        text = AppStrings.get(R.string.sh_rename_remark),
                        optionSize = 2,
                        isSelected = false,
                        index = 0,
                        onSelectedIndexChange = {
                            menuExpanded = false
                            showRename = true
                        }
                    )
                    DropdownImpl(
                        text = AppStrings.get(R.string.sh_logout_account),
                        optionSize = 2,
                        isSelected = false,
                        index = 1,
                        onSelectedIndexChange = {
                            menuExpanded = false
                            showRemove = true
                        }
                    )
                }
            }
        }
    }

    // 常驻：改备注玻璃弹窗（保留完整退场弹簧动画）
    GlassOverlayDialog(
        show = showRename,
        onDismissRequest = { showRename = false },
        title = AppStrings.get(R.string.sh_rename_remark)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SyncedGlassTextField(
                value = renameInput,
                onValueChange = { renameInput = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                label = AppStrings.get(R.string.sh_remark),
                useLabelAsPlaceholder = true,
                singleLine = true
            )
            Text(
                text = AppStrings.get(R.string.sh_video_remark_hint),
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassDialogButton(
                    onClick = { showRename = false },
                    role = GlassDialogButtonRole.Normal,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.csa_cancel), style = MiuixTheme.textStyles.button)
                }
                GlassDialogButton(
                    onClick = {
                        haptics.confirm()
                        showRename = false
                        onRename(account.id, renameInput)
                    },
                    role = GlassDialogButtonRole.Primary,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.lg_save), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }

    // 常驻：退出单账号确认玻璃弹窗（保留完整退场弹簧动画）
    GlassOverlayDialog(
        show = showRemove,
        onDismissRequest = { showRemove = false },
        title = AppStrings.get(R.string.sh_logout_account)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = AppStrings.get(R.string.sh_logout_confirm, displayName),
                style = MiuixTheme.textStyles.body1,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassDialogButton(
                    onClick = { showRemove = false },
                    role = GlassDialogButtonRole.Normal,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.csa_cancel), style = MiuixTheme.textStyles.button)
                }
                GlassDialogButton(
                    onClick = {
                        haptics.confirm()
                        showRemove = false
                        onRemove(account.id)
                    },
                    role = GlassDialogButtonRole.Destructive,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.sh_logout), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}

/** 账号显示名：备注优先，回退昵称（空值或旧语言默认名回退到当前语言），再回退占位文案 */
internal fun MultiAccountEntity.displayName(@StringRes defaultNameRes: Int? = null): String {
    val nick = if (defaultNameRes != null) AccountNames.display(defaultNameRes, nickname) else nickname
    return remark.ifBlank { nick }.ifBlank { AppStrings.get(R.string.sh_unnamed_account) }
}

/** 网盘账号抽屉共用的登录时间格式化 */
internal fun formatCloudLoginTime(updatedAt: Long): String =
    java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
        .format(java.util.Date(updatedAt))
