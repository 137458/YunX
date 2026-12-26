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

import androidx.compose.runtime.staticCompositionLocalOf

enum class UiSkin(val persistedIndex: Int) {
    MIUIX(0),
    COUI(1);

    companion object {
        fun fromPersistedIndex(index: Int): UiSkin = when (index) {
            0 -> MIUIX
            1 -> COUI
            else -> MIUIX
        }
    }
}

val LocalUiSkin = staticCompositionLocalOf { UiSkin.MIUIX }
