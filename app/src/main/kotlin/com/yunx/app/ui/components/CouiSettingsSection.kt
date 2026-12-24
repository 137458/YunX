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

package com.yunx.app.ui.components

import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button
import com.itos.coui.button.CouiButtonColors
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.checkbox.Checkbox
import com.itos.coui.chip.Chip
import com.itos.coui.chip.CouiChipColors
import com.itos.coui.chip.CouiChipDefaults
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.dialog.CouiDialogPlacement
import com.itos.coui.dialog.CouiSingleChoiceItem
import com.itos.coui.dialog.Dialog
import com.itos.coui.dialog.InputDialog
import com.itos.coui.dialog.LoadingDialog
import com.itos.coui.dialog.SingleChoiceDialog
import com.itos.coui.effect.couiButtonFeedback
import com.itos.coui.icon.Icon
import com.itos.coui.icons.CouiIcons
import com.itos.coui.input.CouiHapticFeedback
import com.itos.coui.input.performCouiHapticFeedback
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Footer
import com.itos.coui.layout.Group
import com.itos.coui.layout.Item
import com.itos.coui.layout.Scaffold
import com.itos.coui.layout.rememberCouiImeInsets
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu
import com.itos.coui.menu.couiMenuAnchor
import com.itos.coui.menu.rememberCouiMenuAnchor
import com.itos.coui.menu.rememberCouiWindowBackdrop
import com.itos.coui.radiobutton.RadioButton
import com.itos.coui.scroll.couiVerticalScroll
import com.itos.coui.sheet.BottomSheet
import com.itos.coui.sheet.CouiSheetButton
import com.itos.coui.slider.Slider
import com.itos.coui.switch.Switch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text
import com.itos.coui.textfield.CouiTextFieldDefaults
import com.itos.coui.textfield.UnderlinedTextField
import com.itos.coui.theme.CouiTheme
import com.itos.coui.theme.LocalCouiTextStyle
import com.itos.coui.topappbar.CouiTopAppBarDefaults
import com.itos.coui.topappbar.LargeTopAppBar
import com.itos.coui.topappbar.TopAppBar
import com.itos.coui.topappbar.TopAppBarButton
import com.yunx.app.R
import com.yunx.app.ui.theme.isWideWindow
import com.yunx.app.util.AppStrings
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Hide
import top.yukonga.miuix.kmp.icon.symbol.Show
import top.yukonga.miuix.kmp.symbol.Symbol
import top.yukonga.miuix.kmp.symbol.SymbolWeights

private val GroupEdgeExtraPadding = 2.dp

/** 密码掩码 OutputTransformation（零弃用 API，替代已弃用的 `PasswordVisualTransformation`）。 */
private val BulletPasswordOutputTransformation = OutputTransformation {
    for (i in 0 until length) {
        replace(i, i + 1, "\u2022")
    }
}

/**
 * COUI 多项分组内条目的位置：
 * 遵循 COUI-Kit 官方规范 —— 非单项 `Group`（可见项 > 1）的首项顶部、尾项底部各补 2.dp，
 * 且必须并入 `Item.contentPadding` 与 `defaultMinSize`，严禁在外层加 `Spacer` 留按压白缝。
 */
enum class CouiRowPosition {
    Single,
    First,
    Middle,
    Last,
}

/** 按下标与总项数计算 COUI 分组行位置。 */
fun couiRowPositionOf(index: Int, count: Int): CouiRowPosition = when {
    count <= 1 -> CouiRowPosition.Single
    index <= 0 -> CouiRowPosition.First
    index >= count - 1 -> CouiRowPosition.Last
    else -> CouiRowPosition.Middle
}

private fun couiRowContentPadding(position: CouiRowPosition): PaddingValues {
    val baseV = CouiPageDefaults.contentPadding
    val top = if (position == CouiRowPosition.First) baseV + GroupEdgeExtraPadding else baseV
    val bottom = if (position == CouiRowPosition.Last) baseV + GroupEdgeExtraPadding else baseV
    return PaddingValues(
        start = CouiPageDefaults.rowPadding,
        end = CouiPageDefaults.rowPadding,
        top = top,
        bottom = bottom,
    )
}

