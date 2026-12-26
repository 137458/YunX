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
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import com.yunx.app.ui.components.SymbolBackIcon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.yunx.app.R
import com.yunx.app.util.AppStrings
import com.yunx.app.data.gopeed.GopeedEngine
import com.yunx.app.data.gopeed.KernelProvisioner
import com.yunx.app.data.prefs.SettingsRepository
import com.yunx.app.ui.components.BlurredBar
import com.yunx.app.ui.components.FileNameText
import com.yunx.app.ui.components.GlassOverlayDialog
import com.yunx.app.ui.components.LocalBlurBackdrop
import com.yunx.app.ui.components.OperationSheet
import com.yunx.app.ui.components.blurBackdropSource
import com.yunx.app.ui.components.rememberBlurBackdrop
import com.yunx.app.ui.components.rememberSymbolVector
import com.yunx.app.ui.skin.Button
import com.yunx.app.ui.skin.Card
import com.yunx.app.ui.skin.CircularProgressIndicator
import com.yunx.app.ui.skin.HorizontalDivider
import com.yunx.app.ui.skin.Icon
import com.yunx.app.ui.skin.IconButton
import com.yunx.app.ui.skin.LinearProgressIndicator
import com.yunx.app.ui.skin.ProgressIndicatorDefaults
import com.yunx.app.ui.skin.SkinGlassDialogButton
import com.yunx.app.ui.skin.SkinScaffold as Scaffold
import com.yunx.app.ui.skin.SkinTheme as MiuixTheme
import com.yunx.app.ui.skin.SkinTopAppBar as TopAppBar
import com.yunx.app.ui.skin.Surface
import com.yunx.app.ui.skin.Text
import com.yunx.app.ui.skin.TextButton
import com.yunx.app.ui.skin.rememberSkinShape
import com.yunx.app.ui.skin.rememberSkinChromeScrollBehavior
import com.yunx.app.util.ByteFormat
import com.yunx.app.ui.theme.effectsDefault
import com.yunx.app.ui.theme.effectsFast
import com.yunx.app.util.PermissionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.CloudFill
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.FolderFill
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.SwapSmallWindows
import com.yunx.app.ui.skin.overScrollVertical
import com.yunx.app.ui.skin.scrollEndHaptic

