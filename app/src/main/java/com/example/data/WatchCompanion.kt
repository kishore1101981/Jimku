package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.SteelCyan
import com.example.ui.theme.VioletSleep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class WatchShape { ROUND, SQUIRCLE }

data class SmartWatchOption(
    val id: String,
    val brand: String,
    val models: String,
    val osLabel: String,
    val shape: WatchShape,
    val accent: Color,
    val wearOsNative: Boolean,
    val companionAppName: String,
    val companionPackage: String?,
    val companionStoreQuery: String,
    val setupSteps: List<String>,
    val companionNote: String
)

object WatchCatalog {
    val options: List<SmartWatchOption> = listOf(
        SmartWatchOption(
            id = "samsung",
            brand = "Samsung",
            models = "Galaxy Watch Ultra, 7, 6, 5, 4",
            osLabel = "One UI Watch • Wear OS 5",
            shape = WatchShape.ROUND,
            accent = Color(0xFF3E8BFF),
            wearOsNative = true,
            companionAppName = "Galaxy Wearable & Samsung Health",
            companionPackage = "com.samsung.android.app.watchmanager",
            companionStoreQuery = "Galaxy Wearable Samsung",
            setupSteps = listOf(
                "Pair your Galaxy Watch via the Galaxy Wearable app on your phone.",
                "Enable Samsung Health + Health Connect sharing for steps, HR, sleep, and cycling.",
                "Install IronCore's Wear OS companion via Play Store multi-APK for live Data Layer sync."
            ),
            companionNote = "Galaxy Watch 4/5/6/7 & Ultra run Wear OS — IronCore syncs steps, cycling, exercises & active workouts directly through the Google Play Services Wearable Data Layer API."
        ),
        SmartWatchOption(
            id = "pixel_watch",
            brand = "Pixel Watch",
            models = "Google Pixel Watch 3, 2, 1",
            osLabel = "Wear OS 5",
            shape = WatchShape.ROUND,
            accent = NeonVolt,
            wearOsNative = true,
            companionAppName = "Google Pixel Watch",
            companionPackage = "com.google.android.apps.wear.companion",
            companionStoreQuery = "Google Pixel Watch",
            setupSteps = listOf(
                "Pair your watch using the Google Pixel Watch companion app.",
                "Connect Fitbit/Health Connect metrics for continuous HR, steps, and sleep.",
                "IronCore pushes active workout timers, sets, cycling, and daily stats via Data Layer."
            ),
            companionNote = "Native Wear OS 5 support via Wearable DataClient (/ironcore/activity/* and /ironcore/watch/*)."
        ),
        SmartWatchOption(
            id = "wear_os",
            brand = "Wear OS",
            models = "TicWatch Pro 5, Fossil Gen 6, Xiaomi Watch 2",
            osLabel = "Wear OS 4/5",
            shape = WatchShape.ROUND,
            accent = Color(0xFF7CF03A),
            wearOsNative = true,
            companionAppName = "Wear OS by Google",
            companionPackage = "com.google.android.wearable.app",
            companionStoreQuery = "Wear OS by Google",
            setupSteps = listOf(
                "Pair your watch with the phone using the Wear OS or Mobvoi/Mi Fitness app.",
                "Install the companion IronCore :wear module via Google Play (multi-APK delivery).",
                "Steps, cycling, rest timers, heart rate, and workouts sync automatically."
            ),
            companionNote = "Google Play delivers the standalone :wear APK separately alongside the phone app — Android apps do not embed or sideload APKs directly inside the phone APK."
        ),
        SmartWatchOption(
            id = "oneplus",
            brand = "OnePlus / Oppo",
            models = "OnePlus Watch 2/3, Oppo Watch X",
            osLabel = "Wear OS 4/5 • Dual-Engine",
            shape = WatchShape.ROUND,
            accent = Color(0xFFFF4D4F),
            wearOsNative = true,
            companionAppName = "OHealth",
            companionPackage = "com.heytap.health.international",
            companionStoreQuery = "OHealth OnePlus Watch",
            setupSteps = listOf(
                "Pair your watch using the OHealth companion app.",
                "Enable Health Connect inside OHealth for steps, cycling, and resting HR.",
                "Use IronCore's Wear OS Data Layer sync for real-time workout mirroring."
            ),
            companionNote = "OnePlus Watch 2/3 & Oppo Watch X run Wear OS in Smart Mode with full Data Layer sync."
        ),
        SmartWatchOption(
            id = "garmin",
            brand = "Garmin",
            models = "Fenix 8, Forerunner, Venu 3, Epix, Instinct",
            osLabel = "Garmin OS",
            shape = WatchShape.ROUND,
            accent = SteelCyan,
            wearOsNative = false,
            companionAppName = "Garmin Connect",
            companionPackage = "com.garmin.android.apps.connectmobile",
            companionStoreQuery = "Garmin Connect",
            setupSteps = listOf(
                "Record heart rate, cycling, and GPS runs in Garmin Connect as usual.",
                "Sync steps & resting HR into IronCore via Health Connect or quick daily update.",
                "Export IronCore CSV / Trainer Reports anytime to analyze alongside Garmin logs."
            ),
            companionNote = "Garmin watches run Garmin OS (not Wear OS APKs). Use Garmin Connect, Health Connect & CSV exports for unified tracking."
        ),
        SmartWatchOption(
            id = "fitbit",
            brand = "Fitbit",
            models = "Charge 6, Sense 2, Versa 4",
            osLabel = "Fitbit OS",
            shape = WatchShape.SQUIRCLE,
            accent = Color(0xFF00BFA5),
            wearOsNative = false,
            companionAppName = "Fitbit",
            companionPackage = "com.fitbit.FitbitMobile",
            companionStoreQuery = "Fitbit app",
            setupSteps = listOf(
                "Enable Health Connect inside the Fitbit app settings.",
                "Track sleep, resting HR, steps, and active calories on your wrist.",
                "Log gym sets, PRs, and AI meal macros right inside IronCore."
            ),
            companionNote = "Fitbit devices sync metrics via Health Connect; no Wear OS APK is installed on Fitbit OS watches."
        ),
        SmartWatchOption(
            id = "amazfit",
            brand = "Amazfit / Zepp",
            models = "Balance, T-Rex 3, Active 2, Bip",
            osLabel = "Zepp OS",
            shape = WatchShape.SQUIRCLE,
            accent = EmberAmber,
            wearOsNative = false,
            companionAppName = "Zepp",
            companionPackage = "com.huami.watch.hmwatchmanager",
            companionStoreQuery = "Zepp Amazfit",
            setupSteps = listOf(
                "Pair your watch with the Zepp app and enable Google Fit / Health Connect sync.",
                "Keep daily steps, cycling, HR, and sleep synced into your unified dashboard.",
                "Use IronCore's live timer and animated guides during strength sessions."
            ),
            companionNote = "Zepp OS watches do not install Wear OS APKs; IronCore provides a matching live dial preview & CSV export."
        ),
        SmartWatchOption(
            id = "huawei",
            brand = "Huawei",
            models = "Watch GT 5, Fit 3, Watch Ultimate",
            osLabel = "HarmonyOS",
            shape = WatchShape.ROUND,
            accent = Color(0xFFFF6E40),
            wearOsNative = false,
            companionAppName = "Huawei Health",
            companionPackage = "com.huawei.health",
            companionStoreQuery = "Huawei Health",
            setupSteps = listOf(
                "Pair your watch using the Huawei Health app.",
                "Sync steps, cycling sessions, and heart rate via Health Sync / CSV bridge.",
                "Track resistance training volume, PRs, and meal macros inside IronCore."
            ),
            companionNote = "HarmonyOS watches cannot run Wear OS APKs; IronCore bridges sessions cleanly through exports & manual sync."
        ),
        SmartWatchOption(
            id = "polar_coros",
            brand = "Polar / Coros",
            models = "Vantage V3, Pace 3, Suunto Race",
            osLabel = "Sport OS",
            shape = WatchShape.ROUND,
            accent = CoralPulse,
            wearOsNative = false,
            companionAppName = "Polar Flow / COROS",
            companionPackage = null,
            companionStoreQuery = "Polar Flow COROS",
            setupSteps = listOf(
                "Use your sport watch for HR zones, VO2 max, cycling power, and endurance telemetry.",
                "Log heavy strength volume and PR milestones in IronCore.",
                "Share combined coach summaries using IronCore's Trainer Report exporter."
            ),
            companionNote = "Designed for endurance athletes pairing sport watches with IronCore's strength & macro database."
        ),
        SmartWatchOption(
            id = "whoop",
            brand = "WHOOP / Oura",
            models = "WHOOP 4.0, Oura Ring Gen 4",
            osLabel = "Recovery Wearable",
            shape = WatchShape.SQUIRCLE,
            accent = Color(0xFFB388FF),
            wearOsNative = false,
            companionAppName = "WHOOP / Oura",
            companionPackage = null,
            companionStoreQuery = "WHOOP Oura",
            setupSteps = listOf(
                "Track HRV, recovery score, and sleep duration in WHOOP or Oura.",
                "Mirror sleep hours and resting HR into IronCore's unified dashboard.",
                "Pair recovery trends with strength PRs, water intake, and meal macros."
            ),
            companionNote = "Screenless recovery bands bridge cleanly with IronCore's unified recovery and training metrics."
        ),
        SmartWatchOption(
            id = "apple_watch",
            brand = "Apple Watch",
            models = "Series 10, Ultra 2, SE",
            osLabel = "watchOS",
            shape = WatchShape.SQUIRCLE,
            accent = VioletSleep,
            wearOsNative = false,
            companionAppName = "Apple Fitness",
            companionPackage = null,
            companionStoreQuery = "Apple Watch Fitness",
            setupSteps = listOf(
                "Track rings and workouts on watchOS when using a dual-device setup.",
                "Export CSV logs from IronCore to merge training blocks across platforms.",
                "Your Firestore account keeps routines, PRs, and meal history accessible everywhere."
            ),
            companionNote = "watchOS cannot run Android Wear OS APKs. Cross-platform CSV export keeps your data portable."
        )
    )

