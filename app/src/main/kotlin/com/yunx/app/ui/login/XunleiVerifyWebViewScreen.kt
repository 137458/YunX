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

import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import com.yunx.app.ui.components.BlurredBar
import com.yunx.app.ui.components.LocalBlurBackdrop
import com.yunx.app.ui.components.SymbolBackIcon
import com.yunx.app.ui.components.blurBackdropSource
import com.yunx.app.ui.components.rememberBlurBackdrop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.yunx.app.R
import com.yunx.app.util.AppStrings
import com.yunx.app.data.network.XunleiConstants
import com.yunx.app.util.webview.destroyWebView
import org.json.JSONObject
import com.yunx.app.ui.skin.IconButton
import com.yunx.app.ui.skin.LinearProgressIndicator
import com.yunx.app.ui.skin.SkinScaffold as Scaffold
import com.yunx.app.ui.skin.SkinTopAppBar as TopAppBar
import com.yunx.app.ui.skin.SkinTheme as MiuixTheme

private class XunleiJsBridge(
    private val onSuccess: (String) -> Unit,
    private val onClose: () -> Unit
) {
    @JavascriptInterface
    fun onVerifyResult(resultJson: String) = onSuccess(resultJson)

    @JavascriptInterface
    fun close() = onClose()
}

private fun attachVerificationBridge(webView: WebView, bridge: XunleiJsBridge) {
    webView.addJavascriptInterface(bridge, "XLJSWebViewBridge")
}

/**
 * 迅雷验证页应用内承载（V3 · 实测修复）。
 *
 * 真正根因（反编译 vertifyPhone.js + 无头 Chromium 实测）：
 * 1) init 配置必须带非空 IFRAME_BOX_ID，否则 modifyConfig 里
 *    `"" == IFRAME_BOX_ID && !this.isMobileSDK()` 会调用包里根本不存在的
 *    isMobileSDK() 抛 TypeError → init 中止 → showPanel 永不执行 → 空白；
 * 2) 页面用 parseQueryString(location.href) 从 URL 读 deviceid（不读 init 配置），
 *    必须把 deviceid 拼进 URL，否则点"获取验证码"报 deviceid不能为空。
 */
