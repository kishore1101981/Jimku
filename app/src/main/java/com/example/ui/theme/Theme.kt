package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.data.GymIconPackId
import com.example.data.GymThemeCatalog
import com.example.data.GymThemeSpec
import com.example.data.LocalIconPack

val LocalGymTheme = staticCompositionLocalOf { GymThemeCatalog.default }

private fun buildColorScheme(spec: GymThemeSpec) = darkColorScheme(
    primary = spec.primary,
    onPrimary = spec.onPrimary,
    primaryContainer = spec.primaryContainer,
    onPrimaryContainer = TextPrimary,
    secondary = spec.secondary,
    onSecondary = spec.onSecondary,
    secondaryContainer = spec.secondaryContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = spec.tertiary,
    onTertiary = spec.onTertiary,
    tertiaryContainer = EmberAmberContainer,
    onTertiaryContainer = spec.tertiary,
    error = GlassRose,
    onError = OnGlassRose,
    errorContainer = CoralPulseContainer,
    onErrorContainer = TextPrimary,
    background = spec.background,
    onBackground = TextPrimary,
    surface = spec.surface,
    onSurface = TextPrimary,
    surfaceVariant = spec.surfaceContainer,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = spec.background,
    surfaceContainerLow = spec.surface,
    surfaceContainer = spec.surfaceContainer,
    surfaceContainerHigh = spec.surfaceHigh,
    surfaceContainerHighest = spec.surfaceHighest,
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
    gymTheme: GymThemeSpec = GymThemeCatalog.default,
    iconPackId: GymIconPackId = GymIconPackId.LIQUID_FROST,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalGymTheme provides gymTheme,
        LocalIconPack provides iconPackId
    ) {
        MaterialTheme(
            colorScheme = buildColorScheme(gymTheme),
            typography = IronCoreTypography,
            shapes = IronCoreShapes,
            content = content
        )
    }
}
