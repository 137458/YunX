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
import android.content.Intent
import android.content.pm.PackageManager
import android.Manifest
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.yunx.app.data.backup.AuthBackupManager
import com.yunx.app.data.backup.AuthCrypto
import com.yunx.app.data.download.DownloadDebugLog
import com.yunx.app.data.download.DownloadPlatform
import com.yunx.app.data.download.DownloadSaver
import com.yunx.app.data.prefs.SettingsRepository
import com.yunx.app.R
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.CouiSingleChoiceItem
import com.itos.coui.sheet.CouiSheetButton
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.theme.CouiTheme
import com.yunx.app.ui.components.CouiAdaptiveBottomSheet
import com.yunx.app.ui.components.CouiAdaptiveDialog
import com.yunx.app.ui.components.CouiAdaptiveLoadingDialog
import com.yunx.app.ui.components.CouiAdaptiveSingleChoiceDialog
import com.yunx.app.ui.components.CouiRowPosition
import com.yunx.app.ui.components.CouiSettingsDivider
import com.yunx.app.ui.components.CouiSettingsGroup
import com.yunx.app.ui.components.CouiSettingsNavigationRow
import com.yunx.app.ui.components.CouiSettingsRadioRow
import com.yunx.app.ui.components.CouiSettingsSliderRow
import com.yunx.app.ui.components.CouiSettingsSwitchRow
import com.yunx.app.ui.components.CouiUnderlinedPasswordField
import com.yunx.app.ui.components.LocalScaffoldPadding
import com.yunx.app.ui.components.couiRowPositionOf
import com.yunx.app.ui.SnackbarController
import com.yunx.app.ui.theme.AppThemeManager
import com.yunx.app.ui.theme.LocaleController
import com.yunx.app.util.AppLinks
import com.yunx.app.util.AppStrings
import com.yunx.app.util.DiagnosticLog
import com.yunx.app.util.LogExporter
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.yunx.app.ui.skin.MiuixSettingsHomeScreen
import com.yunx.app.ui.skin.SettingsHomeActions

/** 可选的下载线程数档位（最高 512） */
private val threadOptions = listOf(1, 2, 4, 8, 16, 32, 64, 128, 256, 512)

/** 卡片分组之间的统一间距（页面左右外边距统一为 16dp） */
private val CardGap = 12.dp

/** 按平台下载线程数设置项 */
private data class ThreadPlatform(val platform: String, @StringRes val labelRes: Int)

private val threadPlatforms = listOf(
    ThreadPlatform(DownloadPlatform.GENERIC, R.string.settings_thread_platform_generic),
    ThreadPlatform(DownloadPlatform.QUARK, R.string.platform_quark),
    ThreadPlatform(DownloadPlatform.UC, R.string.platform_uc),
    ThreadPlatform(DownloadPlatform.XUNLEI, R.string.platform_xunlei),
    ThreadPlatform(DownloadPlatform.BAIDU, R.string.platform_baidu),
    ThreadPlatform(DownloadPlatform.C139, R.string.platform_c139),
    ThreadPlatform(DownloadPlatform.PAN123, R.string.vm_link_target_pan123),
)

/** 跳转系统「应用通知」设置页（Android 8+ 通用入口；失败时退回应用详情页） */
private fun openNotificationSettings(context: Context) {
    runCatching {
        context.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        )
    }.onFailure {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.parse("package:${context.packageName}"))
            )
        }
    }
}

/**
 * 设置页：下载策略 + 主题外观 + 检查更新 + 日志与认证备份。
 * 基于 Miuix 规范重构：Card 分组包裹，miuix-preference 驱动，SliderPreference 内嵌策略控制。
 */
@Composable
fun SettingsScreen(
    scrollBehavior: top.yukonga.miuix.kmp.basic.ScrollBehavior = top.yukonga.miuix.kmp.basic.MiuixScrollBehavior(),
    onThemeClick: () -> Unit,
    onAboutClick: () -> Unit,
    onSupportClick: () -> Unit,
    // 本地已移除容器变换（AGENTS §3.15），这两个修饰符保留参数位以便调用方按上游签名传值；默认值等价于不传
    linkOpenRowModifier: Modifier = Modifier,
    multiAccountRowModifier: Modifier = Modifier,
    /** 打开「链接唤起」页（深链接注册项的逐个开关） */
    onLinkOpenClick: () -> Unit,
    /** 打开「多账号下载」页（两个实验性开关：多账号轮流取链 / 单文件多源分片） */
    onMultiAccountDownloadClick: () -> Unit,
    /** 打开「语言」页（界面语言单选列表） */
    onLanguageClick: () -> Unit,
    backupManager: AuthBackupManager,
    /** 检查更新：结果弹窗（含下载进度与安装入口）由 MainScreen 统一承载，这里只发请求 */
    onCheckUpdate: () -> Unit,
    /** 隐藏调试菜单：强制弹出更新弹窗（不看版本号，仅用于预览 UI） */
    onPreviewUpdateDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    MiuixSettingsHomeScreen(
        actions = SettingsHomeActions(
            onThemeClick = onThemeClick,
            onAboutClick = onAboutClick,
            onSupportClick = onSupportClick,
            linkOpenRowModifier = linkOpenRowModifier,
            multiAccountRowModifier = multiAccountRowModifier,
            onLinkOpenClick = onLinkOpenClick,
            onMultiAccountDownloadClick = onMultiAccountDownloadClick,
            onLanguageClick = onLanguageClick,
            backupManager = backupManager,
            onCheckUpdate = onCheckUpdate,
            onPreviewUpdateDialog = onPreviewUpdateDialog,
        ),
        scrollBehavior = scrollBehavior,
        modifier = modifier,
    )
}

