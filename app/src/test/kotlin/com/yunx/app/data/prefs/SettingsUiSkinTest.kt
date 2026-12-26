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

package com.yunx.app.data.prefs

import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsUiSkinTest {

    @Test
    fun uiSkinDefaultsToMiuix() {
        assertEquals(0, SettingsRepository(InMemorySharedPreferences()).uiSkinIndex)
    }

    @Test
    fun uiSkinSelectionPersistsAcrossRepositoryInstances() {
        val prefs = InMemorySharedPreferences()

        SettingsRepository(prefs).uiSkinIndex = 1

        assertEquals(1, SettingsRepository(prefs).uiSkinIndex)
    }

    @Test
    fun invalidUiSkinSelectionsFallBackToMiuix() {
        val repo = SettingsRepository(InMemorySharedPreferences())

        repo.uiSkinIndex = -1
        assertEquals(0, repo.uiSkinIndex)

        repo.uiSkinIndex = 2
        assertEquals(0, repo.uiSkinIndex)
    }

    @Test
    fun uiSkinWriteAdvancesChangeVersion() {
        val repo = SettingsRepository(InMemorySharedPreferences())
        val before = SettingsRepository.changeVersion

        repo.uiSkinIndex = 1

        assertEquals(before + 1, SettingsRepository.changeVersion)
    }
}
