package com.example.data

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class GymThemeId(val wireName: String) {
    COLOR_OS_SUNSET("color_os_sunset"),
    TWILIGHT_VIOLET("twilight_violet"),
    AQUA_GLACIER("aqua_glacier"),
    SOLAR_QUARTZ("solar_quartz");

    companion object {
        fun fromWire(raw: String?): GymThemeId =
            entries.firstOrNull { it.wireName == raw } ?: COLOR_OS_SUNSET
    }
}

enum class GlassThemeVariation(val wireName: String, val displayName: String) {
    FOLLOW_SYSTEM("follow_system", "Follow System"),
    DARK("dark", "Dark"),
    WHITE("white", "White"),
    OLED_BLACK("oled_black", "OLED Black"),
    PITCH_BLACK("pitch_black", "Pitch Black");

    companion object {
        fun fromWire(raw: String?): GlassThemeVariation =
            entries.firstOrNull { it.wireName == raw } ?: FOLLOW_SYSTEM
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
    val onSurfaceVariant: Color = Color(0xFFB0B8C4),
    val isLight: Boolean = false
)

object GymThemeCatalog {
    val themes: List<GymThemeSpec> = listOf(
        GymThemeSpec(
            id = GymThemeId.COLOR_OS_SUNSET,
            name = "ColorOS Sunset",
            subtitle = "Translucent frosted glass with warm orange-magenta glow",
            badgeLabel = "Glass",
            pausedBackdropResId = R.drawable.img_backdrop_glass_studio_1798837593193,
            primary = Color(0xFFFF6B35),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF5A1E08),
            secondary = Color(0xFFFF8FA3),
            onSecondary = Color(0xFF2A0008),
            secondaryContainer = Color(0xFF5E1729),
            tertiary = Color(0xFFFFD166),
            onTertiary = Color(0xFF261C00),
            background = Color(0xFF0C0B12),
            surface = Color(0xFF161424),
            surfaceContainer = Color(0xFF221F36),
            surfaceHigh = Color(0xFF302B4C),
            surfaceHighest = Color(0xFF3F3864),
            cardTint = Color(0x40FFFFFF),
            cardBorderTint = Color(0x5AFF6B35),
            backdropTopTint = Color(0xFF3D1E4D),
            backdropMidTint = Color(0xFF221236),
            backdropGlow = Color(0xFFFF6B35),
            onSurface = Color.White,
            onSurfaceVariant = Color(0xFFB0B8C4),
            isLight = false
        ),
        GymThemeSpec(
            id = GymThemeId.TWILIGHT_VIOLET,
            name = "Twilight Violet",
            subtitle = "Deep indigo frosted glass with electric purple & neon cyan rim",
            badgeLabel = "Twilight",
            pausedBackdropResId = R.drawable.img_backdrop_glass_studio_1798837593193,
            primary = Color(0xFF8B5CF6),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF2D1B69),
            secondary = Color(0xFF06B6D4),
            onSecondary = Color(0xFF001A24),
            secondaryContainer = Color(0xFF0E3E4D),
            tertiary = Color(0xFFEC4899),
            onTertiary = Color(0xFFFFFFFF),
            background = Color(0xFF090A14),
            surface = Color(0xFF131526),
            surfaceContainer = Color(0xFF1D213B),
            surfaceHigh = Color(0xFF2A2F54),
            surfaceHighest = Color(0xFF383F6E),
            cardTint = Color(0x3CFFFFFF),
            cardBorderTint = Color(0x5A8B5CF6),
            backdropTopTint = Color(0xFF261F52),
            backdropMidTint = Color(0xFF13102E),
            backdropGlow = Color(0xFF8B5CF6),
            onSurface = Color.White,
            onSurfaceVariant = Color(0xFFB0B8C4),
            isLight = false
        ),
        GymThemeSpec(
            id = GymThemeId.AQUA_GLACIER,
            name = "Aqua Glacier",
            subtitle = "Crisp translucent cyan glass with specular ice highlights",
            badgeLabel = "Glacier",
            pausedBackdropResId = R.drawable.img_backdrop_glass_studio_1798837593193,
            primary = Color(0xFF00D2FF),
            onPrimary = Color(0xFF001F29),
            primaryContainer = Color(0xFF004359),
            secondary = Color(0xFF38BDF8),
            onSecondary = Color(0xFF031824),
            secondaryContainer = Color(0xFF0F3A52),
            tertiary = Color(0xFF34D399),
            onTertiary = Color(0xFF022618),
            background = Color(0xFF080E14),
            surface = Color(0xFF101C26),
            surfaceContainer = Color(0xFF1A2B38),
            surfaceHigh = Color(0xFF253C4D),
            surfaceHighest = Color(0xFF314F64),
            cardTint = Color(0x40FFFFFF),
            cardBorderTint = Color(0x5A00D2FF),
            backdropTopTint = Color(0xFF0D2E42),
            backdropMidTint = Color(0xFF071B26),
            backdropGlow = Color(0xFF00D2FF),
            onSurface = Color.White,
            onSurfaceVariant = Color(0xFFB0B8C4),
            isLight = false
        ),
        GymThemeSpec(
            id = GymThemeId.SOLAR_QUARTZ,
            name = "Solar Quartz",
            subtitle = "Matte amber & golden quartz glass with warm luminescence",
            badgeLabel = "Quartz",
            pausedBackdropResId = R.drawable.img_backdrop_glass_studio_1798837593193,
            primary = Color(0xFFF59E0B),
            onPrimary = Color(0xFF261800),
            primaryContainer = Color(0xFF593800),
            secondary = Color(0xFFFB923C),
            onSecondary = Color(0xFF2E1300),
            secondaryContainer = Color(0xFF612E05),
            tertiary = Color(0xFFF43F5E),
            onTertiary = Color(0xFFFFFFFF),
            background = Color(0xFF0F0D0A),
            surface = Color(0xFF1C1712),
            surfaceContainer = Color(0xFF2B231B),
            surfaceHigh = Color(0xFF3D3227),
            surfaceHighest = Color(0xFF524334),
            cardTint = Color(0x40FFFFFF),
            cardBorderTint = Color(0x5AF59E0B),
            backdropTopTint = Color(0xFF472D11),
            backdropMidTint = Color(0xFF241607),
            backdropGlow = Color(0xFFF59E0B),
            onSurface = Color.White,
            onSurfaceVariant = Color(0xFFB0B8C4),
            isLight = false
        )
    )

    val default: GymThemeSpec = themes.first()

    fun findById(id: GymThemeId): GymThemeSpec =
        themes.firstOrNull { it.id == id } ?: default
}