/** MIUIX 设置页的完整业务实现；COUI adapter 复用同一组动作与状态契约。 */
@Composable
internal fun SettingsScreenContent(
    onThemeClick: () -> Unit,
    onAboutClick: () -> Unit,
    onSupportClick: () -> Unit,
    linkOpenRowModifier: Modifier = Modifier,
    multiAccountRowModifier: Modifier = Modifier,
    onLinkOpenClick: () -> Unit,
    onMultiAccountDownloadClick: () -> Unit,
    onLanguageClick: () -> Unit,
    backupManager: AuthBackupManager,
    onCheckUpdate: () -> Unit,
    onPreviewUpdateDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showThreadsSheet = remember { mutableStateOf(false) }
    val showLogSheet = remember { mutableStateOf(false) }
    // 认证信息导出弹窗（AES 加密 + 导出范围）
    var showExportAuthDialog by remember { mutableStateOf(false) }
    // 认证信息导入：加密文件内容（非空时弹解密密码框）
    var pendingImportContent by remember { mutableStateOf<String?>(null) }
    var showImportAuthDialog by remember { mutableStateOf(false) }
    // 导出/导入处理中（PBKDF2 21万次迭代派生密钥，偶发 1~3s，期间显示加载弹窗）
    var isExporting by remember { mutableStateOf(false) }
    var isImporting by remember { mutableStateOf(false) }
    // 按平台线程数：二级弹窗当前选择的平台
    var selectedThreadPlatform by remember { mutableStateOf(threadPlatforms.first()) }
    var showPlatformThreadDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // 下载保存目录（SAF）：本地状态驱动 UI 刷新，同时同步 SharedPreferences
    val settingsRepo = remember { SettingsRepository(context) }
    var clipboardSuggest by remember { mutableStateOf(settingsRepo.clipboardSuggestEnabled) }
    var acceptPrerelease by remember { mutableStateOf(settingsRepo.acceptPrereleaseUpdate) }
    var downloadDirUri by remember { mutableStateOf(settingsRepo.downloadDirUri) }
    val showDevMenuSheet = remember { mutableStateOf(false) }
    // 诊断模式开关（开发调试菜单里）：本地状态驱动 UI，运行态在 DiagnosticLog 里（改完立刻生效）
    var diagnosticOn by remember { mutableStateOf(settingsRepo.diagnosticMode) }
    // 下载调试开关（开发调试菜单里）：开启后下载页长按任务可查看「调试信息」；关闭会清空日志，故需二次确认
    var downloadDebugOn by remember { mutableStateOf(settingsRepo.downloadDebug) }
    var showDisableDownloadDebugConfirm by remember { mutableStateOf(false) }
    // 全量 SHA-256 校验开关（开发调试菜单里）：默认关，开启后保存文件时顺带算整文件摘要写进调试日志
    var fullShaOn by remember { mutableStateOf(settingsRepo.fullFileSha256) }
    // 网络与下载策略（本地状态驱动 UI，同时同步 SharedPreferences）
    var maxConcurrent by remember { mutableStateOf(settingsRepo.maxConcurrentDownloads) }
    var speedLimitBps by remember { mutableStateOf(settingsRepo.downloadSpeedLimit) }
    var retryCount by remember { mutableStateOf(settingsRepo.downloadRetryCount) }
    var baiduDownloadMode by remember { mutableStateOf(settingsRepo.baiduDownloadMode) }
    var showBaiduModeDialog by remember { mutableStateOf(false) }
    var batchFolder by remember { mutableStateOf(settingsRepo.batchDownloadFolderEnabled) }
    var detailedNaming by remember { mutableStateOf(settingsRepo.mediaNamingDetailed) }
    // 用户体验与系统适配：锁屏保持下载 / 通知栏速度
    var keepLocked by remember { mutableStateOf(settingsRepo.keepDownloadWhenLocked) }
    var showSpeed by remember { mutableStateOf(settingsRepo.notificationShowSpeed) }
    var showBatteryDialog by remember { mutableStateOf(false) }
    // 通知是否可用
    var notificationsEnabled by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    // 通知权限（Android 13+）：未授权时点击「通知栏下载进度」先申请，授权后生效
    val notifyPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (granted) {
            showSpeed = true
            settingsRepo.notificationShowSpeed = true
        }
    }
    val dirLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { context.contentResolver.takePersistableUriPermission(uri, flags) }
            settingsRepo.downloadDirUri = uri.toString()
            downloadDirUri = uri.toString()
            SnackbarController.show(AppStrings.get(R.string.snack_download_dir_updated))
        }
    }
    // 导入认证信息文件选择器：选择后先判断是否加密备份，加密则弹密码框
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isImporting = true
                try {
                    val text = runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    }.getOrNull()
                    if (text == null) {
                        SnackbarController.show(AppStrings.get(R.string.snack_read_file_failed))
                        return@launch
                    }
                    if (AuthCrypto.isEncrypted(text)) {
                        pendingImportContent = text
                        showImportAuthDialog = true
                    } else {
                        val count = runCatching {
                            withContext(Dispatchers.IO) { backupManager.importJson(text, context) }
                        }.getOrElse { e ->
                            SnackbarController.show(AppStrings.get(R.string.snack_import_failed, e.message ?: ""))
                            return@launch
                        }
                        SnackbarController.show(AppStrings.get(R.string.snack_auth_imported, count))
                    }
                } finally {
                    isImporting = false
                }
            }
        }
    }

    val scaffoldPadding = LocalScaffoldPadding.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(
                top = scaffoldPadding.calculateTopPadding() + 8.dp,
                bottom = scaffoldPadding.calculateBottomPadding() + 16.dp
            )
    ) {
        // ---------- 分类 1: 下载（COUI-Kit 全量统一） ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.csa_download),
            modifier = Modifier.padding(bottom = CardGap),
        ) {
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.settings_download_threads),
                summary = AppStrings.get(R.string.settings_download_threads_desc_note),
                position = CouiRowPosition.First,
                onClick = { showThreadsSheet.value = true },
            )
            CouiSettingsDivider()
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.settings_download_dir),
                summary = downloadDirUri?.let { AppStrings.get(R.string.settings_download_dir_desc_custom, DownloadSaver.safDirDisplay(it)) }
                    ?: AppStrings.get(R.string.settings_download_dir_system_default),
                onClick = { dirLauncher.launch(null) },
            )
            if (downloadDirUri != null) {
                CouiSettingsDivider()
                CouiSettingsNavigationRow(
                    title = AppStrings.get(R.string.settings_download_dir_reset),
                    summary = AppStrings.get(R.string.settings_download_dir_reset_desc),
                    onClick = {
                        downloadDirUri = null
                        settingsRepo.downloadDirUri = null
                        SnackbarController.show(AppStrings.get(R.string.snack_download_dir_reset))
                    },
                )
            }
            CouiSettingsDivider()
            CouiSettingsSliderRow(
                value = maxConcurrent.toFloat(),
                // 拖动过程只更新本地状态，松手（onValueChangeFinished）才落盘，避免每帧写 SharedPreferences
                onValueChange = { maxConcurrent = it.roundToInt().coerceIn(1, 8) },
                onValueChangeFinished = { settingsRepo.maxConcurrentDownloads = maxConcurrent },
                valueRange = 1f..8f,
                steps = 6,
                showTickMarks = true,
                title = AppStrings.get(R.string.settings_max_tasks),
                summary = AppStrings.getQuantity(R.plurals.settings_max_tasks_desc_bg, maxConcurrent, maxConcurrent),
                valueText = AppStrings.get(R.string.settings_value_task_count, maxConcurrent),
            )
            CouiSettingsDivider()
            CouiSettingsSliderRow(
                value = (speedLimitBps / (1024 * 1024)).toFloat(),
                onValueChange = { mb -> speedLimitBps = mb.roundToLong() * 1024 * 1024 },
                onValueChangeFinished = { settingsRepo.downloadSpeedLimit = speedLimitBps },
                valueRange = 0f..30f,
                steps = 29,
                title = AppStrings.get(R.string.settings_speed_limit),
                summary = speedLimitText(speedLimitBps),
                valueText = if (speedLimitBps <= 0) AppStrings.get(R.string.option_speed_unlimited) else "${speedLimitBps / (1024 * 1024)} MB/s",
            )
            CouiSettingsDivider()
            CouiSettingsSliderRow(
                value = retryCount.toFloat(),
                onValueChange = { retryCount = it.roundToInt().coerceIn(0, 10) },
                onValueChangeFinished = { settingsRepo.downloadRetryCount = retryCount },
                valueRange = 0f..10f,
                steps = 9,
                showTickMarks = true,
                title = AppStrings.get(R.string.settings_auto_retry),
                summary = if (retryCount == 0) AppStrings.get(R.string.settings_auto_retry_desc_never) else AppStrings.get(R.string.settings_auto_retry_desc, retryCount),
                valueText = if (retryCount == 0) AppStrings.get(R.string.settings_auto_retry_value_never) else AppStrings.get(R.string.settings_auto_retry_value_times, retryCount),
            )
            CouiSettingsDivider()
            CouiSettingsSwitchRow(
                checked = keepLocked,
                onCheckedChange = { checked ->
                    keepLocked = checked
                    settingsRepo.keepDownloadWhenLocked = keepLocked
                    if (keepLocked) {
                        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                        if (pm?.isIgnoringBatteryOptimizations(context.packageName) != true) {
                            showBatteryDialog = true
                        }
                    }
                },
                title = AppStrings.get(R.string.settings_keep_downloading),
                summary = AppStrings.get(R.string.settings_keep_downloading_desc_short),
            )
            CouiSettingsDivider()
            CouiSettingsSwitchRow(
                checked = showSpeed,
                onCheckedChange = { checked ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        notifyPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else if (!notificationsEnabled) {
                        openNotificationSettings(context)
                    } else {
                        showSpeed = checked
                        settingsRepo.notificationShowSpeed = checked
                    }
                },
                title = AppStrings.get(R.string.settings_notification_progress),
                summary = when {
                    !notificationsEnabled -> AppStrings.get(R.string.settings_notification_progress_desc_no_perm)
                    showSpeed -> AppStrings.get(R.string.settings_notification_progress_desc_on)
                    else -> AppStrings.get(R.string.settings_notification_progress_desc_simple)
                },
            )
            CouiSettingsDivider()
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.settings_baidu_download),
                summary = if (baiduDownloadMode == SettingsRepository.BAIDU_DOWNLOAD_MODE_P2P) {
                    AppStrings.get(
                        R.string.settings_baidu_download_desc_p2p,
                        settingsRepo.baiduP2pWorkers,
                        settingsRepo.baiduP2pSlowKbps,
                        settingsRepo.baiduP2pSlowSeconds
                    )
                } else {
                    AppStrings.get(R.string.settings_baidu_download_desc_cdn)
                },
                onClick = { showBaiduModeDialog = true },
            )
            CouiSettingsDivider()
            CouiSettingsSwitchRow(
                checked = batchFolder,
                onCheckedChange = { checked ->
                    batchFolder = checked
                    settingsRepo.batchDownloadFolderEnabled = checked
                },
                title = AppStrings.get(R.string.settings_batch_folder),
                summary = AppStrings.get(
                    if (batchFolder) R.string.settings_batch_folder_desc_on
                    else R.string.settings_batch_folder_desc_off
                ),
            )
            CouiSettingsDivider()
            CouiSettingsSwitchRow(
                checked = detailedNaming,
                onCheckedChange = { checked ->
                    detailedNaming = checked
                    settingsRepo.mediaNamingDetailed = checked
                },
                title = AppStrings.get(R.string.settings_media_naming),
                summary = AppStrings.get(
                    if (detailedNaming) R.string.settings_media_naming_desc_on
                    else R.string.settings_media_naming_desc_off
                ),
            )
            CouiSettingsDivider()
            // 多账号下载（实验性）：这里只做入口，两个开关在独立页面里改（开启前有二次风险确认）
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.dl_ma_title),
                summary = AppStrings.get(R.string.settings_multi_account_download_desc),
                position = CouiRowPosition.Last,
                onClick = onMultiAccountDownloadClick,
                modifier = multiAccountRowModifier,
            )
        }

        // ---------- 分类 2: 外观 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.section_appearance),
            modifier = Modifier.padding(bottom = CardGap),
        ) {
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.theme_title),
                summary = AppStrings.get(R.string.settings_theme_entry_desc),
                position = CouiRowPosition.Single,
                onClick = onThemeClick,
            )
        }

        // ---------- 分类 2.5: 语言 ----------
        CouiSettingsGroup(
            title = stringResource(R.string.section_language),
            modifier = Modifier.padding(bottom = CardGap),
        ) {
            CouiSettingsNavigationRow(
                title = stringResource(R.string.settings_language),
                summary = stringResource(
                    R.string.settings_language_desc,
                    stringResource(LocaleController.language.labelRes)
                ),
                position = CouiRowPosition.Single,
                onClick = onLanguageClick,
            )
        }

        // ---------- 分类 3: 通用 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.section_general),
            footer = AppStrings.get(R.string.settings_general_footer),
            modifier = Modifier.padding(bottom = CardGap),
        ) {
            // 列表缩略图开关直接读 AppThemeManager，保证已打开的网盘列表立即重组。
            CouiSettingsSwitchRow(
                checked = AppThemeManager.cloudThumbnails,
                onCheckedChange = { checked ->
                    AppThemeManager.setCloudThumbnails(context, checked)
                },
                title = AppStrings.get(R.string.settings_thumbnails),
                summary = if (AppThemeManager.cloudThumbnails) {
                    AppStrings.get(R.string.settings_thumbnails_desc_on)
                } else {
                    AppStrings.get(R.string.settings_thumbnails_desc_off)
                },
                position = CouiRowPosition.First,
            )
            CouiSettingsDivider()
            CouiSettingsSwitchRow(
                checked = clipboardSuggest,
                onCheckedChange = { checked ->
                    clipboardSuggest = checked
                    settingsRepo.clipboardSuggestEnabled = checked
                },
                title = AppStrings.get(R.string.settings_clipboard_detect),
                summary = if (clipboardSuggest) {
                    AppStrings.get(R.string.settings_clipboard_detect_desc_on)
                } else {
                    AppStrings.get(R.string.settings_clipboard_detect_desc_off)
                },
            )
            CouiSettingsDivider()
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.settings_check_update),
                summary = AppStrings.get(R.string.settings_check_update_desc),
                onClick = onCheckUpdate,
            )
            CouiSettingsDivider()
            CouiSettingsSwitchRow(
                checked = acceptPrerelease,
                onCheckedChange = { checked ->
                    acceptPrerelease = checked
                    settingsRepo.acceptPrereleaseUpdate = checked
                },
                title = AppStrings.get(R.string.settings_accept_prerelease),
                summary = if (acceptPrerelease) {
                    AppStrings.get(R.string.settings_accept_prerelease_desc_on)
                } else {
                    AppStrings.get(R.string.settings_accept_prerelease_desc_off)
                },
            )
            CouiSettingsDivider()
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.settings_export_log),
                summary = AppStrings.get(R.string.settings_export_log_desc),
                position = CouiRowPosition.Last,
                onClick = { showLogSheet.value = true },
            )
        }

        // ---------- 分类 4: 认证备份 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.section_auth_backup),
            modifier = Modifier.padding(bottom = CardGap),
        ) {
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.settings_export_auth),
                summary = AppStrings.get(R.string.settings_export_auth_desc),
                position = CouiRowPosition.First,
                onClick = { showExportAuthDialog = true },
            )
            CouiSettingsDivider()
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.settings_import_auth),
                summary = AppStrings.get(R.string.settings_import_auth_desc),
                position = CouiRowPosition.Last,
                onClick = { importLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*")) },
            )
        }

        // ---------- 分类 5: 链接唤起 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.vm_link_open_title),
            modifier = Modifier.padding(bottom = CardGap),
        ) {
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.settings_link_open),
                summary = AppStrings.get(R.string.settings_link_open_desc),
                position = CouiRowPosition.Single,
                onClick = onLinkOpenClick,
                modifier = linkOpenRowModifier,
            )
        }

        // ---------- 分类 6: 关于 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.section_about),
            modifier = Modifier.padding(bottom = CardGap),
        ) {
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.vm_about_title),
                summary = AppStrings.get(R.string.settings_about_app_desc),
                position = CouiRowPosition.First,
                onClick = onAboutClick,
                onLongClick = { showDevMenuSheet.value = true },
            )
            CouiSettingsDivider()
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.vm_support_title),
                summary = AppStrings.get(R.string.settings_support_dev_desc),
                onClick = onSupportClick,
            )
            CouiSettingsDivider()
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.settings_qq_group),
                summary = AppStrings.get(R.string.settings_qq_group_desc, AppLinks.QQ_GROUP),
                onClick = {
                    if (!AppLinks.openQQGroup(context)) {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("qq_group", AppLinks.QQ_GROUP))
                        SnackbarController.show(AppStrings.get(R.string.rs_qq_not_installed, AppLinks.QQ_GROUP))
                    }
                },
                onLongClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("qq_group", AppLinks.QQ_GROUP))
                    SnackbarController.show(AppStrings.get(R.string.snack_qq_group_copied, AppLinks.QQ_GROUP))
                },
            )
            CouiSettingsDivider()
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.settings_github_repo),
                summary = AppStrings.get(R.string.settings_github_repo_desc, AppLinks.GITHUB_REPO_DISPLAY),
                position = CouiRowPosition.Last,
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppLinks.GITHUB_REPO)))
                    }.onFailure {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("github_repo", AppLinks.GITHUB_REPO))
                        SnackbarController.show(AppStrings.get(R.string.settings_github_repo_no_browser, AppLinks.GITHUB_REPO))
                    }
                },
            )
        }
    }

    // 导出日志方式选择（COUI-Kit 17.0.3-alpha2 自适应 BottomSheet：大屏居中、API 33+ 自动模糊材质）
    CouiAdaptiveBottomSheet(
        visible = showLogSheet,
        title = AppStrings.get(R.string.settings_export_log),
        leadingButton = CouiSheetButton(
            label = AppStrings.get(R.string.csa_cancel),
            onClick = { showLogSheet.value = false },
        ),
    ) {
        CouiSettingsGroup(
            title = AppStrings.get(R.string.dialog_log_choose),
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
        ) {
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.dialog_log_share),
                position = CouiRowPosition.First,
                onClick = {
                    showLogSheet.value = false
                    scope.launch {
                        val file = withContext(Dispatchers.IO) { LogExporter.export(context) }
                        if (file != null && LogExporter.share(context, file)) {
                            SnackbarController.show(AppStrings.get(R.string.snack_log_shared))
                        } else {
                            SnackbarController.show(AppStrings.get(R.string.snack_log_export_failed))
                        }
                    }
                },
            )
            CouiSettingsDivider()
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.dialog_log_save),
                onClick = {
                    showLogSheet.value = false
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { LogExporter.saveToDownloads(context) }
                        SnackbarController.show(if (ok) AppStrings.get(R.string.snack_log_saved) else AppStrings.get(R.string.vm_support_save_failed))
                    }
                },
            )
            CouiSettingsDivider()
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.dialog_log_clear),
                position = CouiRowPosition.Last,
                onClick = {
                    showLogSheet.value = false
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { LogExporter.clearLogcat() }
                        SnackbarController.show(if (ok) AppStrings.get(R.string.snack_log_cleared) else AppStrings.get(R.string.snack_log_clear_failed))
                    }
                },
            )
        }
    }

    // 隐藏开发调试菜单（长按「关于云析」打开；COUI 自适应面板 + 原生分组行）
    CouiAdaptiveBottomSheet(
        visible = showDevMenuSheet,
        title = AppStrings.get(R.string.dialog_dev_title),
        leadingButton = CouiSheetButton(
            label = AppStrings.get(R.string.em_log_disabled),
            onClick = { showDevMenuSheet.value = false },
        ),
    ) {
        CouiSettingsGroup(
            title = AppStrings.get(R.string.dialog_dev_title),
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
        ) {
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.dialog_dev_show_update),
                position = CouiRowPosition.First,
                onClick = {
                    showDevMenuSheet.value = false
                    // 预览走主页面同一弹窗：不再在本页维护第二份更新状态
                    onPreviewUpdateDialog()
                },
            )
            CouiSettingsDivider()
            CouiSettingsSwitchRow(
                title = AppStrings.get(R.string.dialog_dev_diagnostic),
                summary = if (diagnosticOn) {
                    AppStrings.get(R.string.settings_diagnostic_path, context.packageName)
                } else {
                    AppStrings.get(R.string.dialog_dev_diagnostic_off)
                },
                checked = diagnosticOn,
                onCheckedChange = { on ->
                    diagnosticOn = on
                    settingsRepo.diagnosticMode = on
                    // 动态生效：DiagnosticLog.setEnabled 会立刻起/停写线程，关闭时先 flush
                    DiagnosticLog.setEnabled(context, on)
                    SnackbarController.show(if (on) AppStrings.get(R.string.snack_diagnostic_on) else AppStrings.get(R.string.snack_diagnostic_off))
                },
            )
            CouiSettingsDivider()
            CouiSettingsSwitchRow(
                title = AppStrings.get(R.string.dl_debug_title),
                summary = if (downloadDebugOn) {
                    AppStrings.get(R.string.dialog_dev_download_debug_on)
                } else {
                    AppStrings.get(R.string.dialog_dev_download_debug_off)
                },
                checked = downloadDebugOn,
                onCheckedChange = { on ->
                    if (on) {
                        downloadDebugOn = true
                        AppThemeManager.setDownloadDebug(context, true)
                        DownloadDebugLog.setEnabled(true)
                        SnackbarController.show(AppStrings.get(R.string.snack_download_debug_on))
                    } else {
                        // 关闭会清空全部调试日志：先二次确认再真正关闭
                        showDisableDownloadDebugConfirm = true
                    }
                },
            )
            if (downloadDebugOn) {
                CouiSettingsDivider()
                CouiSettingsSwitchRow(
                    title = AppStrings.get(R.string.dialog_dev_full_sha),
                    summary = if (fullShaOn) {
                        AppStrings.get(R.string.dialog_dev_full_sha_on)
                    } else {
                        AppStrings.get(R.string.dialog_dev_full_sha_off)
                    },
                    checked = fullShaOn,
                    onCheckedChange = { on ->
                        fullShaOn = on
                        settingsRepo.fullFileSha256 = on
                        SnackbarController.show(if (on) AppStrings.get(R.string.snack_full_sha_on) else AppStrings.get(R.string.snack_full_sha_off))
                    },
                )
            }
            CouiSettingsDivider()
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.dialog_log_export_zip),
                position = CouiRowPosition.Last,
                onClick = {
                    showDevMenuSheet.value = false
                    scope.launch {
                        val zip = withContext(Dispatchers.IO) { LogExporter.exportDiagnosticZip(context) }
                        if (zip != null && LogExporter.share(context, zip)) {
                            SnackbarController.show(AppStrings.get(R.string.settings_diag_zip_shared, zip.name))
                        } else {
                            SnackbarController.show(AppStrings.get(R.string.snack_diag_log_empty))
                        }
                    }
                },
            )
        }
    }

    // 百度网盘下载方式选择（CDN 直连 / P2P 加速）
    CouiAdaptiveSingleChoiceDialog(
        visible = showBaiduModeDialog,
        title = AppStrings.get(R.string.settings_baidu_download),
        items = listOf(
            CouiSingleChoiceItem(
                value = SettingsRepository.BAIDU_DOWNLOAD_MODE_CDN,
                text = AppStrings.get(R.string.settings_baidu_mode_cdn),
            ),
            CouiSingleChoiceItem(
                value = SettingsRepository.BAIDU_DOWNLOAD_MODE_P2P,
                text = AppStrings.get(R.string.settings_baidu_mode_p2p),
            ),
        ),
        selectedValue = baiduDownloadMode,
        onItemSelected = { mode ->
            baiduDownloadMode = mode
            settingsRepo.baiduDownloadMode = mode
            showBaiduModeDialog = false
        },
        onDismissRequest = { showBaiduModeDialog = false },
        actionRows = listOf(
            listOf(
                CouiDialogAction(
                    text = AppStrings.get(R.string.em_log_disabled),
                    onClick = { showBaiduModeDialog = false },
                )
            )
        ),
    )

    // 关闭「下载调试」的二次确认：COUI 自适应 Dialog（API 33+ 自动模糊材质 + 大屏居中）
    val destructiveColor = CouiDialogDefaults.themeColors().destructive
    CouiAdaptiveDialog(
        visible = showDisableDownloadDebugConfirm,
        title = AppStrings.get(R.string.dialog_disable_debug_title),
        message = AppStrings.get(R.string.dialog_disable_debug_message),
        onDismissRequest = { showDisableDownloadDebugConfirm = false },
        confirmAction = CouiDialogAction(
            text = AppStrings.get(R.string.action_close_and_clear),
            onClick = {
                showDisableDownloadDebugConfirm = false
                downloadDebugOn = false
                AppThemeManager.setDownloadDebug(context, false)
                // 关闭即清空：DownloadDebugLog.setEnabled(false) 内部会 clear()
                DownloadDebugLog.setEnabled(false)
                fullShaOn = false
                settingsRepo.fullFileSha256 = false
                SnackbarController.show(AppStrings.get(R.string.snack_download_debug_off))
            },
            style = CouiDialogActionStyle.Primary,
            colors = CouiDialogDefaults.primaryActionColors(destructiveColor),
        ),
        dismissAction = CouiDialogAction(
            text = AppStrings.get(R.string.csa_cancel),
            onClick = { showDisableDownloadDebugConfirm = false },
        ),
    )

    // 线程数选择面板（按平台，COUI-Kit 17.0.3-alpha2 自适应 BottomSheet）
    CouiAdaptiveBottomSheet(
        visible = showThreadsSheet,
        title = AppStrings.get(R.string.settings_download_threads),
        trailingButton = CouiSheetButton(
            label = AppStrings.get(R.string.rs_confirm),
            onClick = { showThreadsSheet.value = false },
        ),
    ) {
        CouiSettingsGroup(
            title = AppStrings.get(R.string.dialog_threads_hint),
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
        ) {
            threadPlatforms.forEachIndexed { index, item ->
                val current = settingsRepo.downloadThreadsFor(item.platform)
                val isXunlei = item.platform == DownloadPlatform.XUNLEI
                if (index > 0) CouiSettingsDivider()
                CouiSettingsNavigationRow(
                    title = stringResource(item.labelRes),
                    valueText = if (isXunlei) AppStrings.get(R.string.dialog_threads_fixed) else AppStrings.get(R.string.dl_threads, current),
                    enabled = !isXunlei,
                    position = couiRowPositionOf(index, threadPlatforms.size),
                    onClick = {
                        selectedThreadPlatform = item
                        showPlatformThreadDialog = true
                    },
                )
            }
        }
    }

    // 单个平台线程数选择（COUI-Kit 自适应单选弹窗：API 33+ 窗口模糊材质 + 大屏居中）
    val currentPlatformThreads = settingsRepo.downloadThreadsFor(selectedThreadPlatform.platform)
    CouiAdaptiveSingleChoiceDialog(
        visible = showPlatformThreadDialog,
        title = AppStrings.get(
            R.string.dialog_platform_threads_title,
            stringResource(selectedThreadPlatform.labelRes)
        ),
        items = threadOptions.map { value ->
            CouiSingleChoiceItem(value = value, text = AppStrings.get(R.string.dl_threads, value))
        },
        selectedValue = currentPlatformThreads,
        onItemSelected = { value ->
            settingsRepo.setDownloadThreads(selectedThreadPlatform.platform, value)
            showPlatformThreadDialog = false
        },
        onDismissRequest = { showPlatformThreadDialog = false },
        actionRows = listOf(
            listOf(
                CouiDialogAction(
                    text = AppStrings.get(R.string.em_log_disabled),
                    onClick = { showPlatformThreadDialog = false },
                )
            )
        ),
    )

    // 导出认证信息弹窗（AES 加密密码 + 导出范围）
    ExportAuthDialog(
        show = showExportAuthDialog,
        onDismiss = { showExportAuthDialog = false },
        onConfirm = { password, onlyLoggedIn ->
            showExportAuthDialog = false
            isExporting = true
            scope.launch {
                try {
                    val content = runCatching {
                        withContext(Dispatchers.IO) { backupManager.export(password, onlyLoggedIn, context) }
                    }.getOrNull()
                    if (content == null) {
                        SnackbarController.show(AppStrings.get(R.string.snack_export_failed))
                        return@launch
                    }
                    val encrypted = true
                    val saved = withContext(Dispatchers.IO) {
                        backupManager.saveToDownloads(context, content, encrypted)
                    }
                    SnackbarController.show(
                        if (saved) {
                            if (encrypted) AppStrings.get(R.string.snack_auth_exported_encrypted) else AppStrings.get(R.string.snack_auth_exported)
                        } else {
                            AppStrings.get(R.string.snack_export_failed)
                        }
                    )
                } finally {
                    isExporting = false
                }
            }
        }
    )

    // 导入加密备份弹窗（解密密码）
    ImportAuthDialog(
        show = showImportAuthDialog,
        onDismiss = {
            showImportAuthDialog = false
            pendingImportContent = null
        },
        onConfirm = { password ->
            showImportAuthDialog = false
            val content = pendingImportContent
            pendingImportContent = null
            if (content != null) {
                isImporting = true
                scope.launch {
                    try {
                        val count = try {
                            withContext(Dispatchers.IO) { backupManager.import(content, password, context) }
                        } catch (e: javax.crypto.AEADBadTagException) {
                            SnackbarController.show(AppStrings.get(R.string.snack_decrypt_failed))
                            return@launch
                        } catch (e: Exception) {
                            SnackbarController.show(AppStrings.get(R.string.snack_import_failed, e.message ?: ""))
                            return@launch
                        }
                        SnackbarController.show(AppStrings.get(R.string.snack_auth_imported, count))
                    } finally {
                        isImporting = false
                    }
                }
            }
        }
    )

    // 导出/导入处理中：COUI 原生 LoadingDialog（常驻组合，API 33+ 自动模糊材质）
    CouiAdaptiveLoadingDialog(
        visible = isExporting || isImporting,
        message = if (isExporting) {
            AppStrings.get(R.string.loading_exporting_auth)
        } else {
            AppStrings.get(R.string.loading_importing_auth)
        },
    )

    // 锁屏保持下载：引导加入「忽略电池优化」白名单（COUI 自适应 Dialog）
    CouiAdaptiveDialog(
        visible = showBatteryDialog,
        title = AppStrings.get(R.string.dialog_battery_title),
        message = AppStrings.get(R.string.dialog_battery_message),
        onDismissRequest = { showBatteryDialog = false },
        confirmAction = CouiDialogAction(
            text = AppStrings.get(R.string.action_go_settings),
            style = CouiDialogActionStyle.Primary,
            onClick = {
                showBatteryDialog = false
                runCatching {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                            Uri.parse("package:${context.packageName}")
                        )
                    )
                }
            },
        ),
        dismissAction = CouiDialogAction(
            text = AppStrings.get(R.string.action_not_now),
            onClick = { showBatteryDialog = false },
        ),
    )
}

