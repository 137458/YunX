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

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.text.format.DateFormat as AndroidDateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.disabled
import com.yunx.app.ui.AppSnackbarHost
import com.yunx.app.ui.components.BlurredBar
import com.yunx.app.ui.components.GlassOverlayDialog
import com.yunx.app.ui.components.LocalBlurBackdrop
import com.yunx.app.ui.components.SyncedTextField
import com.yunx.app.ui.components.blurBackdropSource
import com.yunx.app.ui.components.rememberBlurBackdrop
import com.yunx.app.ui.components.rememberSymbolVector
import com.yunx.app.ui.skin.rememberSkinShape
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.AddBookmark
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Bookmark
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.CloudFill
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Error1
import top.yukonga.miuix.kmp.icon.symbol.Folder
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.Play
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Search
import com.yunx.app.ui.skin.Button
import com.yunx.app.ui.skin.Card
import com.yunx.app.ui.skin.CardDefaults
import com.yunx.app.ui.skin.Checkbox
import com.yunx.app.ui.skin.CircularProgressIndicator
import com.yunx.app.ui.skin.HorizontalDivider
import com.yunx.app.ui.skin.Icon
import com.yunx.app.ui.skin.IconButton
import com.yunx.app.ui.skin.SkinScaffold as Scaffold
import com.yunx.app.ui.skin.Surface
import com.yunx.app.ui.skin.Text
import com.yunx.app.ui.skin.TextButton
import com.yunx.app.ui.skin.SkinTopAppBar as TopAppBar
import com.yunx.app.ui.skin.SkinGlassDialogButton as GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import com.yunx.app.ui.skin.SkinTheme as MiuixTheme
import com.yunx.app.ui.skin.rememberSkinChromeScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.yunx.app.R
import com.yunx.app.data.db.BookmarkEntity
import com.yunx.app.data.db.HistoryEntity
import com.yunx.app.data.db.matchesHistory
import com.yunx.app.data.network.SharePlatform
import com.yunx.app.data.network.video.VideoPlatform
import com.yunx.app.ui.SnackbarController
import com.yunx.app.ui.components.OperationSheet
import com.yunx.app.ui.items.logoRes
import com.yunx.app.ui.rememberGlobalSnackbarHostState
import com.yunx.app.ui.viewmodel.BookmarkViewModel
import com.yunx.app.ui.viewmodel.HistoryViewModel
import com.yunx.app.util.AppStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class HistoryFilter { ALL, VIDEO, DRIVE }

private data class HistoryPlatform(val name: String, val logo: Int?)

private data class HistoryDayGroup(
    val dayStart: Long,
    val label: String,
    val items: List<HistoryEntity>
)

/** 解析历史：搜索、按日期分组、封面预览与操作弹层；收藏可提供给其他页面共享。 */
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    bookmarkViewModel: BookmarkViewModel,
    onBack: () -> Unit,
    onResolve: (HistoryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val history by viewModel.history.collectAsState()
    val bookmarks by bookmarkViewModel.bookmarks.collectAsState()
    val categories by bookmarkViewModel.categories.collectAsState()
    HistoryContent(
        history = history,
        bookmarks = bookmarks,
        categories = categories,
        deletingSelection = viewModel.deletingSelection,
        loadFailed = viewModel.loadFailed,
        onBack = onBack,
        onResolve = onResolve,
        onDelete = viewModel::delete,
        onDeleteSelected = viewModel::deleteSelected,
        onClear = viewModel::clear,
        onBookmark = bookmarkViewModel::addHistoryBookmark,
        onRetry = viewModel::retry,
        modifier = modifier
    )
}

