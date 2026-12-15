package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val SplashBgTop = Color(0xFF040717)
private val SplashBgMid = Color(0xFF091233)
private val SplashBgBottom = Color(0xFF050A21)
private val SplashCyan = Color(0xFF22E1FF)
private val SplashElectricBlue = Color(0xFF3B82F6)
private val SplashPurple = Color(0xFF9333EA)
private val SplashPink = Color(0xFFE040FB)

private val SplashParticleSpecs = listOf(
    Triple(0.14f, 0.18f, 16f),
    Triple(0.86f, 0.20f, 22f),
    Triple(0.18f, 0.62f, 12f),
    Triple(0.84f, 0.54f, 18f),
    Triple(0.28f, 0.84f, 24f),
    Triple(0.74f, 0.82f, 14f),
    Triple(0.50f, 0.12f, 10f),
    Triple(0.09f, 0.42f, 15f)
)

/**
 * Full-screen cinematic dark navy 3D glass splash screen played on every app launch.
 * Sequence:
 * 1. Floating 3D glass calculator icon & ST JOSEPH SCHOOL appear with neon illumination.
 * 2. Calculator title, "Made by Students of Class 10th", and "CALCULATE • LEARN • GROW" fade in smoothly.
 * 3. Animated neon loading indicator completes during a brief cinematic hold.
 * 4. Entire branding group slides smoothly upward while the splash fades out to reveal the Calculator.
 */
