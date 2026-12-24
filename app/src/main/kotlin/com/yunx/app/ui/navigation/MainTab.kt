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

package com.yunx.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import com.yunx.app.R
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.Profile
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.toImageVector

/**
 * 主页底部导航的 4 个 Tab：解析 / 账号 / 下载 / 设置。
 *
 * 图标全面接入 `miuix-icons-symbol` 可变字重符号系统（`MiuixIcons.Symbol`）：
 * 选中态 `SymbolWeights.Demibold`（500f），未选中态 `SymbolWeights.Regular`（330f）。
 * ★ [Drive] 的枚举名不改（承载云盘与视频平台账号入口），避免影响现有 `MainTab.Drive` 引用。
 * ★ 标题只存资源 id，由调用处在 Composable 中用 `stringResource` 解析，避免枚举初始化时固化语言。
 */
enum class MainTab(
    @StringRes val titleRes: Int,
    val symbol: VariableSymbol,
) {
    Resolve(R.string.tab_resolve, MiuixIcons.Symbol.Link),
    Drive(R.string.tab_account, MiuixIcons.Symbol.Profile),
    Download(R.string.tab_download, MiuixIcons.Symbol.Download),
    Settings(R.string.tab_settings, MiuixIcons.Symbol.Settings);

    /** 根据选中状态生成缓存的静态 ImageVector（供 `NavigationBarItem` / `NavigationRailItem` 使用）。 */
    @Composable
    fun iconFor(selected: Boolean): ImageVector {
        val weight = if (selected) SymbolWeights.Demibold else SymbolWeights.Regular
        return remember(symbol, weight) { symbol.toImageVector(weight = weight) }
    }
}
