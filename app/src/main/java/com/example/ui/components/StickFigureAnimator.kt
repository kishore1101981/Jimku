package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.data.StickFigureAnim
import com.example.ui.theme.NeonVolt

/**
 * Replaces the legacy stick-figure animator with full-resolution looping
 * realistic workout videos matched to each exercise category.
 */
@Composable
fun StickFigureGuide(
    anim: StickFigureAnim,
    modifier: Modifier = Modifier,
    playing: Boolean = true,
    speedMultiplier: Float = 1f,
    showPhaseBadge: Boolean = true,
    accentColor: Color = NeonVolt
) {
    RealisticExerciseVideoGuide(
        anim = anim,
        modifier = modifier,
        playing = playing,
        speedMultiplier = speedMultiplier,
        showPhaseBadge = showPhaseBadge,
        accentColor = accentColor
    )
}
