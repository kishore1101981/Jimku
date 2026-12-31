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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.SteelCyan
import kotlin.math.PI
import kotlin.math.sin

private data class SymbolToken(
    val letter: String,
    val glyph: String,
    val itemLabel: String,
    val accent: Color
)

private val topTokens = listOf(
    SymbolToken("G", "⊙", "plate", NeonVolt),
    SymbolToken("Y", "╬", "bar", SteelCyan),
    SymbolToken("M", "╥", "rack", EmberAmber),
    SymbolToken("K", "╔═", "bar", SteelCyan),
    SymbolToken("U", "╨", "bar", NeonVolt)
)

private val bottomTokens = listOf(
    SymbolToken("P", "⊙", "plate", NeonVolt),
    SymbolToken("O", "⊙", "plate", NeonVolt),
    SymbolToken("L", "║", "bar", SteelCyan),
    SymbolToken("A", "╤", "rack", EmberAmber),
    SymbolToken("M", "╥", "bar", SteelCyan)
)

/**
 * Displays the iconic double-framed JIMKU 鉄花 POLAM emblem with live glowing
 * symbols that animate and connect together to forge gym equipment (barbell,
 * power rack, and dumbbells/plates).
 */
@Composable
fun JimkuPolamEmblem(
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val infinite = rememberInfiniteTransition(label = "jimku_polam_forge")
    val cycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "forge_cycle"
    )
    val glow by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "emblem_glow"
    )

    val connectProgress = ((cycle - 0.15f) / 0.35f).coerceIn(0f, 1f)
    val forgeProgress = ((cycle - 0.45f) / 0.30f).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        IronObsidian.copy(alpha = 0.94f),
                        IronSurfaceHigh.copy(alpha = 0.72f),
                        IronObsidian.copy(alpha = 0.96f)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(
                        NeonVolt.copy(alpha = 0.5f + 0.5f * glow),
                        SteelCyan.copy(alpha = 0.7f),
                        EmberAmber.copy(alpha = 0.5f + 0.4f * glow)
                    )
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = if (compact) 12.dp else 16.dp, vertical = if (compact) 10.dp else 14.dp)
            .semantics {
                contentDescription = "Jimku Polam emblem showing symbols connecting to form plates, bars, and racks"
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // ---- Iconic Unicode Framed Emblem ----
        val borderColor = NeonVolt.copy(alpha = 0.7f + 0.3f * glow)
        val asciiSize = if (compact) 12.sp else 15.sp

        Text(
            text = "╔═══════════════╗",
            fontFamily = FontFamily.Monospace,
            fontSize = asciiSize,
            color = borderColor,
            maxLines = 1
        )
        Text(
            text = "║  ⊙ ╬ ╥ ╔═ ╨   ║",
            fontFamily = FontFamily.Monospace,
            fontSize = asciiSize,
            color = SteelCyan.copy(alpha = 0.65f + 0.35f * glow),
            maxLines = 1
        )
        Text(
            text = "║  J I M K U    ║",
            fontFamily = FontFamily.Monospace,
            fontSize = asciiSize,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
        Text(
            text = "║    鉄 花      ║",
            fontFamily = FontFamily.Monospace,
            fontSize = asciiSize,
            fontWeight = FontWeight.Bold,
            color = EmberAmber.copy(alpha = 0.75f + 0.25f * glow),
            maxLines = 1
        )
        Text(
            text = "║  P O L A M    ║",
            fontFamily = FontFamily.Monospace,
            fontSize = asciiSize,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
        Text(
            text = "║  ⊙ ⊙ ║ ╤ ╥    ║",
            fontFamily = FontFamily.Monospace,
            fontSize = asciiSize,
            color = SteelCyan.copy(alpha = 0.65f + 0.35f * glow),
            maxLines = 1
        )
        Text(
            text = "╚═══════════════╝",
            fontFamily = FontFamily.Monospace,
            fontSize = asciiSize,
            color = borderColor,
            maxLines = 1
        )

        Spacer(Modifier.height(if (compact) 8.dp else 12.dp))

        // ---- Mapped Symbol Blueprint Rows: Letter / Glyph / Gym Item ----
        if (!compact) {
            SymbolMappingRow(tokens = topTokens, cycle = cycle, offset = 0f)
            Spacer(Modifier.height(6.dp))
            SymbolMappingRow(tokens = bottomTokens, cycle = cycle, offset = 0.14f)
            Spacer(Modifier.height(10.dp))
        } else {
            Text(
                text = "G Y M K U  •  P O L A M  —  plate • bar • rack",
                style = MaterialTheme.typography.labelSmall,
                color = NeonVolt.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Spacer(Modifier.height(6.dp))
        }

        // ---- Animated Symbol Connection -> Gym Equipment Forge Stage ----
        SymbolForgeCanvas(
            cycle = cycle,
            connectProgress = connectProgress,
            forgeProgress = forgeProgress,
            glow = glow,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 76.dp else 112.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(IronObsidian.copy(alpha = 0.85f))
                .border(1.dp, NeonVolt.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
        )

        if (!compact) {
            Spacer(Modifier.height(6.dp))
            val stageText = when {
                cycle < 0.22f -> "1. SYMBOLS AWAKENING: ⊙ ╬ ╥ ╔═ ╨ • ⊙ ⊙ ║ ╤ ╥"
                cycle < 0.55f -> "2. CONNECTING ENERGY BEAMS…"
                else -> "3. FORGED: BARBELL • POWER RACK • PLATES"
            }
            Text(
                text = stageText,
                style = MaterialTheme.typography.labelSmall,
                color = if (cycle >= 0.55f) NeonVolt else SteelCyan,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SymbolMappingRow(
    tokens: List<SymbolToken>,
    cycle: Float,
    offset: Float
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tokens.forEachIndexed { idx, token ->
            val wave = ((sin(((cycle + offset + idx * 0.1f) * 2f * PI).toDouble()).toFloat()) + 1f) * 0.5f
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(token.accent.copy(alpha = 0.08f + 0.12f * wave))
                    .border(
                        width = 1.dp,
                        color = token.accent.copy(alpha = 0.25f + 0.5f * wave),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .alpha(0.7f + 0.3f * wave),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = token.letter,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = token.glyph,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = token.accent
                )
                Text(
                    text = token.itemLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SymbolForgeCanvas(
    cycle: Float,
    connectProgress: Float,
    forgeProgress: Float,
    glow: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h * 0.54f

        // 3 forge stations across the canvas:
        // Left: Olympic Barbell (⊙ + ╬ + ⊙)
        // Center: Power Squat Rack (╥ + ╔═ + ╤ + ║)
        // Right: Twin Plate / Dumbbell (⊙ + ╨ + ⊙)
        val leftX = w * 0.19f
        val midX = w * 0.50f
        val rightX = w * 0.81f

        // Ambient glow behind each forged station
        listOf(
            Triple(leftX, NeonVolt, 0.22f),
            Triple(midX, EmberAmber, 0.20f),
            Triple(rightX, SteelCyan, 0.22f)
        ).forEach { (sx, col, maxA) ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(col.copy(alpha = maxA * (0.3f + forgeProgress * 0.7f) * glow), Color.Transparent),
                    center = Offset(sx, cy),
                    radius = h * 0.55f
                ),
                radius = h * 0.55f,
                center = Offset(sx, cy)
            )
        }

        // Phase 2: Energy beams shooting between node anchors across the canvas
        val nodes = listOf(
            Offset(w * 0.08f, h * 0.26f),
            Offset(leftX, cy),
            Offset(w * 0.34f, h * 0.28f),
            Offset(midX, cy),
            Offset(w * 0.66f, h * 0.28f),
            Offset(rightX, cy),
            Offset(w * 0.92f, h * 0.26f)
        )
        for (i in 0 until nodes.size - 1) {
            val a = nodes[i]
            val b = nodes[i + 1]
            val segEnd = Offset(
                a.x + (b.x - a.x) * connectProgress,
                a.y + (b.y - a.y) * connectProgress
            )
            drawLine(
                color = (if (i % 2 == 0) NeonVolt else SteelCyan).copy(alpha = 0.25f + 0.5f * connectProgress),
                start = a,
                end = segEnd,
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        // Traveling energy spark along the full beam chain
        val pulseIdx = ((cycle * (nodes.size - 1)).toInt()).coerceIn(0, nodes.size - 2)
        val segT = (cycle * (nodes.size - 1)) - pulseIdx
        val sparkPos = Offset(
            nodes[pulseIdx].x + (nodes[pulseIdx + 1].x - nodes[pulseIdx].x) * segT,
            nodes[pulseIdx].y + (nodes[pulseIdx + 1].y - nodes[pulseIdx].y) * segT
        )
        drawCircle(color = NeonVolt.copy(alpha = 0.5f), radius = 6.dp.toPx(), center = sparkPos)
        drawCircle(color = Color.White, radius = 2.dp.toPx(), center = sparkPos)

        // Base floor line
        drawLine(
            color = Color.White.copy(alpha = 0.16f),
            start = Offset(w * 0.06f, h * 0.85f),
            end = Offset(w * 0.94f, h * 0.85f),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Draw forged gym equipment sliding into place!
        val slideAlpha = (0.35f + 0.65f * forgeProgress).coerceIn(0.35f, 1f)
        drawForgedBarbell(
            center = Offset(leftX, cy),
            unit = minOf(w, h * 2.2f) * 0.085f,
            assemble = forgeProgress,
            alpha = slideAlpha
        )
        drawForgedPowerRack(
            center = Offset(midX, h * 0.54f),
            unit = minOf(w, h * 2.2f) * 0.085f,
            assemble = forgeProgress,
            alpha = slideAlpha
        )
        drawForgedDumbbell(
            center = Offset(rightX, cy),
            unit = minOf(w, h * 2.2f) * 0.085f,
            assemble = forgeProgress,
            alpha = slideAlpha
        )
    }
}

private fun DrawScope.drawForgedBarbell(center: Offset, unit: Float, assemble: Float, alpha: Float) {
    val barHalfW = unit * 1.45f
    val spread = (1f - assemble) * unit * 0.55f
    // Bar shaft (╬ / ╔═)
    drawLine(
        color = Color(0xFFE6EDF3).copy(alpha = alpha),
        start = Offset(center.x - barHalfW, center.y),
        end = Offset(center.x + barHalfW, center.y),
        strokeWidth = 3.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    // Sliding outer/inner plates (⊙)
    listOf(-1f, 1f).forEach { dir ->
        val innerX = center.x + dir * (barHalfW * 0.62f + spread)
        val outerX = center.x + dir * (barHalfW * 0.82f + spread)
        drawLine(
            color = NeonVolt.copy(alpha = alpha),
            start = Offset(innerX, center.y - unit * 0.95f),
            end = Offset(innerX, center.y + unit * 0.95f),
            strokeWidth = 5.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = SteelCyan.copy(alpha = alpha),
            start = Offset(outerX, center.y - unit * 0.65f),
            end = Offset(outerX, center.y + unit * 0.65f),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawForgedPowerRack(center: Offset, unit: Float, assemble: Float, alpha: Float) {
    val halfW = unit * 0.95f
    val topY = center.y - unit * 1.15f + (1f - assemble) * (-unit * 0.25f)
    val botY = center.y + unit * 1.05f
    val frameCol = EmberAmber.copy(alpha = alpha)
    val barCol = Color(0xFFE6EDF3).copy(alpha = alpha)

    // Left & right rack uprights (║)
    drawLine(frameCol, Offset(center.x - halfW, topY), Offset(center.x - halfW, botY), 3.5.dp.toPx(), StrokeCap.Round)
    drawLine(frameCol, Offset(center.x + halfW, topY), Offset(center.x + halfW, botY), 3.5.dp.toPx(), StrokeCap.Round)
    // Top pull-up crossbeam (╤ / ╥)
    drawLine(frameCol, Offset(center.x - halfW - 4.dp.toPx(), topY), Offset(center.x + halfW + 4.dp.toPx(), topY), 4.dp.toPx(), StrokeCap.Round)
    // Racked barbell inside power rack
    val barY = center.y - unit * 0.1f
    drawLine(barCol, Offset(center.x - halfW * 1.38f, barY), Offset(center.x + halfW * 1.38f, barY), 3.dp.toPx(), StrokeCap.Round)
    drawCircle(NeonVolt.copy(alpha = alpha), unit * 0.36f, Offset(center.x - halfW * 1.25f, barY), style = Stroke(2.5.dp.toPx()))
    drawCircle(NeonVolt.copy(alpha = alpha), unit * 0.36f, Offset(center.x + halfW * 1.25f, barY), style = Stroke(2.5.dp.toPx()))
}

private fun DrawScope.drawForgedDumbbell(center: Offset, unit: Float, assemble: Float, alpha: Float) {
    val spread = (1f - assemble) * unit * 0.45f
    val handleHalf = unit * 0.72f
    // Handle bar (╨)
    drawLine(
        color = Color(0xFFE6EDF3).copy(alpha = alpha),
        start = Offset(center.x - handleHalf, center.y),
        end = Offset(center.x + handleHalf, center.y),
        strokeWidth = 4.dp.toPx(),
        cap = StrokeCap.Round
    )
    // Hex plates (⊙ ⊙)
    listOf(-1f, 1f).forEach { dir ->
        val px = center.x + dir * (handleHalf + unit * 0.25f + spread)
        drawRoundRect(
            color = SteelCyan.copy(alpha = alpha),
            topLeft = Offset(px - unit * 0.22f, center.y - unit * 0.72f),
            size = Size(unit * 0.44f, unit * 1.44f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        drawCircle(
            color = NeonVolt.copy(alpha = alpha),
            radius = unit * 0.22f,
            center = Offset(px, center.y)
        )
    }
}
