package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DistortionWave
import com.example.data.DistortionWaveManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DistortionWaveOverlay(modifier: Modifier = Modifier) {
    var activeWave by remember { mutableStateOf<DistortionWave?>(null) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        DistortionWaveManager.waveEvents.collect { wave ->
            activeWave = wave
            launch {
                progress.snapTo(0f)
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 750, easing = LinearOutSlowInEasing)
                )
                activeWave = null
            }
        }
    }

    val wave = activeWave ?: return
    val p = progress.value
    if (p <= 0f || p >= 1f) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("distortion_wave_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxRadius = size.maxDimension * 0.9f
            val currentRadius = maxRadius * p
            val alpha = (1f - p).coerceIn(0f, 1f)
            val center = Offset(wave.x, wave.y)

            // Outer holographic liquid refraction ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color(0xFF00FFFF).copy(alpha = 0.5f * alpha),
                        Color(0xFF8B5CF6).copy(alpha = 0.6f * alpha),
                        Color(0xFFEC4899).copy(alpha = 0.4f * alpha),
                        Color.Transparent
                    ),
                    center = center,
                    radius = currentRadius
                ),
                radius = currentRadius,
                center = center
            )

            // Sharp liquid distortion shockwave ring
            drawCircle(
                color = Color.White.copy(alpha = 0.85f * alpha),
                radius = currentRadius * 0.8f,
                center = center,
                style = Stroke(width = (6f * (1f - p)).coerceAtLeast(1f))
            )

            // Secondary inner ripple ring
            if (p > 0.2f) {
                val innerP = (p - 0.2f) / 0.8f
                val innerRadius = maxRadius * 0.6f * innerP
                drawCircle(
                    color = Color(0xFF00F0FF).copy(alpha = 0.7f * (1f - innerP)),
                    radius = innerRadius,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }
    }
}
