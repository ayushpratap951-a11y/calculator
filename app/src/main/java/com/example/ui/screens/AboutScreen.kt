package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPillButton
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LuminousGlassText
import com.example.ui.theme.LocalGlassColors

@Composable
fun AboutScreen(
    userRating: Int,
    onBack: () -> Unit,
    onShareApp: () -> Unit,
    onSubmitRating: (Int) -> Unit
) {
    val colors = LocalGlassColors.current
    var showRateDialog by remember { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "about_emblem_pulse")
    val emblemScale by pulseTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emblem_scale"
    )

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
                title = stringResource(R.string.screen_about),
                onBack = onBack
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Glowing 3D Glass App Icon Emblem
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(124.dp)
                        .graphicsLayer {
                            scaleX = emblemScale
                            scaleY = emblemScale
                        }
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        colors.neonPrimary.copy(alpha = 0.45f * colors.glowIntensity),
                                        colors.neonTertiary.copy(alpha = 0.25f * colors.glowIntensity),
                                        Color.Transparent
                                    )
                                ),
                                radius = size.width * 0.85f
                            )
                        }
                        .clip(RoundedCornerShape(30.dp))
                        .drawWithContent {
                            drawContent()
                            val cr = 30.dp.toPx()
                            drawRoundRect(
                                brush = Brush.linearGradient(
                                    listOf(colors.neonPrimary, colors.neonSecondary, colors.neonTertiary)
                                ),
                                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                                size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                                cornerRadius = CornerRadius(cr, cr),
                                style = Stroke(width = 2.dp.toPx())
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

                Spacer(modifier = Modifier.height(22.dp))

                LuminousGlassText(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.neonPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.about_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Feature Highlights in 3D Glass Cards
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AboutFeatureRow(
                        icon = Icons.Rounded.Calculate,
                        label = stringResource(R.string.about_feature_engine),
                        accentColor = colors.neonPrimary
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.AutoAwesome,
                        label = stringResource(R.string.about_feature_glass),
                        accentColor = colors.neonSecondary
                    )
                    AboutFeatureRow(
                        icon = Icons.Rounded.History,
                        label = stringResource(R.string.about_feature_offline),
                        accentColor = colors.neonTertiary
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Row: Rate & Share
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    GlassPillButton(
                        text = stringResource(R.string.action_rate_us),
                        leadingIcon = Icons.Rounded.Star,
                        isAccent = true,
                        onClick = { showRateDialog = true },
                        testTagName = "about_rate_button",
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    )
                    GlassPillButton(
                        text = stringResource(R.string.action_share_app),
                        leadingIcon = Icons.Rounded.Share,
                        onClick = onShareApp,
                        testTagName = "about_share_button",
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Crafted With Love Glass Pill Badge (matching reference artwork)
                GlassPanel(
                    cornerRadius = 22.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = colors.dangerSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.about_made_with),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showRateDialog) {
        RateAppGlassDialog(
            initialStars = userRating.takeIf { it > 0 } ?: 5,
            onDismiss = { showRateDialog = false },
            onSubmit = { stars ->
                onSubmitRating(stars)
                showRateDialog = false
            }
        )
    }
}

@Composable
private fun AboutFeatureRow(
    icon: ImageVector,
    label: String,
    accentColor: Color
) {
    val colors = LocalGlassColors.current
    GlassPanel(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary
            )
        }
    }
}