/**
 * 下载引擎页（设置 → 下载引擎）：一张卡片里上下两段，对应两套下载器（圆角图标块 + 标题 + 小标签 +
 * 说明 + 整宽按钮，段间一条细分隔线）。字号/圆角/间距刻意压到与设置页同一档
 * （标题 body1、说明 footnote1、按钮 44dp / 14dp 圆角），避免整页显得笨重。
 *
 * **本页不做自己的入场动画**：它是由设置页「下载引擎」那一行做容器变换（Container Transform）
 * "长"出来的（源侧 sharedBounds 见 MainScreen，目标侧见 OverlayPage），再叠一层淡入/位移会和形变打架。
 *
 * - 内置分片下载器：项目自带（分片并发 + 断点续传，落盘走 SAF/MediaStore）；
 * - Gopeed 引擎：内置 gomobile 核心，**必须按真实文件路径落盘**，所以这一段还带着内核导入、内核状态、
 *   下载目录与存储权限的引导；**没导入内核时主按钮直接就是「导入内核」**。
 *
 * **三条交互口径**（都是用户反馈后定的，改之前先读这里）：
 * 1. **没有存储权限就不给切到 Gopeed**：11+ 要有「所有文件访问」、10- 要有运行时存储权限；
 *    缺权限时主按钮变成「先授予存储权限」（点它去授权，而不是切完再报错），`chooseEngine` 里还有一道硬拦截。
 * 2. **不提供「启动引擎 / 停止引擎」**：只在**已切到 Gopeed**时给一个「重启引擎」（stop + start，stop 幂等）；
 *    内置下载器模式下引擎本来就不该在跑，也就不给任何引擎操作（只剩「删除内核」）。
 *    **切回内置不停引擎**：切换只决定"新任务由谁执行"，在跑的引擎任务不受影响（与本页顶部那句说明一致）；
 *    唯一还需要停一下的地方是「删除内核」（`uninstall` 不允许运行中删），那里自己会停。
 * 3. **内核状态进页面先与文件对齐**：`GopeedEngine.syncInstalledState`（`state` 只在导入/启动/停止/卸载时
 *    被写过，进程重启后是 NOT_INSTALLED，选内置下载器时启动流程不会碰引擎）。
 *
 * 切换结果写进 `SettingsRepository.downloadEngine`，`DownloadManager.enqueue` 按它分流（见 Agent.md §3.30）；
 * 选 Gopeed 且已导入内核时，应用启动会自动加载引擎（见 YunXApp.autoStartGopeedIfSelected）；
 * **删掉内核会自动切回内置下载器**，避免"设置说在用 Gopeed、实际跑的是内置下载器"这种不一致。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DownloadEngineScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = remember { SettingsRepository(context) }
    val engineState by GopeedEngine.state.collectAsState()

    var engineChoice by remember { mutableStateOf(settings.downloadEngine) }
    var busy by remember { mutableStateOf(false) }
    var soBytes by remember { mutableStateOf(0L) }
    var engineVersion by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf("") }
    var failure by remember { mutableStateOf<String?>(null) }

    // 「所有文件访问」（Android 11+）与运行时存储权限（Android 10-）：从系统设置返回时要刷新
    var allFilesReady by remember { mutableStateOf(PermissionState.allFilesAccessGranted()) }
    var legacyStorageReady by remember {
        mutableStateOf(!PermissionState.engineStoragePermissionPending(context))
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                allFilesReady = PermissionState.allFilesAccessGranted()
                legacyStorageReady = !PermissionState.engineStoragePermissionPending(context)
                engineChoice = settings.downloadEngine
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val downloadDir = remember(allFilesReady, legacyStorageReady) { GopeedEngine.resolveDownloadDir(context) }

    val engineOn = engineChoice == SettingsRepository.ENGINE_GOPEED
    val installed = soBytes > 0L
    val running = engineState == GopeedEngine.State.RUNNING

    // 引擎只能按真实文件路径落盘 → 「切到 Gopeed」必须先拿到存储权限（Android 11+ 是系统设置里的
    // 「所有文件访问」，Android 10- 是运行时存储权限）。三个值提到这里算，是因为 chooseEngine() 的
    // 硬拦截、主按钮的文案/行为都要用，不能只留在 Gopeed 段内部。
    val needAllFiles = PermissionState.allFilesAccessRequired() && !allFilesReady
    val needLegacyStorage = PermissionState.engineStoragePermissionPending(context)
    val storageBlocked = needAllFiles || needLegacyStorage

    // ---------- 内核的云端获取 ----------
    // 阶段状态全在 KernelProvisioner 单例里（下载跑在它自己的 scope 上，切页/退后台都不影响），
    // 这里只收集它渲染那个**不可关闭**的进度弹窗。
    val provisionPhase by KernelProvisioner.phase.collectAsState()
    /** 「导入内核」的来源弹窗（来源：云端 / 本地 AAR） */
    var showKernelMenu by remember { mutableStateOf(false) }
    /** 非 null = 云端下载的底部弹窗正在显示（已拿到 Release 且已按本机 ABI 挑好包） */
    var cloudRelease by remember { mutableStateOf<KernelProvisioner.KernelRelease?>(null) }
    /** 「GitHub 下载」的二级弹窗：直链 / 镜像站 */
    var showGithubDialog by remember { mutableStateOf(false) }

    fun refreshSoInfo() {
        val so = GopeedEngine.soFile(context)
        soBytes = if (so.isFile) so.length() else 0L
    }

    /** 统一跑一个会阻塞的引擎动作：抢 busy、清掉上次错误、把异常原文显示出来 */
    fun action(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        failure = null
        scope.launch {
            try {
                block()
            } catch (e: Throwable) {
                failure = e.message ?: e.toString()
            } finally {
                busy = false
            }
        }
    }

    /** 切换下载引擎：选 Gopeed 且内核已导入时顺手把引擎拉起来，省得用户再点一次 */
    fun chooseEngine(value: String) {
        if (value == SettingsRepository.ENGINE_GOPEED && storageBlocked) {
            // 硬拦截：引擎只能按真实路径落盘，存储权限没到位就不给切。
            // （主按钮那边已经把它导成「先授予存储权限」，正常点不到这里；这里是防漏网）
            notice = AppStrings.get(R.string.dl_engine_notice_no_storage)
            return
        }
        settings.downloadEngine = value
        engineChoice = value
        if (value == SettingsRepository.ENGINE_GOPEED) {
            notice = AppStrings.get(R.string.dl_engine_notice_switched_gopeed)
            if (installed && !running) {
                action {
                    withContext(Dispatchers.IO) { GopeedEngine.start(context, downloadDir) }
                    engineVersion = withContext(Dispatchers.IO) {
                        runCatching { GopeedEngine.engineVersion() }.getOrDefault("")
                    }
                    failure = GopeedEngine.lastError
                }
            }
        } else {
            // 切回内置**不**停引擎：切换只决定"新任务由谁执行"，已经在跑的引擎任务不受影响
            // （页面顶部就是这么写的）。它们跑完后引擎会空转着，直到进程结束或用户点「重启引擎」。
            // 这也是 UI 里不再有「启动/停止引擎」的原因：唯一还需要停一下的地方是「删除内核」
            // （uninstall 不允许在运行中删），那里自己会把引擎停掉。
            notice = AppStrings.get(R.string.dl_engine_notice_switched_builtin)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            action {
                val bytes = withContext(Dispatchers.IO) { GopeedEngine.installFromAar(context, uri) }
                refreshSoInfo()
                notice = AppStrings.get(R.string.dl_engine_notice_kernel_imported, ByteFormat.size(bytes))
                failure = GopeedEngine.lastError
            }
        }
    }

    // Android 10- 走真实路径还需要运行时存储权限（引导页只为 Android 9- 申请过）
    val storagePermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        legacyStorageReady = !PermissionState.engineStoragePermissionPending(context)
    }

    /** 申请引擎落盘需要的存储权限：11+ 去系统设置开「所有文件访问」，10- 弹运行时权限 */
    fun requestStoragePermission() {
        if (needAllFiles) {
            PermissionState.openAllFilesAccessSettings(context)
        } else {
            storagePermLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    /**
     * 点「从云端下载」：先问 GitHub 要内核仓库的最新 Release（这期间进度弹窗显示「正在获取内核版本」），
     * 拿到并且**本机 ABI 的包在里面**才弹底部弹窗；否则弹窗直接显示失败原因。
     */
    fun fetchCloudRelease() {
        if (provisionPhase !is KernelProvisioner.Phase.Idle) return
        scope.launch {
            // 失败原因由 KernelProvisioner 写进 phase（Failed），界面照常弹那个弹窗显示，这里不用再抄一遍
            KernelProvisioner.loadRelease().onSuccess { cloudRelease = it }
        }
    }

    /** 选好来源后开下：下载 + 校验 + 导入 + 清理全程由 KernelProvisioner 推进，界面只跟着 phase 走 */
    fun startKernelDownload(source: KernelProvisioner.Source) {
        val release = cloudRelease ?: return
        cloudRelease = null
        showGithubDialog = false
        KernelProvisioner.start(context, release, source)
    }

    // 进页面先把「内核在不在」这条内存状态与真实文件对齐：GopeedEngine.state 只在导入/启动/停止/卸载时
    // 被写过，进程重启后是 NOT_INSTALLED；选内置下载器时启动流程根本不会碰引擎，
    // 不同步的话就会显示成「未导入内核」，而内核明明还在（用户报的 bug）。
    LaunchedEffect(Unit) { GopeedEngine.syncInstalledState(context) }

    // 内核文件大小；引擎跑起来后补一次核心版本
    LaunchedEffect(engineState, soBytes) {
        refreshSoInfo()
        if (engineState == GopeedEngine.State.RUNNING && engineVersion.isBlank()) {
            engineVersion = runCatching {
                withContext(Dispatchers.IO) { GopeedEngine.engineVersion() }
            }.getOrDefault("")
        }
    }

    // 云端内核导入完成：刷新内核信息/状态，并把「要不要重启应用」带进提示行
    // （本进程已加载过旧库时 dlopen 卸载不掉，页面留一句说明，别让用户以为新内核已经生效）
    LaunchedEffect(provisionPhase) {
        val done = provisionPhase as? KernelProvisioner.Phase.Done ?: return@LaunchedEffect
        refreshSoInfo()
        GopeedEngine.syncInstalledState(context)
        notice = AppStrings.get(R.string.dl_engine_notice_kernel_imported, ByteFormat.size(done.bytes)) +
            (if (GopeedEngine.pendingRestartForNewKernel) AppStrings.get(R.string.dl_engine_notice_restart_effect) else "")
        failure = GopeedEngine.lastError
    }

    val scrollBehavior = rememberSkinChromeScrollBehavior()
    val backdrop = rememberBlurBackdrop()

    androidx.compose.runtime.CompositionLocalProvider(LocalBlurBackdrop provides backdrop) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        scrollBehavior = scrollBehavior,
        topBar = {
            BlurredBar(
                backdrop = backdrop,
                scrollBehavior = scrollBehavior,
            ) {
                TopAppBar(
                    title = AppStrings.get(R.string.dl_engine_title),
                    scrollBehavior = scrollBehavior,
                    color = if (backdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface,
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            SymbolBackIcon(contentDescription = AppStrings.get(R.string.csa_back))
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
                .scrollEndHaptic()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 16.dp,
                    bottom = innerPadding.calculateBottomPadding() + 16.dp
                )
        ) {
            // 本页不做自己的入场动画：它是由设置页那一行「长」出来的（容器变换，见 MainScreen 的
            // sharedBounds / OverlayPage），再叠一层淡入上移只会和形变打架。
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    AppStrings.get(R.string.dl_engine_page_hint),
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // ---------- 第 1 段：内置分片下载器 ----------
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EngineSectionHeader(
                            icon = rememberSymbolVector(MiuixIcons.Symbol.Download),
                            title = AppStrings.get(R.string.dl_engine_builtin),
                            badge = null,
                            highlighted = !engineOn
                        )
                        Text(
                            AppStrings.get(R.string.dl_engine_builtin_desc),
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                        )
                        EngineActionButton(
                            selected = !engineOn,
                            icon = rememberSymbolVector(MiuixIcons.Symbol.SwapSmallWindows),
                            label = if (engineOn) AppStrings.get(R.string.dl_engine_switch_here) else AppStrings.get(R.string.dl_engine_in_use),
                            enabled = engineOn,
                            onClick = { chooseEngine(SettingsRepository.ENGINE_BUILTIN) }
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MiuixTheme.colorScheme.dividerLine
                    )

                    // ---------- 第 2 段：Gopeed 引擎 ----------
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                            EngineSectionHeader(
                                icon = rememberSymbolVector(MiuixIcons.Symbol.SwapSmallWindows),
                                title = AppStrings.get(R.string.dl_engine_gopeed),
                                badge = AppStrings.get(R.string.dl_badge_experimental),
                                highlighted = engineOn
                            )
                            Text(
                                AppStrings.get(R.string.dl_engine_gopeed_desc),
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (busy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp
                                    )
                                }
                                Text(
                                    AppStrings.get(R.string.dl_engine_status_label),
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                )
                                AnimatedContent(
                                    targetState = engineState,
                                    transitionSpec = {
                                        // 只是状态那一小段文字在换：透明度走 effects，小范围变化 → 用 Fast
                                        fadeIn(effectsFast()) togetherWith fadeOut(effectsFast())
                                    },
                                    label = "engineState"
                                ) { state ->
                                    Text(
                                        gopeedStateLabel(state),
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = if (state == GopeedEngine.State.RUNNING) {
                                            MiuixTheme.colorScheme.primary
                                        } else {
                                            MiuixTheme.colorScheme.onSurfaceVariantSummary
                                        }
                                    )
                                }
                            }

                            Text(
                                if (installed) {
                                    if (engineVersion.isNotBlank()) {
                                        AppStrings.get(
                                            R.string.dl_engine_kernel_size_version,
                                            ByteFormat.size(soBytes),
                                            engineVersion
                                        )
                                    } else {
                                        AppStrings.get(R.string.dl_engine_kernel_size, ByteFormat.size(soBytes))
                                    }
                                } else {
                                    AppStrings.get(R.string.dl_engine_kernel_missing)
                                },
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                            )

                            // 内核就绪后才出现的细节：下载目录 + 存储权限
                            AnimatedVisibility(
                                visible = installed,
                                enter = fadeIn(effectsDefault()),
                                exit = fadeOut(effectsFast())
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        AppStrings.get(R.string.dl_engine_download_dir, downloadDir.absolutePath),
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                    Text(
                                        when {
                                            needAllFiles ->
                                                AppStrings.get(R.string.dl_engine_storage_no_all_files)
                                            needLegacyStorage ->
                                                AppStrings.get(R.string.dl_engine_storage_no_perm)
                                            else ->
                                                AppStrings.get(R.string.dl_engine_storage_ready)
                                        },
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = if (storageBlocked) {
                                            MiuixTheme.colorScheme.error
                                        } else {
                                            MiuixTheme.colorScheme.onSurfaceVariantSummary
                                        }
                                    )
                                    if (storageBlocked) {
                                        TextButton(
                                            text = if (needAllFiles) {
                                                AppStrings.get(R.string.dl_engine_grant_all_files)
                                            } else {
                                                AppStrings.get(R.string.dl_engine_grant_storage)
                                            },
                                            onClick = { requestStoragePermission() }
                                        )
                                    }
                                }
                            }

                            // 没导入内核时这个按钮是「导入内核」，点它弹来源弹窗（云端 / 本地 AAR，
                            // 见页面底部的 KernelSourceMenu）
                            EngineActionButton(
                                selected = engineOn,
                                icon = rememberSymbolVector(
                                    when {
                                        !installed -> MiuixIcons.Symbol.Add
                                        storageBlocked -> MiuixIcons.Symbol.FolderFill
                                        else -> MiuixIcons.Symbol.SwapSmallWindows
                                    }
                                ),
                                label = when {
                                    !installed -> AppStrings.get(R.string.dl_engine_import_kernel)
                                    engineOn -> AppStrings.get(R.string.dl_engine_in_use)
                                    // 没存储权限就不给切：按钮直接变成权限入口（点它去开权限，而不是切完再报错）
                                    storageBlocked -> AppStrings.get(R.string.dl_engine_grant_storage_first)
                                    else -> AppStrings.get(R.string.dl_engine_switch_here)
                                },
                                enabled = !busy && (!installed || !engineOn),
                                onClick = {
                                    when {
                                        !installed -> showKernelMenu = true
                                        storageBlocked -> requestStoragePermission()
                                        else -> chooseEngine(SettingsRepository.ENGINE_GOPEED)
                                    }
                                }
                            )

                            if (installed) {
                                // 引擎操作行：重启引擎（仅 Gopeed 模式）/ 删除内核。
                                // 用 FlowRow 而不是 Row：窄屏上两个文字按钮也可能贴边，
                                // 让它自己折行，别硬挤成溢出。
                                // ★ 这里**没有**「更新内核」入口（用户要求去掉）：已导入状态下要换内核，
                                //   得先「删除内核」再回到主按钮的「导入内核」走来源弹窗。
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    // 引擎操作只在「正在用 Gopeed」时给：内置下载器模式下引擎本来就不该在跑，
                                    // 更不该让用户去启动/停止它（用户反馈：没切到 Gopeed 却能点「启动引擎」）。
                                    // 而且只留「重启」——都切到 Gopeed 了，单独「停止引擎」这个动作没有意义；
                                    // 引擎卡住时能自救的才是重启（停止 + 再启动，stop 是幂等的）。
                                    if (engineOn) {
                                        TextButton(text = AppStrings.get(R.string.dl_engine_restart), onClick = {
                                            action {
                                                withContext(Dispatchers.IO) {
                                                    GopeedEngine.stop()
                                                    GopeedEngine.start(context, downloadDir)
                                                }
                                                engineVersion = withContext(Dispatchers.IO) {
                                                    runCatching { GopeedEngine.engineVersion() }
                                                        .getOrDefault("")
                                                }
                                                notice = AppStrings.get(R.string.dl_engine_notice_restarted)
                                                failure = GopeedEngine.lastError
                                            }
                                        })
                                    }
                                    TextButton(text = AppStrings.get(R.string.dl_engine_delete_kernel), onClick = {
                                        action {
                                            withContext(Dispatchers.IO) {
                                                // uninstall 不允许在运行中删（Go core 还占着 .so），先停掉
                                                GopeedEngine.stop()
                                                GopeedEngine.uninstall(context)
                                            }
                                            refreshSoInfo()
                                            // 内核没了就不能再用引擎下载：顺手切回内置，避免"设置说在用引擎、
                                            // 实际跑的是内置下载器"的错位（DownloadManager 也会因内核缺失回退）
                                            if (engineChoice == SettingsRepository.ENGINE_GOPEED) {
                                                settings.downloadEngine = SettingsRepository.ENGINE_BUILTIN
                                                engineChoice = SettingsRepository.ENGINE_BUILTIN
                                                notice = AppStrings.get(R.string.dl_engine_notice_kernel_deleted_switch)
                                            } else {
                                                notice = AppStrings.get(R.string.dl_engine_notice_kernel_deleted)
                                            }
                                            failure = GopeedEngine.lastError
                                        }
                                    })
                                }
                            }

                            if (notice.isNotBlank()) {
                                Text(
                                    notice,
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.primary
                                )
                            }
                            failure?.let { text ->
                                // 可选择文本：方便把原始报错整段复制出来
                                SelectionContainer {
                                    Text(
                                        text,
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = MiuixTheme.colorScheme.error
                                    )
                                }
                                if (gopeedNeedsRestart(text)) {
                                    Text(
                                        AppStrings.get(R.string.dl_engine_restart_hint),
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = MiuixTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                }
            }
        }
        }
    }

    // ---------- 云端内核：来源弹窗 + 底部弹窗（选通道）+ GitHub 二级弹窗 + 不可关闭的进度弹窗 ----------

    // ⓪ 「导入内核」的来源弹窗：从云端下载 / 导入本地 AAR（替代旧的下拉菜单）
    KernelSourceMenu(
        expanded = showKernelMenu,
        onDismiss = { showKernelMenu = false },
        onCloud = {
            showKernelMenu = false
            fetchCloudRelease()
        },
        onLocal = {
            showKernelMenu = false
            importLauncher.launch(
                arrayOf("application/octet-stream", "application/zip", "*/*")
            )
        }
    )

    // ① 底部弹窗：常驻渲染，保留退场动画；用 lastRelease 渲染退场帧避免空闪
    var lastCloudRelease by remember { mutableStateOf<KernelProvisioner.KernelRelease?>(null) }
    if (cloudRelease != null) lastCloudRelease = cloudRelease
    lastCloudRelease?.let { release ->
        KernelCloudSheet(
            show = cloudRelease != null,
            release = release,
            onPan = { startKernelDownload(KernelProvisioner.Source.PAN) },
            onGithub = { showGithubDialog = true },
            onDismiss = { cloudRelease = null }
        )
    }

    // ② GitHub 二级弹窗：直链 / 镜像站（镜像站失败会自动回退直链）
    KernelGithubDialog(
        show = showGithubDialog,
        onDirect = { startKernelDownload(KernelProvisioner.Source.GITHUB) },
        onMirror = { startKernelDownload(KernelProvisioner.Source.GITHUB_MIRROR) },
        onDismiss = { showGithubDialog = false }
    )

    // ③ 进度弹窗：网上取包到导入完成的全过程都在这里，**点空白/返回键都关不掉**
    //（只有「取消」和终态的「关闭」能走），免得用户手滑把 25MB 的下载甩掉
    KernelProgressDialog(
        phase = provisionPhase,
        onCancel = { KernelProvisioner.cancel() },
        onDismiss = { KernelProvisioner.reset() }
    )
    }
}

