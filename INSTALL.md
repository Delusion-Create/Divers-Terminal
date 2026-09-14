# 安装说明

## 手机直接安装

1. 将 `Divers-Terminal-v2.4.0-release.apk` 发送到 Android 手机。
   （可从 GitHub Releases 下载：
   `https://github.com/Delusion-Create/Divers-Terminal/releases/download/v2.4.0/Divers-Terminal-v2.4.0-release.apk`）
2. 在手机文件管理器中点击 APK。
3. 如果系统拦截，允许当前文件管理器“安装未知应用”。
4. 完成安装后，桌面名称为“Divers-Terminal”。

应用要求 Android 10 或更高版本。应用不申请联网权限，首次启动也无需下载资源。

## ADB 安装

```powershell
adb install -r Divers-Terminal-v2.4.0-release.apk
```

## 基本操作

- 默认横屏、全屏和常亮。
- 点击左侧图标：进入指定战略配备练习。
- 再次点击当前图标：取消选择，进入自由指令匹配。
- 默认使用区域滑动手势；输入错误会立即清空。
- 按手机系统返回键：打开终端菜单。
- 菜单可切换滑动手势、中英文界面、中英文原声、四种潜兵声线、声音和震动。
- 成功请求会依次播放潜兵请求、任务调度/飞鹰驾驶员回应及可用的战备专属媒体音效。

## 校验

交付 APK 使用 Android 调试证书签名，仅适合用户自己的设备进行私人、本地体验。
其中包含从用户游戏安装中提取的原声，不应公开转发。后续如需应用商店发布，必须
改用获得授权或自行制作的音频、专用发布密钥，并重新核查全部品牌与素材授权。
