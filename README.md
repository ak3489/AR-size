# 空间量尺

一款基于 **Kotlin + Jetpack Compose + Material 3 + SceneView AR** 的 Android 空间尺寸预演应用。输入物体真实长宽高后，可在现实空间中按 **1:1 真实比例** 摆放半透明立体框，帮助你在购买家具、家电或搬家规划前直观判断是否放得下。

仓库同时包含一个零外部依赖的单文件网页介绍与在线体验页 [`product_intro.html`](./product_intro.html)。

---

## 核心功能

### Android 应用
- **精确尺寸输入与校验**
  - 支持长（L）× 宽（W）× 高（H）输入、`cm` / `m` 单位实时换算与步进微调。
  - 单边范围 `1 cm ~ 1500 cm`，实时计算占地面积（㎡）与体积（L / m³），并对超大尺寸（长/宽 > 500 cm 或高 > 350 cm）给出提示。
- **8 组常用预设尺寸**
  - 内置家电、家具、收纳分类预设：单门冰箱、滚筒洗衣机、搬家纸箱、对开门冰箱、电视柜、书桌、双门衣柜、三人沙发。
- **首页实时正交 3D 预览**
  - 纯正交投影避免透视畸变，支持双轴拖拽旋转与 `正视 / 侧视 / 等轴 / 俯视` 快捷视角。
  - 尺寸标注气泡自动避让不重叠；支持 4 种半透明材质配色（冰蓝 / 青碧 / 琥珀 / 珊瑚）与透明度调节。
- **1:1 真实比例 AR 预览**
  - 基于 `io.github.sceneview:arsceneview` 渲染，1 单位严格等于 1 米，物体底面贴合地面 `y = 0`。
  - 渲染半透明立方体、12 条棱边支架、白色地面外框及自适应文字尺寸标注。
  - 支持点击平面/一键居中放置、单指拖动移动、双指绕 Y 轴旋转；**严格锁定 `scale = 1f`，禁用双指缩放**，确保比例真实可信。
- **无 ARCore / 鸿蒙设备兼容降级**
  - 在 `AndroidManifest.xml` 中将 `CAMERA` 硬件特性设为非必需，并将 `com.google.ar.core` 标记为 `optional`。
  - 运行时自动检测 Google ARCore、Play 商店 / GMS、华为 AR Engine 与模拟器环境，在不支持 ARCore 的设备上平滑切换为 **CameraX 实时画面 + 锁定比例线框叠加** 的兼容预览模式（无相机时回退至深色网格工作台）。
  - 针对无 GMS / 模拟器环境做了检测保护与防抖，避免重复触发 Play Store 安装服务绑定异常。

### 单文件网页版（`product_intro.html`）
- 零外部依赖的单文件 HTML 页面，直接用浏览器打开即可使用。
- 包含产品介绍、选型对比、交互式尺寸配置、二维码分享与手机端尺寸预览、真实比例 `.glb` 模型导出以及浏览器摄像头叠加预览功能。

---

## 技术栈

| 类别 | 组件 / 版本 |
| --- | --- |
| 语言与 UI | Kotlin `2.4.21`、Jetpack Compose（BOM `2026.06.01`）、Material 3 |
| 构建工具 | AGP `9.1.1`、Gradle Kotlin DSL |
| AR 与 3D | SceneView AR `4.83.1`（含 Filament 与 ARCore） |
| 兼容模式相机 | AndroidX CameraX `1.5.0` |
| 图片加载 | Coil Compose `2.7.0` |
| 字体 | 本地打包 `Space Grotesk` 与 `JetBrains Mono` |
| 测试 | JUnit `4.13.2`、Robolectric `4.16.1` |

---

## 环境与权限说明

- **最低系统版本**：Android 7.0（`minSdk 24`）
- **目标 / 编译 SDK**：`37`
- **应用包名**：`com.aistudio.arsizepreview.qvxkrm`（代码 `namespace` 为 `com.example`）
- **权限**：仅申请运行时 `CAMERA` 权限，用于 AR 平面识别与兼容模式相机背景预览。
- **包可见性（`<queries>`）**：声明查询 `com.google.ar.core`、`com.android.vending`、`com.google.android.gms` 与 `com.huawei.arengine.service`，用于准确判断设备 AR 能力。

---

## 目录结构

```text
.
├── app/
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt                  # 入口 Activity，Edge-to-Edge 与页面切换
│       │   │   ├── ar/
│       │   │   │   ├── ArCompatibility.kt           # ARCore / GMS / 鸿蒙 / 模拟器兼容检测
│       │   │   │   └── ArEngineAdapter.kt           # 空间物体状态与跟踪引导文案
│       │   │   ├── model/
│       │   │   │   └── BoxDimensions.kt             # 单位换算、尺寸校验、配色与 8 组预设
│       │   │   └── ui/
│       │   │       ├── components/
│       │   │       │   ├── CompatInfoBottomSheet.kt # AR 引擎与鸿蒙兼容说明弹窗
│       │   │       │   └── IsometricBoxCanvas.kt    # 正交 3D 预览画布与防重叠标注
│       │   │       ├── screens/
│       │   │       │   ├── HomeScreen.kt            # 首页尺寸配置与预设选择（适配平板）
│       │   │       │   ├── ArPreviewScreen.kt       # 全屏 AR 预览与手势交互
│       │   │       │   └── SpatialFallbackPreview.kt # CameraX 兼容预览模式
│       │   │       ├── state/AppViewModel.kt        # 状态管理与兼容性刷新防抖
│       │   │       └── theme/                       # Material 3 配色、字体与主题
│       │   └── res/                                 # 图标、横幅、本地字体与字符串资源
│       └── test/java/com/example/
│           └── ExampleUnitTest.kt                   # 尺寸换算、边界校验与预设单元测试
├── .github/workflows/build-apk.yml                  # GitHub Actions 自动构建 Debug APK
├── gradle/libs.versions.toml                        # 依赖版本目录
├── product_intro.html                               # 单文件产品介绍与在线体验页
└── README.md
```

---

## 本地构建与测试

### 前置要求
- JDK 21
- Android SDK（与 `compileSdk 37` 匹配）

### 常用命令

```bash
# 构建 Debug APK
./gradlew :app:assembleDebug

# 运行本地单元测试
./gradlew :app:testDebugUnitTest
```

构建完成后，APK 输出路径为：
```text
app/build/outputs/apk/debug/app-debug.apk
```

> 仓库 `.gitignore` 已排除 `*.apk`、`*.aab` 与 `debug.keystore`，避免构建产物和签名密钥被误提交到远程仓库。

---

## 通过 GitHub Actions 获取 APK

仓库已配置 [`.github/workflows/build-apk.yml`](./.github/workflows/build-apk.yml)，推送到 `main` / `master` 分支或手动触发时会自动编译 Debug APK：

1. 打开仓库的 **Actions** 页面，点击对应的 **`Build Android APK`** 成功运行记录。
2. 滚动到页面底部的 **Artifacts** 区域。
3. 下载 **`ar-size-preview-debug-apk`**（需登录 GitHub 账号，产物默认保留 30 天）。
4. 解压后得到 `app-debug.apk`，传至 Android 手机即可安装体验。

---

## 使用提示

- 首次在支持 ARCore 的设备上使用时，请缓慢移动手机扫描有纹理的水平地面或桌面。
- 若手机未安装 Google ARCore 或使用鸿蒙设备，应用会自动进入兼容空间预览模式，可继续调整物体位置与角度进行目测对比。
- 实际 AR 测量精度受光照、地面纹理及传感器状态影响，关键安装场景（如嵌入式橱柜）建议配合卷尺复核。
