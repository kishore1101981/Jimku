package com.example.ui.components

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class CelebrationData(
    val badgeLabel: String = "TASK COMPLETED",
    val title: String,
    val greeting: String,
    val nextLevelCta: String = "MOVE TO NEXT LEVEL",
    val statsText: String? = null
)

object CelebrationMessages {
    private val exerciseGreetings = listOf(
        "Outstanding form! Your task is completed — keep that fire lit and move up to the next level!",
        "Boom! Every rep just forged a stronger you. Task completed — step up and conquer the next level!",
        "Champion energy! You nailed this task. Catch your breath, lock in, and level up!",
        "Unstoppable discipline! Task completed cleanly — you're ready to push to the next level!"
    )

    private val workoutGreetings = listOf(
        "Mission accomplished! You crushed every round — celebrate this win and prepare for the next level!",
        "Pure grit from start to finish! Your workout task is completed — rest well, come back stronger, and level up!",
        "Legendary effort! Consistency beats intensity every time. You've earned this victory — onward to the next level!"
    )

    fun forExercise(seed: Int = 0): String =
        exerciseGreetings[abs(seed) % exerciseGreetings.size]

    fun forWorkout(seed: Int = 0): String =
        workoutGreetings[abs(seed) % workoutGreetings.size]
}

@Composable
fun StickManCelebrationDialog(
    data: CelebrationData,
    onNextLevel: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    // Gentle celebratory double-pulse haptic feedback when the dialog appears
    LaunchedEffect(data.title) {
        try {
            val vib = context.getSystemService(Vibrator::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib?.vibrate(
                    VibrationEffect.createWaveform(
                        longArrayOf(0L, 65L, 60L, 120L),
                        intArrayOf(0, 180, 0, 255),
                        -1
                    )
                )
            }
        } catch (_: Exception) {
            // Device may lack vibrator hardware
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(IronObsidian.copy(alpha = 0.84f))
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = IronObsidian,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(listOf(NeonVolt, SteelCyan, EmberAmber)),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .testTag("celebration_overlay")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    NeonVolt.copy(alpha = 0.12f),
                                    IronObsidian,
                                    IronSurfaceHigh.copy(alpha = 0.65f)
                                )
                            )
                        )
                        .padding(horizontal = 22.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // ---- Status Pill ----
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(NeonVolt.copy(alpha = 0.18f))
                            .border(1.dp, NeonVolt.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Task completed",
                            tint = NeonVolt,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = data.badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = NeonVolt
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // ---- Animated Stick-Man Celebration Stage ----
                    CelebrationStickManCanvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, NeonVolt.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                            .semantics {
                                contentDescription = "Animated stick figure jumping and cheering with confetti to celebrate completing ${data.title}"
                            }
                    )

                    Spacer(Modifier.height(16.dp))

                    // ---- Completed Title & Stats ----
                    Text(
                        text = data.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    if (!data.statsText.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(SteelCyan.copy(alpha = 0.14f))
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = EmberAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = data.statsText,
                                style = MaterialTheme.typography.labelMedium,
                                color = SteelCyan
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // ---- Encouraging Next-Level Greeting ----
                    Text(
                        text = "GREAT JOB — TASK COMPLETED!",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = EmberAmber,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = data.greeting,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFE6EDF3),
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(20.dp))

                    // ---- Primary Next-Level Button ----
                    Button(
                        onClick = onNextLevel,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonVolt,
                            contentColor = OnNeonVolt
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("celebration_next_btn")
                    ) {
                        Text(
                            text = data.nextLevelCta,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("celebration_dismiss_btn")
                    ) {
                        Text(
                            text = "CLOSE",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val phaseOffset: Float,
    val speed: Float,
    val sway: Float,
    val radiusDp: Float,
    val color: Color,
    val isRect: Boolean
)

@Composable
private fun CelebrationStickManCanvas(
    modifier: Modifier = Modifier
) {
    val confetti = remember {
        val palette = listOf(NeonVolt, SteelCyan, EmberAmber, CoralPulse, Color.White)
        List(28) { i ->
            ConfettiParticle(
                xFraction = ((i * 37 + 13) % 94 + 3) / 100f,
                phaseOffset = (i * 0.19f) % 1f,
                speed = 0.7f + (i % 4) * 0.22f,
                sway = 6f + (i % 5) * 3.5f,
                radiusDp = 3f + (i % 3) * 1.6f,
                color = palette[i % palette.size],
                isRect = i % 2 == 0
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "celebration_loop")
    val jumpPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "jump"
    )
    val confettiPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Box(
        modifier = modifier.background(
            Brush.radialGradient(
                colors = listOf(
                    NeonVolt.copy(alpha = 0.18f * glowPulse),
                    SteelCyan.copy(alpha = 0.08f),
                    IronObsidian
                )
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val floorY = size.height * 0.85f
            val cx = size.width * 0.5f
            val u = minOf(size.width, size.height) * 0.01f

            // Radiant starburst rays behind the cheering stick figure
            val rayOrigin = Offset(cx, size.height * 0.45f)
            val rayInner = u * 20f
            val rayOuter = u * (42f + 10f * glowPulse)
            for (r in 0 until 12) {
                val angle = (r * 30f + confettiPhase * 36f) * (PI.toFloat() / 180f)
                val start = Offset(rayOrigin.x + cos(angle) * rayInner, rayOrigin.y + sin(angle) * rayInner)
                val end = Offset(rayOrigin.x + cos(angle) * rayOuter, rayOrigin.y + sin(angle) * rayOuter)
                drawLine(
                    color = (if (r % 2 == 0) NeonVolt else EmberAmber).copy(alpha = 0.22f * glowPulse),
                    start = start,
                    end = end,
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Falling confetti particles
            confetti.forEach { p ->
                val t = (confettiPhase * p.speed + p.phaseOffset) % 1f
                val px = size.width * p.xFraction + sin(t * 2f * PI.toFloat() * 1.5f) * p.sway
                val py = t * (size.height + 24f) - 12f
                val alpha = (1f - (t - 0.8f).coerceAtLeast(0f) * 5f).coerceIn(0f, 0.95f)
                val rad = p.radiusDp.dp.toPx()
                if (p.isRect) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(px - rad, py - rad * 0.55f),
                        size = Size(rad * 2f, rad * 1.1f)
                    )
                } else {
                    drawCircle(
                        color = p.color.copy(alpha = alpha),
                        radius = rad * 0.85f,
                        center = Offset(px, py)
                    )
                }
            }

            // Floor shadow that shrinks while the stick figure leaps
            val hopWave = sin(jumpPhase * PI.toFloat()).coerceAtLeast(0f)
            val shadowHalfW = u * (18f - hopWave * 8f)
            drawLine(
                color = NeonVolt.copy(alpha = 0.35f - hopWave * 0.16f),
                start = Offset(cx - shadowHalfW, floorY),
                end = Offset(cx + shadowHalfW, floorY),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Draw the jumping, cheering stick figure!
            drawCelebratingStickMan(cx = cx, floorY = floorY, u = u, jumpPhase = jumpPhase, hopWave = hopWave)
        }
    }
}

private fun DrawScope.drawCelebratingStickMan(
    cx: Float,
    floorY: Float,
    u: Float,
    jumpPhase: Float,
    hopWave: Float
) {
    val bodyColor = Color(0xFFE6EDF3)
    val stroke = (u * 4.2f).coerceAtLeast(4f)
    val headR = u * 8.2f
    val jointR = u * 2.4f

    // Slight crouch right at takeoff/landing, joyful high jump at mid-arc
    val crouch = if (hopWave < 0.25f) (0.25f - hopWave) * u * 18f else 0f
    val lift = hopWave * u * 22f
    val swayX = sin(jumpPhase * 2f * PI.toFloat()) * u * 4f

    val hip = Offset(cx + swayX, floorY - u * 31f - lift + crouch)
    val shoulder = Offset(cx + swayX * 1.15f, hip.y - u * 22f)
    val head = Offset(shoulder.x, shoulder.y - headR * 1.48f)

    // Arms thrown high in a V celebration, pumping joyfully
    val armWave = sin(jumpPhase * 4f * PI.toFloat()) * u * 5f
    val lElbow = Offset(shoulder.x - u * 12f, shoulder.y - u * 10f - hopWave * u * 6f)
    val rElbow = Offset(shoulder.x + u * 12f, shoulder.y - u * 10f - hopWave * u * 6f)
    val lHand = Offset(lElbow.x - u * 6f, lElbow.y - u * 14f - armWave)
    val rHand = Offset(rElbow.x + u * 6f, rElbow.y - u * 14f + armWave)

    // Legs kick out into a star-jump in mid-air, bend slightly on landing
    val legSpread = u * (7f + hopWave * 10f)
    val lKnee = Offset(hip.x - legSpread * 0.72f - (if (crouch > 0f) u * 4f else 0f), hip.y + u * 15f)
    val rKnee = Offset(hip.x + legSpread * 0.72f + (if (crouch > 0f) u * 4f else 0f), hip.y + u * 15f)
    val lFoot = Offset(hip.x - legSpread, (floorY - lift * 0.85f).coerceAtMost(floorY))
    val rFoot = Offset(hip.x + legSpread, (floorY - lift * 0.85f).coerceAtMost(floorY))

    // Legs
    drawLine(bodyColor, hip, lKnee, stroke, StrokeCap.Round)
    drawLine(bodyColor, lKnee, lFoot, stroke, StrokeCap.Round)
    drawLine(bodyColor, hip, rKnee, stroke, StrokeCap.Round)
    drawLine(bodyColor, rKnee, rFoot, stroke, StrokeCap.Round)

    // Torso glowing in NeonVolt
    drawLine(NeonVolt, hip, shoulder, stroke * 1.15f, StrokeCap.Round)

    // Celebrating arms
    drawLine(NeonVolt, shoulder, lElbow, stroke * 0.9f, StrokeCap.Round)
    drawLine(NeonVolt, lElbow, lHand, stroke * 0.9f, StrokeCap.Round)
    drawLine(NeonVolt, shoulder, rElbow, stroke * 0.9f, StrokeCap.Round)
    drawLine(NeonVolt, rElbow, rHand, stroke * 0.9f, StrokeCap.Round)

    // Glowing fists pumping overhead + spark dots
    drawCircle(EmberAmber.copy(alpha = 0.35f), jointR * 2.4f, lHand)
    drawCircle(EmberAmber, jointR * 1.25f, lHand)
    drawCircle(EmberAmber.copy(alpha = 0.35f), jointR * 2.4f, rHand)
    drawCircle(EmberAmber, jointR * 1.25f, rHand)

    // Head with cheerful smile arc & sparkling eyes
    drawCircle(IronObsidian, headR, head)
    drawCircle(bodyColor, headR, head, style = Stroke(stroke * 0.9f))
    val eyeOffsetX = headR * 0.32f
    val eyeOffsetY = headR * 0.16f
    drawCircle(NeonVolt, (u * 1.2f).coerceAtLeast(1.8f), Offset(head.x - eyeOffsetX, head.y - eyeOffsetY))
    drawCircle(NeonVolt, (u * 1.2f).coerceAtLeast(1.8f), Offset(head.x + eyeOffsetX, head.y - eyeOffsetY))
    drawArc(
        color = NeonVolt,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(head.x - headR * 0.45f, head.y - headR * 0.18f),
        size = Size(headR * 0.9f, headR * 0.65f),
        style = Stroke(width = (u * 1.3f).coerceAtLeast(2f), cap = StrokeCap.Round)
    )

    // Subtle floating mini crown / star above head at peak jump
    if (hopWave > 0.25f) {
        val starCenter = Offset(head.x, head.y - headR * 1.85f)
        val starR = u * (3.5f + hopWave * 2f)
        drawLine(EmberAmber, Offset(starCenter.x - starR, starCenter.y), Offset(starCenter.x + starR, starCenter.y), 2.dp.toPx(), StrokeCap.Round)
        drawLine(EmberAmber, Offset(starCenter.x, starCenter.y - starR), Offset(starCenter.x, starCenter.y + starR), 2.dp.toPx(), StrokeCap.Round)
    }
}
