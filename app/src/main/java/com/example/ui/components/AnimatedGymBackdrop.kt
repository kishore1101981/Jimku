package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronSurface
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.SteelCyan
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class ChalkParticle(
    val xFraction: Float,
    val startY: Float,
    val speed: Float,
    val radiusDp: Float,
    val alpha: Float,
    val drift: Float,
    val isCyan: Boolean
)

/**
 * Looping animated cinematic gym video-style backdrop:
 * Ken Burns pan/zoom over the gym hero art, sweeping volumetric light beams,
 * and rising glowing neon/chalk atmospheric particles.
 */
@Composable
fun AnimatedGymBackdrop(
    modifier: Modifier = Modifier,
    overlayStrength: Float = 0.78f
) {
    val infinite = rememberInfiniteTransition(label = "gym_video_bg")

    val zoom by infinite.animateFloat(
        initialValue = 1.04f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_zoom"
    )
    val panX by infinite.animateFloat(
        initialValue = -28f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_pan"
    )
    val sweep by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6_500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beam_sweep"
    )
    val driftProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particles_drift"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambient_pulse"
    )

    val particles = remember {
        List(28) { idx ->
            val seed = (idx * 37 + 13) % 100
            ChalkParticle(
                xFraction = ((idx * 19 + 7) % 97) / 100f + 0.015f,
                startY = ((idx * 29 + 11) % 100) / 100f,
                speed = 0.65f + (seed % 5) * 0.25f,
                radiusDp = 1.4f + (idx % 4) * 0.85f,
                alpha = 0.16f + (idx % 5) * 0.08f,
                drift = ((idx % 7) - 3) * 14f,
                isCyan = idx % 5 == 0
            )
        }
    }

    val heroPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ironcore_hero_1798691487388)
    } else null

    Box(modifier = modifier.background(IronObsidian)) {
        AsyncImage(
            model = R.drawable.img_ironcore_hero_1798691487388,
            contentDescription = null,
            placeholder = heroPreview,
            error = heroPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                    translationX = panX
                    alpha = 0.52f
                }
        )

        // Volumetric neon sweep beams + floating dust/ember particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val beamX = size.width * sweep
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        NeonVolt.copy(alpha = 0.14f * pulse),
                        Color.Transparent
                    ),
                    start = Offset(beamX - 180f, 0f),
                    end = Offset(beamX + 180f, size.height)
                ),
                start = Offset(beamX - 90f, -40f),
                end = Offset(beamX + 210f, size.height + 40f),
                strokeWidth = 220f
            )

            // Secondary subtle cyan cross-beam
            val crossX = size.width * (1f - sweep)
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        SteelCyan.copy(alpha = 0.07f),
                        Color.Transparent
                    ),
                    start = Offset(crossX + 140f, 0f),
                    end = Offset(crossX - 140f, size.height)
                ),
                start = Offset(crossX + 60f, -40f),
                end = Offset(crossX - 180f, size.height + 40f),
                strokeWidth = 140f
            )

            // Rising particles
            particles.forEach { p ->
                val rawY = (p.startY - driftProgress * p.speed) % 1f
                val yFrac = if (rawY < 0f) rawY + 1f else rawY
                val sway = sin((driftProgress * 2f * PI + p.startY * 10f).toDouble()).toFloat() * p.drift
                val cx = (p.xFraction * size.width + sway).coerceIn(0f, size.width)
                val cy = yFrac * size.height
                val col = if (p.isCyan) SteelCyan else NeonVolt
                drawCircle(
                    color = col.copy(alpha = p.alpha * pulse),
                    radius = p.radiusDp.dp.toPx() * 2.2f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White.copy(alpha = p.alpha * 0.85f),
                    radius = p.radiusDp.dp.toPx() * 0.65f,
                    center = Offset(cx, cy)
                )
            }
        }

        // Dark readability vignette gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to IronObsidian.copy(alpha = overlayStrength * 0.55f),
                        0.45f to IronObsidian.copy(alpha = overlayStrength * 0.72f),
                        0.78f to IronObsidian.copy(alpha = overlayStrength.coerceAtMost(0.96f)),
                        1.0f to IronObsidian
                    )
                )
        )
    }
}