@Composable
fun SplashIntroOverlay(
    onExitStarted: () -> Unit,
    onFinished: () -> Unit
) {
    val density = LocalDensity.current
    val slideUpDistancePx = with(density) { 120.dp.toPx() }
    val subtleRevealOffsetPx = with(density) { 18.dp.toPx() }

    val iconAlpha = remember { Animatable(0f) }
    val iconScale = remember { Animatable(0.82f) }
    val schoolAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }
    val loadingProgress = remember { Animatable(0f) }
    val groupSlideY = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_ambient")
    val floatPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_float_phase"
    )
    val shimmerSweep by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_shimmer"
    )

    LaunchedEffect(Unit) {
        // 1. Show school branding and floating 3D glass calculator icon
        launch {
            iconAlpha.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
        }
        launch {
            iconScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            delay(120)
            schoolAlpha.animateTo(1f, tween(durationMillis = 460, easing = FastOutSlowInEasing))
        }

        // 2. Smoothly fade in Calculator title, Class 10th credit, and tagline + neon loader
        launch {
            delay(260)
            titleAlpha.animateTo(1f, tween(durationMillis = 440, easing = FastOutSlowInEasing))
        }
        launch {
            delay(420)
            subtitleAlpha.animateTo(1f, tween(durationMillis = 440, easing = FastOutSlowInEasing))
        }
        launch {
            delay(560)
            taglineAlpha.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
        }
        launch {
            delay(220)
            loadingProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1480, easing = FastOutSlowInEasing)
            )
        }

        // 3. Hold briefly after text & neon indicator finish
        delay(1780)

        // 4 & 5. Slide the entire branding group upward smoothly & fade out splash screen
        onExitStarted()
        val slideJob = launch {
            groupSlideY.animateTo(
                targetValue = -slideUpDistancePx,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
        val fadeJob = launch {
            delay(60)
            overlayAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
        slideJob.join()
        fadeJob.join()

        // 6. Reveal main Calculator completely
        onFinished()
    }

    val iconFloatDp = (sin(floatPhase) * 7f).dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .testTag("splash_intro_overlay")
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(
                Brush.verticalGradient(
                    colors = listOf(SplashBgTop, SplashBgMid, SplashBgBottom)
                )
            )
    ) {
        // Dark navy 3D liquid glass backdrop
        Image(
            painter = painterResource(id = R.drawable.img_glass_bg_dark_1797299397912),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 0.62f }
        )

        // Neon cyan, electric blue & purple lighting + glass reflections + floating particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top-left cyan aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SplashCyan.copy(alpha = 0.26f), Color.Transparent),
                    center = Offset(w * 0.20f, h * 0.22f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.20f, h * 0.22f)
            )

            // Center electric blue glow behind icon
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SplashElectricBlue.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(w * 0.50f, h * 0.44f),
                    radius = w * 0.64f
                ),
                radius = w * 0.64f,
                center = Offset(w * 0.50f, h * 0.44f)
            )

            // Bottom-right neon purple/magenta aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SplashPurple.copy(alpha = 0.30f), Color.Transparent),
                    center = Offset(w * 0.84f, h * 0.76f),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.84f, h * 0.76f)
            )

            // Diagonal premium glass sheen sweep
            val sheenX = w * shimmerSweep
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.055f),
                        SplashCyan.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    start = Offset(sheenX - w * 0.3f, 0f),
                    end = Offset(sheenX + w * 0.3f, h)
                )
            )

            // Floating translucent glass bokeh particles
            SplashParticleSpecs.forEachIndexed { idx, (fx, fy, rDp) ->
                val phase = floatPhase + idx * 0.9f
                val cx = w * fx + cos(phase) * 12.dp.toPx()
                val cy = h * fy + sin(phase * 1.1f) * 16.dp.toPx()
                val r = rDp.dp.toPx()
                val tint = when (idx % 3) {
                    0 -> SplashCyan.copy(alpha = 0.34f)
                    1 -> SplashElectricBlue.copy(alpha = 0.30f)
                    else -> SplashPink.copy(alpha = 0.30f)
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.32f), tint, Color.Transparent),
                        center = Offset(cx - r * 0.28f, cy - r * 0.28f),
                        radius = r
                    ),
                    radius = r,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = r * 0.9f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 0.8.dp.toPx())
                )
            }
        }

        // Deep glass scrim for high contrast glowing typography
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x55040818))
        )

        // Entire branding group that slides upward smoothly on exit
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .widthIn(max = 460.dp)
                .padding(horizontal = 28.dp)
                .graphicsLayer {
                    translationY = groupSlideY.value
                }
        ) {
            // 1. Exact School Name: ST JOSEPH SCHOOL
            Text(
                text = stringResource(R.string.splash_school_name),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.2.sp,
                    color = Color(0xFFEAF6FF),
                    shadow = Shadow(
                        color = SplashCyan.copy(alpha = 0.85f),
                        offset = Offset(0f, 0f),
                        blurRadius = 20f
                    )
                ),
                modifier = Modifier
                    .testTag("splash_school_name")
                    .graphicsLayer {
                        alpha = schoolAlpha.value
                        translationY = (1f - schoolAlpha.value) * subtleRevealOffsetPx
                    }
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 2. Floating 3D Glass Calculator Icon with Neon Halo & Glass Reflection
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(134.dp)
                    .graphicsLayer {
                        alpha = iconAlpha.value
                        scaleX = iconScale.value
                        scaleY = iconScale.value
                        translationY = with(density) { iconFloatDp.toPx() }
                    }
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SplashCyan.copy(alpha = 0.55f),
                                    SplashElectricBlue.copy(alpha = 0.34f),
                                    SplashPurple.copy(alpha = 0.24f),
                                    Color.Transparent
                                )
                            ),
                            radius = size.width * 0.92f
                        )
                    }
                    .clip(RoundedCornerShape(32.dp))
                    .drawWithContent {
                        drawContent()
                        val cr = 32.dp.toPx()
                        // Top curved specular glass reflection on icon
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.30f),
                                    Color.Transparent
                                ),
                                endY = size.height * 0.45f
                            ),
                            cornerRadius = CornerRadius(cr, cr)
                        )
                        // Luminous neon cyan-blue-purple glass bezel
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(SplashCyan, SplashElectricBlue, SplashPurple, SplashPink)
                            ),
                            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                            size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                            cornerRadius = CornerRadius(cr, cr),
                            style = Stroke(width = 2.2.dp.toPx())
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

            Spacer(modifier = Modifier.height(26.dp))

            // 3. App Title: Calculator
            Text(
                text = stringResource(R.string.splash_app_title),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = Color.White,
                    shadow = Shadow(
                        color = SplashElectricBlue.copy(alpha = 0.85f),
                        offset = Offset(0f, 2f),
                        blurRadius = 22f
                    )
                ),
                modifier = Modifier
                    .testTag("splash_app_title")
                    .graphicsLayer {
                        alpha = titleAlpha.value
                        translationY = (1f - titleAlpha.value) * subtleRevealOffsetPx
                    }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Frosted Glass Credit Pill: Made by Students of Class 10th
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .testTag("splash_made_by")
                    .graphicsLayer {
                        alpha = subtitleAlpha.value
                        translationY = (1f - subtitleAlpha.value) * subtleRevealOffsetPx
                    }
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0x3022E1FF),
                                Color(0x283B82F6),
                                Color(0x309333EA)
                            )
                        )
                    )
                    .drawWithContent {
                        drawContent()
                        val cr = 18.dp.toPx()
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.55f),
                                    SplashCyan.copy(alpha = 0.72f),
                                    SplashPurple.copy(alpha = 0.72f)
                                )
                            ),
                            topLeft = Offset(0.75.dp.toPx(), 0.75.dp.toPx()),
                            size = Size(size.width - 1.5.dp.toPx(), size.height - 1.5.dp.toPx()),
                            cornerRadius = CornerRadius(cr, cr),
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = stringResource(R.string.splash_made_by),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFF3F8FF)
                    )
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 5. Tagline: CALCULATE • LEARN • GROW
            Text(
                text = stringResource(R.string.splash_tagline),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.6.sp,
                    color = SplashCyan,
                    shadow = Shadow(
                        color = SplashCyan.copy(alpha = 0.75f),
                        offset = Offset(0f, 0f),
                        blurRadius = 14f
                    )
                ),
                modifier = Modifier
                    .testTag("splash_tagline")
                    .graphicsLayer {
                        alpha = taglineAlpha.value
                        translationY = (1f - taglineAlpha.value) * (subtleRevealOffsetPx * 0.7f)
                    }
            )

            Spacer(modifier = Modifier.height(34.dp))

            // 6. Animated Neon Glass Loading Indicator
            Box(
                modifier = Modifier
                    .width(210.dp)
                    .height(8.dp)
                    .testTag("splash_loading_indicator")
                    .graphicsLayer { alpha = titleAlpha.value }
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x28FFFFFF))
                    .drawWithContent {
                        drawContent()
                        val cr = size.height / 2f
                        val fillWidth = (size.width * loadingProgress.value).coerceAtLeast(size.height)

                        // Glowing neon beam fill
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(SplashCyan, SplashElectricBlue, SplashPurple, SplashPink),
                                startX = 0f,
                                endX = size.width
                            ),
                            size = Size(fillWidth, size.height),
                            cornerRadius = CornerRadius(cr, cr)
                        )

                        // Bright leading shimmer tip
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White, SplashCyan.copy(alpha = 0.4f), Color.Transparent),
                                center = Offset(fillWidth - cr, size.height / 2f),
                                radius = size.height * 1.4f
                            ),
                            radius = size.height * 1.4f,
                            center = Offset(fillWidth - cr, size.height / 2f)
                        )

                        // Frosted glass track rim
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.32f),
                            cornerRadius = CornerRadius(cr, cr),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
            )
        }
    }
}
