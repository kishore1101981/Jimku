package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IronCoreDarkColorScheme = darkColorScheme(
    primary = NeonVolt,
    onPrimary = OnNeonVolt,
    primaryContainer = NeonVoltContainer,
    onPrimaryContainer = NeonVolt,
    secondary = SteelCyan,
    onSecondary = OnSteelCyan,
    secondaryContainer = SteelCyanContainer,
    onSecondaryContainer = SteelCyan,
    tertiary = EmberAmber,
    onTertiary = IronObsidian,
    tertiaryContainer = EmberAmberContainer,
    onTertiaryContainer = EmberAmber,
    error = CoralPulse,
    onError = IronObsidian,
    errorContainer = CoralPulseContainer,
    onErrorContainer = CoralPulse,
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
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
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
