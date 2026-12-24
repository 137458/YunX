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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.yunx.app.ui.components.SymbolBackIcon
import com.yunx.app.ui.components.rememberSymbolVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.AddFolder
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Folder
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.UploadCloud
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yunx.app.data.network.model.ShareFile
import com.yunx.app.R
import com.yunx.app.ui.components.EmptyState
import com.yunx.app.ui.components.GlassOverlayDialog
import com.yunx.app.ui.components.LocalBlurBackdrop
import com.yunx.app.ui.components.LocalScaffoldPadding
import com.yunx.app.ui.components.OperationSheet
import com.yunx.app.ui.components.ScrollToTopButton
import com.yunx.app.ui.components.SyncedGlassTextField
import com.yunx.app.ui.components.SyncedTextField
import com.yunx.app.ui.components.blurBackdropSource
import com.yunx.app.ui.components.rememberBlurBackdrop
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.ui.drive.CloudStepHeader as CloudStepHeader
import com.yunx.app.ui.drive.DrivePickerErrorPane as DrivePickerErrorPane
import com.yunx.app.ui.items.MultiSelectAction
import com.yunx.app.ui.items.MultiSelectBar
import com.yunx.app.ui.resolve.BackToParentItem
import com.yunx.app.ui.resolve.ShareFileRow
import com.yunx.app.ui.theme.rememberSquircleShape
import com.yunx.app.util.AppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.BreadcrumbBar
import top.yukonga.miuix.kmp.basic.BreadcrumbItem
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.rememberPullToRefreshState
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic
// CloudStepHeader / DrivePickerErrorPane 已下沉为 ui/drive 通用件；
// 此处别名引入，保持同包调用点（CloudDriveScreen.kt）不变

/**
 * 6 大云盘通用内容骨架：
 * - 面包屑导航（BreadcrumbBar）
 * - 多选控制条（MultiSelectBar）
 * - 下拉刷新（PullToRefresh）
 * - 列表消费 LocalScaffoldPadding
 * - 返回顶部按钮（ScrollToTopButton）
 * - 目录级滚动位置保存与恢复
 */
