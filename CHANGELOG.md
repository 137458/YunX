# 更新日志

## [未发布]

### 新增
- 同步上游 `CYQawa/YunX` 至 `ae85eb03`（合入 28 个上游提交），保留本地 Miuix Glass + COUI-Kit 双组件库与 NavHost 路由架构：
  - 新增百度网盘 P2P 加速下载与 `locatedownload` 链路重构，在 COUI 设置页新增百度下载方式（CDN / P2P）切换，并在直链弹窗与下载任务菜单中隐藏 P2P 快照复制入口。
  - 新增解析历史记录（Room v25/v26 `resolve_history` 迁移、`HistoryRoute` 导航路由、顶栏「历史」入口与历史一键收藏/重解析）。
  - 新增控制中心快捷磁贴与轻量悬浮解析窗（`DownloadTileService` / `FloatResolveActivity`），接入 `DownloadManagerHolder` 全局下载单例与 `AppThemeManager` 主题初始化。
  - 新增微信公众号文章与媒体直链解析、B 站多 P 视频逐 P 解析、小红书全码流清晰度选择，以及「批量下载新建文件夹」「详细文件命名」「图集连续滚动」三个设置开关。
- 主题页解锁 Miuix 0.9.5-rc06 完整色彩引擎：支持全部 10 种调色板风格（`ThemePaletteStyle`）、Material Spec 2021 / Spec 2025 色彩规范切换，以及全局平滑圆角（`LocalSquircleEnabled`）开关（全仓 22 个 UI 文件统一响应开关）。
- 接入 COUI-Kit 17.0.3-alpha2 新组件：`Chip`（`CouiSettingsChip` + `CouiTextKind.Chip`，用于调色板风格与收藏分类弹窗）与 `Footer`（`CouiSettingsGroup.footer`，用于通用设置分组底部说明）。
- 接入 COUI-Kit 17.0.2：初始化 `coui-material3` 宿主适配，COUI 设置分组、开关、跳转行和主题色桥接正式用于通用设置页。

### 优化
- 二轮极致深化 Miuix `0.9.5-rc06`（显式声明 `miuix-material-android`）与 COUI-Kit `17.0.3-alpha2` 全仓接入：
  - **COUI-Kit 设置域全原生脚手架与控件补齐**：新增 `CouiSettingsScaffold`（基于 COUI `Scaffold` + `LargeTopAppBar` 弧线折叠大标题 + API 34+ `TopAppBarButton` 返回按钮 + `couiVerticalScroll` 边缘阻尼回弹）、`CouiAdaptiveSingleChoiceDialog`、`CouiAdaptiveInputDialog`、`CouiUnderlinedPasswordField`、`CouiSettingsButton` 与 `CouiSettingsMenuRow`；`LanguageScreen`、`LinkOpenScreen`、`MultiAccountDownloadScreen`、`AboutScreen`、`ThemeScreen`、`SupportScreen` 全面切至 COUI 原生页架构与 `CouiTextKind` 语义排版；`SettingsScreen` 备份加密/解密弹窗改用 COUI `UnderlinedTextField` 与密码显隐开关；`ThemeScreen` 自定义取色弹窗升级为 COUI `CouiAdaptiveDialog` + `UnderlinedTextField` + Miuix `ColorPicker(OKHSV)` / `ColorPalette` 双模式切换；修复设置行禁用态双重降透并补齐单选/复选/跳转行触感反馈。
  - **主框架与全站业务页 Miuix Glass 深度落地**：`MainScreen` 顶栏与宽屏侧边栏分别升级为原生 `GlassTopAppBar(progressiveBlur = true)` + `GlassIconButton` 与 `GlassNavigationRail`（支持实时玻璃折射、弹簧形变及标题渐隐联动）；`OperationSheet` 底层升级至 `GlassBottomSheet`（原生 `SheetMotion.Glass`）并新增统一常驻 `GlassOverlayDialog` + `SyncedGlassTextField` + `GlassDialogButton`；`BookmarkScreen` 分类筛选升级为 `GlassScrollableTabRow`，`BookmarkScreen` / `AnnouncementListScreen` / `AnnouncementDetailScreen` 顶栏升级为 `GlassTopAppBar`；全仓业务弹窗与 11 个网盘/视频账号抽屉全面常驻化（清零业务侧无玻璃 `WindowDialog` 与 `show = true` 条件挂载，完整恢复退场弹簧动画）；`MultiSelectBar` 与 `CustomFabMenu` 接入 `glassPress` 与原生触感反馈，全站列表补齐 `overScrollVertical()` 弹性阻尼与 `scrollEndHaptic()`；`ShareFormSheet` 与 `BookmarkScreen` 清除反向混入的 COUI 控件，回归纯净域边界；删除零引用死代码 `PreferenceWidgets.kt` 与 `CloudAccountSheet.kt`。
  - **主题桥接与 GPU SDF 平滑圆角深化**：补全 `Theme.kt` `buildMd3ColorScheme` 中 `tertiary`、`surfaceDim`、`inverseSurface`、`inverseOnSurface`、`scrim` 角色映射（补全单测）并修复 AMOLED 模式 `remember` key 漏监听主色问题；将更新弹窗、解析详情、媒体预览、引导页、主题色块等手写圆角批量迁移至 `miuix-squircle` GPU SDF `squircleSurface` / `squircleBackground` / `squircleBorder` / `squircleClip`；`AppNavHost`、`MainScreen`、`ScrollToTopButton`、`CustomFabMenu` 动效统一收口到 `Motion.kt` 弹簧规格。
