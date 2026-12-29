package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Desk
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ar.ArCompatibilityReport
import com.example.model.BoxColorOption
import com.example.model.DimensionPreset
import com.example.model.LengthUnit
import com.example.ui.components.IsometricBoxCanvas
import com.example.ui.state.AppUiState
import com.example.ui.state.AppViewModel
import com.example.ui.theme.DimensionMonoLarge
import com.example.ui.theme.DimensionMonoMedium
import com.example.ui.theme.DimensionMonoSmall
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    uiState: AppUiState,
    onUnitChange: (LengthUnit) -> Unit,
    onLengthChange: (String) -> Unit,
    onWidthChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onStepLength: (Float) -> Unit,
    onStepWidth: (Float) -> Unit,
    onStepHeight: (Float) -> Unit,
    onSelectPreset: (DimensionPreset) -> Unit,
    onSelectColor: (BoxColorOption) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onStartAr: () -> Unit,
    onOpenCompatInfo: () -> Unit
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        val isExpanded = maxWidth >= 700.dp

        if (isExpanded) {
            // 平板 / 展开折叠屏：左右分栏布局
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = topInset + 12.dp, bottom = bottomInset + 12.dp, start = 24.dp, end = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HeroHeaderCard(
                        report = uiState.compatibilityReport,
                        onOpenCompatInfo = onOpenCompatInfo
                    )
                    IsometricPreviewCard(
                        uiState = uiState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PresetSection(
                        selectedPresetId = uiState.selectedPresetId,
                        unit = uiState.unit,
                        onSelectPreset = onSelectPreset
                    )
                    DimensionInputCard(
                        uiState = uiState,
                        onUnitChange = onUnitChange,
                        onLengthChange = onLengthChange,
                        onWidthChange = onWidthChange,
                        onHeightChange = onHeightChange,
                        onStepLength = onStepLength,
                        onStepWidth = onStepWidth,
                        onStepHeight = onStepHeight
                    )
                    AppearanceCard(
                        selectedColor = uiState.selectedColor,
                        opacity = uiState.boxOpacity,
                        onSelectColor = onSelectColor,
                        onOpacityChange = onOpacityChange
                    )
                    StartArButton(
                        enabled = uiState.canStartAr,
                        report = uiState.compatibilityReport,
                        onClick = onStartAr
                    )
                }
            }
        } else {
            // 手机竖屏：顶部流式内容 + 底部悬浮主按钮
            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            top = topInset + 12.dp,
                            bottom = bottomInset + 108.dp,
                            start = 16.dp,
                            end = 16.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HeroHeaderCard(
                        report = uiState.compatibilityReport,
                        onOpenCompatInfo = onOpenCompatInfo
                    )

                    IsometricPreviewCard(
                        uiState = uiState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(276.dp)
                    )

                    PresetSection(
                        selectedPresetId = uiState.selectedPresetId,
                        unit = uiState.unit,
                        onSelectPreset = onSelectPreset
                    )

                    DimensionInputCard(
                        uiState = uiState,
                        onUnitChange = onUnitChange,
                        onLengthChange = onLengthChange,
                        onWidthChange = onWidthChange,
                        onHeightChange = onHeightChange,
                        onStepLength = onStepLength,
                        onStepWidth = onStepWidth,
                        onStepHeight = onStepHeight
                    )

                    AppearanceCard(
                        selectedColor = uiState.selectedColor,
                        opacity = uiState.boxOpacity,
                        onSelectColor = onSelectColor,
                        onOpacityChange = onOpacityChange
                    )
                }

                // 底部悬浮操作条
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        StartArButton(
                            enabled = uiState.canStartAr,
                            report = uiState.compatibilityReport,
                            onClick = onStartAr
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroHeaderCard(
    report: ArCompatibilityReport?,
    onOpenCompatInfo: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ar_hero_banner_1798514001357)
    } else {
        null
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 7.8f)
        ) {
            AsyncImage(
                model = R.drawable.img_ar_hero_banner_1798514001357,
                contentDescription = stringResource(R.string.cd_hero_banner),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xD9071724),
                                Color(0x88071724),
                                Color(0x22071724)
                            )
                        )
                    )
            )

            // 右上角兼容状态按钮
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xB3091622),
                border = BorderStroke(
                    1.dp,
                    if (report?.canUseRealArCore == true) {
                        Color(0x8022C55E)
                    } else {
                        Color(0x80F59E0B)
                    }
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onOpenCompatInfo)
                    .testTag("compat_status_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (report?.canUseRealArCore == true) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.Info
                        },
                        contentDescription = stringResource(R.string.cd_compat_info),
                        tint = if (report?.canUseRealArCore == true) {
                            Color(0xFF4ADE80)
                        } else {
                            Color(0xFFFBBF24)
                        },
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (report?.canUseRealArCore == true) "ARCore 就绪" else "兼容模式说明",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Straighten,
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = stringResource(R.string.app_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE0F2FE)
                )
            }
        }
    }
}

