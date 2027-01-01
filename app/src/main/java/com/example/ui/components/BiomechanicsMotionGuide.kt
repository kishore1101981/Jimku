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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StickFigureAnim
import com.example.ui.theme.FrostedBorderSubtle
import com.example.ui.theme.GlassBlue
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassPearl
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Architectural biomechanics motion guide rendering a unique articulated athletic
 * diagram for every one of the 26 StickFigureAnim movement patterns.
 *
 * When [animated] is false (used in scrollable routine cards), it renders the crisp
 * mid-rep peak pose with zero animation overhead so lists scroll smoothly and every
 * exercise looks visibly distinct instead of repeating identical stock thumbnails.
 */
@Composable
fun BiomechanicsMotionGuide(
    anim: StickFigureAnim,
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    playing: Boolean = true,
    speedMultiplier: Float = 1f,
    showPhaseBadge: Boolean = true,
    compact: Boolean = false,
    accentColor: Color = GlassBlue
) {
    val phase = if (animated && playing) {
        val duration = (2200f / speedMultiplier.coerceIn(0.4f, 2.0f)).toInt()
        val transition = rememberInfiniteTransition(label = "bio_${anim.name}")
        val t by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = duration, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bio_phase_${anim.name}"
        )
        t
    } else {
        // Distinct recognizable keyframe pose when static or paused
        staticPoseFor(anim)
    }

    val smoothPhase = (0.5f - 0.5f * cos(phase * PI)).toFloat()
    val phaseLabel = phaseLabelFor(anim, smoothPhase)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 14.dp else 18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A232E),
                        Color(0xFF131A22)
                    )
                )
            )
            .border(1.dp, FrostedBorderSubtle, RoundedCornerShape(if (compact) 14.dp else 18.dp))
            .semantics { contentDescription = "${anim.name.lowercase().replace('_', ' ')} form diagram" }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle architectural reference grid (hidden in tiny thumbnails)
            if (!compact) {
                val gridColor = Color.White.copy(alpha = 0.05f)
                val step = (minOf(w, h) / 6f).coerceAtLeast(18f)
                var gx = step
                while (gx < w) {
                    drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                    gx += step
                }
                var gy = step
                while (gy < h) {
                    drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                    gy += step
                }
            }

            // Soft radial stage illumination behind athlete
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (compact) 0.22f else 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.52f),
                    radius = minOf(w, h) * 0.58f
                ),
                radius = minOf(w, h) * 0.58f,
                center = Offset(w * 0.5f, h * 0.52f)
            )

            // Reference floor line
            val floorY = h * 0.84f
            drawLine(
                color = Color.White.copy(alpha = if (compact) 0.20f else 0.28f),
                start = Offset(w * 0.10f, floorY),
                end = Offset(w * 0.90f, floorY),
                strokeWidth = if (compact) 1.5.dp.toPx() else 2.dp.toPx(),
                cap = StrokeCap.Round
            )

            drawMovementDiagram(
                anim = anim,
                t = smoothPhase,
                accent = accentColor,
                compact = compact
            )
        }

        if (showPhaseBadge && !compact) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x66161E26))
                    .border(1.dp, FrostedBorderSubtle, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (playing && animated) GlassEmerald else GlassPearl)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = patternTitleFor(anim),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accentColor.copy(alpha = 0.85f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = phaseLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
            }
        }
    }
}

private fun staticPoseFor(anim: StickFigureAnim): Float = when (anim) {
    StickFigureAnim.BENCH_PRESS -> 0.72f
    StickFigureAnim.CHEST_PRESS_ALT -> 0.65f
    StickFigureAnim.PUSH_UP -> 0.35f
    StickFigureAnim.DIP -> 0.28f
    StickFigureAnim.SQUAT -> 0.78f
    StickFigureAnim.SQUAT_ALT -> 0.72f
    StickFigureAnim.DEADLIFT -> 0.60f
    StickFigureAnim.OVERHEAD_PRESS -> 0.85f
    StickFigureAnim.ARNOLD_PRESS -> 0.70f
    StickFigureAnim.PULL_UP -> 0.80f
    StickFigureAnim.LAT_PULLDOWN -> 0.72f
    StickFigureAnim.ROW -> 0.75f
    StickFigureAnim.CURL -> 0.78f
    StickFigureAnim.HAMMER_CURL -> 0.65f
    StickFigureAnim.TRICEP_EXTENSION -> 0.78f
    StickFigureAnim.PLANK -> 0.50f
    StickFigureAnim.CRUNCH -> 0.76f
    StickFigureAnim.LEG_RAISE -> 0.75f
    StickFigureAnim.LUNGE -> 0.75f
    StickFigureAnim.LUNGE_ALT -> 0.70f
    StickFigureAnim.BURPEE -> 0.85f
    StickFigureAnim.JUMPING_JACK -> 0.85f
    StickFigureAnim.SPRINT -> 0.62f
    StickFigureAnim.TREADMILL -> 0.48f
    StickFigureAnim.JUMP_ROPE -> 0.65f
    StickFigureAnim.KETTLEBELL_SWING -> 0.82f
}