/** 列表交互与数据写入分开，便于验证搜索、分组、长按、取消多选及收藏弹窗。 */
@Composable
internal fun HistoryContent(
    history: List<HistoryEntity>?,
    bookmarks: List<BookmarkEntity>,
    categories: List<String>,
    deletingSelection: Boolean,
    onBack: () -> Unit,
    onResolve: (HistoryEntity) -> Unit,
    onDelete: (String) -> Unit,
    onDeleteSelected: (Set<String>, () -> Unit) -> Unit,
    onClear: () -> Unit,
    onBookmark: (HistoryEntity, String, String) -> Unit,
    loadFailed: Boolean = false,
    onRetry: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snackbarHostState = rememberGlobalSnackbarHostState()
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var filter by rememberSaveable { mutableStateOf(HistoryFilter.ALL) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var multiSelectMode by rememberSaveable { mutableStateOf(false) }
    var selectedIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var pendingDeleteIds by remember { mutableStateOf<Set<String>?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var addingBookmark by remember { mutableStateOf<HistoryEntity?>(null) }
    var actionItem by remember { mutableStateOf<HistoryEntity?>(null) }
    val entries = history.orEmpty()

    val filtered = remember(history, filter, query) {
        history.orEmpty()
            .filter { item ->
                when (filter) {
                    HistoryFilter.ALL -> true
                    HistoryFilter.DRIVE -> item.sourceType != HistoryEntity.SOURCE_VIDEO
                    HistoryFilter.VIDEO -> item.sourceType == HistoryEntity.SOURCE_VIDEO
                }
            }
            .filter { item -> item.matchesHistoryQuery(query) }
    }
    val sections = remember(filtered) { buildHistoryDayGroups(filtered) }
    val selected = remember(selectedIds) { selectedIds.toSet() }
    val bookmarkedIds = remember(history, bookmarks) {
        history.orEmpty().filter { item -> bookmarks.any { it.matchesHistory(item) } }
            .mapTo(mutableSetOf()) { it.id }
    }
    val allSelected = filtered.isNotEmpty() && filtered.all { it.id in selected }

    fun closeSearch() {
        searchOpen = false
        query = ""
        focusManager.clearFocus()
    }
    fun exitSelection() {
        multiSelectMode = false
        selectedIds = emptyList()
    }
    fun toggleSelection(id: String) {
        selectedIds = if (id in selected) selectedIds - id else selectedIds + id
    }
    fun back() {
        when {
            multiSelectMode -> exitSelection()
            searchOpen -> closeSearch()
            else -> onBack()
        }
    }

    // 列表被其他操作更新时剔除已不存在的选中项，避免对旧条目执行删除。
    LaunchedEffect(history) {
        if (history != null) {
            val existingIds = history.mapTo(mutableSetOf()) { it.id }
            selectedIds = selectedIds.filter { it in existingIds }
            if (history.isEmpty()) {
                if (multiSelectMode) exitSelection()
                if (searchOpen) closeSearch()
            }
        }
    }
    LaunchedEffect(searchOpen) {
        if (searchOpen && !history.isNullOrEmpty()) {
            // 等搜索框完成组合和布局后再请求焦点，避免 FocusRequester 尚未 attach 时崩溃。
            withFrameNanos { }
            focusRequester.requestFocus()
        }
    }
    // 仅在多选或搜索展开时拦截系统返回，正常退出全屏页交给 NavHost 预测性返回（AGENTS §3.3）
    BackHandler(enabled = multiSelectMode || searchOpen) { back() }

    val backdrop = rememberBlurBackdrop()
    val scrollBehavior = rememberSkinChromeScrollBehavior()
    CompositionLocalProvider(LocalBlurBackdrop provides backdrop) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            scrollBehavior = scrollBehavior,
            topBar = {
                BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                    TopAppBar(
                        title = if (multiSelectMode) {
                            stringResource(R.string.rs_selected_count, selected.size)
                        } else {
                            stringResource(R.string.rs_history_title)
                        },
                        color = if (backdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface,
                        scrollBehavior = scrollBehavior,
                        navigationIcon = {
                            val description = when {
                                multiSelectMode -> stringResource(R.string.rs_cancel_selection)
                                searchOpen -> stringResource(R.string.rs_history_search_close)
                                else -> stringResource(R.string.rs_back)
                            }
                            IconButton(onClick = { back() }, enabled = !deletingSelection) {
                                Icon(rememberSymbolVector(MiuixIcons.Symbol.Back), contentDescription = description)
                            }
                        },
                        actions = {
                            if (multiSelectMode) {
                                TextButton(
                                    text = stringResource(if (allSelected) R.string.rs_deselect_all else R.string.rs_select_all),
                                    enabled = !deletingSelection,
                                    onClick = {
                                        selectedIds = if (allSelected) emptyList() else filtered.map { it.id }
                                    }
                                )
                                IconButton(
                                    enabled = selected.isNotEmpty() && !deletingSelection,
                                    onClick = { pendingDeleteIds = selected.toSet() }
                                ) {
                                    Icon(rememberSymbolVector(MiuixIcons.Symbol.Delete), contentDescription = stringResource(R.string.rs_delete))
                                }
                            } else if (!history.isNullOrEmpty() && !loadFailed) {
                                IconButton(
                                    enabled = !deletingSelection,
                                    onClick = {
                                        if (searchOpen) closeSearch() else searchOpen = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = rememberSymbolVector(if (searchOpen) MiuixIcons.Symbol.Close1 else MiuixIcons.Symbol.Search),
                                        contentDescription = stringResource(
                                            if (searchOpen) R.string.rs_history_search_close else R.string.rs_history_search
                                        )
                                    )
                                }
                                IconButton(
                                    enabled = !deletingSelection,
                                    onClick = { showClearConfirm = true }
                                ) {
                                    Icon(
                                        rememberSymbolVector(MiuixIcons.Symbol.Delete),
                                        contentDescription = stringResource(R.string.rs_history_clear)
                                    )
                                }
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MiuixTheme.colorScheme.surface)
                    .blurBackdropSource(backdrop)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when {
                        loadFailed -> HistoryError(onRetry = onRetry)
                        history == null -> Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator() }
                        entries.isEmpty() -> HistoryEmpty(onAction = onBack)
                        else -> {
                            AnimatedVisibility(
                                visible = searchOpen,
                                enter = expandVertically(animationSpec = tween(240)) + fadeIn(tween(240)),
                                exit = shrinkVertically(animationSpec = tween(190)) + fadeOut(tween(190))
                            ) {
                                HistorySearchField(
                                    query = query,
                                    onQueryChange = { query = it },
                                    onClear = { query = "" },
                                    focusRequester = focusRequester
                                )
                            }
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                                contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
                            ) {
                                item(key = "header") {
                                    Box(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp)) {
                                        HistoryHeader(entries)
                                    }
                                }
                                item(key = "filters") {
                                    HistoryFilterBar(
                                        filter = filter,
                                        enabled = !deletingSelection,
                                        onSelect = { option ->
                                            if (filter != option) exitSelection()
                                            filter = option
                                        }
                                    )
                                }
                                if (query.isNotBlank() && filtered.isNotEmpty()) {
                                    item(key = "search-summary") {
                                        Text(
                                            text = stringResource(R.string.rs_history_search_summary, filtered.size),
                                            style = MiuixTheme.textStyles.body2,
                                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 6.dp)
                                        )
                                    }
                                }
                                if (filtered.isEmpty()) {
                                    item(key = "no-results") {
                                        HistoryNoResults(
                                            query = query,
                                            onClearSearch = { query = "" }
                                        )
                                    }
                                } else {
                                    sections.forEach { section ->
                                        item(key = "day-${section.dayStart}") {
                                            HistoryDayHeader(section.label, section.items.size)
                                        }
                                        items(section.items, key = { it.id }) { item ->
                                            HistoryRow(
                                                item = item,
                                                multiSelectMode = multiSelectMode,
                                                selected = item.id in selected,
                                                enabled = !deletingSelection,
                                                onClick = {
                                                    if (multiSelectMode) toggleSelection(item.id) else onResolve(item)
                                                },
                                                onLongClick = {
                                                    multiSelectMode = true
                                                    if (item.id !in selected) selectedIds = selectedIds + item.id
                                                },
                                                onMore = { actionItem = item }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                AppSnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                )
            }
        }

    GlassOverlayDialog(
        show = pendingDeleteIds != null,
        onDismissRequest = { if (!deletingSelection) pendingDeleteIds = null },
        title = stringResource(R.string.rs_history_delete_selected_title),
        summary = stringResource(
            R.string.rs_history_delete_selected_message,
            pendingDeleteIds?.size ?: 0
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassDialogButton(
                onClick = { pendingDeleteIds = null },
                role = GlassDialogButtonRole.Normal,
                modifier = Modifier.weight(1f),
                enabled = !deletingSelection
            ) {
                Text(stringResource(R.string.rs_cancel), style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                onClick = {
                    pendingDeleteIds?.let { ids ->
                        onDeleteSelected(ids) {
                            pendingDeleteIds = null
                            exitSelection()
                        }
                    }
                },
                role = GlassDialogButtonRole.Destructive,
                modifier = Modifier.weight(1f),
                enabled = !deletingSelection
            ) {
                Text(stringResource(R.string.rs_delete), style = MiuixTheme.textStyles.button)
            }
        }
    }
    GlassOverlayDialog(
        show = showClearConfirm,
        onDismissRequest = { showClearConfirm = false },
        title = stringResource(R.string.rs_history_clear_confirm_title),
        summary = stringResource(
            R.string.rs_history_clear_confirm_message,
            history?.size ?: 0
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassDialogButton(
                onClick = { showClearConfirm = false },
                role = GlassDialogButtonRole.Normal,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.rs_cancel), style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                onClick = {
                    showClearConfirm = false
                    onClear()
                },
                role = GlassDialogButtonRole.Destructive,
                modifier = Modifier.weight(1f),
                enabled = !deletingSelection
            ) {
                Text(stringResource(R.string.rs_history_clear_action), style = MiuixTheme.textStyles.button)
            }
        }
    }
    addingBookmark?.let { item ->
        AddToBookmarkDialog(
            title = item.displayTitle(),
            initialCategory = BookmarkEntity.DEFAULT_CATEGORY,
            categories = categories,
            onConfirm = { title, category ->
                addingBookmark = null
                onBookmark(item, title, category)
            },
            onDismiss = { addingBookmark = null }
        )
    }
    actionItem?.let { item ->
        val platform = historyPlatform(item)
        val bookmarked = item.id in bookmarkedIds
        OperationSheet(
            busy = false,
            onDismiss = { actionItem = null }
        ) {
            HistoryActionSheet(
                item = item,
                platform = platform,
                bookmarked = bookmarked,
                onResolve = {
                    actionItem = null
                    onResolve(item)
                },
                onCopyLink = {
                    actionItem = null
                    copyHistoryText(context, item.link)
                    SnackbarController.show(AppStrings.get(R.string.rs_history_link_copied))
                },
                onCopyPwd = {
                    actionItem = null
                    copyHistoryText(context, item.pwd)
                    SnackbarController.show(AppStrings.get(R.string.rs_history_pwd_copied))
                },
                onBookmark = {
                    actionItem = null
                    addingBookmark = item
                },
                onDelete = {
                    actionItem = null
                    onDelete(item.id)
                }
            )
        }
    }
    }
}

@Composable
private fun HistoryHeader(history: List<HistoryEntity>) {
    val videoCount = history.count { it.sourceType == HistoryEntity.SOURCE_VIDEO }
    val driveCount = history.size - videoCount
    val foreground = MiuixTheme.colorScheme.onSurface
    val shape = rememberSkinShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        MiuixTheme.colorScheme.primaryContainer,
                        MiuixTheme.colorScheme.secondaryContainer
                    )
                )
            )
    ) {
        Icon(
            rememberSymbolVector(MiuixIcons.Symbol.Refresh),
            contentDescription = null,
            tint = foreground,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 12.dp, y = 22.dp)
                .size(128.dp)
                .alpha(0.08f)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = foreground.copy(alpha = 0.1f),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            rememberSymbolVector(MiuixIcons.Symbol.Refresh),
                            contentDescription = null,
                            tint = foreground,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.rs_history_header_count, history.size),
                        style = MiuixTheme.textStyles.title3,
                        fontWeight = FontWeight.SemiBold,
                        color = foreground
                    )
                    Text(
                        text = stringResource(
                            R.string.rs_history_header_hint,
                            HistoryEntity.MAX_ENTRIES
                        ),
                        style = MiuixTheme.textStyles.body2,
                        color = foreground.copy(alpha = 0.72f)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                HistoryStat(
                    icon = rememberSymbolVector(MiuixIcons.Symbol.Play),
                    count = videoCount,
                    label = stringResource(R.string.rs_history_video),
                    foreground = foreground
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .width(1.dp)
                        .height(28.dp)
                        .background(foreground.copy(alpha = 0.16f))
                )
                HistoryStat(
                    icon = rememberSymbolVector(MiuixIcons.Symbol.Folder),
                    count = driveCount,
                    label = stringResource(R.string.rs_history_drive),
                    foreground = foreground
                )
            }
        }
    }
}

