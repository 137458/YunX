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

package com.yunx.app.ui.resolve

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yunx.app.data.network.model.ShareFile
import com.yunx.app.R
import com.yunx.app.ui.components.FileNameText
import com.yunx.app.ui.components.OperationSheet
import com.yunx.app.ui.components.rememberOperationSheetState
import com.yunx.app.ui.components.rememberSymbolVector
import com.yunx.app.ui.theme.effectsDefault
import com.yunx.app.ui.theme.effectsFast
import com.yunx.app.ui.theme.SquircleShape
import com.yunx.app.ui.theme.rememberSquircleShape
import com.yunx.app.util.AppStrings
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.Folder
import top.yukonga.miuix.kmp.icon.symbol.Save
import top.yukonga.miuix.kmp.icon.symbol.Show
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 解析页文件操作弹窗内的步骤：主菜单 / 转存目录选择 */
private enum class ResolveActionStep { MENU, SAVE }

/**
 * 解析页文件操作弹窗（点击文件行打开；文件夹行由行尾「更多」按钮打开）。
 *
 * 与网盘页的文件操作弹窗（[com.yunx.app.ui.drive.CloudDriveBrowser] 内）保持同一形态与过渡：
 * 同为底部操作抽屉（外壳 [OperationSheet]）+ 顶部文件信息（[FileSheetHeader]）+ [ActionItem] 操作项，
 * 区别只在可做的事 —— 分享里的文件不属于自己，没有分享/移动/重命名/删除。
 *
 * 过渡：
 * - 「转存」是**本弹窗内的第二级步骤**（与网盘页的「移动到」完全一致）：内容淡入淡出切换，
 *   不再关掉弹窗另开一个转存弹窗；返回箭头回到主菜单。
 * - 下载类动作没有第二级内容（下载链接弹窗是独立弹窗），先把弹窗滑下去
 *   （`sheetState.hide()`）再执行，避免两个弹窗叠在一起。
 */
@Composable
internal fun ResolveFileActionSheet(
    file: ShareFile,
    /** 当前分享是否支持转存（GitHub 分享没有转存）；false 时只显示下载 */
    canSave: Boolean,
    /** 转存进行中：期间不允许下滑关闭、也不允许返回菜单（与网盘页的 operating 一致） */
    saving: Boolean,
    /** 文件：获取下载链接并下载；文件夹不会走到这里 */
    onDownload: () -> Unit,
    /**
     * 文件：在线预览（免下载直接查看图片/视频/音频/文本）。
     * null = 不显示该项 —— 可见性（能否预览）由调用方用 `PreviewTypes.kindOf` 判断好再传进来，
     * 本弹窗不重复维护一份扩展名列表。
     */
    onPreview: (() -> Unit)? = null,
    /** 文件夹：递归下载整个文件夹 */
    onDownloadFolder: () -> Unit,
    /** 点「转存」时准备转存状态（`ResolveViewModel.requestSave`），随后切到转存步骤 */
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    /** 「转存」步骤内容（六大平台的目录选择器，共用 `SaveStepScaffold`）；onBack 回菜单，onDone 关闭弹窗 */
    saveStep: @Composable (onBack: () -> Unit, onDone: () -> Unit) -> Unit
) {
    var step by remember { mutableStateOf(ResolveActionStep.MENU) }

    val sheetState = rememberOperationSheetState(saving)
    val scope = rememberCoroutineScope()

    /** 先播放退场动画再执行动作（动作里会关掉本弹窗，故不能直接调 onDismiss） */
    fun act(action: () -> Unit) {
        scope.launch {
            sheetState.hide()
            action()
        }
    }

    OperationSheet(
        busy = saving,
        onDismiss = onDismiss,
        sheetState = sheetState,
    ) {
        // 步骤切换统一带过渡（与网盘页文件操作弹窗的菜单→移动到/分享 一致）
        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn(effectsDefault()) togetherWith fadeOut(effectsFast()) },
            label = "resolveActionStep"
        ) { current ->
            when (current) {
                ResolveActionStep.MENU -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 32.dp)
                ) {
                    // 顶部：图标 + 文件名 + 类型（与网盘页文件操作弹窗同一组件，观感一致）
                    FileSheetHeader(file = file)

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))

                    // 操作项：文件夹是「下载文件夹」，文件是「下载」（取链 → 下载链接弹窗 → 开始下载）
                    if (file.isdir) {
                        ActionItem(
                            icon = rememberSymbolVector(MiuixIcons.Symbol.Download),
                            title = AppStrings.get(R.string.csa_download_folder),
                            desc = AppStrings.get(R.string.csa_action_download_folder_desc),
                            tint = MiuixTheme.colorScheme.primary,
                            onClick = { act(onDownloadFolder) }
                        )
                    } else {
                        ActionItem(
                            icon = rememberSymbolVector(MiuixIcons.Symbol.Download),
                            title = AppStrings.get(R.string.csa_download),
                            desc = AppStrings.get(R.string.sh_download_desc),
                            tint = MiuixTheme.colorScheme.primary,
                            onClick = { act(onDownload) }
                        )
                    }

                    // 在线预览：仅文件、且调用方判定为可预览类型时显示（放在「下载」之后、「转存」之前）
                    if (!file.isdir && onPreview != null) {
                        ActionItem(
                            icon = rememberSymbolVector(MiuixIcons.Symbol.Show),
                            title = AppStrings.get(R.string.csa_online_preview),
                            desc = AppStrings.get(R.string.csa_action_preview_desc),
                            tint = MiuixTheme.colorScheme.primary,
                            onClick = { act(onPreview) }
                        )
                    }

                    if (canSave) {
                        ActionItem(
                            icon = rememberSymbolVector(MiuixIcons.Symbol.Save),
                            title = AppStrings.get(R.string.rs_transfer),
                            desc = if (file.isdir) AppStrings.get(R.string.sh_save_folder_desc) else AppStrings.get(R.string.sh_save_file_desc),
                            tint = MiuixTheme.colorScheme.primary,
                            // 不关弹窗：先准备转存状态，再切到转存步骤（内容淡入）
                            onClick = {
                                onSave()
                                step = ResolveActionStep.SAVE
                            }
                        )
                    }
                }

                // 转存步骤：转存中不允许返回菜单（返回后进度提示会随内容一起消失）
                ResolveActionStep.SAVE -> saveStep(
                    { if (!saving) step = ResolveActionStep.MENU },
                    onDismiss
                )
            }
        }
    }
}

@Composable
internal fun ActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = rememberSquircleShape(10.dp),
            color = tint.copy(alpha = 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MiuixTheme.textStyles.body1, fontWeight = FontWeight.Medium)
            Text(
                text = desc,
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }
    }
}

@Composable
internal fun FileSheetHeader(file: ShareFile) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = rememberSquircleShape(12.dp),
            color = MiuixTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = rememberSymbolVector(
                        if (file.isdir) MiuixIcons.Symbol.Folder else MiuixIcons.Symbol.Download
                    ),
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            FileNameText(
                text = file.fname,
                style = MiuixTheme.textStyles.body1,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = if (file.isdir) AppStrings.get(R.string.csa_label_folder) else AppStrings.get(R.string.csa_label_file),
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }
    }
}
