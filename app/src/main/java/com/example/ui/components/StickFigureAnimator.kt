package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.StickFigureAnim
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronOutline
import com.example.ui.theme.IronSurfaceContainer
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.SteelCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StickFigureGuide(
    anim: StickFigureAnim,
    modifier: Modifier = Modifier,
    playing: Boolean = true,
    speedMultiplier: Float = 1f,
    showPhaseBadge: Boolean = true,
    accentColor: Color = NeonVolt
) {
    val cycleMs = (2200f / speedMultiplier.coerceIn(0.4f, 2f)).toInt()
    val transition = rememberInfiniteTransition(label = "stick_anim")
    val rawPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val t = if (playing) rawPhase else 0.5f
    // Smooth cosine wave 0 -> 1 -> 0
    val wave = (1f - cos(t * 2f * PI.toFloat())) * 0.5f
    val phaseLabel = when {
        !playing -> "PAUSED"
        t < 0.15f || t > 0.85f -> "START"
        t < 0.48f -> "DRIVE"
        t < 0.58f -> "HOLD"
        else -> "CONTROL"
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.08f),
                        IronSurfaceContainer,
                        IronObsidian
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle floor line & grid ticks
            val floorY = size.height * 0.86f
            drawLine(
                color = IronOutline.copy(alpha = 0.7f),
                start = Offset(size.width * 0.1f, floorY),
                end = Offset(size.width * 0.9f, floorY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Subtle center guide line
            drawLine(
                color = IronOutline.copy(alpha = 0.25f),
                start = Offset(size.width * 0.5f, size.height * 0.12f),
                end = Offset(size.width * 0.5f, floorY),
                strokeWidth = 1.dp.toPx()
            )
            drawExerciseFrame(anim, wave, t, accentColor, floorY)
        }

        if (showPhaseBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(IronObsidian.copy(alpha = 0.78f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = phaseLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor
                )
            }
        }
    }
}

private fun DrawScope.drawJoint(pos: Offset, radius: Float, color: Color) {
    drawCircle(color = color.copy(alpha = 0.28f), radius = radius * 1.9f, center = pos)
    drawCircle(color = color, radius = radius, center = pos)
}

private fun DrawScope.drawBone(a: Offset, b: Offset, stroke: Float, color: Color) {
    drawLine(color = color, start = a, end = b, strokeWidth = stroke, cap = StrokeCap.Round)
}

