# Divers-Terminal：项目上下文与开发记录

> 最后更新：2026-09-14
> 当前版本：Android `2.4.0`（`versionCode = 11`）
> 当前状态：项目名、应用显示名、交付文件名和 Android 包名已统一为 `Divers-Terminal` / `com.diversterminal.superearth`；默认区域滑动手势；支持方向键、区域滑动与全屏滑动三种输入方式；左侧目录具备惯性滚动和可按住拖拽的快速滚动条

## 新对话接手说明

这是本项目面向开发者和 AI 的首要上下文文档。新开开发对话时，应先让 AI
完整阅读本文件，再读取与本次任务相关的源码。

建议在新对话中直接使用：

```text
请先完整阅读仓库根目录的 PROJECT_CONTEXT.md 和 AGENTS.md，
根据其中的当前状态继续开发。完成改动和验证后，必须同步更新
PROJECT_CONTEXT.md 的“当前开发状态”“已知问题/限制”和“开发日志”。
```

后续每次发生代码、资源、构建配置、测试、交付物或产品行为变化，都必须在同一轮
开发中更新本文件。仅讨论方案且未修改项目时，不需要增加开发日志。

## 1. 项目背景

《绝地潜兵 2》中，玩家通过输入方向指令呼叫“战略配备”。社区中已有不少实体
DIY 终端，用机械按键模拟手搓指令的体验。本项目将这种体验实现为 Android
手机应用，让用户无需额外硬件即可：

- 浏览游戏中的战略配备及其完整方向指令；
- 选择指定项目进行目标训练；
- 不选择项目，直接输入指令并实时缩小候选范围；
- 使用屏幕方向键或滑动手势模拟原作操作；
- 获得启动动画、音效、振动和中英文呼叫播报反馈。

