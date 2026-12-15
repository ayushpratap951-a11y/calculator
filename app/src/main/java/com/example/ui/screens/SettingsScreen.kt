package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ButtonStyle
import com.example.data.local.DecimalPrecision
import com.example.data.local.GlassMode
import com.example.data.local.NeonPalette
import com.example.data.local.UserSettings
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPillButton
import com.example.ui.components.GlassSwitch
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LuminousGlassText
import com.example.ui.theme.LocalGlassColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onBack: () -> Unit,
    onSelectQuickTheme: (GlassMode, NeonPalette) -> Unit,
    onOpenThemeStudio: () -> Unit,
    onToggleHaptic: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onSelectButtonStyle: (ButtonStyle) -> Unit,
    onSelectDecimalPrecision: (DecimalPrecision) -> Unit,
    onOpenAbout: () -> Unit,
    onShareApp: () -> Unit,
    onSubmitRating: (Int) -> Unit
) {
    val colors = LocalGlassColors.current
    var expandButtonStyle by remember { mutableStateOf(false) }
    var expandDecimalPlaces by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }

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
                title = stringResource(R.string.screen_settings),
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Visual Theme Quick Switcher Card (Neon Prism, Obsidian Dark, Light Crystal)
                GlassPanel(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_theme_section),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ThemePreviewTile(
                                label = "Neon",
                                gradient = listOf(Color(0xFF0A1647), Color(0xFF22E1FF), Color(0xFF9C40FF)),
                                selected = settings.glassMode == GlassMode.DARK &&
                                    settings.neonPalette == NeonPalette.CYBER_PRISM,
                                onClick = { onSelectQuickTheme(GlassMode.DARK, NeonPalette.CYBER_PRISM) },
                                testTagName = "settings_theme_neon",
                                modifier = Modifier.weight(1f)
                            )
                            ThemePreviewTile(
                                label = "Dark",
                                gradient = listOf(Color(0xFF070B18), Color(0xFF1E293B), Color(0xFF38BDF8)),
                                selected = settings.glassMode == GlassMode.DARK &&
                                    settings.neonPalette == NeonPalette.OBSIDIAN_ICE,
                                onClick = { onSelectQuickTheme(GlassMode.DARK, NeonPalette.OBSIDIAN_ICE) },
                                testTagName = "settings_theme_dark",
                                modifier = Modifier.weight(1f)
                            )
                            ThemePreviewTile(
                                label = "Light Glass",
                                gradient = listOf(Color(0xFFFFFFFF), Color(0xFFDCEBFF), Color(0xFFE0D4FF)),
                                selected = settings.glassMode == GlassMode.LIGHT,
                                onClick = { onSelectQuickTheme(GlassMode.LIGHT, settings.neonPalette) },
                                testTagName = "settings_theme_light",
                                isLightTile = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Customize Neon Studio Navigation Card
                SettingsActionRow(
                    icon = Icons.Rounded.Palette,
                    title = stringResource(R.string.settings_customize_neon),
                    subtitle = stringResource(R.string.settings_customize_neon_subtitle),
                    accentColor = colors.neonSecondary,
                    onClick = onOpenThemeStudio,
                    testTagName = "settings_open_theme_studio"
                )

                // Haptic Feedback Toggle
                GlassPanel(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Vibration,
                            contentDescription = null,
                            tint = colors.neonPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_haptic),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = stringResource(R.string.settings_haptic_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                        GlassSwitch(
                            checked = settings.hapticEnabled,
                            onCheckedChange = onToggleHaptic,
                            testTagName = "settings_haptic_switch",
                            contentDesc = stringResource(R.string.settings_haptic)
                        )
                    }
                }

                // Button Sound Toggle
                GlassPanel(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = colors.neonTertiary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_sound),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = stringResource(R.string.settings_sound_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                        GlassSwitch(
                            checked = settings.soundEnabled,
                            onCheckedChange = onToggleSound,
                            testTagName = "settings_sound_switch",
                            contentDesc = stringResource(R.string.settings_sound)
                        )
                    }
                }

                // Button Style Expandable Glass Selector
                GlassPanel(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandButtonStyle = !expandButtonStyle }
                                .testTag("settings_button_style_row")
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = colors.neonPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = stringResource(R.string.settings_button_style),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = settings.buttonStyle.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.neonPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (expandButtonStyle) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = colors.textSecondary
                            )
                        }
                        AnimatedVisibility(visible = expandButtonStyle) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                            ) {
                                ButtonStyle.entries.forEach { style ->
                                    val selected = settings.buttonStyle == style
                                    GlassPillButton(
                                        text = style.displayName,
                                        isAccent = selected,
                                        onClick = { onSelectButtonStyle(style) },
                                        testTagName = "button_style_${style.name.lowercase()}",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Decimal Places Expandable Glass Selector
                GlassPanel(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandDecimalPlaces = !expandDecimalPlaces }
                                .testTag("settings_decimal_row")
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = ".00",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.neonSecondary
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = stringResource(R.string.settings_decimal_places),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = settings.decimalPrecision.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.neonPrimary,
                                modifier = Modifier.testTag("settings_decimal_value")
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (expandDecimalPlaces) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = colors.textSecondary
                            )
                        }
                        AnimatedVisibility(visible = expandDecimalPlaces) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                            ) {
                                DecimalPrecision.entries.forEach { precision ->
                                    val selected = settings.decimalPrecision == precision
                                    GlassPillButton(
                                        text = precision.displayName,
                                        isAccent = selected,
                                        onClick = { onSelectDecimalPrecision(precision) },
                                        testTagName = "decimal_option_${precision.name.lowercase()}"
                                    )
                                }
                            }
                        }
                    }
                }

                // About App Row
                SettingsActionRow(
                    icon = Icons.Rounded.Info,
                    title = stringResource(R.string.settings_about_app),
                    subtitle = stringResource(R.string.app_version_label),
                    accentColor = colors.neonPrimary,
                    onClick = onOpenAbout,
                    testTagName = "settings_about_row"
                )

                // Share App Row
                SettingsActionRow(
                    icon = Icons.Rounded.Share,
                    title = stringResource(R.string.action_share_app),
                    subtitle = stringResource(R.string.settings_share_subtitle),
                    accentColor = colors.neonTertiary,
                    onClick = onShareApp,
                    testTagName = "settings_share_row"
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Glowing Rate Us Button (matching reference artwork!)
                GlassPillButton(
                    text = if (settings.userRating > 0) {
                        "${stringResource(R.string.action_rate_us)} (${settings.userRating}★)"
                    } else {
                        stringResource(R.string.action_rate_us)
                    },
                    leadingIcon = Icons.Rounded.Star,
                    isAccent = true,
                    onClick = { showRateDialog = true },
                    testTagName = "settings_rate_us_button",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showRateDialog) {
        RateAppGlassDialog(
            initialStars = settings.userRating.takeIf { it > 0 } ?: 5,
            onDismiss = { showRateDialog = false },
            onSubmit = { stars ->
                onSubmitRating(stars)
                showRateDialog = false
            }
        )
    }
}