private fun couiRowMinHeight(position: CouiRowPosition): Dp = when (position) {
    CouiRowPosition.First, CouiRowPosition.Last -> CouiPageDefaults.rowMinHeight + GroupEdgeExtraPadding
    CouiRowPosition.Single, CouiRowPosition.Middle -> CouiPageDefaults.rowMinHeight
}

/**
 * 大屏（复用 `WindowLayout.isWideWindow` 唯一宽度判据，≥ 600dp）返回 `CouiDialogPlacement.Center`，
 * 否则贴底。遵循 COUI-Kit 17.0.3-alpha2 官方建议：由宿主按实际窗口宽度判断，分屏缩放自动响应。
 */
@Composable
fun rememberCouiDialogPlacement(): CouiDialogPlacement {
    val widthDp = LocalWindowInfo.current.containerDpSize.width.value.toInt()
    return if (isWideWindow(widthDp)) CouiDialogPlacement.Center else CouiDialogPlacement.Bottom
}

/**
 * COUI-Kit 设置域统一返回按钮：
 * - Android 14 (API 34+) 使用原生 `TopAppBarButton`（浮动模糊材质、跟手光与轮廓光）；
 * - Android 12–13 (API 31–33) 降级为等尺寸圆形热区 + `couiButtonFeedback`，零崩溃。
 */
@Composable
fun CouiTopBarBackButton(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = AppStrings.get(R.string.csa_back),
) {
    val haptics = rememberHaptics()
    val handleClick = {
        haptics.tick()
        onBack()
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        TopAppBarButton(
            modifier = modifier,
            onClick = handleClick,
        ) {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = CouiIcons.Filled.Back,
                contentDescription = contentDescription,
            )
        }
    } else {
        val source = remember { MutableInteractionSource() }
        Box(
            modifier = modifier
                .size(44.dp)
                .clip(CircleShape)
                .couiButtonFeedback(CouiTheme.isDark, source, enabled = true)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    role = Role.Button,
                    onClick = handleClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = CouiIcons.Filled.Back,
                contentDescription = contentDescription,
                tint = CouiTheme.contentColor,
            )
        }
    }
}

/**
 * COUI-Kit 原生设置二级页脚手架：
 * - 基于 `com.itos.coui.layout.Scaffold`，自动录制正文作为顶栏渐进模糊源；
 * - [largeTitle] 为 true 时采用 `LargeTopAppBar` + `exitUntilCollapsedScrollBehavior`（ColorOS 17 弧线折叠大标题），
 *   为 false 时采用紧凑 `TopAppBar`；
 * - 正文自动接入 `couiVerticalScroll` 边缘阻尼回弹，并严格遵循 COUI Skill 顺序：
 *   `.padding(contentPadding)` 放在滚动之后，确保内容可滑入顶栏模糊带下方；
 * - 含输入框的页面可开启 [imeAware]，外层自动应用 `rememberCouiImeInsets()` 防止键盘空白带。
 */
