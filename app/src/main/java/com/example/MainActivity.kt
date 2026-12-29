package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.CompatInfoBottomSheet
import com.example.ui.screens.ArPreviewScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.state.AppScreen
import com.example.ui.state.AppViewModel
import com.example.ui.theme.ArSizePreviewTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isArScreen = uiState.currentScreen == AppScreen.ArPreview

            ArSizePreviewTheme(forceDarkStatusBarIcons = if (isArScreen) true else null) {
                AnimatedContent(
                    targetState = uiState.currentScreen,
                    transitionSpec = {
                        if (targetState == AppScreen.ArPreview) {
                            (slideInHorizontally(tween(260)) { it / 4 } + fadeIn(tween(220))) togetherWith
                                fadeOut(tween(180))
                        } else {
                            fadeIn(tween(200)) togetherWith
                                (slideOutHorizontally(tween(240)) { it / 4 } + fadeOut(tween(180)))
                        }
                    },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.Home -> {
                            HomeScreen(
                                uiState = uiState,
                                onUnitChange = viewModel::setUnit,
                                onLengthChange = viewModel::updateLength,
                                onWidthChange = viewModel::updateWidth,
                                onHeightChange = viewModel::updateHeight,
                                onStepLength = viewModel::stepLength,
                                onStepWidth = viewModel::stepWidth,
                                onStepHeight = viewModel::stepHeight,
                                onSelectPreset = viewModel::selectPreset,
                                onSelectColor = viewModel::selectColor,
                                onOpacityChange = viewModel::setBoxOpacity,
                                onStartAr = viewModel::openArPreview,
                                onOpenCompatInfo = { viewModel.showCompatSheet(true) }
                            )
                        }

                        AppScreen.ArPreview -> {
                            ArPreviewScreen(
                                dimensions = uiState.dimensions,
                                unit = uiState.unit,
                                colorOption = uiState.selectedColor,
                                boxOpacity = uiState.boxOpacity,
                                compatibilityReport = uiState.compatibilityReport,
                                onBack = viewModel::navigateHome,
                                onOpenCompatInfo = { viewModel.showCompatSheet(true) }
                            )
                        }
                    }
                }

                if (uiState.showCompatSheet) {
                    CompatInfoBottomSheet(
                        report = uiState.compatibilityReport,
                        onDismiss = { viewModel.showCompatSheet(false) }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshCompatibility()
    }
}