- 全面深化 Miuix `0.9.5-rc06`（`miuix-glass` / `miuix-squircle` / `miuix-icons-symbol` / `miuix-blur`）与 COUI-Kit `17.0.3-alpha2` 全仓接入：
  - **主题色彩与动效桥接修复**：`Theme.kt` 抽出纯函数 `buildMd3ColorScheme` 并补齐 `CouiMaterial3Style` 依赖的 `inversePrimary`、`surfaceBright`、`outlineVariant`、`surfaceContainer*`、`secondaryContainer`、`tertiaryContainer`、`errorContainer` 角色映射（补全浅色/深色/AMOLED 单测），同时向 `MaterialTheme` 正式注入 `AppMotionScheme`，并清理死代码 `Color.kt`。
  - **`miuix-glass` 液态玻璃全站落地**：`BlurredBar.kt` 新增 `LocalBlurBackdrop` 并缓存 `BlurColors`；`OperationSheet`（支持常驻重载与完整退场动画）、全套网盘/视频账号抽屉、目录转存抽屉、登录页与下载引擎/收藏/主题/直链弹窗统一接入 `glassBottomSheetSurface` / `glassDialogSurface`；`ScrollToTopButton`、`CustomFabMenu`、`DownloadScreen` 新增任务按钮升级为 `GlassFloatingActionButton`；`MultiSelectBar` 与 `VideoResultSection` 批量下载底栏升级为 `GlassFloatingToolbar`（配合同级正文 `listBackdrop` 零自采样实时玻璃折射）。
  - **COUI-Kit 设置域 100% 统一与规范深化**：升级 `CouiSettingsSection.kt` 复用 `WindowLayout.isWideWindow` 宽度判据，严格落地多项分组首尾 2dp 规范（`CouiRowPosition`），`CouiSettingsSwitchRow` 升级为整行 `couiButtonFeedback` + `toggleable` + 拖动吸附 + `CouiHapticFeedback.Switch` 原生触感，新增 `CouiSettingsRadioRow` / `CouiSettingsCheckboxRow` / `CouiSettingsSliderRow`（原生 `Slider` 分段触感）/ `CouiAdaptiveLoadingDialog` 与 `CouiAdaptiveDialog` 自定义内容重载；`SettingsScreen` 全部 7 个分组及导出/导入备份弹窗与全部 5 个直系设置子页（`ThemeScreen`、`AboutScreen`、`LanguageScreen`、`LinkOpenScreen`、`MultiAccountDownloadScreen`）全面收敛至 COUI-Kit 体系并接入 `couiVerticalScroll` 边缘阻尼回弹。
  - **平滑超椭圆、触感与原生组件补强**：`SquircleShape` 支持四角独立半径与 RTL 镜像，`Motion.kt` 的 `listGroupShape` 接入平滑超椭圆响应 `LocalSquircleEnabled`（全仓 UI 清零 `RoundedCornerShape`）；`StateTextField` 密码框、`ExperimentalBadge`、`ThemeScreen` 色块升级为 `miuix-squircle` 原生 GPU SDF `squircleBackground` / `squircleBorder`；`ShareDetailScreen` / `CloudPickerSheet` 的 `CrumbBar` 迁移至 Miuix 原生 `BreadcrumbBar`；`CloudDriveScreen` 合并为单个常驻 `OperationSheet` + `AnimatedContent` 弹窗内步骤切换；`DownloadScreen`、`BookmarkScreen`、`DownloadEngineScreen`、`DriveScreen`、`ThemeScreen` 等多处操作菜单与弹窗升级为常驻组合恢复退场动画；`AnnouncementListScreen`、`AnnouncementDetailScreen`、`DownloadEngineScreen` 与 4 个表单登录页补齐 `BlurredBar` + `MiuixScrollBehavior` 渐进模糊顶栏；主列表与滚动页统一接入 Miuix `scrollEndHaptic()` 边界触感反馈；`OnboardingScreen` 补齐 `Surface` 铺底；`MarkdownText` 分割线改用 Miuix `HorizontalDivider`。
  - **全仓 Material Icons 100% 清零**：将全仓 52 个文件（含 `ui/` 与 `crash/`）中的全部 Material Icons 迁移至 `miuix-icons-symbol` 可变字重符号体系，并从 `app/build.gradle.kts` 移除 `androidx.compose.material:material-icons-extended` 依赖。
- 全仓 22 个文件（含 12 个登录页与密码框）迁移至 Compose 1.13 / Miuix `0.9.5-rc06` State-based `TextField` 与 `BasicSecureTextField`（新增 `SyncedTextField` / `SyncedPasswordField`），清理全部旧版 `TextField`、`BasicTextField`、`PasswordVisualTransformation` 与 `InputTransformation.maxLength` 弃用警告；`ShareFormSheet` 提取码与有效期选项接入 COUI `SegmentedControl` 与 `Chip`。
- `AppNavHost` 根层接入 `ProvideCouiMenuBackdrop` 窗口背景源，封装 `CouiAdaptiveBottomSheet` / `CouiAdaptiveDialog` / `rememberCouiDialogPlacement`（大屏 ≥600dp 自动居中、API 33+ 自动启用模糊材质与轮廓光）；设置页日志导出、按平台线程数、开发调试菜单、档位单选、电池优化提示、关闭调试确认与备份加解密加载框全面迁移至 COUI `BottomSheet` / `SingleChoiceDialog` / `Dialog` / `LoadingDialog`。
- `MainTab` 底部/侧边导航、`ScrollToTopButton`、29 个页面返回箭头，以及 `MainScreen`、`ResolveScreen`、`BookmarkScreen`、`AnnouncementList/DetailScreen`、`CustomFabMenu`、`MultiSelectBar`、`CloudDriveScaffold`、`ShareDetailScreen` 高频操作图标接入 `miuix-icons-symbol` 可变字重符号系统。
- 升级 Miuix 至 `0.9.5-rc06`（同步升级 Kotlin `2.5.0`、KSP `2.3.16`、`navigationevent-compose 1.2.0`），移除已下线的 `miuix-icons-android`，切换至 `miuix-icons-symbol-android` 并显式声明 `miuix-squircle-android`、`miuix-glass-android`。
- 升级 COUI-Kit 至 `17.0.3-alpha2`（JitPack 受限 group 源，三模块同版对齐）。
- 液态玻璃与模糊管线迁移至 `miuix-material`（`RuntimeShader`、`asBrush`、`isRuntimeShaderSupported`、`EdgeStroke` / `EdgePeak.Dual` 延迟 Draw 读取），`BlurredBar` 升级为 `rememberLayerBackdrop(backgroundColor = ...)` 与原生 `progressiveTextureBlur(ProgressiveBlur.Top)`，清晰端全分辨率锐利且移除旧版离屏 `DstIn` 渐变遮罩。
- 主题页「外观模式」「底部导航栏」「色彩规范」升级为 COUI-Kit 原生 `SegmentedControl`（API 31+ 普通填色模式，自带弹性滑动指示器与横向拖拽回弹，自动融合宿主动态色）；顶栏公告未读角标改用 Miuix 原生 `BadgedBox` + `Badge`；收藏页顶部分类筛选改用 Miuix 原生 `TabRow`；清理 `DownloadScreen`、`MediaPreviewScreen` 残留 `RoundedCornerShape(50)` 为 `CircleShape`。
- `AndroidManifest.xml` 添加 `android.vivo_nightmode_support="false"`，按 Miuix 官方建议禁用 OriginOS 深色二次色彩转换；补齐新增主题项五语言字符串。
- Material3 Expressive 升至稳定版 1.5.0，Compose BOM 升至 2026.11.01；COUI-Kit 与 Miuix 的依赖解析统一到 Compose 1.13.0。
- COUI-Kit 官方要求 API 31，应用 minSdk 提升到 31；保留 Miuix 0.9.4 作为当前液态 blur 稳定基线，避免 beta/rc API 破坏现有底栏。