@Composable
fun CouiSettingsScaffold(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    largeTitle: Boolean = true,
    imeAware: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    bottomContentSpacing: Dp = 24.dp,
    overlays: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val colors = CouiPageDefaults.themeColors()
    val scrollBehavior = if (largeTitle) {
        CouiTopAppBarDefaults.exitUntilCollapsedScrollBehavior(scrollState)
    } else {
        null
    }
    val rootModifier = modifier
        .fillMaxSize()
        .then(
            if (imeAware) {
                Modifier
                    .background(colors.background)
                    .windowInsetsPadding(rememberCouiImeInsets())
            } else {
                Modifier
            }
        )
        .then(
            if (scrollBehavior != null) {
                Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
            } else {
                Modifier
            }
        )

    Scaffold(
        modifier = rootModifier,
        containerColor = colors.background,
        topBar = {
            if (largeTitle) {
                LargeTopAppBar(
                    title = { BasicText(text = title, style = LocalCouiTextStyle.current) },
                    navigationIcon = { CouiTopBarBackButton(onBack = onBack) },
                    actions = actions,
                    scrollBehavior = scrollBehavior,
                )
            } else {
                TopAppBar(
                    title = { BasicText(text = title, style = LocalCouiTextStyle.current) },
                    navigationIcon = { CouiTopBarBackButton(onBack = onBack) },
                    actions = actions,
                )
            }
        },
    ) { padding ->
        val contentPadding = if (scrollBehavior != null) {
            remember(scrollBehavior.state, padding, density) {
                scrollBehavior.state.contentPadding(padding, density)
            }
        } else {
            padding
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .couiVerticalScroll(scrollState)
                .padding(contentPadding)
                .consumeWindowInsets(padding),
        ) {
            content()
            Spacer(modifier = Modifier.height(bottomContentSpacing))
        }
    }
    overlays()
}

/**
 * COUI-Kit 17.0.3-alpha2 自适应 BottomSheet 封装。
 *
 * 严格遵循官方红线：调用处保持常驻组合，仅通过 [visible] 控制显隐（切勿外包 `if (visible.value)`）；
 * 在已安装 `ProvideCouiMenuBackdrop` 的宿主下，API 33+ 自动启用模糊材质与轮廓光。
 */
@Composable
fun CouiAdaptiveBottomSheet(
    visible: MutableState<Boolean>,
    title: String,
    modifier: Modifier = Modifier,
    leadingButton: CouiSheetButton? = null,
    trailingButton: CouiSheetButton? = null,
    scrollableContent: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val placement = rememberCouiDialogPlacement()
    BottomSheet(
        visible = visible,
        modifier = modifier,
        placement = placement,
        leadingButton = leadingButton,
        titleContent = {
            Text(text = title, kind = CouiTextKind.SheetTitle)
        },
        trailingButton = trailingButton,
        scrollableContent = scrollableContent,
        onDismissRequest = onDismissRequest,
        content = content,
    )
}

/**
 * COUI-Kit 自适应弹窗封装（支持纯文本说明或自定义 [content] 槽位）：
 * - 自动按窗口宽度切换大屏居中 / 小屏贴底；
 * - API 33+ 且有窗口背景源时显式开启模糊材质，低版本自动退回不透明表面；
 * - 调用处保持常驻组合，仅通过 [visible] 控制显隐以保留退场动画。
 */
@Composable
fun CouiAdaptiveDialog(
    visible: Boolean,
    title: String,
    confirmAction: CouiDialogAction,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    message: String? = null,
    dismissAction: CouiDialogAction? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val backdrop = rememberCouiWindowBackdrop()
    val dark = CouiTheme.isDark
    val material = if (CouiDialogDefaults.isMaterialSupported() && backdrop != null) {
        CouiDialogDefaults.material(dark)
    } else {
        null
    }
    if (content != null) {
        Dialog(
            visible = visible,
            onDismissRequest = onDismissRequest,
            title = title,
            message = message,
            placement = rememberCouiDialogPlacement(),
            confirmAction = confirmAction,
            dismissAction = dismissAction,
            dark = dark,
            material = material,
            backdrop = backdrop,
            modifier = modifier,
            content = content,
        )
    } else {
        Dialog(
            visible = visible,
            onDismissRequest = onDismissRequest,
            title = title,
            message = message,
            placement = rememberCouiDialogPlacement(),
            confirmAction = confirmAction,
            dismissAction = dismissAction,
            dark = dark,
            material = material,
            backdrop = backdrop,
            modifier = modifier,
        )
    }
}

/**
 * COUI-Kit 自适应单选弹窗封装（统一大屏居中 + API 33+ 窗口模糊材质 + 常驻退场动画）。
 */
