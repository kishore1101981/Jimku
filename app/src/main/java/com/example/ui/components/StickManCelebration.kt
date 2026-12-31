package com.example.ui.components

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan
import kotlin.math.abs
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
                .background(IronObsidian.copy(alpha = 0.86f))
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

                    // ---- Realistic Victory Highlight Video Stage with Confetti ----
                    CelebrationVideoStage(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, NeonVolt.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                            .semantics {
                                contentDescription = "Realistic gym highlight video with celebration confetti for completing ${data.title}"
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

private data class VictoryConfetti(
    val xFraction: Float,
    val phaseOffset: Float,
    val speed: Float,
    val sway: Float,
    val radiusDp: Float,
    val color: Color,
    val isRect: Boolean
)

@Composable
private fun CelebrationVideoStage(
    modifier: Modifier = Modifier
) {
    val confetti = remember {
        val palette = listOf(NeonVolt, SteelCyan, EmberAmber, CoralPulse, Color.White)
        List(26) { i ->
            VictoryConfetti(
                xFraction = ((i * 37 + 13) % 94 + 3) / 100f,
                phaseOffset = (i * 0.19f) % 1f,
                speed = 0.65f + (i % 4) * 0.2f,
                sway = 6f + (i % 5) * 3.2f,
                radiusDp = 2.8f + (i % 3) * 1.4f,
                color = palette[i % palette.size],
                isRect = i % 2 == 0
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "victory_confetti")
    val confettiPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti"
    )

    Box(modifier = modifier.background(IronObsidian)) {
        RealisticVideoPlayer(
            videoResId = ExerciseVideoAssets.openingMontageVideoResId,
            posterResId = R.drawable.ex_poster_chest_press,
            playing = true,
            muted = true,
            looping = true,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle vignette so confetti and title pop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.18f),
                        0.6f to Color.Transparent,
                        1.0f to IronObsidian.copy(alpha = 0.55f)
                    )
                )
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            confetti.forEach { p ->
                val rawY = (p.phaseOffset + confettiPhase * p.speed) % 1f
                val swayX = sin((rawY * 6.28f + p.phaseOffset * 8f).toDouble()).toFloat() * p.sway
                val x = (p.xFraction * size.width + swayX).coerceIn(0f, size.width)
                val y = rawY * size.height
                val r = p.radiusDp.dp.toPx()
                if (p.isRect) {
                    drawRect(
                        color = p.color.copy(alpha = 0.85f),
                        topLeft = Offset(x - r, y - r * 0.55f),
                        size = Size(r * 2f, r * 1.1f)
                    )
                } else {
                    drawCircle(
                        color = p.color.copy(alpha = 0.85f),
                        radius = r,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}
