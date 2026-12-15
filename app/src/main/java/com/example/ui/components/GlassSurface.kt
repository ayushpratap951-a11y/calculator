package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.local.ButtonStyle
import com.example.ui.theme.GlassThemeColors
import com.example.ui.theme.LocalGlassColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class GlassKeyVariant {
    NUMBER,
    OPERATOR,
    FUNCTION,
    DANGER,
    EQUALS
}

private val AmbientOrbSpecs = listOf(
    Triple(0.12f, 0.28f, 18f),
    Triple(0.88f, 0.22f, 22f),
    Triple(0.08f, 0.74f, 26f),
    Triple(0.92f, 0.56f, 14f),
    Triple(0.74f, 0.10f, 12f),
    Triple(0.24f, 0.90f, 16f)
)

/**
 * Full-bleed futuristic 3D glass atmosphere with generated liquid glass backdrop,
 * adaptive neon ambient glow orbs, and subtle floating glass bokeh particles.
 */
@Composable
fun GlassAtmosphereBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalGlassColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "glass_ambient")
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift_phase"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "neon_pulse"
    )

    val bgDrawable = if (colors.isDark) {
        R.drawable.img_glass_bg_dark_1797299397912
    } else {
        R.drawable.img_glass_bg_light_1797299398779
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.bgTop, colors.bgMid, colors.bgBottom)
                )
            )
    ) {
        Image(
            painter = painterResource(id = bgDrawable),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = if (colors.isDark) 0.58f else 0.72f }
        )

        // Palette-tinted ambient neon illumination & subtle floating glass particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val glowAlpha = colors.glowIntensity * (if (colors.isDark) 0.24f else 0.16f) * pulse

            // Top-left primary neon bloom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.neonPrimary.copy(alpha = glowAlpha),
                        Color.Transparent
                    ),
                    center = Offset(
                        x = w * (0.18f + 0.05f * cos(driftPhase)),
                        y = h * (0.16f + 0.04f * sin(driftPhase))
                    ),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(
                    x = w * (0.18f + 0.05f * cos(driftPhase)),
                    y = h * (0.16f + 0.04f * sin(driftPhase))
                )
            )

            // Bottom-right magenta/violet bloom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.neonTertiary.copy(alpha = glowAlpha * 0.95f),
                        Color.Transparent
                    ),
                    center = Offset(
                        x = w * (0.85f + 0.05f * sin(driftPhase)),
                        y = h * (0.78f + 0.04f * cos(driftPhase))
                    ),
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = Offset(
                    x = w * (0.85f + 0.05f * sin(driftPhase)),
                    y = h * (0.78f + 0.04f * cos(driftPhase))
                )
            )

            // Subtle floating glass micro-orbs (6 lightweight particles)
            AmbientOrbSpecs.forEachIndexed { idx, (fx, fy, radiusDp) ->
                val phase = driftPhase + idx * 1.15f
                val cx = w * fx + cos(phase) * 14.dp.toPx()
                val cy = h * fy + sin(phase * 0.85f) * 18.dp.toPx()
                val r = radiusDp.dp.toPx()
                val orbTint = if (idx % 2 == 0) colors.particleColorA else colors.particleColorB

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (colors.isDark) 0.20f else 0.48f),
                            orbTint,
                            Color.Transparent
                        ),
                        center = Offset(cx - r * 0.3f, cy - r * 0.3f),
                        radius = r
                    ),
                    radius = r,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White.copy(alpha = if (colors.isDark) 0.16f else 0.35f),
                    radius = r * 0.92f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 0.8.dp.toPx())
                )
            }
        }

        // Gentle atmospheric scrim for guaranteed contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bgScrim)
        )

        content()
    }
}

