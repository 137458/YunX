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

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Environment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yunx.app.R
import com.yunx.app.util.AppStrings
import com.yunx.app.data.db.DownloadTaskEntity
import com.yunx.app.data.download.DownloadSaver
import com.yunx.app.data.download.DownloadStats
import com.yunx.app.data.download.MagnetLink
import com.yunx.app.data.network.BaiduP2pSpec
import com.yunx.app.ui.SnackbarController
import com.yunx.app.ui.components.EmptyState
import com.yunx.app.ui.components.FileNameText
import com.yunx.app.ui.components.GlassOverlayDialog
import com.yunx.app.ui.components.LocalBlurBackdrop
import com.yunx.app.ui.components.LocalScaffoldPadding
import com.yunx.app.ui.components.OperationSheet
import com.yunx.app.ui.components.SyncedGlassTextField
import com.yunx.app.ui.components.blurBackdropSource
import com.yunx.app.ui.components.rememberBlurBackdrop
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.ui.components.rememberSymbolVector
import com.yunx.app.ui.skin.Button
import com.yunx.app.ui.skin.Card
import com.yunx.app.ui.skin.Checkbox
import com.yunx.app.ui.skin.Icon
import com.yunx.app.ui.skin.IconButton
import com.yunx.app.ui.skin.LinearProgressIndicator
import com.yunx.app.ui.skin.LocalUiSkin
import com.yunx.app.ui.skin.ProgressIndicatorDefaults
import com.yunx.app.ui.skin.SkinChromeScrollBehavior
import com.yunx.app.ui.skin.SkinGlassDialogButton as GlassDialogButton
import com.yunx.app.ui.skin.SkinTheme as MiuixTheme
import com.yunx.app.ui.skin.Surface
import com.yunx.app.ui.skin.Text
import com.yunx.app.ui.skin.TextButton
import com.yunx.app.ui.skin.UiSkin
import com.yunx.app.ui.skin.rememberSkinShape
import com.yunx.app.ui.util.installApk
import com.yunx.app.ui.util.openSavedFile
import com.yunx.app.ui.viewmodel.DownloadViewModel
import com.yunx.app.util.ByteFormat
import com.yunx.app.util.PermissionState
import com.yunx.app.ui.skin.ButtonDefaults
import com.yunx.app.ui.skin.CardDefaults
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Document
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.ExpandLess
import top.yukonga.miuix.kmp.icon.symbol.ExpandMore1
import top.yukonga.miuix.kmp.icon.symbol.Folder
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.OpenWithOtherApp
import top.yukonga.miuix.kmp.icon.symbol.Pause
import top.yukonga.miuix.kmp.icon.symbol.Play
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.SystemUpdate
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import com.yunx.app.ui.skin.overScrollVertical
import com.yunx.app.ui.skin.scrollEndHaptic

/**
 * 下载页：任务列表（分片多线程下载 / 断点续传）、进度展示、暂停/继续/删除/打开。
 */
/** 下载页混排条目：单文件（folder = null）或一个「文件夹组」 */
private data class DownloadListEntry(
    val key: String,
    val sortTime: Long,
    val folder: String?,
    val tasks: List<DownloadTaskEntity>
)

/**
 * 把任务摊成「单文件 + 文件夹组」并统一按创建时间倒序。
 * 组的时间取组内最新一条；时间相同用 key 兜底，保证顺序稳定。
 */
private fun buildDownloadEntries(tasks: List<DownloadTaskEntity>): List<DownloadListEntry> {
    val singles = tasks.filter { !it.fileName.contains('/') }
        .map { DownloadListEntry("task_${it.id}", it.createTime, null, listOf(it)) }
    val groups = tasks.filter { it.fileName.contains('/') }
        .groupBy { it.fileName.substringBefore('/') }
        .map { (folder, list) ->
            DownloadListEntry(
                key = "folder_$folder",
                sortTime = list.maxOf { it.createTime },
                folder = folder,
                tasks = list
            )
        }
    return (singles + groups)
        .sortedWith(compareByDescending<DownloadListEntry> { it.sortTime }.thenBy { it.key })
}