object GymThemeManager {
    private const val PREFS_NAME = "jimku_gym_theme_prefs"
    private const val KEY_SELECTED_THEME = "selected_gym_theme_id"
    private const val KEY_SELECTED_VARIATION = "selected_gym_theme_variation"

    @Volatile
    private var themeStateFlow: MutableStateFlow<GymThemeId>? = null

    @Volatile
    private var variationStateFlow: MutableStateFlow<GlassThemeVariation>? = null

    fun observe(context: Context): StateFlow<GymThemeId> {
        val existing = themeStateFlow
        if (existing != null) return existing.asStateFlow()
        return synchronized(this) {
            themeStateFlow ?: MutableStateFlow(readSavedThemeId(context.applicationContext)).also {
                themeStateFlow = it
            }
        }.asStateFlow()
    }

    fun observeVariation(context: Context): StateFlow<GlassThemeVariation> {
        val existing = variationStateFlow
        if (existing != null) return existing.asStateFlow()
        return synchronized(this) {
            variationStateFlow ?: MutableStateFlow(readSavedVariation(context.applicationContext)).also {
                variationStateFlow = it
            }
        }.asStateFlow()
    }

    private fun readSavedThemeId(context: Context): GymThemeId {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SELECTED_THEME, GymThemeId.COLOR_OS_SUNSET.wireName)
        return GymThemeId.fromWire(raw)
    }

    private fun readSavedVariation(context: Context): GlassThemeVariation {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SELECTED_VARIATION, GlassThemeVariation.FOLLOW_SYSTEM.wireName)
        return GlassThemeVariation.fromWire(raw)
    }

    fun setTheme(context: Context, id: GymThemeId) {
        val appCtx = context.applicationContext
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SELECTED_THEME, id.wireName)
            .apply()
        val current = themeStateFlow
        if (current != null) {
            current.value = id
        } else {
            synchronized(this) {
                themeStateFlow = MutableStateFlow(id)
            }
        }
    }

    fun setVariation(context: Context, variation: GlassThemeVariation) {
        val appCtx = context.applicationContext
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SELECTED_VARIATION, variation.wireName)
            .apply()
        val current = variationStateFlow
        if (current != null) {
            current.value = variation
        } else {
            synchronized(this) {
                variationStateFlow = MutableStateFlow(variation)
            }
        }
    }

    fun applyVariation(spec: GymThemeSpec, variation: GlassThemeVariation, isSystemDark: Boolean): GymThemeSpec {
        return when (variation) {
            GlassThemeVariation.DARK -> spec.copy(onSurface = Color.White, onSurfaceVariant = Color(0xFFB0B8C4), isLight = false)
            GlassThemeVariation.WHITE -> spec.copy(
                background = Color(0xFFF2F4F8),
                surface = Color(0xFFFFFFFF),
                surfaceContainer = Color(0xFFE4E9F0),
                surfaceHigh = Color(0xFFD6DBE4),
                surfaceHighest = Color(0xFFC5CCD8),
                cardTint = Color(0x30FFFFFF),
                cardBorderTint = spec.primary.copy(alpha = 0.5f),
                onSurface = Color(0xFF11141C),
                onSurfaceVariant = Color(0xFF565E6C),
                isLight = true
            )
            GlassThemeVariation.OLED_BLACK -> spec.copy(
                background = Color(0xFF000000),
                surface = Color(0xFF0A0A0A),
                surfaceContainer = Color(0xFF141414),
                surfaceHigh = Color(0xFF1F1F1F),
                surfaceHighest = Color(0xFF2B2B2B),
                cardTint = Color(0x60000000),
                cardBorderTint = spec.primary.copy(alpha = 0.6f),
                onSurface = Color.White,
                onSurfaceVariant = Color(0xFFB0B8C4),
                isLight = false
            )
            GlassThemeVariation.PITCH_BLACK -> spec.copy(
                background = Color(0xFF020203),
                surface = Color(0xFF0E0E12),
                surfaceContainer = Color(0xFF181820),
                surfaceHigh = Color(0xFF22222C),
                surfaceHighest = Color(0xFF2E2E3A),
                cardTint = Color(0x60020203),
                cardBorderTint = spec.primary.copy(alpha = 0.6f),
                onSurface = Color.White,
                onSurfaceVariant = Color(0xFFB0B8C4),
                isLight = false
            )
            GlassThemeVariation.FOLLOW_SYSTEM -> {
                if (!isSystemDark) {
                    spec.copy(
                        background = Color(0xFFF2F4F8),
                        surface = Color(0xFFFFFFFF),
                        surfaceContainer = Color(0xFFE4E9F0),
                        surfaceHigh = Color(0xFFD6DBE4),
                        surfaceHighest = Color(0xFFC5CCD8),
                        cardTint = Color(0x30FFFFFF),
                        cardBorderTint = spec.primary.copy(alpha = 0.5f),
                        onSurface = Color(0xFF11141C),
                        onSurfaceVariant = Color(0xFF565E6C),
                        isLight = true
                    )
                } else {
                    spec.copy(onSurface = Color.White, onSurfaceVariant = Color(0xFFB0B8C4), isLight = false)
                }
            }
        }
    }
}
