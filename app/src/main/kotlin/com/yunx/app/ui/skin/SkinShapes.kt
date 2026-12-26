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

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import com.yunx.app.ui.theme.rememberSquircleShape

/** 保留 Miuix 的连续曲率，同时让 COUI 使用标准圆角。 */
@Composable
fun rememberSkinShape(cornerRadius: Dp): Shape =
    if (LocalUiSkin.current == UiSkin.COUI) {
        remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    } else {
        rememberSquircleShape(cornerRadius)
    }
