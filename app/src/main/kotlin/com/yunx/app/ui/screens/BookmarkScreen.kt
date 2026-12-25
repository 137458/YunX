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

import android.content.ClipboardManager
import android.content.ClipData
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.yunx.app.ui.components.SymbolBackIcon
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yunx.app.data.db.BookmarkEntity
import com.yunx.app.data.network.ShareLinkParser
import com.yunx.app.data.network.SharePlatform
import com.yunx.app.R
import com.yunx.app.ui.components.blurBackdropSource
import com.yunx.app.ui.components.EmptyState
import com.yunx.app.ui.components.GlassOverlayDialog
import com.yunx.app.ui.components.LocalBlurBackdrop
import com.yunx.app.ui.components.OperationSheet
import com.yunx.app.ui.components.SyncedGlassTextField
import com.yunx.app.ui.components.rememberBlurBackdrop
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.ui.components.rememberSymbolVector
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassScrollableTabRow
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Bookmark
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Edit
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.Add
import com.yunx.app.ui.SnackbarController
import com.yunx.app.ui.viewmodel.BookmarkViewModel
import com.yunx.app.util.AppStrings
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/** 「自定义分类」虚拟选项标识（不参与持久化，仅用于弹窗交互） */
private const val CUSTOM_CATEGORY = "__custom__"

/**
 * 收藏网盘链接页：分类筛选 + 收藏列表，支持新增 / 解析 / 复制 / 修改分类 / 删除。
 * Miuix 0.9.5-rc06 原生玻璃组件驱动：GlassTopAppBar、GlassScrollableTabRow、GlassOverlayDialog、SyncedGlassTextField、GlassDialogButton。
 */
