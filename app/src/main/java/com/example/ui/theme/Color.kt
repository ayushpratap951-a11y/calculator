package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.local.ButtonStyle
import com.example.data.local.GlassMode
import com.example.data.local.NeonPalette

@Immutable
data class GlassThemeColors(
    val isDark: Boolean,
    val palette: NeonPalette,
    val buttonStyle: ButtonStyle,
    val glowIntensity: Float,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val bgScrim: Color,
    val neonPrimary: Color,
    val neonSecondary: Color,
    val neonTertiary: Color,
    val dangerPrimary: Color,
    val dangerSecondary: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val operatorFillTop: Color,
    val operatorFillBottom: Color,
    val functionFillTop: Color,
    val functionFillBottom: Color,
    val dangerFillTop: Color,
    val dangerFillBottom: Color,
    val equalsFillStart: Color,
    val equalsFillMid: Color,
    val equalsFillEnd: Color,
    val displayFillTop: Color,
    val displayFillBottom: Color,
    val cardFillTop: Color,
    val cardFillBottom: Color,
    val specularHighlight: Color,
    val bottomBevel: Color,
    val ambientShadow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textOnAccent: Color,
    val textGlow: Color,
    val particleColorA: Color,
    val particleColorB: Color
)

fun createGlassThemeColors(
    mode: GlassMode,
    palette: NeonPalette,
    buttonStyle: ButtonStyle,
    glowIntensity: Float
): GlassThemeColors {
    val isDark = mode == GlassMode.DARK

    val (primary, secondary, tertiary) = when (palette) {
        NeonPalette.CYBER_PRISM -> Triple(
            Color(0xFF22E1FF), // Electric Cyan
            Color(0xFF7B61FF), // Luminous Violet
            Color(0xFFE040FB)  // Neon Magenta Pink
        )
        NeonPalette.OBSIDIAN_ICE -> Triple(
            Color(0xFF60A5FA), // Ice Blue
            Color(0xFF94A3B8), // Silver Frost
            Color(0xFF38BDF8)  // Glacial Cyan
        )
        NeonPalette.AURORA_MINT -> Triple(
            Color(0xFF10F5A8), // Neon Emerald
            Color(0xFF06B6D4), // Prism Teal
            Color(0xFF6366F1)  // Aurora Indigo
        )
        NeonPalette.PLASMA_ROSE -> Triple(
            Color(0xFFFF3D9A), // Plasma Rose
            Color(0xFFA855F7), // Neon Purple
            Color(0xFF38BDF8)  // Electric Sky
        )
        NeonPalette.SOLAR_NOVA -> Triple(
            Color(0xFFFFB830), // Solar Gold
            Color(0xFFFF5E7E), // Neon Coral
            Color(0xFFA855F7)  // Sunset Violet
        )
    }

    return if (isDark) {
        GlassThemeColors(
            isDark = true,
            palette = palette,
            buttonStyle = buttonStyle,
            glowIntensity = glowIntensity,
            bgTop = Color(0xFF050819),
            bgMid = Color(0xFF0A1130),
            bgBottom = Color(0xFF060A21),
            bgScrim = Color(0x8805081A),
            neonPrimary = primary,
            neonSecondary = secondary,
            neonTertiary = tertiary,
            dangerPrimary = Color(0xFFFF2E7A),
            dangerSecondary = Color(0xFFFF6B9D),
            glassFillTop = Color(0x36FFFFFF),
            glassFillBottom = Color(0x161E2B66),
            operatorFillTop = secondary.copy(alpha = 0.34f),
            operatorFillBottom = tertiary.copy(alpha = 0.18f),
            functionFillTop = primary.copy(alpha = 0.24f),
            functionFillBottom = Color(0x1E1B2B5C),
            dangerFillTop = Color(0x52FF2E7A),
            dangerFillBottom = Color(0x286B0D35),
            equalsFillStart = primary.copy(alpha = 0.72f),
            equalsFillMid = secondary.copy(alpha = 0.74f),
            equalsFillEnd = tertiary.copy(alpha = 0.78f),
            displayFillTop = Color(0x2E1D3470),
            displayFillBottom = Color(0x4A091233),
            cardFillTop = Color(0x2A233672),
            cardFillBottom = Color(0x3D0B1438),
            specularHighlight = Color(0x99FFFFFF),
            bottomBevel = Color(0x45000414),
            ambientShadow = Color(0x8A010312),
            textPrimary = Color(0xFFF8FAFF),
            textSecondary = Color(0xB8C7D6FF),
            textOnAccent = Color(0xFFFFFFFF),
            textGlow = primary.copy(alpha = 0.65f),
            particleColorA = primary.copy(alpha = 0.30f),
            particleColorB = tertiary.copy(alpha = 0.28f)
        )
    } else {
        GlassThemeColors(
            isDark = false,
            palette = palette,
            buttonStyle = buttonStyle,
            glowIntensity = glowIntensity,
            bgTop = Color(0xFFEAF3FF),
            bgMid = Color(0xFFF2EDFF),
            bgBottom = Color(0xFFE4EEFF),
            bgScrim = Color(0x52F3F7FF),
            neonPrimary = darkenForLight(primary),
            neonSecondary = darkenForLight(secondary),
            neonTertiary = darkenForLight(tertiary),
            dangerPrimary = Color(0xFFE11D64),
            dangerSecondary = Color(0xFFF43F7A),
            glassFillTop = Color(0xCCFFFFFF),
            glassFillBottom = Color(0x80DDE8FF),
            operatorFillTop = secondary.copy(alpha = 0.22f),
            operatorFillBottom = tertiary.copy(alpha = 0.14f),
            functionFillTop = primary.copy(alpha = 0.20f),
            functionFillBottom = Color(0x99E5F2FF),
            dangerFillTop = Color(0x38F43F7A),
            dangerFillBottom = Color(0x20FF80AB),
            equalsFillStart = darkenForLight(primary).copy(alpha = 0.88f),
            equalsFillMid = darkenForLight(secondary).copy(alpha = 0.88f),
            equalsFillEnd = darkenForLight(tertiary).copy(alpha = 0.90f),
            displayFillTop = Color(0xCCFFFFFF),
            displayFillBottom = Color(0x8CE3ECFF),
            cardFillTop = Color(0xC4FFFFFF),
            cardFillBottom = Color(0x8AE6EFFF),
            specularHighlight = Color(0xEEFFFFFF),
            bottomBevel = Color(0x285B73A8),
            ambientShadow = Color(0x33415794),
            textPrimary = Color(0xFF0E1836),
            textSecondary = Color(0xFF475782),
            textOnAccent = Color(0xFFFFFFFF),
            textGlow = primary.copy(alpha = 0.35f),
            particleColorA = primary.copy(alpha = 0.24f),
            particleColorB = tertiary.copy(alpha = 0.22f)
        )
    }
}

private fun darkenForLight(color: Color): Color {
    return Color(
        red = (color.red * 0.78f).coerceIn(0f, 1f),
        green = (color.green * 0.74f).coerceIn(0f, 1f),
        blue = (color.blue * 0.86f).coerceIn(0f, 1f),
        alpha = 1f
    )
}
