package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ArBoxAmber
import com.example.ui.theme.ArBoxCoral
import com.example.ui.theme.ArBoxCyan
import com.example.ui.theme.ArBoxTeal
import java.util.Locale
import kotlin.math.abs

/**
 * 尺寸输入单位
 */
enum class LengthUnit(
    val shortLabel: String,
    val displayName: String,
    val toMetersFactor: Float,
    val fromMetersFactor: Float
) {
    CM(
        shortLabel = "cm",
        displayName = "厘米",
        toMetersFactor = 0.01f,
        fromMetersFactor = 100f
    ),
    M(
        shortLabel = "m",
        displayName = "米",
        toMetersFactor = 1f,
        fromMetersFactor = 1f
    );

    fun convertFrom(value: Float, sourceUnit: LengthUnit): Float {
        if (this == sourceUnit) return value
        val meters = value * sourceUnit.toMetersFactor
        return meters * fromMetersFactor
    }

    fun formatValue(value: Float): String {
        return when (this) {
            CM -> {
                if (abs(value - value.toInt()) < 0.05f) {
                    value.toInt().toString()
                } else {
                    String.format(Locale.US, "%.1f", value)
                }
            }
            M -> {
                val formatted = String.format(Locale.US, "%.2f", value)
                formatted.trimEnd('0').trimEnd('.').ifEmpty { "0" }
            }
        }
    }
}

/**
 * 半透明立方体材质配色选项
 */
enum class BoxColorOption(
    val label: String,
    val color: Color,
    val edgeColor: Color
) {
    CYAN("冰蓝", ArBoxCyan, Color(0xFF7DD3FC)),
    TEAL("青碧", ArBoxTeal, Color(0xFF5EEAD4)),
    AMBER("琥珀", ArBoxAmber, Color(0xFFFCD34D)),
    CORAL("珊瑚", ArBoxCoral, Color(0xFFFDA4AF))
}

/**
 * 精确到真实世界米制的物体尺寸
 * 轴向约定：
 * - X 轴：长度 (length)
 * - Y 轴：高度 (height)，底面严格贴合地面 y = 0
 * - Z 轴：宽度 / 深度 (width)
 */
data class BoxDimensions(
    val lengthCm: Float = 60f,
    val widthCm: Float = 60f,
    val heightCm: Float = 180f
) {
    val lengthM: Float get() = (lengthCm / 100f).coerceAtLeast(MIN_SIDE_METERS)
    val widthM: Float get() = (widthCm / 100f).coerceAtLeast(MIN_SIDE_METERS)
    val heightM: Float get() = (heightCm / 100f).coerceAtLeast(MIN_SIDE_METERS)

    val footprintAreaM2: Float get() = lengthM * widthM
    val volumeM3: Float get() = lengthM * widthM * heightM
    val volumeLiters: Float get() = volumeM3 * 1000f

    val isValid: Boolean
        get() = lengthCm in MIN_SIDE_CM..MAX_SIDE_CM &&
            widthCm in MIN_SIDE_CM..MAX_SIDE_CM &&
            heightCm in MIN_SIDE_CM..MAX_SIDE_CM

    val isOversizedWarning: Boolean
        get() = lengthCm > 500f || widthCm > 500f || heightCm > 350f

    fun formatInUnit(unit: LengthUnit): String {
        val l = unit.formatValue(unit.convertFrom(lengthCm, LengthUnit.CM))
        val w = unit.formatValue(unit.convertFrom(widthCm, LengthUnit.CM))
        val h = unit.formatValue(unit.convertFrom(heightCm, LengthUnit.CM))
        return "$l × $w × $h ${unit.shortLabel}"
    }

    fun formatCm(): String = formatInUnit(LengthUnit.CM)

    fun formatMeters(): String {
        return String.format(Locale.US, "%.2f × %.2f × %.2f m", lengthM, widthM, heightM)
    }

    fun formatFootprintArea(): String = String.format(Locale.US, "%.2f ㎡", footprintAreaM2)

    fun formatVolume(): String {
        return if (volumeM3 >= 1f) {
            String.format(Locale.US, "%.2f m³", volumeM3)
        } else {
            String.format(Locale.US, "%.0f L", volumeLiters)
        }
    }

    companion object {
        const val MIN_SIDE_CM = 1f
        const val MAX_SIDE_CM = 1500f
        const val MIN_SIDE_METERS = 0.01f
    }
}

/**
 * 常用家居与物品预设尺寸
 */
data class DimensionPreset(
    val id: String,
    val name: String,
    val category: String,
    val lengthCm: Float,
    val widthCm: Float,
    val heightCm: Float
) {
    val dimensions: BoxDimensions
        get() = BoxDimensions(lengthCm = lengthCm, widthCm = widthCm, heightCm = heightCm)
}

object PresetCatalog {
    val items: List<DimensionPreset> = listOf(
        DimensionPreset("fridge_single", "单门冰箱", "家电", 60f, 60f, 180f),
        DimensionPreset("washer", "滚筒洗衣机", "家电", 60f, 60f, 85f),
        DimensionPreset("carton", "搬家纸箱", "收纳", 50f, 40f, 40f),
        DimensionPreset("fridge_double", "对开门冰箱", "家电", 91f, 70f, 178f),
        DimensionPreset("tv_cabinet", "电视柜", "家具", 180f, 40f, 45f),
        DimensionPreset("desk", "书桌", "家具", 120f, 60f, 75f),
        DimensionPreset("wardrobe", "双门衣柜", "家具", 150f, 60f, 210f),
        DimensionPreset("sofa", "三人沙发", "家具", 210f, 90f, 82f)
    )
}
