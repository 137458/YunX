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
import android.content.Context
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.yunx.app.data.network.C139KoulingParser
import com.yunx.app.data.network.GitHubLinkParser
import com.yunx.app.data.network.ShareLinkParser
import com.yunx.app.data.network.SharePlatform
import com.yunx.app.data.network.model.DownloadLink
import com.yunx.app.data.network.video.VideoLinkParser
import com.yunx.app.R
import com.yunx.app.ui.components.GlassOverlayDialog
import com.yunx.app.ui.components.LocalScaffoldPadding
import com.yunx.app.ui.components.rememberSymbolVector
import com.yunx.app.ui.components.SyncedTextField
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Error1
import top.yukonga.miuix.kmp.icon.symbol.Link
import com.yunx.app.ui.items.logoRes
import com.yunx.app.ui.resolve.DownloadLinkDialog
import com.yunx.app.ui.resolve.ShareDetailScreen
import com.yunx.app.ui.SnackbarController
import com.yunx.app.ui.viewmodel.BaiduCloudViewModel
import com.yunx.app.ui.viewmodel.BookmarkViewModel
import com.yunx.app.ui.viewmodel.C139CloudViewModel
import com.yunx.app.ui.viewmodel.GuangYaCloudViewModel
import com.yunx.app.ui.viewmodel.Pan115CloudViewModel
import com.yunx.app.ui.viewmodel.Pan123CloudViewModel
import com.yunx.app.ui.viewmodel.QuarkCloudViewModel
import com.yunx.app.ui.viewmodel.ResolveUiState
import com.yunx.app.ui.viewmodel.ResolveViewModel
import com.yunx.app.ui.viewmodel.UCCoudViewModel
import com.yunx.app.ui.viewmodel.XunleiCloudViewModel
import com.yunx.app.util.AppStrings
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.utils.scrollEndHaptic

/**
 * 解析页：输入分享链接与提取码 → 解析 → 展示分享详情 → 获取下载直链。
 */
