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
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.PackageInfoCompat
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.theme.CouiTheme
import com.yunx.app.R
import com.yunx.app.data.network.SharePlatform
import com.yunx.app.data.network.video.VideoPlatform
import com.yunx.app.ui.components.CouiRowPosition
import com.yunx.app.ui.components.CouiSettingsDivider
import com.yunx.app.ui.components.CouiSettingsFooter
import com.yunx.app.ui.components.CouiSettingsGroup
import com.yunx.app.ui.components.CouiSettingsNavigationRow
import com.yunx.app.ui.components.CouiSettingsScaffold
import com.yunx.app.ui.items.logoRes
import com.yunx.app.util.AppLinks
import com.yunx.app.util.AppStrings
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.CloudFill
import top.yukonga.miuix.kmp.icon.symbol.PrivacySecurity
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.squircle.squircleSurface
import top.yukonga.miuix.kmp.symbol.Symbol
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 关于云析页（COUI-Kit 原生设置页体系 + `miuix-squircle` GPU SDF 平滑圆角）。
 */
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onPreviewOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pkgInfo = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0) }.getOrNull()
    }
    val versionName = pkgInfo?.versionName ?: "1.0"
    val versionCode = pkgInfo?.let { PackageInfoCompat.getLongVersionCode(it).toInt() } ?: 1
    val pageColors = CouiPageDefaults.themeColors()

    CouiSettingsScaffold(
        title = AppStrings.get(R.string.vm_about_title),
        onBack = onBack,
        modifier = modifier,
    ) {
        // ---------- App 头部 ----------
        AppHeader(versionName = versionName, versionCode = versionCode)
        Spacer(modifier = Modifier.height(16.dp))

        // ---------- 简介 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.vm_about_intro_title),
            modifier = Modifier.padding(bottom = 12.dp),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                CardIcon(MiuixIcons.Symbol.CloudFill)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = AppStrings.get(R.string.vm_about_app_name),
                        kind = CouiTextKind.ItemTitle,
                        color = pageColors.title,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = AppStrings.get(R.string.vm_about_intro),
                        kind = CouiTextKind.ItemSummary,
                        color = pageColors.summary,
                    )
                }
            }
        }

        // ---------- 支持平台 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.vm_about_supported_platforms),
            modifier = Modifier.padding(bottom = 12.dp),
        ) {
            PlatformContent()
        }

        // ---------- 功能特性 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.vm_about_features),
            modifier = Modifier.padding(bottom = 12.dp),
        ) {
            FeatureContent()
        }

        // ---------- 技术栈 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.vm_about_tech_stack),
            modifier = Modifier.padding(bottom = 12.dp),
        ) {
            TechContent()
        }

        // ---------- 相关操作 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.vm_link_open_shortcuts),
            modifier = Modifier.padding(bottom = 12.dp),
        ) {
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.vm_about_preview_onboarding_title),
                summary = AppStrings.get(R.string.vm_about_preview_onboarding_desc),
                position = CouiRowPosition.First,
                onClick = onPreviewOnboarding,
            )
            CouiSettingsDivider()
            CouiSettingsNavigationRow(
                title = AppStrings.get(R.string.rs_open_source_repo),
                summary = AppLinks.GITHUB_REPO_DISPLAY,
                position = CouiRowPosition.Last,
                onClick = {
                    runCatching {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(AppLinks.GITHUB_REPO))
                        context.startActivity(intent)
                    }
                },
            )
        }

        // ---------- 免责声明 ----------
        CouiSettingsGroup(
            title = AppStrings.get(R.string.rs_disclaimer_title),
            modifier = Modifier.padding(bottom = 12.dp),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                CardIcon(MiuixIcons.Symbol.PrivacySecurity)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = AppStrings.get(R.string.vm_about_terms_title),
                        kind = CouiTextKind.ItemTitle,
                        color = pageColors.title,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = AppStrings.get(R.string.vm_about_disclaimer_body),
                        kind = CouiTextKind.ItemSummary,
                        color = pageColors.summary,
                    )
                }
            }
        }

        // ---------- 开源协议与页脚（COUI 官方 Footer） ----------
        CouiSettingsFooter(
            text = "${AppStrings.get(R.string.vm_about_license)}\n${AppStrings.get(R.string.vm_about_version, versionName)}",
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** App 头部：平滑超椭圆图标 + 应用名 + 版本 + 标语 */
@Composable
private fun AppHeader(versionName: String, versionCode: Int) {
    val pageColors = CouiPageDefaults.themeColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .squircleClip(24.dp)
                .background(
                    brush = Brush.linearGradient(
                        listOf(
                            CouiTheme.colorScheme.controlAccent,
                            MiuixTheme.colorScheme.surfaceContainerHigh
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.icon),
                contentDescription = AppStrings.get(R.string.rs_app_icon_desc),
                modifier = Modifier
                    .size(88.dp)
                    .squircleClip(24.dp),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = AppStrings.get(R.string.rs_app_name),
            kind = CouiTextKind.TopBar,
            color = pageColors.title,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = AppStrings.get(R.string.vm_about_version_name, versionName, versionCode),
            kind = CouiTextKind.ItemSummary,
            color = pageColors.summary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = AppStrings.get(R.string.vm_about_tagline),
            kind = CouiTextKind.GroupFooter,
            color = pageColors.summary,
            textAlign = TextAlign.Center,
        )
    }
}

/** 平台胶囊条目：各平台官方 logo 资源 + 展示名（数据来自 SharePlatform / VideoPlatform） */
private data class PlatformChip(@DrawableRes val logoRes: Int, val name: String)

/** 支持平台内容：网盘来自 SharePlatform（GitHub 不算网盘），视频解析来自 VideoPlatform */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlatformContent() {
    val drives = SharePlatform.entries
        .filter { it != SharePlatform.GITHUB }
        .map { PlatformChip(it.logoRes(), it.displayName) }
    val videos = VideoPlatform.entries.map { PlatformChip(it.logoRes(), it.displayName) }
    Column(modifier = Modifier.padding(16.dp)) {
        PlatformChipGroup(label = AppStrings.get(R.string.rs_platform_generic), chips = drives)
        Spacer(modifier = Modifier.height(12.dp))
        PlatformChipGroup(label = AppStrings.get(R.string.csb_drive_section_video), chips = videos)
    }
}

/** 平台分组：分组小标题 + 一组 GPU SDF 平滑圆角胶囊 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlatformChipGroup(label: String, chips: List<PlatformChip>) {
    val pageColors = CouiPageDefaults.themeColors()
    Text(
        text = label,
        kind = CouiTextKind.GroupTitle,
        color = pageColors.summary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chips.forEach { chip ->
            Row(
                modifier = Modifier
                    .squircleSurface(
                        color = MiuixTheme.colorScheme.surfaceContainerHigh,
                        cornerRadius = 10.dp,
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(chip.logoRes),
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = chip.name,
                    kind = CouiTextKind.ItemSummary,
                    color = pageColors.title,
                )
            }
        }
    }
}

/** 功能特性内容 */
@Composable
private fun FeatureContent() {
    val pageColors = CouiPageDefaults.themeColors()
    val features = listOf(
        AppStrings.get(R.string.vm_about_feature_netdisk_title) to AppStrings.get(R.string.vm_about_feature_netdisk_desc),
        AppStrings.get(R.string.vm_about_feature_video_title) to AppStrings.get(R.string.vm_about_feature_video_desc),
        AppStrings.get(R.string.vm_about_feature_preview_title) to AppStrings.get(R.string.vm_about_feature_preview_desc),
        AppStrings.get(R.string.vm_about_feature_mux_title) to AppStrings.get(R.string.vm_about_feature_mux_desc),
        AppStrings.get(R.string.vm_about_feature_download_title) to AppStrings.get(R.string.vm_about_feature_download_desc),
        AppStrings.get(R.string.vm_about_feature_cleanup_title) to AppStrings.get(R.string.vm_about_feature_cleanup_desc),
        AppStrings.get(R.string.vm_about_feature_credentials_title) to AppStrings.get(R.string.vm_about_feature_credentials_desc)
    )
    Column(modifier = Modifier.padding(16.dp)) {
        features.forEachIndexed { index, (title, desc) ->
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .size(6.dp)
                        .background(CouiTheme.colorScheme.controlAccent, CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        kind = CouiTextKind.ItemTitle,
                        color = pageColors.title,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = desc,
                        kind = CouiTextKind.ItemSummary,
                        color = pageColors.summary,
                    )
                }
            }
            if (index < features.lastIndex) {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

/** 技术栈内容 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TechContent() {
    val pageColors = CouiPageDefaults.themeColors()
    val techs = listOf(
        "Kotlin", "Jetpack Compose", "Miuix", "COUI-Kit", "Room", "OkHttp", "KSP",
        "Media3 ExoPlayer", "Coil 3"
    )
    Column(modifier = Modifier.padding(16.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            techs.forEach { name ->
                Box(
                    modifier = Modifier
                        .squircleBackground(
                            color = MiuixTheme.colorScheme.surfaceContainerHigh,
                            cornerRadius = 8.dp,
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = name,
                        kind = CouiTextKind.ItemSummary,
                        color = pageColors.summary,
                    )
                }
            }
        }
    }
}

/** 卡片图标平滑超椭圆底 */
@Composable
private fun CardIcon(symbol: VariableSymbol) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .squircleBackground(
                color = MiuixTheme.colorScheme.surfaceContainerHigh,
                cornerRadius = 12.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Symbol(
            symbol = symbol,
            contentDescription = null,
            weight = SymbolWeights.Medium,
            modifier = Modifier.size(20.dp),
            tint = CouiTheme.colorScheme.controlAccent,
        )
    }
}