@Composable
internal fun CloudDriveScaffold(
    driveTitle: String,
    files: List<ShareFile>,
    pathNames: List<String>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    multiSelectMode: Boolean,
    selectedFiles: Set<ShareFile>,
    scrollBehavior: ScrollBehavior,
    onExit: () -> Unit,
    onBackToParent: () -> Unit,
    onNavigateToLevel: (Int) -> Unit,
    onToggleSelectAll: (List<ShareFile>) -> Unit,
    onExitMultiSelect: () -> Unit,
    onFileClick: (ShareFile) -> Unit,
    onFileMoreClick: ((ShareFile) -> Unit)? = null,
    onFileLongClick: ((ShareFile) -> Unit)? = null,
    multiSelectActions: List<MultiSelectAction>,
    /** 批量操作执行中：禁用多选工具栏按钮，防止连点重复入队 */
    multiSelectBusy: Boolean = false,
    /** 点「+」→「新建文件夹」；与 [onUploadFile] 同为 null 时不显示「+」入口 */
    onCreateFolder: ((String) -> Unit)? = null,
    /** 点「+」→「上传文件」（选文件器由调用方弹，选中后回调）；null 时该项不显示 */
    onUploadFile: (() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    scrollPositions: MutableMap<String, Int> = remember { mutableStateMapOf() },
    modifier: Modifier = Modifier
) {
    val scaffoldPadding = LocalScaffoldPadding.current
    val layoutDirection = LocalLayoutDirection.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    // 「+」菜单与「新建文件夹」输入弹窗的开合状态
    var showAddMenu by remember { mutableStateOf(false) }
    var showCreateFolder by remember { mutableStateOf(false) }

    // 搜索过滤放到 Default 调度器并做 120ms 防抖：云盘目录动辄上千条，
    // 在组合期同步 filter 会让每次输入都掉帧。
    val displayFiles by produceState(initialValue = files, files, searchQuery) {
        val q = searchQuery.trim()
        value = if (q.isEmpty()) {
            files
        } else {
            delay(120)
            withContext(Dispatchers.Default) { files.filter { it.fname.contains(q, ignoreCase = true) } }
        }
    }

    // 按 AGENTS §3.26 仅在目录切换时恢复一次滚动位置，避免搜索过滤变更 displayFiles.size 触发跳滚
    val currentDirKey = remember(pathNames) { pathNames.joinToString("/") }
    var appliedDirKey by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(currentDirKey) {
        if (appliedDirKey != currentDirKey) {
            val saved = scrollPositions[currentDirKey] ?: 0
            listState.scrollToItem(saved.coerceIn(0, displayFiles.size.coerceAtLeast(0)))
            appliedDirKey = currentDirKey
        }
    }

    val recordScroll = {
        scrollPositions[currentDirKey] = listState.firstVisibleItemIndex
    }

    val listBackdrop = rememberBlurBackdrop()

    CompositionLocalProvider(LocalBlurBackdrop provides listBackdrop) {
        Box(modifier = modifier.fillMaxSize()) {
            PullToRefresh(
                pullToRefreshState = rememberPullToRefreshState(),
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                contentPadding = scaffoldPadding,
                topAppBarScrollBehavior = scrollBehavior,
                modifier = Modifier
                    .fillMaxSize()
                    .blurBackdropSource(listBackdrop)
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .overScrollVertical()
                        .scrollEndHaptic(),
                contentPadding = PaddingValues(
                    start = 16.dp + scaffoldPadding.calculateStartPadding(layoutDirection),
                    top = 16.dp + scaffoldPadding.calculateTopPadding(),
                    end = 16.dp + scaffoldPadding.calculateEndPadding(layoutDirection),
                    bottom = (if (multiSelectMode) 96.dp else 16.dp) + scaffoldPadding.calculateBottomPadding()
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (multiSelectMode) {
                                IconButton(onClick = onExitMultiSelect) {
                                    SymbolBackIcon(contentDescription = AppStrings.get(R.string.csa_cd_cancel_selection),
                                        tint = MiuixTheme.colorScheme.onSurface
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = AppStrings.get(R.string.csa_selected_count, selectedFiles.size),
                                        style = MiuixTheme.textStyles.title4,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = if (displayFiles.isNotEmpty() && selectedFiles.size == displayFiles.size) AppStrings.get(R.string.csa_all_selected) else AppStrings.get(R.string.csa_click_select_more),
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                }
                                TextButton(
                                    text = if (displayFiles.isNotEmpty() && selectedFiles.size == displayFiles.size) AppStrings.get(R.string.csa_deselect_all) else AppStrings.get(R.string.csa_select_all),
                                    onClick = { onToggleSelectAll(displayFiles) }
                                )
                            } else {
                                IconButton(onClick = onExit) {
                                    SymbolBackIcon(contentDescription = AppStrings.get(R.string.csa_back),
                                        tint = MiuixTheme.colorScheme.onSurface
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = driveTitle,
                                        style = MiuixTheme.textStyles.title4,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (searchQuery.isBlank()) AppStrings.getQuantity(R.plurals.csa_total_count, files.size, files.size)
                                        else AppStrings.get(R.string.csa_match_count, displayFiles.size, files.size),
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                }
                                // 「+」：新建文件夹 / 上传文件（与上游各平台页的位置一致，放在搜索左边）
                                if (onCreateFolder != null || onUploadFile != null) {
                                    IconButton(onClick = { showAddMenu = true }) {
                                        Icon(
                                            imageVector = rememberSymbolVector(MiuixIcons.Symbol.Add),
                                            contentDescription = AppStrings.get(R.string.csa_new_or_upload),
                                            tint = MiuixTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                IconButton(onClick = { showSearch = !showSearch }) {
                                    Icon(
                                        imageVector = rememberSymbolVector(MiuixIcons.Symbol.Search),
                                        contentDescription = if (showSearch) AppStrings.get(R.string.csa_cd_close_search) else AppStrings.get(R.string.csa_cd_search_files),
                                        tint = if (showSearch) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceVariantActions
                                    )
                                }
                            }
                        }

                        if (!multiSelectMode) {
                            val breadcrumbItems = remember(pathNames, driveTitle) {
                                buildList {
                                    add(BreadcrumbItem(path = "root", text = driveTitle))
                                    pathNames.forEachIndexed { index, name ->
                                        add(BreadcrumbItem(path = (index + 1).toString(), text = name))
                                    }
                                }
                            }
                            BreadcrumbBar(
                                items = breadcrumbItems,
                                onItemClick = { index ->
                                    recordScroll()
                                    onNavigateToLevel(index)
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        AnimatedVisibility(
                            visible = showSearch && !multiSelectMode,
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
                                            tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(
                                                    imageVector = rememberSymbolVector(MiuixIcons.Symbol.Close1),
                                                    contentDescription = AppStrings.get(R.string.csa_cd_clear_search),
                                                    tint = MiuixTheme.colorScheme.onSurfaceVariantActions
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true
                                )
                            }
                        }
                    }
                }

                if (pathNames.isNotEmpty()) {
                    item {
                        BackToParentItem(onClick = {
                            recordScroll()
                            onBackToParent()
                        })
                    }
                }

                if (displayFiles.isEmpty()) {
                    item {
                        CloudDriveEmptyView(
                            isEmpty = files.isEmpty(),
                            searchQuery = searchQuery
                        )
                    }
                }

                items(displayFiles, key = { it.fid }) { file ->
                    ShareFileRow(
                        file = file,
                        onClick = {
                            if (!multiSelectMode && file.isdir) {
                                recordScroll()
                            }
                            onFileClick(file)
                        },
                        onMore = if (!multiSelectMode && file.isdir && onFileMoreClick != null) {
                            { onFileMoreClick(file) }
                        } else null,
                        onLongClick = if (!multiSelectMode && onFileLongClick != null) {
                            { onFileLongClick(file) }
                        } else null,
                        selected = selectedFiles.contains(file),
                        showCheckbox = multiSelectMode
                    )
                }
            }
        }

        ScrollToTopButton(
            listState = listState,
            backdrop = listBackdrop,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 16.dp + scaffoldPadding.calculateEndPadding(layoutDirection),
                    bottom = (if (multiSelectMode) 104.dp else 16.dp) + scaffoldPadding.calculateBottomPadding()
                )
        )

        AnimatedVisibility(
            visible = multiSelectMode,
            enter = slideInVertically(tween(220)) { it } + fadeIn(tween(220)),
            exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = scaffoldPadding.calculateBottomPadding())
        ) {
            MultiSelectBar(actions = multiSelectActions, busy = multiSelectBusy, backdrop = listBackdrop)
        }

        // 「+」菜单：常驻 OperationSheet（保留退场动画 + miuix-glass 玻璃抽屉材质）
        OperationSheet(
            show = showAddMenu,
            onDismiss = { showAddMenu = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 32.dp)
            ) {
                if (onCreateFolder != null) {
                    CloudActionItem(
                        icon = rememberSymbolVector(MiuixIcons.Symbol.AddFolder),
                        title = AppStrings.get(R.string.csa_new_folder),
                        desc = AppStrings.get(R.string.csa_new_folder_desc),
                        tint = MiuixTheme.colorScheme.primary,
                        onClick = {
                            showAddMenu = false
                            showCreateFolder = true
                        }
                    )
                }
                if (onUploadFile != null) {
                    CloudActionItem(
                        icon = rememberSymbolVector(MiuixIcons.Symbol.UploadCloud),
                        title = AppStrings.get(R.string.csa_upload_file),
                        desc = AppStrings.get(R.string.csa_upload_desc),
                        tint = MiuixTheme.colorScheme.primary,
                        onClick = {
                            showAddMenu = false
                            onUploadFile()
                        }
                    )
                }
            }
        }
    }

        // 「新建文件夹」输入弹窗：复用重命名弹窗，只改标题与占位文案
        val createFolder = onCreateFolder
        if (createFolder != null) {
            CloudDriveRenameDialog(
                show = showCreateFolder,
                initialName = "",
                onConfirm = { name -> createFolder(name) },
                onDismiss = { showCreateFolder = false },
                title = AppStrings.get(R.string.csa_new_folder),
                label = AppStrings.get(R.string.csa_folder_name)
            )
        }
    }
}

/** 错误重试视图（全屏居中，消费 LocalScaffoldPadding） */
@Composable
fun CloudDriveErrorView(
    message: String,
    onExit: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scaffoldPadding = LocalScaffoldPadding.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(scaffoldPadding),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                // 错误文案直接来自异常 message，可能含 URL/JSON 而极长：
                // 限行 + 省略号，并允许滚动，避免撑破屏幕或顶出可视区。
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = message,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                textAlign = TextAlign.Center,
                maxLines = 8,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onExit) {
                    Text(AppStrings.get(R.string.csa_back), style = MiuixTheme.textStyles.button)
                }
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColorsPrimary()
                ) {
                    Text(AppStrings.get(R.string.csa_retry), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}

/** 加载中视图（全屏居中，消费 LocalScaffoldPadding） */
@Composable
fun CloudDriveLoadingView(modifier: Modifier = Modifier) {
    val scaffoldPadding = LocalScaffoldPadding.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(scaffoldPadding),
        contentAlignment = Alignment.Center
    ) {
        InfiniteProgressIndicator()
    }
}

/** 空目录 / 无匹配结果视图（统一复用共享 EmptyState） */
@Composable
fun CloudDriveEmptyView(
    isEmpty: Boolean,
    searchQuery: String = "",
    modifier: Modifier = Modifier
) {
    EmptyState(
        symbol = if (isEmpty) MiuixIcons.Symbol.Folder else MiuixIcons.Symbol.Search,
        title = if (isEmpty) AppStrings.get(R.string.csa_dir_empty) else AppStrings.get(R.string.csa_no_match_files, searchQuery.trim()),
        modifier = modifier.fillMaxWidth()
    )
}

/** 通用删除二次确认弹窗（常驻 GlassOverlayDialog + GlassDialogButton） */
@Composable
fun CloudDriveDeleteDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    title: String = AppStrings.get(R.string.csa_delete_file_title),
    message: String,
    onConfirm: () -> Unit
) {
    val haptics = rememberHaptics()
    GlassOverlayDialog(
        show = show,
        onDismissRequest = onDismissRequest,
        title = title
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = message,
                style = MiuixTheme.textStyles.body1,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassDialogButton(
                    onClick = onDismissRequest,
                    role = GlassDialogButtonRole.Normal,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.csa_cancel), style = MiuixTheme.textStyles.button)
                }
                GlassDialogButton(
                    onClick = {
                        haptics.confirm()
                        onDismissRequest()
                        onConfirm()
                    },
                    role = GlassDialogButtonRole.Destructive,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.csa_delete), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}