private fun patternTitleFor(anim: StickFigureAnim): String = when (anim) {
    StickFigureAnim.BENCH_PRESS -> "Bench Press"
    StickFigureAnim.CHEST_PRESS_ALT -> "Incline Press"
    StickFigureAnim.PUSH_UP -> "Push-Up"
    StickFigureAnim.DIP -> "Dip"
    StickFigureAnim.SQUAT -> "Back Squat"
    StickFigureAnim.SQUAT_ALT -> "Split Squat"
    StickFigureAnim.DEADLIFT -> "Deadlift"
    StickFigureAnim.OVERHEAD_PRESS -> "Overhead Press"
    StickFigureAnim.ARNOLD_PRESS -> "Arnold Press"
    StickFigureAnim.PULL_UP -> "Pull-Up"
    StickFigureAnim.LAT_PULLDOWN -> "Lat Pulldown"
    StickFigureAnim.ROW -> "Bent Row"
    StickFigureAnim.CURL -> "Barbell Curl"
    StickFigureAnim.HAMMER_CURL -> "Hammer Curl"
    StickFigureAnim.TRICEP_EXTENSION -> "Tricep Ext."
    StickFigureAnim.PLANK -> "Plank Hold"
    StickFigureAnim.CRUNCH -> "Core Crunch"
    StickFigureAnim.LEG_RAISE -> "Leg Raise"
    StickFigureAnim.LUNGE -> "Forward Lunge"
    StickFigureAnim.LUNGE_ALT -> "Rear Lunge"
    StickFigureAnim.BURPEE -> "Burpee"
    StickFigureAnim.JUMPING_JACK -> "Jumping Jack"
    StickFigureAnim.SPRINT -> "Sprint Drive"
    StickFigureAnim.TREADMILL -> "Cardio Stride"
    StickFigureAnim.JUMP_ROPE -> "Jump Rope"
    StickFigureAnim.KETTLEBELL_SWING -> "KB Swing"
}

private fun phaseLabelFor(anim: StickFigureAnim, t: Float): String = when (anim) {
    StickFigureAnim.PLANK -> "Brace Core"
    StickFigureAnim.SPRINT, StickFigureAnim.TREADMILL, StickFigureAnim.JUMP_ROPE -> "Rhythm"
    StickFigureAnim.PULL_UP, StickFigureAnim.LAT_PULLDOWN, StickFigureAnim.ROW, StickFigureAnim.CURL, StickFigureAnim.HAMMER_CURL ->
        if (t > 0.55f) "Squeeze" else "Extend"
    StickFigureAnim.SQUAT, StickFigureAnim.SQUAT_ALT, StickFigureAnim.LUNGE, StickFigureAnim.LUNGE_ALT ->
        if (t > 0.55f) "Depth" else "Drive Up"
    else -> if (t > 0.55f) "Lockout" else "Control"
}

private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t
private fun lerpPt(a: Offset, b: Offset, t: Float): Offset = Offset(lerp(a.x, b.x, t), lerp(a.y, b.y, t))

