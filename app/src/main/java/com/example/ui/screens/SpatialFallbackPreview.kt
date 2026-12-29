package com.example.ui.screens

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.BoxColorOption
import com.example.model.BoxDimensions
import com.example.model.LengthUnit
import com.example.ui.components.IsometricBoxCanvas
import kotlin.math.roundToInt

/**
 * 鸿蒙 / 无 GMS / 无 ARCore 设备的端侧兼容空间预览模式。
 *
 * 使用 CameraX 开启真实后置摄像头实时画面，并在其上叠加按真实长宽高比例绘制的
 * 半透明 3D 立方体。支持单指拖动移动与双指旋转（严格锁定比例，忽略双指缩放）。
 * 若设备无可用摄像头（如部分模拟器环境），自动呈现深蓝建筑网格背景。
 */
@Composable
fun SpatialFallbackPreview(
    dimensions: BoxDimensions,
    colorOption: BoxColorOption,
    opacity: Float,
    unit: LengthUnit,
    hasCameraPermission: Boolean,
    yawDegrees: Float,
    onYawChange: (Float) -> Unit,
    resetTrigger: Int,
    modifier: Modifier = Modifier
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var cameraAvailable by remember { mutableStateOf(hasCameraPermission) }
    val latestYaw by rememberUpdatedState(yawDegrees)
    val latestOnYawChange by rememberUpdatedState(onYawChange)

    LaunchedEffect(resetTrigger) {
        offsetX = 0f
        offsetY = 0f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A141E),
                        Color(0xFF102231),
                        Color(0xFF081018)
                    )
                )
            )
            .pointerInput(Unit) {
                // 单指拖动平移 + 双指旋转，严格忽略 zoom（禁止缩放）
                detectTransformGestures { _, pan, _, rotation ->
                    offsetX += pan.x
                    offsetY += pan.y
                    if (rotation != 0f) {
                        latestOnYawChange((latestYaw + rotation) % 360f)
                    }
                }
            }
    ) {
        if (hasCameraPermission && cameraAvailable) {
            CameraXLiveBackdrop(
                onCameraUnavailable = { cameraAvailable = false },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // 无摄像头时绘制简洁建筑空间参考网格
            Canvas(modifier = Modifier.fillMaxSize()) {
                val horizonY = size.height * 0.44f
                val lineColor = Color(0x2838BDF8)
                val step = 64f
                var x = -size.width
                while (x < size.width * 2f) {
                    drawLine(
                        color = lineColor,
                        start = Offset(size.width / 2f + (x - size.width / 2f) * 0.15f, horizonY),
                        end = Offset(x, size.height),
                        strokeWidth = 1.2f
                    )
                    x += step
                }
                var y = horizonY
                var dy = 18f
                while (y < size.height) {
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.2f
                    )
                    y += dy
                    dy *= 1.24f
                }
            }
        }

        // 叠加按输入长宽高精确比例生成的 3D 半透明立方体
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
        ) {
            IsometricBoxCanvas(
                dimensions = dimensions,
                colorOption = colorOption,
                opacity = opacity,
                unit = unit,
                yawDegrees = yawDegrees,
                pitchDegrees = 18f,
                interactiveRotation = false,
                showFloorGrid = true,
                showDimensionCallouts = true,
                darkBackdrop = true,
                modifier = Modifier.size(320.dp)
            )
        }
    }
}

@Composable
private fun CameraXLiveBackdrop(
    onCameraUnavailable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    DisposableEffect(lifecycleOwner, previewView) {
        var providerRef: ProcessCameraProvider? = null
        val future = runCatching { ProcessCameraProvider.getInstance(context) }.getOrNull()
        if (future == null) {
            onCameraUnavailable()
            return@DisposableEffect onDispose {}
        }

        future.addListener({
            runCatching {
                val cameraProvider = future.get()
                providerRef = cameraProvider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = CameraSelector.DEFAULT_BACK_CAMERA
                if (cameraProvider.hasCamera(selector)) {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
                } else {
                    onCameraUnavailable()
                }
            }.onFailure {
                onCameraUnavailable()
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            runCatching { providerRef?.unbindAll() }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
