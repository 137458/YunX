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
import androidx.compose.ui.unit.dp
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.scroll.couiVerticalScroll
import com.yunx.app.R
import com.yunx.app.data.prefs.SettingsRepository
import com.yunx.app.ui.SnackbarController
import com.yunx.app.ui.components.BlurredBar
import com.yunx.app.ui.components.CouiAdaptiveDialog
import com.yunx.app.ui.components.CouiRowPosition
import com.yunx.app.ui.components.CouiSettingsDivider
import com.yunx.app.ui.components.CouiSettingsGroup
import com.yunx.app.ui.components.CouiSettingsSwitchRow
import com.yunx.app.ui.components.SymbolBackIcon
import com.yunx.app.ui.components.blurBackdropSource
import com.yunx.app.ui.components.rememberBlurBackdrop
import com.yunx.app.util.AppStrings
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 「多账号下载」设置子页（COUI-Kit 设置域统一体系 + Miuix 渐进模糊顶栏）：
 * 两个实验性开关开启前弹出常驻 COUI 自适应风险确认弹窗（保留完整退场动画与窗口模糊材质）。
 */
@Composable
fun MultiAccountDownloadScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val settingsRepo = remember { SettingsRepository(context) }
    var multiAccount by remember { mutableStateOf(settingsRepo.multiAccountDownload) }
    var multiSource by remember { mutableStateOf(settingsRepo.multiSourceDownload) }
    // 非 null = 正在二次确认哪一项；保留最近一项用于弹窗退场帧渲染，避免关闭瞬间文本闪烁
    var pendingRisk by remember { mutableStateOf<SwitchRisk?>(null) }
    var displayedRisk by remember { mutableStateOf(SwitchRisk.MULTI_ACCOUNT) }
    if (pendingRisk != null) {
        displayedRisk = pendingRisk!!
    }

    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberBlurBackdrop()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BlurredBar(
                backdrop = backdrop,
                scrollBehavior = scrollBehavior
            ) {
                TopAppBar(
                    title = AppStrings.get(R.string.dl_ma_title),
                    scrollBehavior = scrollBehavior,
                    color = if (backdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface,
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            SymbolBackIcon(contentDescription = AppStrings.get(R.string.csa_back))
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
                    title = AppStrings.get(R.string.vm_link_open_features),
                    modifier = Modifier.padding(bottom = 12.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = AppStrings.get(R.string.dl_ma_intro),
                            style = MiuixTheme.textStyles.body1,
                            color = MiuixTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = AppStrings.get(R.string.dl_ma_desc1),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = AppStrings.get(R.string.dl_ma_desc2),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = AppStrings.get(R.string.dl_ma_desc3),
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceSecondary
                        )
                    }
                }

                CouiSettingsGroup(title = AppStrings.get(R.string.dl_strategy_section)) {
                    CouiSettingsSwitchRow(
                        title = AppStrings.get(R.string.dl_ma_title),
                        summary = AppStrings.get(R.string.dl_ma_subtitle),
                        checked = multiAccount,
                        position = CouiRowPosition.First,
                        onCheckedChange = { on ->
                            if (on) {
                                pendingRisk = SwitchRisk.MULTI_ACCOUNT
                            } else {
                                val multiSourceWasOn = multiSource
                                multiAccount = false
                                settingsRepo.multiAccountDownload = false
                                // ★ C2 依赖 C1：关 C1 必须同时关 C2（prefs + 本地状态）
                                settingsRepo.disableMultiSource()
                                multiSource = false
                                SnackbarController.show(
                                    if (multiSourceWasOn) {
                                        AppStrings.get(R.string.dl_ma_off_both)
                                    } else {
                                        AppStrings.get(R.string.dl_ma_off)
                                    }
                                )
                            }
                        }
                    )
                    CouiSettingsDivider()
                    CouiSettingsSwitchRow(
                        title = AppStrings.get(R.string.dl_ms_title),
                        summary = if (multiAccount) {
                            AppStrings.get(R.string.dl_ms_subtitle)
                        } else {
                            AppStrings.get(R.string.dl_ms_needs_ma)
                        },
                        checked = multiSource,
                        enabled = multiAccount,
                        position = CouiRowPosition.Last,
                        onCheckedChange = { on ->
                            if (on) {
                                pendingRisk = SwitchRisk.MULTI_SOURCE
                            } else {
                                multiSource = false
                                settingsRepo.multiSourceDownload = false
                                SnackbarController.show(AppStrings.get(R.string.dl_ms_off))
                            }
                        }
                    )
                }
            }
        }
    }

    // 常驻 COUI 自适应风险确认弹窗：保留退场动画、大屏居中与窗口模糊材质
    CouiAdaptiveDialog(
        visible = pendingRisk != null,
        title = displayedRisk.title,
        message = displayedRisk.message,
        onDismissRequest = { pendingRisk = null },
        confirmAction = CouiDialogAction(
            text = AppStrings.get(R.string.dl_confirm_enable),
            style = CouiDialogActionStyle.Primary,
            colors = CouiDialogDefaults.primaryActionColors(MiuixTheme.colorScheme.error),
            onClick = {
                when (displayedRisk) {
                    SwitchRisk.MULTI_ACCOUNT -> {
                        multiAccount = true
                        settingsRepo.multiAccountDownload = true
                        SnackbarController.show(AppStrings.get(R.string.dl_ma_on))
                    }
                    SwitchRisk.MULTI_SOURCE -> {
                        multiSource = true
                        settingsRepo.multiSourceDownload = true
                        SnackbarController.show(AppStrings.get(R.string.dl_ms_on))
                    }
                }
                pendingRisk = null
            },
        ),
        dismissAction = CouiDialogAction(
            text = AppStrings.get(R.string.csa_cancel),
            onClick = { pendingRisk = null },
        ),
    )
}

/** 需要二次风险确认的两个开关。 */
private enum class SwitchRisk(val title: String, val message: String) {
    MULTI_ACCOUNT(
        AppStrings.get(R.string.dl_ma_confirm_title),
        AppStrings.get(R.string.dl_ma_confirm_message)
    ),
    MULTI_SOURCE(
        AppStrings.get(R.string.dl_ms_confirm_title),
        AppStrings.get(R.string.dl_ms_confirm_message)
    )
}
