package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.GlassBlue
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassPearl
import com.example.ui.theme.OnGlassPearl
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronOutline
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan

private data class ReleaseNoteEntry(
    val versionTag: String,
    val buildLabel: String,
    val dateLabel: String,
    val title: String,
    val highlights: List<String>,
    val isCurrent: Boolean = false
)

private val releaseHistory = listOf(
    ReleaseNoteEntry(
        versionTag = "v4.9",
        buildLabel = "Build 31",
        dateLabel = "Latest",
        title = "Reliable Auto-Update Pushes, Background APK Pre-Caching & Open-App Alerts",
        highlights = listOf(
            "Added a persistent 2-hour background JobScheduler check that survives device reboots and app updates, silently pre-caching new release APKs and pushing notifications reliably.",
            "Fixed update banners and prompts on app launch so available or cached releases always surface right after the splash screen without resetting the background check schedule.",
            "Added direct APK notification retry handling when notification permission is granted in-app and ensured release mapping checks stay clean."
        ),
        isCurrent = true
    ),
    ReleaseNoteEntry(
        versionTag = "v4.8",
        buildLabel = "Build 30",
        dateLabel = "Previous",
        title = "Nothing OS Phone Widgets, Multi Icon Packs & Studio Backdrops",
        highlights = listOf(
            "Added Nothing OS style 4×2 & 2×2 Phone Home Screen Widgets showing daily sets, MON–SUN dot-matrix weekly workout bars, group challenge progress, active/quick workout start, heart rate BPM, and steps — with one-tap Add to Phone.",
            "Added 4 selectable Icon Packs (Liquid Frost, Nothing Black dot-matrix, ColorOS Glass, and Nothing Redline) plus 7 screenshot-inspired Gym Themes with distinct architectural studio backdrops when the background video is paused.",
            "Added full Group Challenge editing for group creators and the App Owner Console, and compressed media & DEX packaging to keep the app compact under 7 MB."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v4.7",
        buildLabel = "Build 29",
        dateLabel = "Previous",
        title = "Weekly Workout Volume Chart, Gym Themes & Full Owner Controls",
        highlights = listOf(
            "Added an interactive 7-day Weekly Workout Volume & Progress graphical chart on the Health Dashboard with Volume (kg) and Sets & Focus toggles, week-over-week comparison, and daily tap inspection.",
            "Introduced selectable Gym Themes accessible from the Health Dashboard, Top Bar palette button, and Settings.",
            "Upgraded the App Owner Console with full group management — inspect all created groups, delete any created group, bulk-purge unused groups, moderate feed posts, and clean up stale telemetry."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v4.6",
        buildLabel = "Build 28",
        dateLabel = "Previous",
        title = "Direct Foreground Installer & Unobstructed Opening Video",
        highlights = listOf(
            "Software updates now launch Android's system Package Installer directly from the active screen with zero file-chooser or browser download detours.",
            "Removed browser release fallback buttons so updates always prepare into private cache and finish with a single 1-Tap Install button.",
            "Anchored the Jimku Polam app icon and motto cleanly at the top of the opening splash and sign-in pages so the center background workout video plays undisturbed."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v4.5",
        buildLabel = "Build 27",
        dateLabel = "Previous",
        title = "Train-Linked Groups, 1-Tap Package Installer & Opening Video Switch",
        highlights = listOf(
            "Group challenges now connect directly to Train routines — launch any group workout in Train and completed exercises sync automatically across your group.",
            "Moved Software Update to the second section of Settings, with Edit controls to reorder sections anytime.",
            "Updates download silently into private app cache (never Downloads), install with an in-app 1-Tap Package Installer, and auto-clean cached files immediately.",
            "Added a Background Video On/Off switch right on the opening splash and welcome sign-in pages."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v4.4",
        buildLabel = "Build 26",
        dateLabel = "Previous",
        title = "Group Challenge Trackers & Zero-Clutter Auto Updates",
        highlights = listOf(
            "Group challenges now track shared activities inside each group, showing who completed what and how many tasks remain.",
            "Members receive live app notifications with group name, teammate name, completed task, and remaining count, plus a daily 9:00 AM pending-days reminder.",
            "Updates download automatically in the background with a 1-tap Install button once ready, and older/installed APK files are deleted automatically to keep storage clean."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v4.3",
        buildLabel = "Build 25",
        dateLabel = "Previous",
        title = "Built-In Optical Heart Rate Capture",
        highlights = listOf(
            "Tap the Heart Rate card on Home (marked with the fingerprint icon) to capture your live pulse using the rear camera and flash.",
            "Includes real finger-contact detection, a live PPG waveform graph, automatic saving of measured BPM, and full hardware heart-rate sensor support when available.",
            "Explains clearly why Android locks the under-display fingerprint scanner to system unlock only and requests camera access only when you scan."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v4.2",
        buildLabel = "Build 24",
        dateLabel = "Previous",
        title = "Custom Settings Order & In-App Update File List",
        highlights = listOf(
            "Tap Edit in Settings to move sections up or down in your preferred order — saved automatically across restarts with a one-tap Reset.",
            "Once an update finishes downloading, the Software Update sheet opens automatically and shows the exact latest APK file in Downloads.",
            "Older duplicate Jimku Polam APK downloads are automatically cleaned up so the latest file always sits right at the top of Downloads."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v4.1",
        buildLabel = "Build 23",
        dateLabel = "Previous",
        title = "Reliable Updates, Muscle Sections & Calm Intro Audio",
        highlights = listOf(
            "Silent updates now reuse any existing completed APK in Downloads (no more -1/-2/-3 duplicates), stay at 100% Ready to Install across app switches, and notify/open only once per version.",
            "Added Re-download and Open Release in Browser buttons plus clear Android Package Installer guidance inside Software Update.",
            "Exercises are now clubbed by muscle group (Chest, Shoulders, Lats, Back, Arms, Squats, Legs, Core & Abs, Cardio) across Exercise Atlas, Active Workouts, and Routine Builder.",
            "Exercise cards now display exact movement-specific form poses instead of repeating 5 generic thumbnails, with a Form Diagram / Video Clip toggle inside details.",
            "Replaced the loud phonk intro track with a calm spoken gym motivation cue and quote card.",
            "Group challenge invites now include the real GitHub APK download link, a join code, and a one-tap Send App APK + Invite button."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v4.0",
        buildLabel = "Build 22",
        dateLabel = "Previous",
        title = "Grouped Workout Sets, Unique Form Diagrams & Back Navigation",
        highlights = listOf(
            "Active workouts now group all sets for each exercise into one frosted card with compact set rows inside.",
            "Added 26 distinct biomechanical exercise form diagrams with a Form Diagram / Video Clip toggle in previews.",
            "Added 4 new starter routine mixes: Push Hypertrophy Mix, Pull & Posterior Chain, Upper Body Strength, and Athletic Conditioning.",
            "Pressing the system Back button now returns you to the Home tab instead of exiting the app."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v3.9",
        buildLabel = "Build 21",
        dateLabel = "Previous",
        title = "Liquid Glass Redesign & Live Sensor Tracking",
        highlights = listOf(
            "Complete frosted Liquid Glass visual overhaul designed for adult strength athletes — removed neon cartoon effects, confetti, and lightning arcs.",
            "Steps are captured automatically via phone motion sensors (ACTIVITY_RECOGNITION); heart rate reads only from built-in optical HR hardware (BODY_SENSORS).",
            "Only height and water intake are entered manually — weight trends appear cleanly once multiple entries exist.",
            "App icon glow now stays calm at rest and illuminates only when touched or tapped.",
            "Software updates moved cleanly inside Settings to keep the main workspace uncluttered."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v3.8",
        buildLabel = "Build 20",
        dateLabel = "Previous",
        title = "In-App Updates, Challenge Sharing & What's New",
        highlights = listOf(
            "App updates now download directly inside the app with live progress — no more jumping to GitHub pages.",
            "Group challenges now create a shareable invite link you can copy or send through any installed app.",
            "Streamlined dashboard by removing smartwatch sync options and watch-only health fields.",
            "Replaced technical diagnostics with this clean What's New and Previous Updates timeline."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v3.7",
        buildLabel = "Build 19",
        dateLabel = "Previous",
        title = "Anime Bodybuilder Icon & Account Switcher",
        highlights = listOf(
            "New anime-style classic bodybuilder launcher icon and in-app lightning emblem across all screens.",
            "Removed old monochrome themed icon override so all phone launchers show the new artwork.",
            "Google Sign-In now opens the account picker every time, plus a Switch Account button in Settings."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v3.6",
        buildLabel = "Build 18",
        dateLabel = "Previous",
        title = "Lightning Emblem & Anime Workout Video",
        highlights = listOf(
            "Upgraded the opening video and exercise demo loops with the new monochrome anime training reel.",
            "Enlarged the app symbol with animated Thor-style electric lightning arcs and sparks.",
            "Added one-tap SHA-1 copy helper for faster Google Sign-In troubleshooting.",
            "Improved frosted-glass readability behind the login description and badges."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v3.5",
        buildLabel = "Build 17",
        dateLabel = "Previous",
        title = "Direct Release Checks & Background Video Toggle",
        highlights = listOf(
            "Added a toggle in Settings to pause or resume the looping background workout video.",
            "Introduced frosted-glass dark mode backdrop when video looping is paused.",
            "Added duplicate-alert protection for update notifications on app launch."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v3.4",
        buildLabel = "Build 16",
        dateLabel = "Previous",
        title = "Custom Opening Video & Quick Home Access",
        highlights = listOf(
            "Choose your own opening gym video straight from your gallery using the zero-permission photo picker.",
            "Added one-tap Open Home Page and Clear Cache controls inside Settings."
        )
    ),
    ReleaseNoteEntry(
        versionTag = "v3.3",
        buildLabel = "Build 15",
        dateLabel = "Previous",
        title = "AI Macros, Encrypted Vault & Offline Cloud Sync",
        highlights = listOf(
            "AI meal scanning with protein, carbs, fat, and calorie rings.",
            "Encrypted Day-1 progress photo vault stored securely on device.",
            "Automatic offline support with cloud sync when signed in with Google."
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDiagnosticsSheet(
    githubRepo: String = "",
    onOpenAppUpdates: () -> Unit = {},
    onMessage: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val latestRelease = releaseHistory.first()
    val previousReleases = releaseHistory.drop(1)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = IronObsidian
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.NewReleases,
                        contentDescription = "What's new and previous updates",
                        tint = NeonVolt,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "WHAT'S NEW",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Installed: Jimku Polam v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Current / Latest Release Card
            ReleaseHistoryCard(entry = latestRelease)

            // Open Update Hub Button
            Button(
                onClick = {
                    onDismiss()
                    onOpenAppUpdates()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonVolt,
                    contentColor = OnNeonVolt
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("whats_new_check_updates_btn")
            ) {
                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "CHECK FOR UPDATES",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
            }

            // Previous Updates Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 4.dp, start = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = "Previous updates",
                    tint = SteelCyan,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "PREVIOUS UPDATES",
                    style = MaterialTheme.typography.labelSmall,
                    color = SteelCyan,
                    fontWeight = FontWeight.Bold
                )
            }

            previousReleases.forEach { entry ->
                ReleaseHistoryCard(entry = entry)
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ReleaseHistoryCard(entry: ReleaseNoteEntry) {
    val accent = if (entry.isCurrent) GlassEmerald else SteelCyan
    IronCard(
        borderColor = if (entry.isCurrent) GlassEmerald.copy(alpha = 0.45f) else FrostedBorder,
        containerColor = Color(0x3625303A)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (entry.isCurrent) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Latest update",
                            tint = GlassEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "${entry.versionTag} • ${entry.buildLabel}",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
                GlassPillTag(
                    text = entry.dateLabel,
                    containerColor = if (entry.isCurrent) GlassEmerald else GlassPearl,
                    contentColor = if (entry.isCurrent) Color.White else OnGlassPearl
                )
            }

            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                entry.highlights.forEach { bullet ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Text(
                            text = bullet,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