@Composable
fun BookmarkScreen(
    viewModel: BookmarkViewModel,
    onBack: () -> Unit,
    /** 点击收藏 → 关闭本页并切到解析页自动解析该链接 */
    onResolve: (link: String, pwd: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val bookmarks by viewModel.bookmarks.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val context = LocalContext.current

    // null 表示「全部」
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingBookmark by remember { mutableStateOf<BookmarkEntity?>(null) }
    var menuBookmark by remember { mutableStateOf<BookmarkEntity?>(null) }
    // 待确认删除的收藏：删除不可逆，先弹确认框再落库
    var pendingDelete by remember { mutableStateOf<BookmarkEntity?>(null) }

    val filtered = remember(bookmarks, selectedCategory) {
        val cat = selectedCategory
        if (cat == null) bookmarks else bookmarks.filter { it.category == cat }
    }

    val scrollBehavior = MiuixScrollBehavior()
    val backdrop = rememberBlurBackdrop()
    val haptics = rememberHaptics()
    var lastEditingBookmark by remember { mutableStateOf<BookmarkEntity?>(null) }
    if (editingBookmark != null) lastEditingBookmark = editingBookmark
    var lastMenuBookmark by remember { mutableStateOf<BookmarkEntity?>(null) }
    if (menuBookmark != null) lastMenuBookmark = menuBookmark
    var lastPendingDelete by remember { mutableStateOf<BookmarkEntity?>(null) }
    if (pendingDelete != null) lastPendingDelete = pendingDelete

    // 返回由 NavHost 处理（本页已是 destination），系统预测性返回动画得以保留

    CompositionLocalProvider(LocalBlurBackdrop provides backdrop) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            GlassTopAppBar(
                title = AppStrings.get(R.string.rs_bookmarks_title),
                progressiveBlur = backdrop != null,
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    GlassIconButton(
                        onClick = {
                            haptics.tick()
                            onBack()
                        }
                    ) {
                        SymbolBackIcon(contentDescription = AppStrings.get(R.string.csa_back))
                    }
                },
                actions = {
                    GlassIconButton(
                        onClick = {
                            haptics.tick()
                            showAddDialog = true
                        }
                    ) {
                        Icon(
                            imageVector = rememberSymbolVector(MiuixIcons.Symbol.Add),
                            contentDescription = AppStrings.get(R.string.rs_add_bookmark),
                            tint = MiuixTheme.colorScheme.onBackground,
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MiuixTheme.colorScheme.surface)
                .blurBackdropSource(backdrop)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .overScrollVertical()
                    .scrollEndHaptic()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = innerPadding.calculateTopPadding() + 8.dp,
                    end = 16.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            // 分类筛选：作为列表头部，随列表一起上下滚动
            item(key = "categories") {
                CategoryFilterBar(
                    categories = categories,
                    selected = selectedCategory,
                    onSelect = { selectedCategory = it }
                )
            }

            if (filtered.isEmpty()) {
                // 区分「完全没有收藏」与「当前分类下没有收藏」：两者文案与出口操作都不同，
                // 否则筛选为空时会误报「还没有收藏任何网盘链接」，用户无法理解。
                item(key = "empty") {
                    EmptyBookmark(
                        filtered = bookmarks.isNotEmpty(),
                        onAdd = { showAddDialog = true },
                        onClearFilter = { selectedCategory = null }
                    )
                }
            } else {
                items(filtered, key = { it.id }, contentType = { "bookmark" }) { bookmark ->
                    BookmarkRow(
                        bookmark = bookmark,
                        onClick = { onResolve(bookmark.link, bookmark.pwd) },
                        onLongClick = { menuBookmark = bookmark }
                    )
                }
            }
        }
        }

        // 添加收藏弹窗（常驻 GlassOverlayDialog）
        AddBookmarkDialog(
            show = showAddDialog,
            categories = categories,
            onConfirm = { link, title, category, pwd ->
                showAddDialog = false
                val parsed = ShareLinkParser.parse(link)
                viewModel.addBookmark(
                    link = link,
                    title = title,
                    platform = parsed?.platform?.name.orEmpty(),
                    pwd = pwd.ifBlank { parsed?.pwd.orEmpty() },
                    category = category
                )
            },
            onDismiss = { showAddDialog = false }
        )

        // 修改分类弹窗（常驻 GlassOverlayDialog，保留退场动画）
        lastEditingBookmark?.let { bookmark ->
            EditCategoryDialog(
                show = editingBookmark != null,
                currentCategory = bookmark.category,
                categories = categories,
                onConfirm = { category ->
                    viewModel.updateCategory(bookmark.id, category)
                    editingBookmark = null
                },
                onDismiss = { editingBookmark = null }
            )
        }

        // 长按操作菜单（常驻 OperationSheet + miuix-glass 玻璃抽屉，保留退场动画）
        lastMenuBookmark?.let { bookmark ->
            BookmarkMenuDialog(
                show = menuBookmark != null,
                bookmark = bookmark,
                onResolve = {
                    menuBookmark = null
                    onResolve(bookmark.link, bookmark.pwd)
                },
                onCopy = {
                    menuBookmark = null
                    copyToClipboard(context, bookmark.link)
                    SnackbarController.show(AppStrings.get(R.string.rs_link_copied))
                },
                onEditCategory = {
                    menuBookmark = null
                    editingBookmark = bookmark
                },
                onDelete = {
                    // 先关菜单再弹确认框，避免两个浮层同时挂载
                    menuBookmark = null
                    pendingDelete = bookmark
                },
                onDismiss = { menuBookmark = null }
            )
        }

        // 删除确认：常驻 GlassOverlayDialog
        lastPendingDelete?.let { target ->
            DeleteBookmarkDialog(
                show = pendingDelete != null,
                title = target.title.ifBlank { target.link },
                onConfirm = {
                    viewModel.delete(target.id)
                    pendingDelete = null
                    SnackbarController.show(AppStrings.get(R.string.vm_bookmark_deleted))
                },
                onDismiss = { pendingDelete = null }
            )
        }
    }
    }
}

/** 预置分类按当前语言展示；用户自建分类原样返回 */
private fun categoryLabel(category: String): String =
    BookmarkEntity.presetLabelRes(category)?.let { AppStrings.get(it) } ?: category

/** 分类筛选标签行：使用 Miuix 原生 GlassScrollableTabRow（采样页面玻璃背景 + 横向滚动胶囊 + 轻触感）。 */
@Composable
private fun CategoryFilterBar(
    categories: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit
) {
    val haptics = rememberHaptics()
    val backdrop = LocalBlurBackdrop.current
    val allLabel = AppStrings.get(R.string.rs_all)
    // 保留 (分类标识, 展示标签) 映射并对展示标签去重，避免用户自建同名分类触发 GlassScrollableTabRow 内部 key(label) 冲突
    val tabEntries = remember(categories, allLabel) {
        val seen = LinkedHashSet<String>()
        buildList {
            seen.add(allLabel)
            add(null to allLabel)
            categories.forEach { cat ->
                val label = categoryLabel(cat)
                if (seen.add(label)) {
                    add(cat to label)
                }
            }
        }
    }
    val tabs = remember(tabEntries) { tabEntries.map { it.second } }
    val selectedIndex = remember(tabEntries, selected) {
        tabEntries.indexOfFirst { it.first == selected }.coerceAtLeast(0)
    }
    GlassScrollableTabRow(
        tabs = tabs,
        selectedIndex = selectedIndex,
        onSelect = { index ->
            haptics.tick()
            onSelect(tabEntries.getOrNull(index)?.first)
        },
        backdrop = backdrop,
        modifier = Modifier.fillMaxWidth(),
        height = 38.dp,
        minTabWidth = 56.dp,
    )
}

