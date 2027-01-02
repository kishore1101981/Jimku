package com.example.data

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class GymIconPackId(val wireName: String) {
    LIQUID_FROST("liquid_frost"),
    NOTHING_BLACK("nothing_black"),
    COLOR_OS_GLASS("color_os_glass"),
    NOTHING_REDLINE("nothing_redline");

    companion object {
        fun fromWire(raw: String?): GymIconPackId =
            entries.firstOrNull { it.wireName == raw } ?: LIQUID_FROST
    }
}

data class GymIconPackSpec(
    val id: GymIconPackId,
    val name: String,
    val subtitle: String,
    val badgeLabel: String,
    val tileSurface: Color,
    val tileAccent: Color,
    val glyphTint: Color,
    val cornerRadiusDp: Int
)

object GymIconPackCatalog {
    val packs: List<GymIconPackSpec> = listOf(
        GymIconPackSpec(
            id = GymIconPackId.LIQUID_FROST,
            name = "Liquid Frost",
            subtitle = "Translucent frosted glass squircles with specular rims",
            badgeLabel = "Glass",
            tileSurface = Color(0x38FFFFFF),
            tileAccent = Color(0xFF4C76FF),
            glyphTint = Color.White,
            cornerRadiusDp = 16
        ),
        GymIconPackSpec(
            id = GymIconPackId.NOTHING_BLACK,
            name = "Nothing Black",
            subtitle = "Matte obsidian squircles with dotted white orbital rings",
            badgeLabel = "Dot Matrix",
            tileSurface = Color(0xFF0E0F12),
            tileAccent = Color.White,
            glyphTint = Color.White,
            cornerRadiusDp = 15
        ),
        GymIconPackSpec(
            id = GymIconPackId.COLOR_OS_GLASS,
            name = "ColorOS Glass",
            subtitle = "Layered soft frosted circles with vibrant capsule pops",
            badgeLabel = "Fluid",
            tileSurface = Color(0x52FFFFFF),
            tileAccent = Color(0xFF2E6BFF),
            glyphTint = Color.White,
            cornerRadiusDp = 26
        ),
        GymIconPackSpec(
            id = GymIconPackId.NOTHING_REDLINE,
            name = "Nothing Redline",
            subtitle = "Obsidian charcoal pills with Signal Red circular accents",
            badgeLabel = "OS Pack",
            tileSurface = Color(0xFF141517),
            tileAccent = Color(0xFFD71920),
            glyphTint = Color.White,
            cornerRadiusDp = 24
        )
    )

    val default: GymIconPackSpec = packs.first()

    fun findById(id: GymIconPackId): GymIconPackSpec =
        packs.firstOrNull { it.id == id } ?: default
}

val LocalIconPack = staticCompositionLocalOf { GymIconPackId.LIQUID_FROST }

object IconPackManager {
    private const val PREFS_NAME = "jimku_icon_pack_prefs"
    private const val KEY_SELECTED_PACK = "selected_icon_pack_id"

    @Volatile
    private var stateFlow: MutableStateFlow<GymIconPackId>? = null

    fun observe(context: Context): StateFlow<GymIconPackId> {
        val existing = stateFlow
        if (existing != null) return existing.asStateFlow()
        return synchronized(this) {
            stateFlow ?: MutableStateFlow(readSavedId(context.applicationContext)).also {
                stateFlow = it
            }
        }.asStateFlow()
    }

    private fun readSavedId(context: Context): GymIconPackId {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SELECTED_PACK, GymIconPackId.LIQUID_FROST.wireName)
        return GymIconPackId.fromWire(raw)
    }

    fun setIconPack(context: Context, id: GymIconPackId) {
        val appCtx = context.applicationContext
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SELECTED_PACK, id.wireName)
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
