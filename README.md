# Posely

**拍照姿势参考 App** —— 挑一个姿势，把手机放远，照着对齐，再按快门。

<p align="center">
  <img src="docs/screenshots/library.jpg" width="23%" />
  <img src="docs/screenshots/camera.jpg" width="23%" />
  <img src="docs/screenshots/camera-docked.jpg" width="23%" />
  <img src="docs/screenshots/compare.jpg" width="23%" />
</p>

<p align="center">
  <sub>姿势库 · 参考图叠加 · 松手磁吸小窗 · 拍完对比</sub>
</p>

---

## 它解决什么问题

找人帮忙拍照时，"往左一点""头再歪一点"这种描述效率极低。

Posely 的做法是：**把参考姿势半透明地叠在取景框上，你只需要把自己的身体对上去。**
对齐了，按快门就完事了。

## 三个页面

| 页面 | 做什么 |
|---|---|
| **姿势库** | 12 个内置姿势，双列网格浏览，可按性别和取景类型筛选 |
| **相机** | CameraX 实时预览，参考图半透明叠加，可缩放拖动，拍完成片直接进相册 |
| **对比** | 左右拖动分割线，对照参考图和自己的成片 |

## 核心交互：参考图叠加

这是整个 App 的重心，细节都在这里：

| 能力 | 实现 |
|---|---|
| 透明度 | 底部滑杆 10%–100%，实时生效 |
| 缩放 | 双指捏合，0.2×–2.4× |
| 移动 | 单指拖动，任意位置 |
| **松手磁吸** | 缩放小于 0.48× 或拖到左下角附近，自动收成小窗并吸附（240ms 缓动） |
| 展开 | 顶部按钮一键还原全屏 |
| 对齐保证 | 参考图用 `ContentScale.Fit`，**永远完整显示姿势**，绝不裁切 |

磁吸小窗的设计意图：拍全身照时，参考图铺满屏幕会挡住你要站的位置。
拖到角落收成小窗，既能参考又不挡路。

## 技术栈

| 项 | 版本 |
|---|---|
| Kotlin | 2.2.10 |
| Jetpack Compose (Material 3) | BOM 2026.02.01 |
| CameraX | 1.7.0 |
| Navigation Compose | 2.10.2 |
| AGP / Gradle | 9.5.0 / 9.6.0 |
| minSdk / targetSdk / compileSdk | 29 / 37 / 37 |

**刻意保持依赖面最小**：没有 Hilt、没有 Room、没有 Coil。
成片解码用 `BitmapFactory` + EXIF 手动处理，姿势图直接用资源 ID 加载。
总共 12 个 Kotlin 文件、约 1500 行。

## 构建与运行

### 环境要求

- Android Studio（或 JDK 17+）
- Android SDK 37
- 一台 Android 10 (API 29) 及以上的设备

### 命令行构建

```bash
# 必须指定 JDK —— 系统默认 JDK 版本可能不匹配 AGP 9 的要求
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"   # Git Bash
# export JAVA_HOME=$HOME/Library/Java/JavaVirtualMachines/jbr/Contents/Home  # macOS

./gradlew assembleDebug
```

产物在 `app/build/outputs/apk/debug/app-debug.apk`。

### 打一个带版本号的分发包

```bash
./gradlew distApk
# → dist/Posely_v1.0_debug_20261210_2054.apk
```

这个任务会自动编译并复制一份带版本号和时间戳的 APK 到 `dist/`，
内容没变化时会跳过，不会重复堆文件。`dist/` 不自动清理，需手动删旧文件。

## 项目结构

```
app/src/main/java/com/example/posely/
├── MainActivity.kt              入口
├── data/
│   ├── PoseLibrary.kt           姿势数据（12 条）+ 筛选逻辑
│   └── PhotoStore.kt            MediaStore 写入，成片存 Pictures/Posely
├── nav/
│   └── PoselyNavHost.kt         唯一路由表，状态栏明暗也在这里统一设置
└── ui/
    ├── library/                 姿势库网格
    ├── camera/
    │   ├── CameraScreen.kt      CameraX 预览、拍照、控制栏
    │   └── ReferenceOverlay.kt  参考图叠加（缩放/拖动/磁吸）
    ├── compare/                 分割线对比
    └── theme/                   配色、字体、状态栏
```

## 加一个新姿势

两步：

1. 图片放进 `app/src/main/res/drawable-nodpi/`，文件名小写 + 下划线
2. 在 `PoseLibrary.kt` 的 `poses` 列表里加一条记录

```kotlin
Pose(
    id = "male_lean_rail",
    title = "靠栏杆",
    hint = "一只手搭在栏杆上，重心后压",
    category = PoseCategory.FULL_BODY,
    gender = Gender.MALE,
    imageRes = R.drawable.pose_male_lean_rail,
)
```

建议图片比例 900×1248（约 0.72），与现有素材一致。

## 已知限制

- **素材是 AI 生成的，不能直接上线。** 12 张姿势图和启动图标都需要换成有授权的照片/插画，且现有素材风格不完全统一
- **只在模拟器上验证过。** 相机行为（前后摄切换、成片方向、不同厂商的相机实现）需要真机确认
- **底部控制栏会遮住参考图下半部分。** 预览是全屏的，参考图按全屏 `Fit` 居中，脚部会落在控制栏后面；可以拖动规避，但不够优雅
- 姿势库没有收藏、没有搜索
- 深色主题未做实机验证

## 明确不做的事

**不做姿势识别，不做评分。**

这类功能（骨骼关键点检测 + 姿态相似度打分）技术上可行，但会带来三个问题：
模型体积和内存占用、真机性能参差、以及最关键的——打分不准时的体验反噬。

当前阶段的价值全部押在姿势库的内容质量上。先把"看得清、对得上"做好。

## 说明

本项目为个人练习作品，尚未选择开源许可证。

素材（姿势图片、启动图标）由 AI 生成，仅用于演示，不附带任何商用授权。
