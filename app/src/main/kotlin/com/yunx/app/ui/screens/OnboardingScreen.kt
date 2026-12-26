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

import android.content.Intent
import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.yunx.app.ui.theme.LocalAppDarkTheme
import com.yunx.app.ui.components.LocalBlurBackdrop
import com.yunx.app.ui.components.blurBackdropSource
import com.yunx.app.ui.components.rememberBlurBackdrop
import com.yunx.app.ui.components.rememberSymbolVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.AllSdCardData
import top.yukonga.miuix.kmp.icon.symbol.ConnectionSpeed
import top.yukonga.miuix.kmp.icon.symbol.Favorites
import top.yukonga.miuix.kmp.icon.symbol.HtmlViewer
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.Lock
import top.yukonga.miuix.kmp.icon.symbol.OpenWithOtherApp
import top.yukonga.miuix.kmp.icon.symbol.PrivacySecurity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.yunx.app.R
import com.yunx.app.util.AppLinks
import com.yunx.app.util.AppStrings
import com.yunx.app.util.PermissionState
import com.yunx.app.ui.skin.Button
import com.yunx.app.ui.skin.Card
import com.yunx.app.ui.skin.CardDefaults
import com.yunx.app.ui.skin.Icon
import com.yunx.app.ui.skin.Surface
import com.yunx.app.ui.skin.Text
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.ProgressiveBlur
import top.yukonga.miuix.kmp.blur.progressiveTextureBlur
import com.yunx.app.ui.skin.SkinTheme as MiuixTheme
import com.yunx.app.ui.skin.overScrollVertical
import com.yunx.app.ui.skin.scrollEndHaptic

/**
 * 首次启动引导页（单页滚动）：介绍云析（免费）+ 功能特性 + 免责声明 + 权限准备 + 底部主操作。
 * 功能列表 + 免费说明 + 免责说明 + 权限准备区块（[PermissionSection]），视觉跟随当前皮肤。
 *
 * ★ 权限申请统一收口在本页（AGENTS.md §3.17）：通知 / 后台运行可跳过；
 *   存储权限在 Android 9 及以下是必要权限（没它保存必失败），未授权时底部「开始使用」置灰禁用
 *   （文案不变，不给跳过），授权入口是权限准备区块的存储卡片。
 */
