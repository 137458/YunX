/*
 * YunX (云析) - A network drive share-link parser and high-speed downloader for Android.
 * Copyright (C) 2026 CYQawa
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.yunx.app.ui.skin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yunx.app.ui.components.CouiSettingsNavigationRow
import com.yunx.app.ui.components.CouiSettingsSwitchRow
import top.yukonga.miuix.kmp.preference.ArrowPreference as MiuixArrowPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference as MiuixSwitchPreference

/**
 * 设置页行的视觉接缝。
 *
 * 业务页面只传标题、说明和动作；MIUIX 继续使用 preference 原生行，COUI 使用
 * `CouiSettingsSection` 的官方 `Item` / `Switch` 行。这样切换皮肤不会复制设置状态，
 * 也不会让 COUI 页面回退到 Miuix preference。
 */
@Composable
fun ArrowPreference(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiSettingsNavigationRow(
            title = title,
            summary = summary,
            modifier = modifier,
            enabled = enabled,
            onClick = onClick,
        )
    } else {
        MiuixArrowPreference(
            title = title,
            summary = summary,
            modifier = modifier,
            enabled = enabled,
            onClick = onClick,
        )
    }
}

@Composable
fun SwitchPreference(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        CouiSettingsSwitchRow(
            title = title,
            summary = summary,
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
        )
    } else {
        MiuixSwitchPreference(
            checked = checked,
            onCheckedChange = onCheckedChange,
            title = title,
            summary = summary,
            modifier = modifier,
            enabled = enabled,
        )
    }
}