@Composable
private fun IsometricPreviewCard(
    uiState: AppUiState,
    modifier: Modifier = Modifier
) {
    val dims = uiState.dimensions
    var yawDegrees by remember { mutableFloatStateOf(32f) }
    var pitchDegrees by remember { mutableFloatStateOf(18f) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 顶部实时尺寸摘要：采用弹性布局避免窄屏裁剪
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = dims.formatInUnit(uiState.unit),
                        style = DimensionMonoSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${dims.formatFootprintArea()} · ${dims.formatVolume()}",
                    style = DimensionMonoSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 正交 3D 交互预览画布（双轴拖动旋转：水平偏航 + 垂直俯仰）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                IsometricBoxCanvas(
                    dimensions = dims,
                    colorOption = uiState.selectedColor,
                    opacity = uiState.boxOpacity,
                    unit = uiState.unit,
                    yawDegrees = yawDegrees,
                    pitchDegrees = pitchDegrees,
                    onAngleChange = { yaw, pitch ->
                        yawDegrees = yaw
                        pitchDegrees = pitch
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp)
                )
            }

            // 底部视角快捷切换栏 + 当前角度指示
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ViewAngleChip(
                    label = "正视",
                    selected = kotlin.math.abs(yawDegrees % 360f) < 5f && kotlin.math.abs(pitchDegrees) < 5f,
                    onClick = {
                        yawDegrees = 0f
                        pitchDegrees = 0f
                    },
                    testTag = "preview_angle_front"
                )
                ViewAngleChip(
                    label = "侧视",
                    selected = kotlin.math.abs((yawDegrees % 360f + 360f) % 360f - 90f) < 5f && kotlin.math.abs(pitchDegrees) < 5f,
                    onClick = {
                        yawDegrees = 90f
                        pitchDegrees = 0f
                    },
                    testTag = "preview_angle_side"
                )
                ViewAngleChip(
                    label = "等轴",
                    selected = kotlin.math.abs(((yawDegrees % 360f + 360f) % 360f) - 32f) < 6f && kotlin.math.abs(pitchDegrees - 18f) < 6f,
                    onClick = {
                        yawDegrees = 32f
                        pitchDegrees = 18f
                    },
                    testTag = "preview_angle_iso"
                )
                ViewAngleChip(
                    label = "俯视",
                    selected = pitchDegrees > 62f,
                    onClick = {
                        yawDegrees = 0f
                        pitchDegrees = 72f
                    },
                    testTag = "preview_angle_top"
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "拖动调角 ${(((yawDegrees % 360f) + 360f) % 360f).roundToInt()}°/${pitchDegrees.roundToInt()}°",
                    style = DimensionMonoSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ViewAngleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        },
        border = if (selected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
        } else null,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun PresetSection(
    selectedPresetId: String?,
    unit: LengthUnit,
    onSelectPreset: (DimensionPreset) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "常用尺寸预设",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "点击快速填入",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            items(AppViewModel.presets, key = { it.id }) { preset ->
                val isSelected = preset.id == selectedPresetId
                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    animationSpec = spring(),
                    label = "preset_bg"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                    animationSpec = spring(),
                    label = "preset_border"
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = containerColor,
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .width(142.dp)
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectPreset(preset) }
                        .testTag("preset_${preset.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = presetIcon(preset.id),
                                contentDescription = null,
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = preset.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = preset.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = preset.dimensions.formatInUnit(unit),
                            style = DimensionMonoSmall,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun presetIcon(id: String): ImageVector {
    return when (id) {
        "fridge_single", "fridge_double" -> Icons.Rounded.Kitchen
        "washer" -> Icons.Rounded.LocalLaundryService
        "carton" -> Icons.Rounded.Inventory2
        "tv_cabinet" -> Icons.Rounded.Tv
        "desk" -> Icons.Rounded.Desk
        "wardrobe" -> Icons.Rounded.Checkroom
        "sofa" -> Icons.Rounded.Weekend
        else -> Icons.Rounded.Inventory2
    }
}

@Composable
private fun DimensionInputCard(
    uiState: AppUiState,
    onUnitChange: (LengthUnit) -> Unit,
    onLengthChange: (String) -> Unit,
    onWidthChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onStepLength: (Float) -> Unit,
    onStepWidth: (Float) -> Unit,
    onStepHeight: (Float) -> Unit
) {
    val stepCm = if (uiState.unit == LengthUnit.CM) 5f else 10f
    val otherUnit = if (uiState.unit == LengthUnit.CM) LengthUnit.M else LengthUnit.CM

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "物体尺寸",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // 厘米 / 米 快速切换分段按钮
                UnitToggleRow(
                    selectedUnit = uiState.unit,
                    onUnitChange = onUnitChange
                )
            }

            DimensionFieldRow(
                label = stringResource(R.string.label_length),
                axisBadge = "X",
                value = uiState.lengthInput,
                unit = uiState.unit,
                conversionHint = uiState.parsedLengthCm?.let {
                    "= ${otherUnit.formatValue(otherUnit.convertFrom(it, LengthUnit.CM))} ${otherUnit.shortLabel}"
                },
                errorText = uiState.lengthError,
                onValueChange = onLengthChange,
                onDecrease = { onStepLength(-stepCm) },
                onIncrease = { onStepLength(stepCm) },
                inputTag = "input_length",
                decreaseTag = "dec_length",
                increaseTag = "inc_length"
            )

            DimensionFieldRow(
                label = stringResource(R.string.label_width),
                axisBadge = "Z",
                value = uiState.widthInput,
                unit = uiState.unit,
                conversionHint = uiState.parsedWidthCm?.let {
                    "= ${otherUnit.formatValue(otherUnit.convertFrom(it, LengthUnit.CM))} ${otherUnit.shortLabel}"
                },
                errorText = uiState.widthError,
                onValueChange = onWidthChange,
                onDecrease = { onStepWidth(-stepCm) },
                onIncrease = { onStepWidth(stepCm) },
                inputTag = "input_width",
                decreaseTag = "dec_width",
                increaseTag = "inc_width"
            )

            DimensionFieldRow(
                label = stringResource(R.string.label_height),
                axisBadge = "Y",
                value = uiState.heightInput,
                unit = uiState.unit,
                conversionHint = uiState.parsedHeightCm?.let {
                    "= ${otherUnit.formatValue(otherUnit.convertFrom(it, LengthUnit.CM))} ${otherUnit.shortLabel}"
                },
                errorText = uiState.heightError,
                onValueChange = onHeightChange,
                onDecrease = { onStepHeight(-stepCm) },
                onIncrease = { onStepHeight(stepCm) },
                inputTag = "input_height",
                decreaseTag = "dec_height",
                increaseTag = "inc_height"
            )

            AnimatedVisibility(visible = uiState.canStartAr && uiState.dimensions.isOversizedWarning) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "尺寸较大，建议在空旷地面或室外环境中进行 AR 预览",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitToggleRow(
    selectedUnit: LengthUnit,
    onUnitChange: (LengthUnit) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            LengthUnit.entries.forEach { unit ->
                val isSelected = unit == selectedUnit
                val bg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = spring(),
                    label = "unit_pill"
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = spring(),
                    label = "unit_text"
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(9.dp))
                        .background(bg)
                        .clickable { onUnitChange(unit) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("unit_toggle_${unit.shortLabel}")
                ) {
                    Text(
                        text = unit.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = fg
                    )
                }
            }
        }
    }
}