### 修复
- 修复全部 9 个 WebView 登录页、`ShareDetailScreen`、`CloudDriveScaffold`、`DownloadScreen`、`AnnouncementList/DetailScreen`、`VideoResultSection`、`MediaPreviewScreen`、`OnboardingScreen` 与 `CrashActivity` 缺少 `LocalBlurBackdrop` 或 `BlurredBar` 导致玻璃弹窗/菜单/浮栏在 API 33+ 退化为纯色的问题。
- 修复 `VideoResultSection` 非图集模式不可滚动且图集/非图集模式均未消费 `LocalScaffoldPadding` 导致顶栏与底栏遮挡的问题，以及 `DownloadDebugScreen` 未消费 `LocalScaffoldPadding` 导致日志底部被底栏遮挡的问题。
- 修复 `OperationSheet` 兼容重载双重触发 `onDismiss` 竞态、`FloatingBottomBar` 组合阶段绑定 `directSelector` 副作用、`LocaleController.init` 每次重组重复读配置、`CloudDriveScaffold` 搜索过滤时意外跳滚、`AppNavHost` 5 处 `getBackStackEntry` 未绑定 `entry` key，以及 `SupportScreen`/`DownloadScreen`/`AppNavHost` 散落权限判断未收口至 `PermissionState` 的问题。
- 修复 `LanguageScreen`、`LinkOpenScreen`、`MultiAccountDownloadScreen` 将 `padding(innerPadding)` 写在 `blurBackdropSource(backdrop)` 前且缺少底色/滚动联动导致顶栏模糊采样失效的问题。
- 合并上游路径校验、日志认证凭证脱敏、B 站语言路径、抖音图集稳定、微博原图探测和下载通知 Intent 修复。

### 重构
- 登录页的「保存 / 登录」等待态收敛为共享 `LoginLoadingIndicator`：圈径与线宽固定为 18dp / 2dp，是否附带「登录中…」文字由同一参数决定；顶栏动作位不再单独写 20dp + 12dp、短信按钮不再用 16dp，视频平台与迅雷网页登录的顶栏及手动保存按钮也一并换用（此前仍各写一份 18dp 圈）
- 空状态收敛为共享 `EmptyState(icon, title, hint, action)`：下载 / 收藏 / 公告 / 预览四处不再各写一套，图标槽固定 48dp，标题统一为 `body1` + 中等字重，说明与上下留白同档，收藏页的「添加收藏」通过 action 槽保留
- 删除网盘页与分享详情页各自私藏的容量格式化（`unit == 0` 时一个返回 `512 B`、一个不带 Locale），容量、上传进度、内核大小、下载通知速度与 115 空间不足提示统一走 `ByteFormat`（数据层不再各藏一份），同一文件在各页面显示一致；字节级（B）取整，不再出现「512.0 B」这种无意义精度
- 下载页的任务行合并为单一 `DownloadTaskRow`，用 `TaskRowDensity`（Regular / Compact）只区分内边距、图标尺寸与形状、字号与进度条高度；副标题在下载中按「状态 · 速度 · 剩余 · 线程」拼装，其余状态只给状态，平均速度与总大小由底部进度行统一展示，同一数字不再出现两次；切换「按文件夹分组」后同一任务的行高、字号、图标形状、文件名与信息量不再跳变
- 分组标题与卡片缩进收敛到 Miuix 官方示例基线：设置 / 关于 / 主题 / 链接打开 / 多账号下载页与全部网盘、视频账号底部弹层的容器不再加水平 padding，卡片自带 12dp 外边距，`SmallTitle` 保持默认 28dp 内边距，标题与卡片内容（12 + 16dp）同列对齐；同时去掉视频账号分组标题额外的 `start = 4dp`（网盘页此前因此叠加到 48dp）
- 夸克网盘浏览页从专用 `CloudDriveScreen` / `FileActionSheet` / `BatchActionSheet` 迁到通用 `CloudDriveBrowser`：十家网盘页至此共用同一套文件操作表、上传进度、新建文件夹与在线预览接线，删除约 1200 行重复实现；`ui/screens/CloudFileSheets.kt` 只保留分享结果弹窗、上传选文件器与上传进度弹窗
- 更新弹窗整体对齐 jm3 整合版：标题下只保留一行「当前 X → 最新 Y · 日期」摘要，移除正文自绘的版本跃迁横幅与三联元信息胶囊栏，说明区成为弹窗内唯一滚动容器（12 行折叠、240dp 限高、上下 40dp 羽化，羽化层贴在滚动容器外侧），外层不再挂 `verticalScroll`
- 更新弹窗下载态收敛为 Idle / Downloading / Done / Failed 四态：任务 id、暂停恢复、镜像切换与引擎句柄留在界面层之外，暂停不再衍生出第五态；动作全部由状态推导（主按钮「立即下载 / 安装更新 / 重试」，次按钮「稍后」，下载中禁用主按钮并显示百分比，另给「取消下载」「后台下载」），「忽略此版本」降为说明下方文字链且保留撤销，镜像入口与「转到下载任务」常驻
- 更新包新增 SHA-256 完整性校验：任务完成、文件落盘之后、对外报 Done 之前解析 asset 的 `digest` 校验，缺失则跳过；不匹配时删除坏包并按失败态提示重新下载
- 收敛 Material 3 残留代码与配色定义：移除设置目录选择器测试中遗留的 `@OptIn(ExperimentalMaterial3Api)` 实验注解；精简未被业务消费的 `Type.kt` 排版定义为最简兜底；将关于页、收藏页、主题页与网盘页等多处芯片与底座色彩统一收敛为 Miuix 标准层级命名（`surfaceContainerHigh`）
- 账号页排序与过滤的纯计算从 `DriveScreen` 抽成 `ui/screens/DriveOrder.kt`（排序归一化 / 过滤 / 隐藏计数 / 移动），规则由 `DriveOrderTest` 钉住；上游新增设置键（列表缩略图 / 隐藏未登录 / 账号排序 / 剪贴板与预发布开关）补 `SettingsDriveSettingsTest`，锁键名、默认值与序列化往返格式
- 网盘与解析页的长按多选状态从 11 个 ViewModel 逐份复制的实现收敛为 `ui/viewmodel/CloudMultiSelect.kt`：进入 / 切换 / 全选 / 退出四条规则只保留一份，由 `CloudMultiSelectTest` 钉住（含全选「按数量判满」的既有语义）；ViewModel 对外属性与函数签名不变
- WebView 平台级助手（崩溃收尾 `handleRendererProcessGone`、幂等销毁 `destroyWebView`、UA 客户端提示对齐 `alignClientHintsWith`）从 `ui/login` 迁到 `util/webview`：无头解析通道在数据层，原先反向 import UI 包，数据层因此被 UI 编译期绑死