@Composable
private fun HistoryStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    label: String,
    foreground: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            contentDescription = null,
            tint = foreground.copy(alpha = 0.75f),
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = count.toString(),
            style = MiuixTheme.textStyles.title2,
            fontWeight = FontWeight.Bold,
            color = foreground
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MiuixTheme.textStyles.footnote1,
            color = foreground.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun HistoryFilterBar(
    filter: HistoryFilter,
    enabled: Boolean,
    onSelect: (HistoryFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HistoryFilter.entries.forEach { option ->
            val selectedOption = filter == option
            val label = when (option) {
                HistoryFilter.ALL -> stringResource(R.string.rs_all)
                HistoryFilter.DRIVE -> stringResource(R.string.rs_history_drive)
                HistoryFilter.VIDEO -> stringResource(R.string.rs_history_video)
            }
            Surface(
                modifier = Modifier
                    .selectable(
                        selected = selectedOption,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onSelect(option) }
                    )
                    .semantics(mergeDescendants = true) {},
                shape = CircleShape,
                color = if (selectedOption) {
                    MiuixTheme.colorScheme.primaryContainer
                } else {
                    MiuixTheme.colorScheme.surfaceContainerHigh
                }
            ) {
                Text(
                    text = label,
                    style = MiuixTheme.textStyles.footnote1,
                    color = if (selectedOption) {
                        MiuixTheme.colorScheme.onPrimaryContainer
                    } else {
                        MiuixTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun HistorySearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    focusRequester: FocusRequester
) {
    SyncedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
            .focusRequester(focusRequester),
        label = stringResource(R.string.rs_history_search_hint),
        useLabelAsPlaceholder = true,
        leadingIcon = {
            Icon(rememberSymbolVector(MiuixIcons.Symbol.Search), contentDescription = null, modifier = Modifier.size(20.dp))
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        rememberSymbolVector(MiuixIcons.Symbol.Close1),
                        contentDescription = stringResource(R.string.rs_history_search_clear),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        },
        singleLine = true
    )
}

@Composable
private fun HistoryDayHeader(label: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.title4,
            fontWeight = FontWeight.SemiBold,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = stringResource(R.string.rs_history_day_count, count),
            style = MiuixTheme.textStyles.footnote2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryRow(
    item: HistoryEntity,
    multiSelectMode: Boolean,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMore: () -> Unit
) {
    val platform = historyPlatform(item)
    val dateText = remember(item.lastResolvedAt) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(item.lastResolvedAt))
    }
    val meta = historyMeta(item)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(rememberSkinShape(24.dp))
            .semantics(mergeDescendants = true) {
                role = if (multiSelectMode) Role.Checkbox else Role.Button
                if (multiSelectMode) this.selected = selected
                if (!enabled) disabled()
            },
        onClick = onClick.takeIf { enabled },
        onLongPress = onLongClick.takeIf { enabled },
        colors = CardDefaults.defaultColors(
            color = if (selected && multiSelectMode) {
                MiuixTheme.colorScheme.secondaryContainer
            } else {
                MiuixTheme.colorScheme.surfaceContainer
            }
        ),
        insideMargin = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, end = 4.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (multiSelectMode) {
                Checkbox(
                    state = ToggleableState(selected),
                    onClick = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(2.dp))
            }
            HistoryThumbnail(item = item, platform = platform, modifier = Modifier.size(64.dp, 80.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HistoryPlatformMark(platform = platform, size = 14)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = platform.name,
                        style = MiuixTheme.textStyles.footnote2,
                        fontWeight = FontWeight.SemiBold,
                        color = MiuixTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .size(3.dp)
                            .background(
                                MiuixTheme.colorScheme.onSurfaceVariantSummary.copy(alpha = 0.5f),
                                CircleShape
                            )
                    )
                    Text(
                        text = dateText,
                        style = MiuixTheme.textStyles.footnote2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        maxLines = 1
                    )
                    Spacer(Modifier.weight(1f))
                    if (!multiSelectMode) {
                        IconButton(onClick = onMore, modifier = Modifier.size(28.dp)) {
                            Icon(
                                rememberSymbolVector(MiuixIcons.Symbol.More),
                                contentDescription = stringResource(R.string.rs_history_more),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = item.displayTitle(),
                    style = MiuixTheme.textStyles.title3,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (meta.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = rememberSymbolVector(
                                if (item.sourceType == HistoryEntity.SOURCE_VIDEO) {
                                    MiuixIcons.Symbol.Info
                                } else {
                                    MiuixIcons.Symbol.Folder
                                }
                            ),
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = meta,
                            style = MiuixTheme.textStyles.footnote2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryThumbnail(
    item: HistoryEntity,
    platform: HistoryPlatform,
    modifier: Modifier = Modifier
) {
    val shape = rememberSkinShape(12.dp)
    val isVideo = item.sourceType == HistoryEntity.SOURCE_VIDEO
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        MiuixTheme.colorScheme.primaryContainer,
                        MiuixTheme.colorScheme.secondaryContainer
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier.matchParentSize(),
            contentAlignment = Alignment.Center
        ) {
            if (platform.logo != null) {
                Image(
                    painter = painterResource(platform.logo),
                    contentDescription = null,
                    modifier = Modifier.size(30.dp)
                )
            } else {
                Icon(
                    imageVector = rememberSymbolVector(
                        if (isVideo) {
                            MiuixIcons.Symbol.Play
                        } else {
                            MiuixIcons.Symbol.Folder
                        }
                    ),
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.onSurface,
                    modifier = Modifier.size(27.dp)
                )
            }
        }
        secureCoverUrl(item.cover)?.let { cover ->
            AsyncImage(
                model = cover,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
        if (isVideo) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(5.dp)
                    .size(22.dp)
                    .background(Color.Black.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    rememberSymbolVector(MiuixIcons.Symbol.Play),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .size(18.dp)
                    .background(MiuixTheme.colorScheme.surface.copy(alpha = 0.82f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    rememberSymbolVector(MiuixIcons.Symbol.CloudFill),
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.primary,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

@Composable
private fun HistoryPlatformMark(platform: HistoryPlatform, size: Int) {
    if (platform.logo != null) {
        Image(
            painter = painterResource(platform.logo),
            contentDescription = null,
            modifier = Modifier.size(size.dp)
        )
    } else {
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MiuixTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                rememberSymbolVector(MiuixIcons.Symbol.Link),
                contentDescription = null,
                tint = MiuixTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size((size * 0.65f).dp)
            )
        }
    }
}

@Composable
private fun HistoryEmpty(onAction: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MiuixTheme.colorScheme.primaryContainer,
                            MiuixTheme.colorScheme.secondaryContainer
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                rememberSymbolVector(MiuixIcons.Symbol.Refresh),
                contentDescription = null,
                modifier = Modifier.size(42.dp),
                tint = MiuixTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            stringResource(R.string.rs_history_empty),
            style = MiuixTheme.textStyles.title2
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.rs_history_empty_hint),
            style = MiuixTheme.textStyles.body1,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onAction) {
            Icon(rememberSymbolVector(MiuixIcons.Symbol.Link), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.rs_history_empty_action))
        }
    }
}

@Composable
private fun HistoryError(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            rememberSymbolVector(MiuixIcons.Symbol.Error1),
            contentDescription = null,
            modifier = Modifier.size(44.dp),
            tint = MiuixTheme.colorScheme.error
        )
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(R.string.rs_history_error),
            style = MiuixTheme.textStyles.title3,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            stringResource(R.string.rs_history_error_hint),
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Icon(rememberSymbolVector(MiuixIcons.Symbol.Refresh), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.rs_history_retry))
        }
    }
}

@Composable
private fun HistoryNoResults(query: String, onClearSearch: () -> Unit) {
    val searching = query.isNotBlank()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, top = 32.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = rememberSymbolVector(if (searching) MiuixIcons.Symbol.Search else MiuixIcons.Symbol.Close1),
            contentDescription = null,
            modifier = Modifier.size(34.dp),
            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(
                if (searching) R.string.rs_history_no_matches else R.string.rs_history_no_category
            ),
            style = MiuixTheme.textStyles.body1,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
        )
        if (searching) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.rs_history_no_matches_hint),
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            TextButton(
                text = stringResource(R.string.rs_history_clear_search),
                onClick = onClearSearch
            )
        }
    }
}

