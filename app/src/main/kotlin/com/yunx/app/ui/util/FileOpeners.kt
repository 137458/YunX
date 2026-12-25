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

package com.yunx.app.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.yunx.app.R
import com.yunx.app.ui.SnackbarController
import com.yunx.app.util.AppStrings
import java.io.File

/**
 * 打开已下载文件 / 安装 APK 的公共出口。
 *
 * 抽到 ui/util 是因为「下载页任务卡片」与「更新弹窗」两个入口都要用同一套
 * FileProvider 转换与未知来源权限检查，避免两处实现分叉。
 */

/** 用系统应用打开已保存的文件（下载目录为空则忽略；按真实 MIME 直连打开，无处理者再退回选择器） */
internal fun openSavedFile(context: Context, savePath: String, fileName: String = "") {
    if (savePath.isBlank()) return
    val uri = if (savePath.startsWith("content://")) {
        Uri.parse(savePath)
    } else {
        // Android 7.0+ 禁止暴露 file:// URI，必须经 FileProvider 转 content://
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(savePath))
    }
    // 必须按真实 MIME 打开：固定 "*/*" 时部分图库收到 content:// 会立即关闭；给精确类型可直接由相册/播放器接管
    val guessed = com.yunx.app.data.download.DownloadSaver.mimeOf(
        fileName.ifBlank { uri.lastPathSegment.orEmpty() }
    )
    val mime = guessed.takeIf { it != "application/octet-stream" } ?: "*/*"
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mime)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    // 先直连（相册/播放器等默认处理者），没有可用处理者再退回选择器
    val direct = runCatching { context.startActivity(intent); true }.getOrElse { false }
    if (direct) return
    runCatching {
        context.startActivity(Intent.createChooser(intent, AppStrings.get(R.string.dl_chooser_open_file)))
    }.onFailure {
        SnackbarController.show(AppStrings.get(R.string.dl_snack_cannot_open_file))
    }
}

/** 安装 APK：检查「安装未知来源应用」权限（Android 8+），ACTION_VIEW 调起系统安装器 */
internal fun installApk(context: Context, savePath: String) {
    if (savePath.isBlank()) {
        SnackbarController.show(AppStrings.get(R.string.dl_snack_file_not_exist))
        return
    }
    // Android 8+：需先授予「安装未知来源应用」
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
        !context.packageManager.canRequestPackageInstalls()
    ) {
        SnackbarController.show(AppStrings.get(R.string.dl_snack_allow_unknown_sources))
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        )
        runCatching { context.startActivity(intent) }.onFailure {
            SnackbarController.show(AppStrings.get(R.string.dl_snack_cannot_open_settings))
        }
        return
    }
    val uri = if (savePath.startsWith("content://")) {
        Uri.parse(savePath)
    } else {
        // Android 7.0+ 禁止暴露 file:// URI，必须经 FileProvider 转 content://
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(savePath))
    }
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, AppStrings.get(R.string.dl_chooser_install_app)))
    }.onFailure {
        SnackbarController.show(AppStrings.get(R.string.dl_snack_cannot_open_installer))
    }
}
