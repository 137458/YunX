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

import org.junit.Assert.assertEquals
import org.junit.Test

/** COUI 多项分组首尾位置计算规则（单项不补 2dp、多项首尾补 2dp）。 */
class CouiRowPositionTest {

    @Test
    fun singleOrEmptyCountReturnsSingle() {
        assertEquals(CouiRowPosition.Single, couiRowPositionOf(index = 0, count = 1))
        assertEquals(CouiRowPosition.Single, couiRowPositionOf(index = 0, count = 0))
        assertEquals(CouiRowPosition.Single, couiRowPositionOf(index = 2, count = 1))
    }

    @Test
    fun multiItemCountMapsFirstMiddleAndLast() {
        assertEquals(CouiRowPosition.First, couiRowPositionOf(index = 0, count = 2))
        assertEquals(CouiRowPosition.Last, couiRowPositionOf(index = 1, count = 2))

        assertEquals(CouiRowPosition.First, couiRowPositionOf(index = 0, count = 4))
        assertEquals(CouiRowPosition.Middle, couiRowPositionOf(index = 1, count = 4))
        assertEquals(CouiRowPosition.Middle, couiRowPositionOf(index = 2, count = 4))
        assertEquals(CouiRowPosition.Last, couiRowPositionOf(index = 3, count = 4))
    }

    @Test
    fun outOfBoundsIndexClampsToEdges() {
        assertEquals(CouiRowPosition.First, couiRowPositionOf(index = -1, count = 3))
        assertEquals(CouiRowPosition.Last, couiRowPositionOf(index = 5, count = 3))
    }
}