### 修复
- 修复主题页自定义色块选中后调色盘图标固定为白色、在白色或浅色自定义主题上看不见的问题：图标与预置色块统一走 `readableSeedForeground` 按实际亮度选择黑/白前景
- 修复登录页渲染进程崩溃后「重试」没有次数上限的问题：连点会无限重建 WebView 实例、累积内存与渲染进程。重建次数统一封顶 3 次（`RendererRestartBudget`，计数、是否允许重试与文案选择由 `RendererRestartPolicyTest` 钉住），预算为页面级状态，离开页面再回来重新计数；用尽后隐藏重试按钮、明确提示需退出重进或改用其他登录方式；直连 WebView 的 4 个页面（迅雷网页登录 / 迅雷安全验证 / 115 / 视频平台）与走 `LoginWebViewController` 的 5 个页面共用同一份规则，视频平台页的刷新按钮也无法绕过上限；崩溃文案的崩溃次数按「首崩 + 已重建次数」校正为 4 次
- 修复渲染进程崩溃后仍对已销毁 WebView 做保存与自动登录轮询的问题：`LoginWebViewController` 新增 `isRendererGone` 与崩溃重建预算，5 个 controller 页的顶栏「保存」、手动保存与 `rememberWebLoginAutoDetect` 统一在崩溃态暂停；返回键改走 `goBack()`，崩溃实例直接按「无历史」处理并退出页面，不再对已 destroy 的实例调用 `canGoBack` / `goBack`（115 / 视频平台 / 迅雷网页登录 / 迅雷安全验证四页同步补齐同样的阻断）
- 修复加载失败覆盖层不消费触摸的问题：失败态下点击会穿透到底层仍存活的 WebView，崩溃覆盖层下尤其容易误触页面按钮；覆盖层改为吞掉触摸，内部「重试」按钮不受影响
- 修复 115 与视频平台登录页各自复制一份 WebView 加固配置的问题：改用共享 `LoginWebViewDefaults`（关文件/内容访问、禁混合内容、第三方 Cookie 等）后再追加桌面 UA、客户端提示对齐等平台特有项，viewport 覆盖脚本也收敛为共享的 `applyViewportOverride()`
- 修复网盘多选批量操作拿到过期选择集的问题：多选动作列表按 `selected.size` 记忆，选择数量不变而成员变化时闭包仍指向旧集合（先选 A 再取消 A 改选 B 会操作 A）；改为每次组合按当前选择重建
- 修复九个非夸克平台的重命名 / 新建文件夹弹窗不做名称校验的问题：`cloudNameError` 从夸克专用重命名步骤上移到共享 `CloudDriveRenameDialog`，空名、`.`/`..`、含 `/` `\` 或控制字符、超过 255 字符的名称在本地即被拦下（规则由 `CloudNameErrorTest` 钉住）
- 修复登录页与无头解析 WebView 在渲染进程崩溃时连带杀掉整个应用的问题：不覆写 `onRenderProcessGone` 时系统会直接结束宿主进程（填验证码 / 解析视频途中闪退）。登录页统一由 `DiagnosticWebViewClient` 处理：摘下并销毁崩溃的 WebView、返回 `true`，页面展示「渲染进程已崩溃」并在重试时重建 WebView（旧实例已不可用，`reload()` 无效）；走 `LoginWebViewController` 的 5 个页面同样改为崩溃后重建而非 reload；无头解析通道自行处置并提前收工，不再陪着轮询空等到超时
- 修复 Android 9 及以下（API 24–28）设备上解析与合并音视频时崩溃的问题：`MediaFormat#getInteger(key, fallback)` 自 API 29 才提供，`AudioExtractor` 与 `DashMuxer` 的四处调用在旧系统上会抛 `NoSuchMethodError`；改为经 `MediaFormatCompat` 统一取值，旧系统回落到单参取值并在缺键时使用默认值
- 修复所有基于 `CloudDriveBrowser` 的网盘（迅雷/百度/115/123/139/蓝奏/光雅）点单文件「下载」无任何反应的问题：操作表在触发下载前先调了 `dismissActions()` 把 `actionFile` 置空，而各网盘 ViewModel 的 `downloadFile()` / `downloadFolder()` 首行都是 `actionFile ?: return`，于是动作被静默跳过（连异常都不抛）；改为只收起操作表本地 UI 状态、保留 `actionFile`，下载动作完成后由 ViewModel 自行收尾
- 修复迅雷网盘取链失败时完全不提示的问题：`CloudDriveBrowser` 的 `cloudMessage` 只被消费却从未调用 `SnackbarController.show`，导致取链失败等所有操作错误都被静默吞掉；同时修复 `getFileDetail` 直链解析的空字符串回退失效（`optString` 返回 `""` 而非 null，`web_content_link` 兜底永不触发），直链为空时现在会给出明确报错并输出 `links` 键名诊断日志
- 修复悬浮底栏手势卡死与点击切换延迟：严格对齐 pixez-flutter-MIUIX 底层实现，移除拖拽事件循环中对消费状态的误判，修复每帧拖拽偏移量未累加导致的抖动跳跃；引入 `FloatingBottomBarDirectSelector` 实现 Tab 点击瞬间直驱动画；补齐降级滑块的阻尼形变缩放
- 修复默认主题色彩设置：关闭默认动态色彩取色，默认改用固定蓝色主题（`themeColorMode = 1`）
- 修复 applicationId 导致无法覆盖安装 preview 包并保留用户数据的问题：将构建 `applicationId` 配置为 `com.yunx.app.preview`，实现实机覆盖安装并完整继承原数据

