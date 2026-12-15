package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ButtonStyle
import com.example.data.local.CalculationHistoryEntity
import com.example.data.local.CalculatorRepository
import com.example.data.local.DecimalPrecision
import com.example.data.local.GlassMode
import com.example.data.local.NeonPalette
import com.example.data.local.UserSettings
import com.example.domain.engine.CalculationResult
import com.example.domain.engine.ExpressionEditor
import com.example.domain.engine.MathEngine
import com.example.domain.engine.MathError
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class CalculatorUiState(
    val rawExpression: String = "",
    val displayExpression: String = "",
    val primaryDisplay: String = "0",
    val previewResult: String? = null,
    val lastEvaluatedValue: BigDecimal? = null,
    val error: MathError? = null,
    val justEvaluated: Boolean = false
)

sealed interface CalculatorEvent {
    data class CopyText(val text: String) : CalculatorEvent
    data class ShowMessage(val message: String) : CalculatorEvent
}

class CalculatorViewModel(
    private val repository: CalculatorRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    val settings: StateFlow<UserSettings> = repository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettings()
    )

    val history: StateFlow<List<CalculationHistoryEntity>> = repository.history.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _events = MutableSharedFlow<CalculatorEvent>()
    val events: SharedFlow<CalculatorEvent> = _events.asSharedFlow()

    init {
        // Re-format primary display / live preview immediately when DecimalPrecision changes
        viewModelScope.launch {
            settings.collect { currentSettings ->
                _uiState.update { state ->
                    if (state.justEvaluated && state.lastEvaluatedValue != null) {
                        val reformatted = MathEngine.formatNumber(
                            state.lastEvaluatedValue,
                            currentSettings.decimalPrecision
                        )
                        state.copy(primaryDisplay = reformatted)
                    } else if (state.rawExpression.isNotEmpty() && state.error == null) {
                        val preview = MathEngine.evaluateLivePreview(
                            state.rawExpression,
                            currentSettings.decimalPrecision
                        )
                        state.copy(previewResult = preview)
                    } else {
                        state
                    }
                }
            }
        }
    }

    fun onDigit(digit: Char) {
        _uiState.update { state ->
            val base = if (state.error != null) "" else state.rawExpression
            val next = ExpressionEditor.appendDigit(base, digit, state.justEvaluated)
            buildTypingState(next)
        }
    }

    fun onDecimal() {
        _uiState.update { state ->
            val base = if (state.error != null) "" else state.rawExpression
            val next = ExpressionEditor.appendDecimal(base, state.justEvaluated)
            buildTypingState(next)
        }
    }

    fun onOperator(operator: Char) {
        _uiState.update { state ->
            val base = if (state.error != null) "" else state.rawExpression
            val next = ExpressionEditor.appendOperator(base, operator)
            buildTypingState(next)
        }
    }

    fun onPercent() {
        _uiState.update { state ->
            val base = if (state.error != null) "" else state.rawExpression
            val next = ExpressionEditor.appendPercent(base)
            buildTypingState(next)
        }
    }

    fun onOpenParen() {
        _uiState.update { state ->
            val base = if (state.error != null) "" else state.rawExpression
            val next = ExpressionEditor.appendOpenParen(base, state.justEvaluated)
            buildTypingState(next)
        }
    }

    fun onCloseParen() {
        _uiState.update { state ->
            val base = if (state.error != null) "" else state.rawExpression
            val next = ExpressionEditor.appendCloseParen(base)
            buildTypingState(next)
        }
    }

    fun onToggleSign() {
        _uiState.update { state ->
            val base = if (state.error != null) "" else state.rawExpression
            val next = ExpressionEditor.toggleSign(base)
            buildTypingState(next)
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            if (state.error != null) {
                CalculatorUiState()
            } else {
                val next = ExpressionEditor.backspace(state.rawExpression)
                buildTypingState(next)
            }
        }
    }

    fun onAllClear() {
        _uiState.value = CalculatorUiState()
    }

    fun onEquals() {
        val currentState = _uiState.value
        val expr = currentState.rawExpression
        if (expr.isBlank()) return

        val precision = settings.value.decimalPrecision
        when (val result = MathEngine.evaluate(expr, precision)) {
            is CalculationResult.Success -> {
                val formattedExpr = MathEngine.formatExpressionForDisplay(expr)
                _uiState.value = CalculatorUiState(
                    rawExpression = result.plainString.replace("-", "−"),
                    displayExpression = formattedExpr,
                    primaryDisplay = result.formatted,
                    previewResult = null,
                    lastEvaluatedValue = result.value,
                    error = null,
                    justEvaluated = true
                )
                // Save calculation to persistent Room history if it involved an actual computation
                val hasOperation = expr.any { it in charArrayOf('+', '−', '-', '×', '*', '÷', '/', '%', '(') }
                if (hasOperation) {
                    viewModelScope.launch {
                        repository.saveHistory(
                            expression = expr,
                            formattedExpression = formattedExpr,
                            result = result.formatted,
                            rawResult = result.plainString
                        )
                    }
                }
            }
            is CalculationResult.Error -> {
                _uiState.update {
                    it.copy(
                        error = result.error,
                        previewResult = null,
                        justEvaluated = false
                    )
                }
            }
        }
    }

    fun loadFromHistory(entry: CalculationHistoryEntity) {
        val precision = settings.value.decimalPrecision
        val eval = MathEngine.evaluate(entry.expression, precision)
        val evaluatedVal = (eval as? CalculationResult.Success)?.value
        val formattedResult = (eval as? CalculationResult.Success)?.formatted ?: entry.result
        _uiState.value = CalculatorUiState(
            rawExpression = entry.rawResult.replace("-", "−"),
            displayExpression = entry.formattedExpression,
            primaryDisplay = formattedResult,
            previewResult = null,
            lastEvaluatedValue = evaluatedVal,
            error = null,
            justEvaluated = true
        )
    }

    fun requestCopyCurrentResult() {
        val state = _uiState.value
        if (state.error != null) return
        val valueToCopy = state.previewResult ?: state.primaryDisplay
        viewModelScope.launch {
            _events.emit(CalculatorEvent.CopyText(valueToCopy))
        }
    }

    fun requestCopyText(text: String) {
        viewModelScope.launch {
            _events.emit(CalculatorEvent.CopyText(text))
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { repository.deleteHistoryItem(id) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    fun setGlassMode(mode: GlassMode) {
        viewModelScope.launch { repository.setGlassMode(mode) }
    }

    fun toggleGlassMode() {
        val next = if (settings.value.glassMode == GlassMode.DARK) GlassMode.LIGHT else GlassMode.DARK
        setGlassMode(next)
    }

    fun setNeonPalette(palette: NeonPalette) {
        viewModelScope.launch { repository.setNeonPalette(palette) }
    }

    fun setButtonStyle(style: ButtonStyle) {
        viewModelScope.launch { repository.setButtonStyle(style) }
    }

    fun setDecimalPrecision(precision: DecimalPrecision) {
        viewModelScope.launch { repository.setDecimalPrecision(precision) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setGlowIntensity(intensity: Float) {
        viewModelScope.launch { repository.setGlowIntensity(intensity) }
    }

    fun setUserRating(stars: Int) {
        viewModelScope.launch { repository.setUserRating(stars) }
    }

    private fun buildTypingState(rawExpr: String): CalculatorUiState {
        if (rawExpr.isEmpty()) {
            return CalculatorUiState()
        }
        val formattedExpr = MathEngine.formatExpressionForDisplay(rawExpr)
        val preview = MathEngine.evaluateLivePreview(rawExpr, settings.value.decimalPrecision)
        return CalculatorUiState(
            rawExpression = rawExpr,
            displayExpression = formattedExpr,
            primaryDisplay = formattedExpr,
            previewResult = preview,
            lastEvaluatedValue = null,
            error = null,
            justEvaluated = false
        )
    }

    class Factory(private val repository: CalculatorRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalculatorViewModel(repository) as T
        }
    }
}
