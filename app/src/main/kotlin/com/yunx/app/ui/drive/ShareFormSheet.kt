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

package com.yunx.app.ui.drive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yunx.app.R
import com.yunx.app.ui.components.SyncedGlassTextField
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.ui.components.rememberSymbolVector
import com.yunx.app.ui.skin.Button
import com.yunx.app.ui.skin.ButtonDefaults
import com.yunx.app.ui.skin.Icon
import com.yunx.app.ui.skin.Surface
import com.yunx.app.ui.skin.Text
import com.yunx.app.util.AppStrings
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Share
import com.yunx.app.ui.skin.SkinTabRow as TabRow
import com.yunx.app.ui.skin.SkinTabRowDefaults as TabRowDefaults
import com.yunx.app.ui.skin.SkinTheme as MiuixTheme

/**
 * 分享表单（提取码 + 有效期），供单文件分享与批量分享共用。
 *
 * 提取码策略与有效期选项来自 [DriveSpec]，本组件不含任何平台分支。
 * 有效期值以 Any? 透传给调用方：百度 0/1/7/30、UC 与迅雷 1/2/3/4、C139 与 123 null/1/7/30
 * 三套编码互不兼容，收敛会改变请求参数，因此逐条保留。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShareFormSheet(
    subtitle: String,
    spec: DriveSpec,
    onBack: () -> Unit,
    onSubmit: (expiry: Any?, passcode: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberHaptics()
    var passcode by remember { mutableStateOf("") }
    var withPasscode by remember { mutableStateOf(false) }
    val options = spec.expiryOptions
    // 遵守 AGENTS §3.20：默认选中项取第一项，禁止写死 FOREVER
    var expiry by remember(options) { mutableStateOf(options.firstOrNull()?.value) }
    val policy = spec.passcode

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 32.dp)
    ) {
        CloudStepHeader(title = AppStrings.get(R.string.csa_share_file_title), subtitle = subtitle, onBack = onBack)
        Spacer(modifier = Modifier.height(8.dp))

        when (policy) {
            // 百度/迅雷：必须带提取码，输入框常驻
            is PasscodePolicy.Fixed -> {
                spec.shareHint?.let {
                    Text(
                        text = it,
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                SyncedGlassTextField(
                    value = passcode,
                    onValueChange = { passcode = it.normalizePasscode(policy.length, policy.filter) },
                    modifier = Modifier.fillMaxWidth(),
                    label = policy.label,
                    useLabelAsPlaceholder = true,
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // UC/123：可无提取码，也可设置（设置时自动填随机码）
            is PasscodePolicy.Optional -> {
                Text(
                    text = AppStrings.get(R.string.csa_passcode),
                    style = MiuixTheme.textStyles.headline2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
                Spacer(modifier = Modifier.height(8.dp))
                TabRow(
                    tabs = listOf(
                        AppStrings.get(R.string.csa_no_passcode),
                        AppStrings.get(R.string.csa_set_passcode)
                    ),
                    selectedTabIndex = if (withPasscode) 1 else 0,
                    onTabSelected = { index ->
                        haptics.tick()
                        val enable = index == 1
                        withPasscode = enable
                        if (enable && passcode.isBlank() && policy.autoGenerate) {
                            passcode = randomPasscode(policy.length)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    height = 38.dp,
                    colors = TabRowDefaults.tabRowColors(
                        backgroundColor = MiuixTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MiuixTheme.colorScheme.onSurface,
                        selectedBackgroundColor = MiuixTheme.colorScheme.primary,
                        selectedContentColor = MiuixTheme.colorScheme.onPrimary,
                    ),
                )
                if (withPasscode) {
                    Spacer(modifier = Modifier.height(10.dp))
                    SyncedGlassTextField(
                        value = passcode,
                        onValueChange = { passcode = it.normalizePasscode(policy.length) },
                        modifier = Modifier.fillMaxWidth(),
                        label = policy.label,
                        useLabelAsPlaceholder = true,
                        singleLine = true
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // C139：提取码由服务端自动生成，只显示说明
            PasscodePolicy.Auto -> {
                spec.shareHint?.let {
                    Text(
                        text = it,
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        Text(
            text = AppStrings.get(R.string.csa_validity),
            style = MiuixTheme.textStyles.headline2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
        )
        Spacer(modifier = Modifier.height(8.dp))
        // 遵守 AGENTS §3.20：档位行保持 FlowRow，并为各档位提供单选语义。
        FlowRow(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val selected = expiry == option.value
                val optionShape = RoundedCornerShape(10.dp)
                Surface(
                    modifier = Modifier
                        .clip(optionShape)
                        .selectable(
                            selected = selected,
                            role = Role.RadioButton,
                            onClick = {
                                haptics.tick()
                                expiry = option.value
                            },
                        ),
                    shape = optionShape,
                    color = if (selected) {
                        MiuixTheme.colorScheme.primary
                    } else {
                        MiuixTheme.colorScheme.surfaceContainerHigh
                    },
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = option.label,
                            style = MiuixTheme.textStyles.footnote1,
                            color = if (selected) {
                                MiuixTheme.colorScheme.onPrimary
                            } else {
                                MiuixTheme.colorScheme.onSurface
                            },
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                haptics.confirm()
                onSubmit(expiry, if (withPasscode) passcode else "")
            },
            enabled = when (policy) {
                is PasscodePolicy.Fixed -> passcode.length == policy.length
                is PasscodePolicy.Optional -> !withPasscode || passcode.length == policy.length
                PasscodePolicy.Auto -> true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColorsPrimary()
        ) {
            Icon(
                imageVector = rememberSymbolVector(MiuixIcons.Symbol.Share),
                contentDescription = null,
                tint = MiuixTheme.colorScheme.onPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(AppStrings.get(R.string.csa_create_share), style = MiuixTheme.textStyles.button)
        }
    }
}

/** 提取码输入：限长 + 仅保留字母数字 */
private fun String.normalizePasscode(length: Int, filter: Boolean = true): String {
    val limited = take(length)
    return if (filter) limited.filter { it.isLetterOrDigit() } else limited
}
