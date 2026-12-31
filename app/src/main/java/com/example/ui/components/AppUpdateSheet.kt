package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.AppUpdateUiState
import com.example.data.JimkuAppUpdateController
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronOutline
import com.example.ui.theme.IronSurface
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan
import com.example.ui.theme.VioletSleep
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class GymStageInfo(
    val index: Int,
    val label: String,
    val rangeLabel: String,
    val workoutTitle: String,
    val accent: Color
)

private val gymStages = listOf(
    GymStageInfo(0, "Warm-Up", "0–20%", "Jumping Jacks • Sync Starting", SteelCyan),
    GymStageInfo(1, "Sprint", "20–40%", "Treadmill Sprint • Fetching Core", EmberAmber),
    GymStageInfo(2, "Push-Up", "40–60%", "Core Push-Ups • Unpacking Assets", CoralPulse),
    GymStageInfo(3, "Squat", "60–80%", "Barbell Squats • Loading Modules", VioletSleep),
    GymStageInfo(4, "Lockout", "80–100%", "Overhead Press • Ready to Install", NeonVolt)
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
    onOneTapInstall: () -> Unit,
    onPreviewProgressChanged: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var runningPreview by remember { mutableStateOf(false) }
    var repoDraft by remember(githubRepo) { mutableStateOf(githubRepo) }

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
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(NeonVolt.copy(alpha = 0.16f))
                            .border(1.dp, NeonVolt.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = "App update icon",
                            tint = NeonVolt,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "APP UPDATES",
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonVolt,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Jimku Polam v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background((if (isPreview) EmberAmber else if (usePlayStoreUpdates) SteelCyan else NeonVolt).copy(alpha = 0.18f))
                        .border(1.dp, (if (isPreview) EmberAmber else if (usePlayStoreUpdates) SteelCyan else NeonVolt).copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        when {
                            isPreview -> "PREVIEW"
                            usePlayStoreUpdates -> "PLAY STORE"
                            else -> "GITHUB"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPreview) EmberAmber else if (usePlayStoreUpdates) SteelCyan else NeonVolt,
                        fontWeight = FontWeight.Bold
                    )
                }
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (liveProgressPercent == 100) "100% READY TO INSTALL!" else activeStage.workoutTitle.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                color = activeStage.accent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (updateState) {
                                    is AppUpdateUiState.Checking -> if (usePlayStoreUpdates) "Contacting Google Play..." else "Checking GitHub Releases..."
                                    is AppUpdateUiState.Downloading -> {
                                        if (updateState.isPreviewAnimation) "Animated preview synced from 0% to 100%"
                                        else formatBytesProgress(updateState.bytesDownloaded, updateState.totalBytes)
                                    }
                                    is AppUpdateUiState.ReadyToInstall -> {
                                        if (updateState.isPreviewAnimation) "Preview complete • One-tap install flow"
                                        else "Download complete • Ready for one-tap install"
                                    }
                                    is AppUpdateUiState.Installing -> "Applying update and restarting..."
                                    is AppUpdateUiState.GitHubUpdateAvailable -> "New GitHub release ${updateState.tagName} ready!"
                                    is AppUpdateUiState.UpdateAvailable -> "New Google Play build ready to download"
                                    else -> "Gym animation syncs live with 0% → 100% download"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${(animatedProgress * 100f).toInt()}%",
                            style = MaterialTheme.typography.headlineMedium,
                            color = activeStage.accent,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    // Live Canvas Animation of Gym Activity synced to download %
                    GymSyncedUpdateCanvas(
                        progress = animatedProgress,
                        accent = activeStage.accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(178.dp)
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
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                                    .padding(vertical = 6.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = stage.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (reached) stage.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (current) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                                Text(
                                    text = stage.rangeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        String.format(Locale.US, " • %.1f MB", mb)
                    } else ""
                    val apkNote = updateState.apkFileName?.let { "APK: $it$sizeText\n" }.orEmpty()
                    StatusBanner(
                        icon = Icons.Rounded.RocketLaunch,
                        tint = NeonVolt,
                        title = "New GitHub Release: ${updateState.tagName}",
                        body = apkNote + updateState.releaseNotes.ifBlank {
                            "${updateState.releaseName} is ready on ${updateState.repo}. Tap Download APK below — wait for the full file to finish before tapping install."
                        }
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
                        .clip(RoundedCornerShape(12.dp))
                        .background(IronSurfaceHigh)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = NeonVolt)
                    Text(
                        if (usePlayStoreUpdates) "Checking Google Play & GitHub Releases..." else "Checking GitHub Releases...",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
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
                is AppUpdateUiState.GitHubUpdateAvailable -> {
                    val hasDirectApk = !updateState.apkDownloadUrl.isNullOrBlank()
                    val sizeLabel = if (updateState.apkSizeBytes > 0L) {
                        String.format(Locale.US, " (%.1f MB)", updateState.apkSizeBytes / (1024.0 * 1024.0))
                    } else ""
                    Button(
                        onClick = {
                            JimkuAppUpdateController.openDirectApkDownload(
                                context = context,
                                apkDownloadUrl = updateState.apkDownloadUrl,
                                fallbackReleaseUrl = updateState.releaseUrl
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("update_open_github_release_btn")
                    ) {
                        Icon(
                            if (hasDirectApk) Icons.Rounded.CloudDownload else Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (hasDirectApk) "DOWNLOAD ${updateState.tagName} APK$sizeLabel"
                            else "OPEN RELEASE ${updateState.tagName}",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = { JimkuAppUpdateController.openReleasePage(context, updateState.releaseUrl) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("update_view_release_notes_btn")
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("View Release Notes on GitHub")
                    }
                    // Clear fix card for Android's "App not installed" error
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(EmberAmber.copy(alpha = 0.10f))
                            .border(1.dp, EmberAmber.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Seeing \"App not installed\"?",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmberAmber,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "1. Let the full APK download finish before tapping open (avoid Source code zip).\n" +
                                "2. Make sure at least 150 MB of storage is free.\n" +
                                "3. If your older copy was built with a different signing key, uninstall it once first — your synced data returns when you sign back in.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                else -> {
                    Button(
                        onClick = {
                            runningPreview = false
                            onCheckNow()
                        },
                        enabled = updateState !is AppUpdateUiState.Checking && updateState !is AppUpdateUiState.Installing,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("update_check_now_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("CHECK FOR UPDATE", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        runningPreview = false
                        runningPreview = true
                    },
                    enabled = !runningPreview && updateState !is AppUpdateUiState.Installing,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("update_preview_anim_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Preview 0→100%", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        if (usePlayStoreUpdates) {
                            JimkuAppUpdateController.openPlayStoreListing(context)
                        } else {
                            JimkuAppUpdateController.openReleasesHome(context, githubRepo)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("update_open_channel_btn")
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (usePlayStoreUpdates) "Google Play" else "GitHub", maxLines = 1)
                }
            }

            // ---- Automatic Update Settings ----
            IronCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoMode, contentDescription = null, tint = SteelCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Automatic Update Preferences", style = MaterialTheme.typography.titleSmall, color = Color.White)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-check on app launch", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            Text(
                                if (usePlayStoreUpdates) "Checks Google Play silently when you open Jimku Polam"
                                else "Checks GitHub Releases silently when you open Jimku Polam",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = autoCheckEnabled,
                            onCheckedChange = onToggleAutoCheck,
                            colors = SwitchDefaults.colors(checkedThumbColor = OnNeonVolt, checkedTrackColor = NeonVolt),
                            modifier = Modifier.testTag("update_auto_check_toggle")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Silent background download", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            Text(
                                if (usePlayStoreUpdates) "Downloads Play Flexible updates while you work out"
                                else "Applies once switched to Google Play after publishing",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = silentDownloadEnabled,
                            onCheckedChange = onToggleSilentDownload,
                            colors = SwitchDefaults.colors(checkedThumbColor = OnNeonVolt, checkedTrackColor = NeonVolt),
                            modifier = Modifier.testTag("update_silent_download_toggle")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Notify when opening app", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            Text("Shows an auto app update notification every time you open Jimku Polam", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = notifyOnOpenEnabled,
                            onCheckedChange = onToggleNotifyOnOpen,
                            colors = SwitchDefaults.colors(checkedThumbColor = OnNeonVolt, checkedTrackColor = NeonVolt),
                            modifier = Modifier.testTag("update_notify_on_open_toggle")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Background update alerts", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            Text("Checks every 6 hours and pushes a notification when a new build arrives", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = backgroundAlertsEnabled,
                            onCheckedChange = onToggleBackgroundAlerts,
                            colors = SwitchDefaults.colors(checkedThumbColor = OnNeonVolt, checkedTrackColor = NeonVolt),
                            modifier = Modifier.testTag("update_background_alerts_toggle")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Use Google Play updates", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            Text("Keep OFF until published on Play Store (uses GitHub Releases now)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = usePlayStoreUpdates,
                            onCheckedChange = onTogglePlayStoreUpdates,
                            colors = SwitchDefaults.colors(checkedThumbColor = OnNeonVolt, checkedTrackColor = NeonVolt),
                            modifier = Modifier.testTag("update_use_play_store_toggle")
                        )
                    }
                    OutlinedButton(
                        onClick = onTestNotification,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("update_test_notification_btn")
                    ) {
                        Icon(Icons.Rounded.SystemUpdate, contentDescription = "Test update notification", tint = NeonVolt, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("TEST UPDATE NOTIFICATION", color = NeonVolt, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "GitHub Releases Source (auto-filled in GitHub CI builds)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = repoDraft,
                            onValueChange = { repoDraft = it },
                            placeholder = { Text("owner/Jimku") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("update_github_repo_input")
                        )
                        Button(
                            onClick = { onSaveGithubRepo(repoDraft) },
                            colors = ButtonDefaults.buttonColors(containerColor = SteelCyan, contentColor = IronObsidian),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(52.dp).testTag("update_github_repo_save_btn")
                        ) {
                            Text("SAVE", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (lastCheckedEpochMs > 0L) {
                        Text(
                            text = "Last checked: ${SimpleDateFormat("MMM d, h:mm a", Locale.US).format(Date(lastCheckedEpochMs))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SteelCyan
                        )
                    }
                }
            }

            Text(
                text = if (usePlayStoreUpdates) {
                    "Powered securely by Google Play In-App Updates. No third-party APK sideloading or extra install permissions are used."
                } else {
                    "Pre-publish mode: updates check GitHub Releases directly and open the official release page in your browser. Switch to Google Play Updates above once published."
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            )
        }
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
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = tint, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
private fun GymSyncedUpdateCanvas(
    progress: Float,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "gym_update_loop")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cycle_phase"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val floorY = h * 0.84f

        // Floor energy rail
        drawLine(
            color = accent.copy(alpha = 0.35f),
            start = Offset(w * 0.08f, floorY),
            end = Offset(w * 0.92f, floorY),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Progress halo ring around athlete
        val ringR = minOf(w, h) * 0.38f
        drawCircle(
            color = accent.copy(alpha = 0.08f * glowPulse),
            radius = ringR,
            center = Offset(cx, h * 0.48f)
        )
        drawArc(
            color = accent.copy(alpha = 0.22f),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(cx - ringR, h * 0.48f - ringR),
            size = Size(ringR * 2f, ringR * 2f),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = accent,
            startAngle = -90f,
            sweepAngle = 360f * progress.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = Offset(cx - ringR, h * 0.48f - ringR),
            size = Size(ringR * 2f, ringR * 2f),
            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
        )

        val rep = (sin(phase) + 1f) / 2f
        val pct = (progress * 100f).toInt()
        when {
            pct >= 100 -> drawVictoryLockout(cx, floorY, accent, phase, glowPulse)
            pct < 20 -> drawJumpingJackAthlete(cx, floorY, accent, rep)
            pct < 40 -> drawTreadmillRunner(cx, floorY, accent, phase)
            pct < 60 -> drawPushUpAthlete(cx, floorY, accent, rep)
            pct < 80 -> drawSquatBarbellAthlete(cx, floorY, accent, rep)
            else -> drawOverheadPressAthlete(cx, floorY, accent, rep)
        }
    }
}

private fun DrawScope.drawJumpingJackAthlete(cx: Float, floorY: Float, accent: Color, rep: Float) {
    val jumpOffset = rep * 20.dp.toPx()
    val hipY = floorY - 46.dp.toPx() - jumpOffset
    val shoulderY = hipY - 34.dp.toPx()
    val headY = shoulderY - 14.dp.toPx()
    val limbSpread = 12.dp.toPx() + rep * 26.dp.toPx()
    val handY = shoulderY + (1f - rep) * 28.dp.toPx() - rep * 32.dp.toPx()
    val stroke = 5.dp.toPx()

    drawCircle(accent, radius = 10.dp.toPx(), center = Offset(cx, headY))
    drawLine(Color.White, Offset(cx, shoulderY), Offset(cx, hipY), stroke, StrokeCap.Round)
    drawLine(accent, Offset(cx, shoulderY + 4.dp.toPx()), Offset(cx - limbSpread, handY), stroke, StrokeCap.Round)
    drawLine(accent, Offset(cx, shoulderY + 4.dp.toPx()), Offset(cx + limbSpread, handY), stroke, StrokeCap.Round)
    drawLine(Color.White, Offset(cx, hipY), Offset(cx - limbSpread * 0.7f, floorY - jumpOffset), stroke, StrokeCap.Round)
    drawLine(Color.White, Offset(cx, hipY), Offset(cx + limbSpread * 0.7f, floorY - jumpOffset), stroke, StrokeCap.Round)
}

private fun DrawScope.drawTreadmillRunner(cx: Float, floorY: Float, accent: Color, phase: Float) {
    // Treadmill deck & speed lines
    drawLine(accent.copy(alpha = 0.7f), Offset(cx - 56.dp.toPx(), floorY - 3.dp.toPx()), Offset(cx + 56.dp.toPx(), floorY - 3.dp.toPx()), 6.dp.toPx(), StrokeCap.Round)
    for (i in 0..3) {
        val offset = ((phase / (2f * PI.toFloat()) + i * 0.25f) % 1f) * 90.dp.toPx()
        val lx = cx + 45.dp.toPx() - offset
        val ly = floorY - 30.dp.toPx() - i * 16.dp.toPx()
        drawLine(accent.copy(alpha = 0.3f), Offset(lx - 18.dp.toPx(), ly), Offset(lx, ly), 2.dp.toPx(), StrokeCap.Round)
    }
    val swing = sin(phase * 1.4f)
    val bob = kotlin.math.abs(cos(phase * 1.4f)) * 7.dp.toPx()
    val hipX = cx
    val hipY = floorY - 46.dp.toPx() - bob
    val shoulderX = cx + 10.dp.toPx()
    val shoulderY = hipY - 30.dp.toPx()
    val headX = shoulderX + 5.dp.toPx()
    val headY = shoulderY - 14.dp.toPx()
    val stroke = 5.dp.toPx()

    drawCircle(accent, radius = 10.dp.toPx(), center = Offset(headX, headY))
    drawLine(Color.White, Offset(shoulderX, shoulderY), Offset(hipX, hipY), stroke, StrokeCap.Round)
    // Arms
    drawLine(accent, Offset(shoulderX, shoulderY), Offset(shoulderX + swing * 20.dp.toPx(), shoulderY + 18.dp.toPx()), stroke, StrokeCap.Round)
    drawLine(accent, Offset(shoulderX, shoulderY), Offset(shoulderX - swing * 20.dp.toPx(), shoulderY + 18.dp.toPx()), stroke, StrokeCap.Round)
    // Legs
    drawLine(Color.White, Offset(hipX, hipY), Offset(hipX + swing * 22.dp.toPx(), floorY - 5.dp.toPx()), stroke, StrokeCap.Round)
    drawLine(Color.White, Offset(hipX, hipY), Offset(hipX - swing * 22.dp.toPx(), floorY - 5.dp.toPx()), stroke, StrokeCap.Round)
}

private fun DrawScope.drawPushUpAthlete(cx: Float, floorY: Float, accent: Color, rep: Float) {
    val drop = rep * 20.dp.toPx()
    val footX = cx - 54.dp.toPx()
    val footY = floorY - 4.dp.toPx()
    val handX = cx + 36.dp.toPx()
    val handY = floorY - 4.dp.toPx()
    val shoulderX = cx + 30.dp.toPx()
    val shoulderY = floorY - 36.dp.toPx() + drop
    val hipX = (footX + shoulderX) * 0.48f
    val hipY = (footY + shoulderY) * 0.50f
    val headX = shoulderX + 15.dp.toPx()
    val headY = shoulderY - 8.dp.toPx()
    val stroke = 5.dp.toPx()

    // Body line & arms
    drawLine(Color.White, Offset(footX, footY), Offset(hipX, hipY), stroke, StrokeCap.Round)
    drawLine(Color.White, Offset(hipX, hipY), Offset(shoulderX, shoulderY), stroke, StrokeCap.Round)
    drawLine(accent, Offset(shoulderX, shoulderY), Offset(handX, handY), stroke, StrokeCap.Round)
    drawCircle(accent, radius = 9.dp.toPx(), center = Offset(headX, headY))
}

private fun DrawScope.drawSquatBarbellAthlete(cx: Float, floorY: Float, accent: Color, rep: Float) {
    val squatDrop = rep * 26.dp.toPx()
    val hipY = floorY - 46.dp.toPx() + squatDrop
    val shoulderY = hipY - 32.dp.toPx()
    val headY = shoulderY - 14.dp.toPx()
    val kneeXOffset = 14.dp.toPx() + rep * 12.dp.toPx()
    val kneeY = (hipY + floorY) * 0.52f
    val stroke = 5.dp.toPx()

    // Legs
    drawLine(Color.White, Offset(cx, hipY), Offset(cx - kneeXOffset, kneeY), stroke, StrokeCap.Round)
    drawLine(Color.White, Offset(cx - kneeXOffset, kneeY), Offset(cx - 16.dp.toPx(), floorY), stroke, StrokeCap.Round)
    drawLine(Color.White, Offset(cx, hipY), Offset(cx + kneeXOffset, kneeY), stroke, StrokeCap.Round)
    drawLine(Color.White, Offset(cx + kneeXOffset, kneeY), Offset(cx + 16.dp.toPx(), floorY), stroke, StrokeCap.Round)
    // Torso & head
    drawLine(Color.White, Offset(cx, shoulderY), Offset(cx, hipY), stroke, StrokeCap.Round)
    drawCircle(accent, radius = 10.dp.toPx(), center = Offset(cx, headY))
    // Loaded Barbell on shoulders
    val barY = shoulderY + 4.dp.toPx()
    drawBarbell(cx, barY, 50.dp.toPx(), accent)
}

private fun DrawScope.drawOverheadPressAthlete(cx: Float, floorY: Float, accent: Color, rep: Float) {
    val hipY = floorY - 46.dp.toPx()
    val shoulderY = hipY - 32.dp.toPx()
    val headY = shoulderY - 14.dp.toPx()
    val barY = shoulderY - 6.dp.toPx() - rep * 38.dp.toPx()
    val stroke = 5.dp.toPx()

    drawLine(Color.White, Offset(cx, hipY), Offset(cx - 15.dp.toPx(), floorY), stroke, StrokeCap.Round)
    drawLine(Color.White, Offset(cx, hipY), Offset(cx + 15.dp.toPx(), floorY), stroke, StrokeCap.Round)
    drawLine(Color.White, Offset(cx, shoulderY), Offset(cx, hipY), stroke, StrokeCap.Round)
    drawCircle(accent, radius = 10.dp.toPx(), center = Offset(cx, headY))
    drawLine(accent, Offset(cx - 8.dp.toPx(), shoulderY), Offset(cx - 26.dp.toPx(), barY), stroke, StrokeCap.Round)
    drawLine(accent, Offset(cx + 8.dp.toPx(), shoulderY), Offset(cx + 26.dp.toPx(), barY), stroke, StrokeCap.Round)
    drawBarbell(cx, barY, 56.dp.toPx(), accent)
}

private fun DrawScope.drawVictoryLockout(cx: Float, floorY: Float, accent: Color, phase: Float, glowPulse: Float) {
    val bounce = kotlin.math.abs(sin(phase * 1.4f)) * 12.dp.toPx()
    val hipY = floorY - 46.dp.toPx() - bounce
    val shoulderY = hipY - 32.dp.toPx()
    val headY = shoulderY - 14.dp.toPx()
    val barY = headY - 26.dp.toPx()
    val stroke = 5.dp.toPx()

    // Victory confetti bursts
    val colors = listOf(NeonVolt, SteelCyan, EmberAmber, CoralPulse, VioletSleep)
    for (i in 0..11) {
        val angle = (i / 12f) * 2f * PI.toFloat() + phase * 0.4f
        val dist = 50.dp.toPx() + (glowPulse * 18.dp.toPx())
        val px = cx + cos(angle) * dist
        val py = shoulderY + sin(angle) * (dist * 0.72f)
        drawCircle(colors[i % colors.size], radius = 3.5.dp.toPx(), center = Offset(px, py))
    }

    drawLine(Color.White, Offset(cx, hipY), Offset(cx - 18.dp.toPx(), floorY - bounce), stroke, StrokeCap.Round)
    drawLine(Color.White, Offset(cx, hipY), Offset(cx + 18.dp.toPx(), floorY - bounce), stroke, StrokeCap.Round)
    drawLine(Color.White, Offset(cx, shoulderY), Offset(cx, hipY), stroke, StrokeCap.Round)
    drawCircle(accent, radius = 10.dp.toPx(), center = Offset(cx, headY))
    drawLine(accent, Offset(cx - 8.dp.toPx(), shoulderY), Offset(cx - 28.dp.toPx(), barY), stroke, StrokeCap.Round)
    drawLine(accent, Offset(cx + 8.dp.toPx(), shoulderY), Offset(cx + 28.dp.toPx(), barY), stroke, StrokeCap.Round)
    drawBarbell(cx, barY, 60.dp.toPx(), accent)
}

private fun DrawScope.drawBarbell(cx: Float, y: Float, halfWidth: Float, accent: Color) {
    drawLine(
        color = Color.White,
        start = Offset(cx - halfWidth, y),
        end = Offset(cx + halfWidth, y),
        strokeWidth = 4.dp.toPx(),
        cap = StrokeCap.Round
    )
    val plateW = 7.dp.toPx()
    val plateH = 22.dp.toPx()
    drawRoundRect(accent, Offset(cx - halfWidth + 4.dp.toPx(), y - plateH / 2f), Size(plateW, plateH), CornerRadius(3.dp.toPx()))
    drawRoundRect(accent, Offset(cx + halfWidth - 4.dp.toPx() - plateW, y - plateH / 2f), Size(plateW, plateH), CornerRadius(3.dp.toPx()))
}

private fun formatBytesProgress(downloaded: Long, total: Long): String {
    if (total <= 0L) return "Downloading update silently in background..."
    val downMb = downloaded / (1024f * 1024f)
    val totMb = total / (1024f * 1024f)
    return "Downloading %.1f MB / %.1f MB".format(downMb, totMb)
}
