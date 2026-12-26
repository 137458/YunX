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

package com.yunx.app.ui.skin

import org.junit.Assert.assertEquals
import org.junit.Test

class UiSkinTest {

    @Test
    fun persistedIndexesStayStableForBothSkins() {
        assertEquals(0, UiSkin.MIUIX.persistedIndex)
        assertEquals(1, UiSkin.COUI.persistedIndex)
        assertEquals(UiSkin.MIUIX, UiSkin.fromPersistedIndex(0))
        assertEquals(UiSkin.COUI, UiSkin.fromPersistedIndex(1))
    }

    @Test
    fun unknownPersistedIndexFallsBackToMiuix() {
        listOf(-1, 2, Int.MAX_VALUE).forEach { index ->
            assertEquals(UiSkin.MIUIX, UiSkin.fromPersistedIndex(index))
        }
    }
}
