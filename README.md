<div align="center">

# Auto Swiper / 自动滑屏

一个基于 **Kotlin**、**Jetpack Compose**、**Accessibility Service** 和 **Foreground Service** 的 Android 自动滑动工具。

适用于 **内容浏览、界面演示、本地测试** 等场景，支持随机滑动轨迹、随机时间间隔、前台服务保活、定时停止与自动退出。

![Android](https://img.shields.io/badge/Android-API%2036%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4)
![Status](https://img.shields.io/badge/Status-Active-2ea44f)

</div>

---

## 项目简介

`Auto Swiper` 是一个 Android 自动滑动应用。它通过无障碍服务执行全局手势，并结合随机化起点、滑动距离、贝塞尔曲线和时间间隔，尽量模拟更自然的滑动行为。

项目当前重点包括：

- 自动上滑手势执行
- 随机滑动轨迹与随机等待间隔
- 前台服务保活
- 定时停止与自动退出
- 使用 `DataStore` 持久化设置
- 基于 `Jetpack Compose` 的现代化界面

## 功能亮点

### 自动滑动
- 通过 Android 无障碍服务执行全局手势
- 可在应用外继续执行滑动逻辑

### 更自然的轨迹
- 随机起点与终点
- 基于贝塞尔曲线生成滑动路径
- 支持轻微水平偏移，减少机械感

### 可配置间隔
- 支持设置最小/最大滑动间隔
- 在区间内随机等待，避免固定节奏

### 定时退出
- 可设置运行时长
- 到时自动停止滑动，并关闭应用界面

### 后台稳定性
- 使用前台服务维持运行
- 支持通知栏状态展示

## 界面预览

> 你可以在这里补上应用截图，公开展示效果会更好。
>
> 建议添加：
> - 首页设置界面截图
> - 无障碍服务启用提示截图
> - 运行中状态截图

```text
assets/
├─ screenshot-home.png
├─ screenshot-settings.png
└─ screenshot-running.png
```

添加截图后可替换为：

```md
<p align="center">
  <img src="assets/screenshot-home.png" width="30%" />
  <img src="assets/screenshot-settings.png" width="30%" />
  <img src="assets/screenshot-running.png" width="30%" />
</p>
```

## 技术栈

- `Kotlin`
- `Jetpack Compose`
- `Material 3`
- `Android Accessibility Service`
- `Foreground Service`
- `AndroidX DataStore`
- `JUnit4`

## 项目结构

```text
app/src/main/java/com/example/myapplication1
├─ data/          # 设置持久化
├─ service/       # 无障碍服务、前台服务
├─ utils/         # 滑动逻辑、定时工具、校验逻辑
└─ ui/theme/      # Compose 主题
```

## 运行要求

- Android Studio 最新稳定版
- JDK `11`
- Android SDK `36`

> 当前项目配置为 `minSdk = 36`、`targetSdk = 36`、`compileSdk = 36`。
>
> 这意味着应用目前只能运行在 **API 36 及以上** 的设备或模拟器上。如果你希望更多设备可安装，需要先调整 `app/build.gradle.kts` 中的 `minSdk`。

## 快速开始

### 1. 克隆项目

```bash
git clone https://github.com/lzyuan549/auto-swiper-android-.git
cd auto-swiper-android-
```

### 2. 构建 Debug 包

```bash
gradlew.bat assembleDebug
```

### 3. 安装到设备

```bash
gradlew.bat installDebug
```

### 4. 运行单元测试

```bash
gradlew.bat testDebugUnitTest
```

### 5. 运行 Lint

```bash
gradlew.bat lint
```

## 使用说明

1. 安装并启动应用
2. 点击进入无障碍设置页面
3. 启用 `Auto Swiper` 无障碍服务
4. 返回应用，设置最小/最大滑动间隔
5. 可选开启定时退出，并设置运行分钟数
6. 点击开始按钮，应用将开始自动滑动

## 权限说明

项目包含以下关键权限与能力：

- `android.permission.BIND_ACCESSIBILITY_SERVICE`：执行自动手势所需
- `android.permission.FOREGROUND_SERVICE`：保持服务在后台持续运行
- `android.permission.FOREGROUND_SERVICE_SPECIAL_USE`：声明特殊用途前台服务
- `android.permission.POST_NOTIFICATIONS`：Android 13+ 的前台服务通知权限

## 隐私与合规说明

- 本项目设计为 **本地运行**，不以收集或上传用户数据为目标
- 自动化能力依赖无障碍服务，公开发布时请明确说明用途、权限原因和隐私边界
- 建议仅用于 **内容浏览、界面演示、自动化测试或个人研究** 等合规场景
- 使用者应自行确保用途符合目标平台规则与当地法律法规

## 当前测试

当前仓库已包含基础单元测试：

- `app/src/test/java/com/example/myapplication1/ExampleUnitTest.kt`
- `app/src/test/java/com/example/myapplication1/utils/TimerUtilsTest.kt`

## 开发计划

- [ ] 补充更多截图与 GIF 演示
- [ ] 增加更多单元测试与 UI 测试
- [ ] 优化多语言文案与 README 展示
- [ ] 评估下调 `minSdk` 以支持更多设备
- [ ] 增加更细粒度的滑动策略配置

## 发布到 GitHub 前建议

请不要提交以下内容：

- `local.properties`
- `*.jks`
- `*.keystore`
- `keystore.properties`
- `signing.properties`
- `app/build/`、`.gradle/`、`.kotlin/`、`.idea/`

如果你计划把仓库公开展示，建议继续补充：

- 应用截图
- 运行录屏或 GIF
- 更详细的使用场景说明
- `LICENSE` 文件

## 许可证

当前仓库尚未添加 `LICENSE` 文件。

如果你计划开源发布，建议补充常见许可证之一：

- `MIT`
- `Apache-2.0`
- `GPL-3.0`

---

如果这个项目对你有帮助，欢迎点一个 ⭐。