@Composable
fun <T : Any> CouiAdaptiveSingleChoiceDialog(
    visible: Boolean,
    title: String,
    items: List<CouiSingleChoiceItem<T>>,
    selectedValue: T?,
    onItemSelected: (T) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    message: String? = null,
    actionRows: List<List<CouiDialogAction>> = emptyList(),
) {
    val backdrop = rememberCouiWindowBackdrop()
    val dark = CouiTheme.isDark
    val material = if (CouiDialogDefaults.isMaterialSupported() && backdrop != null) {
        CouiDialogDefaults.material(dark)
    } else {
        null
    }
    SingleChoiceDialog(
        visible = visible,
        title = title,
        items = items,
        selectedValue = selectedValue,
        onItemSelected = onItemSelected,
        onDismissRequest = onDismissRequest,
        actionRows = actionRows,
        placement = rememberCouiDialogPlacement(),
        backdrop = backdrop,
        dark = dark,
        material = material,
        message = message,
        modifier = modifier,
    )
}

/**
 * COUI-Kit 自适应单行输入弹窗封装（基于 `InputDialog`，统一大屏居中与 API 33+ 模糊材质）。
 */
@Composable
fun CouiAdaptiveInputDialog(
    state: TextFieldState,
    visible: Boolean,
    title: String,
    confirmAction: CouiDialogAction,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    message: String? = null,
    placeholder: String? = null,
    dismissAction: CouiDialogAction? = null,
    inputTransformation: InputTransformation? = null,
    autoFocus: Boolean = true,
) {
    val backdrop = rememberCouiWindowBackdrop()
    val dark = CouiTheme.isDark
    val material = if (CouiDialogDefaults.isMaterialSupported() && backdrop != null) {
        CouiDialogDefaults.material(dark)
    } else {
        null
    }
    InputDialog(
        modifier = modifier,
        state = state,
        visible = visible,
        title = title,
        message = message,
        placeholder = placeholder,
        confirmAction = confirmAction,
        dismissAction = dismissAction,
        onDismissRequest = onDismissRequest,
        placement = rememberCouiDialogPlacement(),
        dark = dark,
        material = material,
        backdrop = backdrop,
        autoFocus = autoFocus,
        inputTransformation = inputTransformation,
    )
}

/** COUI-Kit 自适应加载弹窗（固定居中，API 33+ 自动启用窗口模糊材质，调用处保持常驻组合）。 */
@Composable
fun CouiAdaptiveLoadingDialog(
    visible: Boolean,
    message: String,
    onDismissRequest: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val backdrop = rememberCouiWindowBackdrop()
    val material = if (CouiDialogDefaults.isMaterialSupported() && backdrop != null) {
        CouiDialogDefaults.material(CouiTheme.isDark)
    } else {
        null
    }
    LoadingDialog(
        visible = visible,
        message = message,
        onDismissRequest = onDismissRequest,
        material = material,
        backdrop = backdrop,
        modifier = modifier,
    )
}

/**
 * COUI-Kit 弹窗/表单专用焦点下划线密码输入框：
 * 基于 `UnderlinedTextField(state)` + `OutputTransformation` 掩码，零弃用 API，
 * 支持可选清除按钮与尾部密码显隐开关，水平 padding 默认 0.dp 适配 `Dialog.content`（24.dp 外边距）。
 */
