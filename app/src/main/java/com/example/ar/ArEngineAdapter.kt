package com.example.ar

import com.example.model.BoxDimensions

/**
 * 统一的端侧空间追踪引擎抽象接口。
 *
 * 当前项目内置：
 * 1. Google ARCore 实现（通过 SceneView 4.83.1 ARSceneView 在 ARPreviewScreen 中驱动）
 * 2. 无 GMS / 鸿蒙兼容预览模式（CameraX 实时透视 + 锁定比例 3D 线框叠加）
 *
 * 如需在纯 HMS / 鸿蒙设备上线原生 SLAM 平面检测，只需新增实现类接入
 * HUAWEI AR Engine SDK（com.huawei.hiar:arenginesdk），无需改动业务层尺寸模型与 UI 交互。
 */
data class SpatialBoxState(
    val isPlaced: Boolean = false,
    val offsetX: Float = 0f,
    val offsetZ: Float = 0f,
    val yawDegrees: Float = 0f,
    val dimensions: BoxDimensions = BoxDimensions()
) {
    /** 严禁缩放，始终返回 1:1 真实世界比例 */
    val lockedScale: Float = 1f
}

enum class ArTrackingStatus(val message: String) {
    INITIALIZING("正在启动 AR 会话..."),
    SCANNING_PLANE("请缓慢移动手机扫描地面"),
    PLANE_READY("已检测到平面，点击屏幕或下方按钮放置物体"),
    OBJECT_PLACED("单指拖动移动 · 双指旋转 · 尺寸已锁定 1:1"),
    TRACKING_LIMITED_LIGHT("光线偏暗，请移至明亮区域"),
    TRACKING_LIMITED_MOTION("移动过快，请放慢速度"),
    TRACKING_LIMITED_FEATURES("画面纹理较少，请对准有纹理的地面"),
    FALLBACK_CAMERA("兼容预览模式：拖动调整位置 · 双指/按钮旋转（非真实 SLAM 锚定）")
}
