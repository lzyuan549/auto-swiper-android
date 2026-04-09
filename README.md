# Auto Swiper

一个基于 Kotlin、Jetpack Compose 和 Android Accessibility Service 的自动滑动工具。

它可以在启用无障碍服务后执行自动上滑手势，支持随机滑动轨迹、随机时间间隔、前台服务保活、定时停止与自动退出，适合内容浏览、界面演示或本地测试场景。

## 功能特性

- 自动滑动：通过无障碍服务执行全局手势
- 随机化轨迹：使用随机起点、终点和贝塞尔曲线模拟更自然的滑动
- 间隔设置：支持最小/最大滑动间隔配置
- 定时退出：到时自动停止滑动并关闭应用
- 前台服务：提高后台运行稳定性
- 本地持久化：使用 DataStore 保存用户设置
- Compose UI：使用 Material 3 构建界面

## 技术栈

- Kotlin
- Jetpack Compose
- Material 3
- Android Accessibility Service
- Foreground Service
- AndroidX DataStore
- JUnit4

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
- JDK 11
- Android SDK 36

注意：当前项目配置为 `minSdk = 36`、`targetSdk = 36`、`compileSdk = 36`，只能运行在 API 36 及以上设备/模拟器上。如果你希望更多设备可安装，需要先下调 `minSdk`。

## 本地运行

在项目根目录执行：

```bash
gradlew.bat assembleDebug
```

安装到设备：

```bash
gradlew.bat installDebug
```

运行单元测试：

```bash
gradlew.bat testDebugUnitTest
```

运行 Lint：

```bash
gradlew.bat lint
```

## 使用说明

1. 安装并打开应用
2. 点击进入无障碍设置
3. 启用 `Auto Swiper` 无障碍服务
4. 返回应用，设置最小/最大滑动间隔
5. 可选开启定时退出并设置运行分钟数
6. 点击开始按钮，应用将执行自动滑动

## 权限说明

项目包含以下关键权限/能力：

- `android.permission.BIND_ACCESSIBILITY_SERVICE`：执行自动手势所需
- `android.permission.FOREGROUND_SERVICE`：保持服务在后台持续运行
- `android.permission.FOREGROUND_SERVICE_SPECIAL_USE`：声明特殊用途前台服务
- `android.permission.POST_NOTIFICATIONS`：Android 13+ 前台服务通知

本项目的自动化能力依赖无障碍服务。发布或分享时，建议明确说明用途、权限原因和隐私边界。

## 测试

当前包含示例单元测试与 `TimerUtils` 相关测试，位于：

- `app/src/test/java/com/example/myapplication1/ExampleUnitTest.kt`
- `app/src/test/java/com/example/myapplication1/utils/TimerUtilsTest.kt`

## 发布到 GitHub 前建议

- 不要提交以下文件：
  - `local.properties`
  - `*.jks`
  - `*.keystore`
  - `keystore.properties`
  - `signing.properties`
  - `app/build/`、`.gradle/`、`.kotlin/`
- 不要把签名信息、密码或任何密钥写死在代码里
- 如果计划公开仓库，建议补充：
  - 应用截图
  - 使用场景说明
  - 权限与隐私说明
  - 开源许可证

## License

如需开源，建议自行补充 `LICENSE` 文件后再发布。
