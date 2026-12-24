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

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.scroll.couiVerticalScroll
import com.yunx.app.R
import com.yunx.app.data.prefs.LinkOpenTarget
import com.yunx.app.data.prefs.SettingsRepository
import com.yunx.app.ui.SnackbarController
import com.yunx.app.ui.components.BlurredBar
import com.yunx.app.ui.components.CouiRowPosition
import com.yunx.app.ui.components.CouiSettingsDivider
import com.yunx.app.ui.components.CouiSettingsGroup
import com.yunx.app.ui.components.CouiSettingsNavigationRow
import com.yunx.app.ui.components.CouiSettingsSwitchRow
import com.yunx.app.ui.components.SymbolBackIcon
import com.yunx.app.ui.components.blurBackdropSource
import com.yunx.app.ui.components.couiRowPositionOf
import com.yunx.app.ui.components.rememberBlurBackdrop
import com.yunx.app.util.AppStrings
import com.yunx.app.util.LinkOpener
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 「链接唤起」（深链接注册项）设置页（COUI-Kit 设置域统一体系 + Miuix 渐进模糊顶栏）。
 *
 * 每行对应清单里一个 activity-alias：关掉就是把那个 alias 置为 DISABLED，
 * 系统随即不再把那种链接派给云析（详见 [LinkOpenTarget] / [LinkOpener]）。
 */
@Composable
fun LinkOpenScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val settingsRepo = remember { SettingsRepository(context) }
    var states by remember {
        mutableStateOf(LinkOpenTarget.entries.associateWith { settingsRepo.linkOpen(it) })
    }
    val enabledCount = states.count { it.value }
    val targets = LinkOpenTarget.entries

    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberBlurBackdrop()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BlurredBar(
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
            ) {
                TopAppBar(
                    title = stringResource(R.string.vm_link_open_title),
                    scrollBehavior = scrollBehavior,
                    color = if (backdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface,
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            SymbolBackIcon(contentDescription = stringResource(R.string.action_back))
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MiuixTheme.colorScheme.surface)
                .blurBackdropSource(backdrop)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .couiVerticalScroll(rememberScrollState())
                    .padding(
                        top = innerPadding.calculateTopPadding() + 8.dp,
                        bottom = innerPadding.calculateBottomPadding() + 16.dp
                    )
            ) {
                CouiSettingsGroup(
                    title = stringResource(R.string.vm_link_open_features),
                    modifier = Modifier.padding(bottom = 12.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.vm_link_open_intro),
                            style = MiuixTheme.textStyles.body1
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // 说清楚「已验证的链接为什么永远是 0」：验证要在对方服务器放校验文件，第三方 App 做不到
                        Text(
                            text = stringResource(R.string.vm_link_open_verified_zero),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.vm_link_open_manual_associate),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.vm_link_open_disable_hint),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            lineHeight = 20.sp
                        )
                    }
                }

                // 一键跳到系统的关联页：免选择器的唯一落地方式（域名验证做不到，只能手动关联）
                CouiSettingsGroup(
                    title = stringResource(R.string.vm_link_open_shortcuts),
                    modifier = Modifier.padding(bottom = 12.dp),
                ) {
                    CouiSettingsNavigationRow(
                        title = stringResource(R.string.vm_link_open_open_settings),
                        summary = stringResource(R.string.vm_link_open_settings_desc),
                        position = CouiRowPosition.Single,
                        onClick = { openLinkHandlingSettings(context) }
                    )
                }

                CouiSettingsGroup(
                    title = stringResource(
                        R.string.vm_link_open_enabled_count,
                        enabledCount,
                        targets.size
                    ),
                ) {
                    targets.forEachIndexed { index, target ->
                        val label = stringResource(target.labelRes)
                        val enabledToast = stringResource(R.string.vm_link_open_enabled_toast, label)
                        val disabledToast = stringResource(R.string.vm_link_open_disabled_toast, label)
                        CouiSettingsSwitchRow(
                            title = label,
                            summary = if (target.sampleRes != 0) {
                                stringResource(target.sampleRes)
                            } else {
                                target.sample
                            },
                            checked = states[target] == true,
                            position = couiRowPositionOf(index, targets.size),
                            onCheckedChange = { on ->
                                states = states + (target to on)
                                settingsRepo.setLinkOpen(target, on)
                                LinkOpener.apply(context, target, on)
                                SnackbarController.show(if (on) enabledToast else disabledToast)
                            }
                        )
                        if (index < targets.lastIndex) {
                            CouiSettingsDivider()
                        }
                    }
                }
            }
        }
    }
}

/**
 * 打开系统的「默认打开 / 打开支持的链接」页 —— 用户在那里把网盘域名手动关联给云析。
 */
private fun openLinkHandlingSettings(context: android.content.Context) {
    val pkgUri = Uri.parse("package:${context.packageName}")
    // minSdk 已为 31（API 31+），直接使用 ACTION_APP_OPEN_BY_DEFAULT_SETTINGS
    val intent = Intent(Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS, pkgUri)
    runCatching { context.startActivity(intent) }.onFailure {
        SnackbarController.show(AppStrings.get(R.string.vm_link_open_settings_failed))
    }
}
