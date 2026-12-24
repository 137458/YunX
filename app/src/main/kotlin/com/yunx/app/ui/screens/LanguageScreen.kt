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

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.itos.coui.scroll.couiVerticalScroll
import com.yunx.app.R
import com.yunx.app.ui.components.BlurredBar
import com.yunx.app.ui.components.CouiSettingsDivider
import com.yunx.app.ui.components.CouiSettingsGroup
import com.yunx.app.ui.components.CouiSettingsRadioRow
import com.yunx.app.ui.components.SymbolBackIcon
import com.yunx.app.ui.components.blurBackdropSource
import com.yunx.app.ui.components.couiRowPositionOf
import com.yunx.app.ui.components.rememberBlurBackdrop
import com.yunx.app.ui.theme.AppLanguage
import com.yunx.app.ui.theme.LocaleController
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 「语言」设置页（COUI-Kit 设置域统一体系 + Miuix 渐进模糊顶栏）：
 * 语言名称始终按各自原文显示，切换后立即落盘并重建 Activity。
 */
@Composable
fun LanguageScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberBlurBackdrop()
    val languages = AppLanguage.entries

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BlurredBar(
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
            ) {
                TopAppBar(
                    title = stringResource(R.string.settings_language),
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
                    title = stringResource(R.string.settings_language),
                    modifier = Modifier.selectableGroup(),
                ) {
                    languages.forEachIndexed { index, language ->
                        CouiSettingsRadioRow(
                            title = stringResource(language.labelRes),
                            selected = LocaleController.language == language,
                            position = couiRowPositionOf(index, languages.size),
                            onClick = {
                                if (LocaleController.language != language) {
                                    LocaleController.setLanguage(context, language)
                                    // 资源已按旧语言解析完毕，必须重建 Activity 才会换成新语言
                                    (context as? Activity)?.recreate()
                                }
                            }
                        )
                        if (index < languages.lastIndex) {
                            CouiSettingsDivider()
                        }
                    }
                }
            }
        }
    }
}
