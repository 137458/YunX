/*
 * YunX (云析) - A network drive share-link parser and high-speed downloader for Android.
 * Copyright (C) 2026 CYQawa
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.yunx.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.itos.coui.icons.CouiIcons
import top.yukonga.miuix.kmp.symbol.VariableSymbol

/**
 * 将 Miuix 可变字重符号的语义名称映射到 COUI 图标。
 *
 * 该函数只位于跨皮肤图标接缝：COUI 页面不会渲染 Miuix 的字形，未知符号也会
 * 回退到 COUI 信息图标而不是把另一套图标库偷偷带进 COUI 皮肤。
 */
@Composable
internal fun couiVectorForSymbol(symbol: VariableSymbol): ImageVector = when (symbol.name) {
    "Back" -> CouiIcons.Outlined.Back
    "Next", "ChevronForward" -> CouiIcons.Outlined.Next
    "Close1", "Close" -> CouiIcons.Outlined.Close
    "Add" -> CouiIcons.Outlined.Add
    "Search" -> CouiIcons.Outlined.Search
    "More" -> CouiIcons.Outlined.More
    "Delete" -> CouiIcons.Outlined.Delete
    "Favorites", "Favorite" -> CouiIcons.Outlined.Favorite
    "Info", "Error1" -> CouiIcons.Outlined.Info
    "Edit", "Theme" -> CouiIcons.Outlined.Pen
    "Share" -> CouiIcons.Outlined.Share
    "Gift" -> CouiIcons.Outlined.Gift
    "Phone" -> CouiIcons.Filled.Phone
    "Lock", "PrivacySecurity" -> CouiIcons.Filled.Lock
    "Download", "Save", "MoveFile", "UploadCloud" -> CouiIcons.Filled.Transfer
    "Play" -> CouiIcons.Filled.Next
    // COUI alpha2 没有这些同名资源，避免用关闭或前进箭头冒充原动作。
    "Pause" -> CouiIcons.Filled.Transfer
    "Refresh" -> CouiIcons.Outlined.Info
    "Copy", "Paste" -> CouiIcons.Filled.ScanDocument
    "Document", "HtmlViewer" -> CouiIcons.Filled.ScanDocument
    "Folder", "FolderFill", "AddFolder" -> CouiIcons.Filled.CloudData
    "CloudFill", "AllSdCardData" -> CouiIcons.Filled.CloudData
    "Settings" -> CouiIcons.Filled.Setting
    "NotificationReminders", "Notifications" -> CouiIcons.Filled.Bell
    "Profile" -> CouiIcons.Filled.UserCircle
    "Ok", "SelectAll", "MarkAllAsRead" -> CouiIcons.Filled.Info
    "Show" -> CouiIcons.Outlined.Info
    "Hide" -> CouiIcons.Filled.Lock
    "PageUp" -> CouiIcons.Outlined.Info
    else -> CouiIcons.Outlined.Info
}
