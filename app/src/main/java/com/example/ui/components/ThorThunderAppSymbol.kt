package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PineTealDeep
import com.example.ui.theme.SlateTealTop
import kotlinx.coroutines.delay

/**
 * Minimalist white diamond dot-matrix burst brand mark matching the unified
 * frosted Slate-Teal aesthetic.
 */
@Composable
fun ThorThunderAppSymbol(
    iconSize: Dp,
    auraSize: Dp = iconSize * 1.18f,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var tapGlowActive by remember { mutableStateOf(false) }

    LaunchedEffect(tapGlowActive) {
        if (tapGlowActive) {
            delay(500L)
            tapGlowActive = false
        }
    }

    val glowTarget = if (isPressed || tapGlowActive) 1f else 0f
    val glowAlpha by animateFloatAsState(
        targetValue = glowTarget,
        animationSpec = tween(durationMillis = if (glowTarget > 0f) 120 else 300),
        label = "brand_tap_glow"
    )

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                tapGlowActive = true
                onClick()
            }
        )
    } else Modifier

    val resolvedOuter = if (compactMode) iconSize + 4.dp else auraSize

    Box(
        modifier = modifier
            .size(resolvedOuter)
            .then(clickableModifier),
        contentAlignment = Alignment.Center
    ) {
        if (glowAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.42f * glowAlpha),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            SlateTealTop.copy(alpha = 0.88f),
                            PineTealDeep.copy(alpha = 0.92f)
                        )
                    )
                )
                .border(
                    width = if (glowAlpha > 0.1f) 1.5.dp else 1.dp,
                    color = Color.White.copy(alpha = 0.48f + 0.36f * glowAlpha),
                    shape = CircleShape
                )
                .padding(if (compactMode) 6.dp else 10.dp),
            contentAlignment = Alignment.Center
        ) {
            DiamondDotBurstMark(
                dotColor = Color.White,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Geometric white diamond dot-matrix burst mark (symmetric 5-column progression,
 * tapering from left to right with crisp circular dots).
 */
@Composable
fun DiamondDotBurstMark(
    dotColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val stepX = w * 0.195f
        val stepY = h * 0.195f
        val base = minOf(w, h)

        // Pair of (colOffset, rowOffset, radiusFactor) matching reference icon
        val dots = listOf(
            // Column -2 (left)
            Triple(-2f, 0f, 0.044f),
            // Column -1
            Triple(-1f, -1f, 0.048f),
            Triple(-1f, 0f, 0.056f),
            Triple(-1f, 1f, 0.048f),
            // Column 0 (center)
            Triple(0f, -2f, 0.052f),
            Triple(0f, -1f, 0.064f),
            Triple(0f, 0f, 0.070f),
            Triple(0f, 1f, 0.064f),
            Triple(0f, 2f, 0.052f),
            // Column +1
            Triple(1f, -1f, 0.072f),
            Triple(1f, 0f, 0.078f),
            Triple(1f, 1f, 0.072f),
            // Column +2 (right leading dot)
            Triple(2f, 0f, 0.088f)
        )

        for ((col, row, rFactor) in dots) {
            drawCircle(
                color = dotColor,
                radius = base * rFactor,
                center = Offset(cx + col * stepX, cy + row * stepY)
            )
        }
    }
}