- 修复干净全量编译失败的问题：`ExpressiveLoading` 使用 material3 Expressive 实验 API 但缺 `@OptIn`，此前一直被增量编译缓存掩盖
- 修复侧边导航栏不符合 miuix 官方要求的问题：宽屏侧边栏迁移到官方可展开形态（`rememberNavigationRailState`），顶部自带展开/收起开关，展开后条目切换为「图标 + 文字」横排并带选中高亮胶囊，收起为紧凑布局且展开状态跨配置变更保存
- 修复大屏设备底栏与侧边栏显示逻辑混乱的问题：侧边导航栏与底部导航栏改为严格互斥——宽屏（≥600dp）且用户选了贴底标准栏时才显示侧边栏，其余情况一律显示底栏；宽屏判据改用窗口实际可用宽度（分屏 / 多窗口下不再误判），并删除「矮横屏也用侧边栏」的旧分支，手机横屏不再同时长出侧边栏与悬浮底栏
- 修复解析页链接输入框连接图标贴着输入框左缘的错位问题：miuix `TextField` 的 `leadingIcon` 槽位不带内边距，按官方示例为图标补 12dp 水平内边距（解析页、分享详情搜索、网盘搜索、迅雷 / 光雅登录页共 8 处同一根因一并修复）
- 修复诊断日志把网络请求/响应体明文落盘的问题：落盘前统一经日志脱敏处理（新增 password / passwd / pwd 凭据字段识别，支持 JSON 形式并保持结构），登录失败等场景的明文密码不再进入可导出的 network.log
- 修复首次启动引导页缺少「权限准备」区块的问题（通知权限申请从启动时移除后收口页未接线）：引导页恢复通知 / 后台运行 / 存储三张权限卡片，Android 9 及以下未授予存储权限时「开始使用」按钮置灰不给跳过
- 删除上游遗留的 Material 3 版更新弹窗（死代码，实际更新弹窗为 Miuix 版实现），避免双实现并存
- 修复认证备份中光鸭 / 蓝奏云 / 蓝奏云优享的平台标识使用裸字符串的问题，统一改用平台标识常量
- 修复 RTL 语言下「移动文件 / 文件 / 打开」图标方向反向的问题：15 处改用 AutoMirrored 图标
- 修复宽屏（≥600dp）顶栏横跨整宽、侧边导航栏被压在顶栏之下造成的「顶栏悬空」观感：侧边栏改为整高铺满并自行消费系统栏 inset，顶栏只覆盖内容区
- 修复设置页「下载线程数」二级弹窗用「取消」关闭、让人误以为能撤销已生效选择的问题，改为「关闭」
- 修复更新包任务标记完成但落盘文件已被删除时仍显示「已下载完成」并可点击安装的问题，改为提示重新下载
- 修复更新弹窗把 GitHub Release 的 Markdown 原文（## / - / **）当纯文本展示的问题，改用富文本渲染
- 修复收藏删除无二次确认的问题：长按菜单的删除改为先弹确认框再落库，删除项以 error 色呈现
- 修复收藏页按分类筛选为空时误报「还没有收藏任何网盘链接」的问题，改为区分「无收藏」与「该分类下无收藏」并给出清除筛选出口
- 修复深色模式下关于页页脚正文与收藏空态图标使用分隔线色导致几乎不可见的问题
- 修复移动/转存目录选择器加载失败后没有重试入口的死胡同问题（6 个平台统一补重试）
- 修复错误文案直接使用异常 message 且不限行、不可滚动导致撑破布局的问题（统一限行 + 省略号 + 滚动）
- 修复下载任务大小未知（服务器未返回 Content-Length）时进度条恒为 0%、底部文案为空的问题，改为展示「大小未知」并隐藏无意义进度条
- 修复下载卡片与下载子任务行被声明为可点击却无任何动作（读屏读成按钮但点击无响应）的问题
- 修复自动登录校验把服务端校验失败当作登录成功的问题，改为三态结果并区分「凭证无效」与「网络异常」
- 修复 5 个网页登录页未处理加载失败/超时导致进度条永久显示且无任何失败提示的问题，统一补失败态与重试
- 修复登录页返回键不处理 WebView 历史、以及保存中禁用返回把用户困在登录页的问题
- 修复 139 登录页渲染进程崩溃后无上限重载的死循环问题
- 修复迅雷登录同一条错误同时以 Snackbar 与内联红字重复显示的问题
- 修复崩溃页不跟随应用内深色设置（系统浅色 + 应用内深色时闪白）以及未消费系统栏 insets 的问题
- 修复自定义主题色（种子色）实际不生效的问题：miuix 仅在 Monet 模式下消费 keyColor，自定义种子色改为走 Monet 分支
- 修复首启引导页在 LaunchedEffect 中异步置位导致启动瞬间闪现主界面的问题
- 修复引导页使用固定内边距与固定按钮高度导致系统栏遮挡、系统字体放大时文字裁切的问题
- 修复底栏降级链测试断言了不可达状态的问题，并补充 API < 33 的真实降级路径断言
- 修复 Toast 提示被底部悬浮底栏遮挡的问题，在悬浮底栏模式下精确注入 88dp 底部避让间距
- 修复网盘页面及云盘文件列表下拉刷新指示器位置偏顶被顶栏遮挡的问题，补齐 contentPadding 与 topAppBarScrollBehavior 联动
- 修复设置页选项被悬浮底栏遮挡的问题，在全局 LocalScaffoldPadding 中计算悬浮工具栏避让高度，确保末尾选项完整露显
- 修复下载管理页面右下角悬浮添加按钮 (FAB) 被底栏遮挡的问题，使其准确悬浮于底栏之上
- 修复设置页通知栏下载进度开关因取反赋值导致的状态反跳问题，直接绑定新状态
- 修复下载管理页批量操作栏在外层定位导致被 TopAppBar 遮挡的问题，统一内嵌至列表顶部并对齐内边距
- 修复轻点指示灯胶囊时同一次操作连震两下的问题：震动统一收敛到外层单次派发，底栏内部不再触发
- 修复悬浮底栏的羽化雾带露在底栏上方、看起来像多出一层灰雾的问题：雾带改为压在底栏之下（上沿与底栏上沿齐平、向下渐浓），底栏上方不再有可见雾带
- 修复蓝奏文件夹分享里的文件下载必然报「解析失败」：文件夹落地页既没有 fileId 也不给下载参数，改为把条目自带的完整地址存进 fidToken、二次落地成员自己的分享页再取参；顺带修 acw_sc__v2 重放被自己判成循环跳转、下载参数改从 `data:{action:'downprocess'}` 对象里取、文件夹分页补退避与 zt=4 独立重试
- 修复光鸭登录失败却提示「登录成功」：账号密码与短信登录的 ViewModel 只看 `Result.isSuccess` 清标记、随后无条件返回 true，而仓库层登录失败是 `Result.failure`（不抛异常）；改为按 Result 分流，失败时把仓库文案原样回给登录页
- 修复光鸭分享目录翻页只出第一页（服务端可以不返回 hasMore）、短信验证码绑定的设备与发码设备不一致、访问令牌过期后长时间浏览取链报「需转存或受限」：翻页改三级判定（hasMore → total/游标 → 本页满 100），发码记下设备并在验码时沿用，令牌每次列目录与取链重取
- 修复蓝奏云 lanzn.com 新域名被判「不支持」（#197）：`ShareLinkParser` 与 `LanzouConstants` 的域名族同时补 lanzn（两处必须一致，否则出现「认得出 shareId 却判不是蓝奏」），深链清单 alias 一并补上
- 修复下载文件名归一化（#215）：`x.apk (1)` 的冲突序号被顶到末尾导致安装器判「无法打开」，改为把 1 至 3 位序号挪回扩展名之前；`x.md.txt` 这类叠在文本扩展名后的 `.txt` 去掉（内层走白名单），其余形态原样返回
- 修复迅雷短信验证通过却拿不到登录态：`captcha/init` 的 meta.user_id 取的是实例缓存的 currentUserId（从 access_token 解出），首次登录为空只能拿到降级 captcha_token；改为由登录流程把 v3/login、v3/smslogin 响应里的 userID 显式传入，缓存值仅作兜底
- 修复百度个人盘「文件列表加载不出来」：旧请求把网页参数与 App UA 混在一起又没带 channel，被百度按「不是同一类客户端」拒绝（errno=2/-6），且非 0 errno 被当成空目录吞掉；改为 App 通道优先、网页通道兜底，两通道都失败时把 errno 抛到列表页显示
- 修复从在线预览返回文件列表被拉回顶部：列表页无条件 `scrollToItem(… ?: 0)` 把 `rememberSaveable` 恢复的位置又抹掉，改用 appliedDirKey 标记「这个目录已应用过一次」；账号列表的 `LazyListState` 提升到 `DriveScreen` 层，从网盘页返回不再回顶
- 修复九个平台账号弹窗（三个点）在横屏等高度不足时无法上下滑动：`verticalScroll` 原来只在「展开全部」时挂载，改为无条件挂载，`fillMaxHeight()` 仍只在展开时给
- 修复切换应用语言后底部导航与「安全提示」弹窗仍显示旧语言、需杀进程才能刷新的问题，改按当前语言实时渲染
- 修复账号默认昵称把当时语言写进数据库、切换语言后仍显示旧默认名的问题：库内不再保存默认名，展示时按当前语言回退，并对已写入的旧默认名做识别
- 修复数量类文案（文件数、线程数、已选条数）不随语言单复数变化的问题，改用复数资源
- 恢复系统预测性返回动画：登录页、收藏页、公告页、在线预览、关于 / 主题 / 语言 / 链接打开 / 多账号下载等整页界面改为由导航框架管理，手势返回时可见目标页预览、松手才完成，不再被页面自建的返回拦截吞掉；保存中的登录页仍禁止返回
- 修复从关于页「预览引导」进入引导页后按返回直接退出应用的问题，改为返回主页