@Composable
fun ResolveScreen(
    scrollBehavior: ScrollBehavior,
    viewModel: ResolveViewModel,
    /** 夸克云盘浏览 ViewModel（分享文件转存目录选择用） */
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
    /** 115 网盘浏览 ViewModel（115 分享转存目录选择用） */
    pan115CloudViewModel: Pan115CloudViewModel,
    /** 光鸭云盘浏览 ViewModel（光鸭分享转存目录选择用） */
    guangyaCloudViewModel: GuangYaCloudViewModel,
    /** 收藏 ViewModel：主页快捷方式（已添加到主页的收藏链接）数据源 */
    bookmarkViewModel: BookmarkViewModel,
    /** 打开「收藏网盘链接」页（主页快捷方式区块的「管理」入口） */
    onOpenBookmarks: () -> Unit,
    /** 深链接 / 外部分享进来的待解析文本（分享链接、中文口令、带链接的文案都行）；null = 没有 */
    incomingLink: String? = null,
    /** 从解析历史重新打开时保存的提取码（外部分享入口没有时保持 null） */
    incomingPwd: String? = null,
    /** [incomingLink] 被接手后回调（宿主清空，避免重组时重复解析） */
    onIncomingLinkConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state = viewModel.uiState
    val downloadLink = viewModel.downloadLink
    val downloadError = viewModel.downloadError
    val context = LocalContext.current

    // 详情页文件列表滚动状态（提升到 AnimatedContent 外层：进入文件夹/返回时列表重建，
    // 若放在 ShareDetailScreen 内会随目录切换丢失，导致返回后列表回到顶部）
    val detailListState = rememberLazyListState()
    // 各目录滚动位置记忆（key = 目录路径；进入文件夹/返回时恢复对应位置）
    val detailScrollPositions = remember { mutableStateMapOf<String, Int>() }

    // 输入框状态提升到页面层：进入详情/文件夹再返回时不清空
    var link by rememberSaveable { mutableStateOf("") }
    var pwd by rememberSaveable { mutableStateOf("") }
    var pwdEdited by rememberSaveable { mutableStateOf(false) }

    // 深链接 / 外部分享进来：走统一解析入口（先试视频、再试 GitHub / 网盘），
    // 但**直接发起解析**——用户是明确点了链接/分享了链接，不该再让他手动点一次「解析」。
    LaunchedEffect(incomingLink, incomingPwd) {
        val text = incomingLink?.trim().orEmpty()
        if (text.isEmpty()) return@LaunchedEffect
        val shareParsed = ShareLinkParser.parse(text)
        val c139Parsed = C139KoulingParser.parse(text)
        val parsedPwd = incomingPwd?.takeIf { it.isNotBlank() }
            ?: shareParsed?.pwd
            ?: c139Parsed?.password
        link = text
        pwd = parsedPwd.orEmpty()
        pwdEdited = true
        viewModel.startVideoResolve(text, parsedPwd)
        onIncomingLinkConsumed()
    }

    // 剪贴板分享链接提示状态：待提示的剪贴板文本 + 已忽略的文本
    // 用 rememberSaveable：切换 Tab 后返回仍保留（避免「忽略后切页回来又弹」）
    var clipboardSuggestion by rememberSaveable { mutableStateOf<String?>(null) }
    var ignoredClipboard by rememberSaveable { mutableStateOf<String?>(null) }

    // 检测函数：读取剪贴板，满足条件则设置提示（三重触发：组合时 / ON_RESUME / 剪贴板变化）
    val maybeSuggestClipboard: () -> Unit = {
        val text = readClipboardSafely(context)
        if (text != null &&
            state is ResolveUiState.Idle &&
            text.isNotBlank() &&
            text != link &&
            text != ignoredClipboard &&
            (ShareLinkParser.parse(text) != null || GitHubLinkParser.parse(text) != null ||
                VideoLinkParser.looksLikeVideoLink(text) || C139KoulingParser.parse(text) != null)
        ) {
            clipboardSuggestion = text
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    DisposableEffect(lifecycleOwner, clipboard) {
        // 剪贴板变化立即检测（前台最灵敏，复制即提示）
        val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
            maybeSuggestClipboard()
            // 部分 ROM 剪贴板内容写入有延迟，300ms 后重试一次
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                maybeSuggestClipboard()
            }, 300)
        }
        clipboard.addPrimaryClipChangedListener(clipListener)
        // 打开应用 / 从后台切回时检测
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) maybeSuggestClipboard()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        // 冷启动兜底：组合完成立即检测一次（避免 ON_RESUME 早于 observer 注册导致漏检）
        maybeSuggestClipboard()
        onDispose {
            clipboard.removePrimaryClipChangedListener(clipListener)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Android 11 及以下：轻量轮询兜底（2s 一次）。
    // 部分 ROM（如 vivo）剪贴板监听不触发时仍能识别；Android 12+ 读剪贴板会弹系统提示，不轮询。
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        LaunchedEffect(Unit) {
            while (true) {
                kotlinx.coroutines.delay(2000)
                maybeSuggestClipboard()
            }
        }
    }

    // 链接变化时自动匹配提取码（用户未手动输入时）
    LaunchedEffect(link) {
        if (!pwdEdited && pwd.isEmpty()) {
            (ShareLinkParser.parse(link)?.pwd ?: C139KoulingParser.parse(link)?.password)
                ?.takeIf { it.isNotBlank() }
                ?.let { pwd = it }
        }
    }

    // 下载错误提示
    LaunchedEffect(downloadError) {
        downloadError?.let {
            SnackbarController.show(it.resolve())
            viewModel.consumeDownloadError()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 状态切换过渡：输入态/加载/详情/错误之间平滑淡入淡出（对齐网盘页：不上下移动）
        AnimatedContent(
            targetState = state,
            transitionSpec = {
                fadeIn(tween(200)) togetherWith fadeOut(tween(140))
            },
            label = "resolveState"
        ) { s ->
            when (s) {
                is ResolveUiState.Detail -> ShareDetailScreen(
                    session = s.session,
                    files = s.files,
                    viewModel = viewModel,
                    quarkCloudViewModel = quarkCloudViewModel,
                    xunleiCloudViewModel = xunleiCloudViewModel,
                    baiduCloudViewModel = baiduCloudViewModel,
                    c139CloudViewModel = c139CloudViewModel,
                    ucCloudViewModel = ucCloudViewModel,
                    pan123CloudViewModel = pan123CloudViewModel,
                    scrollBehavior = scrollBehavior,
                    listState = detailListState,
                    scrollPositions = detailScrollPositions,
                    // 顶部左上角返回：退出文件页回到输入页（输入框内容保留）
                    onExit = { viewModel.backToInput() },
                    // 列表「返回上一级」：子目录回上级，根目录回输入页
                    onBack = { viewModel.navigateBack() }
                )
                is ResolveUiState.Loading -> LoadingContent()
                // 视频解析结果：顶部返回与 Detail 一致（回到输入页，输入框内容保留）
                is ResolveUiState.Video -> VideoResultSection(
                    result = s.result,
                    onDownloadMedia = { viewModel.downloadVideoMedia(it) },
                    onDownloadAudio = { viewModel.downloadVideoAudio(it) },
                    onDownloadAll = { viewModel.downloadAllVideoMedia() },
                    onDownloadSelected = { viewModel.downloadVideoMedias(it) },
                    onBack = { viewModel.backToInput() }
                )
                else -> ResolveInputContent(
                    viewModel = viewModel,
                    scrollBehavior = scrollBehavior,
                    state = s,
                    link = link,
                    onLinkChange = { link = it },
                    pwd = pwd,
                    onPwdChange = {
                        pwd = it
                        pwdEdited = true
                    },
                    onClearLink = {
                        link = ""
                        pwd = ""
                        pwdEdited = false
                    },
                    onClearPwd = { pwd = "" }
                )
            }
        }

        // 剪贴板分享链接提示卡片（仅输入页、有待提示内容时显示，带弹出动画）
        // animatedSuggestion 保留最后提示内容，保证退出动画期间卡片不消失
        var animatedSuggestion by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(clipboardSuggestion) {
            clipboardSuggestion?.let { animatedSuggestion = it }
        }
        AnimatedVisibility(
            visible = state is ResolveUiState.Idle && clipboardSuggestion != null,
            enter = fadeIn(tween(200)) +
                slideInVertically(tween(250)) { -it / 2 } +
                scaleIn(tween(250, delayMillis = 60)),
            exit = fadeOut(tween(150)) +
                slideOutVertically(tween(200)) { -it / 2 } +
                scaleOut(tween(200)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = LocalScaffoldPadding.current.calculateTopPadding() + 16.dp)
                .padding(horizontal = 16.dp)
        ) {
            animatedSuggestion?.let { suggestion ->
                val shareParsed = ShareLinkParser.parse(suggestion)
                val c139Parsed = C139KoulingParser.parse(suggestion)
                val githubParsed = GitHubLinkParser.parse(suggestion)
                val videoParsed = VideoLinkParser.parse(suggestion)
                val platformName = when {
                    videoParsed != null -> videoParsed.platform.displayName
                    githubParsed != null -> "GitHub"
                    shareParsed != null -> shareParsed.platform.displayName
                    c139Parsed != null -> SharePlatform.C139.displayName
                    else -> AppStrings.get(R.string.rs_platform_generic)
                }
                val platformLogo = when {
                    videoParsed != null -> videoParsed.platform.logoRes()
                    githubParsed != null -> SharePlatform.GITHUB.logoRes()
                    shareParsed != null -> shareParsed.platform.logoRes()
                    c139Parsed != null -> SharePlatform.C139.logoRes()
                    else -> null
                }
                val parsedPwd = shareParsed?.pwd ?: c139Parsed?.password
                ClipboardSuggestCard(
                    platformName = platformName,
                    platformLogo = platformLogo,
                    onPaste = {
                        link = suggestion
                        pwd = parsedPwd.orEmpty()
                        pwdEdited = true
                        clipboardSuggestion = null
                        // 统一入口：先试视频、再试 GitHub、最后网盘
                        viewModel.startVideoResolve(suggestion, parsedPwd)
                    },
                    onDismiss = {
                        ignoredClipboard = suggestion
                        clipboardSuggestion = null
                    }
                )
            }
        }
    }

    // 获取下载直链加载弹窗（常驻型 GlassOverlayDialog，保留完整入/退场弹簧动效）
    GlassOverlayDialog(
        show = viewModel.isFetchingDownloadLink,
        onDismissRequest = { },
        title = AppStrings.get(R.string.rs_fetch_link_title)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InfiniteProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MiuixTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = AppStrings.get(R.string.rs_fetching_link_wait),
                style = MiuixTheme.textStyles.body1,
                color = MiuixTheme.colorScheme.onSurface
            )
        }
    }

    // 下载直链弹窗（常驻渲染：保留最后一条直链供退场动画渲染，避免关闭瞬间内容空闪）
    var lastDownloadLink by remember { mutableStateOf<DownloadLink?>(null) }
    LaunchedEffect(downloadLink) {
        if (downloadLink != null) lastDownloadLink = downloadLink
    }
    lastDownloadLink?.let { link ->
        DownloadLinkDialog(
            show = downloadLink != null,
            link = link,
            onDownload = { viewModel.startDownload(link) },
            onDismiss = { viewModel.dismissDownloadDialog() }
        )
    }
}

