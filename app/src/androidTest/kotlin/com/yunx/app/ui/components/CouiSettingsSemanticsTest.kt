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

package com.yunx.app.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yunx.app.ui.theme.ComposeEmptyActivityTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** 验证 COUI 设置开关通过整行暴露 Switch 语义，并在异步加载期间禁用交互。 */
@RunWith(AndroidJUnit4::class)
class CouiSettingsSemanticsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun switchRowTogglesThroughItsAccessibleRow() {
        var checked by mutableStateOf(false)
        val changes = mutableListOf<Boolean>()
        composeRule.setContent {
            ComposeEmptyActivityTheme {
                CouiSettingsSwitchRow(
                    title = "自动识别",
                    checked = checked,
                    onCheckedChange = {
                        changes += it
                        checked = it
                    }
                )
            }
        }

        val switch = composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch) and hasText("自动识别")
        )
        switch.assertIsOff().performClick()
        composeRule.runOnIdle {
            assertEquals(true, checked)
            assertEquals(listOf(true), changes)
        }
        switch.assertIsOn()
    }

    @Test
    fun loadingSwitchRowDoesNotDispatchChanges() {
        var checked by mutableStateOf(false)
        val changes = mutableListOf<Boolean>()
        composeRule.setContent {
            ComposeEmptyActivityTheme {
                CouiSettingsSwitchRow(
                    title = "自动识别",
                    checked = checked,
                    loading = true,
                    onCheckedChange = {
                        changes += it
                        checked = it
                    }
                )
            }
        }

        val switch = composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch) and hasText("自动识别")
        )
        switch.assertIsNotEnabled().performTouchInput { click() }
        composeRule.runOnIdle {
            assertEquals(false, checked)
            assertEquals(emptyList<Boolean>(), changes)
        }
    }
}
