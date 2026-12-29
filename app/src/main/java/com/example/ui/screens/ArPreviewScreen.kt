package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.provider.Settings
import android.view.MotionEvent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.RotateLeft
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ar.ArCompatibilityReport
import com.example.ar.ArTrackingStatus
import com.example.model.BoxColorOption
import com.example.model.BoxDimensions
import com.example.model.LengthUnit
import com.example.ui.theme.DimensionMonoMedium
import com.example.ui.theme.DimensionMonoSmall
import com.example.ui.theme.HudDarkBorder
import com.example.ui.theme.HudDarkGlass
import com.example.ui.theme.HudSuccess
import com.example.ui.theme.HudWarning
import com.google.ar.core.Anchor
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.Plane
import com.google.ar.core.TrackingFailureReason
import com.google.ar.core.TrackingState
import dev.romainguy.kotlin.math.Float3
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.arcore.createAnchorOrNull
import io.github.sceneview.ar.arcore.firstByTypeOrNull
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.gesture.MoveGestureDetector
import io.github.sceneview.gesture.RotateGestureDetector
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberOnGestureListener
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.max
import kotlin.math.min

private val HORIZONTAL_PLANE_TYPES = setOf(Plane.Type.HORIZONTAL_UPWARD_FACING)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArPreviewScreen(
    dimensions: BoxDimensions,
    unit: LengthUnit,
    colorOption: BoxColorOption,
    boxOpacity: Float,
    compatibilityReport: ArCompatibilityReport?,
    onBack: () -> Unit,
    onOpenCompatInfo: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequestedOnce by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionRequestedOnce = true
    }

    // 进入页面后自动请求相机权限
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var forceFallbackMode by remember(compatibilityReport) {
        mutableStateOf(compatibilityReport?.canUseRealArCore != true)
    }
    var arUnavailableReason by remember { mutableStateOf<String?>(null) }
    var trackingStatus by remember { mutableStateOf(ArTrackingStatus.INITIALIZING) }
    var isPlaced by remember { mutableStateOf(false) }
    var hasHorizontalPlane by remember { mutableStateOf(false) }
    var yawDegrees by remember { mutableFloatStateOf(30f) }
    var resetCounter by remember { mutableIntStateOf(0) }
    var placeCenterTrigger by remember { mutableIntStateOf(0) }
    var selectedColor by remember(colorOption) { mutableStateOf(colorOption) }

    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when {
            !hasCameraPermission -> {
                CameraPermissionScreen(
                    deniedOnce = permissionRequestedOnce,
                    onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onOpenSettings = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                        context.startActivity(intent)
                    },
                    onEnterStudioFallback = {
                        forceFallbackMode = true
                        hasCameraPermission = false
                        // 允许用户在拒绝相机权限时返回或查看说明
                        onBack()
                    }
                )
            }

            !forceFallbackMode -> {
                RealArCoreScene(
                    dimensions = dimensions,
                    colorOption = selectedColor,
                    boxOpacity = boxOpacity,
                    yawDegrees = yawDegrees,
                    onYawChange = { yawDegrees = it },
                    resetTrigger = resetCounter,
                    placeCenterTrigger = placeCenterTrigger,
                    onTrackingStatusChange = { trackingStatus = it },
                    onPlaneDetectedChange = { hasHorizontalPlane = it },
                    onPlacedChange = { isPlaced = it },
                    onFallbackRequired = { reason ->
                        arUnavailableReason = reason
                        forceFallbackMode = true
                        trackingStatus = ArTrackingStatus.FALLBACK_CAMERA
                    }
                )
            }

            else -> {
                LaunchedEffect(Unit) {
                    trackingStatus = ArTrackingStatus.FALLBACK_CAMERA
                }
                SpatialFallbackPreview(
                    dimensions = dimensions,
                    colorOption = selectedColor,
                    opacity = boxOpacity,
                    unit = unit,
                    hasCameraPermission = hasCameraPermission,
                    yawDegrees = yawDegrees,
                    onYawChange = { yawDegrees = it },
                    resetTrigger = resetCounter
                )
            }
        }

        // 扫描准星（仅真实 AR 模式、已检测到地面且未放置时显示）
        AnimatedVisibility(
            visible = hasCameraPermission && !forceFallbackMode && !isPlaced,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            CenterPlacementReticle(planeReady = hasHorizontalPlane)
        }

        // 顶部简洁透明 HUD 操作栏
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = topInset + 10.dp, start = 14.dp, end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 返回按钮（48dp 触控热区）
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("ar_back_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = HudDarkGlass,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // 锁定 1:1 尺寸徽章
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = HudDarkGlass,
                    border = BorderStroke(1.dp, HudDarkBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = selectedColor.edgeColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${dimensions.formatCm()} · 1:1 锁定",
                            style = DimensionMonoSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }

                // 兼容说明按钮
                IconButton(
                    onClick = onOpenCompatInfo,
                    modifier = Modifier.testTag("ar_compat_info_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = HudDarkGlass,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = stringResource(R.string.cd_compat_info),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 引导状态提示条
            if (hasCameraPermission) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HudDarkGlass,
                    border = BorderStroke(
                        1.dp,
                        when {
                            forceFallbackMode -> HudWarning.copy(alpha = 0.6f)
                            isPlaced || hasHorizontalPlane -> HudSuccess.copy(alpha = 0.6f)
                            else -> Color.White.copy(alpha = 0.18f)
                        }
                    ),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!forceFallbackMode && !hasHorizontalPlane && !isPlaced) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = selectedColor.edgeColor,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Layers,
                                contentDescription = null,
                                tint = if (forceFallbackMode) HudWarning else HudSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = arUnavailableReason?.takeIf { forceFallbackMode }
                                ?.let { "$it · 已切换兼容预览" }
                                ?: trackingStatus.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // 底部全屏简洁操作栏
        if (hasCameraPermission) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = bottomInset + 14.dp, start = 14.dp, end = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 真实尺寸详细读数卡片（FlowRow 适配窄屏，杜绝横向裁剪）
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HudDarkGlass,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                ) {
                    FlowRow(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = dimensions.formatMeters(),
                            style = DimensionMonoMedium,
                            color = selectedColor.edgeColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "占地 ${dimensions.formatFootprintArea()}",
                            style = DimensionMonoSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "体积 ${dimensions.formatVolume()}",
                            style = DimensionMonoSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // 自动放置按钮（仅 ARCore 已检测到平面但尚未放置时高亮）
                AnimatedVisibility(visible = !forceFallbackMode && hasHorizontalPlane && !isPlaced) {
                    Button(
                        onClick = { placeCenterTrigger++ },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = selectedColor.color,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("ar_place_center_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddLocationAlt,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_place_here),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 快捷操控栏：重置 / 左右旋转45° / 换色 / 模式切换
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = HudDarkGlass,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 重置按钮
                        IconButton(
                            onClick = {
                                resetCounter++
                                yawDegrees = 30f
                            },
                            modifier = Modifier.testTag("ar_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.cd_reset),
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // 左转 45°
                        IconButton(
                            onClick = { yawDegrees = (yawDegrees - 45f) % 360f },
                            modifier = Modifier.testTag("ar_rotate_left_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.RotateLeft,
                                contentDescription = stringResource(R.string.cd_rotate_left),
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // 右转 45°
                        IconButton(
                            onClick = { yawDegrees = (yawDegrees + 45f) % 360f },
                            modifier = Modifier.testTag("ar_rotate_right_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.RotateRight,
                                contentDescription = stringResource(R.string.cd_rotate_right),
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        // 循环切换立方体半透明配色
                        IconButton(
                            onClick = {
                                val list = BoxColorOption.entries
                                val nextIdx = (list.indexOf(selectedColor) + 1) % list.size
                                selectedColor = list[nextIdx]
                            },
                            modifier = Modifier.testTag("ar_cycle_color_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(selectedColor.color, CircleShape)
                            )
                        }

                        // 如果设备支持 ARCore，允许在 AR 与兼容模式间切换
                        if (compatibilityReport?.canUseRealArCore == true) {
                            IconButton(
                                onClick = {
                                    forceFallbackMode = !forceFallbackMode
                                    resetCounter++
                                },
                                modifier = Modifier.testTag("ar_switch_mode_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = stringResource(R.string.cd_switch_mode),
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 基于 SceneView 4.83.1 + ARCore 的真实 1:1 比例 AR 放置场景。
 * 严格遵循：
 * - 1 世界单位 = 1 米
 * - 底面贴合水平平面 (y = 0)
 * - 半透明主体立方体 + 12 条发光轮廓棱边 + 顶部 3D 尺寸标签
 * - 单指拖动移动、双指 Y 轴旋转、严禁捏合缩放（scale 锁死 1f）
 */
@Composable
private fun RealArCoreScene(
    dimensions: BoxDimensions,
    colorOption: BoxColorOption,
    boxOpacity: Float,
    yawDegrees: Float,
    onYawChange: (Float) -> Unit,
    resetTrigger: Int,
    placeCenterTrigger: Int,
    onTrackingStatusChange: (ArTrackingStatus) -> Unit,
    onPlaneDetectedChange: (Boolean) -> Unit,
    onPlacedChange: (Boolean) -> Unit,
    onFallbackRequired: (String) -> Unit
) {
    val engine = rememberEngine()
    val materialLoader = rememberMaterialLoader(engine)
    val cameraNode = rememberARCameraNode(engine)

    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    val latestFrameRef = remember { AtomicReference<Frame?>(null) }
    var activeAnchor by remember { mutableStateOf<Anchor?>(null) }
    var planeReady by remember { mutableStateOf(false) }

    // 真实米制尺寸（X: 长, Y: 高, Z: 宽）
    val lengthM = dimensions.lengthM
    val widthM = dimensions.widthM
    val heightM = dimensions.heightM
    val maxSideM = max(max(lengthM, widthM), heightM)
    val edgeThickness = (min(min(lengthM, widthM), heightM) * 0.018f).coerceIn(0.006f, 0.016f)

    // Filament 半透明材质 + 高对比轮廓边材质
    val bodyMaterial = remember(materialLoader, colorOption, boxOpacity) {
        materialLoader.createColorInstance(
            color = colorOption.color.copy(alpha = boxOpacity),
            metallic = 0.0f,
            roughness = 0.38f,
            reflectance = 0.5f
        )
    }
    val edgeMaterial = remember(materialLoader, colorOption) {
        materialLoader.createUnlitColorInstance(color = colorOption.edgeColor)
    }
    val floorBorderMaterial = remember(materialLoader) {
        materialLoader.createUnlitColorInstance(color = Color.White)
    }

    DisposableEffect(bodyMaterial) {
        onDispose {
            runCatching { materialLoader.destroyMaterialInstance(bodyMaterial) }
        }
    }
    DisposableEffect(edgeMaterial) {
        onDispose {
            runCatching { materialLoader.destroyMaterialInstance(edgeMaterial) }
        }
    }
    DisposableEffect(floorBorderMaterial) {
        onDispose {
            runCatching { materialLoader.destroyMaterialInstance(floorBorderMaterial) }
        }
    }

    fun replaceAnchor(newAnchor: Anchor?) {
        val prev = activeAnchor
        activeAnchor = newAnchor
        onPlacedChange(newAnchor != null)
        if (prev != null && prev != newAnchor) {
            runCatching { prev.detach() }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { activeAnchor?.detach() }
        }
    }

    // 重置按钮触发清除锚点
    LaunchedEffect(resetTrigger) {
        if (resetTrigger > 0) {
            replaceAnchor(null)
            onTrackingStatusChange(
                if (planeReady) ArTrackingStatus.PLANE_READY else ArTrackingStatus.SCANNING_PLANE
            )
        }
    }

    // 一键居中放置到检测到的水平平面
    LaunchedEffect(placeCenterTrigger) {
        if (placeCenterTrigger > 0 && viewportSize.width > 0 && viewportSize.height > 0) {
            val frame = latestFrameRef.get() ?: return@LaunchedEffect
            val hit = frame.hitTest(viewportSize.width / 2f, viewportSize.height / 2f)
                .firstByTypeOrNull(planeTypes = HORIZONTAL_PLANE_TYPES)
            val newAnchor = hit?.createAnchorOrNull()
            if (newAnchor != null) {
                replaceAnchor(newAnchor)
                onTrackingStatusChange(ArTrackingStatus.OBJECT_PLACED)
            }
        }
    }

    val latestAnchor by rememberUpdatedState(activeAnchor)
    val latestYaw by rememberUpdatedState(yawDegrees)
    val latestOnYawChange by rememberUpdatedState(onYawChange)

    val gestureListener = rememberOnGestureListener(
        onSingleTapConfirmed = { motionEvent: MotionEvent, _ ->
            val frame = latestFrameRef.get() ?: return@rememberOnGestureListener
            val hit = frame.hitTest(motionEvent.x, motionEvent.y)
                .firstByTypeOrNull(planeTypes = HORIZONTAL_PLANE_TYPES)
            val newAnchor = hit?.createAnchorOrNull()
            if (newAnchor != null) {
                replaceAnchor(newAnchor)
                onTrackingStatusChange(ArTrackingStatus.OBJECT_PLACED)
            }
        },
        onMove = { detector: MoveGestureDetector, motionEvent: MotionEvent, _ ->
            // 单指拖动：沿水平地面重新锚定位置
            if (latestAnchor != null && motionEvent.pointerCount == 1) {
                val frame = latestFrameRef.get() ?: return@rememberOnGestureListener
                val ev = detector.currentMotionEvent ?: motionEvent
                val hit = frame.hitTest(ev.x, ev.y)
                    .firstByTypeOrNull(planeTypes = HORIZONTAL_PLANE_TYPES)
                val movedAnchor = hit?.createAnchorOrNull()
                if (movedAnchor != null) {
                    replaceAnchor(movedAnchor)
                }
            }
        },
        onRotate = { detector: RotateGestureDetector, _, _ ->
            // 双指旋转：仅绕 Y 轴偏航旋转，保持物体直立贴地
            if (latestAnchor != null) {
                val deltaDeg = Math.toDegrees((detector.currentAngle - detector.previousAngle).toDouble()).toFloat()
                if (deltaDeg.isFinite()) {
                    latestOnYawChange((latestYaw - deltaDeg) % 360f)
                }
            }
        },
        onScaleBegin = { _, _, _ -> /* 严格禁止捏合缩放 */ },
        onScale = { _, _, _ -> /* 尺寸已锁定为 1:1 真实世界比例 */ },
        onScaleEnd = { _, _, _ -> /* no-op */ }
    )

    ARSceneView(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { viewportSize = it },
        engine = engine,
        materialLoader = materialLoader,
        cameraNode = cameraNode,
        planeFindingMode = Config.PlaneFindingMode.HORIZONTAL,
        planeRenderer = true,
        onSessionUpdated = { session, frame ->
            latestFrameRef.set(frame)
            val trackingHorizontal = runCatching {
                session.getAllTrackables(Plane::class.java).any { plane ->
                    plane.type == Plane.Type.HORIZONTAL_UPWARD_FACING &&
                        plane.trackingState == TrackingState.TRACKING
                }
            }.getOrDefault(false)

            if (trackingHorizontal != planeReady) {
                planeReady = trackingHorizontal
                onPlaneDetectedChange(trackingHorizontal)
            }

            val failureReason = frame.camera.trackingFailureReason
            val status = when {
                activeAnchor != null -> ArTrackingStatus.OBJECT_PLACED
                failureReason == TrackingFailureReason.INSUFFICIENT_LIGHT -> ArTrackingStatus.TRACKING_LIMITED_LIGHT
                failureReason == TrackingFailureReason.EXCESSIVE_MOTION -> ArTrackingStatus.TRACKING_LIMITED_MOTION
                failureReason == TrackingFailureReason.INSUFFICIENT_FEATURES -> ArTrackingStatus.TRACKING_LIMITED_FEATURES
                trackingHorizontal -> ArTrackingStatus.PLANE_READY
                else -> ArTrackingStatus.SCANNING_PLANE
            }
            onTrackingStatusChange(status)
        },
        onTrackingFailureChanged = { reason ->
            if (activeAnchor == null && reason != null) {
                when (reason) {
                    TrackingFailureReason.INSUFFICIENT_LIGHT ->
                        onTrackingStatusChange(ArTrackingStatus.TRACKING_LIMITED_LIGHT)
                    TrackingFailureReason.EXCESSIVE_MOTION ->
                        onTrackingStatusChange(ArTrackingStatus.TRACKING_LIMITED_MOTION)
                    TrackingFailureReason.INSUFFICIENT_FEATURES ->
                        onTrackingStatusChange(ArTrackingStatus.TRACKING_LIMITED_FEATURES)
                    else -> Unit
                }
            }
        },
        onSessionFailure = { failure ->
            onFallbackRequired("ARCore 会话启动失败 (${failure.javaClass.simpleName})")
        },
        onSessionFailed = { ex ->
            onFallbackRequired("ARCore 不可用 (${ex.javaClass.simpleName})")
        },
        onARCoreAvailability = { availability ->
            if (availability?.name in setOf("Unsupported", "NotInstalled", "NeedsUpdate", "CheckFailed", "SessionFailed")) {
                onFallbackRequired("当前环境暂不支持 ARCore")
            }
        },
        onGestureListener = gestureListener
    ) {
        activeAnchor?.let { anchor ->
            AnchorNode(
                anchor = anchor,
                updateAnchorPose = true
            ) {
                // scale 恒定锁死为 Float3(1f, 1f, 1f)，严格保持真实物理米制比例
                Node(
                    position = Float3(0f, 0f, 0f),
                    rotation = Float3(0f, yawDegrees, 0f),
                    scale = Float3(1f, 1f, 1f)
                ) {
                    // 半透明主体盒子：底面严格贴合地面 y = 0
                    CubeNode(
                        size = Float3(lengthM, heightM, widthM),
                        center = Float3(0f, heightM / 2f, 0f),
                        materialInstance = bodyMaterial
                    )

                    val hx = lengthM / 2f
                    val hz = widthM / 2f
                    val t = edgeThickness

                    // 4 条底面白色接触边框（清晰标识地面占地边界）
                    CubeNode(
                        size = Float3(lengthM + t, t, t),
                        center = Float3(0f, t / 2f, hz),
                        materialInstance = floorBorderMaterial
                    )
                    CubeNode(
                        size = Float3(lengthM + t, t, t),
                        center = Float3(0f, t / 2f, -hz),
                        materialInstance = floorBorderMaterial
                    )
                    CubeNode(
                        size = Float3(t, t, widthM + t),
                        center = Float3(-hx, t / 2f, 0f),
                        materialInstance = floorBorderMaterial
                    )
                    CubeNode(
                        size = Float3(t, t, widthM + t),
                        center = Float3(hx, t / 2f, 0f),
                        materialInstance = floorBorderMaterial
                    )

                    // 4 条顶面发光棱边
                    CubeNode(
                        size = Float3(lengthM + t, t, t),
                        center = Float3(0f, heightM, hz),
                        materialInstance = edgeMaterial
                    )
                    CubeNode(
                        size = Float3(lengthM + t, t, t),
                        center = Float3(0f, heightM, -hz),
                        materialInstance = edgeMaterial
                    )
                    CubeNode(
                        size = Float3(t, t, widthM + t),
                        center = Float3(-hx, heightM, 0f),
                        materialInstance = edgeMaterial
                    )
                    CubeNode(
                        size = Float3(t, t, widthM + t),
                        center = Float3(hx, heightM, 0f),
                        materialInstance = edgeMaterial
                    )

                    // 4 条竖直棱边
                    CubeNode(
                        size = Float3(t, heightM, t),
                        center = Float3(-hx, heightM / 2f, -hz),
                        materialInstance = edgeMaterial
                    )
                    CubeNode(
                        size = Float3(t, heightM, t),
                        center = Float3(hx, heightM / 2f, -hz),
                        materialInstance = edgeMaterial
                    )
                    CubeNode(
                        size = Float3(t, heightM, t),
                        center = Float3(-hx, heightM / 2f, hz),
                        materialInstance = edgeMaterial
                    )
                    CubeNode(
                        size = Float3(t, heightM, t),
                        center = Float3(hx, heightM / 2f, hz),
                        materialInstance = edgeMaterial
                    )

                    // 悬浮于立方体上方的 3D 尺寸标注（按物体比例自适应高度与间距，始终朝向相机）
                    val labelHeightM = (maxSideM * 0.14f).coerceIn(0.08f, 0.18f)
                    val labelGapM = (heightM * 0.12f).coerceIn(0.08f, 0.22f)
                    TextNode(
                        text = dimensions.formatCm(),
                        fontSize = 42f,
                        textColor = AndroidColor.WHITE,
                        backgroundColor = colorOption.color.copy(alpha = 0.88f).toArgb(),
                        heightMeters = labelHeightM,
                        position = Float3(0f, heightM + labelGapM, 0f),
                        cameraPositionProvider = { cameraNode.worldPosition }
                    )
                }
            }
        }
    }
}

@Composable
private fun CenterPlacementReticle(planeReady: Boolean) {
    val ringColor = if (planeReady) HudSuccess else Color.White.copy(alpha = 0.65f)
    Surface(
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(2.dp, ringColor),
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(ringColor, CircleShape)
            )
        }
    }
}

@Composable
private fun CameraPermissionScreen(
    deniedOnce: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onEnterStudioFallback: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A141E))
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF101F2D),
            border = BorderStroke(1.dp, HudDarkBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0C3A56),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.permission_camera_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = stringResource(R.string.permission_camera_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = if (deniedOnce) onOpenSettings else onRequestPermission,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("grant_camera_permission_button")
                ) {
                    Text(
                        text = if (deniedOnce) {
                            stringResource(R.string.btn_open_settings)
                        } else {
                            stringResource(R.string.btn_grant_permission)
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onEnterStudioFallback,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("permission_back_button")
                ) {
                    Text(
                        text = stringResource(R.string.btn_back),
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}