项目定位为离线、横屏、沉浸式的非商业粉丝工具，与 Arrowhead Game Studios
或 Sony Interactive Entertainment 无隶属或授权关系。素材来源及授权说明见
[`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md)。

## 2. 已确认的产品需求

### 2.1 主界面

- 强制横屏、全屏沉浸模式并保持屏幕常亮。
- 左侧约占屏幕 `25.5%`，为可纵向滑动的战略配备列表。
- 右侧约占屏幕 `74.5%`，为状态显示、指令输入和候选展示区域。
- 整体采用黑色、暗灰和超级地球黄的军用终端视觉，并叠加扫描线效果。

### 2.2 目标训练模式

- 点击左侧条目进入目标训练。
- 右侧显示项目图标、中英文名称和完整指令。
- 输入正确方向时逐步推进；输入错误会清空本轮输入并提供错误反馈。
- 完成完整指令后显示成功状态、播放成功音效和对应呼叫播报。
- 再次点击同一条目可取消选择，回到自由匹配模式。

### 2.3 自由指令匹配

- 未选择条目时可以直接输入任意方向序列。
- 右侧实时显示当前输入以及所有能匹配此前缀的战略配备。
- 候选区最多直接展示 12 项；更多候选以“另有 N 项候选”提示。
- 当输入完整匹配某项指令时触发部署成功。
- 当不存在候选时立即判错并清空输入。

### 2.4 输入、设置与反馈

- 初次安装默认使用区域滑动手势；可在设置中循环切换区域滑动、全屏滑动和屏幕方向键。
- 全屏滑动与区域滑动的方向识别一致，但不绘制“在此区域滑动”框体，右侧的状态、目标和候选内容会扩展到整个操作区。
- 系统返回键打开终端菜单，而不是立即退出应用。
- 设置项包括：
  - 方向键/手势输入；
  - 中文/英文界面；
  - 中文/英文呼叫语音；
  - 四种潜兵原作声线；
  - 音效开关；
  - 振动开关；
  - 重播启动序列；
  - 退出终端。
- 设置使用 `SharedPreferences` 持久化。
- 应用完全离线，仅申请 `android.permission.VIBRATE` 权限。

## 3. 当前开发状态

### 3.1 已完成

- [x] 原生 Android 单应用工程和 Gradle 构建配置。
- [x] 自定义 Canvas 横屏终端界面。
- [x] 约 1/4 左侧列表与约 3/4 右侧操作区。
- [x] 目标训练与自由前缀匹配两种模式。
- [x] 屏幕方向键和滑动手势。
- [x] 初次安装默认区域滑动手势，并支持无框体的全屏滑动手势。
- [x] 重新设计并加大间距的屏幕方向键；带成功动画的项目不再叠加静态图标闪烁。
- [x] 中英文界面和中英文离线呼叫播报。
- [x] 输入、成功、错误、启动音效和振动反馈。
- [x] 启动动画、终端菜单和设置持久化。
- [x] 108 项完整战略配备目录。
- [x] 108 个战略配备图标。
- [x] 216 条离线呼叫音频（每项中文、英文各一条）。
- [x] 197 条精选原作音频：潜兵、调度员、飞鹰驾驶员和战备专属媒体。
- [x] “潜兵请求 → 调度/驾驶员回应 → 战备媒体”顺序播放队列。
- [x] 中英文各四种潜兵声线选择及菜单试听。
- [x] 按战略配备类型与具体项目映射的原声音频配置。
- [x] 原作音频确定性导入脚本和可审计资源清单。
- [x] 50 项战略配备的离线成功授权动画及可审计导入清单（49 项 SVG/CSS/JS 页面、1 项 GIF 封装 HTML 页面）。
- [x] 成功授权时在原图标区域播放一次动画，并按页面声明时长与实时播放倍率完整播放一轮。
- [x] 成功页等待“WebView 实际动画完成回调”和“调度台/飞鹰回应播放完毕”两个条件；
  动画先结束时显示静态图标，任何固定倒计时都不能提前截断动画。
- [x] 自由匹配完成后原子清空已完成输入，回退时不再短暂显示“匹配中的战略配备”。
- [x] 战备长媒体在安全时限前淡出；已修复轨道激光持续光束在 8.5 秒处硬切的问题。
- [x] 目录同步、图标生成和语音生成脚本。
- [x] 数据完整性与前缀匹配单元测试。
- [x] Android 16 模拟器安装、长列表、目标训练和自由匹配验收。
- [x] 左侧目录内容区惯性滚动、滚动轨道点击跳转，以及按住拖拽滑块快速定位。
- [x] 飞鹰 500kg 炸弹的 7.16 秒成功动画。
- [x] 项目名、应用显示名、运行时顶栏、Android 包名、源码包路径和交付文件名已统一为 `Divers-Terminal`。
- [x] `2.0.0` APK 与源码交付包。

### 3.2 当前目录统计

截至 2026-07-23，目录共 108 项：

| 应用分类 | 数量 | 包含内容 |
| --- | ---: | --- |
| `GENERAL` | 18 | 舰船、通用、任务与目标指令 |
| `ORBITAL` | 12 | 轨道战略配备 |
| `EAGLE` | 7 | 飞鹰战略配备 |
| `SUPPORT` | 45 | 支援武器与背包 |
| `DEFENSE` | 18 | 阵地与哨戒设施 |
| `VEHICLE` | 8 | 外骨骼、快速侦察载具与坦克 |

数据来源为 Helldivers Wiki 的
[Stratagems](https://helldivers.wiki.gg/wiki/Stratagems) 页面及 Cargo API。
本次审计快照位于
[`app/src/main/assets/stratagem_catalog.json`](app/src/main/assets/stratagem_catalog.json)。

### 3.3 最近一次验收结果

- v2.3.1 项目重命名验证命令成功：

  ```powershell
  .\gradlew.bat testDebugUnitTest lintDebug assembleDebug --no-daemon --console=plain
  ```

- 单元测试、Lint 和 Debug APK 打包均通过；Kotlin 编译仅报告既有的
  `setDecorFitsSystemWindows` 弃用提示。应用显示名为 `Divers-Terminal`，
  `namespace/applicationId` 为 `com.diversterminal.superearth`，源码和测试包路径已移动到
  `app/src/*/java/com/diversterminal/superearth`。

- v2.3.0 完整构建命令成功：

  ```powershell
  .\gradlew.bat testDebugUnitTest lintDebug assembleDebug --no-daemon --console=plain
  ```

- 单元测试：14 项通过，0 失败，0 错误；Lint：0 错误。Kotlin 编译仅报告既有的
  `setDecorFitsSystemWindows` 弃用提示。
- Android 16 模拟器在清除应用数据后启动，状态栏显示 `INPUT: GESTURE`，确认初次安装默认
  为区域滑动手势。终端菜单可依次循环“滑动手势 → 全屏滑动手势 → 屏幕方向键”。
- 全屏滑动模式未绘制区域边框，目标、候选和输入序列居中扩展至整个右侧操作区；在旧区域
  边框之外完成向右滑动后，实际录入了方向并显示 14 个候选。新方向键以倒角独立按键呈现，
  按键间距增至 22dp；三种布局截图见
  [`v2.3.0-default-gesture.png`](artifacts/screenshots/v2.3.0-default-gesture.png)、
  [`v2.3.0-full-screen-gesture.png`](artifacts/screenshots/v2.3.0-full-screen-gesture.png)、
  [`v2.3.0-full-screen-swipe-input.png`](artifacts/screenshots/v2.3.0-full-screen-swipe-input.png)
  与 [`v2.3.0-dpad.png`](artifacts/screenshots/v2.3.0-dpad.png)。

- v2.2.4 完整构建命令成功：

  ```powershell
  .\gradlew.bat testDebugUnitTest lintDebug assembleDebug --no-daemon --console=plain
  ```

- 单元测试：14 项通过，0 失败，0 错误；Lint：0 错误（3 条既有布局编辑器警告）。
- 审计确认 9 个动画页面均声明 `DURATION` 和运行倍率；此前清单仅记录基础时长，
  但多数页面默认以 `0.45×` 播放。例如 `reinforce` 基础时长 2000ms，实际一轮约
  4444ms，旧逻辑会在 2000ms 提前隐藏。
- 运行时不再从 `loadUrl` 调用时刻按清单固定倒计时，而是在页面完成加载和初始化后，
  读取页面自己的 `DURATION / 当前倍率`，完整等待一轮并经 JavaScript 桥回调后再隐藏。
  该方案同时覆盖有限 CSS 动画、无限 CSS 循环的一整轮以及 `requestAnimationFrame` 动画。
- Android 16 模拟器实际完成未选中目标的增援指令：旧截止点之后成功页仍保留动画，
  完整一轮结束后直接回到自由输入页。截图见
  [`v2.2.4-reinforce-after-old-cutoff.png`](artifacts/screenshots/v2.2.4-reinforce-after-old-cutoff.png)
  与 [`v2.2.4-reinforce-completed.png`](artifacts/screenshots/v2.2.4-reinforce-completed.png)。
- 另对纯 `requestAnimationFrame` 的 A/MG-43 和无限 CSS 循环的轨道激光完成冒烟测试，
  两者均在完整一轮后正常退出且未卡住；结束截图见
  [`v2.2.4-mg43-completed.png`](artifacts/screenshots/v2.2.4-mg43-completed.png) 与
  [`v2.2.4-orbital-laser-cycle-completed.png`](artifacts/screenshots/v2.2.4-orbital-laser-cycle-completed.png)。

- v2.2.3 完整构建命令成功：

  ```powershell
  .\gradlew.bat testDebugUnitTest lintDebug assembleDebug --no-daemon --console=plain
  ```

- 单元测试：13 项通过，0 失败，0 错误；Lint：0 错误（4 条既有布局编辑器警告）。
- 新增成功页时序单元测试，覆盖“调度回应先结束仍等待动画”和“短动画后仍等待回应”。
- 已审计轨道激光打包媒体：同名声音库 `289082718.ogg`、时长 33.609 秒；应用仍按
  8.5 秒安全上限播放，但会在最后 450 毫秒平滑淡出，避免硬切。
- Android 16 模拟器已安装并实际完成未选中目标的轨道激光指令：3.1 秒时成功页仍显示
  静态轨道激光图标（动画已结束、正在等待回应），其后直接回到“直接输入任意战略配备指令”。
  截图见 [`v2.2.3-orbital-laser-success-hold.png`](artifacts/screenshots/v2.2.3-orbital-laser-success-hold.png)
  与 [`v2.2.3-orbital-laser-free-input.png`](artifacts/screenshots/v2.2.3-orbital-laser-free-input.png)。

- v2.2.2 完整构建命令成功：

  ```powershell
  .\gradlew.bat testDebugUnitTest lintDebug assembleDebug --no-daemon --console=plain
  ```

- 单元测试：11 项通过，0 失败，0 错误；Lint：0 问题。
- APK 内含 9 个 `assets/animations/*.html` 离线动画资源；包版本为
  `versionCode=6`、`versionName=2.2.2`，APK Signature Scheme v2 验证通过。
- 真机验收：已通过 `adb -s T4P7DIZPOJFQQGBI install -r` 安装；完成 NUX-223
  地狱火炸弹完整方向指令后，成功页面显示动画释放帧（四角白色闪光），证明
  WebView 已实际播放本地动画资源。截图位于
  [`artifacts/screenshots/animation-v2.2.2-hellbomb.png`](artifacts/screenshots/animation-v2.2.2-hellbomb.png)。

- v2.1.0 完整构建命令成功：

  ```powershell
  .\gradlew.bat clean testDebugUnitTest lintDebug assembleDebug
  ```

- 单元测试：9 项通过，0 失败，0 错误。
- Lint：0 错误；2 条 `IconDuplicates` 警告，属于原始资料共用图标。
- APK 内资源：108 个 PNG 图标、216 条后备 `callout_*.ogg`、197 条
  `og_*.ogg` 原作音频；197 条原声均通过 FFprobe Vorbis 解码检查。
- APK 签名：Android APK Signature Scheme v2 验证通过。
- SDK：`minSdk 29`、`targetSdk 36`、`compileSdk 36`。
- 运行验收：Android 16 模拟器启动正常；系统返回键可打开八项终端菜单；
  四种潜兵声线行显示与试听正常。
- 飞鹰机枪扫射：实际依次创建潜兵、驾驶员、专属媒体三个播放器，专属媒体约
  6.6 秒，无崩溃或解码错误。
- 轨道激光：实际依次创建潜兵、调度员、激光媒体三个播放器；长媒体在 8.5 秒
  上限安全停止，无崩溃或解码错误。

### 3.4 当前交付物

- APK（v2.4.0 GitHub Release，可直接安装）：
  [`artifacts/deliverables/Divers-Terminal-v2.4.0-release.apk`](artifacts/deliverables/Divers-Terminal-v2.4.0-release.apk)
  下载：<https://github.com/Delusion-Create/Divers-Terminal/releases/download/v2.4.0/Divers-Terminal-v2.4.0-release.apk>
- APK SHA-256：
  `DEBB93804402C952CCD6CEFF646032A6F362B45E7364616E8EA282435D6F6160`
- APK：
  [`artifacts/deliverables/Divers-Terminal-v2.4.0.apk`](artifacts/deliverables/Divers-Terminal-v2.4.0.apk)
- APK SHA-256：
  `7E92EFE4D2B3A25B6193C2A0167704CD30A724A6A1C1D95D94E9C3AC7182AEA8`
- APK：
  [`artifacts/deliverables/Divers-Terminal-v2.3.1.apk`](artifacts/deliverables/Divers-Terminal-v2.3.1.apk)
- APK SHA-256：
  `68B5947CB43CC51643406CE2496E59ECC9CBE8742BC6C46E34469BEF1E581271`
- APK：
  [`artifacts/deliverables/Divers-Terminal-v2.3.0.apk`](artifacts/deliverables/Divers-Terminal-v2.3.0.apk)
- APK SHA-256：
  `48B2BDD056D16BDCECC197DC6EB4941E7C940EF281A1BB04950A5B49A0A41C7E`
- APK：
  [`artifacts/deliverables/Divers-Terminal-v2.2.4.apk`](artifacts/deliverables/Divers-Terminal-v2.2.4.apk)
- APK SHA-256：
  `B2081E246ADEE41DA2D67302C7F5A11F6A7E2A26855058169F7698A1C906A282`
- APK：
  [`artifacts/deliverables/Divers-Terminal-v2.2.3.apk`](artifacts/deliverables/Divers-Terminal-v2.2.3.apk)
- APK SHA-256：
  `78571AA88B07EE88118C82BE0E4E17608D6F7E61736E83997B0F3138DBB1A040`
- APK：
  [`artifacts/deliverables/Divers-Terminal-v2.2.2.apk`](artifacts/deliverables/Divers-Terminal-v2.2.2.apk)
- APK SHA-256：
  `D91C49A159714AA9E31D209EC04A8614FA9467A77556EFE274BE9C2BA3832799`
- 构建输出：
  [`app/build/outputs/apk/debug/app-debug.apk`](app/build/outputs/apk/debug/app-debug.apk)
- APK：
  [`artifacts/deliverables/Divers-Terminal-v2.1.0.apk`](artifacts/deliverables/Divers-Terminal-v2.1.0.apk)
- 源码包：
  [`artifacts/deliverables/Divers-Terminal-v2.1.0-source.zip`](artifacts/deliverables/Divers-Terminal-v2.1.0-source.zip)
- APK SHA-256：
  `4783EDDB08C04BA1D145735E912A611B2E22C72D45F143BDC140FC2EBAD9EEF6`
- 主要验收截图：
  [`artifacts/screenshots/audio-menu-v2.1.png`](artifacts/screenshots/audio-menu-v2.1.png)

交付 APK 使用 Android 调试证书签名，适合个人侧载，不可直接作为应用商店正式包。

## 4. 技术方案与架构

### 4.1 技术栈

- Kotlin `1.9.22`
- Android Gradle Plugin `8.2.1`
- Java/JVM 17
- 原生 Android `Activity + View + Canvas`
- JUnit 4
- Node.js 同步脚本
- `sharp` 图像转换
- PowerShell、Windows `System.Speech` 和 FFmpeg 语音生成

项目没有使用 Jetpack Compose、XML 布局、网络框架或数据库。

### 4.2 运行时结构

| 文件 | 职责 |
| --- | --- |
| `MainActivity.kt` | 创建终端 View、强制横屏沉浸、保持常亮、映射返回键 |
| `TerminalView.kt` | 所有界面绘制、触摸输入、列表滚动、菜单和状态机 |
| `TerminalSettings.kt` | 使用 `SharedPreferences` 保存设置 |
| `AudioFeedback.kt` | SoundPool、顺序 MediaPlayer 队列、TTS 回退和振动 |
| `audio/StratagemAudioProfile.kt` | 108 项请求类别、调度回应、驾驶员和媒体映射 |
| `Stratagem.kt` | 战略配备与分类模型 |
| `Direction.kt` | 上、下、左、右方向模型 |
| `StratagemMatcher.kt` | 前缀匹配与完整匹配 |
| `StratagemRepository.kt` | 编译期使用的 108 项 Kotlin 数据；由脚本生成 |

`TerminalView` 是当前最大的核心文件。修改布局、状态显示、候选数量或触控区域时，
应重点验证不同横屏分辨率下的坐标计算和字体适配。

### 4.3 数据与资源生成链路

```text
Helldivers Wiki Cargo API
        │
        ▼
tools/sync-stratagems.cjs
        ├── StratagemRepository.kt
        ├── stratagem_catalog.json
        └── drawable-nodpi/*.png
                         │
                         ▼
             tools/generate-callouts.ps1
                         │
                         └── raw/callout_*_{zh,en}.ogg

用户本机游戏只读提取区
        │
        ▼
tools/import-original-audio.ps1
        ├── raw/og_*.ogg
        └── assets/original_audio_manifest.json

用户准备的本地战略配备动画
        │
        ▼
tools/import-stratagem-animations.ps1
        ├── assets/animations/*.html
        └── assets/animations/manifest.json
```

重要规则：

- `StratagemRepository.kt`、目录快照和战略配备 PNG 是同步脚本的生成物。
- 更新目录时应修改 `tools/sync-stratagems.cjs` 中的翻译、分类或审计数量，
  然后整体重新生成，不要只手改 Kotlin 数据。
- 语音脚本从生成后的 Kotlin Repository 读取 ID 和名称。
- 原作音频导入脚本只从 `artifacts/audio/original-game` 选择经过映射的资源；
  不要把整个提取工作区打入 APK，也不要只手改 `og_*.ogg`。
- `original_audio_manifest.json` 记录每条打包原声的角色、资源名、源文件和大小。
- 战略配备动画源位于用户本机 `D:\A_CodeStorage\A_Lab\程序动画`；必须通过
  `tools/import-stratagem-animations.ps1` 导入，不能直接手改 `assets/animations/*.html`。
  导入清单记录源目录、原始文件 SHA-256、目标 asset 文件名和动画时长。
- 同步脚本当前明确断言目录必须为 108 项；上游目录发生变化时会主动失败，要求开发者
  重新审计总数、翻译、分类、测试和本文件。

## 5. 重要目录

```text
Divers-Terminal/
├── AGENTS.md                         # 后续 AI 必须遵守的仓库规则
├── PROJECT_CONTEXT.md                # 本文件，首要项目上下文
├── README.md                         # 面向使用者/开发者的简要说明
├── INSTALL.md                        # 侧载与操作说明
├── THIRD_PARTY_NOTICES.md            # 素材来源和免责声明
├── app/
│   ├── build.gradle.kts              # Android 版本、SDK 和依赖
│   └── src/
│       ├── main/
│       │   ├── assets/               # 可审计目录快照
│       │   ├── java/                 # Kotlin 源码
│       │   └── res/                  # 图标、音频、样式
│       └── test/                     # 单元测试
├── tools/
│   ├── sync-stratagems.cjs           # 同步目录并生成图标
│   ├── generate-callouts.ps1         # 生成中英文后备播报
│   ├── import-original-audio.ps1     # 导入精选原作分层音频
│   └── import-stratagem-animations.ps1 # 导入用户准备的成功授权动画
└── artifacts/
    ├── audio/original-game/           # 本机原作音频提取与审计工作区
    ├── deliverables/                 # APK 与源码交付包
    └── screenshots/                  # 验收截图
```

`.asset-source/`、`.investigation/` 和 `tools/node_modules/` 属于本地调研或工具缓存，
不应打入源码交付包。

## 6. 构建、运行与资源更新

### 6.1 环境要求

- Windows PowerShell
- JDK 17 或更高
- Android SDK 36
- 如需更新目录/图标：Node.js 及 `tools` 中的 `sharp` 依赖
- 如需重新生成语音：Windows 语音、FFmpeg，以及对应的中文/英文系统音色

本机 Android SDK 已安装在：

```text
C:\Users\28899\AppData\Local\Android\Sdk
```

不要把本机绝对 SDK 路径写入需要分发的 Gradle 配置；`local.properties` 保持本地使用。

### 6.2 构建与测试

```powershell
.\gradlew.bat clean testDebugUnitTest lintDebug assembleDebug
```

输出：

```text
app/build/outputs/apk/debug/app-debug.apk
```

### 6.3 安装

连接多个设备时必须显式指定目标，避免误装到真实手机：

```powershell
adb devices -l
adb -s emulator-5554 install -r app\build\outputs\apk\debug\app-debug.apk
adb -s emulator-5554 shell am start `
  -n com.diversterminal.superearth/.MainActivity
```

### 6.4 同步全部战略配备与图标

该步骤需要联网：

```powershell
node tools\sync-stratagems.cjs
```

同步完成后至少检查：

- JSON `count`、Repository 数量和 PNG 数量一致；
- 所有项目都有中文翻译、非空指令和唯一 ID；
- 分类统计是否符合最新审计；
- `StratagemRepositoryTest` 及本文件中的数量已更新。

### 6.5 重新生成离线呼叫语音

```powershell
powershell -ExecutionPolicy Bypass `
  -File tools\generate-callouts.ps1 `
  -Ffmpeg "D:\path\to\ffmpeg.exe"
```

当前脚本默认使用本机 FFmpeg 路径，换机器时应通过 `-Ffmpeg` 显式传入。
脚本依赖 `Microsoft Kangkang` 中文音色和 `Microsoft Zira Desktop` 英文音色。

### 6.6 重新导入精选原作音频

在 `artifacts/audio/original-game` 已存在本机只读提取结果时执行：

```powershell
powershell -ExecutionPolicy Bypass `
  -File tools\import-original-audio.ps1
```

脚本会先仅清理 `app/src/main/res/raw/og_*.ogg`，然后重新导入：

- 104 条潜兵原声（中英文 × 四声线 × 13 请求类别）；
- 32 条任务调度员双语回应；
- 14 条飞鹰驾驶员双语回应；
- 47 条战备媒体音效。

完成后必须核对清单数量、运行单元测试、Lint、构建，并至少实际触发一个飞鹰和一个
轨道项目。原声版权限制见 `THIRD_PARTY_NOTICES.md`。

### 6.7 重新导入战略配备成功授权动画

在用户准备的动画目录存在时执行：

```powershell
powershell -ExecutionPolicy Bypass `
  -File tools\import-stratagem-animations.ps1
```

脚本将 50 个自包含 HTML 动画页嵌入为 Android asset，并写入
`app/src/main/assets/animations/manifest.json`。清单覆盖实验目录中当前可用的
49 个 `logo_motion.html` 页面，以及飞鹰 500kg 炸弹的 GIF 封装页面；每项均按战备
ID、源文件 SHA-256、目标 asset 文件名和基础时长记录。

应用只从 `file:///android_asset/animations/` 加载这些资源；不需要网络权限。修改源动画后，
必须重新执行导入脚本、检查 manifest SHA-256、运行测试、Lint 和构建。
应用内的动画播放由完成指令主动触发，因此导入脚本会使素材的
`prefers-reduced-motion` 静态回退规则失效，避免设备 WebView 将本功能悄然降级为静态图标。

## 7. 已知问题、限制与注意事项

1. **相同指令存在任务语境歧义**  
   `Reinforcement Pods` 与 `Upload Data` 都使用
   `LEFT RIGHT UP UP UP`。当前自由输入的完整匹配使用 `firstOrNull`，
   因而会选择目录中的第一项；两项仍可从左侧列表分别进入目标训练。

2. **部分官方资料共用图标**  
   三种钻机任务共用同一图标；`Reinforcement Pods`、`SSSD Delivery` 和
   `Upload Data` 也共用同一图标，因此 Lint 会给出两组 `IconDuplicates`
   警告。这是源素材一致性，不应为了清除警告而随意制造不同图标。

3. **目录是时间快照**  
   游戏仍可能增加或调整战略配备。任何“全部项目”结论都必须注明审计日期并重新
   查询上游数据，不能长期假设总数永远是 108。

4. **素材和品牌限制**  
   当前定位为非商业粉丝作品。若要上架应用商店或商业发布，必须重新核查名称、
   图标、音频、品牌元素和第三方来源的授权，并使用专用发布密钥。

5. **当前是调试签名**  
   现有 APK 可以侧载，但没有生产签名、正式 keystore、商店清单或发布流水线。

6. **包名变更会形成新应用安装项**  
   v2.3.1 本轮将 `applicationId` 从 `com.destroyerterminal.superearth` 改为
   `com.diversterminal.superearth`。Android 会将其视为不同应用；从旧包名版本升级时，
   需要先卸载旧应用或接受新旧应用并存，旧版 `SharedPreferences` 设置不会自动迁移。

7. **无网络功能**  
   运行时不请求联网权限。不要在未确认产品需求前加入埋点、远程配置或在线同步。

8. **Git 仓库为本地初始化快照**  
   2026-07-23 已在项目根目录初始化 Git 仓库并提交当前进度。`.gitignore` 排除了
   Gradle/build 产物、本机 SDK 配置、本地调研目录、Node 依赖、原始音频拆包工作区、
   模拟器运行日志和签名密钥；交付用 APK、源码包和验收截图保留入库。

9. **原作音频仅限私人本地体验**  
   v2.1.0 APK 包含从用户自己的游戏安装中只读提取的精选原声。不得公开分发、
   售卖或随公开 APK 发布；公开发布前必须替换为获得授权或自行制作的声音。

10. **部分项目只有类别级角色回应**  
   潜兵请求覆盖全部 108 项，但原作提取库未为每个目录项目提供可确认的独立调度
   台词或媒体。当前 47 个媒体资源覆盖飞鹰、主要轨道、哨戒、雷区、护盾和背包等
   项目；其余项目仍会播放正确类别的潜兵和调度回应，不会错配未确认台词。

11. **专属媒体是声音库准确的候选片段**  
    当前媒体均来自对应 Wwise 战备库，并优先选取该库独有片段；个别声音库由多个
    距离、层次或状态片段共同组成，App 使用的是单个代表片段，尚不能完全复现游戏
    引擎在战场中实时混音的全部层次。连续时间很长的媒体（包括 33.609 秒的轨道激光
    光束循环）为避免终端反馈无限拖长，仍在 8.5 秒安全时限结束，但现在会预先淡出。

12. **动画覆盖已有成品的 50 项战略配备**
    其余 58 项仍显示带闪烁效果的静态成功图标；50 项动画在播放时不叠加该闪烁。若新增动画，
    必须同时更新导入脚本、`StratagemAnimation.kt` 的 ID/时长映射、单元测试和本文件。

13. **动画播放不遵循系统“减少动态效果”偏好**  
    战略配备动画由用户完成指令后主动触发，当前产品选择始终播放这一短时反馈。
    若后续需要更强的无障碍支持，应增加应用内“成功动画开关”，而不是依赖 WebView
    自动静态化。

14. **动画清单时长是基础时间轴，不等于墙钟播放时间**  
    多数动画页面会以 `0.45×` 等倍率播放，另有页面使用无限 CSS 循环或手写
    `requestAnimationFrame`。应用必须以页面的 `DURATION / 当前倍率` 完整等待一轮；
    不得恢复为从 `loadUrl` 时刻按 manifest `durationMs` 关闭 WebView 的旧实现。

## 8. 推荐的下一步

当前没有已批准但尚未完成的开发任务。可考虑的后续方向（需用户确认后再实施）：

- 为相同完整指令增加“多结果成功”或任务语境选择机制；
- 增加搜索、分类筛选、收藏和训练统计；
- 增加随机训练、计时、连击和错误率；
- 改善小屏手机、折叠屏和平板的响应式布局；
- 添加 UI 自动化测试和截图回归测试；
- 建立正式签名、版本发布和更新日志流程；
- 将目录数量断言改为“审计清单版本”，同时保留上游变化检测。

## 9. 后续开发的强制记录流程

每次修改项目时，开发者或 AI 必须按以下顺序执行：

1. 开始前完整阅读本文件和 `AGENTS.md`。
2. 核对与任务相关的源码、生成脚本、测试和当前交付物。
3. 实施用户已批准的变更，不顺带扩大产品范围。
4. 根据风险执行单元测试、Lint、构建、模拟器或真机验收。
5. 在结束前更新：
   - 本文件顶部的“最后更新”和“当前状态”（如发生变化）；
   - “当前开发状态”；
   - “已知问题、限制与注意事项”；
   - 下方“开发日志”。
6. 若生成新 APK，记录版本、文件路径、签名类型和 SHA-256。
7. 在最终回复中明确说明本文件已经同步更新。

开发日志条目使用以下模板，按时间倒序追加：

```markdown
### YYYY-MM-DD：简短标题

- 目标：
- 完成内容：
- 主要文件：
- 验证：
- 遗留问题/下一步：
```

### 2026-09-14：发布 v2.4.0 Release 与可安装 APK

- 目标：在 GitHub 提供可直接下载安装的 v2.4.0 release 版本 APK。
- 完成内容：
  - 使用 JDK 21（Temurin 21.0.4）驱动 Gradle 8.2.1 Wrapper 执行
    `testReleaseUnitTest lintRelease assembleRelease`，产物为
    `app/build/outputs/apk/release/app-release-unsigned.apk`；
  - 因工程未配置 release 签名，沿用 v2.3.1 方案改用 Android 调试证书签名：
    `zipalign -p 4` 对齐后经 `apksigner` 以 v3 方案签名（`minSdk 29` 下
    apksigner 自动仅生成 v3 签名，Android 10+ 可正常安装）；
  - 签名后的最终产物为
    `artifacts/deliverables/Divers-Terminal-v2.4.0-release.apk`（17,062,529 字节，
    本地保留，已被 `.gitignore` 排除，不入源码仓库）；
  - 创建 GitHub Release `v2.4.0`（tag 指向 `master`），并上传上述 APK 作为附件。
- 下载地址：
  `https://github.com/Delusion-Create/Divers-Terminal/releases/download/v2.4.0/Divers-Terminal-v2.4.0-release.apk`
- 验证：`apksigner verify` 通过（v3 签名有效，签名者 `CN=Android Debug`）；
  单元测试与 Lint 通过，构建成功；GitHub API 确认 release 为公开且 asset 状态为
  `uploaded`；APK SHA-256 为
  `DEBB93804402C952CCD6CEFF646032A6F362B45E7364616E8EA282435D6F6160`。
- 注意：本次网络无法直连 `github.com` 的 443 端口（HTTPS 推送失败），改用
  `ssh.github.com:443` SSH 通道推送 `master`；`api.github.com` 与
  `uploads.github.com` 正常可达。debug 签名仅适合本地侧载测试，与其它签名版本
  无法互相覆盖安装。
- 遗留问题/下一步：如需正式签名发布，可在 `app/build.gradle.kts` 增加条件式
  `signingConfig`（从本地 `keystore.properties` 读取，密钥文件不入库）。

### 2026-09-14：v2.4.0 接入完整战略配备动画集

- 目标：将 `D:\A_CodeStorage\A_Lab\程序动画` 中新增的战略配备动画接入 Android App。
- 完成内容：扩展导入脚本和 `StratagemAnimation` 映射，导入 49 个 HTML 动画源并保留
  飞鹰 500kg GIF 封装页，共 50 项；版本升级为 `2.4.0`（`versionCode = 11`）。
- 主要文件：`tools/import-stratagem-animations.ps1`、
  `app/src/main/assets/animations/`、`StratagemAnimation.kt`、
  `StratagemAnimationTest.kt`、`app/build.gradle.kts`。
- 验证：导入脚本报告 50 项；`test lint assembleDebug` 成功；APK
  `artifacts/deliverables/Divers-Terminal-v2.4.0.apk`（17,475,962 字节，Debug 签名），
  SHA-256 为 `7E92EFE4D2B3A25B6193C2A0167704CD30A724A6A1C1D95D94E9C3AC7182AEA8`。
- 遗留问题/下一步：APK 仍使用 Android Debug 证书，仅适合本地侧载测试；正式发布需独立
  release keystore。

### 2026-08-20：发布 v2.3.1 Release 与可安装 APK

- 目标：在 GitHub 提供可直接下载安装的 release 版本 APK。
- 完成内容：
  - 使用 JDK 21（Temurin 21.0.4）驱动 Gradle 8.2.1 Wrapper 执行 `assembleRelease`，
    产物为 `app/build/outputs/apk/release/app-release-unsigned.apk`（15.95 MB）；
  - 因工程未配置 release 签名，按用户选择改用 Android 调试证书签名：
    `zipalign -p 4` 对齐后经 `apksigner` 以 v3 方案签名（`minSdk 29` 下
    apksigner 自动仅生成 v3 签名，Android 10+ 可正常安装）；
  - 签名后的最终产物为
    `artifacts/deliverables/Divers-Terminal-v2.3.1-release.apk`（16.00 MB，本地保留，
    已被 `.gitignore` 排除，不入源码仓库）；
  - 创建 GitHub Release `v2.3.1`（tag 指向 `master`），并上传上述 APK 作为附件。
- 下载地址：
  `https://github.com/Delusion-Create/Divers-Terminal/releases/download/v2.3.1/Divers-Terminal-v2.3.1-release.apk`
- 验证：`apksigner verify` 通过（v3 签名有效，签名者 `CN=Android Debug`）；
  GitHub API 确认 release 为公开且 asset 状态为 `uploaded`（16,776,367 字节）。
- 注意：debug 签名仅适合本地侧载测试，与其它签名版本无法互相覆盖安装；后续如需正式发布，
  应改用独立 release keystore 并重新签名。`objects.githubusercontent.com` 在部分网络下
  直连超时，下载 APK 可能需要代理。
- 遗留问题/下一步：如需正式签名发布，可在 `app/build.gradle.kts` 增加条件式
  `signingConfig`（从本地 `keystore.properties` 读取，密钥文件不入库）。

## 10. 开发日志

### 2026-08-20：项目上传至 GitHub 公开仓库

- 目标：将项目源码与资源发布到 GitHub 公开仓库，供外部查看与协作。
- 完成内容：
  - 创建公开仓库 `Delusion-Create/Divers-Terminal`（默认分支 `master`）；
  - 因旧 git 历史包含含本地个人路径的构建日志与旧包名代码，重新初始化仓库，
    仅从当前干净状态提交一份初始提交（588 个文件）；
  - `.gitignore` 新增排除 `/artifacts/deliverables/`（APK 与源码 zip 交付物）、
    `/artifacts/*.log`（构建日志）及 `/artifacts/screenshots/`（仅 3 张代表性截图
    `audio-menu-v2.1.png`、`blind-match-v2.png`、`v2.3.1-eagle500-selected.png`
    经 `git add -f` 保留）；
  - 按用户选择保留 197 条游戏原声 `og_*.ogg` 与 216 条离线呼叫音频；
  - 旧 git 仓库备份于 `D:\A_CodeStorage\A_Project_Code\.Divers-Terminal-git-backup`。
- 注意：`THIRD_PARTY_NOTICES.md` 声明原声仅限私人、非商业本地使用，不应随公开
  APK 分发；本次按用户明确选择保留在公开仓库源码中。
- 验证：远程仓库 `git ls-remote` 与 GitHub API 均确认推送成功，仓库为公开
  （`private: false`），无密钥/凭据/交付物/日志文件。

## 10. 开发日志

### 2026-07-24：项目改名为 Divers-Terminal

- 目标：将文件名和项目名统一改为 `Divers-Terminal`。
- 完成内容：更新 Gradle 根项目名、Android 应用显示名、运行时顶栏标题、`namespace/applicationId`、
  Kotlin 源码与测试包路径、目录同步/语音生成脚本中的包路径模板，以及 README/INSTALL 中的安装文件名；
  交付目录中 `SuperEarthTerminal-*` 文件已重命名为 `Divers-Terminal-*`，并重新生成当前 v2.3.1 调试 APK。
- 主要文件：`settings.gradle.kts`、`app/build.gradle.kts`、`strings.xml`、`TerminalView.kt`、
  `app/src/main/java/com/diversterminal/superearth/`、`app/src/test/java/com/diversterminal/superearth/`、
  `tools/sync-stratagems.cjs`、`tools/generate-callouts.ps1`、`README.md`、`INSTALL.md`、
  `artifacts/deliverables/Divers-Terminal-v2.3.1.apk`、`PROJECT_CONTEXT.md`。
- 验证：执行 `testDebugUnitTest lintDebug assembleDebug --no-daemon --console=plain` 成功；
  重新生成的 `Divers-Terminal-v2.3.1.apk` SHA-256 为
  `68B5947CB43CC51643406CE2496E59ECC9CBE8742BC6C46E34469BEF1E581271`。
- 遗留问题/下一步：由于 Android 包名已改变，旧包名版本不会原地升级，旧设置不会自动迁移。

### 2026-07-24：恢复原始应用启动图标

- 目标：撤销本轮图标资源调整，恢复项目最初的终端箭头启动图标。
- 完成内容：恢复原始 `app_icon.xml`，移除临时 PNG 图标与圆形图标引用，并清理对应的素材声明。
- 主要文件：`app/src/main/res/drawable/app_icon.xml`、`AndroidManifest.xml`、`THIRD_PARTY_NOTICES.md`、`PROJECT_CONTEXT.md`。
- 验证：执行 `lintDebug assembleDebug --no-daemon --console=plain` 成功；Lint 0 错误，Debug APK 打包通过。
- 遗留问题/下一步：无。

### 2026-07-24：v2.3.1 飞鹰 500kg 动画与目录快速滚动

- 目标：将用户提供的飞鹰 500kg GIF 纳入现有可审计的成功动画链路，并让 108 项左侧
  战备目录支持快速、可控的长距离定位。
- 完成内容：
  - 将 `eagle500.gif` 归档至本机动画源目录，并扩展 `import-stratagem-animations.ps1`：GIF
    会以 Base64 data URI 封装为自包含 HTML，保持所有动画均由 Android asset、WebView、
    manifest 和 SHA-256 审计链路统一管理；`eagle_500kg_bomb` 已映射为 7.16 秒完整一轮；
  - 成功动画映射从 9 项扩至 10 项，飞鹰 500kg 的 `↑ → ↓ ↓ ↓` 成功后播放新动画，播放期间
    不叠加静态图标闪烁；
  - 左侧目录新增 `OverScroller` 惯性滚动；滚动条加宽并可点按轨道立即跳转，按住滑块可连续
    拖拽至任意位置，拖动列表内容后松手可自然甩动；滚动条操作不会误触选择条目；
  - 版本升级为 `2.3.1`（`versionCode = 10`），生成调试签名 APK。
- 主要文件：`TerminalView.kt`、`StratagemAnimation.kt`、
  `StratagemAnimationTest.kt`、`tools/import-stratagem-animations.ps1`、
  `app/src/main/assets/animations/eagle_500kg_bomb.html`、`manifest.json`、
  `app/build.gradle.kts`、`PROJECT_CONTEXT.md`。
- 验证：GIF 经 FFprobe 确认为 300×301、60 帧、7.16 秒；完整执行
  `testDebugUnitTest lintDebug assembleDebug --no-daemon --console=plain` 成功；Android 16
  模拟器实测轨道点击、按住拖拽滑块和内容区惯性滚动，随后选中飞鹰 500kg 并完成完整指令，
  确认动画播放后正常回到训练页。截图见
  [`v2.3.1-list-scroll-thumb.png`](artifacts/screenshots/v2.3.1-list-scroll-thumb.png)、
  [`v2.3.1-list-scroll-fling.png`](artifacts/screenshots/v2.3.1-list-scroll-fling.png) 与
  [`v2.3.1-eagle500-animation.png`](artifacts/screenshots/v2.3.1-eagle500-animation.png)。
- 遗留问题/下一步：GIF 保持原始像素和帧时间并以 HTML 封装，未重绘为矢量/CSS 动画；若以后
  获得可编辑矢量源，可在不改运行时机制的前提下替换该动画源。

### 2026-07-24：v2.3.0 三档指令输入与成功页视觉优化

- 目标：带动画的战略配备不再叠加成功闪烁；初次安装默认使用滑动手势；改善方向键的
  视觉与误触间距；加入不占用右侧显示空间的全屏滑动手势。
- 完成内容：
  - 将旧的布尔型输入设置迁移为持久化的三档 `InputMode`：区域滑动、全屏滑动、方向键；
    无任何旧设置的新安装默认区域滑动，已有安装仍读取旧 `gesture_mode` 值保持原选择；
  - 全屏滑动去除“在此区域滑动”框体，并使右侧目标、自由匹配候选、方向序列及成功状态
    使用整块操作区；菜单和状态栏会明确显示当前输入方式；
  - 方向键改为四个独立的倒角终端按键，按键间距从 8dp 调整为 22dp，绘制与触控范围共用
    同一套坐标，避免视觉位置与可点击位置不一致；
  - 成功页仅在无动画项目上保留原有绿色闪烁，9 项 WebView 动画项目仅显示动画本身；
  - 版本升级为 `2.3.0`（`versionCode = 9`），生成调试签名 APK。
- 主要文件：`InputMode.kt`、`TerminalSettings.kt`、`TerminalView.kt`、
  `app/build.gradle.kts`、`PROJECT_CONTEXT.md`。
- 验证：14 项单元测试通过；Lint 0 错误；Android 16 模拟器清除数据后确认默认区域滑动，
  实测全屏模式在旧框体以外可录入滑动方向，并检查区域滑动、全屏滑动和新方向键三种
  布局截图。
- 遗留问题/下一步：全屏滑动与区域滑动使用相同的方向识别阈值（34dp）；若未来需支持
  单手或更大屏幕手势，可按设备尺寸增加独立的阈值设置。

### 2026-07-24：v2.2.4 动画实际时长完整播放

- 目标：修复 `reinforce` 等成功动画没有播放或未播放完整便被隐藏的问题，并保证任何
  长度、任何实现方式的已接入动画都完整播放一轮。
- 完成内容：
  - 定位旧逻辑从调用 `loadUrl` 即按 manifest 基础时长倒计时，既未扣除 WebView 加载
    时间，也未考虑页面播放倍率；`reinforce` 的 2000ms 时间轴以 `0.45×` 播放，实际约
    4444ms，因此旧版必然在中途关闭；
  - WebView 页面完成加载和动画初始化后，动态读取页面的 `DURATION` 与当前
    `playbackRate`/`rate`，等待完整一轮后通过 JavaScript 接口通知 Android；
  - 成功状态新增独立的“实际动画已完成”门闩，只有动画、最小展示时间和角色回应三个
    条件全部完成才退出；固定时长到期不能再截断动画；
  - 兼容有限 CSS 动画、无限 CSS 动画的一整轮，以及纯 `requestAnimationFrame`
    驱动动画；版本更新为 `2.2.4`（`versionCode = 8`）。
- 主要文件：`MainActivity.kt`、`TerminalView.kt`、`SuccessHoldState.kt`、
  `SuccessHoldStateTest.kt`、`app/build.gradle.kts`。
- 验证：14 项单元测试通过、Lint 0 错误（3 条既有布局编辑器警告）、APK 构建成功；
  Android 16 模拟器实际输入增援指令，在旧 2 秒截止点后仍保持动画，完整一轮后正常
  回到“直接输入任意战略配备指令”；另验证 A/MG-43 的 `requestAnimationFrame` 动画
  与轨道激光的无限 CSS 动画均在完整一轮后正常结束。
- 遗留问题/下一步：当前按页面启动时的倍率完成一轮；嵌入模式不向用户暴露速度控件，
  因而运行期间不会改变倍率。新增动画仍须声明 `DURATION` 和 `playbackRate` 或 `rate`。

### 2026-07-24：v2.2.3 成功页时序与轨道激光音频收尾

- 目标：确保带动画的战略配备不会在动画未结束时退出成功页；避免自由输入回退闪屏；
  核对并改善轨道激光音效的突兀结束。
- 完成内容：
  - 新增可单元测试的成功页保持状态，成功页现在同时等待动画最小时长和调度台回应
    （飞鹰项目为驾驶员回应）完成；动画较短时 WebView 关闭后自动露出下方的静态图标；
  - 成功状态结束时将输入和成功项作为一次状态变更清空，未选中目标的自由模式直接回到
    “直接输入任意战略配备指令”，不再显示一帧旧输入对应的候选页；
  - 审计确认轨道激光采用同名声音库的 33.609 秒持续光束片段，原先通用 8.5 秒安全
    截止会硬切；保留安全上限，并在最后 450 毫秒逐级淡出；
  - 版本更新为 `2.2.3`（`versionCode = 7`），新增成功时序单元测试。
- 主要文件：`TerminalView.kt`、`SuccessHoldState.kt`、`SuccessHoldStateTest.kt`、
  `AudioFeedback.kt`、`StratagemAudioProfile.kt`、`app/build.gradle.kts`。
- 验证：`testDebugUnitTest lintDebug assembleDebug --no-daemon --console=plain` 成功；
  13 项单元测试通过，Lint 0 错误（4 条既有布局编辑器警告）；轨道激光资源以 FFprobe
  确认为 Vorbis、48 kHz、双声道、33.609 秒；Android 16 模拟器实际完成一次未选中目标
  的轨道激光自由匹配，验证静态成功图标保持与直接回退空输入页。
- 遗留问题/下一步：当前 8.5 秒是所有长媒体的统一终端反馈上限；若要完全还原游戏内
  的光束持续时间与实时混音，需要设计独立的战场试听模式。

### 2026-07-24：v2.2.2 战略配备成功授权动画

- 目标：在完成战略配备方向指令后，为用户已准备动画的项目播放动态效果，替代静态成功图标。
- 完成内容：
  - 新增可重复执行的动画导入脚本，将 9 个自包含 SVG/CSS/JS 动画网页嵌入 Android assets，
    并生成含来源 SHA-256、文件名和时长的审计清单；
  - 新增九项 ID—动画—时长映射，AC-8、地狱火炸弹、LAS-98、跃迁背包、飞鹰机枪扫射、
    A/MG-43、轨道激光、轨道精确打击和增援在成功授权后播放一次；
  - 用仅加载 `android_asset` 的 WebView 覆盖成功状态图标区域，动画播放期间保持成功状态，
    其它战略配备保留静态成功反馈；
  - 新增映射完整性单元测试；修复真机 WebView 因系统“减少动态效果”偏好只显示静态
    图标的问题，导入时强制应用显式触发的动画规则；版本更新为 `2.2.2`（`versionCode = 6`）。
- 主要文件：`MainActivity.kt`、`TerminalView.kt`、`StratagemAnimation.kt`、
  `tools/import-stratagem-animations.ps1`、`assets/animations/`、动画映射测试、`app/build.gradle.kts`。
- 验证：Gradle 8.2.1 缓存恢复后，11 项单元测试通过、Lint 0 问题、APK v2 签名通过；
  APK 包含 9 个动画 assets。已在真机安装 `v2.2.2`，完成 NUX-223 指令后实际看到释放帧。
- 遗留问题/下一步：当前仅覆盖 9 个已有动画；可继续为其余项目制作动画，并在未来增加
  独立的成功动画开关以满足无障碍偏好。

### 2026-07-23：v2.1.0 原作分层音频系统

- 目标：按原游戏设计还原请求成功后的潜兵、任务调度员/飞鹰驾驶员和战备媒体音频。
- 完成内容：
  - 新增 108 项音频配置，将项目映射到 13 种潜兵请求类别、16 种调度回应、
    7 种飞鹰驾驶员回应和 47 种战备媒体；
  - 导入中英文各四种潜兵声线，菜单可循环选择并即时试听；
  - 将单条合成播报改为可取消的顺序播放器队列，按角色和媒体阶段播放，长媒体
    最长 8.5 秒；
  - 新增确定性原声导入脚本和 197 项审计清单，保留 216 条合成播报作缺失回退；
  - 修复 Android 13+ 预测返回键绕过终端菜单的问题；
  - 版本升级为 `2.1.0`（`versionCode = 3`），生成新 APK、源码包和菜单截图。
- 主要文件：`AudioFeedback.kt`、`StratagemAudioProfile.kt`、
  `TerminalSettings.kt`、`TerminalView.kt`、`MainActivity.kt`、
  `tools/import-original-audio.ps1`、`original_audio_manifest.json`、
  `res/raw/og_*.ogg`、测试、安装说明和第三方声明。
- 验证：9 项单元测试通过；Lint 0 错误、仅保留 2 条原作共用图标警告；
  197 条原声均为可解码 Vorbis 且全部进入 APK；APK v2 签名通过；Android 16
  模拟器实测飞鹰扫射与轨道激光三段播放、8.5 秒媒体停止和返回键菜单。
- 遗留问题/下一步：未覆盖独立媒体的项目使用类别级回应；公开发布前必须替换
  原作音频，并可继续人工试听优化同一 Wwise 库内的距离/层次变体。

### 2026-07-23：初始化 Git 进度快照

- 目标：使用 Git 保存当前项目进度，便于后续查看变更和继续开发。
- 完成内容：
  - 初始化根目录 Git 仓库；
  - 补充 `.gitignore`，排除本地调研、依赖、构建产物、原始音频拆包工作区和模拟器日志；
  - 保留源码、应用资源、交付包和验收截图作为首个进度快照。
- 主要文件：`.gitignore`、`PROJECT_CONTEXT.md`、`.git` 本地仓库元数据。
- 验证：执行 `git status` 与首个提交检查。
- 遗留问题/下一步：当前仅为本地 Git 仓库，尚未配置远程仓库。

### 2026-07-23：建立持久化项目上下文

- 目标：让后续新对话中的 AI 能快速理解项目并可靠接手。
- 完成内容：
  - 新建本项目上下文文档；
  - 汇总产品背景、已确认需求、技术架构、构建方式、验收结果和已知限制；
  - 建立每轮开发必须更新本文档的固定流程；
  - 增加根级 `AGENTS.md`，强制后续 AI 先读并维护本文档。
- 主要文件：`PROJECT_CONTEXT.md`、`AGENTS.md`、`README.md`、`INSTALL.md`。
- 验证：对照源码、构建配置、测试、目录快照和现有交付物逐项核对。
- 遗留问题/下一步：当前无待执行开发任务；后续按用户新需求推进。

### 2026-07-23：v2.0.0 完整战略配备目录

- 目标：将原游戏当前资料中的全部战略配备加入应用。
- 完成内容：
  - 将目录从早期精选 30 项扩展为审计后的 108 项；
  - 覆盖通用/任务、轨道、飞鹰、支援、防御和载具；
  - 生成 108 个图标及 216 条中英文离线播报；
  - 自由候选区扩展到 12 项并显示候选总数与剩余数量；
  - 新增目录同步脚本、可审计 JSON 快照和完整性测试；
  - 版本升级为 `2.0.0`。
- 主要文件：`StratagemRepository.kt`、`TerminalView.kt`、
  `sync-stratagems.cjs`、`generate-callouts.ps1`、目录资源和测试。
- 验证：4 项单元测试通过；Lint 0 错误；Android 16 模拟器完成首屏、
  长列表尾部、新载具目标训练和自由前缀匹配验收。
- 遗留问题/下一步：保留原作共用图标；相同指令的多结果语义尚未实现。

### 2026-07-23：v1.0.0 首个可用版本

- 目标：实现可在 Android 手机上模拟战略配备终端的离线应用。
- 完成内容：
  - 建立 Kotlin 原生 Android 工程；
  - 实现横屏 Canvas UI、30 项精选目录、目标训练与自由匹配；
  - 实现方向键/手势、中英文界面和语音、音效、振动、设置菜单；
  - 生成首个可侧载 APK 与源码包。
- 主要文件：Android 工程初始源码、资源、测试及说明文档。
- 验证：完成构建、单元测试、APK 安装和模拟器视觉验收。
- 遗留问题/下一步：已由 v2.0.0 的 108 项完整目录取代。