/** 导出认证弹窗（COUI 自适应 Dialog + 原生 UnderlinedTextField）：AES 加密密码 + 导出范围 */
@Composable
private fun ExportAuthDialog(
    show: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (password: String, onlyLoggedIn: Boolean) -> Unit
) {
    var password by remember(show) { mutableStateOf("") }
    var passwordVisible by remember(show) { mutableStateOf(false) }
    var onlyLoggedIn by remember { mutableStateOf(true) }
    CouiAdaptiveDialog(
        visible = show,
        title = AppStrings.get(R.string.settings_export_auth),
        message = AppStrings.get(R.string.dialog_export_auth_hint),
        onDismissRequest = onDismiss,
        confirmAction = CouiDialogAction(
            text = AppStrings.get(R.string.action_export),
            style = CouiDialogActionStyle.Primary,
            enabled = password.length >= 8,
            onClick = { onConfirm(password, onlyLoggedIn) },
        ),
        dismissAction = CouiDialogAction(
            text = AppStrings.get(R.string.csa_cancel),
            onClick = onDismiss,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CouiDialogDefaults.contentPadding)
                .padding(top = 4.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CouiUnderlinedPasswordField(
                value = password,
                onValueChange = { password = it },
                visible = passwordVisible,
                onToggleVisible = { passwordVisible = !passwordVisible },
                placeholder = AppStrings.get(R.string.dialog_export_auth_password),
            )
            CouiText(
                text = AppStrings.get(R.string.dialog_export_scope),
                kind = CouiTextKind.GroupTitle,
                color = CouiTheme.colorScheme.controlAccent,
            )
            Column(modifier = Modifier.selectableGroup()) {
                CouiSettingsRadioRow(
                    title = AppStrings.get(R.string.dialog_export_scope_logged_in),
                    selected = onlyLoggedIn,
                    position = CouiRowPosition.First,
                    onClick = { onlyLoggedIn = true },
                )
                CouiSettingsDivider()
                CouiSettingsRadioRow(
                    title = AppStrings.get(R.string.dialog_export_scope_all),
                    selected = !onlyLoggedIn,
                    position = CouiRowPosition.Last,
                    onClick = { onlyLoggedIn = false },
                )
            }
        }
    }
}