/**
 * Multi-layer frosted 3D glass card/container with neon edge glow, specular top highlight,
 * and optional internal caustic glass wave refractions.
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 1.4.dp,
    borderBrush: Brush? = null,
    showCausticWaves: Boolean = false,
    isDisplaySurface: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalGlassColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveBorder = borderBrush ?: Brush.linearGradient(
        colors = listOf(
            colors.neonPrimary.copy(alpha = (0.85f * colors.glowIntensity).coerceIn(0.25f, 1f)),
            colors.specularHighlight.copy(alpha = if (colors.isDark) 0.42f else 0.85f),
            colors.neonSecondary.copy(alpha = (0.75f * colors.glowIntensity).coerceIn(0.22f, 1f)),
            colors.neonTertiary.copy(alpha = (0.82f * colors.glowIntensity).coerceIn(0.25f, 1f))
        )
    )

    val fillTop = if (isDisplaySurface) colors.displayFillTop else colors.cardFillTop
    val fillBottom = if (isDisplaySurface) colors.displayFillBottom else colors.cardFillBottom

    Box(
        modifier = modifier
            .drawBehind {
                // Soft outer ambient + neon glow
                val cr = cornerRadius.toPx()
                drawRoundRect(
                    color = colors.ambientShadow,
                    topLeft = Offset(0f, 5.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(cr, cr)
                )
                if (colors.glowIntensity > 0.3f) {
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                colors.neonPrimary.copy(alpha = 0.22f * colors.glowIntensity),
                                colors.neonTertiary.copy(alpha = 0.22f * colors.glowIntensity)
                            )
                        ),
                        topLeft = Offset(-2.dp.toPx(), -1.dp.toPx()),
                        size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                        cornerRadius = CornerRadius(cr + 2.dp.toPx(), cr + 2.dp.toPx()),
                        style = Stroke(width = 4.dp.toPx())
                    )
                }
            }
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(fillTop, fillBottom),
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
            .drawWithContent {
                val cr = cornerRadius.toPx()
                // Internal glass refraction curves (for the hero display panel)
                if (showCausticWaves) {
                    drawDisplayCaustics(colors)
                }

                // Specular glass top-left reflection sweep
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            colors.specularHighlight.copy(alpha = if (colors.isDark) 0.20f else 0.45f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.46f
                    ),
                    cornerRadius = CornerRadius(cr, cr)
                )

                drawContent()

                // Inner bottom depth shadow bevel
                drawRoundRect(
                    color = colors.bottomBevel,
                    topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                    size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(width = 1.dp.toPx())
                )

                // Outer neon prism border
                drawRoundRect(
                    brush = effectiveBorder,
                    topLeft = Offset(borderWidth.toPx() / 2f, borderWidth.toPx() / 2f),
                    size = Size(size.width - borderWidth.toPx(), size.height - borderWidth.toPx()),
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(width = borderWidth.toPx())
                )
            },
        content = content
    )
}

private fun DrawScope.drawDisplayCaustics(colors: GlassThemeColors) {
    val w = size.width
    val h = size.height
    val waveAlpha = if (colors.isDark) 0.28f * colors.glowIntensity else 0.18f * colors.glowIntensity

    // Sweeping refractive ribbon 1 (cyan glow)
    val path1 = Path().apply {
        moveTo(0f, h * 0.18f)
        cubicTo(w * 0.28f, h * 0.02f, w * 0.44f, h * 0.94f, w * 0.92f, h * 0.88f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(
        path = path1,
        brush = Brush.linearGradient(
            colors = listOf(
                colors.neonPrimary.copy(alpha = waveAlpha),
                colors.neonSecondary.copy(alpha = waveAlpha * 0.45f),
                Color.Transparent
            ),
            start = Offset(0f, h),
            end = Offset(w * 0.78f, 0f)
        )
    )

    // Delicate specular glass filament line
    val filament = Path().apply {
        moveTo(0f, h * 0.24f)
        cubicTo(w * 0.22f, h * 0.14f, w * 0.36f, h * 0.86f, w, h * 0.76f)
    }
    drawPath(
        path = filament,
        brush = Brush.horizontalGradient(
            colors = listOf(
                colors.specularHighlight.copy(alpha = 0.45f),
                colors.neonPrimary.copy(alpha = 0.55f),
                colors.neonTertiary.copy(alpha = 0.48f)
            )
        ),
        style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
    )

    val filament2 = Path().apply {
        moveTo(0f, h * 0.78f)
        cubicTo(w * 0.34f, h * 0.50f, w * 0.62f, h * 0.96f, w, h * 0.48f)
    }
    drawPath(
        path = filament2,
        brush = Brush.horizontalGradient(
            colors = listOf(
                colors.neonPrimary.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.22f),
                colors.neonTertiary.copy(alpha = 0.42f)
            )
        ),
        style = Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round)
    )
}

/**
 * Flagship 3D Glass Calculator Button with realistic glass dome, specular highlight,
 * neon illuminated rim border, tactile spring press animation, and luminous glass text.
 */