@Composable
fun CouiUnderlinedPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onToggleVisible: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    placeholder: String? = null,
    enabled: Boolean = true,
    autoFocus: Boolean = false,
    contentPadding: PaddingValues = if (title != null) {
        PaddingValues(top = 10.dp, bottom = 11.dp)
    } else {
        PaddingValues(vertical = 15.dp)
    },
    onKeyboardAction: KeyboardActionHandler? = null,
) {
    val state = rememberSyncedTextFieldState(value = value, onValueChange = onValueChange)
    val dark = CouiTheme.isDark
    val haptics = rememberHaptics()
    UnderlinedTextField(
        modifier = modifier.fillMaxWidth(),
        state = state,
        enabled = enabled,
        autoFocus = autoFocus,
        clearable = true,
        minLines = 1,
        maxLines = 1,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        onKeyboardAction = onKeyboardAction,
        outputTransformation = if (visible) null else BulletPasswordOutputTransformation,
        dark = dark,
        colors = CouiTextFieldDefaults.underlinedColors(dark),
        contentPadding = contentPadding,
        title = title,
        placeholder = placeholder,
        trailing = {
            val toggleDesc = AppStrings.get(
                if (visible) R.string.lg_hide_password else R.string.lg_show_password
            )
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(enabled = enabled, role = Role.Button) {
                        haptics.tick()
                        onToggleVisible()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Symbol(
                    symbol = if (visible) MiuixIcons.Symbol.Hide else MiuixIcons.Symbol.Show,
                    contentDescription = toggleDesc,
                    weight = SymbolWeights.Regular,
                    tint = CouiTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
    )
}

/**
 * COUI-Kit 原生胶囊按钮封装（基于 `com.itos.coui.button.Button` + `CouiTextKind.Button` + 轻触感）。
 */
@Composable
fun CouiSettingsButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: CouiButtonStyle = CouiButtonStyle.Primary,
    colors: CouiButtonColors? = null,
    leadingIcon: (@Composable RowScope.() -> Unit)? = null,
) {
    val haptics = rememberHaptics()
    val resolvedColors = colors ?: when (style) {
        CouiButtonStyle.Primary -> CouiButtonDefaults.primaryColors()
        CouiButtonStyle.Secondary -> CouiButtonDefaults.secondaryColors()
        CouiButtonStyle.Transparent -> CouiButtonDefaults.transparentColors()
    }
    Button(
        modifier = modifier,
        onClick = {
            haptics.tick()
            onClick()
        },
        enabled = enabled,
        style = style,
        colors = resolvedColors,
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        }
        Text(text = text, kind = CouiTextKind.Button)
    }
}

/** COUI-Kit 的设置分组，统一标题、可选底部说明、卡片圆角和页边距。 */
@Composable
fun CouiSettingsGroup(
    title: String? = null,
    modifier: Modifier = Modifier,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Group(
        modifier = modifier,
        title = title,
        footer = footer,
        colors = CouiPageDefaults.themeColors(),
        content = content,
    )
}

/** COUI-Kit 分组底部辅助说明，复用官方 `Footer` 排版与留白。 */
@Composable
fun CouiSettingsFooter(
    text: String,
    modifier: Modifier = Modifier,
) {
    Footer(
        text = text,
        modifier = modifier,
    )
}

/** COUI-Kit 17.0.3 新增的操作标签（默认平滑胶囊与拖动形变回弹）。 */
@Composable
fun CouiSettingsChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: CouiChipColors = CouiChipDefaults.colors(),
    icon: (@Composable () -> Unit)? = null,
) {
    val haptics = rememberHaptics()
    Chip(
        onClick = {
            haptics.tick()
            onClick()
        },
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        icon = icon,
    ) {
        Text(
            text = text,
            kind = CouiTextKind.Chip,
        )
    }
}

/** COUI-Kit 设置行之间的官方细分隔。 */
@Composable
fun CouiSettingsDivider(modifier: Modifier = Modifier) {
    Divider(modifier = modifier)
}

/**
 * COUI-Kit 原生设置下拉菜单行：
 * - 使用 `rememberCouiMenuAnchor()` + `Modifier.couiMenuAnchor(anchor)` 按触点就近弹出模糊菜单；
 * - 展开期间经 `couiButtonFeedback(..., hoverLocked = expanded)` 持续高亮触发行；
 * - 行尾显示当前值与官方 `CouiIcons.Filled.Popup` 上下双箭头（不旋转、不单绑点击）。
 */