/**
 * 「导入内核」的来源弹窗：从云端下载（GitHub Release，按本机 ABI 自动挑包）或本地 AAR。
 * 只由未导入时的那个主按钮唤起 —— 已导入状态下**没有**再导入的入口（用户要求去掉「更新内核」），
 * 要换内核得先「删除内核」再走这里。
 */
@Composable
private fun KernelSourceMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onCloud: () -> Unit,
    onLocal: () -> Unit
) {
    val cloudIcon = rememberSymbolVector(MiuixIcons.Symbol.CloudFill)
    val folderIcon = rememberSymbolVector(MiuixIcons.Symbol.FolderFill)
    OperationSheet(
        show = expanded,
        title = AppStrings.get(R.string.dl_kernel_source_dialog),
        onDismiss = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 28.dp)
        ) {
            CloudActionItem(
                icon = cloudIcon,
                title = AppStrings.get(R.string.dl_kernel_from_cloud),
                desc = AppStrings.get(R.string.dl_engine_page_hint),
                tint = MiuixTheme.colorScheme.primary,
                onClick = onCloud,
            )
            CloudActionItem(
                icon = folderIcon,
                title = AppStrings.get(R.string.dl_kernel_import_local_aar),
                desc = ".aar",
                tint = MiuixTheme.colorScheme.primary,
                onClick = onLocal,
            )
        }
    }
}

