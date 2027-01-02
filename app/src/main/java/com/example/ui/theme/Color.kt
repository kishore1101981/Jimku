package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Unified Frosted Slate-Teal / Sage-Mist backdrop & glass base (matches reference UI)
val IronObsidian = Color(0xFF223839)
val IronSurface = Color(0xFF2A4546)
val IronSurfaceContainer = Color(0xFF335253)
val IronSurfaceHigh = Color(0xFF3E6161)
val IronSurfaceHighest = Color(0xFF4D7271)
val IronOutline = Color(0x52FFFFFF)
val IronOutlineVariant = Color(0x2EFFFFFF)

// Deep Pine-Teal & Crisp Frosted Mist primary/secondary tokens
val PineTealDeep = Color(0xFF0B2C2F)
val SlateTealTop = Color(0xFF345051)
val SlateTealMid = Color(0xFF537270)
val SlateTealMist = Color(0xFF8AA4A0)
val TangerineAccent = Color(0xFFFF7A1A)
val TangerineSoft = Color(0xFFFF9A4A)

// Primary Accent — Warm Tangerine (steps/calories/action highlights matching reference)
val GlassBlue = Color(0xFF1F6E72)
val GlassBlueDim = Color(0xFF155154)
val GlassBlueContainer = Color(0xFF133A3C)

val NeonVolt = TangerineAccent
val NeonVoltDim = Color(0xFFE0640B)
val NeonVoltContainer = Color(0xFF4D2A10)
val OnNeonVolt = Color(0xFFFFFFFF)

// Secondary Accent — Crisp Sage-Pearl Mist
val GlassMist = Color(0xFFDCE7E4)
val SteelCyan = Color(0xFFAAD0C9)
val SteelCyanContainer = Color(0xFF1B3B3C)
val OnSteelCyan = Color(0xFF0B2C2F)

// Semantic Glass Pill Palette
val GlassPearl = Color(0xFFEFF4F2)
val OnGlassPearl = Color(0xFF0B2C2F)
val GlassEmerald = Color(0xFF2FB872)
val OnGlassEmerald = Color(0xFFFFFFFF)
val GlassRose = Color(0xFFE0485C)
val OnGlassRose = Color(0xFFFFFFFF)
val GlassAmber = TangerineAccent
val OnGlassAmber = Color(0xFFFFFFFF)

// Aliases kept compatible across existing screens
val EmberAmber = TangerineAccent
val EmberAmberContainer = Color(0xFF4D2A10)
val CoralPulse = GlassRose
val CoralPulseContainer = Color(0xFF431D24)
val VioletSleep = Color(0xFF7FAEA8)

// Typography inks
val TextPrimary = Color(0xFFF6FAF9)
val TextSecondary = Color(0xFFD1DFDC)
val TextMuted = Color(0xFFA3B9B5)

// Frosted Slate-Teal Glass Tokens
val FrostedWhite = Color(0xFFF4F8F7)
val FrostedBorder = Color(0x66FFFFFF)
val FrostedBorderSubtle = Color(0x36FFFFFF)
val FrostedSurface = Color(0x455E7D7B)
val GlassFill = Color(0x36FFFFFF)
val GlassFillStrong = Color(0x52FFFFFF)
val GlassFillElevated = Color(0x66223C3D)
val GlassFillDark = Color(0xB80B2C2F)

fun glassCardBrush(tint: Color = Color.White): Brush = Brush.verticalGradient(
    colors = listOf(
        tint.copy(alpha = 0.22f),
        tint.copy(alpha = 0.08f)
    )
)

fun glassBorderBrush(highlight: Color = Color.White): Brush = Brush.verticalGradient(
    colors = listOf(
        highlight.copy(alpha = 0.56f),
        highlight.copy(alpha = 0.18f)
    )
)