private fun DrawScope.drawBarbell(center: Offset, halfWidth: Float, plateRadius: Float, accent: Color) {
    drawLine(
        color = Color(0xFFBDC8D2),
        start = Offset(center.x - halfWidth, center.y),
        end = Offset(center.x + halfWidth, center.y),
        strokeWidth = 4.dp.toPx(),
        cap = StrokeCap.Round
    )
    val leftPlate = Offset(center.x - halfWidth * 0.78f, center.y)
    val rightPlate = Offset(center.x + halfWidth * 0.78f, center.y)
    drawLine(
        color = accent,
        start = Offset(leftPlate.x, leftPlate.y - plateRadius),
        end = Offset(leftPlate.x, leftPlate.y + plateRadius),
        strokeWidth = 6.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = accent,
        start = Offset(rightPlate.x, rightPlate.y - plateRadius),
        end = Offset(rightPlate.x, rightPlate.y + plateRadius),
        strokeWidth = 6.dp.toPx(),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawExerciseFrame(
    anim: StickFigureAnim,
    wave: Float,
    t: Float,
    accent: Color,
    floorY: Float
) {
    val cx = size.width * 0.5f
    val u = minOf(size.width, size.height) * 0.01f // 1% unit
    val bodyColor = Color(0xFFE6EDF3)
    val stroke = (u * 3.8f).coerceAtLeast(3f)
    val headR = u * 7.2f
    val jointR = u * 2.2f

    when (anim) {
        StickFigureAnim.SQUAT -> {
            val drop = wave * u * 18f
            val hip = Offset(cx - wave * u * 7f, floorY - u * 35f + drop)
            val knee = Offset(cx + wave * u * 11f, floorY - u * 19f + drop * 0.35f)
            val ankle = Offset(cx, floorY)
            val shoulder = Offset(cx + wave * u * 4f, hip.y - u * 24f + wave * u * 3f)
            val head = Offset(shoulder.x + u * 2f, shoulder.y - headR * 1.45f)
            val barPos = Offset(shoulder.x - u * 1f, shoulder.y + u * 1f)
            drawBarbell(barPos, u * 22f, u * 7f, accent)
            drawBone(hip, knee, stroke, bodyColor)
            drawBone(knee, ankle, stroke, bodyColor)
            drawBone(hip, shoulder, stroke, bodyColor)
            drawBone(shoulder, Offset(shoulder.x + u * 5f, shoulder.y + u * 10f), stroke * 0.85f, bodyColor)
            drawBone(Offset(shoulder.x + u * 5f, shoulder.y + u * 10f), barPos, stroke * 0.85f, bodyColor)
            drawCircle(bodyColor, headR, head, style = Stroke(stroke * 0.85f))
            drawJoint(hip, jointR, accent)
            drawJoint(knee, jointR, accent)
        }

        StickFigureAnim.DEADLIFT -> {
            val bend = 1f - wave
            val ankle = Offset(cx, floorY)
            val knee = Offset(cx + bend * u * 6f, floorY - u * 18f)
            val hip = Offset(cx - bend * u * 14f, floorY - u * 35f + bend * u * 10f)
            val shoulder = Offset(hip.x + bend * u * 22f, hip.y - u * 24f + bend * u * 12f)
            val head = Offset(shoulder.x + bend * u * 6f, shoulder.y - headR * 1.4f + bend * u * 4f)
            val hand = Offset(shoulder.x + u * 4f, floorY - u * 9f - wave * u * 21f)
            drawBone(ankle, knee, stroke, bodyColor)
            drawBone(knee, hip, stroke, bodyColor)
            drawBone(hip, shoulder, stroke, accent)
            drawBone(shoulder, hand, stroke * 0.85f, bodyColor)
            drawBarbell(hand, u * 22f, u * 8.5f, accent)
            drawCircle(bodyColor, headR, head, style = Stroke(stroke * 0.85f))
            drawJoint(hip, jointR, accent)
            drawJoint(shoulder, jointR, bodyColor)
        }

        StickFigureAnim.BENCH_PRESS -> {
            // Flat bench
            val benchY = floorY - u * 16f
            drawLine(IronOutline, Offset(cx - u * 26f, benchY), Offset(cx + u * 18f, benchY), u * 3.5f, StrokeCap.Round)
            drawLine(IronOutline, Offset(cx - u * 18f, benchY), Offset(cx - u * 18f, floorY), u * 2.5f, StrokeCap.Round)
            drawLine(IronOutline, Offset(cx + u * 12f, benchY), Offset(cx + u * 12f, floorY), u * 2.5f, StrokeCap.Round)
            val shoulder = Offset(cx - u * 12f, benchY - u * 4f)
            val hip = Offset(cx + u * 12f, benchY - u * 4f)
            val knee = Offset(cx + u * 23f, benchY + u * 1f)
            val foot = Offset(cx + u * 26f, floorY)
            val head = Offset(shoulder.x - u * 9f, shoulder.y - u * 2f)
            val elbow = Offset(shoulder.x - u * 3f, shoulder.y - u * 9f - wave * u * 7f)
            val hand = Offset(shoulder.x - u * 1f, shoulder.y - u * 7f - wave * u * 22f)
            drawBone(shoulder, hip, stroke, bodyColor)
            drawBone(hip, knee, stroke, bodyColor)
            drawBone(knee, foot, stroke, bodyColor)
            drawBone(shoulder, elbow, stroke * 0.9f, accent)
            drawBone(elbow, hand, stroke * 0.9f, accent)
            drawBarbell(hand, u * 18f, u * 6.5f, accent)
            drawCircle(bodyColor, headR * 0.9f, head, style = Stroke(stroke * 0.8f))
            drawJoint(hand, jointR, accent)
        }

        StickFigureAnim.PUSH_UP -> {
            val lift = wave * u * 13f
            val foot = Offset(cx + u * 28f, floorY - u * 2f)
            val hand = Offset(cx - u * 19f, floorY - u * 2f)
            val shoulder = Offset(cx - u * 16f, floorY - u * 9f - lift)
            val hip = Offset(cx + u * 7f, floorY - u * 7f - lift * 0.55f)
            val elbow = Offset(shoulder.x + (1f - wave) * u * 7f, (shoulder.y + hand.y) * 0.5f - u * 2f)
            val head = Offset(shoulder.x - u * 9f, shoulder.y - u * 5f)
            drawBone(foot, hip, stroke, bodyColor)
            drawBone(hip, shoulder, stroke, accent)
            drawBone(shoulder, elbow, stroke * 0.85f, bodyColor)
            drawBone(elbow, hand, stroke * 0.85f, bodyColor)
            drawCircle(bodyColor, headR * 0.9f, head, style = Stroke(stroke * 0.8f))
            drawJoint(shoulder, jointR, accent)
        }

        StickFigureAnim.OVERHEAD_PRESS -> {
            val press = wave * u * 22f
            val hip = Offset(cx, floorY - u * 35f)
            val shoulder = Offset(cx, floorY - u * 58f)
            val head = Offset(cx, shoulder.y - headR * 1.45f)
            val hand = Offset(cx, shoulder.y - u * 4f - press)
            val elbow = Offset(cx - u * 7f, shoulder.y + u * 2f - press * 0.65f)
            drawBone(Offset(cx - u * 7f, floorY), hip, stroke, bodyColor)
            drawBone(Offset(cx + u * 7f, floorY), hip, stroke, bodyColor)
            drawBone(hip, shoulder, stroke, bodyColor)
            drawBone(shoulder, elbow, stroke * 0.85f, accent)
            drawBone(elbow, hand, stroke * 0.85f, accent)
            drawBarbell(hand, u * 21f, u * 6.5f, accent)
            drawCircle(bodyColor, headR, head, style = Stroke(stroke * 0.85f))
            drawJoint(hand, jointR, accent)
        }

        StickFigureAnim.PULL_UP -> {
            val barY = size.height * 0.16f
            drawLine(IronOutline, Offset(cx - u * 28f, barY), Offset(cx + u * 28f, barY), u * 3.5f, StrokeCap.Round)
            val lift = wave * u * 18f
            val head = Offset(cx, barY + u * 22f - lift)
            val shoulder = Offset(cx, head.y + headR * 1.45f)
            val hip = Offset(cx, shoulder.y + u * 21f)
            val knee = Offset(cx + u * 2f, hip.y + u * 15f)
            val ankle = Offset(cx - u * 2f, knee.y + u * 13f)
            val lHand = Offset(cx - u * 13f, barY)
            val rHand = Offset(cx + u * 13f, barY)
            val lElbow = Offset(cx - u * 18f + wave * u * 2f, (lHand.y + shoulder.y) * 0.5f + wave * u * 5f)
            val rElbow = Offset(cx + u * 18f - wave * u * 2f, (rHand.y + shoulder.y) * 0.5f + wave * u * 5f)
            drawBone(shoulder, hip, stroke, bodyColor)
            drawBone(hip, knee, stroke, bodyColor)
            drawBone(knee, ankle, stroke, bodyColor)
            drawBone(shoulder, lElbow, stroke * 0.85f, accent)
            drawBone(lElbow, lHand, stroke * 0.85f, accent)
            drawBone(shoulder, rElbow, stroke * 0.85f, accent)
            drawBone(rElbow, rHand, stroke * 0.85f, accent)
            drawCircle(bodyColor, headR, head, style = Stroke(stroke * 0.85f))
            drawJoint(lElbow, jointR, accent)
            drawJoint(rElbow, jointR, accent)
        }

        StickFigureAnim.ROW -> {
            val ankle = Offset(cx - u * 6f, floorY)
            val knee = Offset(cx + u * 1f, floorY - u * 18f)
            val hip = Offset(cx - u * 10f, floorY - u * 35f)
            val shoulder = Offset(cx + u * 12f, floorY - u * 47f)
            val head = Offset(shoulder.x + u * 8f, shoulder.y - u * 5f)
            val elbow = Offset(shoulder.x - u * 5f - wave * u * 5f, shoulder.y + u * 9f - wave * u * 8f)
            val hand = Offset(shoulder.x + u * 2f, shoulder.y + u * 24f - wave * u * 16f)
            drawBone(ankle, knee, stroke, bodyColor)
            drawBone(knee, hip, stroke, bodyColor)
            drawBone(hip, shoulder, stroke, accent)
            drawBone(shoulder, elbow, stroke * 0.85f, bodyColor)
            drawBone(elbow, hand, stroke * 0.85f, bodyColor)
            drawBarbell(hand, u * 19f, u * 6.5f, accent)
            drawCircle(bodyColor, headR * 0.9f, head, style = Stroke(stroke * 0.8f))
            drawJoint(hand, jointR, accent)
        }

        StickFigureAnim.CURL -> {
            val hip = Offset(cx, floorY - u * 35f)
            val shoulder = Offset(cx, floorY - u * 58f)
            val head = Offset(cx, shoulder.y - headR * 1.45f)
            val elbow = Offset(cx + u * 2f, shoulder.y + u * 18f)
            val angle = -PI.toFloat() * 0.45f + wave * (PI.toFloat() * 0.82f)
            val forearmLen = u * 16f
            val hand = Offset(elbow.x + cos(angle) * forearmLen, elbow.y - sin(angle) * forearmLen)
            drawBone(Offset(cx - u * 6f, floorY), hip, stroke, bodyColor)
            drawBone(Offset(cx + u * 6f, floorY), hip, stroke, bodyColor)
            drawBone(hip, shoulder, stroke, bodyColor)
            drawBone(shoulder, elbow, stroke * 0.85f, bodyColor)
            drawBone(elbow, hand, stroke * 0.9f, accent)
            drawCircle(accent, u * 3.8f, hand)
            drawCircle(bodyColor, headR, head, style = Stroke(stroke * 0.85f))
            drawJoint(elbow, jointR, accent)
        }

        StickFigureAnim.PLANK -> {
            val subtle = sin(t * 2f * PI.toFloat()) * u * 1.2f
            val foot = Offset(cx + u * 29f, floorY - u * 2f)
            val hip = Offset(cx + u * 4f, floorY - u * 15f + subtle)
            val shoulder = Offset(cx - u * 19f, floorY - u * 16f + subtle * 0.5f)
            val elbow = Offset(cx - u * 19f, floorY - u * 2f)
            val hand = Offset(cx - u * 28f, floorY - u * 2f)
            val head = Offset(shoulder.x - u * 9f, shoulder.y - u * 4f)
            drawBone(foot, hip, stroke, bodyColor)
            drawBone(hip, shoulder, stroke, accent)
            drawBone(shoulder, elbow, stroke * 0.85f, bodyColor)
            drawBone(elbow, hand, stroke * 0.85f, bodyColor)
            drawCircle(bodyColor, headR * 0.85f, head, style = Stroke(stroke * 0.8f))
            drawJoint(hip, jointR, accent)
            drawJoint(shoulder, jointR, SteelCyan)
        }

        StickFigureAnim.CRUNCH -> {
            val hip = Offset(cx + u * 2f, floorY - u * 4f)
            val knee = Offset(cx + u * 17f, floorY - u * 17f)
            val foot = Offset(cx + u * 28f, floorY - u * 2f)
            val lift = wave * u * 14f
            val shoulder = Offset(cx - u * 18f + wave * u * 9f, floorY - u * 5f - lift)
            val head = Offset(shoulder.x - u * 7f + wave * u * 4f, shoulder.y - u * 6f)
            drawBone(foot, knee, stroke, bodyColor)
            drawBone(knee, hip, stroke, bodyColor)
            drawBone(hip, shoulder, stroke, accent)
            drawBone(shoulder, Offset(head.x + u * 2f, head.y + u * 2f), stroke * 0.75f, bodyColor)
            drawCircle(bodyColor, headR * 0.85f, head, style = Stroke(stroke * 0.8f))
            drawJoint(hip, jointR, accent)
        }

        StickFigureAnim.LEG_RAISE -> {
            val barY = size.height * 0.14f
            drawLine(IronOutline, Offset(cx - u * 22f, barY), Offset(cx + u * 22f, barY), u * 3f, StrokeCap.Round)
            val shoulder = Offset(cx, barY + u * 22f)
            val head = Offset(cx, shoulder.y - u * 9f)
            val hip = Offset(cx, shoulder.y + u * 21f)
            val legAngle = (wave * 95f) * PI.toFloat() / 180f
            val knee = Offset(hip.x + sin(legAngle) * u * 18f, hip.y + cos(legAngle) * u * 18f)
            val ankle = Offset(knee.x + sin(legAngle + 0.08f) * u * 16f, knee.y + cos(legAngle + 0.08f) * u * 16f)
            drawBone(Offset(cx - u * 7f, barY), shoulder, stroke * 0.8f, bodyColor)
            drawBone(Offset(cx + u * 7f, barY), shoulder, stroke * 0.8f, bodyColor)
            drawBone(shoulder, hip, stroke, bodyColor)
            drawBone(hip, knee, stroke, accent)
            drawBone(knee, ankle, stroke, accent)
            drawCircle(bodyColor, headR * 0.85f, head, style = Stroke(stroke * 0.8f))
            drawJoint(hip, jointR, accent)
        }

        StickFigureAnim.LUNGE -> {
            val drop = wave * u * 12f
            val hip = Offset(cx, floorY - u * 33f + drop)
            val shoulder = Offset(cx + u * 2f, hip.y - u * 23f)
            val head = Offset(shoulder.x, shoulder.y - headR * 1.45f)
            val fKnee = Offset(cx + u * 15f, floorY - u * 18f + drop * 0.3f)
            val fFoot = Offset(cx + u * 19f, floorY)
            val bKnee = Offset(cx - u * 11f, floorY - u * 15f + drop * 0.8f)
            val bFoot = Offset(cx - u * 22f, floorY - u * 2f)
            drawBone(hip, fKnee, stroke, accent)
            drawBone(fKnee, fFoot, stroke, accent)
            drawBone(hip, bKnee, stroke, bodyColor)
            drawBone(bKnee, bFoot, stroke, bodyColor)
            drawBone(hip, shoulder, stroke, bodyColor)
            drawBone(shoulder, Offset(shoulder.x, shoulder.y + u * 19f), stroke * 0.8f, bodyColor)
            drawCircle(accent, u * 3.2f, Offset(shoulder.x, shoulder.y + u * 19f))
            drawCircle(bodyColor, headR, head, style = Stroke(stroke * 0.85f))
            drawJoint(fKnee, jointR, accent)
        }

        StickFigureAnim.BURPEE -> {
            val jump = wave * u * 16f
            val hip = Offset(cx, floorY - u * 33f - jump + (if (t in 0.25f..0.65f) u * 22f else 0f))
            val crouch = t in 0.25f..0.65f
            if (crouch) {
                val foot = Offset(cx + u * 25f, floorY - u * 2f)
                val shoulder = Offset(cx - u * 16f, floorY - u * 12f)
                val hand = Offset(cx - u * 19f, floorY - u * 2f)
                drawBone(foot, hip, stroke, bodyColor)
                drawBone(hip, shoulder, stroke, accent)
                drawBone(shoulder, hand, stroke * 0.85f, bodyColor)
                drawCircle(bodyColor, headR * 0.85f, Offset(shoulder.x - u * 8f, shoulder.y - u * 5f), style = Stroke(stroke * 0.8f))
            } else {
                val shoulder = Offset(cx, hip.y - u * 22f)
                val head = Offset(cx, shoulder.y - headR * 1.4f)
                val footY = (floorY - jump * 0.65f).coerceAtMost(floorY)
                drawBone(Offset(cx - u * 6f, footY), hip, stroke, bodyColor)
                drawBone(Offset(cx + u * 6f, footY), hip, stroke, bodyColor)
                drawBone(hip, shoulder, stroke, accent)
                drawBone(shoulder, Offset(cx - u * 10f, shoulder.y - u * 14f), stroke * 0.8f, bodyColor)
                drawBone(shoulder, Offset(cx + u * 10f, shoulder.y - u * 14f), stroke * 0.8f, bodyColor)
                drawCircle(bodyColor, headR, head, style = Stroke(stroke * 0.85f))
            }
        }

        StickFigureAnim.JUMPING_JACK -> {
            val spread = wave * u * 15f
            val lift = wave * u * 6f
            val hip = Offset(cx, floorY - u * 35f - lift)
            val shoulder = Offset(cx, hip.y - u * 22f)
            val head = Offset(cx, shoulder.y - headR * 1.45f)
            val armY = shoulder.y + u * 16f - wave * u * 32f
            val armX = u * 9f + wave * u * 11f
            drawBone(Offset(cx - u * 4f - spread, floorY - lift), hip, stroke, bodyColor)
            drawBone(Offset(cx + u * 4f + spread, floorY - lift), hip, stroke, bodyColor)
            drawBone(hip, shoulder, stroke, bodyColor)
            drawBone(shoulder, Offset(cx - armX, armY), stroke * 0.85f, accent)
            drawBone(shoulder, Offset(cx + armX, armY), stroke * 0.85f, accent)
            drawCircle(bodyColor, headR, head, style = Stroke(stroke * 0.85f))
        }

        StickFigureAnim.SPRINT -> {
            val swing = sin(t * 2f * PI.toFloat())
            val hip = Offset(cx, floorY - u * 36f - kotlin.math.abs(swing) * u * 3f)
            val shoulder = Offset(cx + u * 7f, hip.y - u * 21f)
            val head = Offset(shoulder.x + u * 3f, shoulder.y - headR * 1.35f)
            val fKnee = Offset(cx + swing * u * 15f, hip.y + u * 15f)
            val fFoot = Offset(fKnee.x - swing * u * 6f, floorY - kotlin.math.max(0f, swing) * u * 8f)
            val bKnee = Offset(cx - swing * u * 15f, hip.y + u * 15f)
            val bFoot = Offset(bKnee.x + swing * u * 6f, floorY - kotlin.math.max(0f, -swing) * u * 8f)
            drawBone(hip, fKnee, stroke, accent)
            drawBone(fKnee, fFoot, stroke, accent)
            drawBone(hip, bKnee, stroke, bodyColor)
            drawBone(bKnee, bFoot, stroke, bodyColor)
            drawBone(hip, shoulder, stroke, bodyColor)
            drawBone(shoulder, Offset(shoulder.x - swing * u * 12f, shoulder.y + u * 10f), stroke * 0.8f, SteelCyan)
            drawBone(shoulder, Offset(shoulder.x + swing * u * 12f, shoulder.y + u * 10f), stroke * 0.8f, bodyColor)
            drawCircle(bodyColor, headR * 0.9f, head, style = Stroke(stroke * 0.8f))
        }

        StickFigureAnim.JUMP_ROPE -> {
            val hop = wave * u * 7f
            val hip = Offset(cx, floorY - u * 35f - hop)
            val shoulder = Offset(cx, hip.y - u * 22f)
            val head = Offset(cx, shoulder.y - headR * 1.45f)
            val handL = Offset(cx - u * 16f, hip.y + u * 2f)
            val handR = Offset(cx + u * 16f, hip.y + u * 2f)
            // Rope arc
            val ropeY = if (t < 0.5f) floorY - wave * u * 72f else floorY - (1f - wave) * u * 8f
            drawLine(SteelCyan.copy(alpha = 0.7f), handL, Offset(cx, ropeY), 2.dp.toPx(), StrokeCap.Round)
            drawLine(SteelCyan.copy(alpha = 0.7f), handR, Offset(cx, ropeY), 2.dp.toPx(), StrokeCap.Round)
            drawBone(Offset(cx - u * 4f, floorY - hop), hip, stroke, bodyColor)
            drawBone(Offset(cx + u * 4f, floorY - hop), hip, stroke, bodyColor)
            drawBone(hip, shoulder, stroke, bodyColor)
            drawBone(shoulder, handL, stroke * 0.8f, accent)
            drawBone(shoulder, handR, stroke * 0.8f, accent)
            drawCircle(bodyColor, headR, head, style = Stroke(stroke * 0.85f))
        }

        StickFigureAnim.KETTLEBELL_SWING -> {
            val hinge = 1f - wave
            val hip = Offset(cx - hinge * u * 11f, floorY - u * 35f + hinge * u * 4f)
            val shoulder = Offset(hip.x + hinge * u * 18f, hip.y - u * 23f + hinge * u * 8f)
            val head = Offset(shoulder.x + hinge * u * 5f, shoulder.y - headR * 1.35f)
            val bell = Offset(
                shoulder.x + wave * u * 24f - hinge * u * 10f,
                shoulder.y + u * 4f + hinge * u * 28f
            )
            drawBone(Offset(cx - u * 6f, floorY), hip, stroke, bodyColor)
            drawBone(Offset(cx + u * 6f, floorY), hip, stroke, bodyColor)
            drawBone(hip, shoulder, stroke, accent)
            drawBone(shoulder, bell, stroke * 0.85f, bodyColor)
            drawCircle(accent, u * 4.5f, bell)
            drawCircle(bodyColor, headR, head, style = Stroke(stroke * 0.85f))
            drawJoint(hip, jointR, accent)
        }

        StickFigureAnim.DIP -> {
            val barY = floorY - u * 36f
            drawLine(IronOutline, Offset(cx - u * 22f, barY), Offset(cx + u * 22f, barY), u * 3.2f, StrokeCap.Round)
            val drop = wave * u * 13f
            val shoulder = Offset(cx + u * 3f, barY - u * 16f + drop)
            val head = Offset(shoulder.x + u * 2f, shoulder.y - headR * 1.4f)
            val hip = Offset(cx - u * 4f, shoulder.y + u * 22f)
            val knee = Offset(cx - u * 6f, hip.y + u * 15f)
            val hand = Offset(cx, barY)
            val elbow = Offset(cx - u * 8f - wave * u * 4f, (shoulder.y + hand.y) * 0.5f)
            drawBone(shoulder, hip, stroke, bodyColor)
            drawBone(hip, knee, stroke, bodyColor)
            drawBone(shoulder, elbow, stroke * 0.85f, accent)
            drawBone(elbow, hand, stroke * 0.85f, accent)
            drawCircle(bodyColor, headR * 0.9f, head, style = Stroke(stroke * 0.8f))
            drawJoint(elbow, jointR, accent)
        }
    }
}
