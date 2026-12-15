package com.example.ui.navigation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.components.GlassAtmosphereBackground
import com.example.ui.components.GlassPanel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ThemeCustomizationScreen
import com.example.ui.theme.LocalGlassColors
import com.example.ui.util.FeedbackController
import com.example.ui.viewmodel.CalculatorEvent
import com.example.ui.viewmodel.CalculatorViewModel
import kotlinx.coroutines.delay

object GlassRoutes {
    const val ROUTE_CALCULATOR = "calculator"
    const val ROUTE_HISTORY = "history"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_THEME_STUDIO = "theme_studio"
    const val ROUTE_ABOUT = "about"
}

@Composable
fun GlassCalculatorApp(
    viewModel: CalculatorViewModel,
    feedbackController: FeedbackController
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    var toastMessage by remember { mutableStateOf<String?>(null) }
    val copiedLabel = stringResource(R.string.action_copied)
    val rateThankYouLabel = stringResource(R.string.rate_thank_you)
    val shareChooserTitle = stringResource(R.string.share_chooser_title)
    val shareMessage = stringResource(R.string.share_message)

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2000)
            toastMessage = null
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is CalculatorEvent.CopyText -> {
                    copyToClipboard(context, event.text)
                    toastMessage = "$copiedLabel: ${event.text}"
                }
                is CalculatorEvent.ShowMessage -> {
                    toastMessage = event.message
                }
            }
        }
    }

    val shareAppAction: () -> Unit = {
        runCatching {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name))
                putExtra(Intent.EXTRA_TEXT, shareMessage)
            }
            val chooser = Intent.createChooser(sendIntent, shareChooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }

    GlassAtmosphereBackground {
        NavHost(
            navController = navController,
            startDestination = GlassRoutes.ROUTE_CALCULATOR,
            enterTransition = {
                fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 6 }
            },
            exitTransition = {
                fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 10 }
            },
            popEnterTransition = {
                fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 8 }
            },
            popExitTransition = {
                fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 6 }
            },
            modifier = Modifier.fillMaxSize()
        ) {
            composable(GlassRoutes.ROUTE_CALCULATOR) {
                CalculatorScreen(
                    uiState = uiState,
                    settings = settings,
                    onDigit = viewModel::onDigit,
                    onDecimal = viewModel::onDecimal,
                    onOperator = viewModel::onOperator,
                    onPercent = viewModel::onPercent,
                    onOpenParen = viewModel::onOpenParen,
                    onCloseParen = viewModel::onCloseParen,
                    onToggleSign = viewModel::onToggleSign,
                    onBackspace = viewModel::onBackspace,
                    onAllClear = viewModel::onAllClear,
                    onEquals = viewModel::onEquals,
                    onCopyResult = viewModel::requestCopyCurrentResult,
                    onToggleGlassMode = viewModel::toggleGlassMode,
                    onOpenHistory = { navController.navigate(GlassRoutes.ROUTE_HISTORY) },
                    onOpenThemes = { navController.navigate(GlassRoutes.ROUTE_THEME_STUDIO) },
                    onOpenSettings = { navController.navigate(GlassRoutes.ROUTE_SETTINGS) },
                    onKeyFeedback = { isStrong ->
                        feedbackController.onKeyFeedback(
                            hapticEnabled = settings.hapticEnabled,
                            soundEnabled = settings.soundEnabled,
                            isStrong = isStrong
                        )
                    }
                )
            }

            composable(GlassRoutes.ROUTE_HISTORY) {
                HistoryScreen(
                    history = history,
                    onBack = { navController.popBackStack() },
                    onSelectEntry = { entry ->
                        viewModel.loadFromHistory(entry)
                        navController.popBackStack()
                    },
                    onCopyResult = viewModel::requestCopyText,
                    onDeleteEntry = viewModel::deleteHistoryItem,
                    onClearAll = viewModel::clearHistory
                )
            }

            composable(GlassRoutes.ROUTE_SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    onBack = { navController.popBackStack() },
                    onSelectQuickTheme = { mode, palette ->
                        viewModel.setGlassMode(mode)
                        viewModel.setNeonPalette(palette)
                    },
                    onOpenThemeStudio = { navController.navigate(GlassRoutes.ROUTE_THEME_STUDIO) },
                    onToggleHaptic = viewModel::setHapticEnabled,
                    onToggleSound = viewModel::setSoundEnabled,
                    onSelectButtonStyle = viewModel::setButtonStyle,
                    onSelectDecimalPrecision = viewModel::setDecimalPrecision,
                    onOpenAbout = { navController.navigate(GlassRoutes.ROUTE_ABOUT) },
                    onShareApp = shareAppAction,
                    onSubmitRating = { stars ->
                        viewModel.setUserRating(stars)
                        toastMessage = rateThankYouLabel
                    }
                )
            }

            composable(GlassRoutes.ROUTE_THEME_STUDIO) {
                ThemeCustomizationScreen(
                    settings = settings,
                    onBack = { navController.popBackStack() },
                    onSelectGlassMode = viewModel::setGlassMode,
                    onSelectNeonPalette = viewModel::setNeonPalette,
                    onSelectButtonStyle = viewModel::setButtonStyle,
                    onGlowIntensityChange = viewModel::setGlowIntensity
                )
            }

            composable(GlassRoutes.ROUTE_ABOUT) {
                AboutScreen(
                    userRating = settings.userRating,
                    onBack = { navController.popBackStack() },
                    onShareApp = shareAppAction,
                    onSubmitRating = { stars ->
                        viewModel.setUserRating(stars)
                        toastMessage = rateThankYouLabel
                    }
                )
            }
        }

        // Translucent 3D Glass Floating Toast Notification
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 2 },
            exit = fadeOut(tween(180)) + slideOutVertically(tween(200)) { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            val colors = LocalGlassColors.current
            GlassPanel(
                cornerRadius = 20.dp,
                modifier = Modifier.testTag("glass_toast")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = colors.neonPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = toastMessage.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textPrimary
                    )
                }
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    runCatching {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Calculator Result", text))
    }
}