/**
 * 云端内核的底部弹窗（层级对齐「发现新版本」的更新弹窗 UpdateDialog）：
 * 主按钮「网盘自动下载」**只在 Release 说明里命中网盘链接时**出现，否则只有 GitHub 一条路。
 * 两个通道都会按本机 ABI 自动挑包（`libgopeed-<abi>.aar`），下载完自动导入。
 */
@Composable
private fun KernelCloudSheet(
    show: Boolean,
    release: KernelProvisioner.KernelRelease,
    onPan: () -> Unit,
    onGithub: () -> Unit,
    onDismiss: () -> Unit
) {
    OperationSheet(
        show = show,
        onDismiss = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = rememberSkinShape(16.dp),
                    color = MiuixTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = rememberSymbolVector(MiuixIcons.Symbol.CloudFill),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = MiuixTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = AppStrings.get(R.string.dl_kernel_download_title),
                        style = MiuixTheme.textStyles.title4,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = AppStrings.get(
                            R.string.dl_kernel_version_abi,
                            release.tagName,
                            GopeedEngine.preferredAbi()
                        ),
                        style = MiuixTheme.textStyles.footnote2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                shape = rememberSkinShape(12.dp),
                color = MiuixTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FileNameText(
                        text = release.assetName,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (release.assetSize > 0L) {
                            AppStrings.get(R.string.dl_kernel_size_known, ByteFormat.size(release.assetSize))
                        } else {
                            AppStrings.get(R.string.dl_kernel_size_unknown)
                        },
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                    Text(
                        text = AppStrings.get(R.string.dl_kernel_auto_import_hint),
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ① 主按钮：说明里有「[网盘下载](…)」才给网盘通道
            if (release.panUrl != null) {
                Button(
                    onClick = onPan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(AppStrings.get(R.string.dl_kernel_pan_download), style = MiuixTheme.textStyles.button)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // ② 次按钮：GitHub 下载（再选直链 / 镜像站）
            Button(
                onClick = onGithub,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (release.panUrl != null) 46.dp else 48.dp)
            ) {
                Text(AppStrings.get(R.string.dl_kernel_github_download), style = MiuixTheme.textStyles.button)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(text = AppStrings.get(R.string.csa_cancel), onClick = onDismiss)
            }
        }
    }
}

/** GitHub 通道的二级弹窗：直链 / 镜像站（镜像站失效时下载器会自动回退直连） */
@Composable
private fun KernelGithubDialog(
    show: Boolean,
    onDirect: () -> Unit,
    onMirror: () -> Unit,
    onDismiss: () -> Unit
) {
    GlassOverlayDialog(
        show = show,
        title = AppStrings.get(R.string.dl_kernel_github_download),
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SkinGlassDialogButton(
                onClick = onDirect,
                role = GlassDialogButtonRole.Primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(AppStrings.get(R.string.dl_kernel_github_direct), style = MiuixTheme.textStyles.button)
            }
            SkinGlassDialogButton(
                onClick = onMirror,
                role = GlassDialogButtonRole.Normal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(AppStrings.get(R.string.dl_kernel_github_mirror), style = MiuixTheme.textStyles.button)
            }
            SkinGlassDialogButton(
                onClick = onDismiss,
                role = GlassDialogButtonRole.Normal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(AppStrings.get(R.string.csa_cancel), style = MiuixTheme.textStyles.button)
            }
        }
    }
}

/**
 * 内核下载的进度弹窗：**故意做成关不掉的**（`onDismissRequest` 故意空着，点空白/返回键都不关）——
 * 25MB 的下载不该被一次误触甩掉；要中断只能按「取消」，那会清干净地把任务停掉。
 * 阶段文案跟着 [KernelProvisioner.Phase] 走，终态（完成/失败）给一个「关闭」。
 */
@Composable
private fun KernelProgressDialog(
    phase: KernelProvisioner.Phase,
    onCancel: () -> Unit,
    onDismiss: () -> Unit
) {
    val done = phase as? KernelProvisioner.Phase.Done
    val failed = phase as? KernelProvisioner.Phase.Failed
    val downloading = phase as? KernelProvisioner.Phase.Downloading
    val merging = phase as? KernelProvisioner.Phase.Merging
    val finished = done != null || failed != null

    GlassOverlayDialog(
        show = phase !is KernelProvisioner.Phase.Idle,
        title = when {
            done != null -> AppStrings.get(R.string.dl_kernel_done_title)
            failed != null -> AppStrings.get(R.string.dl_kernel_failed_title)
            else -> AppStrings.get(R.string.dl_kernel_fetching_title)
        },
        onDismissRequest = { /* 故意空着：点空白/返回键都不关，见上面的说明 */ }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = when (phase) {
                    is KernelProvisioner.Phase.FetchingRelease -> AppStrings.get(R.string.dl_kernel_phase_fetching)
                    is KernelProvisioner.Phase.Resolving -> AppStrings.get(R.string.dl_kernel_phase_resolving)
                    is KernelProvisioner.Phase.Downloading -> AppStrings.get(R.string.dl_kernel_phase_downloading)
                    is KernelProvisioner.Phase.Merging -> AppStrings.get(R.string.dl_kernel_phase_merging)
                    is KernelProvisioner.Phase.Importing -> AppStrings.get(R.string.dl_kernel_phase_importing)
                    is KernelProvisioner.Phase.Done ->
                        AppStrings.get(
                            R.string.dl_kernel_done_message,
                            phase.fileName,
                            ByteFormat.size(phase.bytes)
                        )
                    is KernelProvisioner.Phase.Failed -> phase.message
                    else -> ""
                },
                style = MiuixTheme.textStyles.body2,
                color = if (failed != null) {
                    MiuixTheme.colorScheme.error
                } else {
                    MiuixTheme.colorScheme.onSurface
                }
            )

            when {
                downloading != null -> {
                    // 总大小未知时给不确定进度条，别拿 0% 骗人
                    val known = downloading.total > 0L
                    val fraction = if (known) {
                        (downloading.downloaded.toFloat() / downloading.total).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    if (known) {
                        LinearProgressIndicator(
                            progress = fraction,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ProgressIndicatorDefaults.progressIndicatorColors(
                                foregroundColor = MiuixTheme.colorScheme.primary,
                                backgroundColor = MiuixTheme.colorScheme.surfaceContainerHighest,
                            ),
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    Text(
                        text = buildString {
                            if (known) {
                                append("${(fraction * 100).toInt()}%　")
                                append("${ByteFormat.size(downloading.downloaded)} / ${ByteFormat.size(downloading.total)}")
                            } else {
                                append(ByteFormat.size(downloading.downloaded))
                            }
                            if (downloading.speedBps > 0L) {
                                append("　·　${ByteFormat.size(downloading.speedBps)}/s")
                            }
                            append(AppStrings.get(R.string.dl_kernel_progress_chunks, downloading.chunks))
                        },
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                }
                merging != null -> {
                    LinearProgressIndicator(
                        progress = (merging.percent / 100f).coerceIn(0f, 1f),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ProgressIndicatorDefaults.progressIndicatorColors(
                            foregroundColor = MiuixTheme.colorScheme.primary,
                            backgroundColor = MiuixTheme.colorScheme.surfaceContainerHighest,
                        ),
                    )
                    Text(
                        text = AppStrings.get(R.string.dl_kernel_merging_percent, merging.percent),
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                    )
                }
                phase is KernelProvisioner.Phase.Importing -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                !finished -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            if (done != null) {
                Text(
                    text = if (GopeedEngine.pendingRestartForNewKernel) {
                        AppStrings.get(R.string.dl_kernel_done_need_restart)
                    } else {
                        AppStrings.get(R.string.dl_kernel_done_ready)
                    },
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }

            if (finished) {
                SkinGlassDialogButton(
                    onClick = onDismiss,
                    role = GlassDialogButtonRole.Primary,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(AppStrings.get(R.string.em_log_disabled), style = MiuixTheme.textStyles.button)
                }
            } else {
                SkinGlassDialogButton(
                    onClick = onCancel,
                    role = GlassDialogButtonRole.Destructive,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(AppStrings.get(R.string.csa_cancel), style = MiuixTheme.textStyles.button)
                }
            }
        }
    }
}

/**
 * 段头：圆角图标块 + 标题（+ 可选小标签）；当前启用的那一段图标底色跟着高亮。
 * 底色与图标色都走动画，切换引擎时能看出「选中态」变了。
 */
@Composable
private fun EngineSectionHeader(
    icon: ImageVector,
    title: String,
    badge: String?,
    highlighted: Boolean
) {
    val container by animateColorAsState(
        targetValue = if (highlighted) {
            MiuixTheme.colorScheme.primaryContainer
        } else {
            MiuixTheme.colorScheme.surfaceContainerHighest
        },
        animationSpec = effectsDefault(),
        label = "engineIconContainer"
    )
    val tint by animateColorAsState(
        targetValue = if (highlighted) {
            MiuixTheme.colorScheme.onPrimaryContainer
        } else {
            MiuixTheme.colorScheme.onSurfaceVariantSummary
        },
        animationSpec = effectsDefault(),
        label = "engineIconTint"
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(rememberSkinShape(12.dp))
                .background(container),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(
            title,
            style = MiuixTheme.textStyles.body1,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        if (badge != null) {
            Surface(
                color = MiuixTheme.colorScheme.primaryContainer,
                contentColor = MiuixTheme.colorScheme.onPrimaryContainer,
                shape = rememberSkinShape(6.dp)
            ) {
                Text(
                    badge,
                    style = MiuixTheme.textStyles.footnote2,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
        }
    }
}

/**
 * 段里的整宽操作按钮：当前引擎用「使用中」（带对勾、不可点），
 * 另一段显示「切换到此引擎 / 导入内核」。
 */
@Composable
private fun EngineActionButton(
    selected: Boolean,
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    if (selected) {
        Button(
            onClick = onClick,
            enabled = false,
            modifier = Modifier.fillMaxWidth().height(44.dp),
            cornerRadius = 14.dp
        ) {
            Icon(rememberSymbolVector(MiuixIcons.Symbol.Ok), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MiuixTheme.textStyles.button)
        }
    } else {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(44.dp),
            cornerRadius = 14.dp
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MiuixTheme.textStyles.button)
        }
    }
}

/** 引擎状态的中文描述 */
private fun gopeedStateLabel(state: GopeedEngine.State): String = when (state) {
    GopeedEngine.State.NOT_INSTALLED -> AppStrings.get(R.string.dl_state_not_installed)
    GopeedEngine.State.INSTALLED -> AppStrings.get(R.string.dl_state_installed)
    GopeedEngine.State.RUNNING -> AppStrings.get(R.string.dl_state_running)
}

/**
 * 是否需要「杀进程重开」。
 *
 * 引擎桥接类（go.* / com.gopeed.*）的静态初始化一旦抛错，JVM 会把该类标记为初始化失败并永久记住，
 * 同一进程内再怎么点都只会得到 NoClassDefFoundError，必须重启进程。
 */
private fun gopeedNeedsRestart(message: String): Boolean =
    message.contains("libgojni.so") || message.contains("NoClassDefFoundError") ||
        message.contains("Libgopeed") || message.contains("go.Seq")
