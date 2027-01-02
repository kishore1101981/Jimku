package com.example.data

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class GymThemeId(val wireName: String) {
    PERFECT_SHAPE("perfect_shape"),
    SPORTSWEAR_PRO("sportswear_pro"),
    PROTEIN_FUEL("protein_fuel"),
    FAST_FIT_FEARLESS("fast_fit_fearless"),
    DEFINE_YOUR_GOAL("define_your_goal"),
    TRAINER_DUOTONE("trainer_duotone"),
    UV_GLOW_FLOW("uv_glow_flow");

    companion object {
        fun fromWire(raw: String?): GymThemeId =
            entries.firstOrNull { it.wireName == raw } ?: SPORTSWEAR_PRO
    }
}

data class GymThemeSpec(
    val id: GymThemeId,
    val name: String,
    val subtitle: String,
    val badgeLabel: String,
    @DrawableRes val pausedBackdropResId: Int,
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
        // Screenshot 1: Deep crimson grunge boxing gym + dark royal navy bottom edge
        GymThemeSpec(
            id = GymThemeId.PERFECT_SHAPE,
            name = "Perfect Shape",
            subtitle = "Crimson boxing concrete & deep midnight navy",
            badgeLabel = "Boxing",
            pausedBackdropResId = R.drawable.img_backdrop_boxing_arena_1798837593984,
            primary = Color(0xFFE03E36),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF561316),
            secondary = Color(0xFF394989),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFF1E2649),
            tertiary = Color(0xFFFF7A45),
            onTertiary = Color(0xFF1F0900),
            background = Color(0xFF17080C),
            surface = Color(0xFF250D13),
            surfaceContainer = Color(0xFF32131B),
            surfaceHigh = Color(0xFF411B24),
            surfaceHighest = Color(0xFF52242F),
            cardTint = Color(0x463B131C),
            cardBorderTint = Color(0x5AE03E36),
            backdropTopTint = Color(0xFF5C151B),
            backdropMidTint = Color(0xFF3E1019),
            backdropGlow = Color(0xFFE03E36)
        ),
        // Screenshot 2: Electric royal cobalt sportswear + crisp white + neon volt tag
        GymThemeSpec(
            id = GymThemeId.SPORTSWEAR_PRO,
            name = "Sportswear Pro",
            subtitle = "Electric cobalt sprint blue & neon volt badge",
            badgeLabel = "Velocity",
            pausedBackdropResId = R.drawable.img_backdrop_glass_studio_1798837593193,
            primary = Color(0xFF3B66FF),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF19317A),
            secondary = Color(0xFFE2FF1A),
            onSecondary = Color(0xFF111600),
            secondaryContainer = Color(0xFF2B3408),
            tertiary = Color(0xFFF3F6FA),
            onTertiary = Color(0xFF0E162B),
            background = Color(0xFF0B1124),
            surface = Color(0xFF121C3A),
            surfaceContainer = Color(0xFF1A2852),
            surfaceHigh = Color(0xFF24356B),
            surfaceHighest = Color(0xFF2F4485),
            cardTint = Color(0x441B2D66),
            cardBorderTint = Color(0x5C5C84FF),
            backdropTopTint = Color(0xFF2649CC),
            backdropMidTint = Color(0xFF162766),
            backdropGlow = Color(0xFF4C76FF)
        ),
        // Screenshot 3: Matte titanium concrete grey + electric lime nutrition cap
        GymThemeSpec(
            id = GymThemeId.PROTEIN_FUEL,
            name = "Protein Fuel",
            subtitle = "Matte titanium slate & electric protein lime",
            badgeLabel = "Nutrition",
            pausedBackdropResId = R.drawable.img_backdrop_slate_led_gym_1798837594030,
            primary = Color(0xFF8BE024),
            onPrimary = Color(0xFF0D1A00),
            primaryContainer = Color(0xFF2A420D),
            secondary = Color(0xFFD6DAE0),
            onSecondary = Color(0xFF16181A),
            secondaryContainer = Color(0xFF33363A),
            tertiary = Color(0xFFA3E635),
            onTertiary = Color(0xFF0F1B02),
            background = Color(0xFF171819),
            surface = Color(0xFF242628),
            surfaceContainer = Color(0xFF313437),
            surfaceHigh = Color(0xFF3E4246),
            surfaceHighest = Color(0xFF4D5257),
            cardTint = Color(0x4A2E3134),
            cardBorderTint = Color(0x548BE024),
            backdropTopTint = Color(0xFF3B3E40),
            backdropMidTint = Color(0xFF27292B),
            backdropGlow = Color(0xFF8BE024)
        ),
        // Screenshot 4: Midnight runner indigo + athletic olive-lime play accent
        GymThemeSpec(
            id = GymThemeId.FAST_FIT_FEARLESS,
            name = "Fast Fit Fearless",
            subtitle = "Midnight runner indigo & electric olive-lime",
            badgeLabel = "Sprint",
            pausedBackdropResId = R.drawable.img_backdrop_glass_studio_1798837593193,
            primary = Color(0xFF7CB818),
            onPrimary = Color(0xFF0B1400),
            primaryContainer = Color(0xFF2A3D0B),
            secondary = Color(0xFF7B84C4),
            onSecondary = Color(0xFF0E1024),
            secondaryContainer = Color(0xFF232752),
            tertiary = Color(0xFF9BE12B),
            onTertiary = Color(0xFF0D1700),
            background = Color(0xFF0E0F24),
            surface = Color(0xFF171936),
            surfaceContainer = Color(0xFF20234A),
            surfaceHigh = Color(0xFF2B2E5E),
            surfaceHighest = Color(0xFF373B75),
            cardTint = Color(0x461F2248),
            cardBorderTint = Color(0x527CB818),
            backdropTopTint = Color(0xFF1D2047),
            backdropMidTint = Color(0xFF151734),
            backdropGlow = Color(0xFF7CB818)
        ),
        // Screenshot 5: Studio mint emerald + athletic orange-red sneaker spark
        GymThemeSpec(
            id = GymThemeId.DEFINE_YOUR_GOAL,
            name = "Define Your Goal",
            subtitle = "Clean studio mint emerald & athletic crimson",
            badgeLabel = "Studio",
            pausedBackdropResId = R.drawable.img_backdrop_oak_sanctuary_1798837593005,
            primary = Color(0xFF19C96E),
            onPrimary = Color(0xFF021C0E),
            primaryContainer = Color(0xFF0E3E26),
            secondary = Color(0xFFE8EEF2),
            onSecondary = Color(0xFF14191E),
            secondaryContainer = Color(0xFF273136),
            tertiary = Color(0xFFFF4A26),
            onTertiary = Color(0xFFFFFFFF),
            background = Color(0xFF101716),
            surface = Color(0xFF192422),
            surfaceContainer = Color(0xFF22302D),
            surfaceHigh = Color(0xFF2D3E3A),
            surfaceHighest = Color(0xFF384D48),
            cardTint = Color(0x4422302D),
            cardBorderTint = Color(0x5219C96E),
            backdropTopTint = Color(0xFF2A3B38),
            backdropMidTint = Color(0xFF1A2624),
            backdropGlow = Color(0xFF19C96E)
        ),
        // Screenshot 6: Lavender-coral trainer duotone + lime & cyan bar
        GymThemeSpec(
            id = GymThemeId.TRAINER_DUOTONE,
            name = "Trainer Duotone",
            subtitle = "Lilac-coral duotone & tri-color cyan-lime",
            badgeLabel = "Trainer",
            pausedBackdropResId = R.drawable.img_backdrop_oak_sanctuary_1798837593005,
            primary = Color(0xFFF24B4B),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF541822),
            secondary = Color(0xFF3CD6DD),
            onSecondary = Color(0xFF031F22),
            secondaryContainer = Color(0xFF143C40),
            tertiary = Color(0xFF8CD900),
            onTertiary = Color(0xFF101A00),
            background = Color(0xFF1A1426),
            surface = Color(0xFF261D36),
            surfaceContainer = Color(0xFF332647),
            surfaceHigh = Color(0xFF42315C),
            surfaceHighest = Color(0xFF523D72),
            cardTint = Color(0x48382342),
            cardBorderTint = Color(0x5AF24B4B),
            backdropTopTint = Color(0xFF6B538C),
            backdropMidTint = Color(0xFF59253B),
            backdropGlow = Color(0xFFF24B4B)
        ),
        // Screenshot 7: Bioluminescent pitch-black UV cyan + magenta glow
        GymThemeSpec(
            id = GymThemeId.UV_GLOW_FLOW,
            name = "UV Glow Flow",
            subtitle = "Pitch-black UV neon cyan & ultraviolet glow",
            badgeLabel = "UV Flow",
            pausedBackdropResId = R.drawable.img_backdrop_uv_lounge_1798837594096,
            primary = Color(0xFF00E8FF),
            onPrimary = Color(0xFF001A1F),
            primaryContainer = Color(0xFF073A46),
            secondary = Color(0xFFD946EF),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFF42124D),
            tertiary = Color(0xFF7C3AED),
            onTertiary = Color(0xFFFFFFFF),
            background = Color(0xFF04040A),
            surface = Color(0xFF0B0A18),
            surfaceContainer = Color(0xFF131126),
            surfaceHigh = Color(0xFF1C1938),
            surfaceHighest = Color(0xFF26224D),
            cardTint = Color(0x46100E24),
            cardBorderTint = Color(0x6000E8FF),
            backdropTopTint = Color(0xFF0B081C),
            backdropMidTint = Color(0xFF140B29),
            backdropGlow = Color(0xFF00E8FF)
        )
    )

    val default: GymThemeSpec = themes.first { it.id == GymThemeId.SPORTSWEAR_PRO }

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
            .getString(KEY_SELECTED_THEME, GymThemeId.SPORTSWEAR_PRO.wireName)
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