@Composable
internal fun DownloadScreen(
    scrollBehavior: SkinChromeScrollBehavior,
    viewModel: DownloadViewModel,
    /** 下载调试开关（设置 → 关于云析 → 长按 → 开发调试）：开启后长按任务菜单里出现「调试信息」 */
    downloadDebug: Boolean = false,
    /** 深链接进来的直链 / 磁力：预填「添加下载任务」弹窗，用户确认后入队；null = 没有 */
    incomingAddUrl: String? = null,
    /** [incomingAddUrl] 被接手后回调（宿主清空，避免重组时重复弹窗） */
    onIncomingAddUrlConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val scaffoldPadding = LocalScaffoldPadding.current
    val layoutDirection = LocalLayoutDirection.current
    val tasks by viewModel.tasks.collectAsState()
    val stats by viewModel.stats.collectAsState()
    // 单文件任务与「文件夹组」混排，统一按创建时间倒序（只在任务列表变化时重算，避免 250ms 速度刷新重复分组）
    val entries = remember(tasks) { buildDownloadEntries(tasks) }
    var showAddDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<DownloadTaskEntity?>(null) }
    var lastDeleteTask by remember { mutableStateOf<DownloadTaskEntity?>(null) }
    LaunchedEffect(pendingDelete) {
        if (pendingDelete != null) lastDeleteTask = pendingDelete
    }
    var showDeleteAllConfirm by remember { mutableStateOf(false) }
    var deleteAllLocal by remember { mutableStateOf(false) }
    LaunchedEffect(showDeleteAllConfirm) {
        if (showDeleteAllConfirm) deleteAllLocal = false
    }
    // 「调试信息」页打开的任务 id（null = 不显示）。本页在「下载」Tab 内全屏展开，与 ResolveScreen 内嵌
    // ShareDetailScreen 同款（不是 MainScreen 的叠加页，可直接复用下载页的卡片与格式化口径）。
    var debugTaskId by rememberSaveable { mutableStateOf<Long?>(null) }
    // 任务可能在调试页打开期间被删除：取不到就自动退回列表（不用再手动关页）
    val debugTask = debugTaskId?.let { id -> tasks.firstOrNull { it.id == id } }
    if (debugTask != null) {
        DownloadDebugScreen(
            task = debugTask,
            stats = stats[debugTask.id],
            viewModel = viewModel,
            onPause = { viewModel.pause(debugTask.id) },
            onResume = { viewModel.resume(debugTask.id) },
            onBack = { debugTaskId = null },
            modifier = modifier
        )
        return
    }

    // 权限分支统一收口到 PermissionState（AGENTS §3.17）
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) showAddDialog = true
        else SnackbarController.show(AppStrings.get(R.string.dl_snack_need_storage_permission))
    }

    // 深链接进来的直链 / 磁力：只是**预填**弹窗，不直接入队 —— 磁力只有 Gopeed 引擎能下、
    // 低版本还可能缺存储权限，让用户在自己看得见的弹窗里点一次确认更稳妥。
    var addDialogInitialUrl by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(incomingAddUrl) {
        val url = incomingAddUrl?.trim().orEmpty()
        if (url.isEmpty()) return@LaunchedEffect
        addDialogInitialUrl = url
        if (!PermissionState.storageGranted(context)) {
            // 与右下角「+」同一条路：先申请存储权限，授权成功后弹窗会自动打开（见 permissionLauncher）
            permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            showAddDialog = true
        }
        onIncomingAddUrlConsumed()
    }

    val listBackdrop = rememberBlurBackdrop()
    val fabGlassShape = remember { GlassShape(18.dp) }

    CompositionLocalProvider(LocalBlurBackdrop provides listBackdrop) {
        Box(modifier = modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .blurBackdropSource(listBackdrop)
            ) {
                if (tasks.isEmpty()) {
                    EmptyState(
                        symbol = MiuixIcons.Symbol.Download,
                        title = AppStrings.get(R.string.dl_empty_title),
                        hint = AppStrings.get(R.string.dl_empty_hint),
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .overScrollVertical()
                            .scrollEndHaptic()
                            .nestedScroll(scrollBehavior.nestedScrollConnection),
                        contentPadding = PaddingValues(
                            start = 16.dp + scaffoldPadding.calculateStartPadding(layoutDirection),
                            top = 8.dp + scaffoldPadding.calculateTopPadding(),
                            end = 16.dp + scaffoldPadding.calculateEndPadding(layoutDirection),
                            bottom = 80.dp + scaffoldPadding.calculateBottomPadding()
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 批量操作栏：全部暂停 / 全部开始 / 删除全部
                        item(key = "download_batch_bar") {
                            DownloadBatchBar(
                                hasActive = tasks.any {
                                    it.status == DownloadTaskEntity.STATUS_DOWNLOADING ||
                                        it.status == DownloadTaskEntity.STATUS_PENDING
                                },
                                hasResumable = tasks.any {
                                    it.status == DownloadTaskEntity.STATUS_PAUSED ||
                                        it.status == DownloadTaskEntity.STATUS_FAILED
                                },
                                onPauseAll = { viewModel.pauseAll() },
                                onResumeAll = { viewModel.resumeAll() },
                                onDeleteAll = { showDeleteAllConfirm = true }
                            )
                        }

                        // 单文件任务与「文件夹组」混排，统一按创建时间倒序
                        items(
                            items = entries,
                            key = { it.key },
                            contentType = { if (it.folder == null) "download_task" else "download_folder" }
                        ) { entry ->
                            val folder = entry.folder
                            if (folder == null) {
                                val task = entry.tasks.first()
                                DownloadTaskRow(
                                    task = task,
                                    stats = stats[task.id],
                                    density = TaskRowDensity.Regular,
                                    onPause = { viewModel.pause(task.id) },
                                    onResume = { viewModel.resume(task.id) },
                                    onRemove = { pendingDelete = task },
                                    onRedownload = { viewModel.redownload(task) },
                                    downloadDebug = downloadDebug,
                                    onOpenDebug = { debugTaskId = it }
                                )
                            } else {
                                FolderDownloadGroup(
                                    folder = folder,
                                    tasks = entry.tasks,
                                    stats = stats,
                                    onPause = { viewModel.pause(it) },
                                    onResume = { viewModel.resume(it) },
                                    onRemove = { pendingDelete = it },
                                    onRedownload = { viewModel.redownload(it) },
                                    downloadDebug = downloadDebug,
                                    onOpenDebug = { debugTaskId = it }
                                )
                            }
                        }
                    }
                }
            }

            val addTask: () -> Unit = {
                if (!PermissionState.storageGranted(context)) {
                    permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                } else {
                    showAddDialog = true
                }
            }
            val fabModifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 16.dp + scaffoldPadding.calculateEndPadding(layoutDirection),
                    bottom = 16.dp + scaffoldPadding.calculateBottomPadding(),
                )
            val addIcon: @Composable () -> Unit = {
                Icon(
                    imageVector = rememberSymbolVector(MiuixIcons.Symbol.Add, SymbolWeights.Medium),
                    contentDescription = AppStrings.get(R.string.dl_add_task),
                    tint = MiuixTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
            if (LocalUiSkin.current == UiSkin.COUI) {
                Button(
                    onClick = addTask,
                    modifier = fabModifier.size(52.dp),
                    minWidth = 52.dp,
                    minHeight = 52.dp,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                    insideMargin = PaddingValues(0.dp),
                ) {
                    addIcon()
                }
            } else {
                GlassFloatingActionButton(
                    onClick = addTask,
                    backdrop = listBackdrop,
                    size = 52.dp,
                    shape = fabGlassShape,
                    modifier = fabModifier,
                ) {
                    addIcon()
                }
            }
        }

        // 常驻：添加下载任务弹窗（保留完整退场弹簧动画）
        AddDownloadDialog(
            show = showAddDialog,
            initialUrl = addDialogInitialUrl,
            onDismiss = {
                showAddDialog = false
                addDialogInitialUrl = ""
            },
            onConfirm = { url, name ->
                showAddDialog = false
                addDialogInitialUrl = ""
                viewModel.enqueue(url, name)
            }
        )

        // 常驻：删除单任务二次确认（可选同时删除本地文件）
        DeleteConfirmDialog(
            show = pendingDelete != null,
            task = lastDeleteTask,
            onDismiss = { pendingDelete = null },
            onConfirm = { task, deleteLocal ->
                pendingDelete = null
                viewModel.remove(task.id, deleteLocal)
            }
        )

        // 常驻：删除全部任务二次确认（只要库里记着已保存的文件路径就给「同时删除」选项，兼容遗留 PAUSED 任务）
        val hasCompletedFile = tasks.any { it.savePath.isNotBlank() }
        GlassOverlayDialog(
            show = showDeleteAllConfirm,
            onDismissRequest = { showDeleteAllConfirm = false },
            title = AppStrings.get(R.string.dl_delete_all_title)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = AppStrings.get(R.string.dl_delete_all_message),
                    style = MiuixTheme.textStyles.body1
                )
                if (hasCompletedFile) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .heightIn(min = 48.dp)
                            .toggleable(
                                value = deleteAllLocal,
                                role = Role.Checkbox,
                                onValueChange = {
                                    haptics.tick()
                                    deleteAllLocal = it
                                },
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            state = ToggleableState(deleteAllLocal),
                            onClick = null,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.get(R.string.dl_delete_local_file),
                            style = MiuixTheme.textStyles.body1
                        )
                    }
                    Text(
                        text = AppStrings.get(R.string.dl_delete_all_local_hint),
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceSecondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassDialogButton(
                        onClick = { showDeleteAllConfirm = false },
                        role = GlassDialogButtonRole.Normal,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(AppStrings.get(R.string.csa_cancel), style = MiuixTheme.textStyles.button)
                    }
                    GlassDialogButton(
                        onClick = {
                            haptics.confirm()
                            showDeleteAllConfirm = false
                            viewModel.removeAll(deleteAllLocal)
                        },
                        role = GlassDialogButtonRole.Destructive,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(AppStrings.get(R.string.dl_delete_all_confirm), style = MiuixTheme.textStyles.button)
                    }
                }
            }
        }
    }
}

