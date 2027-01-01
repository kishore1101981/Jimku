package com.example.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class GymThemeId(val wireName: String) {
    COBALT_GLASS("cobalt_glass"),
    IRON_VOLT("iron_volt"),
    CRIMSON_BARBELL("crimson_barbell"),
    EMERALD_PULSE("emerald_pulse"),
    AMBER_FOUNDRY("amber_foundry"),
    ULTRAVIOLET_NIGHT("ultraviolet_night");

    companion object {
        fun fromWire(raw: String?): GymThemeId =
            entries.firstOrNull { it.wireName == raw } ?: COBALT_GLASS
    }
}

data class GymThemeSpec(
    val id: GymThemeId,
    val name: String,
    val subtitle: String,
    val badgeLabel: String,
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
    val backdropGlow: Color
)

object GymThemeCatalog {
    val themes: List<GymThemeSpec> = listOf(
        GymThemeSpec(
            id = GymThemeId.COBALT_GLASS,
            name = "Cobalt Glass",
            subtitle = "Smoked slate & liquid cobalt focus",
            badgeLabel = "Classic",
            primary = Color(0xFF4A82F5),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF1B3258),
            secondary = Color(0xFF9AC2EC),
            onSecondary = Color(0xFF0E141B),
            secondaryContainer = Color(0xFF1E3144),
            tertiary = Color(0xFF34B368),
            onTertiary = Color(0xFFFFFFFF),
            background = Color(0xFF10151A),
            surface = Color(0xFF192028),
            surfaceContainer = Color(0xFF212932),
            surfaceHigh = Color(0xFF2A343F),
            surfaceHighest = Color(0xFF35404D),
            cardTint = Color(0x3625303A),
            cardBorderTint = Color(0x3BFFFFFF),
            backdropTopTint = Color(0xFF1F2730),
            backdropMidTint = Color(0xFF28313A),
            backdropGlow = Color(0xFF4A82F5)
        ),
        GymThemeSpec(
            id = GymThemeId.IRON_VOLT,
            name = "Iron Volt",
            subtitle = "High-voltage gym floor & neon lime energy",
            badgeLabel = "PR Mode",
            primary = Color(0xFFC8FF2E),
            onPrimary = Color(0xFF101600),
            primaryContainer = Color(0xFF2A3808),
            secondary = Color(0xFF38BDF8),
            onSecondary = Color(0xFF041A24),
            secondaryContainer = Color(0xFF123244),
            tertiary = Color(0xFFFFB020),
            onTertiary = Color(0xFF1A1100),
            background = Color(0xFF0C1014),
            surface = Color(0xFF141B20),
            surfaceContainer = Color(0xFF1C252C),
            surfaceHigh = Color(0xFF253038),
            surfaceHighest = Color(0xFF313E48),
            cardTint = Color(0x3A1D262B),
            cardBorderTint = Color(0x4CC8FF2E),
            backdropTopTint = Color(0xFF151E22),
            backdropMidTint = Color(0xFF1D282C),
            backdropGlow = Color(0xFFC8FF2E)
        ),
        GymThemeSpec(
            id = GymThemeId.CRIMSON_BARBELL,
            name = "Crimson Barbell",
            subtitle = "Competition iron, crimson plates & gold chalk",
            badgeLabel = "Power",
            primary = Color(0xFFEF4444),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF4C1418),
            secondary = Color(0xFFF59E0B),
            onSecondary = Color(0xFF1B1102),
            secondaryContainer = Color(0xFF3E290A),
            tertiary = Color(0xFFFB7185),
            onTertiary = Color(0xFF1F060C),
            background = Color(0xFF140D10),
            surface = Color(0xFF1F1519),
            surfaceContainer = Color(0xFF291C21),
            surfaceHigh = Color(0xFF35252B),
            surfaceHighest = Color(0xFF433037),
            cardTint = Color(0x3C2B1A20),
            cardBorderTint = Color(0x4AEF4444),
            backdropTopTint = Color(0xFF261519),
            backdropMidTint = Color(0xFF301B20),
            backdropGlow = Color(0xFFEF4444)
        ),
        GymThemeSpec(
            id = GymThemeId.EMERALD_PULSE,
            name = "Emerald Pulse",
            subtitle = "Metabolic conditioning & cool mint clarity",
            badgeLabel = "Cardio",
            primary = Color(0xFF10B981),
            onPrimary = Color(0xFF021A12),
            primaryContainer = Color(0xFF0D3B2C),
            secondary = Color(0xFF5EEAD4),
            onSecondary = Color(0xFF05201C),
            secondaryContainer = Color(0xFF123B36),
            tertiary = Color(0xFF38BDF8),
            onTertiary = Color(0xFF031824),
            background = Color(0xFF0B1613),
            surface = Color(0xFF13221D),
            surfaceContainer = Color(0xFF1B2E28),
            surfaceHigh = Color(0xFF243B34),
            surfaceHighest = Color(0xFF2F4A42),
            cardTint = Color(0x38192E27),
            cardBorderTint = Color(0x4810B981),
            backdropTopTint = Color(0xFF142822),
            backdropMidTint = Color(0xFF1A332B),
            backdropGlow = Color(0xFF10B981)
        ),
        GymThemeSpec(
            id = GymThemeId.AMBER_FOUNDRY,
            name = "Amber Foundry",
            subtitle = "Old-school golden iron & bronze contrast",
            badgeLabel = "Classic Iron",
            primary = Color(0xFFF59E0B),
            onPrimary = Color(0xFF1A1002),
            primaryContainer = Color(0xFF442C07),
            secondary = Color(0xFF2DD4BF),
            onSecondary = Color(0xFF041D1A),
            secondaryContainer = Color(0xFF123834),
            tertiary = Color(0xFFFB923C),
            onTertiary = Color(0xFF1F0E03),
            background = Color(0xFF15110B),
            surface = Color(0xFF201A12),
            surfaceContainer = Color(0xFF2B2318),
            surfaceHigh = Color(0xFF372E20),
            surfaceHighest = Color(0xFF453A2A),
            cardTint = Color(0x3C2D2417),
            cardBorderTint = Color(0x4AF59E0B),
            backdropTopTint = Color(0xFF261F14),
            backdropMidTint = Color(0xFF302719),
            backdropGlow = Color(0xFFF59E0B)
        ),
        GymThemeSpec(
            id = GymThemeId.ULTRAVIOLET_NIGHT,
            name = "Ultraviolet Grind",
            subtitle = "Late-night heavy sessions & electric violet",
            badgeLabel = "Night Shift",
            primary = Color(0xFF8B5CF6),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF2E1B59),
            secondary = Color(0xFF22D3EE),
            onSecondary = Color(0xFF041D22),
            secondaryContainer = Color(0xFF113842),
            tertiary = Color(0xFFEC4899),
            onTertiary = Color(0xFFFFFFFF),
            background = Color(0xFF100D1B),
            surface = Color(0xFF191429),
            surfaceContainer = Color(0xFF231D38),
            surfaceHigh = Color(0xFF2E2647),
            surfaceHighest = Color(0xFF3B3159),
            cardTint = Color(0x3C241C3D),
            cardBorderTint = Color(0x4A8B5CF6),
            backdropTopTint = Color(0xFF1B1430),
            backdropMidTint = Color(0xFF241B3E),
            backdropGlow = Color(0xFF8B5CF6)
        )
    )

    val default: GymThemeSpec = themes.first()

    fun findById(id: GymThemeId): GymThemeSpec =
        themes.firstOrNull { it.id == id } ?: default
}

object GymThemeManager {
    private const val PREFS_NAME = "jimku_gym_theme_prefs"
    private const val KEY_SELECTED_THEME = "selected_gym_theme_id"

    @Volatile
    private var stateFlow: MutableStateFlow<GymThemeId>? = null

    fun observe(context: Context): StateFlow<GymThemeId> {
        val existing = stateFlow
        if (existing != null) return existing.asStateFlow()
        return synchronized(this) {
            stateFlow ?: MutableStateFlow(readSavedId(context.applicationContext)).also {
                stateFlow = it
            }
        }.asStateFlow()
    }

    private fun readSavedId(context: Context): GymThemeId {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SELECTED_THEME, GymThemeId.COBALT_GLASS.wireName)
        return GymThemeId.fromWire(raw)
    }

    fun setTheme(context: Context, id: GymThemeId) {
        val appCtx = context.applicationContext
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SELECTED_THEME, id.wireName)
            .apply()
        val current = stateFlow
        if (current != null) {
            current.value = id
        } else {
            synchronized(this) {
                stateFlow = MutableStateFlow(id)
            }
        }
    }
}