@Composable
private fun ResolveInputContent(
    viewModel: ResolveViewModel,
    scrollBehavior: ScrollBehavior,
    state: ResolveUiState,
    link: String,
    onLinkChange: (String) -> Unit,
    pwd: String,
    onPwdChange: (String) -> Unit,
    onClearLink: () -> Unit,
    onClearPwd: () -> Unit
) {
    val isLoading = state is ResolveUiState.Loading
    val scaffoldPadding = LocalScaffoldPadding.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection)
            .scrollEndHaptic()
            .overScrollVertical()
            .verticalScroll(rememberScrollState())
            .padding(
                top = scaffoldPadding.calculateTopPadding() + 16.dp,
                bottom = scaffoldPadding.calculateBottomPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = AppStrings.get(R.string.rs_input_hint),
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
        )

        SyncedTextField(
            value = link,
            onValueChange = onLinkChange,
            modifier = Modifier.fillMaxWidth(),
            // 上游 v1.3.1：提示文案补充「口令」（含 139 云盘口令），本地保留 miuix TextField 的 label 风格
            label = AppStrings.get(R.string.rs_input_placeholder),
            useLabelAsPlaceholder = true,
            leadingIcon = {
                Icon(
                    imageVector = rememberSymbolVector(MiuixIcons.Symbol.Link),
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    // miuix TextField 的 leadingIcon 槽位不带任何内边距，需按官方示例补 12dp，
                    // 否则图标会贴着输入框左缘、与文字挤在一起
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            },
            trailingIcon = if (link.isNotEmpty()) {
                {
                    IconButton(onClick = onClearLink) {
                        Icon(
                            imageVector = rememberSymbolVector(MiuixIcons.Symbol.Close1),
                            contentDescription = AppStrings.get(R.string.rs_clear_link),
                            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                    }
                }
            } else null,
            minLines = 3,
            maxLines = 6
        )

        SyncedTextField(
            value = pwd,
            onValueChange = onPwdChange,
            modifier = Modifier.fillMaxWidth(),
            label = AppStrings.get(R.string.rs_extract_code_optional_auto),
            useLabelAsPlaceholder = true,
            trailingIcon = if (pwd.isNotEmpty()) {
                {
                    IconButton(onClick = onClearPwd) {
                        Icon(
                            imageVector = rememberSymbolVector(MiuixIcons.Symbol.Close1),
                            contentDescription = AppStrings.get(R.string.rs_clear_code),
                            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                    }
                }
            } else null,
            singleLine = true
        )

        Button(
            onClick = {
                // 统一入口：先试视频、再试 GitHub / 网盘（分流在 ViewModel 内完成）
                viewModel.startVideoResolve(link, pwd)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = link.isNotBlank() && !isLoading,
            colors = ButtonDefaults.buttonColorsPrimary()
        ) {
            if (isLoading) {
                InfiniteProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = MiuixTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(AppStrings.get(R.string.rs_parsing), style = MiuixTheme.textStyles.button)
            } else {
                Text(AppStrings.get(R.string.rs_start_resolve), style = MiuixTheme.textStyles.button)
            }
        }

        if (state is ResolveUiState.Error) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.defaultColors(
                    color = MiuixTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = rememberSymbolVector(MiuixIcons.Symbol.Error1),
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = state.message,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }
}

/** 全屏加载中（进入文件夹/解析中展示，避免闪回输入页） */
@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(LocalScaffoldPadding.current),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            InfiniteProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = MiuixTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = AppStrings.get(R.string.rs_loading),
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }
    }
}