### 新增
- 全应用多语言支持：简体中文、繁体中文、English、日本語、Français 五种语言，设置页可随时切换并立即落盘生效，界面文案、通知、数据层错误提示与崩溃页随切换即时刷新；非 Composable 场景经 `AppStrings` 取当前应用内语言，不跟随系统语言
- 更新弹窗改版为 Miuix/HyperOS 规范版式：单行版本摘要（当前 → 最新 · 发布日期）、Markdown 更新说明视口（12 行折叠 + 240dp 限高 + 上下 40dp 羽化），以及随下载态切换的底部按钮栏
- 下载失败时弹窗仍保留镜像站下载入口与重试主按钮，不必到下载页自行重试
- 新增 MarkdownText 富文本渲染组件（标题/列表/分隔线/行内加粗与代码），用于更新说明
- 更新说明中的 `[文字](链接)` 恢复为可点击超链接，Release 正文里的 Releases / 网盘地址不再需要手动复制
- 新增 ui/util/FileOpeners.kt：打开文件与安装 APK 的公共出口，下载页与更新弹窗共用
- 主题与外观页新增「AMOLED 纯黑」开关与当前主题实时预览卡片
- SettingsRepository 新增设置写入版本号，主题等设置经任意入口写入后都能即时刷新
- 接入 MIUIX 沉浸式顶部渐变毛玻璃组件 `BlurredBar`，主页、关于、书签、主题、支持开发各页面顶栏支持随滚动平滑淡入及 DstIn 渐变边缘过渡
- 设置页补充「通用直链 / 手动添加」并发线程配置项，完善网盘并发下载配置覆盖面
- 个人盘上传：网盘页顶栏「+」→「上传文件」支持从系统文件选择器多选上传到当前目录，十家网盘各走自家协议（秒传 + OSS V1 / S3 V4 签名直传 / 七牛分片），带进度弹窗与中途取消，完成后刷新列表
- 在线预览：网盘页与分享页的图片、视频、音频、文本文件可直接在应用内查看，取链沿用下载那条链路（同一份 Cookie / Referer / UA），不再「想看一张图先下完再用相册打开」
- 列表缩略图（主题与外观 → 列表缩略图，默认开）：图片文件的行首图标换成小图，地址与取图请求头由列表接口一并产出；账号 Cookie 只在自家域名下发，123 按 `trade_key` 规则拼出缩略图变体；关掉后一个取图请求都不发
- 新建文件夹：网盘页「+」菜单可在当前目录创建目录
- 账号页排序与隐藏（顶栏「排序」）：上移 / 下移调整十家网盘与 GitHub 的先后顺序、改动即时落盘、支持恢复默认；「隐藏未登录」开启后列表只保留已登录项并在尾部提示已隐藏数量
- 139 网盘口令解析（#231）：粘贴 139 云盘口令可直接解析，请求随带上报设备信息
- GitHub Token 弹窗新增「从 GitHub 获取 Token」直达链接（#232）：用系统浏览器打开已预填 public_repo 权限的创建页，没有可用浏览器时退化为复制链接
- 视频解析结果补「复制文案」入口，媒体行新增「仅下载音频」（抽音轨为 m4a）
- 百度登录前置提示补「我已阅读并了解上述风险」复选框：未勾选时「继续」不可点、弹窗不可点外部关闭，正文明示两类「看起来像软件故障、实际是风控」的表现

