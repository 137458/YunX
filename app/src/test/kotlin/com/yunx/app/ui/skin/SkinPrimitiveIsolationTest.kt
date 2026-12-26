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

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 组件库原语的源码隔离守护。
 *
 * 纯皮肤实现按文件角色自动发现；双库兼容只允许出现在明确登记的桥接文件中。
 */
class SkinPrimitiveIsolationTest {

    @Test
    fun couiImportsStayWithinTheExplicitSkinBoundary() {
        val actualImportFiles = sourceFilesUnder("ui")
            .filter { hasImport(it.file, COUI_IMPORT) }
        val unexpectedFiles = actualImportFiles
            .filterNot { source ->
                source.relativePath in BRIDGE_FILES ||
                    source.relativePath in COUI_PAGE_ADAPTER_FILES ||
                    isCouiImplementation(source)
            }
            .map { it.relativePath }.sorted()

        assertEquals("COUI 依赖只能出现在已登记的皮肤实现或桥接文件", emptyList<String>(), unexpectedFiles)
    }

    @Test
    fun couiAdaptersDoNotUseMiuixOrMaterialControls() {
        val implementations = sourceFilesUnder("ui").filter(::isCouiImplementation)
        val implementationPaths = implementations.map { it.relativePath }.toSet()
        assertTrue("COUI 主框架和设置适配器必须纳入隔离检查", implementationPaths.containsAll(
            setOf(
                "ui/skin/CouiMainChrome.kt",
                "ui/skin/CouiSettingsHomeScreen.kt",
                "ui/skin/CouiSkinPages.kt",
                "ui/components/CouiSettingsSection.kt",
            ),
        ))

        val violations = implementations.flatMap { source ->
            libraryReferences(source.file)
                .filter { reference ->
                    (reference.startsWith("$MIUIX_IMPORT.") || reference.startsWith("$MATERIAL_IMPORT.")) &&
                        NON_VISUAL_COMPATIBILITY_REFERENCES.none { allowed ->
                            reference == allowed || reference.startsWith("$allowed.")
                        }
                }
                .map { "${source.relativePath}: $it" }
        }.sorted()
        assertEquals(
            "COUI 实现不得使用 Miuix 或 Material 视觉控件",
            emptyList<String>(),
            violations,
        )
    }

    @Test
    fun miuixImplementationsDoNotImportCoui() {
        val candidates = buildList {
            addAll(sourceFilesUnder("ui/miuix"))
            addAll(sourceFilesUnder("ui/theme").filterNot { it.relativePath in BRIDGE_FILES })
            addAll(sourceFilesUnder("ui/components").filter { it.file.name.startsWith("Miuix") })
            addAll(sourceFilesUnder("ui/screens").filter { it.file.name.startsWith("Miuix") })
            addAll(sourceFilesUnder("ui/skin").filter { it.file.name.startsWith("Miuix") })
        }

        assertTrue("Miuix 主框架和页面适配器必须纳入隔离检查", candidates.any {
            it.relativePath == "ui/skin/MiuixMainTabIconAdapter.kt"
        })
        assertNoForbiddenImport(
            files = candidates,
            forbiddenImport = COUI_IMPORT,
            implementationName = "MIUIX",
        )
    }

    @Test
    fun couiRefreshAdapterUsesOnlyNonVisualMaterialRefreshApis() {
        val refresh = sourceFilesUnder("ui/skin")
            .single { it.relativePath == "ui/skin/SkinRefresh.kt" }
        val violations = libraryReferences(refresh.file)
            .filter { reference ->
                reference.startsWith("$MATERIAL_IMPORT.") &&
                    NON_VISUAL_COMPATIBILITY_REFERENCES.none { allowed ->
                        reference == allowed || reference.startsWith("$allowed.")
                    }
            }
            .sorted()

        assertEquals(
            "COUI 刷新适配只能借用 Material3 的非视觉手势接口",
            emptyList<String>(),
            violations,
        )
    }

    @Test
    fun skinMotionFacadeKeepsMiuixEffectsOnTheMiuixBranch() {
        val motion = sourceFilesUnder("ui/skin")
            .single { it.relativePath == "ui/skin/SkinMotion.kt" }
        val text = motion.file.readText()

        assertTrue("滚动动效门面必须读取当前皮肤", text.contains("LocalUiSkin.current"))
        assertTrue("滚动动效门面必须显式保留 Miuix 分支", text.contains("UiSkin.MIUIX"))
        assertTrue("Miuix 分支必须调用原生越界回弹", text.contains("miuixOverScrollVertical"))
        assertTrue("Miuix 分支必须调用原生滚动触感", text.contains("miuixScrollEndHaptic"))
        assertTrue("COUI 分支必须保持滚动容器自身的 Modifier", text.contains("else {\n        this"))
        assertFalse("滚动动效门面不得把 COUI 原生控件混入 Miuix 分支", text.contains("com.itos.coui"))
    }

    @Test
    fun sharedVisualBridgesDeclareTheirSkinDispatchAndBothNativeBackends() {
        val sources = sourceFilesUnder("ui").associateBy { it.relativePath }
        DUAL_SKIN_DISPATCH_FILES.forEach { path ->
            val source = checkNotNull(sources[path]) { "缺少已登记的双皮肤分派文件：$path" }
            val text = source.file.readText()
            assertTrue("$path 必须读取当前皮肤", text.contains("LocalUiSkin.current"))
            assertTrue("$path 必须显式登记 COUI 分派", text.contains("UiSkin.COUI"))
            assertTrue("$path 必须保留 COUI 原生后端", hasImport(source.file, COUI_IMPORT))
            assertTrue("$path 必须保留 Miuix 原生后端", hasImport(source.file, MIUIX_IMPORT))
        }
    }

