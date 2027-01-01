package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Atmospheric smoked-slate backdrop & frosted glass base
val IronObsidian = Color(0xFF10151A)
val IronSurface = Color(0xFF192028)
val IronSurfaceContainer = Color(0xFF212932)
val IronSurfaceHigh = Color(0xFF2A343F)
val IronSurfaceHighest = Color(0xFF35404D)
val IronOutline = Color(0x3DFFFFFF)
val IronOutlineVariant = Color(0x1FFFFFFF)

// Primary Accent — Refined Cobalt Glass Blue (replaces neon green)
val GlassBlue = Color(0xFF4A82F5)
val GlassBlueDim = Color(0xFF3667CE)
val GlassBlueContainer = Color(0xFF1B3258)

val NeonVolt = GlassBlue
val NeonVoltDim = GlassBlueDim
val NeonVoltContainer = GlassBlueContainer
val OnNeonVolt = Color(0xFFFFFFFF)

// Secondary Accent — Crisp Steel-Frost Mist (readable on dark glass & buttons)
val GlassMist = Color(0xFFDCE4EC)
val SteelCyan = Color(0xFF9AC2EC)
val SteelCyanContainer = Color(0xFF1E3144)
val OnSteelCyan = Color(0xFF0E141B)

// Semantic Glass Pill Palette (inspired by frosted glass reference card)
val GlassPearl = Color(0xFFE8EEF3)
val OnGlassPearl = Color(0xFF151B22)
val GlassEmerald = Color(0xFF34B368)
val OnGlassEmerald = Color(0xFFFFFFFF)
val GlassRose = Color(0xFFCB2B54)
val OnGlassRose = Color(0xFFFFFFFF)
val GlassAmber = Color(0xFFD99A3E)
val OnGlassAmber = Color(0xFF16120B)

// Aliases kept compatible across existing screens
val EmberAmber = GlassAmber
val EmberAmberContainer = Color(0xFF382A14)
val CoralPulse = GlassRose
val CoralPulseContainer = Color(0xFF3B1522)
val VioletSleep = Color(0xFF9B8FD6)

// Typography inks
val TextPrimary = Color(0xFFF3F6F9)
val TextSecondary = Color(0xFFB7C2CD)
val TextMuted = Color(0xFF83909D)

// True Frosted Liquid-Glass Tokens
val FrostedWhite = Color(0xFFF2F5F8)
val FrostedBorder = Color(0x3BFFFFFF)
val FrostedBorderSubtle = Color(0x22FFFFFF)
val FrostedSurface = Color(0x2E7D8B98)
val GlassFill = Color(0x24FFFFFF)
val GlassFillStrong = Color(0x34FFFFFF)
val GlassFillElevated = Color(0x422B3540)
val GlassFillDark = Color(0x8A171E26)

fun glassCardBrush(tint: Color = Color.White): Brush = Brush.verticalGradient(
    colors = listOf(
        tint.copy(alpha = 0.16f),
        tint.copy(alpha = 0.08f)
    )
)

fun glassBorderBrush(highlight: Color = Color.White): Brush = Brush.verticalGradient(
    colors = listOf(
        highlight.copy(alpha = 0.34f),
        highlight.copy(alpha = 0.11f)
    )
)
