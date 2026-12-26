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

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.compose.ui.unit.dp
import com.yunx.app.ui.theme.ComposeEmptyActivityTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 验证仅长按卡片不注册空点击动作，避免读屏把它识别成可点击控件。 */
@RunWith(AndroidJUnit4::class)
class CouiCardSemanticsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun longPressOnlyCardExposesLongClickWithoutClick() {
        composeRule.setContent {
            ComposeEmptyActivityTheme {
                CompositionLocalProvider(LocalUiSkin provides UiSkin.COUI) {
                    Card(
                        modifier = Modifier
                            .testTag("long-press-card")
                            .padding(8.dp),
                        onLongPress = {},
                    ) {
                        Text("长按卡片")
                    }
                }
            }
        }

        val node = composeRule.onNode(hasTestTag("long-press-card")).fetchSemanticsNode()
        assertFalse(node.config.contains(SemanticsActions.OnClick))
        assertTrue(node.config.contains(SemanticsActions.OnLongClick))
    }
}
