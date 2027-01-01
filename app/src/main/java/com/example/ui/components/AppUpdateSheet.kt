package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import com.example.BuildConfig
import com.example.R
import com.example.data.AppUpdateUiState
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.GlassBlue
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassPearl
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronOutline
import com.example.ui.theme.IronSurface
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnGlassPearl
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan
import com.example.ui.theme.VioletSleep
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class GymStageInfo(
    val index: Int,
    val label: String,
    val rangeLabel: String,
    val workoutTitle: String,
    val accent: Color,
    @RawRes val videoResId: Int,
    @DrawableRes val posterResId: Int
)

private val gymStages = listOf(
    GymStageInfo(0, "Warm-Up", "0–20%", "Incline Press • Sync Starting", SteelCyan, R.raw.ex_vid_incline_press, R.drawable.ex_poster_incline_press),
    GymStageInfo(1, "Pull", "20–40%", "Lat Pulldown • Fetching Core", EmberAmber, R.raw.ex_vid_lat_pulldown, R.drawable.ex_poster_lat_pulldown),
    GymStageInfo(2, "Legs", "40–60%", "Dumbbell Lunge • Unpacking Assets", CoralPulse, R.raw.ex_vid_lunge, R.drawable.ex_poster_lunge),
    GymStageInfo(3, "Curl", "60–80%", "Bicep Curl • Loading Modules", VioletSleep, R.raw.ex_vid_bicep_curl, R.drawable.ex_poster_bicep_curl),
    GymStageInfo(4, "Lockout", "80–100%", "Shoulder Press • Ready to Install", NeonVolt, R.raw.ex_vid_shoulder_press, R.drawable.ex_poster_shoulder_press)
)

