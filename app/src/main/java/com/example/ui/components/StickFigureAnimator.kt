package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.data.StickFigureAnim
import com.example.ui.theme.GlassBlue

/**
 * Renders a unique, coaching-grade articulated biomechanics diagram matched
 * to each exercise movement pattern (26 distinct animations).
 */
@Composable
fun StickFigureGuide(
    anim: StickFigureAnim,
    modifier: Modifier = Modifier,
    playing: Boolean = true,
    speedMultiplier: Float = 1f,
    showPhaseBadge: Boolean = true,
    accentColor: Color = GlassBlue
) {
    BiomechanicsMotionGuide(
        anim = anim,
        modifier = modifier,
        animated = true,
        playing = playing,
        speedMultiplier = speedMultiplier,
        showPhaseBadge = showPhaseBadge,
        accentColor = accentColor
    )
}