@Composable
private fun HistoryActionSheet(
    item: HistoryEntity,
    platform: HistoryPlatform,
    bookmarked: Boolean,
    onResolve: () -> Unit,
    onCopyLink: () -> Unit,
    onCopyPwd: () -> Unit,
    onBookmark: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HistoryThumbnail(
            item = item,
            platform = platform,
            modifier = Modifier.size(64.dp, 80.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.displayTitle(),
                style = MiuixTheme.textStyles.title4,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${platform.name} · ${historyAbsoluteTime(item.lastResolvedAt)}",
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
    HorizontalDivider(color = MiuixTheme.colorScheme.dividerLine.copy(alpha = 0.5f))
    HistoryActionRow(
        icon = rememberSymbolVector(MiuixIcons.Symbol.Refresh),
        title = stringResource(R.string.rs_history_reparse),
        subtitle = stringResource(R.string.rs_history_reparse_hint),
        onClick = onResolve
    )
    HistoryActionRow(
        icon = rememberSymbolVector(MiuixIcons.Symbol.Copy),
        title = stringResource(R.string.rs_history_copy_link),
        onClick = onCopyLink
    )
    if (item.pwd.isNotBlank()) {
        HistoryActionRow(
            icon = rememberSymbolVector(MiuixIcons.Symbol.Link),
            title = stringResource(R.string.rs_history_copy_pwd),
            onClick = onCopyPwd
        )
    }
    HistoryActionRow(
        icon = rememberSymbolVector(if (bookmarked) MiuixIcons.Symbol.Bookmark else MiuixIcons.Symbol.AddBookmark),
        title = stringResource(
            if (bookmarked) R.string.rs_history_bookmarked else R.string.rs_add_to_bookmark
        ),
        enabled = !bookmarked,
        muted = bookmarked,
        onClick = onBookmark
    )
    HistoryActionRow(
        icon = rememberSymbolVector(MiuixIcons.Symbol.Delete),
        title = stringResource(R.string.rs_history_delete),
        error = true,
        onClick = onDelete
    )
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun HistoryActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String? = null,
    enabled: Boolean = true,
    muted: Boolean = false,
    error: Boolean = false,
    onClick: () -> Unit
) {
    val color = when {
        error -> MiuixTheme.colorScheme.error
        muted -> MiuixTheme.colorScheme.onSurfaceVariantSummary
        else -> MiuixTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) color else MiuixTheme.colorScheme.onSurfaceVariantSummary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (enabled) color else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                style = MiuixTheme.textStyles.body1
            )
            subtitle?.let {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = it,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    style = MiuixTheme.textStyles.body2
                )
            }
        }
    }
}