/** 弹窗内分类选择标签：纯 Miuix GPU SDF squircleSurface + 轻触感反馈。 */
@Composable
private fun CategoryChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    val haptics = rememberHaptics()
    val containerColor = if (selected) {
        MiuixTheme.colorScheme.primary
    } else {
        MiuixTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = if (selected) {
        MiuixTheme.colorScheme.onPrimary
    } else {
        MiuixTheme.colorScheme.onSurface
    }
    Box(
        modifier = Modifier
            .squircleSurface(color = containerColor, cornerRadius = 10.dp)
            .clickable {
                haptics.tick()
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.footnote1,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 收藏列表项：平台 / 分类标签 + 标题 + 链接，点击解析、长按打开菜单 */
@Composable
private fun BookmarkRow(
    bookmark: BookmarkEntity,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    // 用 Miuix Card 自带的手势参数：Card 内部 pressable 会拦截 combinedClickable，
    // 直接套 combinedClickable 会导致点击/长按无反应。
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        onLongPress = onLongClick
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (bookmark.platform.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .squircleBackground(
                                color = MiuixTheme.colorScheme.surfaceContainerHigh,
                                cornerRadius = 6.dp,
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = bookmarkPlatformLabel(bookmark.platform),
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.primary,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Box(
                    // 分类名由用户自定义，必须限宽 + 单行省略，否则长分类名会撑破卡片行
                    modifier = Modifier
                        .widthIn(max = 120.dp)
                        .squircleBackground(
                            color = MiuixTheme.colorScheme.surfaceContainerHigh,
                            cornerRadius = 6.dp,
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = categoryLabel(bookmark.category),
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = bookmark.title.ifBlank { bookmark.link },
                style = MiuixTheme.textStyles.subtitle,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (bookmark.title.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = bookmark.link,
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 空状态。
 * @param filtered true 表示"有收藏但当前分类下为空"，此时应提示清除筛选而不是引导添加。
 */
@Composable
private fun EmptyBookmark(
    filtered: Boolean,
    onAdd: () -> Unit,
    onClearFilter: () -> Unit
) {
    EmptyState(
        icon = rememberSymbolVector(MiuixIcons.Symbol.Bookmark),
        title = if (filtered) AppStrings.get(R.string.vm_bookmark_empty_filtered) else AppStrings.get(R.string.rs_no_bookmarks),
        hint = if (filtered) {
            AppStrings.get(R.string.vm_bookmark_empty_filtered_hint)
        } else {
            AppStrings.get(R.string.rs_no_bookmarks_hint)
        },
        action = {
            Button(onClick = onAdd) {
                Icon(rememberSymbolVector(MiuixIcons.Symbol.Add), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(AppStrings.get(R.string.rs_add_bookmark))
            }
        }
    )
}

/** 新增收藏弹窗（常驻 GlassOverlayDialog + SyncedGlassTextField + GlassDialogButton） */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddBookmarkDialog(
    show: Boolean,
    categories: List<String>,
    onConfirm: (link: String, title: String, category: String, pwd: String) -> Unit,
    onDismiss: () -> Unit
) {
    val haptics = rememberHaptics()
    var link by remember(show) { mutableStateOf("") }
    var title by remember(show) { mutableStateOf("") }
    var pwd by remember(show) { mutableStateOf("") }
    var selectedCategory by remember(show) { mutableStateOf(BookmarkEntity.DEFAULT_CATEGORY) }
    var customCategory by remember(show) { mutableStateOf("") }
    val isCustom = selectedCategory == CUSTOM_CATEGORY
    val scrollState = rememberScrollState()

    LaunchedEffect(isCustom) {
        if (isCustom) {
            kotlinx.coroutines.delay(300)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    GlassOverlayDialog(
        show = show,
        title = AppStrings.get(R.string.rs_add_bookmark),
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 440.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SyncedGlassTextField(
                value = link,
                onValueChange = { link = it },
                label = AppStrings.get(R.string.rs_share_link_label),
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            SyncedGlassTextField(
                value = title,
                onValueChange = { title = it },
                label = AppStrings.get(R.string.rs_title_optional),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            SyncedGlassTextField(
                value = pwd,
                onValueChange = { pwd = it },
                label = AppStrings.get(R.string.rs_extract_code_optional),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text(
                text = AppStrings.get(R.string.rs_category),
                style = MiuixTheme.textStyles.subtitle,
                color = MiuixTheme.colorScheme.primary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryChip(
                    selected = isCustom,
                    label = AppStrings.get(R.string.rs_custom),
                    onClick = { selectedCategory = CUSTOM_CATEGORY }
                )
                categories.filter { it != CUSTOM_CATEGORY }.forEach { cat ->
                    CategoryChip(
                        selected = selectedCategory == cat,
                        label = categoryLabel(cat),
                        onClick = { selectedCategory = cat }
                    )
                }
            }
            AnimatedVisibility(
                visible = isCustom,
                enter = expandVertically(tween(200)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
            ) {
                SyncedGlassTextField(
                    value = customCategory,
                    onValueChange = { customCategory = it },
                    label = AppStrings.get(R.string.rs_custom_category),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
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
                    enabled = link.isNotBlank() && !(isCustom && customCategory.isBlank()),
                    onClick = {
                        haptics.confirm()
                        onConfirm(
                            link.trim(),
                            title.trim(),
                            if (isCustom) customCategory.trim() else selectedCategory,
                            pwd.trim()
                        )
                    },
                    role = GlassDialogButtonRole.Primary,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.rs_bookmark), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}

/** 解析详情页「添加至收藏」弹窗（常驻 GlassOverlayDialog + SyncedGlassTextField + GlassDialogButton） */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AddToBookmarkDialog(
    title: String,
    initialCategory: String,
    categories: List<String>,
    onConfirm: (title: String, category: String) -> Unit,
    onDismiss: () -> Unit,
    show: Boolean = true,
) {
    val haptics = rememberHaptics()
    var titleInput by remember(show, title) { mutableStateOf(title) }
    var selectedCategory by remember(show, initialCategory) { mutableStateOf(initialCategory) }
    var customCategory by remember(show) { mutableStateOf("") }
    val isCustom = selectedCategory == CUSTOM_CATEGORY

    GlassOverlayDialog(
        show = show,
        title = AppStrings.get(R.string.rs_add_to_bookmark),
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 440.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SyncedGlassTextField(
                value = titleInput,
                onValueChange = { titleInput = it },
                label = AppStrings.get(R.string.rs_title_optional),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text(
                text = AppStrings.get(R.string.rs_category),
                style = MiuixTheme.textStyles.subtitle,
                color = MiuixTheme.colorScheme.primary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryChip(
                    selected = isCustom,
                    label = AppStrings.get(R.string.rs_custom),
                    onClick = { selectedCategory = CUSTOM_CATEGORY }
                )
                categories.filter { it != CUSTOM_CATEGORY }.forEach { cat ->
                    CategoryChip(
                        selected = selectedCategory == cat,
                        label = categoryLabel(cat),
                        onClick = { selectedCategory = cat }
                    )
                }
            }
            AnimatedVisibility(
                visible = isCustom,
                enter = expandVertically(tween(200)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
            ) {
                SyncedGlassTextField(
                    value = customCategory,
                    onValueChange = { customCategory = it },
                    label = AppStrings.get(R.string.rs_custom_category),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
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
                    enabled = !(isCustom && customCategory.isBlank()),
                    onClick = {
                        haptics.confirm()
                        onConfirm(
                            titleInput.trim(),
                            if (isCustom) customCategory.trim() else selectedCategory
                        )
                    },
                    role = GlassDialogButtonRole.Primary,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.rs_bookmark), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}

/** 修改分类弹窗（常驻 GlassOverlayDialog + SyncedGlassTextField + GlassDialogButton） */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditCategoryDialog(
    show: Boolean,
    currentCategory: String,
    categories: List<String>,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val haptics = rememberHaptics()
    var selectedCategory by remember(show, currentCategory) { mutableStateOf(currentCategory) }
    var customCategory by remember(show) { mutableStateOf("") }
    val isCustom = selectedCategory == CUSTOM_CATEGORY
    val scrollState = rememberScrollState()

    LaunchedEffect(isCustom) {
        if (isCustom) {
            kotlinx.coroutines.delay(250)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    GlassOverlayDialog(
        show = show,
        title = AppStrings.get(R.string.rs_edit_category),
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 440.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CategoryChip(
                    selected = isCustom,
                    label = AppStrings.get(R.string.rs_custom),
                    onClick = { selectedCategory = CUSTOM_CATEGORY }
                )
                categories.forEach { cat ->
                    CategoryChip(
                        selected = selectedCategory == cat,
                        label = categoryLabel(cat),
                        onClick = { selectedCategory = cat }
                    )
                }
            }
            AnimatedVisibility(
                visible = isCustom,
                enter = expandVertically(tween(200)) + fadeIn(tween(200)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
            ) {
                SyncedGlassTextField(
                    value = customCategory,
                    onValueChange = { customCategory = it },
                    label = AppStrings.get(R.string.rs_custom_category),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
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
                    enabled = !(isCustom && customCategory.isBlank()),
                    onClick = {
                        haptics.confirm()
                        onConfirm(if (isCustom) customCategory.trim() else selectedCategory)
                    },
                    role = GlassDialogButtonRole.Primary,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(AppStrings.get(R.string.rs_confirm), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}

    /** 长按操作菜单（常驻 OperationSheet + miuix-glass 玻璃抽屉 + miuix-icons-symbol） */
@Composable
private fun BookmarkMenuDialog(
    show: Boolean,
    bookmark: BookmarkEntity,
    onResolve: () -> Unit,
    onCopy: () -> Unit,
    onEditCategory: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val linkIcon = rememberSymbolVector(MiuixIcons.Symbol.Link)
    val copyIcon = rememberSymbolVector(MiuixIcons.Symbol.Copy)
    val editIcon = rememberSymbolVector(MiuixIcons.Symbol.Edit)
    val deleteIcon = rememberSymbolVector(MiuixIcons.Symbol.Delete)
    OperationSheet(
        show = show,
        title = bookmark.title.ifBlank { bookmark.link },
        onDismiss = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 28.dp)
        ) {
            CloudActionItem(
                icon = linkIcon,
                title = AppStrings.get(R.string.em_what_parse),
                desc = bookmark.link,
                tint = MiuixTheme.colorScheme.primary,
                onClick = onResolve,
            )
            CloudActionItem(
                icon = copyIcon,
                title = AppStrings.get(R.string.rs_copy_link),
                desc = bookmark.link,
                tint = MiuixTheme.colorScheme.primary,
                onClick = onCopy,
            )
            CloudActionItem(
                icon = editIcon,
                title = AppStrings.get(R.string.rs_edit_category),
                desc = categoryLabel(bookmark.category),
                tint = MiuixTheme.colorScheme.primary,
                onClick = onEditCategory,
            )
            CloudActionItem(
                icon = deleteIcon,
                title = AppStrings.get(R.string.csa_delete),
                desc = AppStrings.get(R.string.csa_delete_desc_recycle),
                tint = MiuixTheme.colorScheme.error,
                onClick = onDelete,
            )
        }
    }
}

/** 删除确认弹窗：收藏删除不可逆，必须二次确认（常驻 GlassOverlayDialog + GlassDialogButton） */
@Composable
private fun DeleteBookmarkDialog(
    show: Boolean,
    title: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptics = rememberHaptics()
    GlassOverlayDialog(
        show = show,
        title = AppStrings.get(R.string.vm_bookmark_delete_title),
        onDismissRequest = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = AppStrings.get(R.string.vm_bookmark_delete_message, title),
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(16.dp))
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

/** 平台枚举名 → 展示名（统一经 SharePlatform / VideoPlatform 枚举映射，覆盖全部网盘、GitHub 与视频平台） */
internal fun bookmarkPlatformLabel(platform: String): String =
    SharePlatform.entries
        .firstOrNull { it.name.equals(platform, ignoreCase = true) }
        ?.displayName
        ?: com.yunx.app.data.network.video.VideoPlatform.entries
            .firstOrNull { it.name.equals(platform, ignoreCase = true) }
            ?.displayName
        ?: AppStrings.get(R.string.rs_platform_generic)

private fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("yunx_bookmark", text))
}