/** 批量操作栏：全部暂停 / 全部开始 / 删除全部（Miuix 紧凑按钮，无可用操作时禁用） */
@Composable
private fun DownloadBatchBar(
    hasActive: Boolean,
    hasResumable: Boolean,
    onPauseAll: () -> Unit,
    onResumeAll: () -> Unit,
    onDeleteAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            text = AppStrings.get(R.string.dl_pause_all),
            onClick = onPauseAll,
            enabled = hasActive
        )
        Spacer(modifier = Modifier.width(8.dp))
        TextButton(
            text = AppStrings.get(R.string.dl_resume_all),
            onClick = onResumeAll,
            enabled = hasResumable
        )
        Spacer(modifier = Modifier.weight(1f))
        TextButton(
            text = AppStrings.get(R.string.dl_delete_all),
            onClick = onDeleteAll,
            colors = ButtonDefaults.textButtonColors(
                textColor = MiuixTheme.colorScheme.error
            )
        )
    }
}

@Composable
private fun DeleteConfirmDialog(
    show: Boolean,
    task: DownloadTaskEntity?,
    onDismiss: () -> Unit,
    onConfirm: (task: DownloadTaskEntity, deleteLocal: Boolean) -> Unit
) {
    val haptics = rememberHaptics()
    var deleteLocal by remember { mutableStateOf(false) }
    LaunchedEffect(show, task?.id) {
        if (show) deleteLocal = false
    }
    val activeTask = task ?: return
    val hasLocalFile = activeTask.savePath.isNotBlank()

    GlassOverlayDialog(
        show = show,
        onDismissRequest = onDismiss,
        title = AppStrings.get(R.string.dl_delete_task_title)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = AppStrings.get(R.string.dl_delete_task_message, activeTask.fileName),
                style = MiuixTheme.textStyles.body1
            )
            if (hasLocalFile) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .heightIn(min = 48.dp)
                        .toggleable(
                            value = deleteLocal,
                            role = Role.Checkbox,
                            onValueChange = {
                                haptics.tick()
                                deleteLocal = it
                            },
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        state = ToggleableState(deleteLocal),
                        onClick = null,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = AppStrings.get(R.string.dl_delete_local_file),
                        style = MiuixTheme.textStyles.body1
                    )
                }
            }
            Text(
                text = if (hasLocalFile) {
                    AppStrings.get(R.string.dl_delete_local_hint)
                } else if (activeTask.status == DownloadTaskEntity.STATUS_COMPLETED) {
                    AppStrings.get(R.string.dl_delete_no_local_file)
                } else {
                    AppStrings.get(R.string.dl_delete_unfinished_hint)
                },
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurfaceSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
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
                        onConfirm(activeTask, deleteLocal)
                    },
                    role = GlassDialogButtonRole.Destructive,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.dl_delete), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}