@Composable
fun <T : Any> CouiSettingsMenuRow(
    title: String,
    items: List<CouiMenuItem<T>>,
    onItemClick: (CouiMenuItem<T>) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    valueText: String? = null,
    enabled: Boolean = true,
    showSelectionCheckmark: Boolean = true,
    position: CouiRowPosition = CouiRowPosition.Middle,
    contentPadding: PaddingValues = couiRowContentPadding(position),
) {
    var expanded by remember { mutableStateOf(false) }
    val anchor = rememberCouiMenuAnchor()
    val source = remember { MutableInteractionSource() }
    val haptics = rememberHaptics()

    Box(modifier = modifier.fillMaxWidth()) {
        CouiSettingsRow(
            title = title,
            summary = summary,
            modifier = Modifier
                .defaultMinSize(minHeight = couiRowMinHeight(position))
                .couiMenuAnchor(anchor)
                .couiButtonFeedback(CouiTheme.isDark, source, enabled, list = true, hoverLocked = expanded)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = {
                        haptics.tick()
                        anchor.open { expanded = true }
                    },
                ),
            enabled = enabled,
            contentPadding = contentPadding,
            onClick = null,
            trailing = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (!valueText.isNullOrBlank()) {
                        Text(
                            text = valueText,
                            kind = CouiTextKind.ItemValue,
                            color = if (enabled) {
                                CouiTheme.colorScheme.onSurfaceVariant
                            } else {
                                CouiPageDefaults.themeColors().disabled
                            },
                        )
                    }
                    Icon(
                        modifier = Modifier.size(20.dp),
                        imageVector = CouiIcons.Filled.Popup,
                        contentDescription = null,
                        tint = CouiTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
        )
        Menu(
            anchor = anchor,
            expanded = expanded,
            onDismissRequest = { expanded = false },
            items = items,
            showSelectionCheckmark = showSelectionCheckmark,
            onItemClick = { item ->
                expanded = false
                haptics.tick()
                onItemClick(item)
            },
        )
    }
}

/**
 * COUI-Kit 官方规范设置开关行：
 * - 整行通过 `couiButtonFeedback` + `toggleable` 管理点击反馈与无障碍语义（省略 `Item.onClick` 防双重反馈）；
 * - 尾部 `Switch` 共享同一 `MutableInteractionSource` 并保留拖动吸附切换；
 * - 切换时触发 COUI 原生 `CouiHapticFeedback.Switch` 触感反馈；
 * - 支持 [position] 自动应用多项分组首尾 2.dp 规范与异步 [loading] 态。
 */
@Composable
fun CouiSettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingDescription: String? = null,
    position: CouiRowPosition = CouiRowPosition.Middle,
    contentPadding: PaddingValues = couiRowContentPadding(position),
) {
    val view = LocalView.current
    val source = remember { MutableInteractionSource() }
    val interactive = enabled && !loading
    val onToggle: (Boolean) -> Unit = { target ->
        view.performCouiHapticFeedback(CouiHapticFeedback.Switch)
        onCheckedChange(target)
    }
    CouiSettingsRow(
        title = title,
        summary = summary,
        modifier = modifier
            .defaultMinSize(minHeight = couiRowMinHeight(position))
            .couiButtonFeedback(CouiTheme.isDark, source, interactive, list = true)
            .toggleable(
                value = checked,
                interactionSource = source,
                indication = null,
                enabled = interactive,
                role = Role.Switch,
                onValueChange = onToggle,
            ),
        enabled = enabled,
        contentPadding = contentPadding,
        onClick = null,
        trailing = {
            Switch(
                checked = checked,
                onCheckedChange = null,
                onDragCheckedChange = onToggle,
                interactionSource = source,
                enabled = enabled,
                loading = loading,
                loadingDescription = loadingDescription,
            )
        },
    )
}

/**
 * COUI-Kit 官方规范设置单选行（整行 `selectable` + `couiButtonFeedback` + `RadioButton` + 轻触感）。
 */