    @Test
    fun couiSymbolTranslationOnlyBorrowsTheMiuixSymbolValueType() {
        val mapping = sourceFilesUnder("ui/components")
            .single { it.relativePath == "ui/components/SkinSymbols.kt" }
        val miuixReferences = libraryReferences(mapping.file)
            .filter { it.startsWith("$MIUIX_IMPORT.") }
            .toSet()

        assertEquals(
            "COUI 图标映射只能读取符号值对象，不能渲染 Miuix 图标",
            setOf("top.yukonga.miuix.kmp.symbol.VariableSymbol"),
            miuixReferences,
        )
    }

    private val DUAL_SKIN_DISPATCH_FILES = setOf(
        "ui/components/SymbolIcons.kt",
        "ui/items/CustomFabMenu.kt",
        "ui/items/MultiSelectBar.kt",
        "ui/login/LoginLoadingIndicator.kt",
    )

    /**
     * 桥接文件可以同时接触两套主题和兼容类型；纯皮肤实现不因新增文件而绕过检查。
     */
    private val BRIDGE_FILES = setOf(
        "ui/skin/UiSkin.kt",
        "ui/skin/CouiSkinHost.kt",
        "ui/theme/Theme.kt",
        "ui/skin/SkinActions.kt",
        "ui/skin/SkinBasicControls.kt",
        "ui/skin/SkinChromeScroll.kt",
        "ui/skin/SkinDialogs.kt",
        "ui/skin/SkinLoading.kt",
        "ui/skin/SkinMainChrome.kt",
        "ui/skin/SkinPreferences.kt",
        "ui/skin/SkinPrimitives.kt",
        "ui/skin/SkinRefresh.kt",
        "ui/skin/SkinScaffold.kt",
        "ui/skin/SkinSnackbar.kt",
        "ui/components/SkinSymbols.kt",
        "ui/skin/SkinTabs.kt",
        "ui/skin/SkinTheme.kt",
        "ui/skin/SkinTopAppBar.kt",
    ) + DUAL_SKIN_DISPATCH_FILES

    private val COUI_PAGE_ADAPTER_FILES = setOf(
        "ui/screens/AboutScreen.kt",
        "ui/screens/LinkOpenScreen.kt",
        "ui/screens/MultiAccountDownloadScreen.kt",
        "ui/screens/SettingsScreen.kt",
        "ui/screens/SupportScreen.kt",
        "ui/screens/ThemeScreen.kt",
    )

    private val COUI_IMPORT = "com.itos.coui"
    private val MIUIX_IMPORT = "top.yukonga.miuix"
    private val MATERIAL_IMPORT = "androidx.compose.material3"

    private val NON_VISUAL_COMPATIBILITY_REFERENCES = setOf(
        "top.yukonga.miuix.kmp.basic.ButtonColors",
        "top.yukonga.miuix.kmp.basic.ButtonDefaults",
        "top.yukonga.miuix.kmp.basic.TextButtonColors",
        "top.yukonga.miuix.kmp.basic.ScrollBehavior",
        "top.yukonga.miuix.kmp.basic.MiuixScrollBehavior",
        "top.yukonga.miuix.kmp.theme.ThemePaletteStyle",
        "androidx.compose.material3.ColorScheme",
        "androidx.compose.material3.MaterialTheme",
        "androidx.compose.material3.ExperimentalMaterial3Api",
        "androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
        // COUI 刷新适配只借用 Material3 的手势 modifier 与状态，不得放行刷新指示器等视觉组件。
        "androidx.compose.material3.pulltorefresh.pullToRefresh",
        "androidx.compose.material3.pulltorefresh.rememberPullToRefreshState",
    )

    private fun isCouiImplementation(source: SourceFile): Boolean =
        source.relativePath !in BRIDGE_FILES && (
            source.relativePath.startsWith("ui/coui/") ||
                source.relativePath in COUI_PAGE_ADAPTER_FILES ||
                source.relativePath == "ui/skin/SkinInput.kt" ||
                (source.file.name.startsWith("Coui") && (
                    source.relativePath.startsWith("ui/skin/") ||
                        source.relativePath.startsWith("ui/components/")
                    ))
            )

    private fun libraryReferences(file: File): Set<String> =
        Regex("\\b(?:top\\.yukonga\\.miuix|androidx\\.compose\\.material3)(?:\\.[A-Za-z_][A-Za-z0-9_]*)+")
            .findAll(file.readText())
            .map { it.value }
            .toSet()

    private fun hasImport(file: File, packageName: String): Boolean =
        file.readLines().any { line ->
            line.trimStart().startsWith("import $packageName.") || line.trim() == "import $packageName"
        }

    private fun assertNoForbiddenImport(
        files: List<SourceFile>,
        forbiddenImport: String,
        implementationName: String,
    ) {
        files.forEach { source ->
            assertFalse(
                "${source.relativePath} 是 $implementationName 实现，不得出现 $forbiddenImport",
                hasImport(source.file, forbiddenImport) ||
                    source.file.readText().contains("$forbiddenImport."),
            )
        }
    }

    private fun sourceFilesUnder(relativeDirectory: String): List<SourceFile> {
        val directory = locateSourceRoot().resolve(relativeDirectory)
        if (!directory.isDirectory) return emptyList()

        return directory.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .map { file ->
                SourceFile(
                    file = file,
                    relativePath = file.relativeTo(locateSourceRoot()).invariantSeparatorsPath,
                )
            }
            .toList()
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

    private data class SourceFile(
        val file: File,
        val relativePath: String,
    )
}