@Composable
fun GlassButton3D(
    label: String,
    variant: GlassKeyVariant,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String,
    icon: ImageVector? = null,
    contentDesc: String = label,
    cornerRadius: Dp = 22.dp,
    fontSizeSp: Float = 26f
) {
    val colors = LocalGlassColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "key_scale"
    )
    val pressHighlight by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(durationMillis = 120),
        label = "key_press_glow"
    )

    val (edgeStart, edgeEnd) = when (variant) {
        GlassKeyVariant.DANGER -> colors.dangerPrimary to colors.dangerSecondary
        GlassKeyVariant.OPERATOR -> colors.neonSecondary to colors.neonTertiary
        GlassKeyVariant.FUNCTION -> colors.neonPrimary to colors.neonSecondary
        GlassKeyVariant.EQUALS -> colors.neonPrimary to colors.neonTertiary
        GlassKeyVariant.NUMBER -> colors.neonPrimary.copy(alpha = 0.85f) to colors.neonSecondary.copy(alpha = 0.85f)
    }

    val (fillTop, fillBottom) = when (colors.buttonStyle) {
        ButtonStyle.ULTRA_3D_GLASS -> when (variant) {
            GlassKeyVariant.NUMBER -> colors.glassFillTop to colors.glassFillBottom
            GlassKeyVariant.OPERATOR -> colors.operatorFillTop to colors.operatorFillBottom
            GlassKeyVariant.FUNCTION -> colors.functionFillTop to colors.functionFillBottom
            GlassKeyVariant.DANGER -> colors.dangerFillTop to colors.dangerFillBottom
            GlassKeyVariant.EQUALS -> colors.equalsFillStart to colors.equalsFillEnd
        }
        ButtonStyle.FROSTED_CRYSTAL -> when (variant) {
            GlassKeyVariant.EQUALS -> colors.equalsFillStart.copy(alpha = 0.85f) to colors.equalsFillEnd.copy(alpha = 0.85f)
            GlassKeyVariant.DANGER -> colors.dangerFillTop.copy(alpha = 0.52f) to colors.dangerFillBottom.copy(alpha = 0.42f)
            else -> {
                val frostedTop = if (colors.isDark) Color(0x46FFFFFF) else Color(0xE0FFFFFF)
                val frostedBot = if (colors.isDark) Color(0x28A7B8E8) else Color(0xA6D5E4FF)
                frostedTop to frostedBot
            }
        }
        ButtonStyle.NEON_EDGE -> when (variant) {
            GlassKeyVariant.EQUALS -> colors.equalsFillStart.copy(alpha = 0.48f) to colors.equalsFillEnd.copy(alpha = 0.56f)
            else -> {
                val subtleTop = if (colors.isDark) Color(0x16FFFFFF) else Color(0x78FFFFFF)
                val subtleBot = if (colors.isDark) Color(0x10081028) else Color(0x40E2ECFF)
                subtleTop to subtleBot
            }
        }
    }

    val contentColor = when (variant) {
        GlassKeyVariant.EQUALS -> colors.textOnAccent
        GlassKeyVariant.DANGER -> if (colors.isDark) Color(0xFFFFB4CE) else colors.dangerPrimary
        else -> colors.textPrimary
    }

    val shape = RoundedCornerShape(cornerRadius)
    val glowStrength = colors.glowIntensity

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTagName)
            .semantics {
                contentDescription = contentDesc
                role = Role.Button
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                val cr = cornerRadius.toPx()
                // Soft 3D elevation shadow beneath key
                drawRoundRect(
                    color = colors.ambientShadow,
                    topLeft = Offset(0f, 4.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(cr, cr)
                )
                // Ambient neon halo bloom
                val haloAlpha = (if (variant == GlassKeyVariant.EQUALS || variant == GlassKeyVariant.DANGER) 0.34f else 0.18f) *
                    glowStrength + pressHighlight * 0.22f
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            edgeStart.copy(alpha = haloAlpha.coerceIn(0f, 0.7f)),
                            edgeEnd.copy(alpha = haloAlpha.coerceIn(0f, 0.7f))
                        )
                    ),
                    topLeft = Offset(-1.5.dp.toPx(), -1.5.dp.toPx()),
                    size = Size(size.width + 3.dp.toPx(), size.height + 3.dp.toPx()),
                    cornerRadius = CornerRadius(cr + 2.dp.toPx(), cr + 2.dp.toPx()),
                    style = Stroke(width = 3.5.dp.toPx())
                )
            }
            .clip(shape)
            .background(
                if (variant == GlassKeyVariant.EQUALS) {
                    Brush.linearGradient(
                        colors = listOf(colors.equalsFillStart, colors.equalsFillMid, colors.equalsFillEnd)
                    )
                } else {
                    Brush.verticalGradient(colors = listOf(fillTop, fillBottom))
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(
                    bounded = true,
                    color = edgeStart.copy(alpha = 0.65f)
                ),
                onClick = onClick
            )
            .drawWithContent {
                val cr = cornerRadius.toPx()
                // Upper curved 3D glass specular dome highlight
                val specAlpha = when (colors.buttonStyle) {
                    ButtonStyle.ULTRA_3D_GLASS -> if (colors.isDark) 0.30f else 0.65f
                    ButtonStyle.FROSTED_CRYSTAL -> if (colors.isDark) 0.20f else 0.55f
                    ButtonStyle.NEON_EDGE -> if (colors.isDark) 0.14f else 0.38f
                }
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = specAlpha),
                            Color.White.copy(alpha = specAlpha * 0.22f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.52f
                    ),
                    topLeft = Offset(2.dp.toPx(), 1.5.dp.toPx()),
                    size = Size(size.width - 4.dp.toPx(), size.height * 0.52f),
                    cornerRadius = CornerRadius(cr * 0.85f, cr * 0.85f)
                )

                // Interactive press illumination flash
                if (pressHighlight > 0.01f) {
                    drawRoundRect(
                        color = edgeStart.copy(alpha = 0.24f * pressHighlight),
                        cornerRadius = CornerRadius(cr, cr)
                    )
                }

                drawContent()

                // Bottom inner glass refraction lip
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            edgeEnd.copy(alpha = 0.22f * glowStrength)
                        ),
                        startY = size.height * 0.65f,
                        endY = size.height
                    ),
                    cornerRadius = CornerRadius(cr, cr)
                )

                // Illuminated neon 3D glass rim border
                val borderThickness = when (colors.buttonStyle) {
                    ButtonStyle.NEON_EDGE -> 1.8.dp.toPx()
                    else -> 1.35.dp.toPx()
                }
                val borderAlpha = when (colors.buttonStyle) {
                    ButtonStyle.NEON_EDGE -> 0.96f
                    ButtonStyle.FROSTED_CRYSTAL -> 0.65f
                    ButtonStyle.ULTRA_3D_GLASS -> 0.88f
                } * glowStrength.coerceAtLeast(0.45f)

                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            colors.specularHighlight.copy(alpha = if (colors.isDark) 0.62f else 0.95f),
                            edgeStart.copy(alpha = borderAlpha.coerceIn(0.25f, 1f)),
                            edgeEnd.copy(alpha = borderAlpha.coerceIn(0.25f, 1f))
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    ),
                    topLeft = Offset(borderThickness / 2f, borderThickness / 2f),
                    size = Size(size.width - borderThickness, size.height - borderThickness),
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(width = borderThickness)
                )
            }
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(26.dp)
            )
        } else {
            LuminousGlassText(
                text = label,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = fontSizeSp.sp,
                    fontWeight = if (variant == GlassKeyVariant.EQUALS || variant == GlassKeyVariant.DANGER) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    }
                ),
                color = contentColor,
                glowColor = if (variant == GlassKeyVariant.DANGER) colors.dangerPrimary else edgeStart
            )
        }
    }
}

