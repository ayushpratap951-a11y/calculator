package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ButtonStyle
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.CalculatorRepository
import com.example.data.local.DecimalPrecision
import com.example.data.local.GlassMode
import com.example.data.local.NeonPalette
import com.example.data.local.UserSettings
import com.example.ui.navigation.GlassCalculatorApp
import com.example.ui.theme.GlassCalculatorTheme
import com.example.ui.util.FeedbackController
import com.example.ui.viewmodel.CalculatorViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GlassCalculatorUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private class FakeCalculatorRepository : CalculatorRepository {
        private var nextId = 1L
        private val _history = MutableStateFlow<List<CalculationHistoryEntity>>(emptyList())
        private val _settings = MutableStateFlow(UserSettings())

        override val history: Flow<List<CalculationHistoryEntity>> = _history
        override val settings: Flow<UserSettings> = _settings

        override suspend fun saveHistory(
            expression: String,
            formattedExpression: String,
            result: String,
            rawResult: String
        ) {
            val item = CalculationHistoryEntity(
                id = nextId++,
                expression = expression,
                formattedExpression = formattedExpression,
                result = result,
                rawResult = rawResult
            )
            _history.update { listOf(item) + it }
        }

        override suspend fun deleteHistoryItem(id: Long) {
            _history.update { list -> list.filterNot { it.id == id } }
        }

        override suspend fun clearHistory() {
            _history.value = emptyList()
        }

        override suspend fun setGlassMode(mode: GlassMode) = _settings.update { it.copy(glassMode = mode) }
        override suspend fun setNeonPalette(palette: NeonPalette) = _settings.update { it.copy(neonPalette = palette) }
        override suspend fun setButtonStyle(style: ButtonStyle) = _settings.update { it.copy(buttonStyle = style) }
        override suspend fun setDecimalPrecision(precision: DecimalPrecision) = _settings.update { it.copy(decimalPrecision = precision) }
        override suspend fun setHapticEnabled(enabled: Boolean) = _settings.update { it.copy(hapticEnabled = enabled) }
        override suspend fun setSoundEnabled(enabled: Boolean) = _settings.update { it.copy(soundEnabled = enabled) }
        override suspend fun setGlowIntensity(intensity: Float) = _settings.update { it.copy(glowIntensity = intensity) }
        override suspend fun setUserRating(stars: Int) = _settings.update { it.copy(userRating = stars) }
    }

    private fun launchApp(repo: FakeCalculatorRepository): CalculatorViewModel {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val viewModel = CalculatorViewModel(repo)
        val feedback = FeedbackController(context)
        composeTestRule.setContent {
            val settings = viewModel.settings.value
            GlassCalculatorTheme(settings = settings) {
                GlassCalculatorApp(
                    viewModel = viewModel,
                    feedbackController = feedback
                )
            }
        }
        composeTestRule.waitForIdle()
        return viewModel
    }

    @Test
    fun calculatorBracketExpressionAndHistoryClearFlow() {
        val repo = FakeCalculatorRepository()
        launchApp(repo)

        // Enter (125 × 8) + 50 = 1,050
        composeTestRule.onNodeWithTag("key_open_paren").performClick()
        composeTestRule.onNodeWithTag("key_1").performClick()
        composeTestRule.onNodeWithTag("key_2").performClick()
        composeTestRule.onNodeWithTag("key_5").performClick()
        composeTestRule.onNodeWithTag("key_multiply").performClick()
        composeTestRule.onNodeWithTag("key_8").performClick()
        composeTestRule.onNodeWithTag("key_close_paren").performClick()
        composeTestRule.onNodeWithTag("key_add").performClick()
        composeTestRule.onNodeWithTag("key_5").performClick()
        composeTestRule.onNodeWithTag("key_0").performClick()
        composeTestRule.onNodeWithTag("key_equals").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("display_result").assertTextContains("1,050")

        // Navigate to History screen and verify entry is saved
        composeTestRule.onNodeWithTag("nav_history_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("history_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("history_item_1").assertIsDisplayed()

        // Clear history via confirmation dialog
        composeTestRule.onNodeWithTag("history_clear_all_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dialog_confirm_clear").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("history_empty_state").assertIsDisplayed()
    }

    @Test
    fun divisionByZeroShowsErrorAndAcResets() {
        val repo = FakeCalculatorRepository()
        launchApp(repo)

        composeTestRule.onNodeWithTag("key_9").performClick()
        composeTestRule.onNodeWithTag("key_divide").performClick()
        composeTestRule.onNodeWithTag("key_0").performClick()
        composeTestRule.onNodeWithTag("key_equals").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("display_result").assertTextContains("Cannot divide by zero")

        composeTestRule.onNodeWithTag("key_ac").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("display_result").assertTextContains("0")
    }

    @Test
    fun settingsThemeStudioAndAboutNavigationWork() {
        val repo = FakeCalculatorRepository()
        val viewModel = launchApp(repo)

        // Open Settings
        composeTestRule.onNodeWithTag("nav_settings_button").performClick()
        composeTestRule.waitForIdle()

        // Switch to Light Glass mode
        composeTestRule.onNodeWithTag("settings_theme_light").performClick()
        composeTestRule.waitForIdle()
        assertEquals(GlassMode.LIGHT, viewModel.settings.value.glassMode)

        // Toggle haptic and sound switches
        composeTestRule.onNodeWithTag("settings_haptic_switch").performClick()
        composeTestRule.onNodeWithTag("settings_sound_switch").performClick()
        composeTestRule.waitForIdle()
        assertEquals(false, viewModel.settings.value.hapticEnabled)
        assertEquals(false, viewModel.settings.value.soundEnabled)

        // Change decimal precision to 2
        composeTestRule.onNodeWithTag("settings_decimal_row").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("decimal_option_two").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(DecimalPrecision.TWO, viewModel.settings.value.decimalPrecision)

        // Navigate to About screen and back
        composeTestRule.onNodeWithTag("settings_about_row").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_rate_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("top_bar_back_button").performClick()
        composeTestRule.waitForIdle()

        // Navigate to Theme Studio and pick Aurora Mint palette
        composeTestRule.onNodeWithTag("settings_open_theme_studio").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("palette_aurora_mint").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(NeonPalette.AURORA_MINT, viewModel.settings.value.neonPalette)
    }
}
