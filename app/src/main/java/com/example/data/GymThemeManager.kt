package com.example.data

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class GymThemeId(val wireName: String) {
    SLATE_TEAL_GLASS("slate_teal_glass");

    companion object {
        fun fromWire(raw: String?): GymThemeId = SLATE_TEAL_GLASS
    }
}

enum class GlassThemeVariation(val wireName: String, val displayName: String) {
    FOLLOW_SYSTEM("follow_system", "Default"),
    DARK("dark", "Default"),
    WHITE("white", "Default"),
    OLED_BLACK("oled_black", "Default"),
    PITCH_BLACK("pitch_black", "Default");

    companion object {
        fun fromWire(raw: String?): GlassThemeVariation = FOLLOW_SYSTEM
    }
}

data class GymThemeSpec(
    val id: GymThemeId,
    val name: String,
    val subtitle: String,
    val badgeLabel: String,
    @DrawableRes val pausedBackdropResId: Int = 0,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val background: Color,
    val surface: Color,
    val surfaceContainer: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color,
    val cardTint: Color,
    val cardBorderTint: Color,
    val backdropTopTint: Color,
    val backdropMidTint: Color,
    val backdropGlow: Color,
    val onSurface: Color = Color.White,
    val onSurfaceVariant: Color = Color(0xFFD1DFDC),
    val isLight: Boolean = false
)

object GymThemeCatalog {
    val default: GymThemeSpec = GymThemeSpec(
        id = GymThemeId.SLATE_TEAL_GLASS,
        name = "Slate Mist",
        subtitle = "Unified frosted slate-teal glass aesthetic",
        badgeLabel = "Slate",
        pausedBackdropResId = R.drawable.img_backdrop_glass_studio_1798837593193,
        primary = Color(0xFFFF7A1A), // Warm tangerine accent from reference rings/badges
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF0B2C2F), // Deep pine-teal pill/container
        secondary = Color(0xFFAAD0C9), // Soft sage mist highlight
        onSecondary = Color(0xFF0B2C2F),
        secondaryContainer = Color(0xFF1B3B3C),
        tertiary = Color(0xFF2FB872), // Crisp emerald optimal indicator
        onTertiary = Color(0xFFFFFFFF),
        background = Color(0xFF2E494A),
        surface = Color(0xFF223B3C),
        surfaceContainer = Color(0xFF2C4A4B),
        surfaceHigh = Color(0xFF3A5C5C),
        surfaceHighest = Color(0xFF4C7170),
        cardTint = Color(0xB8213A3B), // Frosted slate-glass with high contrast for white text
        cardBorderTint = Color(0x88FFFFFF), // Crisp pearl specular glass rim
        backdropTopTint = Color(0xFF355252),
        backdropMidTint = Color(0xFF5A7977),
        backdropGlow = Color(0xFFB7C9C5),
        onSurface = Color(0xFFF6FAF9),
        onSurfaceVariant = Color(0xFFD1DFDC),
        isLight = false
    )

    val themes: List<GymThemeSpec> = listOf(default)

    fun findById(id: GymThemeId): GymThemeSpec = default
}

object GymThemeManager {
    private val singleThemeFlow = MutableStateFlow(GymThemeId.SLATE_TEAL_GLASS)
    private val singleVariationFlow = MutableStateFlow(GlassThemeVariation.DARK)

    fun observe(context: Context): StateFlow<GymThemeId> = singleThemeFlow.asStateFlow()

    fun observeVariation(context: Context): StateFlow<GlassThemeVariation> = singleVariationFlow.asStateFlow()

    fun setTheme(context: Context, id: GymThemeId) {
        // Unified single theme — no theme switching
    }

    fun setVariation(context: Context, variation: GlassThemeVariation) {
        // Unified single theme — no theme variation switching
    }

    fun applyVariation(spec: GymThemeSpec, variation: GlassThemeVariation, isSystemDark: Boolean): GymThemeSpec =
        GymThemeCatalog.default
}