/**
 * Luminous translucent glass typography with subtle neon glow shadow.
 */
@Composable
fun LuminousGlassText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium,
    color: Color = LocalGlassColors.current.textPrimary,
    glowColor: Color = LocalGlassColors.current.textGlow,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis
) {
    val colors = LocalGlassColors.current
    Text(
        text = text,
        modifier = modifier,
        maxLines = maxLines,
        overflow = overflow,
        style = style.copy(
            color = color,
            shadow = Shadow(
                color = glowColor.copy(alpha = if (colors.isDark) 0.65f * colors.glowIntensity else 0.22f),
                offset = Offset(0f, 1.5f),
                blurRadius = if (colors.isDark) 14f * colors.glowIntensity else 6f
            )
        )
    )
}

/**
 * Circular / squircle 3D glass icon button (48.dp touch target guaranteed).
 */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String,
    accentColor: Color = LocalGlassColors.current.neonPrimary,
    size: Dp = 44.dp
) {
    val colors = LocalGlassColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "icon_btn_scale"
    )
    val shape = RoundedCornerShape(14.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(size)
            .testTag(testTagName)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.glassFillTop, colors.glassFillBottom)
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = accentColor.copy(alpha = 0.55f)),
                onClick = onClick
            )
            .drawWithContent {
                drawContent()
                val cr = 14.dp.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            colors.specularHighlight.copy(alpha = 0.65f),
                            accentColor.copy(alpha = 0.72f * colors.glowIntensity)
                        )
                    ),
                    topLeft = Offset(0.75.dp.toPx(), 0.75.dp.toPx()),
                    size = Size(this.size.width - 1.5.dp.toPx(), this.size.height - 1.5.dp.toPx()),
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.textPrimary,
            modifier = Modifier.size(22.dp)
        )
    }
}

