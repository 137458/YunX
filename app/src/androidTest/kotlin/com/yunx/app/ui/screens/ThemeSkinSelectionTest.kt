/*
 * YunX (云析) - A network drive share-link parser and high-speed downloader for Android.
 * Copyright (C) 2026 CYQawa
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.yunx.app.ui.screens

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yunx.app.R
import com.yunx.app.data.prefs.SettingsRepository
import com.yunx.app.ui.skin.UiSkin
import com.yunx.app.ui.theme.AppThemeManager
import com.yunx.app.ui.theme.ComposeEmptyActivityTheme
import com.yunx.app.util.AppStrings
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThemeSkinSelectionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun skinSelectionIsVisibleAndPersistsBothChoicesImmediately() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val settings = SettingsRepository(context)
        val previousSkin = UiSkin.fromPersistedIndex(settings.uiSkinIndex)
        try {
            AppThemeManager.setUiSkin(context, UiSkin.MIUIX)
            composeRule.setContent {
                ComposeEmptyActivityTheme {
                    ThemeScreen(onBack = {})
                }
            }

            composeRule.onNodeWithText(AppStrings.get(R.string.theme_ui_skin_section))
                .performScrollTo()
                .assertIsDisplayed()
            composeRule.onNodeWithText("Miuix").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("COUI").performScrollTo().assertIsDisplayed()

            composeRule.onNodeWithText("COUI").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.runOnIdle {
                assertEquals(UiSkin.COUI, AppThemeManager.uiSkin)
            }
            assertEquals(UiSkin.COUI.persistedIndex, settings.uiSkinIndex)

            composeRule.onNodeWithText("Miuix").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.runOnIdle {
                assertEquals(UiSkin.MIUIX, AppThemeManager.uiSkin)
            }
            assertEquals(UiSkin.MIUIX.persistedIndex, settings.uiSkinIndex)
        } finally {
            AppThemeManager.setUiSkin(context, previousSkin)
        }
    }
}
