package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ButtonStyle
import com.example.data.local.GlassMode
import com.example.data.local.NeonPalette
import com.example.data.local.UserSettings
import com.example.ui.components.GlassButton3D
import com.example.ui.components.GlassKeyVariant
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPillButton
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LuminousGlassText
import com.example.ui.theme.LocalGlassColors
import com.example.ui.theme.createGlassThemeColors
import kotlin.math.roundToInt

@Composable
fun ThemeCustomizationScreen(
    settings: UserSettings,
    onBack: () -> Unit,
    onSelectGlassMode: (GlassMode) -> Unit,
    onSelectNeonPalette: (NeonPalette) -> Unit,
    onSelectButtonStyle: (ButtonStyle) -> Unit,
    onGlowIntensityChange: (Float) -> Unit
) {
    val colors = LocalGlassColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            GlassTopBar(
                title = stringResource(R.string.screen_themes),
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Live Interactive 3D Glass Preview
                GlassPanel(
                    cornerRadius = 24.dp,
                    showCausticWaves = true,
                    isDisplaySurface = true,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.theme_preview_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.neonPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "(125 × 8) + 50",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary,
                            modifier = Modifier.align(Alignment.End)
                        )
                        LuminousGlassText(
                            text = "1,050",
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp),
                            color = colors.textPrimary,
                            modifier = Modifier.align(Alignment.End)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            GlassButton3D(
                                label = "AC",
                                variant = GlassKeyVariant.DANGER,
                                onClick = {},
                                testTagName = "preview_key_ac",
                                cornerRadius = 16.dp,
                                fontSizeSp = 16f,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )
                            GlassButton3D(
                                label = "7",
                                variant = GlassKeyVariant.NUMBER,
                                onClick = {},
                                testTagName = "preview_key_7",
                                cornerRadius = 16.dp,
                                fontSizeSp = 20f,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )
                            GlassButton3D(
                                label = "×",
                                variant = GlassKeyVariant.OPERATOR,
                                onClick = {},
                                testTagName = "preview_key_mul",
                                cornerRadius = 16.dp,
                                fontSizeSp = 22f,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                            )
                            GlassButton3D(
                                label = "=",
                                variant = GlassKeyVariant.EQUALS,
                                onClick = {},
                                testTagName = "preview_key_eq",
                                cornerRadius = 16.dp,
                                fontSizeSp = 22f,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .fillMaxSize()
                            )
                        }
                    }
                }

                // Dark Glass vs Light Glass Mode
                GlassPanel(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.theme_mode_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GlassPillButton(
                                text = stringResource(R.string.theme_mode_dark),
                                leadingIcon = Icons.Rounded.DarkMode,
                                isAccent = settings.glassMode == GlassMode.DARK,
                                onClick = { onSelectGlassMode(GlassMode.DARK) },
                                testTagName = "theme_studio_dark_mode",
                                modifier = Modifier.weight(1f)
                            )
                            GlassPillButton(
                                text = stringResource(R.string.theme_mode_light),
                                leadingIcon = Icons.Rounded.LightMode,
                                isAccent = settings.glassMode == GlassMode.LIGHT,
                                onClick = { onSelectGlassMode(GlassMode.LIGHT) },
                                testTagName = "theme_studio_light_mode",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Neon Lighting Palettes
                GlassPanel(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.theme_neon_palette_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        NeonPalette.entries.forEach { palette ->
                            val previewPaletteColors = createGlassThemeColors(
                                mode = GlassMode.DARK,
                                palette = palette,
                                buttonStyle = settings.buttonStyle,
                                glowIntensity = 1f
                            )
                            val isSelected = settings.neonPalette == palette

                            GlassPanel(
                                cornerRadius = 16.dp,
                                borderWidth = if (isSelected) 1.8.dp else 1.dp,
                                borderBrush = if (isSelected) {
                                    Brush.horizontalGradient(
                                        listOf(
                                            previewPaletteColors.neonPrimary,
                                            previewPaletteColors.neonTertiary
                                        )
                                    )
                                } else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectNeonPalette(palette) }
                                    .testTag("palette_${palette.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(
                                                        previewPaletteColors.neonPrimary,
                                                        previewPaletteColors.neonSecondary,
                                                        previewPaletteColors.neonTertiary
                                                    )
                                                )
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = palette.displayName,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = palette.subtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.textSecondary
                                        )
                                    }
                                    if (isSelected) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(colors.neonPrimary)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected",
                                                tint = Color(0xFF041026),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3D Glass Material & Glow Intensity
                GlassPanel(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.theme_button_style_label),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ButtonStyle.entries.forEach { style ->
                                GlassPillButton(
                                    text = style.displayName,
                                    isAccent = settings.buttonStyle == style,
                                    onClick = { onSelectButtonStyle(style) },
                                    testTagName = "theme_style_${style.name.lowercase()}",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.theme_glow_intensity_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${(settings.glowIntensity * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.neonPrimary
                            )
                        }
                        Slider(
                            value = settings.glowIntensity,
                            onValueChange = onGlowIntensityChange,
                            valueRange = 0.25f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = colors.neonPrimary,
                                activeTrackColor = colors.neonPrimary,
                                inactiveTrackColor = colors.glassFillTop
                            ),
                            modifier = Modifier.testTag("theme_glow_slider")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
