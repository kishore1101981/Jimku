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
import androidx.compose.foundation.shape.RoundedCornerShape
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
 * Frosted liquid-glass squircle Jimku Polam brand mark.
 * Calm at rest — specular glass halo illuminates softly on touch or tap.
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

    val activePack = com.example.data.LocalIconPack.current
    val bezelSize = if (compactMode) iconSize + 6.dp else iconSize + 12.dp
    val outerCorner = when (activePack) {
        com.example.data.GymIconPackId.COLOR_OS_GLASS,
        com.example.data.GymIconPackId.NOTHING_REDLINE -> bezelSize / 2
        else -> if (compactMode) 14.dp else 22.dp
    }
    val innerCorner = when (activePack) {
        com.example.data.GymIconPackId.COLOR_OS_GLASS,
        com.example.data.GymIconPackId.NOTHING_REDLINE -> iconSize / 2
        else -> if (compactMode) 11.dp else 18.dp
    }
    val outerShape = RoundedCornerShape(outerCorner)
    val innerShape = RoundedCornerShape(innerCorner)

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
                    .clip(RoundedCornerShape(outerCorner + 4.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                if (activePack == com.example.data.GymIconPackId.NOTHING_REDLINE) Color(0x6BD71920)
                                else GlassBlue.copy(alpha = 0.42f * glowAlpha),
                                FrostedWhite.copy(alpha = 0.16f * glowAlpha),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        val frameBg = when (activePack) {
            com.example.data.GymIconPackId.NOTHING_BLACK -> Brush.linearGradient(listOf(Color(0xFF0E0F12), Color(0xFF141518)))
            com.example.data.GymIconPackId.NOTHING_REDLINE -> Brush.linearGradient(listOf(Color(0xFF141517), Color(0xFF1C1E22)))
            else -> Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.24f + 0.12f * glowAlpha),
                    Color.White.copy(alpha = 0.10f + 0.08f * glowAlpha),
                    Color.White.copy(alpha = 0.05f)
                )
            )
        }
        val frameBorder = when (activePack) {
            com.example.data.GymIconPackId.NOTHING_REDLINE -> Brush.linearGradient(listOf(Color(0xFFD71920), Color(0x88D71920)))
            else -> Brush.linearGradient(
                colors = listOf(
                    if (glowAlpha > 0.1f) GlassBlue.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.56f),
                    if (glowAlpha > 0.1f) FrostedWhite.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.18f)
                )
            )
        }

        // Outer translucent / icon-pack bezel
        Box(
            modifier = Modifier
                .size(bezelSize)
                .clip(outerShape)
                .background(frameBg)
                .border(
                    width = if (glowAlpha > 0.1f) 1.5.dp else 1.dp,
                    brush = frameBorder,
                    shape = outerShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Crisp emblem with delicate frosted top-edge sheen
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(innerShape)
                    .border(
                        width = if (compactMode) 0.8.dp else 1.2.dp,
                        color = Color.White.copy(alpha = 0.34f + 0.26f * glowAlpha),
                        shape = innerShape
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
                        .clip(innerShape)
                )
            }
        }
    }
}