private fun buildHistoryDayGroups(items: List<HistoryEntity>): List<HistoryDayGroup> {
    val today = startOfDay(System.currentTimeMillis())
    val groups = LinkedHashMap<Long, MutableList<HistoryEntity>>()
    items.forEach { item ->
        val day = startOfDay(item.lastResolvedAt)
        groups.getOrPut(day) { mutableListOf() }.add(item)
    }
    return groups.map { (day, entries) ->
        HistoryDayGroup(
            dayStart = day,
            label = historyDayLabel(day, today),
            items = entries
        )
    }
}

private fun startOfDay(timestamp: Long): Long = Calendar.getInstance().apply {
    timeInMillis = timestamp
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun historyDayLabel(dayStart: Long, todayStart: Long): String {
    val locale = Locale.getDefault()
    val days = ((todayStart - dayStart) / 86_400_000L).toInt()
    return when {
        days == 0 -> AppStrings.get(R.string.rs_history_today)
        days == 1 -> AppStrings.get(R.string.rs_history_yesterday)
        days in 2..6 -> SimpleDateFormat("EEEE", locale).format(Date(dayStart))
        else -> {
            val day = Calendar.getInstance().apply { timeInMillis = dayStart }
            val today = Calendar.getInstance().apply { timeInMillis = todayStart }
            val sameYear = day.get(Calendar.YEAR) == today.get(Calendar.YEAR)
            val pattern = AndroidDateFormat.getBestDateTimePattern(
                locale,
                if (sameYear) "MMMd" else "yMMMd"
            )
            SimpleDateFormat(pattern, locale).format(Date(dayStart))
        }
    }
}

private fun historyAbsoluteTime(timestamp: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))

