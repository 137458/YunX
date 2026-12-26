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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import top.yukonga.miuix.kmp.basic.DropdownImpl as MiuixDropdownImpl
import top.yukonga.miuix.kmp.basic.ListPopupColumn as MiuixListPopupColumn
import top.yukonga.miuix.kmp.window.WindowListPopup as MiuixWindowListPopup

/**
 * 统一窗口菜单入口；COUI 分支使用可聚焦的 Foundation Popup。
 *
 * COUI alpha2 虽提供原生 Menu，但它要求结构化的 [com.itos.coui.menu.CouiMenuItem] 列表
 * 与可选的锚点。当前 facade 必须兼容任意内容槽（调用方在其中组合 ListPopupColumn /
 * DropdownImpl），无法安全地把任意 Composable 反射或转换成菜单项，因此保留 Foundation
 * 容器，不臆造一个不完整的原生 Menu 接入。
 */
@Composable
fun WindowListPopup(
    show: Boolean,
    onDismissRequest: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        if (!show) return
        Popup(
            onDismissRequest = { onDismissRequest?.invoke() },
            properties = PopupProperties(focusable = true),
        ) {
            Surface(
                modifier = Modifier.padding(8.dp),
                shape = SkinMenuShapes.popupShape,
                color = SkinTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = 8.dp,
                content = content,
            )
        }
    } else {
        MiuixWindowListPopup(
            show = show,
            onDismissRequest = onDismissRequest,
            content = content,
        )
    }
}
/** 菜单列的双皮肤入口。 */
@Composable
fun ListPopupColumn(content: @Composable () -> Unit) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        Column(
            modifier = Modifier
                .widthIn(min = 200.dp, max = 288.dp)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            content = { content() },
        )
    } else {
        MiuixListPopupColumn(content = content)
    }
}

/** 保持账号操作菜单现有调用签名的选项行。 */
@Composable
fun DropdownImpl(
    text: String,
    optionSize: Int,
    isSelected: Boolean,
    index: Int,
    enabled: Boolean = true,
    dialogMode: Boolean = false,
    onSelectedIndexChange: (Int) -> Unit,
) {
    if (LocalUiSkin.current == UiSkin.COUI) {
        val background = if (isSelected) {
            SkinTheme.colorScheme.secondaryContainer
        } else {
            androidx.compose.ui.graphics.Color.Transparent
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectable(
                    selected = isSelected,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = { onSelectedIndexChange(index) },
                )
                .background(background)
                .padding(horizontal = 16.dp, vertical = if (dialogMode) 12.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            Text(
                text = text,
                color = if (enabled) SkinTheme.colorScheme.onSurface else SkinTheme.colorScheme.disabledOnSurface,
                maxLines = 1,
            )
        }
    } else {
        MiuixDropdownImpl(
            text = text,
            optionSize = optionSize,
            isSelected = isSelected,
            index = index,
            enabled = enabled,
            dialogMode = dialogMode,
            onSelectedIndexChange = onSelectedIndexChange,
        )
    }
}

private object SkinMenuShapes {
    val popupShape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
}