/**
 * Slim glass action pill (used for brackets, sign toggle, copy, and CTA buttons).
 */
@Composable
fun GlassPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String,
    leadingIcon: ImageVector? = null,
    isAccent: Boolean = false,
    accentColor: Color = LocalGlassColors.current.neonPrimary
) {
    val colors = LocalGlassColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "pill_scale"
    )
    val shape = RoundedCornerShape(16.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTagName)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(
                if (isAccent) {
                    Brush.horizontalGradient(
                        colors = listOf(colors.equalsFillStart, colors.equalsFillMid, colors.equalsFillEnd)
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(colors.glassFillTop, colors.glassFillBottom)
                    )
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = accentColor.copy(alpha = 0.55f)),
                onClick = onClick
            )
            .drawWithContent {
                val cr = 16.dp.toPx()
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (colors.isDark) 0.20f else 0.50f),
                            Color.Transparent
                        ),
                        endY = size.height * 0.5f
                    ),
                    cornerRadius = CornerRadius(cr, cr)
                )
                drawContent()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            colors.specularHighlight.copy(alpha = 0.55f),
                            accentColor.copy(alpha = 0.78f * colors.glowIntensity),
                            colors.neonTertiary.copy(alpha = 0.65f * colors.glowIntensity)
                        )
                    ),
                    topLeft = Offset(0.75.dp.toPx(), 0.75.dp.toPx()),
                    size = Size(size.width - 1.5.dp.toPx(), size.height - 1.5.dp.toPx()),
                    cornerRadius = CornerRadius(cr, cr),
                    style = Stroke(width = 1.25.dp.toPx())
                )
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (isAccent) colors.textOnAccent else colors.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (isAccent) colors.textOnAccent else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Custom 3D Glass Toggle Switch with glowing neon track and refractive glass thumb.
 */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String,
    contentDesc: String
) {
    val colors = LocalGlassColors.current
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 2.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "switch_thumb"
    )
    val trackStart by animateColorAsState(
        targetValue = if (checked) colors.neonPrimary else colors.glassFillBottom,
        animationSpec = tween(220),
        label = "switch_track_start"
    )
    val trackEnd by animateColorAsState(
        targetValue = if (checked) colors.neonSecondary else colors.glassFillTop,
        animationSpec = tween(220),
        label = "switch_track_end"
    )

    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTagName)
            .semantics {
                contentDescription = contentDesc
                role = Role.Switch
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onCheckedChange(!checked) }
    ) {
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .width(54.dp)
                .height(30.dp)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(trackStart, trackEnd)))
                .drawWithContent {
                    drawContent()
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                colors.specularHighlight.copy(alpha = 0.7f),
                                (if (checked) colors.neonPrimary else colors.neonSecondary).copy(alpha = 0.7f)
                            )
                        ),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White,
                                Color(0xFFE2EEFF)
                            )
                        )
                    )
            )
        }
    }
}

/**
 * Shared 3D Glass Top Bar for secondary screens (History, Settings, Theme Studio, About).
 */
@Composable
fun GlassTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailingActions: @Composable RowScope.() -> Unit = {}
) {
    val colors = LocalGlassColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        GlassIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
            onClick = onBack,
            testTagName = "top_bar_back_button"
        )
        Spacer(modifier = Modifier.width(12.dp))
        LuminousGlassText(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = trailingActions
        )
    }
}

/**
 * Translucent 3D glass modal dialog box.
 */
@Composable
fun GlassDialog(
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismissRequest) {
        GlassPanel(
            cornerRadius = 28.dp,
            borderWidth = 1.5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                content()
            }
        }
    }
}
