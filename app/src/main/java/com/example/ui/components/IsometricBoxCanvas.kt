package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BoxColorOption
import com.example.model.BoxDimensions
import com.example.model.LengthUnit
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * 正交等轴测 3D 立方体实时预览画布。
 *
 * - 采用无畸变正交投影：任意视角下竖直棱边始终严格垂直平行，消除长柱体“歪斜”错觉。
 * - 支持双轴自由拖动旋转：水平拖动调整偏航角 (Yaw)，垂直拖动调整俯仰角 (Pitch)。
 * - 自动根据 8 顶点投影包围盒动态缩放，预留边缘标签边距，防止标签重叠或越界裁剪。
 */
@Composable
fun IsometricBoxCanvas(
    dimensions: BoxDimensions,
    colorOption: BoxColorOption,
    opacity: Float,
    unit: LengthUnit,
    modifier: Modifier = Modifier,
    yawDegrees: Float = 32f,
    pitchDegrees: Float = 18f,
    interactiveRotation: Boolean = true,
    onAngleChange: ((yaw: Float, pitch: Float) -> Unit)? = null,
    showFloorGrid: Boolean = true,
    showDimensionCallouts: Boolean = true,
    darkBackdrop: Boolean = false
) {
    val latestYaw by rememberUpdatedState(yawDegrees)
    val latestPitch by rememberUpdatedState(pitchDegrees)
    val latestOnAngleChange by rememberUpdatedState(onAngleChange)

    val animLength by animateFloatAsState(
        targetValue = dimensions.lengthM,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "anim_length"
    )
    val animWidth by animateFloatAsState(
        targetValue = dimensions.widthM,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "anim_width"
    )
    val animHeight by animateFloatAsState(
        targetValue = dimensions.heightM,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "anim_height"
    )
    val animYaw by animateFloatAsState(
        targetValue = yawDegrees,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "anim_yaw"
    )
    val animPitch by animateFloatAsState(
        targetValue = pitchDegrees,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "anim_pitch"
    )

    val textMeasurer = rememberTextMeasurer()
    val gridColor = if (darkBackdrop) {
        Color(0x3838BDF8)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.48f)
    }
    val axisGridColor = if (darkBackdrop) {
        Color(0x6638BDF8)
    } else {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
    }
    val calloutBg = if (darkBackdrop) {
        Color(0xDD0B1722)
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
    }
    val calloutTextColor = if (darkBackdrop) {
        Color(0xFFE0F2FE)
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val primaryEdge = if (darkBackdrop) colorOption.edgeColor else colorOption.color

    val dragModifier = if (interactiveRotation && onAngleChange != null) {
        Modifier.pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                do {
                    val event = awaitPointerEvent()
                    val first = event.changes.firstOrNull() ?: break
                    if (event.changes.size == 1 && first.pressed) {
                        val delta = first.positionChange()
                        if (delta.x != 0f || delta.y != 0f) {
                            first.consume()
                            val nextYaw = (latestYaw + delta.x * 0.45f)
                            val nextPitch = (latestPitch + delta.y * 0.35f).coerceIn(0f, 78f)
                            latestOnAngleChange?.invoke(nextYaw, nextPitch)
                        }
                    }
                } while (event.changes.any { it.pressed })
            }
        }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .then(dragModifier)
    ) {
        val w = size.width
        val h = size.height
        if (w < 40f || h < 40f) return@Canvas

        val density = this.density
        val padH = if (showDimensionCallouts) 58.dp.toPx() else 20.dp.toPx()
        val padTop = if (showDimensionCallouts) 18.dp.toPx() else 14.dp.toPx()
        val padBottom = if (showDimensionCallouts) 42.dp.toPx() else 16.dp.toPx()

        val availW = (w - padH * 2f).coerceAtLeast(40f)
        val availH = (h - padTop - padBottom).coerceAtLeast(40f)

        val yawRad = Math.toRadians(animYaw.toDouble())
        val pitchRad = Math.toRadians(animPitch.toDouble())
        val cosY = cos(yawRad).toFloat()
        val sinY = sin(yawRad).toFloat()
        val cosP = cos(pitchRad).toFloat()
        val sinP = sin(pitchRad).toFloat()

        val hx = animLength * 0.5f
        val hz = animWidth * 0.5f
        val y0 = 0f
        val y1 = animHeight

        // 8 vertices centered around (0, y1/2, 0) for balanced upright rotation
        val rawVerts = arrayOf(
            floatArrayOf(-hx, y0, -hz), // 0 back-left-bottom
            floatArrayOf(hx, y0, -hz),  // 1 back-right-bottom
            floatArrayOf(hx, y0, hz),   // 2 front-right-bottom
            floatArrayOf(-hx, y0, hz),  // 3 front-left-bottom
            floatArrayOf(-hx, y1, -hz), // 4 back-left-top
            floatArrayOf(hx, y1, -hz),  // 5 back-right-top
            floatArrayOf(hx, y1, hz),   // 6 front-right-top
            floatArrayOf(-hx, y1, hz)   // 7 front-left-top
        )

        // Pure orthographic rotation: Y-axis yaw, then X-axis pitch (no perspective skew!)
        fun projectUnit(x: Float, y: Float, z: Float): Triple<Float, Float, Float> {
            val cy = y - animHeight * 0.5f
            val rx = x * cosY - z * sinY
            val rz = x * sinY + z * cosY
            val ry = cy * cosP - rz * sinP
            val depth = cy * sinP + rz * cosP // larger depth = closer to back/further away depending on sign
            return Triple(rx, -ry, depth)
        }

        val unitProjected = rawVerts.map { projectUnit(it[0], it[1], it[2]) }
        val minUx = unitProjected.minOf { it.first }
        val maxUx = unitProjected.maxOf { it.first }
        val minUy = unitProjected.minOf { it.second }
        val maxUy = unitProjected.maxOf { it.second }

        val spanX = (maxUx - minUx).coerceAtLeast(0.05f)
        val spanY = (maxUy - minUy).coerceAtLeast(0.05f)
        val scale = min(availW / spanX, availH / spanY)

        val midUx = (minUx + maxUx) * 0.5f
        val midUy = (minUy + maxUy) * 0.5f
        val screenCenterX = w * 0.5f
        val screenCenterY = padTop + availH * 0.5f

        fun toScreen(x: Float, y: Float, z: Float): Pair<Offset, Float> {
            val (ux, uy, depth) = projectUnit(x, y, z)
            return Pair(
                Offset(
                    x = screenCenterX + (ux - midUx) * scale,
                    y = screenCenterY + (uy - midUy) * scale
                ),
                depth
            )
        }

        // Draw subtle architectural floor grid on plane y = 0
        if (showFloorGrid) {
            val gridHalf = max(animLength, animWidth) * 1.35f
            val steps = 4
            for (i in -steps..steps) {
                val t = (i.toFloat() / steps) * gridHalf
                val isAxis = i == 0
                val p1 = toScreen(-gridHalf, 0f, t).first
                val p2 = toScreen(gridHalf, 0f, t).first
                drawLine(
                    color = if (isAxis) axisGridColor else gridColor,
                    start = p1,
                    end = p2,
                    strokeWidth = (if (isAxis) 1.2f else 0.7f) * density
                )
                val q1 = toScreen(t, 0f, -gridHalf).first
                val q2 = toScreen(t, 0f, gridHalf).first
                drawLine(
                    color = if (isAxis) axisGridColor else gridColor,
                    start = q1,
                    end = q2,
                    strokeWidth = (if (isAxis) 1.2f else 0.7f) * density
                )
            }
        }

        val projected = rawVerts.map { toScreen(it[0], it[1], it[2]) }
        val pts = projected.map { it.first }
        val depths = projected.map { it.second }
        val boxCenter2D = Offset(
            x = pts.map { it.x }.average().toFloat(),
            y = pts.map { it.y }.average().toFloat()
        )

        // Contact shadow under floor footprint
        val shadowPath = Path().apply {
            moveTo(pts[0].x, pts[0].y + 2.dp.toPx())
            lineTo(pts[1].x, pts[1].y + 2.dp.toPx())
            lineTo(pts[2].x, pts[2].y + 2.dp.toPx())
            lineTo(pts[3].x, pts[3].y + 2.dp.toPx())
            close()
        }
        drawPath(
            path = shadowPath,
            color = if (darkBackdrop) {
                Color.Black.copy(alpha = 0.34f)
            } else {
                colorOption.color.copy(alpha = 0.14f)
            }
        )

        // Draw 6 translucent faces sorted back-to-front by average depth
        data class Face(val indices: IntArray, val shade: Float)
        val faces = listOf(
            Face(intArrayOf(0, 1, 2, 3), 0.25f), // bottom
            Face(intArrayOf(0, 1, 5, 4), 0.38f), // back
            Face(intArrayOf(3, 2, 6, 7), 0.56f), // front
            Face(intArrayOf(0, 3, 7, 4), 0.44f), // left
            Face(intArrayOf(1, 2, 6, 5), 0.48f), // right
            Face(intArrayOf(4, 5, 6, 7), 0.70f)  // top
        ).sortedByDescending { f -> f.indices.map { depths[it] }.average() }

        for (face in faces) {
            val path = Path().apply {
                moveTo(pts[face.indices[0]].x, pts[face.indices[0]].y)
                for (k in 1 until face.indices.size) {
                    lineTo(pts[face.indices[k]].x, pts[face.indices[k]].y)
                }
                close()
            }
            val faceAlpha = (opacity * (0.38f + face.shade * 0.52f)).coerceIn(0.10f, 0.74f)
            drawPath(
                path = path,
                color = colorOption.color.copy(alpha = faceAlpha)
            )
        }

        // Hidden-edge detection via deepest corner (only when actually in 3D angle)
        val showDashed = abs(animPitch) > 3f || (abs(animYaw % 90f) > 3f && abs(animYaw % 90f) < 87f)
        val backVertexIdx = depths.indices.maxByOrNull { depths[it] } ?: 0
        val edges = arrayOf(
            0 to 1, 1 to 2, 2 to 3, 3 to 0, // bottom
            4 to 5, 5 to 6, 6 to 7, 7 to 4, // top
            0 to 4, 1 to 5, 2 to 6, 3 to 7  // vertical
        )
        val dashed = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()), 0f)

        for ((a, b) in edges) {
            val isHidden = showDashed && (a == backVertexIdx || b == backVertexIdx)
            val isBottom = a < 4 && b < 4
            drawLine(
                color = if (isHidden) primaryEdge.copy(alpha = 0.42f) else primaryEdge,
                start = pts[a],
                end = pts[b],
                strokeWidth = when {
                    isHidden -> 1.1.dp.toPx()
                    isBottom -> 2.1.dp.toPx()
                    else -> 1.6.dp.toPx()
                },
                cap = StrokeCap.Round,
                pathEffect = if (isHidden) dashed else null
            )
        }

        // Subtle crisp corner dots
        for (idx in pts.indices) {
            if (!(showDashed && idx == backVertexIdx)) {
                drawCircle(
                    color = primaryEdge,
                    radius = (if (idx < 4) 2.2f else 1.8f).dp.toPx(),
                    center = pts[idx]
                )
            }
        }

        // Anti-overlap density-aware dimension callouts
        if (showDimensionCallouts) {
            val labelStyle = TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = calloutTextColor
            )
            val padPillH = 6.dp.toPx()
            val padPillV = 3.dp.toPx()
            val margin = 4.dp.toPx()
            val pushDist = 18.dp.toPx()

            data class Callout(
                val text: String,
                val layout: androidx.compose.ui.text.TextLayoutResult,
                var rect: Rect,
                val anchor: Offset
            )

            fun outwardCenter(a: Offset, b: Offset, extraPush: Float): Offset {
                val mid = Offset((a.x + b.x) * 0.5f, (a.y + b.y) * 0.5f)
                val outVec = Offset(mid.x - boxCenter2D.x, mid.y - boxCenter2D.y)
                val len = hypot(outVec.x.toDouble(), outVec.y.toDouble()).toFloat()
                return if (len > 1f) {
                    Offset(
                        x = mid.x + (outVec.x / len) * extraPush,
                        y = mid.y + (outVec.y / len) * extraPush
                    )
                } else {
                    Offset(mid.x, mid.y + extraPush)
                }
            }

            fun makeCallout(label: String, a: Offset, b: Offset, extraPush: Float): Callout? {
                val edgeLen = hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble()).toFloat()
                if (edgeLen < 12.dp.toPx()) return null // Edge foreshortened into a dot
                val layout = textMeasurer.measure(label, style = labelStyle)
                val boxW = layout.size.width + padPillH * 2f
                val boxH = layout.size.height + padPillV * 2f
                val target = outwardCenter(a, b, extraPush)
                val left = (target.x - boxW * 0.5f).coerceIn(margin, (w - boxW - margin).coerceAtLeast(margin))
                val top = (target.y - boxH * 0.5f).coerceIn(margin, (h - boxH - margin).coerceAtLeast(margin))
                val mid = Offset((a.x + b.x) * 0.5f, (a.y + b.y) * 0.5f)
                return Callout(label, layout, Rect(left, top, left + boxW, top + boxH), mid)
            }

            val lVal = unit.formatValue(unit.convertFrom(dimensions.lengthCm, LengthUnit.CM))
            val wVal = unit.formatValue(unit.convertFrom(dimensions.widthCm, LengthUnit.CM))
            val hVal = unit.formatValue(unit.convertFrom(dimensions.heightCm, LengthUnit.CM))

            // Pick closest (smallest depth) bottom X-edge (Length) and bottom Z-edge (Width)
            val lengthEdge = listOf(3 to 2, 0 to 1)
                .minByOrNull { (a, b) -> (depths[a] + depths[b]) * 0.5f } ?: (3 to 2)
            val widthEdge = listOf(2 to 1, 3 to 0)
                .minByOrNull { (a, b) -> (depths[a] + depths[b]) * 0.5f } ?: (2 to 1)
            // Pick outermost right vertical edge (Height)
            val heightEdge = listOf(0 to 4, 1 to 5, 2 to 6, 3 to 7)
                .maxByOrNull { (a, b) -> (pts[a].x + pts[b].x) * 0.5f } ?: (2 to 6)

            val callouts = mutableListOf<Callout>()
            makeCallout("长 $lVal${unit.shortLabel}", pts[lengthEdge.first], pts[lengthEdge.second], pushDist + 4.dp.toPx())
                ?.let(callouts::add)
            makeCallout("宽 $wVal${unit.shortLabel}", pts[widthEdge.first], pts[widthEdge.second], pushDist + 4.dp.toPx())
                ?.let(callouts::add)
            if (animPitch < 70f) {
                makeCallout("高 $hVal${unit.shortLabel}", pts[heightEdge.first], pts[heightEdge.second], pushDist + 22.dp.toPx())
                    ?.let(callouts::add)
            }

            // Simple iterative collision separation pass so pills NEVER overlap
            val gap = 6.dp.toPx()
            repeat(6) {
                for (i in callouts.indices) {
                    for (j in i + 1 until callouts.size) {
                        val r1 = callouts[i].rect
                        val r2 = callouts[j].rect
                        if (r1.overlaps(r2)) {
                            val overlapY = min(r1.bottom, r2.bottom) - max(r1.top, r2.top) + gap
                            val pushUpFirst = r1.center.y <= r2.center.y
                            val dy = overlapY * 0.5f
                            val newTop1 = (r1.top + if (pushUpFirst) -dy else dy)
                                .coerceIn(margin, (h - r1.height - margin).coerceAtLeast(margin))
                            val newTop2 = (r2.top + if (pushUpFirst) dy else -dy)
                                .coerceIn(margin, (h - r2.height - margin).coerceAtLeast(margin))
                            callouts[i].rect = Rect(r1.left, newTop1, r1.right, newTop1 + r1.height)
                            callouts[j].rect = Rect(r2.left, newTop2, r2.right, newTop2 + r2.height)
                        }
                    }
                }
            }

            // Draw leader ticks + crisp rounded pills
            for (c in callouts) {
                drawLine(
                    color = primaryEdge.copy(alpha = 0.5f),
                    start = c.anchor,
                    end = c.rect.center,
                    strokeWidth = 0.9.dp.toPx()
                )
                drawRoundRect(
                    color = calloutBg,
                    topLeft = c.rect.topLeft,
                    size = Size(c.rect.width, c.rect.height),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    color = primaryEdge.copy(alpha = 0.65f),
                    topLeft = c.rect.topLeft,
                    size = Size(c.rect.width, c.rect.height),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round)
                )
                drawText(
                    textLayoutResult = c.layout,
                    topLeft = Offset(c.rect.left + padPillH, c.rect.top + padPillV)
                )
            }
        }
    }
}
