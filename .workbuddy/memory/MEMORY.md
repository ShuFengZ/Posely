# Posely — 项目长期记忆

## 产品定位

拍照姿势参考 App。用户在姿势库里挑一个姿势，进相机页把参考图半透明叠在预览上对齐，拍完可对比成片。
**当前阶段不做姿势识别、不做评分**，价值全压在姿势库内容质量上。

## 技术栈

- Kotlin 2.2.10 + Jetpack Compose Material3，单模块 `:app`，包名 `com.example.posely`
- AGP 9.5.0 / Gradle 9.6.0 / Compose BOM 2026.02.01 / Java 11
- compileSdk 37、targetSdk 37、**minSdk 29**
- 依赖：CameraX 1.7.0、Navigation Compose 2.10.2、lifecycle 2.6.1
- 刻意不引入 Coil / Hilt / Room —— 保持依赖面最小

## 构建注意

- 命令行构建必须设 `JAVA_HOME` 指向 Android Studio 自带 JBR：
  `export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"`
- AGP 9 专属 DSL：`compileSdk { version = release(37) }`、`release { optimization { ... } }`
- R8 keep 规则放 `src/main/keepRules/`

## 目录约定

```
data/     PoseLibrary（姿势数据）、PhotoStore（相册写入）
nav/      PoselyNavHost（唯一路由表，路由常量也在这里）
ui/       library / camera / compare / theme
```

## 必须遵守的实现约定

1. **参考图用 `ContentScale.Fit`**，不能用 Crop —— 用户必须看到完整姿势才能对齐。
2. **叠加层容器尺寸必须等于图片实际显示尺寸**，否则 `graphicsLayer` 的圆角/阴影失效。
3. **状态栏图标明暗只在 `PoselyNavHost` 里按路由统一设置**，不要放进各页面（路由切换期两页共存会互相覆盖）。
4. **成片解码必须处理 EXIF 方向**，CameraX 不会帮你转。
5. 新增姿势 = 图片丢进 `res/drawable-nodpi/`（小写+下划线）+ `PoseLibrary` 里加一条记录。

## 内容素材现状

6 张 AI 生成图，已裁掉水印并压到 900×1248 JPEG（约 1MB 合计）。
**正式发布前必须替换**：AI 生成图有版权与合规风险，且 6 张风格不统一。

## 已知待改进

- 相机页底部控制栏遮住参考图下半部分（可拖动规避，但体验不完美）
- 姿势库无收藏、无搜索
- 无深色主题实机验证
