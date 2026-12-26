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

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsHomeSkinContractTest {

    @Test
    fun settingsHomeDispatchesThroughSkinPagesAndFallsBackToMiuix() {
        val main = source("ui/MainScreen.kt")
        val settings = source("ui/screens/SettingsScreen.kt")

        assertTrue("MainScreen must read the root skin page seam", main.contains("LocalSkinPages.current?.settingsHome(settingsActions)"))
        assertTrue("MIUIX settings remains the null-seam fallback", main.contains("?: SettingsScreen("))
        assertTrue("SettingsScreen must delegate to the MIUIX adapter", settings.contains("MiuixSettingsHomeScreen("))
    }

    @Test
    fun settingsAdaptersKeepTheirLibraryDependenciesIsolated() {
        val coui = source("ui/skin/CouiSettingsHomeScreen.kt")
        val miuix = source("ui/skin/MiuixSettingsHomeScreen.kt")

        assertTrue(coui.contains("import com.itos.coui."))
        assertFalse(coui.contains("import top.yukonga.miuix."))
        assertTrue(miuix.contains("import top.yukonga.miuix."))
        assertFalse(miuix.contains("import com.itos.coui."))
        assertFalse(coui.contains("ScrollBehavior"))
        assertFalse(coui.contains("nestedScrollConnection"))
    }

    @Test
    fun miuixHomeRetainsSettingsAddedDuringCouiMigration() {
        val miuix = source("ui/skin/MiuixSettingsHomeScreen.kt")

        assertTrue(miuix.contains("settings_baidu_download"))
        assertTrue(miuix.contains("settings_batch_folder"))
        assertTrue(miuix.contains("settings_media_naming"))
        assertTrue(miuix.contains("showBaiduModeDialog"))
        assertTrue(miuix.contains("batchDownloadFolderEnabled"))
        assertTrue(miuix.contains("mediaNamingDetailed"))
    }

    private fun source(relativePath: String): String {
        val root = locateSourceRoot()
        val file = root.resolve(relativePath)
        assertTrue("Expected source file: $relativePath", file.isFile)
        return file.readText()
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