@Composable
private fun DimensionFieldRow(
    label: String,
    axisBadge: String,
    value: String,
    unit: LengthUnit,
    conversionHint: String?,
    errorText: String?,
    onValueChange: (String) -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    inputTag: String,
    decreaseTag: String,
    increaseTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 减号按钮（保持 48.dp 触控热区）
            IconButton(
                onClick = onDecrease,
                modifier = Modifier.testTag(decreaseTag)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "减少$label",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .weight(1f)
                    .testTag(inputTag),
                label = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = axisBadge,
                            style = DimensionMonoSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(text = label, style = MaterialTheme.typography.bodySmall)
                    }
                },
                suffix = {
                    Text(
                        text = unit.shortLabel,
                        style = DimensionMonoMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                supportingText = if (errorText != null) {
                    { Text(errorText) }
                } else if (conversionHint != null) {
                    {
                        Text(
                            text = conversionHint,
                            style = DimensionMonoSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else null,
                isError = errorText != null,
                singleLine = true,
                textStyle = DimensionMonoLarge,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            // 加号按钮（保持 48.dp 触控热区）
            IconButton(
                onClick = onIncrease,
                modifier = Modifier.testTag(increaseTag)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "增加$label",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceCard(
    selectedColor: BoxColorOption,
    opacity: Float,
    onSelectColor: (BoxColorOption) -> Unit,
    onOpacityChange: (Float) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "半透明模型外观",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "透明度 ${(opacity * 100).roundToInt()}%",
                    style = DimensionMonoSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BoxColorOption.entries.forEach { option ->
                    val isSelected = option == selectedColor
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) option.color.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            )
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) option.color else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectColor(option) }
                            .padding(vertical = 8.dp)
                            .testTag("color_${option.name.lowercase()}"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(option.color)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Slider(
                value = opacity,
                onValueChange = onOpacityChange,
                valueRange = 0.25f..0.72f,
                colors = SliderDefaults.colors(
                    thumbColor = selectedColor.color,
                    activeTrackColor = selectedColor.color
                ),
                modifier = Modifier.testTag("opacity_slider")
            )
        }
    }
}

@Composable
private fun StartArButton(
    enabled: Boolean,
    report: ArCompatibilityReport?,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .testTag("start_ar_button")
    ) {
        Icon(
            imageVector = Icons.Rounded.ViewInAr,
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = if (report?.canUseRealArCore == false) {
                "开始空间预览（兼容模式）"
            } else {
                stringResource(R.string.btn_start_ar)
            },
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}
