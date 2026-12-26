/*
 * 云析（YunX）Android 客户端
 * 版权所有 (C) 2026 CYQawa
 * 本文件依据 GNU Affero 通用公共许可证第三版或更新版本发布。
 */

package com.yunx.app.ui.skin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SkinLoadingBehaviorTest {

    @Test
    fun nanProgressIsNormalizedBeforeProgressSemantics() {
        assertEquals(0f, normalizeSkinProgress(Float.NaN))
    }

    @Test
    fun nullProgressRemainsIndeterminate() {
        assertNull(normalizeSkinProgress(null))
    }

    @Test
    fun finiteAndInfiniteProgressValuesAreClamped() {
        assertEquals(0.25f, normalizeSkinProgress(0.25f))
        assertEquals(0f, normalizeSkinProgress(Float.NEGATIVE_INFINITY))
        assertEquals(1f, normalizeSkinProgress(Float.POSITIVE_INFINITY))
    }
}
