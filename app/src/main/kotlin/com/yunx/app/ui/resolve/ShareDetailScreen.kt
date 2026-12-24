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

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import com.yunx.app.ui.components.SymbolBackIcon
import com.yunx.app.ui.components.rememberSymbolVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.Search
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.network.httpHeaders
import coil3.request.ImageRequest
import com.yunx.app.data.db.BookmarkEntity
import com.yunx.app.data.network.model.ShareFile
import com.yunx.app.data.network.model.ShareSession
import com.yunx.app.data.network.SharePlatform
import com.yunx.app.data.prefs.SettingsRepository
import com.yunx.app.R
import com.yunx.app.ui.AppSnackbarHost
import com.yunx.app.ui.components.LocalScaffoldPadding
import com.yunx.app.ui.components.ScrollToTopButton
import com.yunx.app.ui.items.MultiSelectAction
import com.yunx.app.ui.items.MultiSelectBar
import com.yunx.app.ui.preview.PreviewKind
import com.yunx.app.ui.preview.previewNetworkHeaders
import com.yunx.app.ui.preview.PreviewTypes
import com.yunx.app.ui.rememberGlobalSnackbarHostState
import com.yunx.app.ui.screens.AddToBookmarkDialog
import com.yunx.app.ui.screens.BaiduSaveSheet
import com.yunx.app.ui.screens.C139SaveSheet
import com.yunx.app.ui.screens.Pan123SaveSheet
import com.yunx.app.ui.screens.SaveToCloudSheet
import com.yunx.app.ui.screens.UCSaveSheet
import com.yunx.app.ui.screens.XunleiSaveSheet
import com.yunx.app.ui.theme.AppThemeManager
import com.yunx.app.ui.theme.SquircleShape
import com.yunx.app.ui.theme.rememberSquircleShape
import com.yunx.app.ui.viewmodel.BaiduCloudViewModel
import com.yunx.app.ui.viewmodel.C139CloudViewModel
import com.yunx.app.ui.viewmodel.Pan123CloudViewModel
import com.yunx.app.ui.viewmodel.QuarkCloudViewModel
import com.yunx.app.ui.viewmodel.ResolveViewModel
import com.yunx.app.ui.viewmodel.UCCoudViewModel
import com.yunx.app.ui.viewmodel.XunleiCloudViewModel
import com.yunx.app.util.AppStrings
import com.yunx.app.util.ByteFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import com.yunx.app.ui.components.SyncedTextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

/** 百度非会员限速阈值：>300MB 提示 */
private const val BAIDU_LIMIT_BYTES = 300L * 1024 * 1024

/**
 * 分享详情页：展示分享标题与文件列表，支持进入文件夹、点击文件获取下载直链。
 */
