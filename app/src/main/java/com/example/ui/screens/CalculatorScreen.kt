package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.GlassMode
import com.example.data.local.UserSettings
import com.example.domain.engine.MathError
import com.example.ui.components.GlassButton3D
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassKeyVariant
import com.example.ui.components.GlassPanel
import com.example.ui.components.LuminousGlassText
import com.example.ui.theme.LocalGlassColors
import com.example.ui.viewmodel.CalculatorUiState

@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    settings: UserSettings,
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Char) -> Unit,
    onPercent: () -> Unit,
    onOpenParen: () -> Unit,
    onCloseParen: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onAllClear: () -> Unit,
    onEquals: () -> Unit,
    onCopyResult: () -> Unit,
    onToggleGlassMode: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    onKeyFeedback: (Boolean) -> Unit
) {
    val colors = LocalGlassColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            val isCompactHeight = maxHeight < 640.dp
            val keySpacing = if (isCompactHeight) 8.dp else 12.dp
            val utilityHeight = if (isCompactHeight) 40.dp else 44.dp
            val displayWeight = if (isCompactHeight) 0.27f else 0.30f

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp)
            ) {
                // Top Glass Branding & Quick Navigation Bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Glowing miniature 3D app emblem
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .drawWithContent {
                                drawContent()
                                val cr = 10.dp.toPx()
                                drawRoundRect(
                                    brush = Brush.linearGradient(
                                        listOf(colors.neonPrimary, colors.neonTertiary)
                                    ),
                                    topLeft = Offset(0.75.dp.toPx(), 0.75.dp.toPx()),
                                    size = Size(size.width - 1.5.dp.toPx(), size.height - 1.5.dp.toPx()),
                                    cornerRadius = CornerRadius(cr, cr),
                                    style = Stroke(width = 1.4.dp.toPx())
                                )
                            }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_launcher_icon_1797299397600),
                            contentDescription = stringResource(R.string.cd_app_logo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    LuminousGlassText(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = if (isCompactHeight) 17.sp else 19.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassIconButton(
                            icon = Icons.Rounded.History,
                            contentDescription = stringResource(R.string.cd_history),
                            onClick = {
                                onKeyFeedback(false)
                                onOpenHistory()
                            },
                            testTagName = "nav_history_button",
                            accentColor = colors.neonPrimary,
                            size = 42.dp
                        )
                        GlassIconButton(
                            icon = Icons.Rounded.Palette,
                            contentDescription = stringResource(R.string.cd_theme_customization),
                            onClick = {
                                onKeyFeedback(false)
                                onOpenThemes()
                            },
                            testTagName = "nav_theme_button",
                            accentColor = colors.neonSecondary,
                            size = 42.dp
                        )
                        GlassIconButton(
                            icon = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            onClick = {
                                onKeyFeedback(false)
                                onOpenSettings()
                            },
                            testTagName = "nav_settings_button",
                            accentColor = colors.neonTertiary,
                            size = 42.dp
                        )
                    }
                }

                // 3D Transparent Glass Calculation Display
                CalculatorGlassDisplay(
                    uiState = uiState,
                    isDarkMode = settings.glassMode == GlassMode.DARK,
                    isCompact = isCompactHeight,
                    onCopyResult = {
                        onKeyFeedback(false)
                        onCopyResult()
                    },
                    onToggleGlassMode = {
                        onKeyFeedback(false)
                        onToggleGlassMode()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(displayWeight)
                )

                // Slim Glass Utility Bar for Brackets & Sign Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(utilityHeight),
                    horizontalArrangement = Arrangement.spacedBy(keySpacing)
                ) {
                    GlassButton3D(
                        label = "(",
                        variant = GlassKeyVariant.FUNCTION,
                        onClick = {
                            onKeyFeedback(false)
                            onOpenParen()
                        },
                        testTagName = "key_open_paren",
                        contentDesc = "Open parenthesis",
                        cornerRadius = 14.dp,
                        fontSizeSp = 18f,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    GlassButton3D(
                        label = ")",
                        variant = GlassKeyVariant.FUNCTION,
                        onClick = {
                            onKeyFeedback(false)
                            onCloseParen()
                        },
                        testTagName = "key_close_paren",
                        contentDesc = "Close parenthesis",
                        cornerRadius = 14.dp,
                        fontSizeSp = 18f,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    GlassButton3D(
                        label = "±",
                        variant = GlassKeyVariant.FUNCTION,
                        onClick = {
                            onKeyFeedback(false)
                            onToggleSign()
                        },
                        testTagName = "key_toggle_sign",
                        contentDesc = "Toggle positive or negative sign",
                        cornerRadius = 14.dp,
                        fontSizeSp = 19f,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    GlassButton3D(
                        label = stringResource(R.string.action_copy),
                        variant = GlassKeyVariant.FUNCTION,
                        onClick = {
                            onKeyFeedback(false)
                            onCopyResult()
                        },
                        testTagName = "key_copy_quick",
                        contentDesc = stringResource(R.string.cd_copy_result),
                        cornerRadius = 14.dp,
                        fontSizeSp = 14f,
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight()
                    )
                }

                // 5-Row 3D Glass Keypad Grid
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f - displayWeight),
                    verticalArrangement = Arrangement.spacedBy(keySpacing)
                ) {
                    val keyCorner = if (isCompactHeight) 18.dp else 22.dp
                    val numFont = if (isCompactHeight) 24f else 28f
                    val opFont = if (isCompactHeight) 26f else 30f

                    // Row 1: AC, Backspace, %, ÷
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(keySpacing)
                    ) {
                        GlassButton3D(
                            label = "AC",
                            variant = GlassKeyVariant.DANGER,
                            onClick = {
                                onKeyFeedback(true)
                                onAllClear()
                            },
                            testTagName = "key_ac",
                            contentDesc = "All clear",
                            cornerRadius = keyCorner,
                            fontSizeSp = if (isCompactHeight) 20f else 23f,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        GlassButton3D(
                            label = "DEL",
                            icon = Icons.AutoMirrored.Rounded.Backspace,
                            variant = GlassKeyVariant.FUNCTION,
                            onClick = {
                                onKeyFeedback(false)
                                onBackspace()
                            },
                            testTagName = "key_backspace",
                            contentDesc = stringResource(R.string.cd_backspace),
                            cornerRadius = keyCorner,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        GlassButton3D(
                            label = "%",
                            variant = GlassKeyVariant.FUNCTION,
                            onClick = {
                                onKeyFeedback(false)
                                onPercent()
                            },
                            testTagName = "key_percent",
                            contentDesc = "Percent",
                            cornerRadius = keyCorner,
                            fontSizeSp = numFont,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        GlassButton3D(
                            label = "÷",
                            variant = GlassKeyVariant.OPERATOR,
                            onClick = {
                                onKeyFeedback(false)
                                onOperator('÷')
                            },
                            testTagName = "key_divide",
                            contentDesc = "Divide",
                            cornerRadius = keyCorner,
                            fontSizeSp = opFont,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    // Row 2: 7, 8, 9, ×
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(keySpacing)
                    ) {
                        DigitKey('7', numFont, keyCorner, onKeyFeedback, onDigit, Modifier.weight(1f).fillMaxHeight())
                        DigitKey('8', numFont, keyCorner, onKeyFeedback, onDigit, Modifier.weight(1f).fillMaxHeight())
                        DigitKey('9', numFont, keyCorner, onKeyFeedback, onDigit, Modifier.weight(1f).fillMaxHeight())
                        GlassButton3D(
                            label = "×",
                            variant = GlassKeyVariant.OPERATOR,
                            onClick = {
                                onKeyFeedback(false)
                                onOperator('×')
                            },
                            testTagName = "key_multiply",
                            contentDesc = "Multiply",
                            cornerRadius = keyCorner,
                            fontSizeSp = opFont,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    // Row 3: 4, 5, 6, −
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(keySpacing)
                    ) {
                        DigitKey('4', numFont, keyCorner, onKeyFeedback, onDigit, Modifier.weight(1f).fillMaxHeight())
                        DigitKey('5', numFont, keyCorner, onKeyFeedback, onDigit, Modifier.weight(1f).fillMaxHeight())
                        DigitKey('6', numFont, keyCorner, onKeyFeedback, onDigit, Modifier.weight(1f).fillMaxHeight())
                        GlassButton3D(
                            label = "−",
                            variant = GlassKeyVariant.OPERATOR,
                            onClick = {
                                onKeyFeedback(false)
                                onOperator('−')
                            },
                            testTagName = "key_subtract",
                            contentDesc = "Subtract",
                            cornerRadius = keyCorner,
                            fontSizeSp = opFont,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    // Row 4: 1, 2, 3, +
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(keySpacing)
                    ) {
                        DigitKey('1', numFont, keyCorner, onKeyFeedback, onDigit, Modifier.weight(1f).fillMaxHeight())
                        DigitKey('2', numFont, keyCorner, onKeyFeedback, onDigit, Modifier.weight(1f).fillMaxHeight())
                        DigitKey('3', numFont, keyCorner, onKeyFeedback, onDigit, Modifier.weight(1f).fillMaxHeight())
                        GlassButton3D(
                            label = "+",
                            variant = GlassKeyVariant.OPERATOR,
                            onClick = {
                                onKeyFeedback(false)
                                onOperator('+')
                            },
                            testTagName = "key_add",
                            contentDesc = "Add",
                            cornerRadius = keyCorner,
                            fontSizeSp = opFont,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    // Row 5: 0, ., = (2-column glowing equals pill)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(keySpacing)
                    ) {
                        DigitKey('0', numFont, keyCorner, onKeyFeedback, onDigit, Modifier.weight(1f).fillMaxHeight())
                        GlassButton3D(
                            label = ".",
                            variant = GlassKeyVariant.NUMBER,
                            onClick = {
                                onKeyFeedback(false)
                                onDecimal()
                            },
                            testTagName = "key_decimal",
                            contentDesc = "Decimal point",
                            cornerRadius = keyCorner,
                            fontSizeSp = opFont,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        GlassButton3D(
                            label = "=",
                            variant = GlassKeyVariant.EQUALS,
                            onClick = {
                                onKeyFeedback(true)
                                onEquals()
                            },
                            testTagName = "key_equals",
                            contentDesc = "Equals",
                            cornerRadius = keyCorner,
                            fontSizeSp = opFont + 4f,
                            modifier = Modifier
                                .weight(2f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DigitKey(
    digit: Char,
    fontSizeSp: Float,
    cornerRadius: androidx.compose.ui.unit.Dp,
    onKeyFeedback: (Boolean) -> Unit,
    onDigit: (Char) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassButton3D(
        label = digit.toString(),
        variant = GlassKeyVariant.NUMBER,
        onClick = {
            onKeyFeedback(false)
            onDigit(digit)
        },
        testTagName = "key_$digit",
        contentDesc = digit.toString(),
        cornerRadius = cornerRadius,
        fontSizeSp = fontSizeSp,
        modifier = modifier
    )
}

@Composable
private fun CalculatorGlassDisplay(
    uiState: CalculatorUiState,
    isDarkMode: Boolean,
    isCompact: Boolean,
    onCopyResult: () -> Unit,
    onToggleGlassMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalGlassColors.current
    val exprScroll = rememberScrollState()
    val resultScroll = rememberScrollState()

    LaunchedEffect(uiState.displayExpression) {
        exprScroll.scrollTo(exprScroll.maxValue)
    }
    LaunchedEffect(uiState.primaryDisplay) {
        resultScroll.scrollTo(resultScroll.maxValue)
    }

    val errorText = when (uiState.error) {
        MathError.DIVISION_BY_ZERO -> stringResource(R.string.error_division_by_zero)
        MathError.INVALID_EXPRESSION -> stringResource(R.string.error_invalid_expression)
        MathError.OVERFLOW -> stringResource(R.string.error_overflow)
        null -> null
    }

    val mainText = errorText ?: uiState.primaryDisplay
    val dynamicFontSize = when {
        errorText != null -> if (isCompact) 22.sp else 26.sp
        mainText.length <= 8 -> if (isCompact) 44.sp else 54.sp
        mainText.length <= 12 -> if (isCompact) 36.sp else 44.sp
        mainText.length <= 16 -> if (isCompact) 28.sp else 34.sp
        else -> if (isCompact) 24.sp else 28.sp
    }

    GlassPanel(
        cornerRadius = 26.dp,
        borderWidth = 1.6.dp,
        showCausticWaves = true,
        isDisplaySurface = true,
        modifier = modifier.testTag("calculator_display_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = if (isCompact) 10.dp else 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top micro-toolbar inside the display (Quick Dark/Light mode toggle + Expression line)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleGlassMode)
                        .testTag("quick_theme_mode_toggle")
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = stringResource(R.string.cd_toggle_light_dark),
                        tint = colors.neonPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(exprScroll),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    val topExpressionText = when {
                        uiState.justEvaluated && uiState.displayExpression.isNotEmpty() -> uiState.displayExpression
                        !uiState.justEvaluated && uiState.previewResult != null -> uiState.displayExpression
                        else -> ""
                    }
                    Text(
                        text = topExpressionText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = if (isCompact) 17.sp else 20.sp,
                            fontWeight = FontWeight.Normal,
                            textAlign = TextAlign.End
                        ),
                        color = colors.textSecondary,
                        maxLines = 1,
                        modifier = Modifier.testTag("display_expression")
                    )
                }
            }

            // Main Luminous Glass Number / Result + Live Preview
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = mainText,
                    transitionSpec = {
                        (fadeIn(tween(150)) + slideInVertically(tween(150)) { it / 6 }) togetherWith
                            (fadeOut(tween(110)) + slideOutVertically(tween(110)) { -it / 6 })
                    },
                    label = "result_transition"
                ) { targetText ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(resultScroll)
                    ) {
                        LuminousGlassText(
                            text = targetText,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = dynamicFontSize,
                                lineHeight = dynamicFontSize * 1.1f,
                                textAlign = TextAlign.End
                            ),
                            color = if (errorText != null) colors.dangerSecondary else colors.textPrimary,
                            glowColor = if (errorText != null) colors.dangerPrimary else colors.neonPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Visible,
                            modifier = Modifier.testTag("display_result")
                        )
                    }
                }

                // Live calculated preview while entering an expression
                val preview = uiState.previewResult
                if (preview != null && errorText == null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onCopyResult)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_result),
                            tint = colors.neonPrimary.copy(alpha = 0.78f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "= $preview",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = if (isCompact) 16.sp else 19.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = colors.neonPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("display_live_preview")
                        )
                    }
                }
            }
        }
    }
}