    fun byId(id: String?): SmartWatchOption =
        options.firstOrNull { it.id == id } ?: options.first()
}

private val Context.watchPrefsStore: DataStore<Preferences> by preferencesDataStore(name = "ironcore_watch_prefs")

class WatchPreferences(private val context: Context) {
    private val keySelectedId = stringPreferencesKey("selected_watch_id")
    private val keyAutoSync = booleanPreferencesKey("watch_auto_sync")
    private val keyWaterShortcut = booleanPreferencesKey("watch_water_shortcut")

    val selectedWatchId: Flow<String> = context.watchPrefsStore.data.map { prefs ->
        prefs[keySelectedId] ?: "samsung"
    }

    val autoSyncEnabled: Flow<Boolean> = context.watchPrefsStore.data.map { prefs ->
        prefs[keyAutoSync] ?: true
    }

    val waterShortcutEnabled: Flow<Boolean> = context.watchPrefsStore.data.map { prefs ->
        prefs[keyWaterShortcut] ?: true
    }

    suspend fun selectWatch(id: String) {
        context.watchPrefsStore.edit { it[keySelectedId] = id }
    }

    suspend fun setAutoSync(enabled: Boolean) {
        context.watchPrefsStore.edit { it[keyAutoSync] = enabled }
    }

    suspend fun setWaterShortcut(enabled: Boolean) {
        context.watchPrefsStore.edit { it[keyWaterShortcut] = enabled }
    }
}

