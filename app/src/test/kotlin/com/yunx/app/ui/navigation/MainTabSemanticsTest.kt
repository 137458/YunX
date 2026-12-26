/*
 * YunX (云析) - A network drive share-link parser and high-speed downloader for Android.
 * Copyright (C) 2026 CYQawa
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.yunx.app.ui.navigation

import com.yunx.app.R
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.Profile
import top.yukonga.miuix.kmp.icon.symbol.Settings
import com.yunx.app.ui.skin.MiuixMainTabIconAdapter

class MainTabSemanticsTest {

    @Test
    fun mainTabsKeepTheirStableOrderLabelsAndIconKeys() {
        assertEquals(
            listOf(MainTab.Resolve, MainTab.Drive, MainTab.Download, MainTab.Settings),
            MainTab.entries,
        )
        assertEquals(
            listOf(R.string.tab_resolve, R.string.tab_account, R.string.tab_download, R.string.tab_settings),
            MainTab.entries.map(MainTab::titleRes),
        )
        assertEquals(
            listOf(MainTabIcon.Link, MainTabIcon.Profile, MainTabIcon.Download, MainTabIcon.Settings),
            MainTab.entries.map(MainTab::icon),
        )
    }

    @Test
    fun navigationModelDoesNotImportEitherSkinLibrary() {
        val source = locateSourceRoot().resolve("ui/navigation/MainTab.kt")
        val forbiddenImports = source.readLines()
            .map(String::trim)
            .filter { it.startsWith("import com.itos.coui.") || it.startsWith("import top.yukonga.miuix.") }

        assertEquals("导航语义模型不得导入皮肤组件库", emptyList<String>(), forbiddenImports)
    }

    @Test
    fun miuixAdapterPreservesTheTabIconMeanings() {
        assertEquals(
            listOf(
                MiuixIcons.Symbol.Link,
                MiuixIcons.Symbol.Profile,
                MiuixIcons.Symbol.Download,
                MiuixIcons.Symbol.Settings,
            ),
            MainTab.entries.map { MiuixMainTabIconAdapter.symbolFor(it.icon) },
        )
    }

    private fun locateSourceRoot(): File {
        var directory = File(System.getProperty("user.dir") ?: ".").absoluteFile
        while (true) {
            val sourceRoot = directory.resolve("app/src/main/kotlin/com/yunx/app")
            if (sourceRoot.isDirectory) return sourceRoot
            val parent = directory.parentFile ?: break
            directory = parent
        }
        error("无法定位 YunX 源码根目录")
    }
}
