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
import com.yunx.app.R

/**
 * 主导航图标的业务语义键。具体图形由对应皮肤 adapter 映射。
 */
enum class MainTabIcon {
    Link,
    Profile,
    Download,
    Settings;
}

/**
 * 主页底部导航的 4 个 Tab：解析 / 账号 / 下载 / 设置。
 *
 * 导航模型只保存展示文案资源和 [MainTabIcon] 语义键；组件库映射由皮肤实现持有。
 * ★ [Drive] 的枚举名不改（承载云盘与视频平台账号入口），避免影响现有 `MainTab.Drive` 引用。
 * ★ 标题只存资源 id，由调用处在 Composable 中用 `stringResource` 解析，避免枚举初始化时固化语言。
 */
enum class MainTab(
    @StringRes val titleRes: Int,
    val icon: MainTabIcon,
) {
    Resolve(R.string.tab_resolve, MainTabIcon.Link),
    Drive(R.string.tab_account, MainTabIcon.Profile),
    Download(R.string.tab_download, MainTabIcon.Download),
    Settings(R.string.tab_settings, MainTabIcon.Settings);
}
