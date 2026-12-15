package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "glass_calculator_settings"
)

class SettingsDataStore(private val dataStore: DataStore<Preferences>) {

    constructor(context: Context) : this(context.applicationContext.settingsDataStore)

    private object Keys {
        val GLASS_MODE = stringPreferencesKey("glass_mode")
        val NEON_PALETTE = stringPreferencesKey("neon_palette")
        val BUTTON_STYLE = stringPreferencesKey("button_style")
        val DECIMAL_PRECISION = stringPreferencesKey("decimal_precision")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val GLOW_INTENSITY = floatPreferencesKey("glow_intensity")
        val USER_RATING = intPreferencesKey("user_rating")
    }

    val settingsFlow: Flow<UserSettings> = dataStore.data.map { prefs ->
        UserSettings(
            glassMode = prefs[Keys.GLASS_MODE]?.let { runCatching { GlassMode.valueOf(it) }.getOrNull() }
                ?: GlassMode.DARK,
            neonPalette = prefs[Keys.NEON_PALETTE]?.let { runCatching { NeonPalette.valueOf(it) }.getOrNull() }
                ?: NeonPalette.CYBER_PRISM,
            buttonStyle = prefs[Keys.BUTTON_STYLE]?.let { runCatching { ButtonStyle.valueOf(it) }.getOrNull() }
                ?: ButtonStyle.ULTRA_3D_GLASS,
            decimalPrecision = prefs[Keys.DECIMAL_PRECISION]?.let { runCatching { DecimalPrecision.valueOf(it) }.getOrNull() }
                ?: DecimalPrecision.AUTO,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            glowIntensity = prefs[Keys.GLOW_INTENSITY] ?: 0.85f,
            userRating = prefs[Keys.USER_RATING] ?: 0
        )
    }

    suspend fun setGlassMode(mode: GlassMode) {
        dataStore.edit { it[Keys.GLASS_MODE] = mode.name }
    }

    suspend fun setNeonPalette(palette: NeonPalette) {
        dataStore.edit { it[Keys.NEON_PALETTE] = palette.name }
    }

    suspend fun setButtonStyle(style: ButtonStyle) {
        dataStore.edit { it[Keys.BUTTON_STYLE] = style.name }
    }

    suspend fun setDecimalPrecision(precision: DecimalPrecision) {
        dataStore.edit { it[Keys.DECIMAL_PRECISION] = precision.name }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setGlowIntensity(intensity: Float) {
        dataStore.edit { it[Keys.GLOW_INTENSITY] = intensity.coerceIn(0.25f, 1.0f) }
    }

    suspend fun setUserRating(stars: Int) {
        dataStore.edit { it[Keys.USER_RATING] = stars.coerceIn(0, 5) }
    }
}
