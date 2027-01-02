package com.example.ui.screens

import android.graphics.Paint
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Shockwave ring sent across the particle body.
 */
private data class ParticleWave(
    val startNanos: Long,
    val originX: Float,
    val originY: Float,
    val speed: Float = 520f, // pt/s
    val isTouchWave: Boolean = false
)

/**
 * Precomputed particle model for the body torso.
 */
private class ParticleSet(
    val count: Int,
    val restX: FloatArray,
    val restY: FloatArray,
    val baseAlpha: FloatArray,
    val isEdge: BooleanArray,
    val phase: FloatArray,
    val speed: FloatArray,
    val isHeart: BooleanArray,
    val heartDispScale: FloatArray
)

/**
 * Builds the body and heart particles procedurally matching the reference brief.
 * - Body: ~14,000 points, white-violet, dense at contour outlines (shoulders, arms, waist).
 * - Heart: ~6,000 points, red facets, dense at apex tip, crumbling at top.
 */
private fun generateParticles(canvasWidth: Float, canvasHeight: Float): ParticleSet {
    val rng = Random(42)
    val bodyCount = 14000
    val heartCount = 6000
    val totalCount = bodyCount + heartCount

    val restX = FloatArray(totalCount)
    val restY = FloatArray(totalCount)
    val baseAlpha = FloatArray(totalCount)
    val isEdge = BooleanArray(totalCount)
    val phase = FloatArray(totalCount)
    val speed = FloatArray(totalCount)
    val isHeart = BooleanArray(totalCount)
    val heartDispScale = FloatArray(totalCount)

    // Body dimensions & positioning (torso neck to hips)
    val torsoTop = canvasHeight * 0.10f
    val torsoBottom = canvasHeight * 0.85f
    val torsoHeight = torsoBottom - torsoTop
    val torsoCenterX = canvasWidth * 0.50f
    val halfMaxTorsoWidth = canvasWidth * 0.48f

    // 1. Generate Body Torso Points (~14,000 points)
    var idx = 0
    while (idx < bodyCount) {
        val yNorm = rng.nextFloat() // 0.0 (neck) to 1.0 (hips)
        // Contour boundary width at this height
        val boundary = when {
            yNorm < 0.12f -> 0.22f + yNorm * 0.5f // Neck
            yNorm < 0.28f -> 0.28f + (yNorm - 0.12f) / 0.16f * 0.68f // Shoulders flare out
            yNorm < 0.44f -> 0.96f - (yNorm - 0.28f) * 0.25f // Chest & deltoids
            yNorm < 0.70f -> 0.92f - (yNorm - 0.44f) / 0.26f * 0.36f // Ribcage narrowing to waist
            else -> 0.56f + (yNorm - 0.70f) / 0.30f * 0.22f // Hips flaring out
        }

        // Favor outline: 45% of particles placed in the outer 18% margin (3x density at edges)
        val isOutlineSample = rng.nextFloat() < 0.45f
        val xNorm = if (isOutlineSample) {
            val sign = if (rng.nextBoolean()) 1f else -1f
            sign * (boundary * (0.82f + rng.nextFloat() * 0.18f))
        } else {
            val u = rng.nextFloat() * 2f - 1f
            u * boundary
        }

        if (kotlin.math.abs(xNorm) <= boundary * 1.02f) {
            val px = torsoCenterX + xNorm * halfMaxTorsoWidth
            val py = torsoTop + yNorm * torsoHeight

            restX[idx] = px
            restY[idx] = py
            isEdge[idx] = isOutlineSample
            baseAlpha[idx] = if (isOutlineSample) 0.35f + rng.nextFloat() * 0.25f else 0.15f + rng.nextFloat() * 0.20f
            phase[idx] = rng.nextFloat() * 6.28318f
            speed[idx] = 1.8f + rng.nextFloat() * 2.5f
            isHeart[idx] = false
            heartDispScale[idx] = 0f
            idx++
        }
    }

    // 2. Generate Heart Points (~6,000 points)
    // Heart positioned slightly right of middle (anatomical left: ~40% across, ~38% down)
    val heartCenterX = canvasWidth * 0.40f
    val heartCenterY = canvasHeight * 0.38f
    val heartScaleX = 58f // ~116 pt width
    val heartScaleY = 62f // ~124 pt height

    var hIdx = 0
    while (hIdx < heartCount) {
        // Parametric 2D heart distribution
        val t = rng.nextFloat() * 6.28318f
        val rPow = if (rng.nextFloat() < 0.65f) {
            0.85f + rng.nextFloat() * 0.15f // 65-70% on surface facets
        } else {
            sqrt(rng.nextFloat()) // Volume interior
        }

        // Classic cardioid formulation
        val rawX = 16f * sin(t).pow(3) * 0.0625f
        val rawY = -(13f * cos(t) - 5f * cos(2f * t) - 2f * cos(3f * t) - cos(4f * t)) * 0.0625f

        // Dense at apex (bottom tip, rawY > 0.4f), crumbling into single points at top (rawY < -0.4f)
        val keep = if (rawY < -0.3f) {
            rng.nextFloat() < 0.45f // Crumbling top
        } else {
            true
        }

        if (keep) {
            val globalIdx = bodyCount + hIdx
            restX[globalIdx] = heartCenterX + rawX * heartScaleX * rPow
            restY[globalIdx] = heartCenterY + rawY * heartScaleY * rPow
            isEdge[globalIdx] = rPow > 0.85f
            baseAlpha[globalIdx] = 0.55f + rng.nextFloat() * 0.40f
            phase[globalIdx] = rng.nextFloat() * 6.28318f
            speed[globalIdx] = 2.5f + rng.nextFloat() * 3.0f
            isHeart[globalIdx] = true
            // Heart points move outward by a different amount each (±30%)
            heartDispScale[globalIdx] = 0.70f + rng.nextFloat() * 0.60f
            hIdx++
        }
    }

    return ParticleSet(
        count = totalCount,
        restX = restX,
        restY = restY,
        baseAlpha = baseAlpha,
        isEdge = isEdge,
        phase = phase,
        speed = speed,
        isHeart = isHeart,
        heartDispScale = heartDispScale
    )
}

