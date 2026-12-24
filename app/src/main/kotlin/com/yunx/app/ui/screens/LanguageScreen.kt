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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yunx.app.R
import com.yunx.app.ui.components.CouiSettingsDivider
import com.yunx.app.ui.components.CouiSettingsGroup
import com.yunx.app.ui.components.CouiSettingsRadioRow
import com.yunx.app.ui.components.CouiSettingsScaffold
import com.yunx.app.ui.components.couiRowPositionOf
import com.yunx.app.ui.theme.AppLanguage
import com.yunx.app.ui.theme.LocaleController

/**
 * 「语言」设置页（100% COUI-Kit 原生体系：弧线折叠大标题 + 渐进模糊顶栏 + 边缘阻尼回弹）。
 * 语言名称始终按各自原文显示，切换后立即落盘并重建 Activity。
 */
@Composable
fun LanguageScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val languages = AppLanguage.entries

    CouiSettingsScaffold(
        title = stringResource(R.string.settings_language),
        onBack = onBack,
        modifier = modifier,
    ) {
        CouiSettingsGroup(
            title = stringResource(R.string.settings_language),
            modifier = Modifier
                .padding(top = 8.dp)
                .selectableGroup(),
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
