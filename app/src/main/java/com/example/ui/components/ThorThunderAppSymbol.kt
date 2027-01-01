package com.example.ui.components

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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.FrostedSurface
import com.example.ui.theme.FrostedWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

private val StormBlue = Color(0xFF1F7BFF)
private val ElectricCyan = Color(0xFF72ECFF)
private val LightningCore = Color(0xFFFFFFFF)

/**
 * High-impact frosted-glass Jimku Polam app symbol wrapped in animated Thor-style
 * crackling lightning bolts, forked storm arcs, radial corona glow, and flying sparks.
 */
@Composable
fun ThorThunderAppSymbol(
    iconSize: Dp,
    auraSize: Dp = iconSize * 1.56f,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val isPreview = LocalInspectionMode.current
    val previewPainter: Painter? = if (isPreview) {
        painterResource(R.drawable.ic_frosted_gym_icon_1798794750398)
    } else null

    val infinite = rememberInfiniteTransition(label = "thor_thunder_symbol")
    val stormClock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "storm_clock"
    )
    val breath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "thor_breath"
    )

    // Sharp intermittent double-strike flash envelope like real lightning
    val strikeStep = (stormClock * 3.4f).toInt()
    val strikeFrac = (stormClock * 3.4f) - strikeStep
    val flash = when {
        strikeFrac < 0.14f -> 1f - (strikeFrac / 0.14f) * 0.45f
        strikeFrac in 0.18f..0.30f -> 0.92f * (1f - (strikeFrac - 0.18f) / 0.12f)
        strikeFrac in 0.56f..0.64f -> 0.78f
        else -> 0.28f + 0.18f * breath
    }.coerceIn(0.22f, 1f)

    val scalePulse = 1f + 0.032f * breath + 0.024f * (flash - 0.4f).coerceAtLeast(0f)

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClick
        )
    } else Modifier

    Box(
        modifier = modifier
            .size(auraSize)
            .then(clickableModifier),
        contentAlignment = Alignment.Center
    ) {
        // 1. Deep storm glow behind the emblem
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxR = size.minDimension / 2f
            val iconR = (iconSize.toPx() / 2f).coerceAtMost(maxR * 0.85f)

            // Outer electric storm aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricCyan.copy(alpha = 0.52f * flash),
                        StormBlue.copy(alpha = 0.34f * flash),
                        StormBlue.copy(alpha = 0.10f * breath),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxR
                ),
                radius = maxR,
                center = center
            )

            // Bright rim corona tightly hugging the frosted circle
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        ElectricCyan.copy(alpha = 0.65f * flash),
                        Color.Transparent
                    ),
                    center = center,
                    radius = iconR * 1.24f
                ),
                radius = iconR * 1.24f,
                center = center
            )

            // Back radial lightning arcs (radiating outward behind the disc)
            val boltCount = if (compactMode) 4 else 6
            val seedBase = (stormClock * 5.2f).toInt()
            for (i in 0 until boltCount) {
                val seed = seedBase * 31 + i * 17
                val baseAngle = (i.toFloat() / boltCount.toFloat()) * (2f * PI.toFloat()) +
                    pseudoSigned(seed + 3) * 0.42f + stormClock * 0.32f
                val intensity = (flash * (0.65f + 0.35f * pseudo01(seed + 7))).coerceIn(0f, 1f)
                if (intensity > 0.34f) {
                    val startR = iconR * 0.90f
                    val endR = maxR * (0.78f + 0.21f * pseudo01(seed + 11))
                    drawJaggedBolt(
                        center = center,
                        angle = baseAngle,
                        startRadius = startR,
                        endRadius = endR,
                        segments = if (compactMode) 4 else 6,
                        jitter = iconR * (if (compactMode) 0.16f else 0.22f),
                        seed = seed,
                        alpha = intensity,
                        coreWidth = if (compactMode) 1.5.dp.toPx() else 2.2.dp.toPx()
                    )
                }
            }
        }

        // 2. Enlarged frosted-glass app symbol with electric luminous rim
        Box(
            modifier = Modifier
                .size(iconSize)
                .scale(scalePulse)
                .clip(CircleShape)
                .background(FrostedSurface)
                .border(
                    width = if (compactMode) 1.6.dp else 2.4.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            ElectricCyan.copy(alpha = 0.92f),
                            LightningCore.copy(alpha = 0.96f),
                            StormBlue.copy(alpha = 0.78f),
                            FrostedWhite.copy(alpha = 0.85f),
                            ElectricCyan.copy(alpha = 0.92f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = R.drawable.ic_frosted_gym_icon_1798794750398,
                contentDescription = "Jimku Polam frosted glass lightning emblem",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }

        // 3. Foreground crackling perimeter lightning arcs & sparks sweeping across the rim
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val iconR = (iconSize.toPx() / 2f) * scalePulse
            val maxR = size.minDimension / 2f
            val seedBase = (stormClock * 7.5f).toInt()

            val arcCount = if (compactMode) 2 else 3
            for (i in 0 until arcCount) {
                val seed = seedBase * 43 + i * 29
                val activeChance = pseudo01(seed + 5)
                if (activeChance < 0.35f && !compactMode) continue

                val startAngle = pseudo01(seed + 1) * (2f * PI.toFloat()) + stormClock * 0.5f
                val sweep = (0.55f + 0.85f * pseudo01(seed + 9))
                val radiusOffset = iconR * (0.94f + 0.14f * pseudo01(seed + 13))
                drawPerimeterLightningArc(
                    center = center,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    baseRadius = radiusOffset,
                    jitter = iconR * 0.085f,
                    seed = seed,
                    alpha = (0.48f + 0.52f * flash).coerceIn(0f, 1f),
                    coreWidth = if (compactMode) 1.3.dp.toPx() else 2.dp.toPx()
                )
            }

            // Flying white-cyan storm sparks during bursts
            val sparkCount = if (compactMode) 5 else 12
            for (s in 0 until sparkCount) {
                val spSeed = seedBase * 19 + s * 37
                val spAngle = pseudo01(spSeed + 2) * (2f * PI.toFloat())
                val spDist = iconR * 1.02f + (maxR - iconR * 0.96f) * pseudo01(spSeed + 6).pow(0.8f)
                val spAlpha = (flash * (0.45f + 0.55f * pseudo01(spSeed + 10))).coerceIn(0f, 1f)
                val pt = Offset(
                    x = center.x + cos(spAngle) * spDist,
                    y = center.y + sin(spAngle) * spDist
                )
                drawCircle(
                    color = ElectricCyan.copy(alpha = spAlpha * 0.55f),
                    radius = if (compactMode) 2.2.dp.toPx() else 3.6.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = LightningCore.copy(alpha = spAlpha),
                    radius = if (compactMode) 1.0.dp.toPx() else 1.5.dp.toPx(),
                    center = pt
                )
            }
        }
    }
}

