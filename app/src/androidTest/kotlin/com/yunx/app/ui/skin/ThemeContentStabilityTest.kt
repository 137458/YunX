/*
 * YunX (云析) - A network drive share-link parser and high-speed downloader for Android.
 * Copyright (C) 2026 CYQawa
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.yunx.app.ui.skin

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yunx.app.data.prefs.SettingsRepository
import com.yunx.app.ui.theme.AppThemeManager
import com.yunx.app.ui.theme.ComposeEmptyActivityTheme
import java.util.concurrent.atomic.AtomicInteger
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThemeContentStabilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val settings by lazy { SettingsRepository(context) }
    private var previousSkin = UiSkin.MIUIX

    @Before
    fun rememberSkin() {
        previousSkin = UiSkin.fromPersistedIndex(settings.uiSkinIndex)
        AppThemeManager.setUiSkin(context, UiSkin.MIUIX)
    }

    @After
    fun restoreSkin() {
        AppThemeManager.setUiSkin(context, previousSkin)
    }

    @Test
    fun switchingSkinsKeepsNavDestinationAndRememberSaveableState() {
        composeRule.setContent {
            ComposeEmptyActivityTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        Button(
                            onClick = { navController.navigate("detail") },
                            modifier = Modifier.testTag("open-detail"),
                        ) {
                            Text("打开详情")
                        }
                    }
                    composable("detail") {
                        var edits by rememberSaveable { mutableIntStateOf(0) }
                        Column {
                            Text("详情", modifier = Modifier.testTag("destination"))
                            Text("编辑次数：$edits", modifier = Modifier.testTag("edit-count"))
                            Button(onClick = { edits++ }, modifier = Modifier.testTag("edit")) {
                                Text("编辑")
                            }
                        }
                    }
                }
            }
        }

        composeRule.onNodeWithTag("open-detail").performClick()
        composeRule.onNodeWithTag("edit").performClick()
        composeRule.onNodeWithTag("edit-count").assertTextContains("编辑次数：1")

        setSkin(UiSkin.COUI)
        composeRule.onNodeWithTag("destination").assertTextContains("详情")
        composeRule.onNodeWithTag("edit-count").assertTextContains("编辑次数：1")

        setSkin(UiSkin.MIUIX)
        composeRule.onNodeWithTag("destination").assertTextContains("详情")
        composeRule.onNodeWithTag("edit-count").assertTextContains("编辑次数：1")

        composeRule.runOnIdle {
            assertEquals(UiSkin.MIUIX, AppThemeManager.uiSkin)
        }
    }

    @Test
    fun persistedSkinChangesReloadTheThemeFromAnotherRepositoryInstance() {
        composeRule.setContent {
            ComposeEmptyActivityTheme {
                Text(LocalUiSkin.current.name, modifier = Modifier.testTag("current-skin"))
            }
        }

        listOf(UiSkin.COUI, UiSkin.MIUIX).forEach { skin ->
            composeRule.runOnIdle {
                SettingsRepository(context).uiSkinIndex = skin.persistedIndex
            }
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("current-skin").assertTextContains(skin.name)
            composeRule.runOnIdle {
                assertEquals(skin.persistedIndex, SettingsRepository(context).uiSkinIndex)
                assertEquals(skin, AppThemeManager.uiSkin)
            }
        }
    }

    @Test
    fun switchingSkinsKeepsOpenDialogAndDoesNotDispatchFalseDismissal() {
        assertPopupSurvivesSkinSwitch(asBottomSheet = false)
    }

    @Test
    fun switchingSkinsKeepsOpenBottomSheetAndDoesNotDispatchFalseDismissal() {
        assertPopupSurvivesSkinSwitch(asBottomSheet = true)
    }

    private fun assertPopupSurvivesSkinSwitch(asBottomSheet: Boolean) {
        val requests = AtomicInteger()
        val completions = AtomicInteger()
        composeRule.setContent {
            ComposeEmptyActivityTheme {
                var show by rememberSaveable { mutableStateOf(false) }
                Button(onClick = { show = true }, modifier = Modifier.testTag("open-popup")) {
                    Text("打开弹窗")
                }
                val popupContent: @Composable () -> Unit = {
                    Column {
                        Text("弹窗内容", modifier = Modifier.testTag("popup-content"))
                        Button(onClick = { show = false }, modifier = Modifier.testTag("close-popup")) {
                            Text("关闭弹窗")
                        }
                    }
                }
                if (asBottomSheet) {
                    SkinGlassBottomSheet(
                        show = show,
                        backdrop = null,
                        renderInRootScaffold = false,
                        onDismissRequest = {
                            requests.incrementAndGet()
                            show = false
                        },
                        onDismissFinished = { completions.incrementAndGet() },
                    ) { popupContent() }
                } else {
                    SkinGlassDialog(
                        show = show,
                        onDismissRequest = {
                            requests.incrementAndGet()
                            show = false
                        },
                        onDismissFinished = { completions.incrementAndGet() },
                        content = popupContent,
                    )
                }
            }
        }

        composeRule.onNodeWithTag("open-popup").performClick()
        composeRule.onNodeWithTag("popup-content").assertIsDisplayed()
        listOf(UiSkin.COUI, UiSkin.MIUIX).forEach { skin ->
            setSkin(skin)
            composeRule.onNodeWithTag("popup-content").assertIsDisplayed()
            assertEquals("皮肤切换不能被误认为用户关闭弹窗", 0, requests.get())
            assertEquals("皮肤切换不能发送退场完成回调", 0, completions.get())
        }

        composeRule.onNodeWithTag("close-popup").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) { completions.get() == 1 }
        composeRule.waitForIdle()
        assertEquals(0, requests.get())
        assertEquals(1, completions.get())
    }

    private fun setSkin(skin: UiSkin) {
        composeRule.runOnIdle { AppThemeManager.setUiSkin(context, skin) }
        composeRule.waitForIdle()
    }
}
