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

package com.yunx.app.ui.login

import android.webkit.CookieManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import com.yunx.app.ui.components.BlurredBar
import com.yunx.app.ui.components.GlassOverlayDialog
import com.yunx.app.ui.components.LocalBlurBackdrop
import com.yunx.app.ui.components.SymbolBackIcon
import com.yunx.app.ui.components.SyncedGlassTextField
import com.yunx.app.ui.components.blurBackdropSource
import com.yunx.app.ui.components.rememberBlurBackdrop
import com.yunx.app.ui.components.rememberHaptics
import com.yunx.app.ui.components.rememberSymbolVector
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.yunx.app.R
import com.yunx.app.util.AppStrings
import com.yunx.app.data.network.QuarkConstants
import com.yunx.app.data.repository.SaveResult
import com.yunx.app.ui.SnackbarController
import com.yunx.app.ui.viewmodel.QuarkAccountViewModel
import kotlinx.coroutines.launch
import com.yunx.app.ui.skin.Icon
import com.yunx.app.ui.skin.IconButton
import com.yunx.app.ui.skin.LinearProgressIndicator
import com.yunx.app.ui.skin.SkinScaffold as Scaffold
import com.yunx.app.ui.skin.Text
import com.yunx.app.ui.skin.TextButton
import com.yunx.app.ui.skin.SkinTopAppBar as TopAppBar
import com.yunx.app.ui.skin.SkinGlassDialogButton as GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Paste
import com.yunx.app.ui.skin.SkinTheme as MiuixTheme

/**
 * 夸克网盘登录页：
 * - 顶部标题栏：返回按钮 + 手动输入凭证图标 + 保存按钮（登录完成后点击，提取 Cookie 并校验保存）
 * - 主体：WebView 加载夸克网盘官网，由用户手动登录（统一走 [rememberLoginWebView]）
 * - 自动登录检测：网页内登录完成后自动提取 Cookie 并登录（「保存」按钮保留作手动兜底）
 * - 进入页面时弹登录教程
 */