/** 安全读取剪贴板最新文本；失败返回 null（部分 ROM 可能限制剪贴板访问） */
private fun readClipboardSafely(context: Context): String? = runCatching {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.primaryClip
        ?.takeIf { it.itemCount > 0 }
        ?.getItemAt(0)
        ?.coerceToText(context)
        ?.toString()
}.getOrNull()

/** 剪贴板分享链接提示卡片：检测到分享链接时，询问是否粘贴解析 */
@Composable
private fun ClipboardSuggestCard(
    platformName: String,
    /** 平台 Logo；识别不出平台时为 null，退回原来的链接图标 */
    @DrawableRes platformLogo: Int?,
    onPaste: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.defaultColors(
            color = MiuixTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (platformLogo != null) {
                    Image(
                        painter = painterResource(platformLogo),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Icon(
                        imageVector = rememberSymbolVector(MiuixIcons.Symbol.Link),
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = AppStrings.get(R.string.rs_detected_share, platformName),
                        style = MiuixTheme.textStyles.title4,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = AppStrings.get(R.string.rs_paste_and_resolve_q),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    text = AppStrings.get(R.string.rs_ignore),
                    onClick = onDismiss,
                    textStyle = MiuixTheme.textStyles.button.copy(color = MiuixTheme.colorScheme.onPrimaryContainer)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onPaste,
                    colors = ButtonDefaults.buttonColorsPrimary()
                ) {
                    Text(AppStrings.get(R.string.rs_paste_and_resolve), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}
