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

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.yunx.app.R
import com.yunx.app.util.AppStrings
import com.yunx.app.ui.SnackbarController
import com.yunx.app.ui.components.BlurredBar
import com.yunx.app.ui.components.GlassOverlayDialog
import com.yunx.app.ui.components.LocalBlurBackdrop
import com.yunx.app.ui.components.SymbolBackIcon
import com.yunx.app.ui.components.SyncedPasswordField
import com.yunx.app.ui.components.SyncedTextField
import com.yunx.app.ui.components.blurBackdropSource
import com.yunx.app.ui.components.rememberBlurBackdrop
import com.yunx.app.ui.components.rememberSymbolVector
import com.yunx.app.ui.viewmodel.LanzouAccountViewModel
import kotlinx.coroutines.launch
import com.yunx.app.ui.skin.Button
import com.yunx.app.ui.skin.ButtonDefaults
import com.yunx.app.ui.skin.Icon
import com.yunx.app.ui.skin.IconButton
import com.yunx.app.ui.skin.rememberSkinChromeScrollBehavior
import com.yunx.app.ui.skin.SkinScaffold as Scaffold
import com.yunx.app.ui.skin.Text
import com.yunx.app.ui.skin.SkinTopAppBar as TopAppBar
import com.yunx.app.ui.skin.SkinGlassDialogButton as GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Hide
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.icon.symbol.Show
import com.yunx.app.ui.skin.SkinTheme as MiuixTheme
import com.yunx.app.ui.skin.overScrollVertical

/**
 * 蓝奏云登录页（仅账号密码登录）：
 * 调用官网登录接口（accounts.woozooo.com，含 acw_sc__v2 人机校验）换取 Cookie 并落库。
 */
@Composable
fun LanzouLoginScreen(
    viewModel: LanzouAccountViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var account by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showTutorial by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { showTutorial = true }

    // 保存期间禁止返回：只在此时注册回调，平时返回交由 NavHost 处理（保留预测性返回动画）
    BackHandler(enabled = isSaving) { /* 保存中忽略返回 */ }

    val scrollBehavior = rememberSkinChromeScrollBehavior()
    val backdrop = rememberBlurBackdrop()

    CompositionLocalProvider(LocalBlurBackdrop provides backdrop) {
    Scaffold(
        topBar = {
            BlurredBar(
                backdrop = backdrop,
                scrollBehavior = scrollBehavior.miuix,
            ) {
                TopAppBar(
                    title = AppStrings.get(R.string.lg_lanzou_title),
                    scrollBehavior = scrollBehavior,
                    color = if (backdrop != null) Color.Transparent else MiuixTheme.colorScheme.surface,
                    navigationIcon = {
                        IconButton(onClick = { if (!isSaving) onBack() }) {
                            SymbolBackIcon(contentDescription = AppStrings.get(R.string.lg_back))
                        }
                    },
                    actions = {
                        IconButton(onClick = { showTutorial = true }, enabled = !isSaving) {
                            Icon(
                                rememberSymbolVector(MiuixIcons.Symbol.Info),
                                contentDescription = AppStrings.get(R.string.lg_login_instructions),
                                tint = MiuixTheme.colorScheme.onSurfaceVariantActions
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection)
                .overScrollVertical()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 24.dp,
                    top = innerPadding.calculateTopPadding() + 24.dp,
                    end = 24.dp,
                    bottom = innerPadding.calculateBottomPadding() + 24.dp
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = AppStrings.get(R.string.lg_lanzou_hint),
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )

            SyncedTextField(
                value = account,
                onValueChange = {
                    account = it
                    error = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = AppStrings.get(R.string.lg_lanzou_username_label),
                useLabelAsPlaceholder = true,
                singleLine = true,
                enabled = !isSaving
            )

            SyncedPasswordField(
                value = password,
                onValueChange = {
                    password = it
                    error = null
                },
                visible = passwordVisible,
                modifier = Modifier.fillMaxWidth(),
                label = AppStrings.get(R.string.lg_password),
                enabled = !isSaving,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            rememberSymbolVector(if (passwordVisible) MiuixIcons.Symbol.Hide else MiuixIcons.Symbol.Show),
                            contentDescription = if (passwordVisible) AppStrings.get(R.string.lg_hide_password) else AppStrings.get(R.string.lg_show_password)
                        )
                    }
                }
            )

            error?.let {
                Text(
                    text = it,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    scope.launch {
                        isSaving = true
                        error = null
                        val result = viewModel.login(account.trim(), password)
                        isSaving = false
                        result
                            .onSuccess {
                                SnackbarController.show(AppStrings.get(R.string.lg_login_success))
                                onSaved()
                            }
                            .onFailure { error = it.message ?: AppStrings.get(R.string.lg_login_failed_check) }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                enabled = account.isNotBlank() && password.isNotBlank() && !isSaving,
                colors = ButtonDefaults.buttonColorsPrimary()
            ) {
                if (isSaving) {
                    LoginLoadingIndicator(text = AppStrings.get(R.string.lg_logging_in))
                } else {
                    Text(AppStrings.get(R.string.lg_login), style = MiuixTheme.textStyles.button)
                }
            }
        }
        }
    }

    GlassOverlayDialog(
        show = showTutorial,
        title = AppStrings.get(R.string.lg_login_instructions),
        onDismissRequest = { showTutorial = false }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(AppStrings.get(R.string.lg_lanzou_tutorial_1), style = MiuixTheme.textStyles.body2)
            Text(
                AppStrings.get(R.string.lg_lanzou_tutorial_2),
                style = MiuixTheme.textStyles.body2
            )
            Text(
                AppStrings.get(R.string.lg_lanzou_tutorial_3),
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
            Spacer(modifier = Modifier.height(8.dp))
            GlassDialogButton(
                onClick = { showTutorial = false },
                modifier = Modifier.fillMaxWidth(),
                role = GlassDialogButtonRole.Primary
            ) {
                Text(AppStrings.get(R.string.lg_got_it), style = MiuixTheme.textStyles.button)
            }
        }
    }
    }
}
