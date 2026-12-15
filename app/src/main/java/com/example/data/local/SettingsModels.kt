package com.example.data.local

enum class GlassMode {
    DARK,
    LIGHT
}

enum class NeonPalette(val displayName: String, val subtitle: String) {
    CYBER_PRISM("Neon Prism", "Electric Cyan & Magenta"),
    OBSIDIAN_ICE("Obsidian Frost", "Deep Smoke & Glacial Blue"),
    AURORA_MINT("Aurora Mint", "Emerald & Prism Teal"),
    PLASMA_ROSE("Plasma Rose", "Hot Magenta & Royal Violet"),
    SOLAR_NOVA("Solar Nova", "Amber Gold & Neon Coral")
}

enum class ButtonStyle(val displayName: String) {
    ULTRA_3D_GLASS("Glass"),
    FROSTED_CRYSTAL("Frosted"),
    NEON_EDGE("Neon")
}

enum class DecimalPrecision(val displayName: String, val digits: Int) {
    AUTO("Auto", -1),
    ZERO("0", 0),
    TWO("2", 2),
    FOUR("4", 4),
    SIX("6", 6),
    EIGHT("8", 8)
}

data class UserSettings(
    val glassMode: GlassMode = GlassMode.DARK,
    val neonPalette: NeonPalette = NeonPalette.CYBER_PRISM,
    val buttonStyle: ButtonStyle = ButtonStyle.ULTRA_3D_GLASS,
    val decimalPrecision: DecimalPrecision = DecimalPrecision.AUTO,
    val hapticEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val glowIntensity: Float = 0.85f,
    val userRating: Int = 0
)