object WatchIntentHelper {
    fun openCompanionAppOrStore(context: Context, watch: SmartWatchOption) {
        val pkg = watch.companionPackage
        if (pkg != null) {
            val launch = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                context.startActivity(launch)
                return
            }
            val marketPkg = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
            try {
                context.startActivity(marketPkg)
                return
            } catch (_: Exception) {
                // Fall through to web search
            }
        }
        val query = Uri.encode(watch.companionStoreQuery)
        val marketSearch = Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=$query"))
        try {
            context.startActivity(marketSearch)
        } catch (_: Exception) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/search?q=$query&c=apps")
            )
            context.startActivity(webIntent)
        }
    }

    fun openWearOsPlayStore(context: Context) {
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=Wear+OS+fitness+companion"))
        try {
            context.startActivity(marketIntent)
        } catch (_: Exception) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/search?q=Wear+OS+fitness+companion&c=apps")
            )
            context.startActivity(webIntent)
        }
    }

    fun shareWatchSetupGuide(context: Context, watch: SmartWatchOption) {
        val text = buildString {
            appendLine("IronCore — ${watch.brand} Companion Setup (${watch.osLabel})")
            appendLine("Models: ${watch.models}")
            appendLine("Companion App: ${watch.companionAppName}")
            appendLine()
            watch.setupSteps.forEachIndexed { idx, step ->
                appendLine("${idx + 1}. $step")
            }
            appendLine()
            appendLine(watch.companionNote)
            if (watch.wearOsNative) {
                appendLine()
                appendLine("Android Studio :wear module setup:")
                appendLine("- Add module :wear with minSdk 30 & androidx.wear.compose dependencies")
                appendLine("- Match applicationId: com.aistudio.ironcore.vknqzr")
                appendLine("- Outbound DataClient paths: /ironcore/activity/daily, /cycling, /exercise, /workout")
                appendLine("- Inbound DataClient paths: /ironcore/watch/steps, /heart_rate, /workout")
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "IronCore ${watch.brand} Setup")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share Watch Setup"))
    }
}
