# 自动滑屏

这是一个我用 Kotlin 和 Jetpack Compose 写的 Android 自动滑动工具。

它主要通过无障碍服务来执行自动上滑手势，支持随机滑动间隔、前台服务保活，以及定时停止。这个项目目前更适合个人使用、界面演示或者本地测试场景。

## 现在有什么

- 自动上滑
- 最小/最大间隔设置
- 随机滑动轨迹
- 前台服务保活
- 定时停止并退出
- 设置持久化保存

## 技术栈

- Kotlin
- Jetpack Compose
- Material 3
- Accessibility Service
- Foreground Service
- DataStore

## 目录结构

```text
app/src/main/java/com/example/myapplication1
├─ data/          设置存储
├─ service/       无障碍服务、前台服务
├─ utils/         滑动和定时相关逻辑
└─ ui/theme/      Compose 主题
```

## 运行环境

- Android Studio
- JDK 11
- Android SDK 36

当前项目配置里：

- `compileSdk = 36`
- `targetSdk = 36`
- `minSdk = 36`

也就是说，现在只能在 API 36 及以上的设备或模拟器上运行。如果后面要兼容更多设备，需要把 `minSdk` 往下调。

## 本地运行

构建：

```bash
gradlew.bat assembleDebug
```

安装：

```bash
gradlew.bat installDebug
```

单元测试：

```bash
gradlew.bat testDebugUnitTest
```

Lint：

```bash
gradlew.bat lint
```

## 怎么用

1. 安装并打开应用
2. 进入无障碍设置
3. 启用 `Auto Swiper` 服务
4. 回到应用里设置滑动间隔
5. 如果需要，可以打开定时停止
6. 点击开始

## 权限说明

这个项目会用到下面这些权限或能力：

- `android.permission.BIND_ACCESSIBILITY_SERVICE`
- `android.permission.FOREGROUND_SERVICE`
- `android.permission.FOREGROUND_SERVICE_SPECIAL_USE`
- `android.permission.POST_NOTIFICATIONS`

其中最关键的是无障碍服务，因为自动滑动本身就是靠它实现的。

## 关于公开仓库

这类项目比较容易让人先注意到权限，所以最好把用途和边界写清楚。

## 不要提交的文件

这些文件不应该进仓库：

- `local.properties`
- `*.jks`
- `*.keystore`
- `keystore.properties`
- `signing.properties`
- `app/build/`
- `.gradle/`
- `.kotlin/`
- `.idea/`

## 测试

当前仓库里有基础测试：

- `app/src/test/java/com/example/myapplication1/ExampleUnitTest.kt`
- `app/src/test/java/com/example/myapplication1/utils/TimerUtilsTest.kt`

## License

本项目使用 `MIT` License，见 `LICENSE`。