@Composable
fun CouiSettingsRadioRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    position: CouiRowPosition = CouiRowPosition.Middle,
    contentPadding: PaddingValues = couiRowContentPadding(position),
) {
    val source = remember { MutableInteractionSource() }
    val haptics = rememberHaptics()
    CouiSettingsRow(
        title = title,
        summary = summary,
        modifier = modifier
            .defaultMinSize(minHeight = couiRowMinHeight(position))
            .couiButtonFeedback(CouiTheme.isDark, source, enabled, list = true)
            .selectable(
                selected = selected,
                interactionSource = source,
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = {
                    haptics.tick()
                    onClick()
                },
            ),
        enabled = enabled,
        contentPadding = contentPadding,
        onClick = null,
        trailing = {
            RadioButton(
                selected = selected,
                enabled = enabled,
            )
        },
    )
}

/**
 * COUI-Kit 官方规范设置复选行（整行 `toggleable` + `couiButtonFeedback` + `Checkbox` + COUI 开关触感）。
 */
@Composable
fun CouiSettingsCheckboxRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    position: CouiRowPosition = CouiRowPosition.Middle,
    contentPadding: PaddingValues = couiRowContentPadding(position),
) {
    val view = LocalView.current
    val source = remember { MutableInteractionSource() }
    CouiSettingsRow(
        title = title,
        summary = summary,
        modifier = modifier
            .defaultMinSize(minHeight = couiRowMinHeight(position))
            .couiButtonFeedback(CouiTheme.isDark, source, enabled, list = true)
            .toggleable(
                value = checked,
                interactionSource = source,
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = { target ->
                    view.performCouiHapticFeedback(CouiHapticFeedback.Switch)
                    onCheckedChange(target)
                },
            ),
        enabled = enabled,
        contentPadding = contentPadding,
        onClick = null,
        trailing = {
            Checkbox(
                checked = checked,
                enabled = enabled,
            )
        },
    )
}

/**
 * COUI-Kit 设置滑块行：使用 COUI 原生 `Slider`（带分段步进吸附与触感反馈 `hapticEnabled = true`），
 * 顶部对齐标题与当前数值，避免跨库混用 Miuix SliderPreference 导致圆角与控件风格割裂。
 */
@Composable
fun CouiSettingsSliderRow(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    showTickMarks: Boolean = false,
    summary: String? = null,
    valueText: String? = null,
    enabled: Boolean = true,
    hapticEnabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    position: CouiRowPosition = CouiRowPosition.Middle,
) {
    val colors = CouiPageDefaults.themeColors()
    val baseV = CouiPageDefaults.contentPadding
    val topPad = if (position == CouiRowPosition.First) baseV + GroupEdgeExtraPadding else baseV
    val bottomPad = if (position == CouiRowPosition.Last) baseV + GroupEdgeExtraPadding else baseV
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = CouiPageDefaults.rowPadding,
                end = CouiPageDefaults.rowPadding,
                top = topPad,
                bottom = bottomPad,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                kind = CouiTextKind.ItemTitle,
                color = if (enabled) colors.title else colors.disabled,
                textAlign = TextAlign.Start,
                modifier = Modifier.weight(1f),
            )
            if (!valueText.isNullOrBlank()) {
                Text(
                    text = valueText,
                    kind = CouiTextKind.ItemSummary,
                    color = if (enabled) CouiTheme.colorScheme.controlAccent else colors.disabled,
                )
            }
        }
        if (!summary.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(CouiPageDefaults.summarySpacing))
            Text(
                text = summary,
                kind = CouiTextKind.ItemSummary,
                color = if (enabled) colors.summary else colors.disabled,
                textAlign = TextAlign.Start,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished ?: {},
            valueRange = valueRange,
            steps = steps,
            showTickMarks = showTickMarks,
            enabled = enabled,
            hapticEnabled = hapticEnabled,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = title },
        )
    }
}

