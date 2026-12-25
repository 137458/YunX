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

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunx.app.R
import com.yunx.app.data.network.BaiduP2pSpec
import com.yunx.app.data.network.model.DownloadLink
import com.yunx.app.ui.SnackbarController
import com.yunx.app.ui.components.FileNameText
import com.yunx.app.ui.components.GlassOverlayDialog
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.ui.components.rememberSymbolVector
import com.yunx.app.util.AppStrings
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * 下载直链弹窗（常驻型 Miuix GlassOverlayDialog）：
 * 展示文件名（统一走 [FileNameText]）与直链（支持长按与按钮复制），支持「开始下载」（分片多线程下载）。
 * 点「关闭」或弹窗外关闭 = 放弃下载，由上层清理临时转存。
 */
@Composable
fun DownloadLinkDialog(
    link: DownloadLink,
    onDownload: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    show: Boolean = true,
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val isP2p = BaiduP2pSpec.isP2p(link.downloadUrl)

    GlassOverlayDialog(
        show = show,
        onDismissRequest = onDismiss,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 长文件名统一通过 FileNameText 展示（遵循跑马灯 / 多行设置）
            FileNameText(
                text = link.filename,
                modifier = Modifier.fillMaxWidth(),
                style = MiuixTheme.textStyles.title4,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isP2p) {
                        AppStrings.get(R.string.sh_baidu_p2p_task_generated)
                    } else {
                        AppStrings.get(R.string.sh_direct_link_generated)
                    },
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
                if (isP2p) {
                    Text(
                        text = AppStrings.get(R.string.sh_baidu_p2p_task_description),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        insideMargin = PaddingValues(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = link.downloadUrl,
                                modifier = Modifier
                                    .weight(1f)
                                    // 长按复制保留为快捷方式，但不再是唯一入口
                                    .combinedClickable(
                                        onClick = {},
                                        onLongClickLabel = AppStrings.get(R.string.sh_copy_download_link),
                                        onLongClick = {
                                            haptics.tick()
                                            copyToClipboard(context, link.downloadUrl)
                                            SnackbarController.show(AppStrings.get(R.string.sh_download_link_copied))
                                        }
                                    ),
                                style = MiuixTheme.textStyles.body2.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                ),
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )
                            // 显式复制按钮：保证 TalkBack 用户也能复制（长按手势对读屏不可达）
                            IconButton(
                                onClick = {
                                    haptics.tick()
                                    copyToClipboard(context, link.downloadUrl)
                                    SnackbarController.show(AppStrings.get(R.string.sh_download_link_copied))
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = rememberSymbolVector(MiuixIcons.Symbol.Copy),
                                    contentDescription = AppStrings.get(R.string.sh_copy_download_link),
                                    tint = MiuixTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                Text(
                    text = AppStrings.get(R.string.dl_link_save_hint),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassDialogButton(
                    onClick = onDismiss,
                    role = GlassDialogButtonRole.Normal,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.em_log_disabled), style = MiuixTheme.textStyles.button)
                }
                GlassDialogButton(
                    onClick = {
                        haptics.tick()
                        onDownload()
                    },
                    role = GlassDialogButtonRole.Primary,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = rememberSymbolVector(MiuixIcons.Symbol.Download),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MiuixTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(AppStrings.get(R.string.dl_start_download), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("download_url", text))
}
