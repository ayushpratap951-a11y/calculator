package com.example.data.local

import kotlinx.coroutines.flow.Flow

interface CalculatorRepository {
    val history: Flow<List<CalculationHistoryEntity>>
    val settings: Flow<UserSettings>

    suspend fun saveHistory(
        expression: String,
        formattedExpression: String,
        result: String,
        rawResult: String
    )

    suspend fun deleteHistoryItem(id: Long)
    suspend fun clearHistory()

    suspend fun setGlassMode(mode: GlassMode)
    suspend fun setNeonPalette(palette: NeonPalette)
    suspend fun setButtonStyle(style: ButtonStyle)
    suspend fun setDecimalPrecision(precision: DecimalPrecision)
    suspend fun setHapticEnabled(enabled: Boolean)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setGlowIntensity(intensity: Float)
    suspend fun setUserRating(stars: Int)
}

class LocalCalculatorRepository(
    private val historyDao: CalculationHistoryDao,
    private val settingsDataStore: SettingsDataStore
) : CalculatorRepository {

    override val history: Flow<List<CalculationHistoryEntity>> = historyDao.observeAll()
    override val settings: Flow<UserSettings> = settingsDataStore.settingsFlow

    override suspend fun saveHistory(
        expression: String,
        formattedExpression: String,
        result: String,
        rawResult: String
    ) {
        historyDao.insert(
            CalculationHistoryEntity(
                expression = expression,
                formattedExpression = formattedExpression,
                result = result,
                rawResult = rawResult
            )
        )
    }

    override suspend fun deleteHistoryItem(id: Long) {
        historyDao.deleteById(id)
    }

    override suspend fun clearHistory() {
        historyDao.clearAll()
    }

    override suspend fun setGlassMode(mode: GlassMode) = settingsDataStore.setGlassMode(mode)
    override suspend fun setNeonPalette(palette: NeonPalette) = settingsDataStore.setNeonPalette(palette)
    override suspend fun setButtonStyle(style: ButtonStyle) = settingsDataStore.setButtonStyle(style)
    override suspend fun setDecimalPrecision(precision: DecimalPrecision) = settingsDataStore.setDecimalPrecision(precision)
    override suspend fun setHapticEnabled(enabled: Boolean) = settingsDataStore.setHapticEnabled(enabled)
    override suspend fun setSoundEnabled(enabled: Boolean) = settingsDataStore.setSoundEnabled(enabled)
    override suspend fun setGlowIntensity(intensity: Float) = settingsDataStore.setGlowIntensity(intensity)
    override suspend fun setUserRating(stars: Int) = settingsDataStore.setUserRating(stars)
}