private fun stageForProgress(progressPercent: Int): GymStageInfo = when {
    progressPercent < 20 -> gymStages[0]
    progressPercent < 40 -> gymStages[1]
    progressPercent < 60 -> gymStages[2]
    progressPercent < 80 -> gymStages[3]
    else -> gymStages[4]
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUpdateSheet(
    updateState: AppUpdateUiState,
    autoCheckEnabled: Boolean,
    silentDownloadEnabled: Boolean,
    notifyOnOpenEnabled: Boolean,
    backgroundAlertsEnabled: Boolean,
    lastCheckedEpochMs: Long,
    githubRepo: String = "",
    usePlayStoreUpdates: Boolean = false,
    onToggleAutoCheck: (Boolean) -> Unit,
    onToggleSilentDownload: (Boolean) -> Unit,
    onToggleNotifyOnOpen: (Boolean) -> Unit,
    onToggleBackgroundAlerts: (Boolean) -> Unit,
    onTogglePlayStoreUpdates: (Boolean) -> Unit = {},
    onSaveGithubRepo: (String) -> Unit = {},
    onTestNotification: () -> Unit,
    onCheckNow: () -> Unit,
    onStartDownload: () -> Unit,
    onStartAutoInstall: () -> Unit = onStartDownload,
    onRedownloadApk: () -> Unit = onStartAutoInstall,
    onOpenReleaseInBrowser: () -> Unit = {},
    downloadedApks: List<com.example.data.DownloadedApkRecord> = emptyList(),
    onCleanupDuplicates: () -> Unit = {},
    onOneTapInstall: () -> Unit,
    onPreviewProgressChanged: (Int) -> Unit,
    installStatusNotice: String? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var runningPreview by remember { mutableStateOf(false) }

    // Drive smooth 0 -> 100 preview animation when user taps Preview
    LaunchedEffect(runningPreview) {
        if (runningPreview) {
            for (pct in 0..100 step 2) {
                onPreviewProgressChanged(pct)
                delay(85L)
            }
            runningPreview = false
        }
    }

    val liveProgressPercent = when (updateState) {
        is AppUpdateUiState.Downloading -> updateState.progressPercent.coerceIn(0, 100)
        is AppUpdateUiState.ReadyToInstall -> 100
        is AppUpdateUiState.DownloadedToDevice -> 100
        is AppUpdateUiState.Installing -> 100
        is AppUpdateUiState.Checking -> 8
        else -> 0
    }
    val isPreview = when (updateState) {
        is AppUpdateUiState.Downloading -> updateState.isPreviewAnimation
        is AppUpdateUiState.ReadyToInstall -> updateState.isPreviewAnimation
        else -> false
    }
    val activeStage = stageForProgress(liveProgressPercent)
    val animatedProgress by animateFloatAsState(
        targetValue = liveProgressPercent / 100f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "update_progress_anim"
    )

    ModalBottomSheet(
        onDismissRequest = {
            runningPreview = false
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = IronSurface,
        contentColor = Color.White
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
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassBlue.copy(alpha = 0.16f))
                            .border(1.dp, GlassBlue.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = "Software update icon",
                            tint = GlassBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Software Update",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Jimku Polam v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                GlassPillTag(
                    text = when {
                        isPreview -> "Preview"
                        updateState is AppUpdateUiState.DownloadedToDevice -> "Ready"
                        else -> "Auto"
                    },
                    containerColor = when {
                        isPreview -> EmberAmber
                        updateState is AppUpdateUiState.DownloadedToDevice -> GlassEmerald
                        else -> GlassPearl
                    },
                    contentColor = when {
                        isPreview -> Color.Black
                        updateState is AppUpdateUiState.DownloadedToDevice -> Color.White
                        else -> OnGlassPearl
                    }
                )
            }

            // ---- Animated Gym Activity Synced Progress Stage (0% -> 100%) ----
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(IronObsidian, activeStage.accent.copy(alpha = 0.11f), IronObsidian)
                        )
                    )
                    .border(1.5.dp, activeStage.accent.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = when {
                                    updateState is AppUpdateUiState.DownloadedToDevice -> "Downloaded • Ready to Install"
                                    liveProgressPercent == 100 -> "Ready to Install"
                                    else -> activeStage.workoutTitle
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (updateState is AppUpdateUiState.DownloadedToDevice) GlassEmerald else activeStage.accent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (updateState) {
                                    is AppUpdateUiState.Checking -> "Checking for updates..."
                                    is AppUpdateUiState.Downloading -> {
                                        if (updateState.isPreviewAnimation) "Animated preview synced from 0% to 100%"
                                        else formatBytesProgress(updateState.bytesDownloaded, updateState.totalBytes)
                                    }
                                    is AppUpdateUiState.DownloadedToDevice -> "Saved in Downloads • Tap Open Downloads below to install"
                                    is AppUpdateUiState.ReadyToInstall -> {
                                        if (updateState.isPreviewAnimation) "Preview complete • One-tap install flow"
                                        else "Download complete • Ready for one-tap install"
                                    }
                                    is AppUpdateUiState.Installing -> "Applying update and restarting..."
                                    is AppUpdateUiState.GitHubUpdateAvailable -> "New update ${updateState.tagName} detected"
                                    is AppUpdateUiState.UpdateAvailable -> "New update ready for download"
                                    else -> "Updates download silently when enabled"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(activeStage.accent.copy(alpha = 0.14f))
                                .border(1.dp, activeStage.accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${(animatedProgress * 100f).toInt()}%",
                                style = MaterialTheme.typography.titleLarge,
                                color = activeStage.accent,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }

                    // Live Realistic HD Gym Exercise Video synced to download %
                    RealisticGymUpdateStage(
                        stage = activeStage,
                        progressPercent = liveProgressPercent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )

                    // Barbell Plate Progress Bar (0% -> 100%)
                    BarbellProgressTrack(
                        progress = animatedProgress,
                        accent = activeStage.accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                    )

                    // 5 Milestone Phase Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        gymStages.forEach { stage ->
                            val reached = liveProgressPercent >= (stage.index * 20)
                            val current = activeStage.index == stage.index && liveProgressPercent > 0
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            current -> stage.accent.copy(alpha = 0.24f)
                                            reached -> stage.accent.copy(alpha = 0.12f)
                                            else -> IronSurfaceHigh
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        if (current) stage.accent else if (reached) stage.accent.copy(alpha = 0.35f) else IronOutline,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .padding(vertical = 7.dp, horizontal = 3.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = stage.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (reached) stage.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (current) FontWeight.Bold else FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                                Text(
                                    text = stage.rangeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // ---- Status Message Card ----
            when (updateState) {
                is AppUpdateUiState.UpToDate -> StatusBanner(
                    icon = Icons.Rounded.CheckCircle,
                    tint = NeonVolt,
                    title = "Up to Date • v${updateState.versionName} (Build ${updateState.versionCode})",
                    body = updateState.note
                )
                is AppUpdateUiState.UpdateAvailable -> StatusBanner(
                    icon = Icons.Rounded.CloudDownload,
                    tint = SteelCyan,
                    title = "Update Available (Build ${updateState.availableVersionCode})",
                    body = "Download silently in the background while you keep training, then install with one tap."
                )
                is AppUpdateUiState.GitHubUpdateAvailable -> {
                    val sizeText = if (updateState.apkSizeBytes > 0L) {
                        val mb = updateState.apkSizeBytes / (1024.0 * 1024.0)
                        String.format(Locale.US, " (%.1f MB)", mb)
                    } else ""
                    StatusBanner(
                        icon = Icons.Rounded.RocketLaunch,
                        tint = NeonVolt,
                        title = "New Version Available: ${updateState.tagName}",
                        body = "Jimku Polam ${updateState.latestVersionName?.let { "v$it" } ?: updateState.tagName}$sizeText is ready to install right now via direct download."
                    )
                }
                is AppUpdateUiState.Error -> StatusBanner(
                    icon = Icons.Rounded.OpenInNew,
                    tint = CoralPulse,
                    title = "Update Check Unavailable",
                    body = updateState.message
                )
                is AppUpdateUiState.Checking -> Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(IronSurfaceHigh)
                        .border(1.dp, NeonVolt.copy(alpha = 0.30f), RoundedCornerShape(14.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(NeonVolt.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = NeonVolt)
                    }
                    Text(
                        "Checking for automatic updates...",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                }
                else -> Unit
            }

            // ---- Primary Actions ----
            when (updateState) {
                is AppUpdateUiState.ReadyToInstall -> {
                    Button(
                        onClick = {
                            runningPreview = false
                            onOneTapInstall()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("update_one_tap_install_btn")
                    ) {
                        Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (updateState.isPreviewAnimation) "FINISH PREVIEW INSTALL (1-TAP)" else "RESTART & INSTALL (1-TAP)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                is AppUpdateUiState.UpdateAvailable -> {
                    Button(
                        onClick = onStartDownload,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("update_start_download_btn")
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("SILENT BACKGROUND DOWNLOAD", fontWeight = FontWeight.Bold)
                    }
                }
                is AppUpdateUiState.DownloadedToDevice -> {
                    val sizeMb = if (updateState.sizeBytes > 0L) {
                        String.format(Locale.US, " (%.1f MB)", updateState.sizeBytes / (1024.0 * 1024.0))
                    } else ""
                    StatusBanner(
                        icon = Icons.Rounded.CheckCircle,
                        tint = GlassEmerald,
                        title = "${updateState.tagName} Ready in Downloads$sizeMb",
                        body = "Saved to Downloads/${updateState.fileName}. Open Downloads below and tap it once to install."
                    )
                    if (downloadedApks.isNotEmpty()) {
                        IronCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Files in Downloads",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (downloadedApks.size > 1) {
                                        Text(
                                            text = "${downloadedApks.size} copies",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmberAmber
                                        )
                                    }
                                }
                                downloadedApks.take(4).forEachIndexed { idx, rec ->
                                    val recMb = String.format(Locale.US, "%.1f MB", rec.sizeBytes / (1024.0 * 1024.0))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = rec.fileName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (idx == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Normal,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "$recMb • ${if (idx == 0) "Latest update" else "Older copy"}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (idx == 0) GlassEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (idx == 0) {
                                            GlassPillTag(
                                                text = "Latest",
                                                containerColor = GlassEmerald,
                                                contentColor = Color.White
                                            )
                                        }
                                    }
                                }
                                if (downloadedApks.size > 1) {
                                    OutlinedButton(
                                        onClick = onCleanupDuplicates,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("update_cleanup_duplicates_btn")
                                    ) {
                                        Text("Remove ${downloadedApks.size - 1} Older Copy(s)", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                    Button(
                        onClick = {
                            runningPreview = false
                            onOneTapInstall()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GlassEmerald, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("update_open_downloads_btn")
                    ) {
                        Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open Downloads to Install", fontWeight = FontWeight.Bold)
                    }
                    StatusBanner(
                        icon = Icons.Rounded.Info,
                        tint = GlassBlue,
                        title = "If Package Installer returns here",
                        body = "1) Open your phone's Files app → Downloads and tap ${updateState.fileName} directly, making sure \"Install unknown apps\" is enabled for Files.\n2) If Android says \"App not installed\", uninstall the older build once (Google Sign-In keeps your cloud data synced) and install the new APK."
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                runningPreview = false
                                onRedownloadApk()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("update_redownload_apk_btn")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Re-download", maxLines = 1)
                        }
                        if (updateState.releaseUrl.isNotBlank() || !updateState.apkDownloadUrl.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = {
                                    runningPreview = false
                                    onOpenReleaseInBrowser()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("update_open_release_browser_btn")
                            ) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Open Browser", maxLines = 1)
                            }
                        }
                    }
                }
                is AppUpdateUiState.GitHubUpdateAvailable -> {
                    val sizeLabel = if (updateState.apkSizeBytes > 0L) {
                        String.format(Locale.US, " • %.1f MB", updateState.apkSizeBytes / (1024.0 * 1024.0))
                    } else ""
                    StatusBanner(
                        icon = Icons.Rounded.CloudDownload,
                        tint = GlassBlue,
                        title = "${updateState.releaseName.ifBlank { updateState.tagName }}$sizeLabel",
                        body = if (updateState.releaseNotes.isNotBlank()) {
                            updateState.releaseNotes
                        } else {
                            "New update ${updateState.tagName} is ready. Downloads directly inside the app with live progress."
                        }
                    )
                    if (!installStatusNotice.isNullOrBlank()) {
                        StatusBanner(
                            icon = if (installStatusNotice.startsWith("Could not")) Icons.Rounded.Info else Icons.Rounded.CheckCircle,
                            tint = if (installStatusNotice.startsWith("Could not")) EmberAmber else GlassEmerald,
                            title = if (installStatusNotice.startsWith("Could not")) "Update Notice" else "Downloading in App",
                            body = installStatusNotice
                        )
                    }
                    Button(
                        onClick = {
                            runningPreview = false
                            onStartAutoInstall()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GlassBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("update_install_now_auto_btn")
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = "Download update inside app", modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Download Update in App", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            runningPreview = false
                            onOpenReleaseInBrowser()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("update_open_release_browser_btn")
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open Release in Browser")
                    }
                }
                else -> {
                    Button(
                        onClick = {
                            runningPreview = false
                            onCheckNow()
                        },
                        enabled = updateState !is AppUpdateUiState.Checking && updateState !is AppUpdateUiState.Installing,
                        colors = ButtonDefaults.buttonColors(containerColor = GlassBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("update_check_now_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Check for Update", fontWeight = FontWeight.Bold)
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    runningPreview = false
                    runningPreview = true
                },
                enabled = !runningPreview && updateState !is AppUpdateUiState.Installing,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("update_preview_anim_btn")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Preview 0→100% Update Animation", maxLines = 1)
            }

            // ---- Automatic Update Settings ----
            IronCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoMode, contentDescription = null, tint = SteelCyan, modifier = Modifier.size(20.dp))
                        Text("Automatic Update Preferences", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(color = IronOutline.copy(alpha = 0.45f))
                    UpdatePreferenceRow(
                        title = "Auto-check on app launch",
                        subtitle = "Checks silently for new releases when you open Jimku Polam",
                        checked = autoCheckEnabled,
                        onCheckedChange = onToggleAutoCheck,
                        testTag = "update_auto_check_toggle"
                    )
                    UpdatePreferenceRow(
                        title = "Silent background download",
                        subtitle = "Downloads updates automatically in the background when available",
                        checked = silentDownloadEnabled,
                        onCheckedChange = onToggleSilentDownload,
                        testTag = "update_silent_download_toggle"
                    )
                    UpdatePreferenceRow(
                        title = "Notify when opening app",
                        subtitle = "Shows an auto app update notification every time you open Jimku Polam",
                        checked = notifyOnOpenEnabled,
                        onCheckedChange = onToggleNotifyOnOpen,
                        testTag = "update_notify_on_open_toggle"
                    )
                    UpdatePreferenceRow(
                        title = "Background update alerts",
                        subtitle = "Checks every 6 hours and pushes a notification when a new build arrives",
                        checked = backgroundAlertsEnabled,
                        onCheckedChange = onToggleBackgroundAlerts,
                        testTag = "update_background_alerts_toggle"
                    )
                    OutlinedButton(
                        onClick = onTestNotification,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("update_test_notification_btn")
                    ) {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = "Test update notification", tint = NeonVolt, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("TEST UPDATE NOTIFICATION", color = NeonVolt, fontWeight = FontWeight.Bold)
                    }
                    if (lastCheckedEpochMs > 0L) {
                        Text(
                            text = "Last checked: ${SimpleDateFormat("MMM d, h:mm a", Locale.US).format(Date(lastCheckedEpochMs))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SteelCyan,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Text(
                text = "New releases are checked automatically on launch and every 6 hours. Updates download directly inside this app to your phone's Downloads folder without opening external webpages.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun UpdatePreferenceRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Medium)
            Text(
                subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = OnNeonVolt, checkedTrackColor = NeonVolt),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun StatusBanner(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    title: String,
    body: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(tint.copy(alpha = 0.12f))
            .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.16f))
                .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = tint, fontWeight = FontWeight.Bold)
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun BarbellProgressTrack(
    progress: Float,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h / 2f
        val barStart = 18.dp.toPx()
        val barEnd = w - 18.dp.toPx()
        val barWidth = (barEnd - barStart).coerceAtLeast(1f)
        val filledX = barStart + barWidth * progress.coerceIn(0f, 1f)

        // End collars / background plates
        drawRoundRect(
            color = Color.White.copy(alpha = 0.16f),
            topLeft = Offset(0f, h * 0.18f),
            size = Size(12.dp.toPx(), h * 0.64f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.16f),
            topLeft = Offset(w - 12.dp.toPx(), h * 0.18f),
            size = Size(12.dp.toPx(), h * 0.64f),
            cornerRadius = CornerRadius(4.dp.toPx())
        )

        // Bar shaft
        drawLine(
            color = Color.White.copy(alpha = 0.22f),
            start = Offset(barStart, cy),
            end = Offset(barEnd, cy),
            strokeWidth = 6.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Active glow fill
        if (progress > 0f) {
            drawLine(
                color = accent,
                start = Offset(barStart, cy),
                end = Offset(filledX, cy),
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Moving Neon weight plate collar
            drawRoundRect(
                color = accent,
                topLeft = Offset((filledX - 6.dp.toPx()).coerceAtLeast(barStart), h * 0.08f),
                size = Size(12.dp.toPx(), h * 0.84f),
                cornerRadius = CornerRadius(4.dp.toPx())
            )
        }

        // 20% notch ticks
        for (i in 1..4) {
            val tx = barStart + barWidth * (i / 5f)
            drawCircle(
                color = if (progress >= i / 5f) accent else Color.White.copy(alpha = 0.25f),
                radius = 3.dp.toPx(),
                center = Offset(tx, cy)
            )
        }
    }
}

@Composable
private fun RealisticGymUpdateStage(
    stage: GymStageInfo,
    progressPercent: Int,
    modifier: Modifier = Modifier
) {
    val glowPulse = 0.55f

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(IronObsidian)
            .border(
                width = 1.dp,
                color = stage.accent.copy(alpha = 0.45f),
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        RealisticVideoPlayer(
            videoResId = stage.videoResId,
            posterResId = stage.posterResId,
            playing = true,
            muted = true,
            looping = true,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to IronObsidian.copy(alpha = 0.42f),
                        0.32f to Color.Transparent,
                        0.68f to Color.Transparent,
                        1.0f to IronObsidian.copy(alpha = 0.78f)
                    )
                )
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(IronObsidian.copy(alpha = 0.80f))
                .border(1.dp, stage.accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(stage.accent.copy(alpha = 0.6f + 0.4f * glowPulse))
            )
            Text(
                text = "HD • ${stage.label.uppercase()}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = stage.accent
            )
        }

        if (progressPercent >= 100) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NeonVolt)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Update ready",
                    tint = OnNeonVolt,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "READY",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold),
                    color = OnNeonVolt
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (progressPercent >= 100) "Update Ready • Tap Install Now" else stage.workoutTitle,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$progressPercent%",
                style = MaterialTheme.typography.labelLarge,
                color = stage.accent,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

private fun formatBytesProgress(downloaded: Long, total: Long): String {
    if (total <= 0L) return "Downloading update silently in background..."
    val downMb = downloaded / (1024f * 1024f)
    val totMb = total / (1024f * 1024f)
    return "Downloading %.1f MB / %.1f MB".format(downMb, totMb)
}
