package com.example

import com.example.data.local.ButtonStyle
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.CalculatorRepository
import com.example.data.local.DecimalPrecision
import com.example.data.local.GlassMode
import com.example.data.local.NeonPalette
import com.example.data.local.UserSettings
import com.example.domain.engine.MathError
import com.example.ui.viewmodel.CalculatorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalculatorViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class InMemoryCalculatorRepository : CalculatorRepository {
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

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fullCalculationHistoryAndReloadFlow() = runTest {
        val repo = InMemoryCalculatorRepository()
        val vm = CalculatorViewModel(repo)
        val collectHistory = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.history.collect {}
        }
        val collectSettings = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.settings.collect {}
        }

        // Compute (125 × 8) + 50 = 1,050
        vm.onOpenParen()
        "125".forEach { vm.onDigit(it) }
        vm.onOperator('×')
        vm.onDigit('8')
        vm.onCloseParen()
        vm.onOperator('+')
        "50".forEach { vm.onDigit(it) }
        assertEquals("1,050", vm.uiState.value.previewResult)

        vm.onEquals()
        advanceUntilIdle()

        assertEquals("1,050", vm.uiState.value.primaryDisplay)
        assertEquals(1, vm.history.value.size)
        assertEquals("1,050", vm.history.value.first().result)

        // Clear calculator and reload from history
        vm.onAllClear()
        assertEquals("0", vm.uiState.value.primaryDisplay)
        vm.loadFromHistory(vm.history.value.first())
        assertEquals("1,050", vm.uiState.value.primaryDisplay)

        // Delete & Clear history
        vm.clearHistory()
        advanceUntilIdle()
        assertTrue(vm.history.value.isEmpty())

        collectHistory.cancel()
        collectSettings.cancel()
    }

    @Test
    fun settingsChangesUpdateStateAndReformatResult() = runTest {
        val repo = InMemoryCalculatorRepository()
        val vm = CalculatorViewModel(repo)
        val collectSettings = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.settings.collect {}
        }

        // 10 ÷ 3
        vm.onDigit('1')
        vm.onDigit('0')
        vm.onOperator('÷')
        vm.onDigit('3')
        vm.onEquals()
        advanceUntilIdle()

        vm.setDecimalPrecision(DecimalPrecision.TWO)
        advanceUntilIdle()
        assertEquals("3.33", vm.uiState.value.primaryDisplay)

        vm.setDecimalPrecision(DecimalPrecision.FOUR)
        advanceUntilIdle()
        assertEquals("3.3333", vm.uiState.value.primaryDisplay)

        vm.toggleGlassMode()
        vm.setNeonPalette(NeonPalette.AURORA_MINT)
        vm.setButtonStyle(ButtonStyle.FROSTED_CRYSTAL)
        vm.setHapticEnabled(false)
        vm.setSoundEnabled(false)
        vm.setGlowIntensity(0.6f)
        vm.setUserRating(5)
        advanceUntilIdle()

        assertEquals(GlassMode.LIGHT, vm.settings.value.glassMode)
        assertEquals(NeonPalette.AURORA_MINT, vm.settings.value.neonPalette)
        assertEquals(ButtonStyle.FROSTED_CRYSTAL, vm.settings.value.buttonStyle)
        assertEquals(false, vm.settings.value.hapticEnabled)
        assertEquals(false, vm.settings.value.soundEnabled)
        assertEquals(0.6f, vm.settings.value.glowIntensity, 0.001f)
        assertEquals(5, vm.settings.value.userRating)

        collectSettings.cancel()
    }

    @Test
    fun divisionByZeroAndBackspaceRecovery() = runTest {
        val repo = InMemoryCalculatorRepository()
        val vm = CalculatorViewModel(repo)

        vm.onDigit('8')
        vm.onOperator('÷')
        vm.onDigit('0')
        vm.onEquals()
        advanceUntilIdle()

        assertEquals(MathError.DIVISION_BY_ZERO, vm.uiState.value.error)

        vm.onBackspace()
        assertNull(vm.uiState.value.error)
        assertEquals("0", vm.uiState.value.primaryDisplay)
    }
}
