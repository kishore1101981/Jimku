package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NfcGlowEvent
import com.example.data.NfcShareManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ColorOS 17 signature "Touch to Share" holographic head-to-head arc glow effect.
 * When two phones touch top-to-top via NFC, a luminous iridescent rainbow arc pulses
 * downward from the contact edge with fluid light shockwaves and tactile confirmation.
 */
@Composable
fun ColorOsNfcGlowOverlay(
    modifier: Modifier = Modifier,
    onImportPayload: ((String) -> Unit)? = null
) {
    var activeEvent by remember { mutableStateOf<NfcGlowEvent?>(null) }
    val progress = remember { Animatable(0f) }
    val cardAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        NfcShareManager.glowEvents.collect { event ->
            activeEvent = event
            launch {
                progress.snapTo(0f)
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1800, easing = LinearOutSlowInEasing)
                )
            }
            launch {
                cardAlpha.snapTo(0f)
                cardAlpha.animateTo(1f, animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing))
                delay(3800)
                cardAlpha.animateTo(0f, animationSpec = tween(durationMillis = 400))
                activeEvent = null
            }
        }
    }

    val current = activeEvent ?: return

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("coloros_nfc_glow_overlay")
    ) {
        // ---- The Luminous Holographic Rainbow Arc Radiating from the Top Edge ----
        Canvas(modifier = Modifier.fillMaxSize()) {
            val p = progress.value
            if (p <= 0f || p >= 1f) return@Canvas

            val centerX = size.width / 2f
            val topCenter = Offset(centerX, 0f)

            // Primary expanding dome radius (scales from 30dp to ~460dp)
            val maxRadius = size.width * 0.95f
            val r = maxRadius * p
            val overallAlpha = (1f - p).coerceIn(0f, 1f)

            // Intense white specular hotspot right at the head-to-head contact point
            val hotspotRadius = (size.width * 0.40f * (1f - p * 0.7f)).coerceAtLeast(30f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.90f * overallAlpha),
                        Color(0xFFE0F7FF).copy(alpha = 0.60f * overallAlpha),
                        Color(0xFF00E5FF).copy(alpha = 0.35f * overallAlpha),
                        Color.Transparent
                    ),
                    center = topCenter,
                    radius = hotspotRadius
                ),
                radius = hotspotRadius,
                center = topCenter
            )

            // Signature ColorOS 17 Iridescent Spectral Rainbow Arc Dome
            val rainbowBrush = Brush.radialGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0x00FFFFFF),
                    Color(0xFF00F0FF).copy(alpha = 0.65f * overallAlpha), // Electric Cyan
                    Color(0xFF3B82F6).copy(alpha = 0.75f * overallAlpha), // Azure Blue
                    Color(0xFF8B5CF6).copy(alpha = 0.80f * overallAlpha), // Violet
                    Color(0xFFEC4899).copy(alpha = 0.70f * overallAlpha), // Neon Magenta
                    Color(0xFFF59E0B).copy(alpha = 0.55f * overallAlpha), // Solar Amber
                    Color.Transparent
                ),
                center = topCenter,
                radius = r
            )

            drawCircle(
                brush = rainbowBrush,
                radius = r,
                center = topCenter
            )

            // Specular boundary rim shockwave (crisp bright razor-thin arc)
            drawCircle(
                color = Color.White.copy(alpha = 0.85f * overallAlpha),
                radius = r,
                center = topCenter,
                style = Stroke(width = (4f * (1f - p)).dp.toPx())
            )

            // Secondary harmonic ripple ring (lagging 25% behind for fluid wave feel)
            val r2 = r * 0.72f
            if (r2 > 10f) {
                drawCircle(
                    color = Color(0xFF00E5FF).copy(alpha = 0.40f * overallAlpha),
                    radius = r2,
                    center = topCenter,
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            // Third ambient glow ripple
            val r3 = r * 0.45f
            if (r3 > 10f) {
                drawCircle(
                    color = Color(0xFFFF8FA3).copy(alpha = 0.30f * overallAlpha),
                    radius = r3,
                    center = topCenter,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }

        // ---- Frosted Glass ColorOS 17 Transfer Confirmation Banner ----
        AnimatedVisibility(
            visible = cardAlpha.value > 0.05f,
            enter = fadeIn(tween(250)) + slideInVertically(initialOffsetY = { -it / 2 }),
            exit = fadeOut(tween(300)) + slideOutVertically(targetOffsetY = { -it / 2 }),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xE6141824))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color.White.copy(alpha = 0.08f)
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF00F0FF),
                                Color(0xFF8B5CF6),
                                Color(0xFFFF8FA3)
                            )
                        ),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .clickable {
                        onImportPayload?.invoke(current.payload.payloadJson)
                        activeEvent = null
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("coloros_nfc_transfer_banner")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color(0xFF00F0FF),
                                        Color(0xFF8B5CF6)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (current.isSender) Icons.Rounded.Nfc else Icons.Rounded.CheckCircle,
                            contentDescription = "NFC Success",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "ColorOS Touch to Share",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF00F0FF),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "• NFC",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                        Text(
                            text = if (current.isSender) "Shared: ${current.payload.title}"
                            else "Received: ${current.payload.title}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = if (current.isSender) "Sent to nearby device via head-to-head tap"
                            else "From ${current.payload.senderName} • Tap to view & import",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.80f),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