/**
 * COUI-Kit 设置跳转行，末端使用官方 `CouiIcons.Filled.Next` 图标；
 * 支持可选 [onLongClick]（如长按「关于云析」进入开发调试、长按「QQ 群」复制群号），
 * 并在传了 [onLongClick] 时走 `couiButtonFeedback` + `combinedClickable`（省略 `Item.onClick` 防双重反馈）。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CouiSettingsNavigationRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    valueText: String? = null,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    contentDescription: String? = null,
    position: CouiRowPosition = CouiRowPosition.Middle,
    contentPadding: PaddingValues = couiRowContentPadding(position),
) {
    val haptics = rememberHaptics()
    val handleClick = {
        haptics.tick()
        onClick()
    }
    val rowModifier = if (onLongClick != null) {
        val source = remember { MutableInteractionSource() }
        modifier
            .defaultMinSize(minHeight = couiRowMinHeight(position))
            .couiButtonFeedback(CouiTheme.isDark, source, enabled, list = true)
            .combinedClickable(
                interactionSource = source,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = handleClick,
                onLongClick = {
                    haptics.gestureStart()
                    onLongClick()
                },
            )
    } else {
        modifier.defaultMinSize(minHeight = couiRowMinHeight(position))
    }

    CouiSettingsRow(
        title = title,
        summary = summary,
        modifier = rowModifier,
        enabled = enabled,
        contentPadding = contentPadding,
        onClick = if (onLongClick == null) handleClick else null,
        trailing = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (!valueText.isNullOrBlank()) {
                    Text(
                        text = valueText,
                        kind = CouiTextKind.ItemValue,
                        color = if (enabled) {
                            CouiTheme.colorScheme.onSurfaceVariant
                        } else {
                            CouiPageDefaults.themeColors().disabled
                        },
                    )
                }
                Icon(
                    modifier = Modifier.size(24.dp),
                    imageVector = CouiIcons.Filled.Next,
                    contentDescription = contentDescription,
                    tint = CouiTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}

@Composable
private fun CouiSettingsRow(
    title: String,
    modifier: Modifier,
    summary: String?,
    enabled: Boolean,
    contentPadding: PaddingValues,
    onClick: (() -> Unit)?,
    trailing: @Composable () -> Unit,
) {
    val colors = CouiPageDefaults.themeColors()
    // 禁用态直接切至官方 colors.disabled，不再叠加 Modifier.alpha(0.38f) 导致双重降透难以辨认
    val summaryContent: (@Composable () -> Unit)? = summary?.let { value ->
        {
            Text(
                text = value,
                kind = CouiTextKind.ItemSummary,
                color = if (enabled) colors.summary else colors.disabled,
                textAlign = TextAlign.Start,
            )
        }
    }
    val titleContent: @Composable () -> Unit = {
        Text(
            text = title,
            kind = CouiTextKind.ItemTitle,
            color = if (enabled) colors.title else colors.disabled,
            textAlign = TextAlign.Start,
        )
    }
    when {
        onClick != null && enabled && summaryContent != null -> Item(
            modifier = modifier.fillMaxWidth(),
            summary = summaryContent,
            trailing = trailing,
            onClick = onClick,
            enabled = true,
            contentPadding = contentPadding,
            title = titleContent,
        )
        onClick != null && enabled -> Item(
            modifier = modifier.fillMaxWidth(),
            trailing = trailing,
            onClick = onClick,
            enabled = true,
            contentPadding = contentPadding,
            title = titleContent,
        )
        summaryContent != null -> Item(
            modifier = modifier.fillMaxWidth(),
            summary = summaryContent,
            trailing = trailing,
            enabled = enabled,
            contentPadding = contentPadding,
            title = titleContent,
        )
        else -> Item(
            modifier = modifier.fillMaxWidth(),
            trailing = trailing,
            enabled = enabled,
            contentPadding = contentPadding,
            title = titleContent,
        )
    }
}