/**
 * Full Heart Rate screen with a particle body matching the exact reference brief:
 * - Body of 14,000 fine points of light (white-violet, dense at outlines).
 * - Heart of 6,000 red points beating at 72 BPM, sending shockwave rings across the torso.
 * - Interactive finger touch hole and tap rings.
 * - 26x7 ECG dot matrix curve beating in sync.
 * - Collapsible 353x305 pt card at bottom with fullscreen mode.
 */
@Composable
fun HeartRateParticleScreen(
    onDismiss: () -> Unit,
    initialBpm: Long = 72L,
    onOpenOpticalCameraMeasure: (() -> Unit)? = null
) {
    BackHandler(onBack = onDismiss)

    var currentBpm by remember { mutableLongStateOf(if (initialBpm > 0L) initialBpm else 72L) }
    var isFullscreen by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    // Touch interaction state
    var fingerX by remember { mutableFloatStateOf(-1000f) }
    var fingerY by remember { mutableFloatStateOf(-1000f) }
    var isTouching by remember { mutableStateOf(false) }
    val touchStrength = remember { Animatable(0f) }

    // Active wave shockwaves (heartbeats and taps)
    val waves = remember { mutableStateListOf<ParticleWave>() }

    // ECG dot matrix column progress
    var ecgColProgress by remember { mutableIntStateOf(0) }

    // Red glow pulse intensity around phone edges
    val edgeVignette = remember { Animatable(0.20f) }

    // ECG 26-column waveform profile (standard clinical P-Q-R-S-T wave pattern)
    // 7 rows total: 0 = top, 6 = bottom, baseline row = 4
    val ecgRows = remember {
        intArrayOf(
            4, 4, 4, 4, // baseline
            3, 4, // small P wave
            4, 4, // PQ segment
            5, // Q dip
            0, 0, // R tall steep peak (two columns at top)
            6, // S deep dip
            4, 4, // ST segment
            3, 3, // T wave bump
            4, 4, 4, 4, 4, 4, 4, 4 // return to resting baseline
        )
    }

    // Beat timing: 72 BPM -> 833 ms per beat (or dynamic based on currentBpm)
    val beatIntervalNanos = (60_000_000_000L / currentBpm.coerceIn(40L, 180L))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("heart_rate_particle_screen")
    ) {
        // ---- The Particle Body & Beating Heart Canvas ----
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val widthPx = constraints.maxWidth.toFloat()
            val heightPx = constraints.maxHeight.toFloat()

            // Precomputed particles for this screen size
            val particleSet = remember(widthPx, heightPx) {
                generateParticles(widthPx, heightPx)
            }

            // Draw buffer arrays for native Skia drawPoints (x, y pairs)
            val bodyPtsBuffer = remember(particleSet) { FloatArray(particleSet.count * 2) }
            val heartPtsBuffer = remember(particleSet) { FloatArray(particleSet.count * 2) }

            // Paint caches
            val bodyPaint = remember {
                Paint().apply {
                    isAntiAlias = true
                    strokeCap = Paint.Cap.ROUND
                    strokeWidth = 3.2f // ~1.1 to 1.5 pt
                }
            }
            val heartPaint = remember {
                Paint().apply {
                    isAntiAlias = true
                    strokeCap = Paint.Cap.ROUND
                    strokeWidth = 3.6f
                }
            }
            val ringPaint = remember {
                Paint().apply {
                    isAntiAlias = true
                    style = Paint.Style.STROKE
                    strokeWidth = 2.5f
                }
            }

            // Animation loop clocked with frame nanos
            var currentNanos by remember { mutableLongStateOf(0L) }
            var lastBeatNanos by remember { mutableLongStateOf(0L) }
            var nextBeatRingScheduled by remember { mutableStateOf(false) }

            LaunchedEffect(particleSet, currentBpm) {
                while (true) {
                    withFrameNanos { frameTimeNanos ->
                        currentNanos = frameTimeNanos
                        val timeSinceBeat = frameTimeNanos - lastBeatNanos

                        // Trigger periodic heartbeat at BPM cadence
                        if (timeSinceBeat >= beatIntervalNanos) {
                            lastBeatNanos = frameTimeNanos
                            nextBeatRingScheduled = true
                        }

                        // From 80 ms on, send shockwave ring from the heart
                        if (nextBeatRingScheduled && (frameTimeNanos - lastBeatNanos) >= 80_000_000L) {
                            nextBeatRingScheduled = false
                            val heartOriginX = widthPx * 0.40f
                            val heartOriginY = heightPx * 0.38f
                            waves.add(
                                ParticleWave(
                                    startNanos = frameTimeNanos,
                                    originX = heartOriginX,
                                    originY = heartOriginY,
                                    speed = 520f * (widthPx / 393f)
                                )
                            )
                        }

                        // ECG column advance: one column every ~178 ms
                        val ecgStep = ((frameTimeNanos / 178_000_000L) % 26).toInt()
                        if (ecgStep != ecgColProgress) {
                            ecgColProgress = ecgStep
                        }

                        // Clean up finished waves (> 1.2s old)
                        if (waves.isNotEmpty()) {
                            waves.removeAll { (frameTimeNanos - it.startNanos) > 1_200_000_000L }
                        }
                    }
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { offset ->
                                // Tapping emits an expanding shockwave ring from the finger's position
                                waves.add(
                                    ParticleWave(
                                        startNanos = System.nanoTime(),
                                        originX = offset.x,
                                        originY = offset.y,
                                        speed = 520f * (widthPx / 393f),
                                        isTouchWave = true
                                    )
                                )
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                isTouching = true
                                fingerX = offset.x
                                fingerY = offset.y
                            },
                            onDrag = { change, _ ->
                                fingerX = change.position.x
                                fingerY = change.position.y
                            },
                            onDragEnd = {
                                isTouching = false
                            },
                            onDragCancel = {
                                isTouching = false
                            }
                        )
                    }
            ) {
                val now = currentNanos
                val beatAgeSec = ((now - lastBeatNanos).coerceAtLeast(0L)) / 1_000_000_000.0

                // Formula from brief:
                // func beat(_ s: Double) -> Double { s < 0.10 ? easeOut(s / 0.10) : exp(-(s - 0.10) * 7.5) }
                val beatCurve = if (beatAgeSec < 0.10) {
                    sin(beatAgeSec / 0.10 * (Math.PI / 2.0)).toFloat()
                } else {
                    exp(-(beatAgeSec - 0.10) * 7.5).toFloat()
                }

                val heartScale = 1f + 0.18f * beatCurve
                val heartBrightness = 0.55f + 0.75f * beatCurve

                val touchAlpha = touchStrength.value
                val heartOriginX = widthPx * 0.40f
                val heartOriginY = heightPx * 0.38f

                // 1. Soft red glow behind the heart (radius ~70 pt, 18-35% alpha)
                val glowRadius = 75.dp.toPx() * (1f + 0.15f * beatCurve)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF2E55).copy(alpha = 0.28f * heartBrightness.coerceIn(0.2f, 1f)),
                            Color(0xFFE8174F).copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(heartOriginX, heartOriginY),
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = Offset(heartOriginX, heartOriginY)
                )

                // 2. Compute each particle's resting position, wave displacement & finger displacement
                var bodyPtCount = 0
                var heartPtCount = 0
                val timeSec = now / 1_000_000_000f

                val n = particleSet.count
                for (i in 0 until n) {
                    val rx = particleSet.restX[i]
                    val ry = particleSet.restY[i]
                    val isH = particleSet.isHeart[i]

                    // Tremble slightly (±0.6 pt, each with its own speed)
                    val tremblePhase = particleSet.phase[i] + timeSec * particleSet.speed[i]
                    var px = rx + sin(tremblePhase) * 0.75f
                    var py = ry + cos(tremblePhase * 1.3f) * 0.75f

                    // Heart breathing scale
                    if (isH) {
                        val hScale = 1f + 0.18f * beatCurve * particleSet.heartDispScale[i]
                        px = heartOriginX + (px - heartOriginX) * hScale
                        py = heartOriginY + (py - heartOriginY) * hScale
                    }

                    // Shockwave waves
                    for (w in waves) {
                        val age = (now - w.startNanos) / 1_000_000_000f
                        if (age <= 0f) continue
                        val r = age * w.speed
                        val dx = px - w.originX
                        val dy = py - w.originY
                        val d = hypot(dx, dy)
                        if (d > 0.001f) {
                            val dr = (d - r) / 26f
                            val g = exp(-dr * dr) * exp(-age * 2.2f)
                            // Pushed outward by up to 9 pt
                            val push = g * 9f
                            px += (dx / d) * push
                            py += (dy / d) * push
                        }
                    }

                    // Finger touch hole: 34 pt hole
                    if (touchAlpha > 0.01f) {
                        val fdx = px - fingerX
                        val fdy = py - fingerY
                        val f = hypot(fdx, fdy)
                        val holeRadius = 45f // ~34 pt
                        if (f > 0.001f && f < holeRadius * 2.5f) {
                            val fr = f / holeRadius
                            val pushFinger = 26f * exp(-fr * fr) * touchAlpha
                            px += (fdx / f) * pushFinger
                            py += (fdy / f) * pushFinger
                        }
                    }

                    // Fill into flat float buffers for native hardware drawPoints
                    if (isH) {
                        heartPtsBuffer[heartPtCount * 2] = px
                        heartPtsBuffer[heartPtCount * 2 + 1] = py
                        heartPtCount++
                    } else {
                        bodyPtsBuffer[bodyPtCount * 2] = px
                        bodyPtsBuffer[bodyPtCount * 2 + 1] = py
                        bodyPtCount++
                    }
                }

                // 3. Draw Body Points via Native Canvas (Single Hardware Draw Call)
                // Color: White-violet (#B9B4E6 to #FFFFFF at 15 to 45% alpha)
                bodyPaint.color = Color(0xFFD4D0F8).copy(alpha = 0.40f).toArgb()
                drawContext.canvas.nativeCanvas.drawPoints(
                    bodyPtsBuffer,
                    0,
                    bodyPtCount * 2,
                    bodyPaint
                )

                // 4. Draw Heart Points (Red facets #FF2E55 to #FF9AA8)
                heartPaint.color = Color(0xFFFF3B60).copy(
                    alpha = (0.75f * heartBrightness.coerceIn(0.5f, 1.2f)).coerceIn(0f, 1f)
                ).toArgb()
                drawContext.canvas.nativeCanvas.drawPoints(
                    heartPtsBuffer,
                    0,
                    heartPtCount * 2,
                    heartPaint
                )

                // 5. Draw Light Ring wavefronts expanding from the heart or tap
                for (w in waves) {
                    val age = (now - w.startNanos) / 1_000_000_000f
                    if (age in 0f..0.75f) {
                        val ringRadius = age * w.speed
                        val ringAlpha = (1f - (age / 0.75f)).coerceIn(0f, 1f)
                        val ringColor = if (w.isTouchWave) {
                            Color(0xFF00F0FF).copy(alpha = ringAlpha * 0.60f)
                        } else {
                            // Ring starts in white-violet and gets pink towards the end
                            Color(0xFFFF9AA8).copy(alpha = ringAlpha * 0.55f)
                        }
                        ringPaint.color = ringColor.toArgb()
                        drawCircle(
                            color = ringColor,
                            radius = ringRadius,
                            center = Offset(w.originX, w.originY),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = 3f * (1f - age / 0.75f).coerceAtLeast(0.5f)
                            )
                        )
                    }
                }

                // 6. Outside faint red shine around the phone edges
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x00E8174F),
                            Color(0x22FF2E55).copy(alpha = edgeVignette.value)
                        ),
                        center = Offset(widthPx / 2f, heightPx / 2f),
                        radius = hypot(widthPx / 2f, heightPx / 2f)
                    )
                )
            }

            // Finger touch strength smoothing (120 ms lag, 400 ms close)
            LaunchedEffect(isTouching) {
                if (isTouching) {
                    touchStrength.animateTo(1f, tween(120, easing = FastOutSlowInEasing))
                } else {
                    touchStrength.animateTo(0f, tween(400, easing = FastOutSlowInEasing))
                }
            }
        }

        // ---- Top Header Bar ("←", "My heart" 17 sp, bin and full-screen icons) ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("heart_rate_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "My heart",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onOpenOpticalCameraMeasure != null) {
                    IconButton(
                        onClick = onOpenOpticalCameraMeasure,
                        modifier = Modifier.testTag("heart_rate_optical_scan_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = "Optical camera pulse scan",
                            tint = Color(0xFFFF2E55)
                        )
                    }
                }
                IconButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier.testTag("heart_rate_delete_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Clear heart rate records",
                        tint = Color(0xFF9E9E9E)
                    )
                }
                IconButton(
                    onClick = { isFullscreen = !isFullscreen },
                    modifier = Modifier.testTag("heart_rate_fullscreen_btn")
                ) {
                    Icon(
                        imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                        contentDescription = if (isFullscreen) "Exit fullscreen" else "Fullscreen body view",
                        tint = Color.White
                    )
                }
            }
        }

        // ---- Card at the Bottom (353 × 305 pt, #161618, radius 34) ----
        AnimatedVisibility(
            visible = !isFullscreen,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(350)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(300)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp, start = 20.dp, end = 20.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(34.dp))
                    .testTag("heart_rate_bottom_card"),
                color = Color(0xFF161618),
                shape = RoundedCornerShape(34.dp),
                shadowElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)
                ) {
                    // Upper edge pill badge: "♥ Resting heart rate"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x332A2030))
                                .border(1.dp, Color(0x448F7BFF), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = Color(0xFFFF2E55),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Resting heart rate",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // Medical disclaimer indicator
                        Text(
                            text = "Info only",
                            color = Color(0xFF757575),
                            fontSize = 11.sp
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // BPM number & label: "72" 58 pt, "BPM" 13 pt in violet #8F7BFF
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$currentBpm",
                            fontSize = 58.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            lineHeight = 60.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "BPM",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF8F7BFF),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }

                    // Content: "Calm and steady" 18 pt, "Right in the healthy range of 60 to 100." 13 pt grey
                    Text(
                        text = if (currentBpm in 60..100) "Calm and steady" else if (currentBpm < 60) "Low resting pulse" else "Elevated rhythm",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (currentBpm in 60..100) "Right in the healthy range of 60 to 100." else "Outside standard resting 60 to 100 range.",
                        fontSize = 13.sp,
                        color = Color(0xFF9E9E9E)
                    )

                    Spacer(Modifier.height(18.dp))

                    // Curve made of dots: 26 × 7 dots, 12 pt apart, dark violet at 25%; lit ones #E8174F
                    EcgDotMatrixView(
                        activeCol = ecgColProgress,
                        ecgRows = ecgRows,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    // Lower edge: "Today, 9:41 · 15 s reading"
                    val currentTimeString = remember {
                        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
                        sdf.format(Date())
                    }
                    Text(
                        text = "Today, $currentTimeString · 15 s reading",
                        fontSize = 12.sp,
                        color = Color(0xFF757575)
                    )
                }
            }
        }

        // Reset dialog confirmation
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text("Reset Heart Rate Reading?", color = Color.White) },
                text = {
                    Text(
                        "This will reset the active live pulse calculation to resting 72 BPM.",
                        color = Color(0xFFCCCCCC)
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            currentBpm = 72L
                            showResetDialog = false
                        }
                    ) {
                        Text("Reset to 72 BPM", color = Color(0xFFFF2E55))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text("Cancel", color = Color(0xFF9E9E9E))
                    }
                },
                containerColor = Color(0xFF1E1E22)
            )
        }
    }
}

