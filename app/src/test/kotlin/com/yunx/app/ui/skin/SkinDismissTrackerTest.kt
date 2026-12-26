/*
 * 云析（YunX）Android 客户端
 * 版权所有 (C) 2026 CYQawa
 * 本文件依据 GNU Affero 通用公共许可证第三版或更新版本发布。
 * 本程序不提供任何担保，详情见项目根目录 LICENSE。
 */

package com.yunx.app.ui.skin

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkinDismissTrackerTest {
    @Test
    fun initialHiddenStateDoesNotDispatchDismissal() {
        val tracker = SkinDismissTracker(initiallyVisible = false)

        assertFalse(tracker.onVisibilityChanged(false))
    }

    @Test
    fun visibleThenHiddenDispatchesOnce() {
        val tracker = SkinDismissTracker(initiallyVisible = true)

        assertTrue(tracker.onVisibilityChanged(false))
        assertFalse(tracker.onVisibilityChanged(false))
    }

    @Test
    fun reopeningAllowsASecondDismissal() {
        val tracker = SkinDismissTracker(initiallyVisible = false)

        assertFalse(tracker.onVisibilityChanged(false))
        assertFalse(tracker.onVisibilityChanged(true))
        assertTrue(tracker.onVisibilityChanged(false))
        assertFalse(tracker.onVisibilityChanged(false))
        assertFalse(tracker.onVisibilityChanged(true))
        assertTrue(tracker.onVisibilityChanged(false))
        assertFalse(tracker.onVisibilityChanged(false))
    }
}
