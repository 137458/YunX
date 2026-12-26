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

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeScreenSegmentedControlTest {

    @Test
    fun filledSegmentedControlSupportsAppMinimumApi() {
        assertEquals(false, isCouiSegmentedControlSupported(30))
        assertEquals(true, isCouiSegmentedControlSupported(31))
        assertEquals(true, isCouiSegmentedControlSupported(33))
        assertEquals(true, isCouiSegmentedControlSupported(34))
        assertEquals(true, isCouiSegmentedControlSupported(35))
    }
}