/**
 * 文件夹下载组：同一「顶级目录」下的所有任务合并为一个可展开卡片。
 * 收起时显示文件夹名 + 统计 + 总体进度；展开后显示子任务（含子文件夹内文件）紧凑列表。
 */
@Composable
private fun FolderDownloadGroup(
    folder: String,
    tasks: List<DownloadTaskEntity>,
    stats: Map<Long, DownloadStats>,
    onPause: (Long) -> Unit,
    onResume: (Long) -> Unit,
    onRemove: (DownloadTaskEntity) -> Unit,
    onRedownload: (DownloadTaskEntity) -> Unit,
    /** 下载调试：开启时组内子任务的长按菜单也出现「调试信息」 */
    downloadDebug: Boolean = false,
    onOpenDebug: (Long) -> Unit = {}
) {
    // 用 rememberSaveable：LazyColumn 的 item 滚出屏幕会被销毁，remember 会把它复位成「展开」，
    // 用户收起的文件夹一滚动就又弹开了（saveable 状态按 item key 保存，滚回来仍是收起）
    var expanded by rememberSaveable { mutableStateOf(true) }
    val completed = tasks.count { it.status == DownloadTaskEntity.STATUS_COMPLETED }
    val totalSize = tasks.sumOf { it.totalSize }
    // 聚合显示钳制：总大小未知（=0）时不钳成 0，保留已下载量
    val rawDownloaded = tasks.sumOf { it.downloadedSize }
    val downloaded = if (totalSize > 0) minOf(rawDownloaded, totalSize) else rawDownloaded
    val fraction = if (totalSize > 0) {
        (downloaded.toFloat() / totalSize).coerceIn(0f, 1f)
    } else 0f
    val done = completed == tasks.size
    val unknownTotal = !done && totalSize <= 0L && tasks.any {
        it.status == DownloadTaskEntity.STATUS_DOWNLOADING || it.status == DownloadTaskEntity.STATUS_PENDING
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            // 头部：点击展开/收起
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        role = Role.Button,
                        onClickLabel = if (expanded) AppStrings.get(R.string.dl_collapse) else AppStrings.get(R.string.dl_expand),
                    ) { expanded = !expanded }
                    .padding(start = 14.dp, end = 10.dp, top = 12.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 文件夹图标（圆角方块，主色容器）
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = rememberSkinShape(14.dp),
                    color = MiuixTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = rememberSymbolVector(MiuixIcons.Symbol.Folder),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = MiuixTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    FileNameText(
                        text = folder,
                        style = MiuixTheme.textStyles.title3,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (unknownTotal) {
                            "$completed/${tasks.size}${AppStrings.get(R.string.dl_separator)}${formatSize(downloaded)}"
                        } else {
                            AppStrings.get(
                                R.string.dl_folder_count,
                                completed,
                                tasks.size,
                                formatSize(downloaded),
                                formatSize(totalSize)
                            )
                        },
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceSecondary
                    )
                }
                Surface(
                    color = if (done) {
                        MiuixTheme.colorScheme.secondaryContainer
                    } else {
                        MiuixTheme.colorScheme.surfaceContainerHighest
                    },
                    shape = rememberSkinShape(10.dp),
                ) {
                    Text(
                        text = when {
                            done -> AppStrings.get(R.string.dl_status_done)
                            unknownTotal -> AppStrings.get(R.string.dl_unknown_progress)
                            totalSize <= 0 -> AppStrings.get(R.string.dl_in_progress)
                            else -> "${(fraction * 100).toInt()}%"
                        },
                        style = MiuixTheme.textStyles.footnote1,
                        fontWeight = FontWeight.SemiBold,
                        color = if (done) {
                            MiuixTheme.colorScheme.onSecondaryContainer
                        } else {
                            MiuixTheme.colorScheme.onSurfaceSecondary
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = rememberSymbolVector(if (expanded) MiuixIcons.Symbol.ExpandLess else MiuixIcons.Symbol.ExpandMore1),
                    contentDescription = if (expanded) AppStrings.get(R.string.dl_collapse) else AppStrings.get(R.string.dl_expand),
                    tint = MiuixTheme.colorScheme.onSurfaceSecondary
                )
            }

            // 展开区：总体进度条 + 子任务紧凑列表
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(200)) + expandVertically(tween(200), expandFrom = Alignment.Top),
                exit = fadeOut(tween(150)) + shrinkVertically(tween(150), shrinkTowards = Alignment.Top)
            ) {
                Column {
                    // 总体进度条（已完成时隐藏；大小未知时用不确定态）
                    if (!done && (totalSize > 0 || unknownTotal)) {
                        LinearProgressIndicator(
                            progress = if (unknownTotal) null else fraction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            height = 4.dp,
                            colors = ProgressIndicatorDefaults.progressIndicatorColors(
                                foregroundColor = MiuixTheme.colorScheme.primary,
                                backgroundColor = MiuixTheme.colorScheme.surfaceContainerHighest
                            )
                        )
                    }
                    // 子任务列表（紧凑行，含子文件夹内文件）
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tasks.forEach { task ->
                            DownloadTaskRow(
                                task = task,
                                stats = stats[task.id],
                                density = TaskRowDensity.Compact,
                                onPause = { onPause(task.id) },
                                onResume = { onResume(task.id) },
                                onRemove = { onRemove(task) },
                                onRedownload = { onRedownload(task) },
                                downloadDebug = downloadDebug,
                                onOpenDebug = onOpenDebug
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 任务行密度：独立任务卡用 Regular，文件夹组内子任务用 Compact。只改尺寸字号，不改结构 */
private enum class TaskRowDensity(
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val iconSize: Dp,
    val glyphSize: Dp,
    val iconSpacing: Dp,
    val actionGlyphSize: Dp,
    val progressHeight: Dp,
    val nestedContainer: Boolean,
    val compactText: Boolean,
) {
    Regular(
        horizontalPadding = 14.dp,
        verticalPadding = 14.dp,
        iconSize = 40.dp,
        glyphSize = 20.dp,
        iconSpacing = 12.dp,
        actionGlyphSize = 20.dp,
        progressHeight = 6.dp,
        nestedContainer = false,
        compactText = false,
    ),
    Compact(
        horizontalPadding = 10.dp,
        verticalPadding = 8.dp,
        iconSize = 32.dp,
        glyphSize = 16.dp,
        iconSpacing = 10.dp,
        actionGlyphSize = 18.dp,
        progressHeight = 3.dp,
        nestedContainer = true,
        compactText = true,
    ),
    ;

    @Composable
    fun resolveIconShape(): Shape =
        if (this == Compact) rememberSkinShape(9.dp) else CircleShape
}

/**
 * 下载任务行（列表与文件夹组共用）。
 *
 * 结构固定为：图标 + 文件名 + 状态/速度 + 失败原因 + 进度条 + 底部进度与删除。
 * 两种密度只改内边距、图标尺寸与形状、字号和进度条高度，不增删字段——
 * 切换「按文件夹分组」后同一任务的行高、字号、图标形状与信息量不再跳变。
 */
@Composable
private fun DownloadTaskRow(
    task: DownloadTaskEntity,
    stats: DownloadStats?,
    density: TaskRowDensity,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRemove: () -> Unit,
    onRedownload: () -> Unit,
    /** 下载调试开启时长按菜单出现「调试信息」 */
    downloadDebug: Boolean = false,
    onOpenDebug: (Long) -> Unit = {}
) {
    val context = LocalContext.current
    val fraction = if (task.totalSize > 0) {
        (task.downloadedSize.toFloat() / task.totalSize).coerceIn(0f, 1f)
    } else 0f
    // 相对路径（"A/B/b.mp4" → "B/b.mp4"）：组内子任务与独立任务统一按末级目录以下显示，
    // 既不丢区分度，也不会在分组视图里重复整条路径
    val displayName = task.fileName.substringAfter('/')
    // 长按任务行弹出操作菜单（复制直链 / 重新下载 / 删除）
    var showMenu by remember { mutableStateOf(false) }

    // 只保留长按手势：原先的 onClick = {} 会让卡片被读屏当成"按钮"却没有任何动作。
    Card(
        modifier = Modifier.fillMaxWidth(),
        onLongPress = { showMenu = true },
        colors = if (density.nestedContainer) {
            CardDefaults.defaultColors(color = MiuixTheme.colorScheme.surfaceContainer)
        } else {
            null
        }
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = density.horizontalPadding,
                vertical = density.verticalPadding,
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // 文件小图标
                Surface(
                    modifier = Modifier.size(density.iconSize),
                    shape = density.resolveIconShape(),
                    color = MiuixTheme.colorScheme.surfaceContainerHighest
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = rememberSymbolVector(MiuixIcons.Symbol.Document),
                            contentDescription = null,
                            modifier = Modifier.size(density.glyphSize),
                            tint = MiuixTheme.colorScheme.onSurfaceSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(density.iconSpacing))
                Column(modifier = Modifier.weight(1f)) {
                    FileNameText(
                        text = displayName,
                        style = if (density.compactText) {
                            MiuixTheme.textStyles.body2
                        } else {
                            MiuixTheme.textStyles.body1
                        },
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = taskRowSubtitle(task, stats),
                        style = if (density.compactText) {
                            MiuixTheme.textStyles.footnote2
                        } else {
                            MiuixTheme.textStyles.body2
                        },
                        color = if (task.status == DownloadTaskEntity.STATUS_FAILED) {
                            MiuixTheme.colorScheme.error
                        } else {
                            MiuixTheme.colorScheme.onSurfaceSecondary
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // 主操作（暂停/继续/重试/安装/打开）；删除固定在底部行，避免两处入口
                when (task.status) {
                    DownloadTaskEntity.STATUS_DOWNLOADING,
                    DownloadTaskEntity.STATUS_PENDING -> IconButton(
                        onClick = onPause,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            rememberSymbolVector(MiuixIcons.Symbol.Pause), contentDescription = AppStrings.get(R.string.dl_pause),
                            tint = MiuixTheme.colorScheme.primary,
                            modifier = Modifier.size(density.actionGlyphSize)
                        )
                    }
                    DownloadTaskEntity.STATUS_PAUSED -> IconButton(
                        onClick = onResume,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            rememberSymbolVector(MiuixIcons.Symbol.Play), contentDescription = AppStrings.get(R.string.dl_resume),
                            tint = MiuixTheme.colorScheme.primary,
                            modifier = Modifier.size(density.actionGlyphSize)
                        )
                    }
                    DownloadTaskEntity.STATUS_FAILED -> IconButton(
                        onClick = onResume,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            rememberSymbolVector(MiuixIcons.Symbol.Refresh), contentDescription = AppStrings.get(R.string.dl_retry),
                            tint = MiuixTheme.colorScheme.error,
                            modifier = Modifier.size(density.actionGlyphSize)
                        )
                    }
                    DownloadTaskEntity.STATUS_COMPLETED -> Row {
                        // APK 文件额外给「安装」入口，两种密度一致
                        if (task.fileName.endsWith(".apk", true)) {
                            IconButton(
                                onClick = { installApk(context, DownloadSaver.primaryPath(task.savePath)) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = rememberSymbolVector(MiuixIcons.Symbol.SystemUpdate),
                                    contentDescription = AppStrings.get(R.string.dl_install),
                                    tint = MiuixTheme.colorScheme.primary,
                                    modifier = Modifier.size(density.actionGlyphSize)
                                )
                            }
                        }
                        IconButton(
                            onClick = { openSavedFile(context, DownloadSaver.primaryPath(task.savePath), task.fileName) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                rememberSymbolVector(MiuixIcons.Symbol.OpenWithOtherApp), contentDescription = AppStrings.get(R.string.dl_open),
                                tint = MiuixTheme.colorScheme.primary,
                                modifier = Modifier.size(density.actionGlyphSize)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 失败原因（红色小字展示具体错误）
            if (task.status == DownloadTaskEntity.STATUS_FAILED && task.errorMsg.isNotBlank()) {
                Text(
                    text = AppStrings.get(R.string.dl_fail_reason, task.errorMsg),
                    style = MiuixTheme.textStyles.footnote2,
                    color = MiuixTheme.colorScheme.error,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            // 进度条：完成态折叠；下载中但大小未知走不确定态
            val unknownTotal = task.status == DownloadTaskEntity.STATUS_DOWNLOADING && task.totalSize <= 0L
            AnimatedVisibility(
                visible = task.status != DownloadTaskEntity.STATUS_COMPLETED && (task.totalSize > 0 || unknownTotal),
                enter = expandVertically(tween(200)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
            ) {
                LinearProgressIndicator(
                    progress = if (unknownTotal) null else fraction,
                    modifier = Modifier.fillMaxWidth(),
                    height = density.progressHeight,
                    colors = ProgressIndicatorDefaults.progressIndicatorColors(
                        foregroundColor = if (task.status == DownloadTaskEntity.STATUS_FAILED) {
                            MiuixTheme.colorScheme.error
                        } else {
                            MiuixTheme.colorScheme.primary
                        },
                        backgroundColor = MiuixTheme.colorScheme.surfaceContainerHighest
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (task.status == DownloadTaskEntity.STATUS_COMPLETED) {
                        if (task.avgSpeed > 0) {
                            AppStrings.get(
                                R.string.dl_avg_speed_size,
                                formatSpeed(task.avgSpeed),
                                formatSize(task.totalSize)
                            )
                        } else {
                            formatSize(task.totalSize)
                        }
                    } else if (task.totalSize <= 0) {
                        buildString {
                            val sep = AppStrings.get(R.string.dl_separator)
                            append(DownloadTaskEntity.statusText(task.status))
                            append(sep)
                            append(formatSize(task.downloadedSize))
                            val speed = stats?.takeIf { task.status == DownloadTaskEntity.STATUS_DOWNLOADING }?.speed ?: 0L
                            if (speed > 0) {
                                append(sep)
                                append(formatSpeed(speed))
                            }
                        }
                    } else {
                        progressText(task)
                    },
                    style = MiuixTheme.textStyles.footnote2,
                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    text = AppStrings.get(R.string.dl_delete),
                    onClick = onRemove,
                    colors = ButtonDefaults.textButtonColors(
                        textColor = MiuixTheme.colorScheme.error
                    )
                )
            }
        }

        TaskRowActionMenu(
            task = task,
            title = displayName,
            show = showMenu,
            onDismiss = { showMenu = false },
            onRedownload = onRedownload,
            onRemove = onRemove,
            downloadDebug = downloadDebug,
            onOpenDebug = onOpenDebug,
        )
    }
}

/** 任务行长按菜单：常驻 OperationSheet（统一操作抽屉体验 + miuix-glass 玻璃表面 + 完整退场动画） */
@Composable
private fun TaskRowActionMenu(
    task: DownloadTaskEntity,
    title: String,
    show: Boolean,
    onDismiss: () -> Unit,
    onRedownload: () -> Unit,
    onRemove: () -> Unit,
    downloadDebug: Boolean,
    onOpenDebug: (Long) -> Unit,
) {
    val context = LocalContext.current
    val copyIcon = rememberSymbolVector(MiuixIcons.Symbol.Copy)
    val refreshIcon = rememberSymbolVector(MiuixIcons.Symbol.Refresh)
    val deleteIcon = rememberSymbolVector(MiuixIcons.Symbol.Delete)
    val infoIcon = rememberSymbolVector(MiuixIcons.Symbol.Info)
    OperationSheet(
        show = show,
        title = title,
        onDismiss = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 28.dp),
        ) {
            // 百度 P2P 快照不是可复制直链：与 DownloadLinkDialog 一致隐藏复制入口
            if (!BaiduP2pSpec.isP2p(task.url)) {
                CloudActionItem(
                    icon = copyIcon,
                    title = AppStrings.get(R.string.dl_copy_url),
                    desc = task.url,
                    tint = MiuixTheme.colorScheme.primary,
                    onClick = {
                        onDismiss()
                        copyToClipboard(context, task.url)
                        SnackbarController.show(AppStrings.get(R.string.dl_url_copied))
                    },
                )
            }
            CloudActionItem(
                icon = refreshIcon,
                title = AppStrings.get(R.string.dl_redownload),
                desc = taskStatusLine(task),
                tint = MiuixTheme.colorScheme.primary,
                onClick = {
                    onDismiss()
                    onRedownload()
                },
            )
            if (downloadDebug) {
                CloudActionItem(
                    icon = infoIcon,
                    title = AppStrings.get(R.string.dl_debug_info),
                    desc = "#${task.id}",
                    tint = MiuixTheme.colorScheme.primary,
                    onClick = {
                        onDismiss()
                        onOpenDebug(task.id)
                    },
                )
            }
            CloudActionItem(
                icon = deleteIcon,
                title = AppStrings.get(R.string.dl_delete_task),
                desc = AppStrings.get(R.string.csa_delete_desc_recycle),
                tint = MiuixTheme.colorScheme.error,
                onClick = {
                    onDismiss()
                    onRemove()
                },
            )
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("yunx_url", text))
}

internal fun taskStatusLine(task: DownloadTaskEntity): String {
    val status = DownloadTaskEntity.statusText(task.status)
    return if (task.totalSize > 0) {
        // 显示值钳制到 total（防恢复竞态残留导致显示超总大小）
        val shown = minOf(task.downloadedSize, task.totalSize)
        "$status · ${formatSize(shown)} / ${formatSize(task.totalSize)}"
    } else {
        status
    }
}

/**
 * 任务行副标题：下载中给「状态 + 速度 + 剩余时间 + 线程数」，其余情况只给状态。
 *
 * 大小、百分比、完成态平均速度都由底部行承担，副标题不再重复。
 * 列表与文件夹组共用同一份推导，避免同一任务在两种排版下显示不同信息量。
 */
internal fun taskRowSubtitle(task: DownloadTaskEntity, stats: DownloadStats?): String {
    val status = DownloadTaskEntity.statusText(task.status)
    val isDownloading = task.status == DownloadTaskEntity.STATUS_DOWNLOADING ||
        task.status == DownloadTaskEntity.STATUS_PENDING
    if (isDownloading && stats != null && stats.speed > 0L) {
        val parts = mutableListOf(status, formatSpeed(stats.speed))
        if (stats.remainMillis >= 0L) {
            parts += AppStrings.get(R.string.dl_remaining, formatRemain(stats.remainMillis))
        }
        if (stats.chunkCount > 0) {
            parts += AppStrings.get(R.string.dl_threads, stats.chunkCount)
        }
        return parts.joinToString(" · ")
    }
    // 大小/百分比由底部 progressText 统一展示，完成态的平均速度与总大小也在底部行 —
    // 副标题这里再拼一遍就是同一数字出现两次（合并任务行时最容易踩的坑）。
    return status
}

internal fun progressText(task: DownloadTaskEntity): String {
    // 服务器未返回 Content-Length 时 totalSize 为 0：进度条没有意义，
    // 但必须给出"大小未知"文案，否则底部只剩一个删除按钮，用户以为卡死。
    if (task.totalSize <= 0) {
        return if (task.downloadedSize > 0) {
            AppStrings.get(R.string.dl_downloaded_unknown_total, formatSize(task.downloadedSize))
        } else {
            AppStrings.get(R.string.dl_kernel_size_unknown)
        }
    }
    // 显示值钳制到 total（防恢复竞态残留导致显示超总大小）
    val shown = minOf(task.downloadedSize, task.totalSize)
    val percent = (shown * 100 / task.totalSize).toInt().coerceIn(0, 100)
    return AppStrings.get(
        R.string.dl_progress_text,
        formatSize(shown),
        formatSize(task.totalSize),
        percent
    )
}

internal fun formatSize(bytes: Long): String = ByteFormat.size(bytes)

internal fun formatSpeed(bytesPerSec: Long): String = ByteFormat.speed(bytesPerSec)

internal fun formatRemain(millis: Long): String {
    if (millis < 0) return AppStrings.get(R.string.dl_calculating)
    val sec = millis / 1000
    return when {
        sec < 60 -> AppStrings.get(R.string.dl_dur_seconds, sec)
        sec < 3600 -> AppStrings.get(R.string.dl_dur_min_sec, sec / 60, sec % 60)
        else -> AppStrings.get(R.string.dl_dur_hour_min, sec / 3600, (sec % 3600) / 60)
    }
}

@Composable
private fun AddDownloadDialog(
    show: Boolean,
    /** 深链接预填的直链 / 磁力（空 = 用户自己输入） */
    initialUrl: String = "",
    onDismiss: () -> Unit,
    onConfirm: (url: String, name: String) -> Unit
) {
    val haptics = rememberHaptics()
    var url by remember { mutableStateOf(initialUrl) }
    var name by remember { mutableStateOf("") }
    // 每次打开弹窗时同步预填直链并计算默认落盘名（退场帧保持原值不突闪）
    LaunchedEffect(show, initialUrl) {
        if (show) {
            url = initialUrl
            name = when {
                initialUrl.isBlank() -> ""
                MagnetLink.isMagnet(initialUrl) -> MagnetLink.displayName(initialUrl)
                else -> initialUrl.substringAfterLast('/').take(80)
            }
        }
    }

    GlassOverlayDialog(
        show = show,
        onDismissRequest = onDismiss,
        title = AppStrings.get(R.string.dl_add_task)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = AppStrings.get(R.string.dl_save_to_dir, Environment.DIRECTORY_DOWNLOADS),
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceSecondary
            )
            SyncedGlassTextField(
                value = url,
                onValueChange = {
                    url = it
                    if (name.isBlank()) name = it.substringAfterLast('/').take(80)
                },
                modifier = Modifier.fillMaxWidth(),
                label = AppStrings.get(R.string.dl_url_placeholder),
                useLabelAsPlaceholder = true,
                singleLine = true
            )
            SyncedGlassTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = AppStrings.get(R.string.dl_name_placeholder),
                useLabelAsPlaceholder = true,
                singleLine = true
            )
            Spacer(modifier = Modifier.height(6.dp))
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
                        onConfirm(url.trim(), name.trim())
                    },
                    enabled = url.isNotBlank() && name.isNotBlank(),
                    role = GlassDialogButtonRole.Primary,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.dl_start_download), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}
