package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.FrostedWhite
import com.example.ui.theme.GlassBlue
import kotlinx.coroutines.delay

/**
 * Refined frosted-glass circular Jimku Polam brand mark.
 * Completely calm at rest — glow illuminates only while touched or briefly on tap.
 */
@Composable
fun ThorThunderAppSymbol(
    iconSize: Dp,
    auraSize: Dp = iconSize * 1.24f,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val isPreview = LocalInspectionMode.current
    val previewPainter: Painter? = if (isPreview) {
        painterResource(R.drawable.ic_anime_arnold_icon)
    } else null

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var tapGlowActive by remember { mutableStateOf(false) }

    LaunchedEffect(tapGlowActive) {
        if (tapGlowActive) {
            delay(650L)
            tapGlowActive = false
        }
    }

    val glowTarget = if (isPressed || tapGlowActive) 1f else 0f
    val glowAlpha by animateFloatAsState(
        targetValue = glowTarget,
        animationSpec = tween(durationMillis = if (glowTarget > 0f) 140 else 360),
        label = "touch_glow_alpha"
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

    val bezelSize = if (compactMode) iconSize + 6.dp else iconSize + 14.dp

    Box(
        modifier = modifier
            .size(if (compactMode) auraSize.coerceAtMost(iconSize + 12.dp) else auraSize)
            .then(clickableModifier),
        contentAlignment = Alignment.Center
    ) {
        // Touch-activated frosted halo (completely off at rest)
        if (glowAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .size(if (compactMode) bezelSize + 8.dp else auraSize)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                GlassBlue.copy(alpha = 0.42f * glowAlpha),
                                FrostedWhite.copy(alpha = 0.16f * glowAlpha),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Outer translucent glass ring
        Box(
            modifier = Modifier
                .size(bezelSize)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f + 0.12f * glowAlpha),
                            Color.White.copy(alpha = 0.04f + 0.08f * glowAlpha)
                        )
                    )
                )
                .border(
                    width = if (glowAlpha > 0.1f) 1.5.dp else 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (glowAlpha > 0.1f) GlassBlue.copy(alpha = 0.75f * glowAlpha + 0.25f) else Color.White.copy(alpha = 0.30f),
                            if (glowAlpha > 0.1f) FrostedWhite.copy(alpha = 0.40f * glowAlpha + 0.10f) else Color.White.copy(alpha = 0.10f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Crisp portrait emblem
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(CircleShape)
                    .border(
                        width = if (compactMode) 1.dp else 1.5.dp,
                        color = Color.White.copy(alpha = 0.24f + 0.26f * glowAlpha),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = R.drawable.ic_anime_arnold_icon,
                    contentDescription = "Jimku Polam emblem",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        }
    }
}