@Composable
fun XunleiVerifyWebViewScreen(
    verifyUrl: String,
    deviceId: String,
    onResult: (success: Boolean, extra: String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }
    // 渲染进程崩溃后旧 WebView 不可再用，只能重建：epoch 变化时 remember 会造一个新的
    var webViewEpoch by remember { mutableIntStateOf(0) }
    var rendererGone by remember { mutableStateOf(false) }
    // 重建预算：页面级状态，离开本页即销毁，重新进入重新计数
    var restartBudget by remember { mutableStateOf(RendererRestartBudget()) }
    val trustedInitialUrl = remember(verifyUrl) { XunleiVerificationPolicy.isTrustedPage(verifyUrl) }

    LaunchedEffect(verifyUrl, trustedInitialUrl) {
        if (!trustedInitialUrl) onResult(false, "untrusted_verify_url")
    }

    val bridge: XunleiJsBridge = remember(onResult) {
        XunleiJsBridge(
            onSuccess = { resultJson ->
                Handler(Looper.getMainLooper()).post { onResult(true, resultJson) }
            },
            onClose = {
                Handler(Looper.getMainLooper()).post { onResult(false, "user_closed") }
            }
        )
    }

    val webView = remember(verifyUrl, webViewEpoch) {
        WebView(context).apply {
            // 统一登录 WebView 加固：关闭文件访问 / 禁止混合内容 / 允许第三方 Cookie（UA 用迅雷 App UA）
            LoginWebViewDefaults.apply(this, XunleiConstants.APP_UA)
            if (trustedInitialUrl) attachVerificationBridge(this, bridge)
            webViewClient = object : DiagnosticWebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    isLoading = true
                    if (!XunleiVerificationPolicy.isTrustedPage(url)) {
                        view?.stopLoading()
                        view?.removeJavascriptInterface("XLJSWebViewBridge")
                        onResult(false, "untrusted_verify_navigation")
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    isLoading = false
                    if (XunleiVerificationPolicy.isTrustedPage(url)) {
                        view?.evaluateJavascript(buildInitScript(deviceId), null)
                    } else {
                        view?.removeJavascriptInterface("XLJSWebViewBridge")
                    }
                }

                @Deprecated("继承自 WebView 的弃用回调，旧 WebView 仍走此签名，需保留覆写")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                    if (XunleiVerificationPolicy.isTrustedCallback(url)) {
                        onResult(true, url.orEmpty())
                        return true
                    }
                    return !XunleiVerificationPolicy.isTrustedPage(url)
                }

                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val url = request?.url?.toString()
                    if (XunleiVerificationPolicy.isTrustedCallback(url)) {
                        onResult(true, url.orEmpty())
                        return true
                    }
                    return !XunleiVerificationPolicy.isTrustedPage(url)
                }

                override fun onRendererGone() {
                    isLoading = false
                    rendererGone = true
                }
            }
            webChromeClient = WebChromeClient()
            // 【修复点 1】页面用 parseQueryString(location.href) 读 deviceid，
            // 必须把 deviceid 拼进 URL，否则发短信会报 "deviceid不能为空"。
            loadUrl(if (trustedInitialUrl) withDeviceId(verifyUrl, deviceId) else "about:blank")
        }
    }

    // 渲染进程崩溃时基类已先销毁过，destroyWebView 保证真正只销毁一次
    DisposableEffect(webView) { onDispose { destroyWebView(webView) } }
    // 返回由 NavHost 处理（本页已是 destination），系统预测性返回动画得以保留

    val backdrop = rememberBlurBackdrop()

    CompositionLocalProvider(LocalBlurBackdrop provides backdrop) {
    Scaffold(
        topBar = {
            BlurredBar(backdrop = backdrop) {
                TopAppBar(
                    title = AppStrings.get(R.string.lg_xunlei_verify_title),
                    color = if (backdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface,
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            SymbolBackIcon(contentDescription = AppStrings.get(R.string.lg_back))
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
            // 键盘避让：验证页验证码输入框聚焦时不被键盘遮挡
            Box(Modifier.fillMaxSize().padding(innerPadding).imePadding()) {
                key(webViewEpoch) {
                    AndroidView(factory = { webView }, modifier = Modifier.fillMaxSize())
                }
                if (isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                    )
                }
                if (rendererGone) {
                    LoginLoadFailureOverlay(
                        message = rendererCrashMessage(restartBudget),
                        onRetry = if (restartBudget.canRetry) {
                            {
                                restartBudget = restartBudget.consume()
                                rendererGone = false
                                isLoading = true
                                webViewEpoch++
                            }
                        } else null
                    )
                }
            }
        }
    }
    }
}

/**
 * 把 deviceid 安全地拼到 reviewurl 后面。
 * 页面只认 URL 里的 deviceid（init 配置里的 deviceid 它不读）。
 */
private fun withDeviceId(url: String, deviceId: String): String {
    if (deviceId.isBlank()) return url
    val sep = if (url.contains('?')) '&' else '?'
    return "$url${sep}deviceid=${Uri.encode(deviceId)}"
}

/**
 * 核心修复脚本（V3）：
 * 1) 设置 window.env（顶层 WebView 中 window.parent === window，等效 parent.env）；
 * 2) 【关键】init 配置必须带 IFRAME_BOX_ID（非空），
 *    否则 modifyConfig 会执行 this.isMobileSDK() 抛错，init 中止 → 永久空白；
 * 3) 防御性注入 isMobileSDK 桩（即便未来版本不短路也不至于崩）；
 * 4) 轮询等待 window.XlCaptcha.init 就绪后调用，带 VERTIFYSUCCFUNC 回传成功结果；
 * 5) __xunleiInited 守卫避免重复 init。
 */
private fun buildInitScript(deviceId: String): String {
    val pkg = "ANDROID-com.xunlei.downloadprovider"   // 必须与 reviewurl 里的 appName 一致
    val cv = XunleiConstants.APP_CLIENT_VERSION      // 8.31.0.9726
    val pkgJs = JSONObject.quote(pkg)
    val clientVersionJs = JSONObject.quote(cv)
    val deviceIdJs = JSONObject.quote(deviceId)
    return """
        (function(){
          try {
            window.env = 'android';
            window.appid = '40';
            window.appName = $pkgJs;
            window.clientVersion = $clientVersionJs;
            window.deviceid = $deviceIdJs;
            window.platformVersion = '10';
            window.event = 'login3';
          } catch(e) {}
          function fire(){
            if (window.__xunleiInited) return true;
            if (window.XlCaptcha && typeof window.XlCaptcha.init === 'function') {
              try {
                // 防御：补齐缺失的原生方法（包里未定义 isMobileSDK）
                if (typeof window.XlCaptcha.isMobileSDK !== 'function') {
                  window.XlCaptcha.isMobileSDK = function(){ return false; };
                }
                window.XlCaptcha.init({
                  appid: '40',
                  appName: $pkgJs,
                  clientVersion: $clientVersionJs,
                  deviceid: $deviceIdJs,
                  event: 'login3',
                  platformVersion: '10',
                  IFRAME_BOX_ID: 'captch-wrap',
                  VERTIFYSUCCFUNC: function(res){
                    try { window.XLJSWebViewBridge.onVerifyResult(JSON.stringify(res || {})); } catch(e){}
                  }
                });
                window.__xunleiInited = true;
                return true;
              } catch(e) { console.error('XlCaptcha.init failed', e); }
            }
            return false;
          }
          if (!fire()) {
            var t = setInterval(function(){ if (fire()) { clearInterval(t); } }, 120);
            setTimeout(function(){ clearInterval(t); }, 10000);
          }
        })();
    """.trimIndent()
}