@Composable
fun QuarkLoginScreen(
    viewModel: QuarkAccountViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }

    // 手动输入凭证弹窗状态
    var showCookieDialog by remember { mutableStateOf(false) }
    var cookieInput by remember { mutableStateOf("") }
    var isSavingManual by remember { mutableStateOf(false) }

    // 登录教程弹窗：进入页面即展示一次
    var showTutorial by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { showTutorial = true }

    // 统一 WebView：关闭文件访问 / 禁止混合内容 / 允许第三方 Cookie / 错误与超时回调 / 失败重试
    val controller = rememberLoginWebView(
        url = QuarkConstants.LOGIN_URL,
        userAgent = QuarkConstants.USER_AGENT
    )

    // 保存中允许返回：网络卡死时不能把用户困在登录页；离开时提示保存已取消
    val exitLogin: () -> Unit = {
        if (isSaving || isSavingManual) SnackbarController.show(AppStrings.get(R.string.lg_save_cancelled))
        onBack()
    }

    // 自动登录检测：网页内登录完成（Cookie 出现并通过接口校验）即自动保存登录；右上角「保存」保留作手动兜底
    rememberWebLoginAutoDetect(
        sampleCredential = { CookieManager.getInstance().getCookie(QuarkConstants.COOKIE_DOMAIN).orEmpty() },
        isPlausible = { QuarkConstants.isValidCookie(it) },
        validateAndSave = { loginSaveResult { viewModel.saveQuarkAccount(it) } == SaveResult.Success },
        isPaused = { isSaving || isSavingManual || showCookieDialog || controller.isRendererGone },
        onInFlightChange = { isSaving = it },
        onAutoSaved = onSaved
    )

    // 系统返回键：优先回退网页历史（登录流程多跳转），无历史才退出登录页
    BackHandler { if (!controller.goBack()) exitLogin() }


    val backdrop = rememberBlurBackdrop()
    val haptics = rememberHaptics()

    CompositionLocalProvider(LocalBlurBackdrop provides backdrop) {
    Scaffold(
        topBar = {
            BlurredBar(backdrop = backdrop) {
                TopAppBar(
                    title = AppStrings.get(R.string.lg_quark_title),
                    color = if (backdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface,
                    navigationIcon = {
                        // 顶栏返回始终可点：保存中也要能退出，避免用户被困
                        IconButton(onClick = exitLogin) {
                            SymbolBackIcon(contentDescription = AppStrings.get(R.string.lg_back))
                        }
                    },
                    actions = {
                        // 手动输入凭证
                        IconButton(
                            onClick = { if (!isSaving && !isSavingManual) showCookieDialog = true },
                            enabled = !isSaving && !isSavingManual
                        ) {
                            Icon(
                                imageVector = rememberSymbolVector(MiuixIcons.Symbol.Paste),
                                contentDescription = AppStrings.get(R.string.lg_manual_credential),
                                tint = MiuixTheme.colorScheme.onSurfaceVariantActions
                            )
                        }
                        if (isSaving) {
                            LoginLoadingIndicator(modifier = Modifier.padding(horizontal = 12.dp))
                        } else {
                            TextButton(
                                text = AppStrings.get(R.string.lg_save),
                                onClick = {
                                    scope.launch {
                                        isSaving = true
                                        try {
                                            val cookie = CookieManager.getInstance()
                                                .getCookie(QuarkConstants.COOKIE_DOMAIN)
                                                .orEmpty()
                                            // 三态：成功才关闭登录页；凭证无效提示检查；网络失败保留输入、留在本页
                                            when (val result = loginSaveResult { viewModel.saveQuarkAccount(cookie) }) {
                                                SaveResult.Success -> {
                                                    SnackbarController.show(AppStrings.get(R.string.lg_login_success))
                                                    onSaved()
                                                }
                                                SaveResult.InvalidCredential ->
                                                    SnackbarController.show(AppStrings.get(R.string.lg_no_login_state_save))
                                                is SaveResult.NetworkError -> SnackbarController.show(result.message)
                                            }
                                        } finally {
                                            isSaving = false
                                        }
                                    }
                                },
                                enabled = !isSavingManual && !controller.isRendererGone
                            )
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    // 键盘避让：网页表单聚焦时把内容顶到键盘上方，输入框不被遮挡
                    .imePadding()
            ) {
                // 渲染进程崩溃后 controller 会重建 WebView，靠 generation 换视图（否则 AndroidView 仍持旧实例）
                key(controller.generation) {
                    AndroidView(
                        factory = { controller.webView },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (controller.isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                controller.failureMessage?.let { message ->
                    LoginLoadFailureOverlay(message = message, onRetry = controller.retryOrNull)
                }
            }
        }

        // 登录教程弹窗
        GlassOverlayDialog(
            show = showTutorial,
            title = AppStrings.get(R.string.lg_login_tutorial),
            onDismissRequest = { showTutorial = false }
        ) {
            Column(
                modifier = Modifier.padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = AppStrings.get(R.string.lg_quark_tutorial_1),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurface
                )
                Text(
                    text = AppStrings.get(R.string.lg_baidu_tutorial_2),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurface
                )
                Text(
                    text = AppStrings.get(R.string.lg_quark_tutorial_3),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurface
                )
                Text(
                    text = AppStrings.get(R.string.lg_quark_tutorial_4),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
            GlassDialogButton(
                onClick = { showTutorial = false },
                modifier = Modifier.fillMaxWidth(),
                role = GlassDialogButtonRole.Primary
            ) {
                Text(AppStrings.get(R.string.lg_got_it), style = MiuixTheme.textStyles.button)
            }
        }

        // 手动输入凭证弹窗（各平台统一标题，字段名沿用平台自身：Cookie）
        GlassOverlayDialog(
            show = showCookieDialog,
            title = AppStrings.get(R.string.lg_manual_credential),
            onDismissRequest = { if (!isSavingManual) showCookieDialog = false }
        ) {
            Column {
                Text(
                    text = AppStrings.get(R.string.lg_quark_cookie_hint),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                SyncedGlassTextField(
                    value = cookieInput,
                    onValueChange = { cookieInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    label = AppStrings.get(R.string.lg_paste_cookie_hint),
                    useLabelAsPlaceholder = true,
                    minLines = 4,
                    maxLines = 8
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassDialogButton(
                        onClick = { if (!isSavingManual) showCookieDialog = false },
                        modifier = Modifier.weight(1f),
                        enabled = !isSavingManual,
                        role = GlassDialogButtonRole.Normal
                    ) {
                        Text(AppStrings.get(R.string.lg_cancel), style = MiuixTheme.textStyles.button)
                    }
                    GlassDialogButton(
                        onClick = {
                            haptics.confirm()
                            scope.launch {
                                isSavingManual = true
                                try {
                                    when (val result = loginSaveResult { viewModel.saveQuarkAccount(cookieInput.trim()) }) {
                                        SaveResult.Success -> {
                                            SnackbarController.show(AppStrings.get(R.string.lg_login_success))
                                            showCookieDialog = false
                                            onSaved()
                                        }
                                        SaveResult.InvalidCredential ->
                                            SnackbarController.show(AppStrings.get(R.string.lg_cookie_incomplete))
                                        // 网络失败：保留弹窗与已输入内容，只提示重试
                                        is SaveResult.NetworkError -> SnackbarController.show(result.message)
                                    }
                                } finally {
                                    isSavingManual = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = cookieInput.isNotBlank() && !isSavingManual,
                        role = GlassDialogButtonRole.Primary
                    ) {
                        if (isSavingManual) {
                            LoginLoadingIndicator()
                        } else {
                            Text(AppStrings.get(R.string.lg_save), style = MiuixTheme.textStyles.button)
                        }
                    }
                }
            }
        }
    }
    }
}
