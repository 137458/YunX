/*
 * 云析（YunX）Android 客户端
 * 版权所有 (C) 2026 CYQawa
 * 本文件依据 GNU Affero 通用公共许可证第三版或更新版本发布。
 */

package com.yunx.app.ui.skin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SkinTabsBehaviorTest {

    @Test
    fun selectedTabScrollRequestClampsRestoredSelection() {
        assertEquals(0, selectedTabScrollIndex(selectedIndex = -1, itemCount = 4))
        assertEquals(3, selectedTabScrollIndex(selectedIndex = 8, itemCount = 4))
    }

    @Test
    fun emptyTabListDoesNotIssueAScrollRequest() {
        assertNull(selectedTabScrollIndex(selectedIndex = 0, itemCount = 0))
    }
}
