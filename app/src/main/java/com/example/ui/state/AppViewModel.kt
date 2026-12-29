package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.ar.ArCompatibilityHelper
import com.example.ar.ArCompatibilityReport
import com.example.model.BoxColorOption
import com.example.model.BoxDimensions
import com.example.model.DimensionPreset
import com.example.model.LengthUnit
import com.example.model.PresetCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

sealed interface AppScreen {
    data object Home : AppScreen
    data object ArPreview : AppScreen
}

data class AppUiState(
    val currentScreen: AppScreen = AppScreen.Home,
    val unit: LengthUnit = LengthUnit.CM,
    val lengthInput: String = "60",
    val widthInput: String = "60",
    val heightInput: String = "180",
    val selectedPresetId: String? = "fridge_single",
    val selectedColor: BoxColorOption = BoxColorOption.CYAN,
    val boxOpacity: Float = 0.45f,
    val compatibilityReport: ArCompatibilityReport? = null,
    val showCompatSheet: Boolean = false
) {
    val parsedLengthCm: Float?
        get() = lengthInput.toFloatOrNull()?.let { LengthUnit.CM.convertFrom(it, unit) }

    val parsedWidthCm: Float?
        get() = widthInput.toFloatOrNull()?.let { LengthUnit.CM.convertFrom(it, unit) }

    val parsedHeightCm: Float?
        get() = heightInput.toFloatOrNull()?.let { LengthUnit.CM.convertFrom(it, unit) }

    val lengthError: String?
        get() = validateDimension(parsedLengthCm)

    val widthError: String?
        get() = validateDimension(parsedWidthCm)

    val heightError: String?
        get() = validateDimension(parsedHeightCm)

    val canStartAr: Boolean
        get() = lengthError == null && widthError == null && heightError == null

    val dimensions: BoxDimensions
        get() = BoxDimensions(
            lengthCm = (parsedLengthCm ?: 60f).coerceIn(BoxDimensions.MIN_SIDE_CM, BoxDimensions.MAX_SIDE_CM),
            widthCm = (parsedWidthCm ?: 60f).coerceIn(BoxDimensions.MIN_SIDE_CM, BoxDimensions.MAX_SIDE_CM),
            heightCm = (parsedHeightCm ?: 180f).coerceIn(BoxDimensions.MIN_SIDE_CM, BoxDimensions.MAX_SIDE_CM)
        )

    private fun validateDimension(cmValue: Float?): String? {
        return when {
            cmValue == null -> "请输入有效数字"
            cmValue < BoxDimensions.MIN_SIDE_CM -> "最小 ${unit.formatValue(unit.convertFrom(BoxDimensions.MIN_SIDE_CM, LengthUnit.CM))} ${unit.shortLabel}"
            cmValue > BoxDimensions.MAX_SIDE_CM -> "最大 ${unit.formatValue(unit.convertFrom(BoxDimensions.MAX_SIDE_CM, LengthUnit.CM))} ${unit.shortLabel}"
            else -> null
        }
    }
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private var lastInspectMs: Long = System.currentTimeMillis()
    private val _uiState = MutableStateFlow(
        AppUiState(
            compatibilityReport = ArCompatibilityHelper.inspect(application.applicationContext)
        )
    )
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    fun refreshCompatibility(force: Boolean = false) {
        val now = System.currentTimeMillis()
        if (!force && now - lastInspectMs < 3_000L) return
        lastInspectMs = now
        val report = ArCompatibilityHelper.inspect(getApplication<Application>().applicationContext)
        _uiState.update { it.copy(compatibilityReport = report) }
    }

    fun setUnit(newUnit: LengthUnit) {
        _uiState.update { current ->
            if (current.unit == newUnit) return@update current
            val lCm = current.parsedLengthCm
            val wCm = current.parsedWidthCm
            val hCm = current.parsedHeightCm
            current.copy(
                unit = newUnit,
                lengthInput = lCm?.let { newUnit.formatValue(newUnit.convertFrom(it, LengthUnit.CM)) } ?: current.lengthInput,
                widthInput = wCm?.let { newUnit.formatValue(newUnit.convertFrom(it, LengthUnit.CM)) } ?: current.widthInput,
                heightInput = hCm?.let { newUnit.formatValue(newUnit.convertFrom(it, LengthUnit.CM)) } ?: current.heightInput
            )
        }
    }

    fun updateLength(raw: String) {
        val sanitized = sanitizeDecimal(raw)
        _uiState.update { it.copy(lengthInput = sanitized, selectedPresetId = null) }
    }

    fun updateWidth(raw: String) {
        val sanitized = sanitizeDecimal(raw)
        _uiState.update { it.copy(widthInput = sanitized, selectedPresetId = null) }
    }

    fun updateHeight(raw: String) {
        val sanitized = sanitizeDecimal(raw)
        _uiState.update { it.copy(heightInput = sanitized, selectedPresetId = null) }
    }

    fun stepLength(deltaCm: Float) {
        _uiState.update { state ->
            val nextCm = ((state.parsedLengthCm ?: 60f) + deltaCm)
                .coerceIn(BoxDimensions.MIN_SIDE_CM, BoxDimensions.MAX_SIDE_CM)
            state.copy(
                lengthInput = state.unit.formatValue(state.unit.convertFrom(nextCm, LengthUnit.CM)),
                selectedPresetId = null
            )
        }
    }

    fun stepWidth(deltaCm: Float) {
        _uiState.update { state ->
            val nextCm = ((state.parsedWidthCm ?: 60f) + deltaCm)
                .coerceIn(BoxDimensions.MIN_SIDE_CM, BoxDimensions.MAX_SIDE_CM)
            state.copy(
                widthInput = state.unit.formatValue(state.unit.convertFrom(nextCm, LengthUnit.CM)),
                selectedPresetId = null
            )
        }
    }

    fun stepHeight(deltaCm: Float) {
        _uiState.update { state ->
            val nextCm = ((state.parsedHeightCm ?: 180f) + deltaCm)
                .coerceIn(BoxDimensions.MIN_SIDE_CM, BoxDimensions.MAX_SIDE_CM)
            state.copy(
                heightInput = state.unit.formatValue(state.unit.convertFrom(nextCm, LengthUnit.CM)),
                selectedPresetId = null
            )
        }
    }

    fun selectPreset(preset: DimensionPreset) {
        _uiState.update { state ->
            val u = state.unit
            state.copy(
                lengthInput = u.formatValue(u.convertFrom(preset.lengthCm, LengthUnit.CM)),
                widthInput = u.formatValue(u.convertFrom(preset.widthCm, LengthUnit.CM)),
                heightInput = u.formatValue(u.convertFrom(preset.heightCm, LengthUnit.CM)),
                selectedPresetId = preset.id
            )
        }
    }

    fun selectColor(colorOption: BoxColorOption) {
        _uiState.update { it.copy(selectedColor = colorOption) }
    }

    fun setBoxOpacity(opacity: Float) {
        _uiState.update { it.copy(boxOpacity = opacity.coerceIn(0.2f, 0.8f)) }
    }

    fun openArPreview() {
        if (_uiState.value.canStartAr) {
            refreshCompatibility()
            _uiState.update { it.copy(currentScreen = AppScreen.ArPreview) }
        }
    }

    fun navigateHome() {
        _uiState.update { it.copy(currentScreen = AppScreen.Home) }
    }

    fun showCompatSheet(show: Boolean) {
        _uiState.update { it.copy(showCompatSheet = show) }
    }

    private fun sanitizeDecimal(raw: String): String {
        val filtered = raw.filter { it.isDigit() || it == '.' }
        val firstDot = filtered.indexOf('.')
        val deduped = if (firstDot >= 0) {
            filtered.substring(0, firstDot + 1) +
                filtered.substring(firstDot + 1).replace(".", "").take(2)
        } else {
            filtered
        }
        return deduped.take(7)
    }

    companion object {
        val presets: List<DimensionPreset> = PresetCatalog.items
    }
}
