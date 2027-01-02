package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun LiquidMetalIconContainer(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    isSelected: Boolean = false,
    content: @Composable () -> Unit
) {
    val chromeBrush = Brush.sweepGradient(
        colors = listOf(
            Color(0xFF8A9EA7),
            Color(0xFFE2E8F0),
            Color(0xFF475569),
            Color(0xFF00F0FF),
            Color(0xFFE2E8F0),
            Color(0xFF94A3B8),
            Color(0xFF334155),
            Color(0xFF8A9EA7)
        )
    )

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (isSelected) 8.dp else 4.dp,
                shape = CircleShape,
                ambientColor = Color(0xFF00F0FF),
                spotColor = Color(0xFF8B5CF6)
            )
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1E293B),
                        Color(0xFF0F172A),
                        Color(0xFF020617)
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = chromeBrush,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