private fun DrawScope.drawJaggedBolt(
    center: Offset,
    angle: Float,
    startRadius: Float,
    endRadius: Float,
    segments: Int,
    jitter: Float,
    seed: Int,
    alpha: Float,
    coreWidth: Float
) {
    val dirX = cos(angle)
    val dirY = sin(angle)
    val perpX = -dirY
    val perpY = dirX

    val path = Path()
    val startPt = Offset(center.x + dirX * startRadius, center.y + dirY * startRadius)
    path.moveTo(startPt.x, startPt.y)

    var branchStart: Offset? = null
    for (step in 1..segments) {
        val t = step.toFloat() / segments.toFloat()
        val r = startRadius + (endRadius - startRadius) * t
        val offsetAmt = if (step == segments) {
            pseudoSigned(seed + step * 11) * jitter * 0.45f
        } else {
            pseudoSigned(seed + step * 11) * jitter
        }
        val pt = Offset(
            x = center.x + dirX * r + perpX * offsetAmt,
            y = center.y + dirY * r + perpY * offsetAmt
        )
        path.lineTo(pt.x, pt.y)
        if (step == segments / 2) branchStart = pt
    }

    // Optional forked mini-branch for authentic Thor lightning look
    val branchPath = branchStart?.takeIf { pseudo01(seed + 71) > 0.35f }?.let { origin ->
        Path().apply {
            moveTo(origin.x, origin.y)
            val forkAngle = angle + (if (pseudo01(seed + 73) > 0.5f) 0.58f else -0.58f)
            val forkLen = (endRadius - startRadius) * 0.42f
            val fdx = cos(forkAngle)
            val fdy = sin(forkAngle)
            val fpx = -fdy
            val fpy = fdx
            val mid = Offset(
                origin.x + fdx * forkLen * 0.52f + fpx * pseudoSigned(seed + 79) * jitter * 0.4f,
                origin.y + fdy * forkLen * 0.52f + fpy * pseudoSigned(seed + 79) * jitter * 0.4f
            )
            val end = Offset(
                origin.x + fdx * forkLen,
                origin.y + fdy * forkLen
            )
            lineTo(mid.x, mid.y)
            lineTo(end.x, end.y)
        }
    }

    drawLayeredBolt(path, alpha, coreWidth)
    branchPath?.let { drawLayeredBolt(it, alpha * 0.78f, coreWidth * 0.65f) }
}

private fun DrawScope.drawPerimeterLightningArc(
    center: Offset,
    startAngle: Float,
    sweepAngle: Float,
    baseRadius: Float,
    jitter: Float,
    seed: Int,
    alpha: Float,
    coreWidth: Float
) {
    val steps = 7
    val path = Path()
    for (i in 0..steps) {
        val t = i.toFloat() / steps.toFloat()
        val a = startAngle + sweepAngle * t
        val rJitter = if (i == 0 || i == steps) 0f else pseudoSigned(seed + i * 13) * jitter
        val r = baseRadius + rJitter
        val pt = Offset(center.x + cos(a) * r, center.y + sin(a) * r)
        if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
    }
    drawLayeredBolt(path, alpha, coreWidth)
}

private fun DrawScope.drawLayeredBolt(
    path: Path,
    alpha: Float,
    coreWidth: Float
) {
    // Wide storm-blue bloom
    drawPath(
        path = path,
        color = StormBlue.copy(alpha = (0.34f * alpha).coerceIn(0f, 1f)),
        style = Stroke(width = coreWidth * 4.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // Bright electric cyan halo
    drawPath(
        path = path,
        color = ElectricCyan.copy(alpha = (0.72f * alpha).coerceIn(0f, 1f)),
        style = Stroke(width = coreWidth * 2.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    // White-hot lightning filament
    drawPath(
        path = path,
        color = LightningCore.copy(alpha = (0.98f * alpha).coerceIn(0f, 1f)),
        style = Stroke(width = coreWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun pseudo01(seed: Int): Float {
    val x = sin(seed * 12.9898f + 78.233f) * 43758.5453f
    return x - kotlin.math.floor(x)
}

private fun pseudoSigned(seed: Int): Float = pseudo01(seed) * 2f - 1f