@Composable
private fun ThemePreviewTile(
    label: String,
    gradient: List<Color>,
    selected: Boolean,
    onClick: () -> Unit,
    testTagName: String,
    isLightTile: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = LocalGlassColors.current
    val shape = RoundedCornerShape(18.dp)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.08f)
                .clip(shape)
                .background(Brush.linearGradient(gradient))
                .clickable(onClick = onClick)
                .testTag(testTagName)
                .drawWithContent {
                    drawContent()
                    val cr = 18.dp.toPx()
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            if (selected) {
                                listOf(colors.neonPrimary, colors.neonTertiary)
                            } else {
                                listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.15f))
                            }
                        ),
                        topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                        size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                        cornerRadius = CornerRadius(cr, cr),
                        style = Stroke(width = if (selected) 2.2.dp.toPx() else 1.dp.toPx())
                    )
                }
        ) {
            // Subtle glass wave highlight inside preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (isLightTile) 0.7f else 0.28f),
                                Color.Transparent
                            )
                        )
                    )
            )
            // Checkmark badge
            if (selected) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(24.dp)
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
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.neonPrimary else colors.textSecondary
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTagName: String
) {
    val colors = LocalGlassColors.current
    GlassPanel(
        cornerRadius = 20.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTagName)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.textSecondary
            )
        }
    }
}

@Composable
fun RateAppGlassDialog(
    initialStars: Int,
    onDismiss: () -> Unit,
    onSubmit: (Int) -> Unit
) {
    val colors = LocalGlassColors.current
    var selectedStars by remember { mutableIntStateOf(initialStars.coerceIn(1, 5)) }

    GlassDialog(onDismissRequest = onDismiss) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            LuminousGlassText(
                text = stringResource(R.string.rate_dialog_title),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.rate_dialog_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (1..5).forEach { star ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { selectedStars = star }
                            .testTag("rate_star_$star")
                    ) {
                        Icon(
                            imageVector = if (star <= selectedStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = "$star stars",
                            tint = if (star <= selectedStars) Color(0xFFFFCA28) else colors.textSecondary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                GlassPillButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismiss,
                    testTagName = "rate_cancel_button",
                    modifier = Modifier.weight(1f)
                )
                GlassPillButton(
                    text = stringResource(R.string.action_submit_rating),
                    isAccent = true,
                    onClick = { onSubmit(selectedStars) },
                    testTagName = "rate_submit_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