private fun DrawScope.drawMovementDiagram(
    anim: StickFigureAnim,
    t: Float,
    accent: Color,
    compact: Boolean
) {
    val u = minOf(size.width, size.height)
    val cx = size.width * 0.5f
    val floorY = size.height * 0.84f
    val limb = if (compact) (u * 0.068f).coerceAtLeast(2.2f) else (u * 0.040f).coerceAtLeast(3.5f)
    val prop = if (compact) (u * 0.048f).coerceAtLeast(1.8f) else (u * 0.028f).coerceAtLeast(2.6f)
    val headR = u * if (compact) 0.095f else 0.062f
    val bodyColor = Color(0xFFE8EEF3)
    val mutedColor = Color.White.copy(alpha = 0.28f)

    fun bone(a: Offset, b: Offset, col: Color = bodyColor, width: Float = limb) {
        drawLine(col, a, b, strokeWidth = width, cap = StrokeCap.Round)
    }

    fun joint(p: Offset, highlight: Boolean = false) {
        if (highlight) {
            drawCircle(accent.copy(alpha = 0.35f), radius = limb * 1.15f, center = p)
            drawCircle(accent, radius = limb * 0.55f, center = p)
        } else {
            drawCircle(Color(0xFF1A232E), radius = limb * 0.42f, center = p)
        }
    }

    fun head(p: Offset) {
        drawCircle(bodyColor, radius = headR, center = p)
        drawCircle(accent.copy(alpha = 0.45f), radius = headR + 1.5f, center = p, style = Stroke(width = 1.5f))
    }

    fun barbell(p: Offset, halfSpan: Float = u * 0.19f, vertical: Boolean = false) {
        val a = if (vertical) Offset(p.x, p.y - halfSpan) else Offset(p.x - halfSpan, p.y)
        val b = if (vertical) Offset(p.x, p.y + halfSpan) else Offset(p.x + halfSpan, p.y)
        drawLine(Color.White.copy(alpha = 0.72f), a, b, strokeWidth = prop, cap = StrokeCap.Round)
        val pr = u * if (compact) 0.068f else 0.048f
        if (!vertical) {
            drawRoundRect(accent, Offset(p.x - halfSpan * 0.85f - pr * 0.35f, p.y - pr), Size(pr * 0.7f, pr * 2f), CornerRadius(3f))
            drawRoundRect(accent, Offset(p.x + halfSpan * 0.85f - pr * 0.35f, p.y - pr), Size(pr * 0.7f, pr * 2f), CornerRadius(3f))
        } else {
            drawCircle(accent, radius = pr * 0.9f, center = p)
            drawCircle(Color.White.copy(alpha = 0.75f), radius = pr * 0.36f, center = p)
        }
    }

    fun dumbbell(p: Offset, r: Float = u * if (compact) 0.048f else 0.032f) {
        drawCircle(accent, radius = r, center = p)
        drawCircle(Color.White.copy(alpha = 0.7f), radius = r * 0.35f, center = p)
    }

    fun bench(y: Float, leftX: Float, rightX: Float, inclineOffset: Float = 0f) {
        drawLine(mutedColor, Offset(leftX, y - inclineOffset), Offset(rightX, y), strokeWidth = prop * 1.4f, cap = StrokeCap.Round)
        drawLine(mutedColor, Offset(leftX + u * 0.06f, y - inclineOffset * 0.75f), Offset(leftX + u * 0.06f, floorY), strokeWidth = prop, cap = StrokeCap.Round)
        drawLine(mutedColor, Offset(rightX - u * 0.06f, y), Offset(rightX - u * 0.06f, floorY), strokeWidth = prop, cap = StrokeCap.Round)
    }

    when (anim) {
        StickFigureAnim.BENCH_PRESS -> {
            val benchY = floorY - u * 0.22f
            bench(benchY, cx - u * 0.28f, cx + u * 0.26f)
            val hip = Offset(cx - u * 0.04f, benchY - u * 0.04f)
            val shoulder = Offset(cx - u * 0.20f, benchY - u * 0.05f)
            val knee = Offset(cx + u * 0.20f, benchY - u * 0.04f)
            val foot = Offset(cx + u * 0.26f, floorY)
            val barY = lerp(benchY - u * 0.16f, benchY - u * 0.44f, t)
            val elbow = Offset(shoulder.x + u * 0.04f, lerp(benchY - u * 0.04f, benchY - u * 0.24f, t))
            val hand = Offset(shoulder.x + u * 0.02f, barY)
            bone(hip, knee); bone(knee, foot); bone(hip, shoulder)
            bone(shoulder, elbow); bone(elbow, hand)
            head(Offset(shoulder.x - u * 0.10f, shoulder.y - u * 0.03f))
            barbell(hand, halfSpan = u * 0.13f, vertical = true)
            joint(shoulder, true); joint(hand, true)
        }

        StickFigureAnim.CHEST_PRESS_ALT -> {
            val benchY = floorY - u * 0.22f
            bench(benchY, cx - u * 0.26f, cx + u * 0.24f, inclineOffset = u * 0.19f)
            val hip = Offset(cx - u * 0.01f, benchY - u * 0.04f)
            val shoulder = Offset(cx - u * 0.18f, benchY - u * 0.23f)
            val knee = Offset(cx + u * 0.19f, benchY - u * 0.02f)
            val foot = Offset(cx + u * 0.24f, floorY)
            val handA = lerpPt(Offset(shoulder.x + u * 0.04f, shoulder.y - u * 0.10f), Offset(shoulder.x + u * 0.10f, shoulder.y - u * 0.34f), t)
            val handB = lerpPt(Offset(shoulder.x + u * 0.04f, shoulder.y - u * 0.10f), Offset(shoulder.x + u * 0.10f, shoulder.y - u * 0.34f), 1f - t)
            bone(hip, knee); bone(knee, foot); bone(hip, shoulder)
            bone(shoulder, handA); bone(shoulder, handB, mutedColor)
            head(Offset(shoulder.x - u * 0.08f, shoulder.y - u * 0.07f))
            dumbbell(handA); dumbbell(handB)
            joint(shoulder, true)
        }

        StickFigureAnim.PUSH_UP -> {
            val drop = lerp(u * 0.13f, u * 0.28f, t)
            val foot = Offset(cx - u * 0.30f, floorY)
            val hand = Offset(cx + u * 0.22f, floorY)
            val shoulder = Offset(cx + u * 0.18f, floorY - drop)
            val hip = Offset(cx - u * 0.06f, lerp(floorY - u * 0.12f, floorY - u * 0.24f, t))
            val elbow = Offset(lerp(cx + u * 0.12f, cx + u * 0.20f, t), floorY - drop * 0.52f)
            bone(foot, hip); bone(hip, shoulder); bone(shoulder, elbow); bone(elbow, hand)
            head(Offset(shoulder.x + u * 0.10f, shoulder.y - u * 0.04f))
            joint(shoulder, true); joint(elbow, true)
        }

        StickFigureAnim.DIP -> {
            val barY = floorY - u * 0.42f
            drawLine(mutedColor, Offset(cx - u * 0.22f, barY), Offset(cx + u * 0.22f, barY), strokeWidth = prop * 1.3f, cap = StrokeCap.Round)
            drawLine(mutedColor, Offset(cx - u * 0.20f, barY), Offset(cx - u * 0.20f, floorY), strokeWidth = prop)
            drawLine(mutedColor, Offset(cx + u * 0.20f, barY), Offset(cx + u * 0.20f, floorY), strokeWidth = prop)
            val lift = lerp(u * 0.06f, u * 0.22f, t)
            val shoulder = Offset(cx + u * 0.02f, barY - lift)
            val hand = Offset(cx, barY)
            val elbow = Offset(cx - u * 0.10f, barY - lift * 0.45f)
            val hip = Offset(cx - u * 0.08f, shoulder.y + u * 0.24f)
            val knee = Offset(cx - u * 0.02f, hip.y + u * 0.14f)
            val foot = Offset(cx - u * 0.12f, knee.y + u * 0.10f)
            bone(shoulder, hip); bone(hip, knee); bone(knee, foot)
            bone(shoulder, elbow); bone(elbow, hand)
            head(Offset(shoulder.x + u * 0.05f, shoulder.y - u * 0.10f))
            joint(shoulder, true); joint(elbow, true)
        }

        StickFigureAnim.SQUAT -> {
            val foot = Offset(cx, floorY)
            val depth = t
            val hip = Offset(lerp(cx - u * 0.03f, cx - u * 0.18f, depth), lerp(floorY - u * 0.36f, floorY - u * 0.18f, depth))
            val knee = Offset(lerp(cx + u * 0.01f, cx + u * 0.11f, depth), lerp(floorY - u * 0.19f, floorY - u * 0.16f, depth))
            val shoulder = Offset(lerp(cx + u * 0.01f, cx + u * 0.03f, depth), hip.y - u * 0.26f)
            bone(foot, knee); bone(knee, hip); bone(hip, shoulder)
            bone(shoulder, Offset(shoulder.x - u * 0.05f, shoulder.y + u * 0.06f))
            head(Offset(shoulder.x + u * 0.03f, shoulder.y - u * 0.10f))
            barbell(Offset(shoulder.x - u * 0.04f, shoulder.y - u * 0.02f), vertical = true)
            joint(hip, true); joint(knee, true)
        }

        StickFigureAnim.SQUAT_ALT -> {
            val frontFoot = Offset(cx + u * 0.13f, floorY)
            val backFoot = Offset(cx - u * 0.18f, floorY)
            val drop = t
            val hip = Offset(cx - u * 0.02f, lerp(floorY - u * 0.36f, floorY - u * 0.21f, drop))
            val fKnee = Offset(cx + u * 0.15f, lerp(floorY - u * 0.19f, floorY - u * 0.15f, drop))
            val bKnee = Offset(cx - u * 0.07f, lerp(floorY - u * 0.20f, floorY - u * 0.06f, drop))
            val shoulder = Offset(cx + u * 0.01f, hip.y - u * 0.25f)
            bone(backFoot, bKnee, mutedColor); bone(bKnee, hip, mutedColor)
            bone(frontFoot, fKnee); bone(fKnee, hip); bone(hip, shoulder)
            val hand = Offset(shoulder.x + u * 0.10f, shoulder.y + u * 0.10f)
            bone(shoulder, hand); dumbbell(hand)
            head(Offset(shoulder.x + u * 0.02f, shoulder.y - u * 0.10f))
            joint(hip, true); joint(fKnee, true)
        }

        StickFigureAnim.DEADLIFT -> {
            val foot = Offset(cx + u * 0.04f, floorY)
            val lift = t
            val hip = Offset(lerp(cx - u * 0.18f, cx - u * 0.03f, lift), lerp(floorY - u * 0.25f, floorY - u * 0.37f, lift))
            val knee = Offset(lerp(cx + u * 0.08f, cx + u * 0.03f, lift), floorY - u * 0.18f)
            val shoulder = Offset(lerp(cx + u * 0.12f, cx + u * 0.01f, lift), lerp(floorY - u * 0.41f, floorY - u * 0.62f, lift))
            val barPos = Offset(cx + u * 0.13f, lerp(floorY - u * 0.09f, floorY - u * 0.32f, lift))
            bone(foot, knee); bone(knee, hip); bone(hip, shoulder); bone(shoulder, barPos)
            head(Offset(shoulder.x + u * 0.07f, shoulder.y - u * 0.08f))
            barbell(barPos, vertical = true)
            joint(hip, true); joint(barPos, true)
        }

        StickFigureAnim.OVERHEAD_PRESS -> {
            val foot = Offset(cx, floorY)
            val hip = Offset(cx, floorY - u * 0.36f)
            val shoulder = Offset(cx, floorY - u * 0.61f)
            val hand = Offset(cx + u * 0.04f, lerp(shoulder.y - u * 0.02f, shoulder.y - u * 0.24f, t))
            val elbow = Offset(cx + u * 0.09f, lerp(shoulder.y + u * 0.12f, shoulder.y - u * 0.10f, t))
            bone(foot, hip); bone(hip, shoulder); bone(shoulder, elbow); bone(elbow, hand)
            head(Offset(shoulder.x - u * 0.01f, shoulder.y - u * 0.09f))
            barbell(hand, vertical = true)
            joint(shoulder, true); joint(hand, true)
        }

        StickFigureAnim.ARNOLD_PRESS -> {
            val benchY = floorY - u * 0.22f
            bench(benchY, cx - u * 0.18f, cx + u * 0.14f, inclineOffset = u * 0.22f)
            val hip = Offset(cx - u * 0.02f, benchY - u * 0.03f)
            val shoulder = Offset(cx - u * 0.06f, benchY - u * 0.28f)
            val knee = Offset(cx + u * 0.14f, benchY - u * 0.02f)
            val foot = Offset(cx + u * 0.18f, floorY)
            val handL = lerpPt(Offset(shoulder.x - u * 0.11f, shoulder.y + u * 0.04f), Offset(shoulder.x - u * 0.14f, shoulder.y - u * 0.22f), t)
            val handR = lerpPt(Offset(shoulder.x + u * 0.11f, shoulder.y + u * 0.04f), Offset(shoulder.x + u * 0.14f, shoulder.y - u * 0.22f), t)
            bone(hip, knee); bone(knee, foot); bone(hip, shoulder)
            bone(shoulder, handL); bone(shoulder, handR)
            dumbbell(handL); dumbbell(handR)
            head(Offset(shoulder.x, shoulder.y - u * 0.09f))
            joint(shoulder, true)
        }

        StickFigureAnim.PULL_UP -> {
            val barY = size.height * 0.18f
            drawLine(mutedColor, Offset(cx - u * 0.28f, barY), Offset(cx + u * 0.28f, barY), strokeWidth = prop * 1.4f, cap = StrokeCap.Round)
            val handL = Offset(cx - u * 0.14f, barY)
            val handR = Offset(cx + u * 0.14f, barY)
            val pull = lerp(u * 0.24f, u * 0.08f, t)
            val shoulderY = barY + pull
            val sL = Offset(cx - u * 0.09f, shoulderY)
            val sR = Offset(cx + u * 0.09f, shoulderY)
            val hip = Offset(cx, shoulderY + u * 0.24f)
            val knee = Offset(cx + u * 0.04f, hip.y + u * 0.18f)
            val foot = Offset(cx - u * 0.03f, knee.y + u * 0.14f)
            bone(handL, sL); bone(handR, sR); bone(sL, sR)
            bone(Offset(cx, shoulderY), hip); bone(hip, knee); bone(knee, foot)
            head(Offset(cx, shoulderY - u * 0.09f))
            joint(sL, true); joint(sR, true)
        }

        StickFigureAnim.LAT_PULLDOWN -> {
            val pulleyY = size.height * 0.16f
            val benchY = floorY - u * 0.22f
            drawLine(mutedColor, Offset(cx, pulleyY), Offset(cx, lerp(pulleyY + u * 0.12f, benchY - u * 0.30f, t)), strokeWidth = prop * 0.8f)
            val barY = lerp(pulleyY + u * 0.12f, benchY - u * 0.30f, t)
            barbell(Offset(cx, barY), halfSpan = u * 0.20f)
            val hip = Offset(cx, benchY)
            val shoulder = Offset(cx - u * 0.04f, benchY - u * 0.26f)
            val knee = Offset(cx + u * 0.14f, benchY)
            val foot = Offset(cx + u * 0.18f, floorY)
            bone(hip, knee); bone(knee, foot); bone(hip, shoulder)
            bone(shoulder, Offset(cx - u * 0.14f, barY))
            bone(shoulder, Offset(cx + u * 0.14f, barY))
            head(Offset(shoulder.x, shoulder.y - u * 0.09f))
            joint(shoulder, true)
        }

        StickFigureAnim.ROW -> {
            val foot = Offset(cx - u * 0.08f, floorY)
            val knee = Offset(cx - u * 0.02f, floorY - u * 0.18f)
            val hip = Offset(cx - u * 0.16f, floorY - u * 0.32f)
            val shoulder = Offset(cx + u * 0.14f, floorY - u * 0.44f)
            val bar = lerpPt(Offset(shoulder.x + u * 0.06f, shoulder.y + u * 0.24f), Offset(hip.x + u * 0.14f, hip.y + u * 0.06f), t)
            val elbow = lerpPt(Offset(shoulder.x + u * 0.04f, shoulder.y + u * 0.12f), Offset(shoulder.x - u * 0.10f, shoulder.y - u * 0.02f), t)
            bone(foot, knee); bone(knee, hip); bone(hip, shoulder)
            bone(shoulder, elbow); bone(elbow, bar)
            head(Offset(shoulder.x + u * 0.09f, shoulder.y - u * 0.06f))
            barbell(bar, vertical = true)
            joint(elbow, true); joint(shoulder, true)
        }

        StickFigureAnim.CURL -> {
            val foot = Offset(cx, floorY)
            val hip = Offset(cx, floorY - u * 0.35f)
            val shoulder = Offset(cx, floorY - u * 0.60f)
            val elbow = Offset(cx + u * 0.03f, shoulder.y + u * 0.17f)
            val angle = lerp(PI.toFloat() * 0.52f, -PI.toFloat() * 0.32f, t)
            val forearm = u * 0.18f
            val hand = Offset(elbow.x + cos(angle) * forearm, elbow.y + sin(angle) * forearm)
            bone(foot, hip); bone(hip, shoulder); bone(shoulder, elbow); bone(elbow, hand)
            head(Offset(shoulder.x, shoulder.y - u * 0.09f))
            barbell(hand, vertical = true)
            joint(elbow, true); joint(hand, true)
        }

        StickFigureAnim.HAMMER_CURL -> {
            val foot = Offset(cx, floorY)
            val hip = Offset(cx, floorY - u * 0.35f)
            val shoulder = Offset(cx, floorY - u * 0.60f)
            val elbow = Offset(cx, shoulder.y + u * 0.17f)
            val fLen = u * 0.17f
            val a1 = lerp(PI.toFloat() * 0.50f, -PI.toFloat() * 0.30f, t)
            val a2 = lerp(PI.toFloat() * 0.50f, -PI.toFloat() * 0.30f, 1f - t)
            val h1 = Offset(elbow.x + cos(a1) * fLen, elbow.y + sin(a1) * fLen)
            val h2 = Offset(elbow.x + cos(a2) * fLen, elbow.y + sin(a2) * fLen)
            bone(foot, hip); bone(hip, shoulder)
            bone(shoulder, elbow); bone(elbow, h2, mutedColor); dumbbell(h2)
            bone(elbow, h1); dumbbell(h1)
            head(Offset(shoulder.x, shoulder.y - u * 0.09f))
            joint(elbow, true)
        }

        StickFigureAnim.TRICEP_EXTENSION -> {
            val foot = Offset(cx, floorY)
            val hip = Offset(cx, floorY - u * 0.35f)
            val shoulder = Offset(cx, floorY - u * 0.60f)
            val elbow = Offset(cx + u * 0.03f, shoulder.y - u * 0.15f)
            val angle = lerp(PI.toFloat() * 0.78f, -PI.toFloat() * 0.42f, t)
            val hand = Offset(elbow.x + cos(angle) * u * 0.16f, elbow.y + sin(angle) * u * 0.16f)
            bone(foot, hip); bone(hip, shoulder); bone(shoulder, elbow); bone(elbow, hand)
            head(Offset(shoulder.x + u * 0.01f, shoulder.y - u * 0.08f))
            dumbbell(hand)
            joint(elbow, true); joint(hand, true)
        }

        StickFigureAnim.PLANK -> {
            val foot = Offset(cx - u * 0.32f, floorY)
            val elbow = Offset(cx + u * 0.22f, floorY)
            val shoulder = Offset(cx + u * 0.20f, floorY - u * 0.15f)
            val breath = lerp(0f, u * 0.018f, t)
            val hip = Offset(cx - u * 0.06f, floorY - u * 0.14f - breath)
            val hand = Offset(cx + u * 0.31f, floorY)
            bone(foot, hip); bone(hip, shoulder); bone(shoulder, elbow); bone(elbow, hand)
            head(Offset(shoulder.x + u * 0.10f, shoulder.y - u * 0.02f))
            joint(hip, true); joint(shoulder, true)
        }

        StickFigureAnim.CRUNCH -> {
            val hip = Offset(cx - u * 0.06f, floorY - u * 0.04f)
            val knee = Offset(cx + u * 0.14f, floorY - u * 0.20f)
            val foot = Offset(cx + u * 0.26f, floorY)
            val curl = lerp(0.12f, 0.85f, t)
            val shoulder = Offset(hip.x - cos(curl) * u * 0.24f, hip.y - sin(curl) * u * 0.24f)
            bone(foot, knee); bone(knee, hip); bone(hip, shoulder)
            bone(shoulder, Offset(shoulder.x + u * 0.08f, shoulder.y - u * 0.06f))
            head(Offset(shoulder.x - u * 0.06f, shoulder.y - u * 0.07f))
            joint(hip, true); joint(shoulder, true)
        }

        StickFigureAnim.LEG_RAISE -> {
            val shoulder = Offset(cx - u * 0.24f, floorY - u * 0.05f)
            val hip = Offset(cx - u * 0.02f, floorY - u * 0.04f)
            val angle = lerp(0.08f, 1.38f, t)
            val foot = Offset(hip.x + cos(angle) * u * 0.34f, hip.y - sin(angle) * u * 0.34f)
            bone(shoulder, hip); bone(hip, foot)
            head(Offset(shoulder.x - u * 0.09f, shoulder.y - u * 0.02f))
            joint(hip, true); joint(foot, true)
        }

        StickFigureAnim.LUNGE -> {
            val drop = t
            val hip = Offset(cx - u * 0.02f, lerp(floorY - u * 0.36f, floorY - u * 0.21f, drop))
            val frontFoot = Offset(cx + u * 0.20f, floorY)
            val frontKnee = Offset(cx + u * 0.20f, lerp(floorY - u * 0.19f, floorY - u * 0.17f, drop))
            val backFoot = Offset(cx - u * 0.22f, floorY)
            val backKnee = Offset(cx - u * 0.08f, lerp(floorY - u * 0.19f, floorY - u * 0.05f, drop))
            val shoulder = Offset(cx - u * 0.01f, hip.y - u * 0.25f)
            bone(backFoot, backKnee, mutedColor); bone(backKnee, hip, mutedColor)
            bone(frontFoot, frontKnee); bone(frontKnee, hip); bone(hip, shoulder)
            val hand = Offset(shoulder.x + u * 0.03f, shoulder.y + u * 0.22f)
            bone(shoulder, hand); dumbbell(hand)
            head(Offset(shoulder.x + u * 0.01f, shoulder.y - u * 0.09f))
            joint(frontKnee, true); joint(hip, true)
        }

        StickFigureAnim.LUNGE_ALT -> {
            val boxTop = floorY - u * 0.16f
            drawRoundRect(mutedColor, Offset(cx - u * 0.32f, boxTop), Size(u * 0.14f, u * 0.16f), CornerRadius(4f))
            val drop = t
            val backFoot = Offset(cx - u * 0.22f, boxTop)
            val backKnee = Offset(cx - u * 0.10f, lerp(floorY - u * 0.21f, floorY - u * 0.07f, drop))
            val hip = Offset(cx + u * 0.02f, lerp(floorY - u * 0.35f, floorY - u * 0.20f, drop))
            val frontFoot = Offset(cx + u * 0.22f, floorY)
            val frontKnee = Offset(cx + u * 0.22f, lerp(floorY - u * 0.19f, floorY - u * 0.15f, drop))
            val shoulder = Offset(cx + u * 0.04f, hip.y - u * 0.25f)
            bone(backFoot, backKnee, mutedColor); bone(backKnee, hip, mutedColor)
            bone(frontFoot, frontKnee); bone(frontKnee, hip); bone(hip, shoulder)
            head(Offset(shoulder.x + u * 0.02f, shoulder.y - u * 0.09f))
            joint(frontKnee, true)
        }

        StickFigureAnim.BURPEE -> {
            val jump = (t - 0.55f).coerceAtLeast(0f) / 0.45f
            val baseOffset = jump * u * 0.14f
            if (t < 0.45f) {
                val foot = Offset(cx - u * 0.28f, floorY)
                val hand = Offset(cx + u * 0.20f, floorY)
                val hip = Offset(cx - u * 0.04f, floorY - u * 0.14f)
                val shoulder = Offset(cx + u * 0.16f, floorY - u * 0.19f)
                bone(foot, hip); bone(hip, shoulder); bone(shoulder, hand)
                head(Offset(shoulder.x + u * 0.09f, shoulder.y - u * 0.04f))
                joint(hip, true)
            } else {
                val foot = Offset(cx, floorY - baseOffset)
                val hip = Offset(cx, foot.y - u * 0.32f)
                val shoulder = Offset(cx, hip.y - u * 0.24f)
                val hand = Offset(cx + u * 0.04f, shoulder.y - u * 0.22f)
                bone(foot, hip); bone(hip, shoulder); bone(shoulder, hand)
                head(Offset(shoulder.x, shoulder.y - u * 0.09f))
                joint(hand, true)
            }
        }

        StickFigureAnim.JUMPING_JACK -> {
            val spread = t
            val hip = Offset(cx, floorY - u * 0.34f - spread * u * 0.05f)
            val shoulder = Offset(cx, hip.y - u * 0.24f)
            val footSpread = lerp(u * 0.04f, u * 0.20f, spread)
            val handY = lerp(shoulder.y + u * 0.22f, shoulder.y - u * 0.20f, spread)
            val handX = lerp(u * 0.08f, u * 0.22f, spread)
            bone(hip, Offset(cx - footSpread, floorY))
            bone(hip, Offset(cx + footSpread, floorY))
            bone(hip, shoulder)
            bone(shoulder, Offset(cx - handX, handY))
            bone(shoulder, Offset(cx + handX, handY))
            head(Offset(shoulder.x, shoulder.y - u * 0.09f))
            joint(Offset(cx - handX, handY), true); joint(Offset(cx + handX, handY), true)
        }

        StickFigureAnim.SPRINT -> {
            val stride = (t * 2f - 1f)
            val hip = Offset(cx, floorY - u * 0.35f)
            val shoulder = Offset(cx + u * 0.09f, hip.y - u * 0.24f)
            val fKnee = Offset(cx + u * 0.16f * stride, hip.y + u * 0.16f - kotlin.math.abs(stride) * u * 0.06f)
            val fFoot = Offset(fKnee.x - u * 0.06f * stride, floorY - (if (stride > 0) u * 0.05f else 0f))
            val bKnee = Offset(cx - u * 0.16f * stride, hip.y + u * 0.16f)
            val bFoot = Offset(bKnee.x + u * 0.05f * stride, floorY - (if (stride < 0) u * 0.06f else 0f))
            bone(hip, bKnee, mutedColor); bone(bKnee, bFoot, mutedColor)
            bone(hip, fKnee); bone(fKnee, fFoot); bone(hip, shoulder)
            bone(shoulder, Offset(shoulder.x - u * 0.13f * stride, shoulder.y + u * 0.12f))
            head(Offset(shoulder.x + u * 0.04f, shoulder.y - u * 0.09f))
            joint(fKnee, true)
        }

        StickFigureAnim.TREADMILL -> {
            // Slanted treadmill deck
            drawLine(mutedColor, Offset(cx - u * 0.28f, floorY - u * 0.02f), Offset(cx + u * 0.28f, floorY - u * 0.08f), strokeWidth = prop * 1.6f, cap = StrokeCap.Round)
            drawLine(mutedColor, Offset(cx + u * 0.22f, floorY - u * 0.08f), Offset(cx + u * 0.16f, floorY - u * 0.42f), strokeWidth = prop)
            val stride = (t * 2f - 1f)
            val hip = Offset(cx - u * 0.02f, floorY - u * 0.37f)
            val shoulder = Offset(cx + u * 0.02f, hip.y - u * 0.23f)
            bone(hip, Offset(cx + u * 0.13f * stride, floorY - u * 0.05f))
            bone(hip, Offset(cx - u * 0.13f * stride, floorY - u * 0.05f), mutedColor)
            bone(hip, shoulder); bone(shoulder, Offset(cx + u * 0.16f, floorY - u * 0.40f))
            head(Offset(shoulder.x + u * 0.02f, shoulder.y - u * 0.09f))
            joint(hip, true)
        }

        StickFigureAnim.JUMP_ROPE -> {
            val bounce = sin(t * PI.toDouble()).toFloat() * u * 0.09f
            val hip = Offset(cx, floorY - u * 0.34f - bounce)
            val shoulder = Offset(cx, hip.y - u * 0.23f)
            val wL = Offset(cx - u * 0.15f, hip.y + u * 0.02f)
            val wR = Offset(cx + u * 0.15f, hip.y + u * 0.02f)
            // Arc rope path
            drawArc(
                color = accent.copy(alpha = 0.72f),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - u * 0.22f, lerp(size.height * 0.16f, floorY - u * 0.30f, t)),
                size = Size(u * 0.44f, u * 0.32f),
                style = Stroke(width = prop * 0.85f)
            )
            bone(Offset(cx - u * 0.04f, floorY - bounce), hip)
            bone(Offset(cx + u * 0.04f, floorY - bounce), hip)
            bone(hip, shoulder); bone(shoulder, wL); bone(shoulder, wR)
            head(Offset(shoulder.x, shoulder.y - u * 0.09f))
            joint(wL, true); joint(wR, true)
        }

        StickFigureAnim.KETTLEBELL_SWING -> {
            val swing = t
            val foot = Offset(cx - u * 0.04f, floorY)
            val hip = Offset(lerp(cx - u * 0.16f, cx - u * 0.02f, swing), lerp(floorY - u * 0.30f, floorY - u * 0.36f, swing))
            val shoulder = Offset(lerp(cx + u * 0.06f, cx - u * 0.02f, swing), lerp(floorY - u * 0.47f, floorY - u * 0.60f, swing))
            val kbAngle = lerp(PI.toFloat() * 0.78f, 0f, swing)
            val kb = Offset(shoulder.x + cos(kbAngle) * u * 0.26f, shoulder.y + sin(kbAngle) * u * 0.26f)
            bone(foot, hip); bone(hip, shoulder); bone(shoulder, kb)
            head(Offset(shoulder.x + u * 0.03f, shoulder.y - u * 0.09f))
            drawCircle(accent, radius = u * if (compact) 0.068f else 0.046f, center = kb)
            joint(hip, true); joint(kb, true)
        }
    }
}