/**
 * 云盘文件/文件夹名称校验（创建与重命名共用）：非空、不是 `.`/`..`、不含 `/` `\` 与控制字符、不超过 255 字符。
 *
 * @return 不合法的原因（给用户看）；合法返回 null
 */
internal fun cloudNameError(raw: String): String? {
    val name = raw.trim()
    return when {
        name.isEmpty() -> AppStrings.get(R.string.csa_name_error_empty)
        name == "." || name == ".." -> AppStrings.get(R.string.csa_name_error_dots)
        name.length > 255 -> AppStrings.get(R.string.csa_name_error_too_long)
        name.any { it == '/' || it == '\\' || it.code < 0x20 } -> AppStrings.get(R.string.csa_name_error_invalid_chars)
        else -> null
    }
}

/** 通用重命名 / 新建文件夹弹窗（常驻 GlassOverlayDialog + SyncedGlassTextField + GlassDialogButton） */
@Composable
fun CloudDriveRenameDialog(
    show: Boolean,
    initialName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    /** 弹窗标题；新建文件夹时传「新建文件夹」即可复用本弹窗 */
    title: String = AppStrings.get(R.string.csa_rename),
    /** 输入框占位文案 */
    label: String = AppStrings.get(R.string.csa_new_file_name),
) {
    val haptics = rememberHaptics()
    var name by remember { mutableStateOf(initialName) }
    var nameEdited by remember { mutableStateOf(false) }
    // 每次打开弹窗时同步初始名并重置校验标志（退场期间保留原值，避免关闭动画闪烁）
    LaunchedEffect(show, initialName) {
        if (show) {
            name = initialName
            nameEdited = false
        }
    }
    val nameError = cloudNameError(name)
    GlassOverlayDialog(
        show = show,
        onDismissRequest = onDismiss,
        title = title
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SyncedGlassTextField(
                value = name,
                onValueChange = {
                    name = it
                    nameEdited = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (nameError == null || !nameEdited) 16.dp else 6.dp),
                label = label,
                useLabelAsPlaceholder = true,
                singleLine = true
            )
            if (nameError != null && nameEdited) {
                Text(
                    text = nameError,
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassDialogButton(
                    onClick = onDismiss,
                    role = GlassDialogButtonRole.Normal,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.csa_cancel), style = MiuixTheme.textStyles.button)
                }
                GlassDialogButton(
                    onClick = {
                        haptics.confirm()
                        onDismiss()
                        if (nameError == null && name.trim() != initialName) {
                            onConfirm(name.trim())
                        }
                    },
                    enabled = nameError == null && name.trim() != initialName,
                    role = GlassDialogButtonRole.Primary,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.rs_confirm), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}

/** 抽屉内通用操作项行（Squircle 圆角波纹裁切 + 轻触感反馈 + 图标底板 + 标题 + 副标题） */
@Composable
fun CloudActionItem(
    icon: ImageVector,
    title: String,
    desc: String,
    tint: Color,
    onClick: () -> Unit
) {
    val haptics = rememberHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .squircleClip(12.dp)
            .clickable {
                haptics.tick()
                onClick()
            }
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = rememberSquircleShape(10.dp),
            color = tint.copy(alpha = 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MiuixTheme.textStyles.body1,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = desc,
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }
    }
}
