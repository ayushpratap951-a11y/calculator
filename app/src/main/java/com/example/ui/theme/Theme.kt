package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.data.local.ButtonStyle
import com.example.data.local.GlassMode
import com.example.data.local.NeonPalette
import com.example.data.local.UserSettings

val LocalGlassColors = staticCompositionLocalOf {
    createGlassThemeColors(
        mode = GlassMode.DARK,
        palette = NeonPalette.CYBER_PRISM,
        buttonStyle = ButtonStyle.ULTRA_3D_GLASS,
        glowIntensity = 0.85f
    )
}

val GlassShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun GlassCalculatorTheme(
    settings: UserSettings = UserSettings(),
    content: @Composable () -> Unit
) {
    val glassColors = createGlassThemeColors(
        mode = settings.glassMode,
        palette = settings.neonPalette,
        buttonStyle = settings.buttonStyle,
        glowIntensity = settings.glowIntensity
    )

    val materialColorScheme = if (glassColors.isDark) {
        darkColorScheme(
            primary = glassColors.neonPrimary,
            secondary = glassColors.neonSecondary,
            tertiary = glassColors.neonTertiary,
            background = glassColors.bgTop,
            surface = glassColors.bgMid,
            onPrimary = glassColors.textOnAccent,
            onSecondary = glassColors.textOnAccent,
            onBackground = glassColors.textPrimary,
            onSurface = glassColors.textPrimary,
            error = glassColors.dangerPrimary
        )
    } else {
        lightColorScheme(
            primary = glassColors.neonPrimary,
            secondary = glassColors.neonSecondary,
            tertiary = glassColors.neonTertiary,
            background = glassColors.bgTop,
            surface = glassColors.bgMid,
            onPrimary = glassColors.textOnAccent,
            onSecondary = glassColors.textOnAccent,
            onBackground = glassColors.textPrimary,
            onSurface = glassColors.textPrimary,
            error = glassColors.dangerPrimary
        )
    }

    CompositionLocalProvider(LocalGlassColors provides glassColors) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = GlassTypography,
            shapes = GlassShapes,
            content = content
        )
    }
}