@Composable
fun ShareDetailScreen(
    session: ShareSession,
    files: List<ShareFile>,
    viewModel: ResolveViewModel,
    /** 夸克云盘浏览 ViewModel（转存目录选择用；与网盘页同一实例） */
    quarkCloudViewModel: QuarkCloudViewModel,
    /** 迅雷网盘云盘浏览 ViewModel（迅雷分享转存目录选择用） */
    xunleiCloudViewModel: XunleiCloudViewModel,
    /** 百度网盘云盘浏览 ViewModel（百度分享转存目录选择用） */
    baiduCloudViewModel: BaiduCloudViewModel,
    /** 139 网盘云盘浏览 ViewModel（139 分享转存目录选择用） */
    c139CloudViewModel: C139CloudViewModel,
    /** UC 网盘云盘浏览 ViewModel（UC 分享转存目录选择用） */
    ucCloudViewModel: UCCoudViewModel,
    /** 123 云盘浏览 ViewModel（123 分享转存目录选择用） */
    pan123CloudViewModel: Pan123CloudViewModel,
    scrollBehavior: ScrollBehavior,
    /** 文件列表滚动状态（由上层持有，跨目录切换保留） */
    listState: LazyListState,
    /** 各目录滚动位置记忆（key = 目录路径；由上层持有，跨目录切换保留） */
    scrollPositions: MutableMap<String, Int>,
    /** 顶部左上角返回：退出文件页回到输入页（输入框内容保留） */
    onExit: () -> Unit,
    /** 列表「返回上一级」：子目录回上级，根目录回输入页 */
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pathNames = viewModel.pathNames
    // 百度 >300MB 限速提示（解析页百度分享下载）
    val context = LocalContext.current
    val baiduSettings = remember { SettingsRepository(context) }
    var baiduLimitDismissed by remember { mutableStateOf(baiduSettings.baiduLimitHintDismissed) }
    var showBaiduLimitDialog by remember { mutableStateOf(false) }
    var pendingBaiduAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    // 「添加至收藏」弹窗
    var showAddBookmark by remember { mutableStateOf(false) }

    /** 百度分享下载前检查：>300MB 且未忽略时弹提示，确认后执行 */
    fun checkBaiduLimit(file: ShareFile, proceed: () -> Unit) {
        if (viewModel.isBaidu && !baiduLimitDismissed && file.fsize > BAIDU_LIMIT_BYTES) {
            pendingBaiduAction = proceed
            showBaiduLimitDialog = true
        } else {
            proceed()
        }
    }
    // 系统返回键：多选模式下先退出多选，否则返回上一级目录 / 根目录回输入页
    BackHandler {
        if (viewModel.multiSelectMode) viewModel.exitMultiSelect() else onBack()
    }
    // 文件列表滚动状态（由上层 ResolveScreen 持有：进入文件夹/返回时列表重建也不会丢失）
    // 搜索过滤（本地过滤当前目录文件）
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    val displayFiles = remember(files, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) files else files.filter { it.fname.contains(q, ignoreCase = true) }
    }
    // 各目录滚动位置记忆：进入文件夹/返回时按目录路径恢复，避免返回后列表回到顶部
    val currentDirKey = remember(pathNames) { pathNames.joinToString("/") }
    // 已应用过滚动位置的目录：从在线预览返回时（本页会随预览页一起离开组合）该标记随保存态恢复，
    // 于是同目录不再被这里强制拉回顶部，位置交给 listState 自己的 rememberSaveable 恢复
    var appliedDirKey by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(currentDirKey) {
        // 只有切换目录才重置滚动；无记录（如首次进入）则回到顶部
        if (appliedDirKey == currentDirKey) return@LaunchedEffect
        appliedDirKey = currentDirKey
        listState.scrollToItem(scrollPositions[currentDirKey] ?: 0)
    }
    // 多选模式：底部批量操作栏 + 处理中弹窗
    val scaffoldPadding = LocalScaffoldPadding.current
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp + scaffoldPadding.calculateTopPadding(),
                bottom = (if (viewModel.multiSelectMode) 96.dp else 16.dp) + scaffoldPadding.calculateBottomPadding()
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (viewModel.multiSelectMode) {
                            // 多选模式：取消选择
                            IconButton(onClick = { viewModel.exitMultiSelect() }) {
                                SymbolBackIcon(contentDescription = AppStrings.get(R.string.csa_cd_cancel_selection),
                                    tint = MiuixTheme.colorScheme.onSurface
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AppStrings.get(R.string.csa_selected_count, viewModel.selected.size),
                                    style = MiuixTheme.textStyles.title4,
                                    fontWeight = FontWeight.Medium,
                                    color = MiuixTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (viewModel.selected.size == displayFiles.size) AppStrings.get(R.string.csa_all_selected) else AppStrings.get(R.string.csa_click_select_more),
                                    style = MiuixTheme.textStyles.body2,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                )
                            }
                            TextButton(
                                text = if (viewModel.selected.size == displayFiles.size) AppStrings.get(R.string.csa_deselect_all) else AppStrings.get(R.string.csa_select_all),
                                onClick = { viewModel.toggleSelectAll(displayFiles) }
                            )
                        } else {
                            IconButton(onClick = onExit) {
                                SymbolBackIcon(contentDescription = AppStrings.get(R.string.csa_back),
                                    tint = MiuixTheme.colorScheme.onSurface
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.title.ifBlank { AppStrings.get(R.string.rs_share_content) },
                                    style = MiuixTheme.textStyles.title4,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MiuixTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (searchQuery.isBlank()) AppStrings.getQuantity(R.plurals.csa_total_count, files.size, files.size)
                                    else AppStrings.get(R.string.csa_match_count, displayFiles.size, files.size),
                                    style = MiuixTheme.textStyles.body2,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                )
                            }
                            IconButton(onClick = { showAddBookmark = true }) {
                                Icon(
                                    imageVector = Icons.Outlined.BookmarkAdd,
                                    contentDescription = AppStrings.get(R.string.rs_add_to_bookmark),
                                    tint = MiuixTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { showSearch = !showSearch }) {
                                Icon(
                                    imageVector = rememberSymbolVector(MiuixIcons.Symbol.Search),
                                    contentDescription = if (showSearch) AppStrings.get(R.string.csa_cd_close_search) else AppStrings.get(R.string.csa_cd_search_files),
                                    tint = if (showSearch) {
                                        MiuixTheme.colorScheme.primary
                                    } else {
                                        MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    }
                                )
                            }
                        }
                    }
                    // 可点击面包屑（多选模式下隐藏）
                    if (!viewModel.multiSelectMode) {
                        CrumbBar(
                            rootTitle = session.title.ifBlank { AppStrings.get(R.string.rs_share_content) },
                            pathNames = pathNames,
                            onNavigate = { level ->
                                scrollPositions[currentDirKey] = listState.firstVisibleItemIndex
                                viewModel.navigateToLevel(level)
                            }
                        )
                    }
                    // 搜索框（点击放大镜展开；与面包屑保持间距 + 展开/收起动画）
                    AnimatedVisibility(
                        visible = showSearch && !viewModel.multiSelectMode,
                        enter = expandVertically(tween(180)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(140)) + fadeOut(tween(120))
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            SyncedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = AppStrings.get(R.string.csa_search_current_dir),
                                useLabelAsPlaceholder = true,
                                leadingIcon = {
                                    Icon(
                                        imageVector = rememberSymbolVector(MiuixIcons.Symbol.Search),
                                        contentDescription = null,
                                        tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                },
                                trailingIcon = if (searchQuery.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(
                                                imageVector = rememberSymbolVector(MiuixIcons.Symbol.Close1),
                                                contentDescription = AppStrings.get(R.string.csa_cd_clear_search),
                                                tint = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                            )
                                        }
                                    }
                                } else null,
                                singleLine = true
                            )
                        }
                    }
                    // 游客模式提示（未登录也能浏览分享列表；见 AGENTS.md §3.19）
                    if (viewModel.isGuest) {
                        Spacer(modifier = Modifier.height(10.dp))
                        GuestBrowseNotice(viewModel.sharePlatform)
                    }
                }
            }

            // 返回上一级（单独列表项；根目录时不显示）
            if (pathNames.isNotEmpty()) {
                item {
                    BackToParentItem(onClick = {
                        // 记录当前目录滚动位置，返回上级后恢复上级位置
                        scrollPositions[currentDirKey] = listState.firstVisibleItemIndex
                        onBack()
                    })
                }
            }

            if (displayFiles.isEmpty()) {
                item {
                    Text(
                        text = if (files.isEmpty()) AppStrings.get(R.string.csa_dir_empty) else AppStrings.get(R.string.csa_no_match_files, searchQuery.trim()),
                        style = MiuixTheme.textStyles.body1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // contentType 按类型区分：目录与文件混排时 Compose 只复用同类型 slot，避免布局抖动
            items(
                items = displayFiles,
                key = { it.fid },
                contentType = { if (it.isdir) "dir" else "file" }
            ) { file ->
                ShareFileRow(
                    file = file,
                    onClick = {
                        if (viewModel.multiSelectMode) {
                            viewModel.toggleSelect(file)
                        } else if (file.isdir) {
                            // 记录当前目录滚动位置，进入子目录后恢复子目录位置
                            scrollPositions[currentDirKey] = listState.firstVisibleItemIndex
                            viewModel.openFolder(file)
                        } else {
                            checkBaiduLimit(file) { viewModel.fetchDownloadLink(file) }
                        }
                    },
                    // 在线预览：仅「可预览类型且非目录」才给入口（可见性统一由 PreviewTypes 判断）
                    onPreview = if (!file.isdir && PreviewTypes.kindOf(file.fname) != null) {
                        { viewModel.openPreview(file) }
                    } else {
                        null
                    },
                    // 仅夸克分享显示转存按钮（多选时隐藏）
                    onSave = if (!viewModel.multiSelectMode && viewModel.canSave) {
                        { viewModel.requestSave(file) }
                    } else {
                        null
                    },
                    onLongClick = if (!viewModel.multiSelectMode) {
                        { viewModel.enterMultiSelect(file) }
                    } else {
                        null
                    },
                    selected = viewModel.selected.contains(file),
                    showCheckbox = viewModel.multiSelectMode
                )
            }
        }

        // 返回顶部按钮（上滑离开顶部后显示；多选模式下上移避开底部批量栏）
        ScrollToTopButton(
            listState = listState,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 16.dp,
                    bottom = if (viewModel.multiSelectMode) 104.dp else 16.dp
                )
        )

        // 多选模式：底部批量操作栏（转存/下载）
        if (viewModel.multiSelectMode) {
            MultiSelectBar(
                busy = viewModel.isSaving || viewModel.batchProgress != null,
                actions = buildList {
                    // 转存仅夸克分享支持
                    if (viewModel.canSave) {
                        add(
                            MultiSelectAction(AppStrings.get(R.string.rs_transfer), Icons.Outlined.SaveAlt, MiuixTheme.colorScheme.primary) {
                                viewModel.batchSaveToCloud()
                            }
                        )
                    }
                    add(
                        MultiSelectAction(AppStrings.get(R.string.csa_download), rememberSymbolVector(MiuixIcons.Symbol.Download), MiuixTheme.colorScheme.primary) {
                            // 百度批量下载：选中项含 >300MB 文件时先弹限速提示
                            val hasBig = viewModel.selected.any { it.fsize > BAIDU_LIMIT_BYTES }
                            if (viewModel.isBaidu && !baiduLimitDismissed && hasBig) {
                                pendingBaiduAction = { viewModel.batchDownload() }
                                showBaiduLimitDialog = true
                            } else {
                                viewModel.batchDownload()
                            }
                        }
                    )
                }
            )
        }
    }

    // 百度 >300MB 限速提示弹窗（解析页百度分享下载，可勾选不再显示）
    if (showBaiduLimitDialog) {
        var neverShow by remember { mutableStateOf(baiduLimitDismissed) }
        WindowDialog(
            show = showBaiduLimitDialog,
            onDismissRequest = { showBaiduLimitDialog = false },
            title = AppStrings.get(R.string.csa_baidu_limit_title)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = AppStrings.get(R.string.csa_baidu_limit_message),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { neverShow = !neverShow }
                ) {
                    Checkbox(
                        state = ToggleableState(neverShow),
                        onClick = { neverShow = !neverShow }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.get(R.string.csa_do_not_show_again),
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
                    TextButton(
                        text = AppStrings.get(R.string.csa_cancel),
                        onClick = { showBaiduLimitDialog = false },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            showBaiduLimitDialog = false
                            baiduSettings.baiduLimitHintDismissed = neverShow
                            baiduLimitDismissed = neverShow
                            pendingBaiduAction?.invoke()
                            pendingBaiduAction = null
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColorsPrimary()
                    ) {
                        Text(AppStrings.get(R.string.csa_continue_download), style = MiuixTheme.textStyles.button)
                    }
                }
            }
            AppSnackbarHost(rememberGlobalSnackbarHostState())
        }
    }

    // 批量处理中：加载弹窗（批量下载显示获取进度，如 "正在获取下载链接 2/5"；可中断）
    if (viewModel.isBatchWorking) {
        WindowDialog(
            show = viewModel.isBatchWorking,
            onDismissRequest = { },
            title = AppStrings.get(R.string.rs_batch_processing)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    InfiniteProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MiuixTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = viewModel.batchProgress?.let { AppStrings.get(R.string.rs_fetching_link_progress, it) }
                            ?: AppStrings.get(R.string.rs_batch_processing_wait),
                        style = MiuixTheme.textStyles.body1,
                        color = MiuixTheme.colorScheme.onSurface
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        text = AppStrings.get(R.string.csa_interrupt),
                        onClick = { viewModel.cancelBatch() },
                        colors = ButtonDefaults.textButtonColors(
                            color = MiuixTheme.colorScheme.error
                        )
                    )
                }
            }
            AppSnackbarHost(rememberGlobalSnackbarHostState())
        }
    }

    // 添加至收藏弹窗（当前分享链接，支持自定义标题与分类）
    if (showAddBookmark) {
        AddToBookmarkDialog(
            title = session.title.ifBlank { AppStrings.get(R.string.rs_share_content) },
            initialCategory = BookmarkEntity.DEFAULT_CATEGORY,
            categories = BookmarkEntity.PRESET_CATEGORIES,
            onConfirm = { title, category ->
                showAddBookmark = false
                viewModel.addCurrentToBookmark(title, category)
            },
            onDismiss = { showAddBookmark = false }
        )
    }

    // 转存弹窗：浏览网盘目录并保存（单文件转存；夸克/迅雷/百度按平台选目录选择器）
    if (viewModel.saveTarget != null) {
        when {
            viewModel.isSaveXunlei -> XunleiSaveSheet(
                resolveViewModel = viewModel,
                cloudViewModel = xunleiCloudViewModel,
                onDismiss = { viewModel.dismissSave() }
            )
            viewModel.isSaveBaidu -> BaiduSaveSheet(
                resolveViewModel = viewModel,
                cloudViewModel = baiduCloudViewModel,
                onDismiss = { viewModel.dismissSave() }
            )
            viewModel.isSaveC139 -> C139SaveSheet(
                resolveViewModel = viewModel,
                cloudViewModel = c139CloudViewModel,
                onDismiss = { viewModel.dismissSave() }
            )
            viewModel.isSaveUC -> UCSaveSheet(
                resolveViewModel = viewModel,
                cloudViewModel = ucCloudViewModel,
                onDismiss = { viewModel.dismissSave() }
            )
            viewModel.isSavePan123 -> Pan123SaveSheet(
                resolveViewModel = viewModel,
                cloudViewModel = pan123CloudViewModel,
                onDismiss = { viewModel.dismissSave() }
            )
            else -> SaveToCloudSheet(
                resolveViewModel = viewModel,
                cloudViewModel = quarkCloudViewModel,
                onDismiss = { viewModel.dismissSave() }
            )
        }
    }
}

