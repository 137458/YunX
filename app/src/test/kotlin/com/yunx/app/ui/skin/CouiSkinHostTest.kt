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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CouiSkinHostTest {

    @Test
    fun controlAccentKeepsWhiteContentReadableForLightThemeSeed() {
        val lightThemeSeed = Color(0xFFFFC107)

        val controlAccent = resolveCouiControlAccent(lightThemeSeed)

        assertNotEquals(lightThemeSeed, controlAccent)
        assertWhiteTextContrast(controlAccent)
    }

    @Test
    fun controlAccentKeepsWhiteContentReadableForDarkThemeSeed() {
        val darkThemeSeed = Color(0xFFBB86FC)

        val controlAccent = resolveCouiControlAccent(darkThemeSeed)

        assertNotEquals(darkThemeSeed, controlAccent)
        assertWhiteTextContrast(controlAccent)
    }

    @Test
    fun controlAccentLeavesAlreadyReadableAccentUnchanged() {
        val accent = Color(0xFF1565C0)

        assertEquals(accent, resolveCouiControlAccent(accent))
        assertWhiteTextContrast(accent)
    }

    private fun assertWhiteTextContrast(background: Color) {
        assertTrue(
            "White text contrast was ${contrastRatio(background, Color.White)}",
            contrastRatio(background, Color.White) >= 4.5f,
        )
    }

    private fun contrastRatio(first: Color, second: Color): Float {
        val lighter = maxOf(first.luminance(), second.luminance())
        val darker = minOf(first.luminance(), second.luminance())
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}