@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // ★ 存储权限：Android 9 及以下是「必要权限」—— 没它下载能跑完，但保存一定失败
    //   （DownloadManager 保存前直接抛「未授予存储权限，无法保存到下载目录」）。
    //   状态提升在这里：未授权时底部「开始使用」置灰禁用。Android 10+ 走媒体库，
    //   storageGranted() 恒为 true ⇒ 这段整体无感。
    var storageGranted by remember { mutableStateOf(PermissionState.storageGranted(context)) }
    // 用户拒绝过一次：授权框可能已弹不出来（勾了「不再询问」），之后一律改跳应用详情页
    var storageDenied by remember { mutableStateOf(false) }
    val storageLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        storageGranted = PermissionState.storageGranted(context)
        if (!granted) storageDenied = true
    }
    // 从授权框 / 系统设置页返回时重查：只靠 remember 初值会出现"授权完返回还显示未授权"
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                storageGranted = PermissionState.storageGranted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val storageBlocking = PermissionState.storagePermissionRequired() && !storageGranted
    val requestStorage: () -> Unit = {
        if (storageDenied) {
            // 已经拒绝过：运行时装不了授权框，只能去应用详情页手动打开权限
            PermissionState.openAppDetails(context)
        } else {
            storageLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    val backdrop = rememberBlurBackdrop()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MiuixTheme.colorScheme.surface,
    ) {
        CompositionLocalProvider(LocalBlurBackdrop provides backdrop) {
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .blurBackdropSource(backdrop)
                        .scrollEndHaptic()
                        .overScrollVertical()
                        .verticalScroll(rememberScrollState())
                        // 边到边：顶部状态栏与底部导航栏高度由系统 inset 提供，正文滚入底部渐进毛玻璃下
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                        .navigationBarsPadding()
                        .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 120.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // ---------- 顶部：渐变图标 + 名称 + 标语 ----------
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    listOf(
                                        MiuixTheme.colorScheme.primary,
                                        MiuixTheme.colorScheme.tertiaryContainer
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.icon),
                            contentDescription = AppStrings.get(R.string.rs_app_icon_desc),
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(26.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = AppStrings.get(R.string.rs_app_name),
                        style = MiuixTheme.textStyles.headline1,
                        fontWeight = FontWeight.SemiBold,
                        color = MiuixTheme.colorScheme.onSurface
                    )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = AppStrings.get(R.string.rs_onboarding_tagline),
                style = MiuixTheme.textStyles.body1,
                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            // ---------- 功能特性 ----------
            OnboardingFeature(
                icon = rememberSymbolVector(MiuixIcons.Symbol.Link),
                title = AppStrings.get(R.string.rs_onboarding_feature_link_title),
                description = AppStrings.get(R.string.rs_onboarding_feature_link_desc)
            )
            OnboardingFeature(
                icon = rememberSymbolVector(MiuixIcons.Symbol.OpenWithOtherApp),
                title = AppStrings.get(R.string.vm_about_feature_video_title),
                description = AppStrings.get(R.string.rs_onboarding_feature_video_desc)
            )
            OnboardingFeature(
                icon = rememberSymbolVector(MiuixIcons.Symbol.ConnectionSpeed),
                title = AppStrings.get(R.string.vm_about_feature_download_title),
                description = AppStrings.get(R.string.vm_about_feature_download_desc)
            )
            OnboardingFeature(
                icon = rememberSymbolVector(MiuixIcons.Symbol.AllSdCardData),
                title = AppStrings.get(R.string.rs_onboarding_feature_multi_title),
                description = AppStrings.get(R.string.rs_onboarding_feature_multi_desc)
            )
            OnboardingFeature(
                icon = rememberSymbolVector(MiuixIcons.Symbol.Lock),
                title = AppStrings.get(R.string.rs_onboarding_feature_privacy_title),
                description = AppStrings.get(R.string.rs_onboarding_feature_privacy_desc)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ---------- 免费卡 ----------
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.defaultColors(
                    color = MiuixTheme.colorScheme.tertiaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = MiuixTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(14.dp),
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = rememberSymbolVector(MiuixIcons.Symbol.Favorites),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = MiuixTheme.colorScheme.onTertiaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.get(R.string.rs_fact_free),
                            style = MiuixTheme.textStyles.title3,
                            fontWeight = FontWeight.SemiBold,
                            color = MiuixTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            text = AppStrings.get(R.string.rs_onboarding_free_hint),
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // ---------- 免责声明 ----------
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.defaultColors(
                    color = MiuixTheme.colorScheme.surfaceContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = rememberSymbolVector(MiuixIcons.Symbol.PrivacySecurity),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MiuixTheme.colorScheme.onSurfaceSecondary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = AppStrings.get(R.string.rs_onboarding_disclaimer),
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceSecondary,
                        lineHeight = 20.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // ---------- 权限准备（AGENTS.md §3.17：权限申请统一收口） ----------
            PermissionSection(
                storageGranted = storageGranted,
                storageDenied = storageDenied,
                onRequestStorage = requestStorage
            )
            Spacer(modifier = Modifier.height(16.dp))

            // ---------- 开源仓库 ----------
            GitHubCard(context)

            Spacer(modifier = Modifier.height(8.dp))
        }

                // ---------- 底部操作（API 33+ 叠加渐进毛玻璃，低版本自动退回纯色 surface） ----------
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    if (backdrop != null) {
                        val surfaceColor = MiuixTheme.colorScheme.surface
                        val isDark = LocalAppDarkTheme.current
                        val blendAlpha = if (isDark) 0.34f else 0.52f
                        val blendEntries = remember(surfaceColor, blendAlpha) {
                            listOf(BlendColorEntry(color = surfaceColor.copy(alpha = blendAlpha)))
                        }
                        val blurColors = BlurDefaults.blurColors(blendColors = blendEntries)
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .progressiveTextureBlur(
                                    backdrop = backdrop,
                                    shape = RectangleShape,
                                    blurRadius = 20f,
                                    gradient = ProgressiveBlur.Bottom,
                                    colors = blurColors,
                                )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(MiuixTheme.colorScheme.surface)
                        )
                    }
                    Button(
                        onClick = onFinish,
                        // Android 9- 未授予存储权限时不给开始（存储权限是必要权限）；文案不变
                        enabled = !storageBlocking,
                        // defaultMinSize 而非固定 height：系统字体放大时按钮不会被裁切
                        modifier = Modifier
                            .fillMaxWidth()
                            // 手势导航条不能压住主操作按钮
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                            .defaultMinSize(minHeight = 52.dp)
                    ) {
                        Text(
                            text = AppStrings.get(R.string.rs_get_started),
                            style = MiuixTheme.textStyles.title3
                        )
                    }
                }
            }
        }
    }
}

/** 功能特性条目：平滑超椭圆图标底 + 标题 + 描述 */
@Composable
private fun OnboardingFeature(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    color = MiuixTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = MiuixTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MiuixTheme.textStyles.title4,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                textAlign = TextAlign.Start
            )
        }
    }
}

/** 开源仓库入口卡片 */
@Composable
private fun GitHubCard(context: android.content.Context) {
    Card(
        onClick = {
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(AppLinks.GITHUB_REPO))
                context.startActivity(intent)
            }
        },
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.defaultColors(
            color = MiuixTheme.colorScheme.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = MiuixTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp),
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = rememberSymbolVector(MiuixIcons.Symbol.HtmlViewer),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MiuixTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = AppStrings.get(R.string.rs_open_source_repo),
                    style = MiuixTheme.textStyles.title4,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurface
                )
                Text(
                    text = AppLinks.GITHUB_REPO_DISPLAY,
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceSecondary
                )
            }
            Icon(
                imageVector = rememberSymbolVector(MiuixIcons.Symbol.OpenWithOtherApp),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MiuixTheme.colorScheme.outline
            )
        }
    }
}