### 优化
- 悬浮底栏宽度改为按内容自适应：删除 320dp 下限与挂载处的 `fillMaxWidth`，胶囊不再铺满屏宽（此前手机上是「屏宽 - 48dp」，被横向拉长）；4 个 Tab 时栏宽约 296dp（约屏宽 69%，槽位最小宽度 72dp）并随文案 / 字号自然撑宽，540dp 上限仅作兜底
- 建立 Android Lint 静态分析基线并纳入 CI：首跑暴露的 6 处 error 逐一处置（补 `@OptIn`、修正误导性缩进、`KeyStoreException` 判定补 API 33 守卫、受限 API 与权限误报精确压制并注明理由）；有意决策项（登录 WebView 启用 JS、不加 `<queries>`、Gopeed 运行时加载内核等）在 `app/lint.xml` 永久豁免，存量 warning 锁进 `lint-baseline.xml`，CI 的 `lintDebug` 只拦新增问题
- Kotlin 编译警告从 29 条清零（仅存 1 条工具链过渡期已知项）：迁移 AutoMirrored 图标 6 处、`versionCode` 改用 `PackageInfoCompat`、清理冗余安全调用 / 非空断言 / Elvis 死分支、补 `@OptIn` 与覆写弃用标注
- 依赖坐标全部收口进 version catalog：lifecycle 三件套统一 2.9.2（此前 runtime 与 viewmodel 版本漂移），okhttp / junit / androidx.test / navigationevent / kotlin-stdlib 约束一并纳入
- Gradle wrapper 切换官方发行源并锁定 sha256（此前走腾讯镜像且无完整性校验，海外 CI 拉取慢且不可验证）
- 仓库卫生：移除误提交的 AndroidIDE 工作区文件（workspace.json，含设备绝对路径）与模板遗留的启动图标 / 备份规则资源，`.gitignore` 补充 AndroidIDE Python 运行时目录，新增 `.editorconfig` 固化基础格式
- Miuix 组件库升级至 0.9.4，下拉刷新与导航栏等组件行为随上游对齐
- 解析页「收藏」入口由纯图标改为带文字按钮，不再需要用户猜书签图标的含义
- 登录失败提示不再抛 Cookie 字段名（__pus= / BDUSS= / Os_SSo_Sid= 等），改为「未检测到登录状态，请先在网页中完成登录」；字段名保留在手动填写弹窗与登录教程里
- 「忽略此版本」后给出可撤销提示条：全局 Snackbar 支持动作按钮，带动作时停留时间自动延长
- 删除 4 个无引用的组件文件（AppStateView / CollapsibleText / PlaceholderScreen / AccessibilityExt，约 500 行死代码）
- 更新弹窗内直接展示下载进度与「安装更新」入口，不再把用户甩到下载页自己找安装包；「检查更新」收敛为主页面单一弹窗，设置页不再维护第二份更新状态
- 更新弹窗适配横屏 / 矮视口：说明区独立滚动（折叠态 12 行 + 240dp 限高），主按钮固定在说明区下方不再被超长日志挤出视口
- 字节数与速率格式化收敛为 util/ByteFormat，替换更新弹窗与下载页各自的重复实现并补单元测试
- 全局提示条迁移到 miuix-ui 原生 SnackbarHost / Snackbar：支持上滑关闭、外观与系统 HyperOS 提示条一致，同时移除最后一处 Material3 UI 组件与自绘 Toast 材质
- 引导页「已展示」标记与「已忽略版本号」收敛到 SettingsRepository（含旧 yunx_prefs 值的一次性迁移），不再有游离于设置仓储之外的 SharedPreferences 读写
- 转存抽屉与目录选择器残留的 Material3 Surface / CircularProgressIndicator / Icon 全部替换为 Miuix 对应组件
- 搜索过滤下沉到默认调度器并做 120ms 防抖，避免云盘大目录在组合期同步过滤造成输入掉帧
- 下载页任务分组改为随任务列表记忆化计算，避免每 250ms 一次的速度统计刷新触发全量 filter/groupBy
- 云盘 / 下载 / 收藏 / 分享详情列表补齐 LazyColumn contentType，混排列表只复用同类型 slot
- 移除文件列表每行常驻的 marquee 动画（长目录滚动时全部行持续重绘），改为单行省略
- 云盘目录滚动位置恢复增加下标钳制，避免开启搜索后列表变短导致越界
- 宽屏判定由 orientation 改为 screenWidthDp ≥ 600，平板竖屏与折叠屏展开态也能正确切换侧边导航栏
- 统一触摸目标下限 48dp（主题筛选胶囊、FAB 菜单项、分享详情与下载列表图标按钮）
- 下载直链弹窗新增显式「复制链接」按钮，长按复制不再是唯一入口
- 悬浮底栏的内容避让改为按 Scaffold 实际预留量补差额，避免重复预留出一大块空白
- 多选操作栏危险操作改用显式标记而非文案判断，遮罩层不再产生无名语义节点
- 设置页统一外边距与卡片间距常量、补充「仅对新建任务生效」说明、滑块改为松手才落盘、设置行改用官方 Preference 组件
- 启用预测性返回（enableOnBackInvokedCallback）
- 升级全局 Toast 为现代 Miuix / HyperOS 风格半透明超椭圆悬浮胶囊 (`AppToast` 与 `AppSnackbarHost`)，自适应内容居中排版并增加柔和投影与微光描边，全面替换老旧直角 Material 3 Snackbar
- 优化各二级页面（书签、主题、关于、支持开发）内边距消费与滚动穿透顺序，适配沉浸式渐变顶栏

