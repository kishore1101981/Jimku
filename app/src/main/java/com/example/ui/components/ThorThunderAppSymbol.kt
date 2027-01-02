package com.example.ui.components

import android.os.Build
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
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.FrostedWhite
import com.example.ui.theme.LocalGymTheme
import kotlinx.coroutines.delay

/**
 * ColorOS 17 smoked liquid-glass squircle Jimku Polam brand mark.
 * Its background dynamically samples the device's phone wallpaper colors on Android 12+
 * (falling back cleanly to the active glass theme on older devices).
 */
@Composable
fun ThorThunderAppSymbol(
    iconSize: Dp,
    auraSize: Dp = iconSize * 1.24f,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val gymTheme = LocalGymTheme.current
    val isPreview = LocalInspectionMode.current
    val previewPainter: Painter? = if (isPreview) {
        painterResource(R.drawable.ic_launcher_fg_anime)
    } else null

    val wallpaperColors = remember(context, gymTheme.isLight, isPreview) {
        if (!isPreview && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                if (gymTheme.isLight) dynamicLightColorScheme(context)
                else dynamicDarkColorScheme(context)
            } catch (_: Exception) {
                null
            }
        } else null
    }
    val wallBgStart = wallpaperColors?.primaryContainer ?: gymTheme.primaryContainer
    val wallBgEnd = wallpaperColors?.secondaryContainer ?: gymTheme.surfaceContainer
    val wallAccent = wallpaperColors?.primary ?: gymTheme.primary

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

    val bezelSize = if (compactMode) iconSize + 6.dp else iconSize + 12.dp
    val outerCorner = if (compactMode) 14.dp else 22.dp
    val innerCorner = if (compactMode) 11.dp else 18.dp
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
                                wallAccent.copy(alpha = 0.44f * glowAlpha),
                                FrostedWhite.copy(alpha = 0.16f * glowAlpha),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        val frameBg = Brush.linearGradient(
            colors = listOf(
                wallBgStart.copy(alpha = 0.88f + 0.10f * glowAlpha),
                wallBgEnd.copy(alpha = 0.92f)
            )
        )
        val frameBorder = Brush.linearGradient(
            colors = listOf(
                if (glowAlpha > 0.1f) wallAccent.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.62f),
                if (glowAlpha > 0.1f) FrostedWhite.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.18f)
            )
        )

        // Outer wallpaper-tinted translucent frosted glass bezel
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
            // Inner glass tile tinted by phone wallpaper with transparent foreground emblem
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(innerShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                wallAccent.copy(alpha = 0.45f),
                                wallBgStart,
                                wallBgEnd
                            )
                        )
                    )
                    .border(
                        width = if (compactMode) 0.8.dp else 1.2.dp,
                        color = Color.White.copy(alpha = 0.36f + 0.24f * glowAlpha),
                        shape = innerShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = R.drawable.ic_launcher_fg_anime,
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