/**
 * Glowing entrance screen showing the IronCore dumbbell app icon radiating an
 * animated neon-green halo pulse and expanding energy rings.
 */
@Composable
fun IronCoreGlowSplash(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val greeting = remember { JimkuMeaningCatalog.randomGreeting() }

    LaunchedEffect(Unit) {
        delay(3800L)
        onFinished()
    }

    val infinite = rememberInfiniteTransition(label = "icon_glow_splash")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val iconScale by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_scale"
    )
    val ringExpand by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_expand"
    )
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotate"
    )

    val iconPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_neon_silhouette_1798691489204)
    } else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedGymBackdrop(modifier = Modifier.fillMaxSize(), overlayStrength = 0.85f)

        // Expanding energy rings & radial neon glow halo behind app icon
        Canvas(modifier = Modifier.size(300.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseR = size.minDimension * 0.24f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonVolt.copy(alpha = 0.55f * glowPulse),
                        NeonVolt.copy(alpha = 0.18f * glowPulse),
                        Color.Transparent
                    ),
                    center = center,
                    radius = baseR * 2.15f
                ),
                radius = baseR * 2.15f,
                center = center
            )

            // Shockwave ring 1
            val r1 = baseR * (1.0f + ringExpand * 1.1f)
            drawCircle(
                color = NeonVolt.copy(alpha = (1f - ringExpand) * 0.7f),
                radius = r1,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )

            // Shockwave ring 2 (phase shifted)
            val phase2 = (ringExpand + 0.5f) % 1f
            val r2 = baseR * (1.0f + phase2 * 1.1f)
            drawCircle(
                color = SteelCyan.copy(alpha = (1f - phase2) * 0.45f),
                radius = r2,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )

            // Orbiting neon spark dot
            val rad = sweepAngle * PI / 180.0
            val orbitR = baseR * 1.18f
            val orbPos = Offset(
                center.x + (cos(rad) * orbitR).toFloat(),
                center.y + (sin(rad) * orbitR).toFloat()
            )
            drawCircle(color = NeonVolt.copy(alpha = 0.4f), radius = 10.dp.toPx(), center = orbPos)
            drawCircle(color = Color.White, radius = 3.5.dp.toPx(), center = orbPos)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .scale(iconScale)
                    .clip(CircleShape)
                    .background(IronObsidian)
                    .border(
                        width = 3.dp,
                        color = NeonVolt.copy(alpha = 0.55f + 0.45f * glowPulse),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = R.drawable.img_neon_silhouette_1798691489204,
                    contentDescription = "Jimku Polam glowing app icon",
                    placeholder = iconPreview,
                    error = iconPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(106.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(Modifier.height(14.dp))

            JimkuPolamEmblem(
                compact = false,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(10.dp))

            // Random language "Jimku Polam means Let's go to the Gym!" card
            Column(
                modifier = Modifier
                    .padding(horizontal = 28.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(IronSurface.copy(alpha = 0.88f))
                    .border(1.dp, NeonVolt.copy(alpha = 0.35f + 0.25f * glowPulse), RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("splash_meaning_card"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "JIMKU POLAM MEANS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                        color = EmberAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SteelCyan.copy(alpha = 0.16f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = SteelCyan,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = greeting.language,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = SteelCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = greeting.nativeText,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = NeonVolt.copy(alpha = 0.82f + 0.18f * glowPulse),
                    textAlign = TextAlign.Center
                )
                if (greeting.transliteration != null) {
                    Text(
                        text = "${greeting.transliteration} • ${greeting.englishMeaning}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                } else if (greeting.language != "English") {
                    Text(
                        text = greeting.englishMeaning,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Slim glowing progress bar
            Box(
                modifier = Modifier
                    .width(140.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = 0.25f + 0.75f * ringExpand)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            Brush.horizontalGradient(listOf(SteelCyan, NeonVolt))
                        )
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "Tap anywhere to enter",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.45f)
            )
        }
    }
}