/** 导入加密备份弹窗（COUI 自适应 Dialog + 原生 UnderlinedTextField）：输入解密密码 */
@Composable
private fun ImportAuthDialog(
    show: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (password: String) -> Unit
) {
    var password by remember(show) { mutableStateOf("") }
    var passwordVisible by remember(show) { mutableStateOf(false) }
    CouiAdaptiveDialog(
        visible = show,
        title = AppStrings.get(R.string.settings_import_auth),
        message = AppStrings.get(R.string.dialog_import_auth_hint),
        onDismissRequest = onDismiss,
        confirmAction = CouiDialogAction(
            text = AppStrings.get(R.string.action_decrypt_import),
            style = CouiDialogActionStyle.Primary,
            enabled = password.isNotBlank(),
            onClick = { onConfirm(password) },
        ),
        dismissAction = CouiDialogAction(
            text = AppStrings.get(R.string.csa_cancel),
            onClick = onDismiss,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CouiDialogDefaults.contentPadding)
                .padding(top = 4.dp, bottom = 18.dp),
        ) {
            CouiUnderlinedPasswordField(
                value = password,
                onValueChange = { password = it },
                visible = passwordVisible,
                onToggleVisible = { passwordVisible = !passwordVisible },
                placeholder = AppStrings.get(R.string.dialog_import_auth_password),
            )
        }
    }
}

/** 速度限制展示文案：0=不限速；>=1MB/s 显示 MB/s，否则 KB/s */
private fun speedLimitText(bps: Long): String {
    if (bps <= 0) return AppStrings.get(R.string.option_speed_unlimited)
    return if (bps >= 1024 * 1024) {
        val mb = bps / (1024.0 * 1024.0)
        if (mb >= 10) String.format("%.0f MB/s", mb) else String.format("%.1f MB/s", mb)
    } else {
        "${bps / 1024} KB/s"
    }
}
