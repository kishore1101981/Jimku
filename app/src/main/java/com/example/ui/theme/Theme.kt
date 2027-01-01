package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IronCoreDarkColorScheme = darkColorScheme(
    primary = GlassBlue,
    onPrimary = OnNeonVolt,
    primaryContainer = GlassBlueContainer,
    onPrimaryContainer = TextPrimary,
    secondary = SteelCyan,
    onSecondary = OnSteelCyan,
    secondaryContainer = SteelCyanContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = GlassEmerald,
    onTertiary = OnGlassEmerald,
    tertiaryContainer = EmberAmberContainer,
    onTertiaryContainer = GlassAmber,
    error = GlassRose,
    onError = OnGlassRose,
    errorContainer = CoralPulseContainer,
    onErrorContainer = TextPrimary,
    background = IronObsidian,
    onBackground = TextPrimary,
    surface = IronSurface,
    onSurface = TextPrimary,
    surfaceVariant = IronSurfaceContainer,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = IronObsidian,
    surfaceContainerLow = IronSurface,
    surfaceContainer = IronSurfaceContainer,
    surfaceContainerHigh = IronSurfaceHigh,
    surfaceContainerHighest = IronSurfaceHighest,
    outline = IronOutline,
    outlineVariant = IronOutlineVariant,
)

private val IronCoreShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun IronCoreTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = IronCoreDarkColorScheme,
        typography = IronCoreTypography,
        shapes = IronCoreShapes,
        content = content
    )
}