- 同步上游 v1.3.1（CYQawa/YunX）的五个提交：#233 个人盘上传 / 列表缩略图 / 在线预览 / 账号页排序、#231 139 网盘口令、#232 GitHub Token 直达链接、#229 蓝奏文件夹分享与光鸭登录、#228 蓝奏新域名与下载文件名归一化；本地 Miuix 重构与上游功能逐文件融合，冲突一律按「本地 UI 骨架 + 上游功能增量」消解

### 重构
- 重写底部导航栏挂载方式（对齐 pixez compose-miuix 的写法）：底栏不再占 Miuix `Scaffold` 的 `bottomBar` / `floatingToolbar` 槽，改为内容 Box 的兄弟节点叠放，系统栏 inset / 左右边距 / 宽度上限改由底栏组件自带外壳负责；内容避让从「实测栏高回传 + 补差额」改为固定常量，并删除羽化雾带（`FadeEdgeMask`）
- 液态玻璃底栏渲染实现整体移植 pixez-flutter-MIUIX：拆分为外壳 / 离屏高亮层 / 透镜滑块三层子组件，透镜折射、自带内阴影、饱和度增强与双重背景采样随实现一并带入，交互与三态降级链路保持一致
- 液态玻璃底栏：外壳空白点击改为无语义手势层、滑块阴影随按压出现、支持多指接续拖动、深色下开启噪点抑制、删除死代码、补充 shader 来源与限制说明
- 液态玻璃透镜四角半径改为按当前形状解析：支持任意圆角形状并处理 LTR，按短边一半封顶，解析不到时跳过折射；着色器补尺寸守卫与数值钳制，避免 0 尺寸、除零与色散越界
- 陀螺仪重力来源改用 miuix-blur 官方 rememberDeviceTilt（自带生命周期注销与平滑），删除自研传感器监听实现
- 登录页 WebView 统一抽成工厂（关闭文件访问、混合内容策略、第三方 Cookie、错误/超时回调、可选域名白名单）
- 重构液态玻璃底栏渲染管线：离屏高亮层补齐玻璃折射通道（修复滑块采到原始页面内容、双重折射层次丢失），滑块改用原生 innerShadow 离屏层实现凹陷感，外壳改用 dropShadow 柔和投影
- 底栏交互对齐生产实现：补充 selectableGroup 单选语义、遥控器/外键 Enter 与空格激活、触觉反馈、拖拽速度形变下沉到 Draw 阶段读取（消除拖拽期逐帧重组）、原地轻点当前 Tab 也可触发选中
- 触摸聚光点改为跟随滑块几何中心并绘制在内容之下，抬手回落到手势起点
- 接入 miuix-blur-android 官方模块，构建原生 Backdrop 背景模糊采样与 AGSL SDF 圆角矩形透镜折射、色散彩虹晕管线
- 重构液态玻璃底栏为双重背景采样架构 (CombinedBackdrop)，实现离屏高亮 Tab 透镜折射穿透与三态平滑降级
- 优化传感器生命周期管理，在应用后台自动注销重力监听；消除 Composition 阶段状态解包引发的高频重组风暴
- 修复交互聚光点物理触控坐标映射与 Tab 无障碍语义适配
- 重构悬浮底栏为生产级物理液态玻璃 (Liquid Glass Floating Bottom Bar)，集成弹簧阻尼拖拽手感、流体速度形变、陀螺仪 3° 量化重力高光、触摸聚光点与三态平滑降级
- 全面迁移 UI 组件体系至 Miuix (HyperOS Compose)，彻底清退废弃 Material 3 组件
- 悬浮底栏切换为 Miuix 官方 FloatingNavigationBar 与 FloatingNavigationBarItem，清理手写伪三态逻辑
- 抽离通用云盘文件浏览模板骨架 CloudDriveScaffold 与 CloudFileSheets，统一 6 大网盘列表与操作抽屉
- 收敛双主题系统，MD3 ColorScheme 直接由 MiuixTheme 映射，消除冗余 SchemeTonalSpot 计算与符号混淆
- 彻底清理 top.yukonga.miuix.kmp 伪命名空间垫片代码，规范迁移自研组件至 com.yunx.app.ui.components
- 主屏幕集成 Miuix 官方悬浮胶囊导航栏与自适应 NavigationRail，接入 Miuix 官方顶栏滚动折叠联动
- 重构设置页为 Miuix 卡片化列表，接入 SwitchPreference、ArrowPreference 与 SliderPreference
- 迁移各网盘文件管理页面为 Miuix 物理阻尼 PullToRefresh 下拉刷新与 BreadcrumbBar 面包屑路径条
- 迁移多选操作栏为 Miuix 胶囊悬浮工具栏 FloatingToolbar
- 统一重构所有网盘登录页面、解析模块、下载模块及业务弹窗为 Miuix WindowDialog 与 WindowBottomSheet 规范组件
- 清理 miuix-blur 与 miuix-nav 冗余依赖，移除 uses-sdk overrideLibrary 冲突规避配置与 AAR 禁用选项
