package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = BlueprintCyanLight,
    onPrimary = Color(0xFF002438),
    primaryContainer = BlueprintCyanContainerDark,
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = TechnicalTealLight,
    onSecondary = Color(0xFF002A26),
    secondaryContainer = TechnicalTealContainerDark,
    onSecondaryContainer = Color(0xFF99F6E4),
    tertiary = DraftingAmberLight,
    onTertiary = Color(0xFF3A1C00),
    tertiaryContainer = DraftingAmberContainerDark,
    onTertiaryContainer = Color(0xFFFDE68A),
    background = SlateBackgroundDark,
    onBackground = InkOnSurfaceDark,
    surface = SlateSurfaceDark,
    onSurface = InkOnSurfaceDark,
    surfaceVariant = SlateSurfaceVariantDark,
    onSurfaceVariant = InkSecondaryDark,
    outline = OutlineBlueprintDark,
    outlineVariant = Color(0xFF1D2D3B)
)

private val LightColorScheme = lightColorScheme(
    primary = BlueprintCyan,
    onPrimary = Color.White,
    primaryContainer = BlueprintCyanContainerLight,
    onPrimaryContainer = Color(0xFF075985),
    secondary = TechnicalTeal,
    onSecondary = Color.White,
    secondaryContainer = TechnicalTealContainerLight,
    onSecondaryContainer = Color(0xFF115E59),
    tertiary = DraftingAmber,
    onTertiary = Color.White,
    tertiaryContainer = DraftingAmberContainerLight,
    onTertiaryContainer = Color(0xFF92400E),
    background = PaperBackgroundLight,
    onBackground = InkOnSurfaceLight,
    surface = PaperSurfaceLight,
    onSurface = InkOnSurfaceLight,
    surfaceVariant = PaperSurfaceVariantLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = OutlineBlueprintLight,
    outlineVariant = Color(0xFFDDE6EE)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ArSizePreviewTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    forceDarkStatusBarIcons: Boolean? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val useLightIcons = forceDarkStatusBarIcons ?: darkTheme
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useLightIcons
                    isAppearanceLightNavigationBars = !useLightIcons
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
