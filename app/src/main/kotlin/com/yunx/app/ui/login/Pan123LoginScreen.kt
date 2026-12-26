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

import android.webkit.WebView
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
import com.yunx.app.data.network.Pan123Constants
import com.yunx.app.data.repository.SaveResult
import com.yunx.app.ui.SnackbarController
import com.yunx.app.ui.viewmodel.Pan123AccountViewModel
import kotlin.coroutines.resume
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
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
 * 123 云盘登录页（网页登录方案，与夸克/百度等一致）：
 * - WebView 打开官网个人盘主页 [Pan123Constants.WEB_LOGIN_URL]，由用户手动登录（统一走 [rememberLoginWebView]）；
 * - 登录成功后网页 SPA 会把 Bearer JWT 写入当前域 localStorage，键名 authorToken（旧账号密码登录的 data.token 同源同形）；
 * - 右上角「保存」/自动登录检测均从 localStorage 提取该值，经 user/info 接口校验后落库。
 */
@Composable
fun Pan123LoginScreen(
    viewModel: Pan123AccountViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }

    // 手动输入凭证弹窗状态
    var showTokenDialog by remember { mutableStateOf(false) }
    var tokenInput by remember { mutableStateOf("") }
    var isSavingManual by remember { mutableStateOf(false) }

    // 登录教程弹窗：进入页面即展示一次
    var showTutorial by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { showTutorial = true }

    // 统一 WebView：关闭文件访问 / 禁止混合内容 / 允许第三方 Cookie / 错误与超时回调 / 失败重试
    val controller = rememberLoginWebView(
        url = Pan123Constants.WEB_LOGIN_URL,
        userAgent = Pan123Constants.WEB_UA,
        injectViewport = true
    )

    // 保存中允许返回：网络卡死时不能把用户困在登录页；离开时提示保存已取消
    val exitLogin: () -> Unit = {
        if (isSaving || isSavingManual) SnackbarController.show(AppStrings.get(R.string.lg_save_cancelled))
        onBack()
    }

    // 自动登录检测：网页登录完成（authorToken 写入 localStorage）即自动提取并校验登录，无需手动点「保存」
    rememberWebLoginAutoDetect(
        sampleCredential = { controller.webView.readLocalStorageValue(Pan123Constants.LOCAL_STORAGE_TOKEN_KEY) },
        isPlausible = { it.isNotBlank() },
        validateAndSave = { loginSaveResult { viewModel.saveToken(it) } == SaveResult.Success },
        isPaused = { isSaving || isSavingManual || showTokenDialog || controller.isRendererGone },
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
                    title = AppStrings.get(R.string.lg_pan123_title),
                    color = if (backdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface,
                    navigationIcon = {
                        // 顶栏返回始终可点：保存中也要能退出，避免用户被困
                        IconButton(onClick = exitLogin) {
                            SymbolBackIcon(contentDescription = AppStrings.get(R.string.lg_back))
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { if (!isSaving && !isSavingManual) showTokenDialog = true },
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
                                            // 提取网页 localStorage 的 authorToken 作为登录凭证
                                            val token = controller.webView
                                                .readLocalStorageValue(Pan123Constants.LOCAL_STORAGE_TOKEN_KEY)
                                            // 三态：成功才关闭登录页；凭证无效提示检查；网络失败保留输入、留在本页
                                            val result = if (token.isBlank()) {
                                                SaveResult.InvalidCredential
                                            } else {
                                                loginSaveResult { viewModel.saveToken(token) }
                                            }
                                            when (result) {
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
                    text = AppStrings.get(R.string.lg_pan123_tutorial_1),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurface
                )
                Text(
                    text = AppStrings.get(R.string.lg_pan115_tutorial_2),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurface
                )
                Text(
                    text = AppStrings.get(R.string.lg_pan123_tutorial_3),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurface
                )
                Text(
                    text = AppStrings.get(R.string.lg_pan123_tutorial_4),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurface
                )
                Text(
                    text = AppStrings.get(R.string.lg_pan123_tutorial_5),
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

        // 手动输入凭证弹窗（各平台统一标题，字段名沿用平台自身：authorToken）
        GlassOverlayDialog(
            show = showTokenDialog,
            title = AppStrings.get(R.string.lg_manual_credential),
            onDismissRequest = { if (!isSavingManual) showTokenDialog = false }
        ) {
            Column {
                Text(
                    text = AppStrings.get(R.string.lg_pan123_token_hint),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                SyncedGlassTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    label = AppStrings.get(R.string.lg_paste_token_hint),
                    useLabelAsPlaceholder = true,
                    minLines = 4,
                    maxLines = 8
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassDialogButton(
                        onClick = { if (!isSavingManual) showTokenDialog = false },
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
                                    when (val result = loginSaveResult { viewModel.saveToken(tokenInput.trim()) }) {
                                        SaveResult.Success -> {
                                            SnackbarController.show(AppStrings.get(R.string.lg_login_success))
                                            showTokenDialog = false
                                            onSaved()
                                        }
                                        SaveResult.InvalidCredential ->
                                            SnackbarController.show(AppStrings.get(R.string.lg_token_incomplete))
                                        // 网络失败：保留弹窗与已输入内容，只提示重试
                                        is SaveResult.NetworkError -> SnackbarController.show(result.message)
                                    }
                                } finally {
                                    isSavingManual = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = tokenInput.isNotBlank() && !isSavingManual,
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

/**
 * 读取当前 WebView 页面 localStorage 中 [key] 的值（123 云盘登录态存于 authorToken）。
 * ⚠️ 依赖 123 站点私有实现（键名 authorToken / 值为裸 JWT），官网改版可能失效——失效时用户可走「粘贴 Token」兜底。
 * JS 侧用 encodeURIComponent 包一层返回，避免 JWT 特殊字符干扰 evaluateJavascript 的 JSON 返回值解析；
 * 页面未就绪 / 跨域（如还停留在登录跳转中间页）时返回空串，由调用方继续轮询。
 */
private suspend fun WebView.readLocalStorageValue(key: String): String =
    withTimeoutOrNull(2_000) {
        suspendCancellableCoroutine { cont ->
            try {
                evaluateJavascript(
                    "(function(){try{var v=localStorage.getItem('" + key + "');" +
                        "return v===null?'':encodeURIComponent(v)}catch(e){return ''}})()"
                ) { result ->
                    val raw = result?.trim() ?: ""
                    val value = when {
                        raw.isEmpty() || raw == "\"\"" || raw == "null" -> ""
                        raw.length >= 2 && raw.startsWith("\"") && raw.endsWith("\"") ->
                            raw.substring(1, raw.length - 1)
                        else -> raw
                    }
                    val decoded = if (value.isBlank()) "" else
                        runCatching { java.net.URLDecoder.decode(value, "UTF-8") }.getOrDefault("")
                    if (cont.isActive) cont.resume(decoded)
                }
            } catch (e: Exception) {
                if (cont.isActive) cont.resume("")
            }
        }
    } ?: ""