/**
 * 游客模式提示条：未登录也能浏览分享列表（7 个网盘的列表接口都允许匿名）。
 * 夸克/UC 还能直接下载（夸克约 50MB 以内的小文件、UC 不限大小），其余平台下载与 7 平台转存都要登录
 * —— 见 AGENTS.md §3.19。
 */
@Composable
private fun GuestBrowseNotice(platform: SharePlatform) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = rememberSquircleShape(12.dp),
        color = MiuixTheme.colorScheme.surfaceContainerHighest
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MiuixTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when (platform) {
                    SharePlatform.QUARK ->
                        AppStrings.get(R.string.rs_guest_notice_quark)
                    SharePlatform.UC ->
                        AppStrings.get(R.string.rs_guest_notice_uc)
                    else ->
                        AppStrings.get(R.string.rs_guest_notice_default)
                },
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }
    }
}

@Composable
internal fun BackToParentItem(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.ArrowUpward,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MiuixTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = AppStrings.get(R.string.rs_go_up),
                style = MiuixTheme.textStyles.body1,
                color = MiuixTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * 可点击面包屑：根标题 > 目录1 > 目录2。
 * 非当前层可点击回退到对应目录；当前层高亮（文件夹图标 + 主题色）。
 * 横向滚动并自动定位到当前层。
 */
@Composable
internal fun CrumbBar(
    rootTitle: String,
    pathNames: List<String>,
    onNavigate: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val crumbs = buildList {
        add(rootTitle.ifBlank { AppStrings.get(R.string.csa_root_dir) })
        pathNames.forEach { add(it) }
    }
    val scroll = rememberScrollState()
    LaunchedEffect(crumbs.size, crumbs.lastOrNull()) {
        scroll.scrollTo(scroll.maxValue)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scroll)
            .padding(start = 8.dp, top = 4.dp)
    ) {
        crumbs.forEachIndexed { i, name ->
            val isLast = i == crumbs.size - 1
            if (!isLast) {
                // 可点击层级：点击回退到该目录
                Text(
                    text = name,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    modifier = Modifier
                        .clickable { onNavigate(i) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MiuixTheme.colorScheme.outline
                )
            } else {
                // 当前层：高亮 + 文件夹图标（不可点）
                Icon(
                    imageVector = Icons.Outlined.FolderOpen,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MiuixTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = name,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ShareFileRow(
    file: ShareFile,
    onClick: () -> Unit,
    /** 非空时行尾显示「转存」按钮 */
    onSave: (() -> Unit)? = null,
    /** 非空时行尾显示「更多」按钮（打开文件操作菜单） */
    onMore: (() -> Unit)? = null,
    /** 非空时行尾显示「预览」按钮（在线预览；可见性由调用方用 PreviewTypes 判断） */
    onPreview: (() -> Unit)? = null,
    /** 长按进入多选（多选模式下为 null） */
    onLongClick: (() -> Unit)? = null,
    /** 多选模式：是否选中 */
    selected: Boolean = false,
    /** 是否显示行首复选框（仅多选模式列表传 true；移动/转存等选择器不显示） */
    showCheckbox: Boolean = false,
    /** 列表项动画等（调用方传入 Modifier.animateItem()） */
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        onLongPress = onLongClick,
        colors = if (selected) {
            CardDefaults.defaultColors(
                color = MiuixTheme.colorScheme.primaryContainer
            )
        } else {
            CardDefaults.defaultColors()
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 多选模式：行首复选框（仅多选列表显示）
            if (showCheckbox) {
                Checkbox(
                    state = ToggleableState(selected),
                    onClick = onClick
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            // 行首图标 / 缩略图（见 FileLeadingIcon）
            FileLeadingIcon(file = file)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                // 文件名过长时省略号截断。
                // 不用 basicMarquee：每个可见行常驻动画会让长目录滚动时全部行持续重绘。
                Text(
                    text = file.fname,
                    style = MiuixTheme.textStyles.body1,
                    color = if (selected) MiuixTheme.colorScheme.onPrimaryContainer else MiuixTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                // 副标题行：文件夹/大小 + 修改时间（同一行展示）
                Text(
                    text = buildString {
                        append(if (file.isdir) AppStrings.get(R.string.csa_label_folder) else ByteFormat.size(file.fsize))
                        val time = formatModifyTime(file.modifyTime)
                        if (time.isNotBlank()) {
                            append("  ·  ")
                            append(time)
                        }
                    },
                    style = MiuixTheme.textStyles.body2,
                    color = if (selected) MiuixTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onPreview != null) {
                IconButton(onClick = onPreview, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = AppStrings.get(R.string.rs_preview),
                        modifier = Modifier.size(18.dp),
                        tint = if (selected) MiuixTheme.colorScheme.onPrimaryContainer else MiuixTheme.colorScheme.onSurfaceVariantActions
                    )
                }
            }
            if (onSave != null) {
                // Miuix 的 IconButton 不会自动扩展命中区（javap 确认无 minimumInteractiveComponentSize），
                // 36dp 会低于 48dp 无障碍下限，这里显式给足
                IconButton(onClick = onSave, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.SaveAlt,
                        contentDescription = AppStrings.get(R.string.rs_transfer),
                        modifier = Modifier.size(18.dp),
                        tint = if (selected) MiuixTheme.colorScheme.onPrimaryContainer else MiuixTheme.colorScheme.primary
                    )
                }
            }
            if (onMore != null) {
                IconButton(onClick = onMore, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = rememberSymbolVector(MiuixIcons.Symbol.More),
                        contentDescription = AppStrings.get(R.string.csb_drive_more),
                        modifier = Modifier.size(18.dp),
                        tint = if (selected) MiuixTheme.colorScheme.onPrimaryContainer else MiuixTheme.colorScheme.onSurfaceVariantActions
                    )
                }
            }
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = if (selected) MiuixTheme.colorScheme.onPrimaryContainer else MiuixTheme.colorScheme.outline
            )
        }
    }
}

/**
 * 列表行行首：有缩略图就画小图，否则画文件图标。
 *
 * ★ 缩略图信息（地址 + 请求头）由列表接口随条目一起给出（`FileThumbnail`），这里不需要接触账号凭证；
 *   开关在「设置 → 通用 → 列表缩略图」，关掉后**一个取图请求都不发**（不是画完再藏起来）。
 *
 * 为什么把文件图标垫在缩略图下面：Coil 加载失败时什么都不画，占位图标自然成了兜底 ——
 * 不必再维护一份 error painter，也不会出现「空框」；加载过程中同样露着图标，列表不会一行行跳变。
 */
@Composable
private fun FileLeadingIcon(file: ShareFile) {
    val thumbnail = file.thumbnail?.takeIf {
        !file.isdir &&
            AppThemeManager.cloudThumbnails &&
            // 只给图片：视频/文档的缩略图各家给得并不一致，先不放开
            PreviewTypes.kindOf(file.fname) == PreviewKind.IMAGE
    }
    if (thumbnail == null) {
        FileIconBadge(file = file)
        return
    }
    val context = LocalContext.current
    val request = remember(thumbnail.url, thumbnail.headers) {
        ImageRequest.Builder(context)
            .data(thumbnail.url)
            .httpHeaders(previewNetworkHeaders(thumbnail.headers))
            .build()
    }
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(rememberSquircleShape(9.dp))
            .background(MiuixTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.InsertDriveFile,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.4f)
        )
        AsyncImage(
            model = request,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

/** 行首圆形图标（文件夹 / 没有缩略图的文件）：网盘页、解析页与移动/转存选择器共用同一形态 */
@Composable
private fun FileIconBadge(file: ShareFile) {
    Surface(
        modifier = Modifier.size(40.dp),
        shape = CircleShape,
        color = if (file.isdir) {
            MiuixTheme.colorScheme.secondaryContainer
        } else {
            MiuixTheme.colorScheme.surfaceContainerHighest
        }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (file.isdir) Icons.Outlined.Folder else Icons.AutoMirrored.Outlined.InsertDriveFile,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (file.isdir) {
                    MiuixTheme.colorScheme.onSecondaryContainer
                } else {
                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                }
            )
        }
    }
}

/**
 * 各网盘返回的时间字段格式不统一，统一解析为毫秒时间戳；无法识别返回 null。
 * 已覆盖：
 * - 夸克 / UC：`updated_at` / `modify_time` —— 13 位毫秒时间戳
 * - 百度：`server_mtime` —— 10 位秒级时间戳
 * - 迅雷：`modified_time` —— ISO 8601（带时区偏移或 Z）
 * - 139：云盘 `updatedAt` ISO 8601；分享 `udTime`/`ctTime` 可能为 yyyyMMddHHmmss
 * - 123：`UpdateAt` —— ISO 8601 或 "yyyy-MM-dd HH:mm:ss"
 */
private fun parseModifyTimeMillis(raw: String): Long? {
    val s = raw.trim()
    if (s.isEmpty()) return null

    // 1) 纯数字：时间戳（13 位毫秒 / 10 位秒）或紧凑日期串 yyyyMMddHHmmss
    if (s.all(Char::isDigit)) {
        return when (s.length) {
            13 -> s.toLongOrNull()
            10 -> s.toLongOrNull()?.times(1000L)
            14 -> runCatching {
                SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).apply {
                    isLenient = false
                }.parse(s)?.time
            }.getOrNull()
            // 其余长度按数值大小推断秒/毫秒（阈值≈1973 年的毫秒值）
            else -> s.toLongOrNull()?.let { if (it > 100_000_000_000L) it else it * 1000L }
        }
    }

    // 2) 文本时间：先剥离时区后缀，再按「长 → 短」模式尝试解析
    //    （不用 SimpleDateFormat 的 XXX 模式，它要求 API 24+）
    var work = s.replace('T', ' ')
    var tz: TimeZone? = null
    if (work.endsWith("Z", ignoreCase = true)) {
        tz = TimeZone.getTimeZone("UTC")
        work = work.dropLast(1)
    } else {
        val m = Regex("([+-]\\d{2}:?\\d{2})$").find(work)
        if (m != null) {
            tz = TimeZone.getTimeZone("GMT${m.groupValues[1]}")
            work = work.removeRange(m.range)
        }
    }
    // 去掉毫秒小数部分
    val body = work.trim().substringBefore('.')
    val zone: TimeZone? = tz

    val patterns = listOf(
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd HH:mm",
        "yyyy/MM/dd HH:mm:ss",
        "yyyy-MM-dd",
        "yyyy/MM/dd"
    )
    for (p in patterns) {
        val fmt = SimpleDateFormat(p, Locale.getDefault())
        fmt.isLenient = false
        if (zone != null) fmt.timeZone = zone
        runCatching { fmt.parse(body) }.getOrNull()?.let { return it.time }
    }
    return null
}

/**
 * 文件修改时间展示（列表副标题用，尽量紧凑）：
 * 今年内 → "MM-dd HH:mm"；跨年 → "yyyy-MM-dd"；无法解析 → 空串（调用方据此隐藏）。
 */
internal fun formatModifyTime(raw: String): String {
    val millis = parseModifyTimeMillis(raw) ?: return ""
    if (millis <= 0) return ""
    val cal = Calendar.getInstance()
    val currentYear = cal.get(Calendar.YEAR)
    cal.timeInMillis = millis
    val pattern = if (cal.get(Calendar.YEAR) == currentYear) "MM-dd HH:mm" else "yyyy-MM-dd"
    return runCatching {
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(millis))
    }.getOrDefault("")
}
