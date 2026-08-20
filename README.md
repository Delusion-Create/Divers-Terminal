# Divers-Terminal

面向 Android 手机的横屏、离线战略配备指令终端。应用包含当前资料库中的 108 项
战略配备（含常规出装、舰船、任务和目标指令），支持点选练习、自由输入前缀匹配、
屏幕方向键、滑动手势、中英文界面，以及按原作顺序播放的“潜兵请求、调度回应、
驾驶员回应、战备媒体音效”分层音频。潜兵原声提供中英文各四种声线。

继续开发或在新 AI 对话中接手项目前，请先完整阅读
[`PROJECT_CONTEXT.md`](PROJECT_CONTEXT.md) 和 [`AGENTS.md`](AGENTS.md)。

## 构建

要求：

- Android SDK 36
- JDK 17 或更高
- Gradle 8.2.1（仓库内可生成/使用 Wrapper）

Windows：

```powershell
./gradlew.bat test assembleDebug
```

生成的 APK 位于：

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 操作

- 点击左侧战略配备进入目标练习；再次点击同一项可取消选择。
- 未选择战略配备时，直接输入方向，终端会实时显示匹配候选。
- 默认使用区域滑动手势。
- 按手机系统返回键打开终端设置，可切换滑动手势、界面语言、呼叫语音、
  四种潜兵声线、声音及震动。

## 原声资源更新

本地原声从用户自己的游戏安装中只读提取，使用
`tools/import-original-audio.ps1` 从
`artifacts/audio/original-game` 确定性导入 197 个 Android OGG 资源，并生成
`app/src/main/assets/original_audio_manifest.json` 审计清单。

这些原声仅用于私人、非商业学习和本地体验，不应随公开 APK 分发。授权说明见
[`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md)。

## 素材说明

应用为非商业粉丝作品，与 Arrowhead Game Studios 或 Sony Interactive
Entertainment 无关。第三方素材来源及修改情况见
[`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md)。
