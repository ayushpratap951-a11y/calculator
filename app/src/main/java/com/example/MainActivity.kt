package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.GlassCalculatorDatabase
import com.example.data.local.GlassMode
import com.example.data.local.LocalCalculatorRepository
import com.example.data.local.SettingsDataStore
import com.example.ui.navigation.GlassCalculatorApp
import com.example.ui.screens.SplashIntroOverlay
import com.example.ui.theme.GlassCalculatorTheme
import com.example.ui.util.FeedbackController
import com.example.ui.viewmodel.CalculatorViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: CalculatorViewModel by viewModels {
        val database = GlassCalculatorDatabase.getInstance(applicationContext)
        val settingsStore = SettingsDataStore(applicationContext)
        val repository = LocalCalculatorRepository(
            historyDao = database.calculationHistoryDao(),
            settingsDataStore = settingsStore
        )
        CalculatorViewModel.Factory(repository)
    }

    private lateinit var feedbackController: FeedbackController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        feedbackController = FeedbackController(applicationContext)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            var showSplash by rememberSaveable { mutableStateOf(true) }
            var calculatorRevealing by rememberSaveable { mutableStateOf(false) }

            val isDarkBar = showSplash || settings.glassMode == GlassMode.DARK
            LaunchedEffect(isDarkBar) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkBar) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDarkBar) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            val dashboardScale by animateFloatAsState(
                targetValue = if (!showSplash || calculatorRevealing) 1f else 0.96f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                label = "dashboard_reveal_scale"
            )
            val dashboardAlpha by animateFloatAsState(
                targetValue = if (!showSplash || calculatorRevealing) 1f else 0f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                label = "dashboard_reveal_alpha"
            )

            GlassCalculatorTheme(settings = settings) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = dashboardScale
                                scaleY = dashboardScale
                                alpha = dashboardAlpha
                            }
                    ) {
                        GlassCalculatorApp(
                            viewModel = viewModel,
                            feedbackController = feedbackController
                        )
                    }

                    if (showSplash) {
                        SplashIntroOverlay(
                            onExitStarted = { calculatorRevealing = true },
                            onFinished = {
                                calculatorRevealing = true
                                showSplash = false
                            }
                        )
                    }
                }
            }
        }
    }
}