private fun HistoryEntity.displayTitle(): String = title.trim().ifBlank { link }

private fun HistoryEntity.matchesHistoryQuery(query: String): Boolean {
    if (query.isBlank()) return true
    val platform = historyPlatform(this)
    val kind = if (sourceType == HistoryEntity.SOURCE_VIDEO) {
        AppStrings.get(R.string.rs_history_video)
    } else {
        AppStrings.get(R.string.rs_history_drive)
    }
    val haystack = listOf(
        title,
        displayTitle(),
        platform.name,
        author,
        link,
        pwd,
        detail,
        kind
    ).joinToString(" ").lowercase(Locale.getDefault())
    return query.trim().lowercase(Locale.getDefault())
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .all { haystack.contains(it) }
}

@Composable
private fun historyMeta(item: HistoryEntity): String {
    val pwdText = if (item.pwd.isNotBlank()) {
        stringResource(R.string.rs_history_pwd_meta, item.pwd)
    } else {
        ""
    }
    return buildList {
        if (item.sourceType == HistoryEntity.SOURCE_VIDEO && item.author.isNotBlank()) {
            add(item.author)
        }
        if (item.detail.isNotBlank()) add(item.detail)
        if (pwdText.isNotBlank()) add(pwdText)
    }.joinToString(" · ")
}

private fun historyPlatform(item: HistoryEntity): HistoryPlatform {
    if (item.sourceType == HistoryEntity.SOURCE_VIDEO) {
        val platform = VideoPlatform.entries.firstOrNull { it.name == item.platform }
        return HistoryPlatform(
            name = platform?.displayName
                ?: item.platform.ifBlank { AppStrings.get(R.string.rs_history_video) },
            logo = platform?.logoRes()
        )
    }
    val platform = SharePlatform.entries.firstOrNull { it.name == item.platform }
    return HistoryPlatform(
        name = when {
            item.platform == SharePlatform.GITHUB.name -> "GitHub"
            platform != null -> platform.displayName
            else -> item.platform.ifBlank { AppStrings.get(R.string.rs_history_drive) }
        },
        logo = platform?.logoRes()
    )
}

private fun secureCoverUrl(cover: String): String? {
    val value = cover.trim()
    if (value.isBlank()) return null
    return when {
        value.startsWith("//") -> "https:$value"
        value.startsWith("http://") -> "https://${value.removePrefix("http://")}"
        else -> value
    }
}

private fun copyHistoryText(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("yunx_history", text))
}