/**
 * 26 columns × 7 rows dot matrix ECG curve matching the prompt:
 * - 12 pt spacing.
 * - Dark violet at 25% for unlit dots (#8F7BFF).
 * - Lit ones #E8174F.
 * - Newest column has larger dots (5 pt) at full strength; older dots are 3.5 pt, fading down to 35%.
 */
@Composable
private fun EcgDotMatrixView(
    activeCol: Int,
    ecgRows: IntArray,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cols = 26
        val rows = 7
        val spacingX = size.width / (cols - 1).coerceAtLeast(1)
        val spacingY = size.height / (rows - 1).coerceAtLeast(1)

        val unlitColor = Color(0xFF8F7BFF).copy(alpha = 0.22f)
        val litColor = Color(0xFFE8174F)

        for (c in 0 until cols) {
            val cx = c * spacingX
            val activeRowForCol = ecgRows.getOrElse(c) { 4 }

            // Age relative to the sweeping active column (0 = just lit, older = lower alpha)
            val age = (activeCol - c + cols) % cols
            val isLit = age < 16 // lit trail

            for (r in 0 until rows) {
                val cy = r * spacingY
                val isPeakDot = (r == activeRowForCol)

                if (isPeakDot && isLit) {
                    val fade = (1f - (age / 16f)).coerceIn(0.35f, 1f)
                    val dotRadius = if (age == 0) 4.5.dp.toPx() else 3.2.dp.toPx()
                    drawCircle(
                        color = litColor.copy(alpha = fade),
                        radius = dotRadius,
                        center = Offset(cx, cy)
                    )
                } else {
                    // Dark violet unlit dot
                    drawCircle(
                        color = unlitColor,
                        radius = 2.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }
            }
        }
    }
}
