package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SmartWatchOption
import com.example.data.WatchCatalog
import com.example.data.WatchIntentHelper
import com.example.data.WatchPreferences
import com.example.data.WatchShape
import com.example.data.WearSyncStatus
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.LocalGymTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchCompanionSheet(
    heartRateBpm: Long,
    steps: Long,
    waterMl: Long,
    timerText: String,
    setsCompleted: Int,
    syncStatus: WearSyncStatus = WearSyncStatus(),
    onSyncNow: () -> Unit = {},
    onLogCycling: (Double, Int, Long, Long) -> Unit = { _, _, _, _ -> },
    onQuickWater: () -> Unit,
    onExportCsv: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) { WatchPreferences(context.applicationContext) }
    val selectedId by prefs.selectedWatchId.collectAsStateWithLifecycle(initialValue = "samsung")
    val autoSync by prefs.autoSyncEnabled.collectAsStateWithLifecycle(initialValue = true)
    val selectedWatch = WatchCatalog.byId(selectedId)
    var showModuleSpec by remember { mutableStateOf(false) }
    var showCyclingDialog by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val gymTheme = LocalGymTheme.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.statusBarsPadding(),
        containerColor = gymTheme.surface,
        contentColor = gymTheme.onSurface,
        contentWindowInsets = { WindowInsets.navigationBars }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Watch, contentDescription = null, tint = selectedWatch.accent, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("SMARTWATCH & WEAR OS HUB", style = MaterialTheme.typography.headlineLarge, color = gymTheme.onSurface)
                    Text("Pick your watch for a tailored companion dial & sync setup", style = MaterialTheme.typography.bodyMedium, color = gymTheme.onSurfaceVariant)
                }
            }

            // ---- Watch Selector Chips ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WatchCatalog.options.forEach { option ->
                    val active = option.id == selectedWatch.id
                    FilterChip(
                        selected = active,
                        onClick = { scope.launch { prefs.selectWatch(option.id) } },
                        label = { Text(option.brand) },
                        leadingIcon = if (active) {
                            { Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = option.accent,
                            selectedLabelColor = IronObsidian,
                            selectedLeadingIconColor = IronObsidian
                        ),
                        modifier = Modifier.testTag("watch_chip_${option.id}")
                    )
                }
            }

            // ---- Interactive Live Watch Face Simulator ----
            IronCard(
                borderColor = selectedWatch.accent.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${selectedWatch.brand.uppercase()} • ${selectedWatch.osLabel.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = selectedWatch.accent
                    )

                    LiveAdaptiveWatchFace(
                        watch = selectedWatch,
                        heartRate = heartRateBpm,
                        steps = steps,
                        waterMl = waterMl,
                        timerText = timerText,
                        setsCompleted = setsCompleted
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onQuickWater,
                            border = BorderStroke(1.dp, gymTheme.secondary.copy(alpha = 0.6f)),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("watch_quick_water_btn")
                        ) {
                            Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = gymTheme.secondary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("+250ml", color = gymTheme.secondary, style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { scope.launch { prefs.setAutoSync(!autoSync) } },
                            border = BorderStroke(1.dp, selectedWatch.accent.copy(alpha = 0.55f)),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Sync, contentDescription = null, tint = selectedWatch.accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (autoSync) "Mirror On" else "Mirror Off",
                                color = selectedWatch.accent,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            // ---- Live Wear OS Data Layer Sync Status ----
            IronCard(
                borderColor = if (syncStatus.connectedNodeCount > 0) gymTheme.primary.copy(alpha = 0.6f) else gymTheme.secondary.copy(alpha = 0.4f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DATA LAYER SYNC • ${if (syncStatus.connectedNodeCount > 0) "CONNECTED (${syncStatus.connectedNodeCount})" else "AUTO-QUEUE"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (syncStatus.connectedNodeCount > 0) gymTheme.primary else gymTheme.secondary
                            )
                            Text(
                                text = syncStatus.statusMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = gymTheme.onSurface
                            )
                        }
                        if (syncStatus.syncing) {
                            CircularProgressIndicator(
                                color = gymTheme.primary,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSyncNow,
                            colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("watch_sync_now_btn")
                        ) {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("SYNC NOW", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        OutlinedButton(
                            onClick = { showCyclingDialog = true },
                            border = BorderStroke(1.dp, EmberAmber.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("watch_log_cycling_btn")
                        ) {
                            Icon(Icons.Rounded.DirectionsBike, contentDescription = null, tint = EmberAmber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("SYNC CYCLING", color = EmberAmber, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    if (syncStatus.recentEvents.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(gymTheme.surfaceHigh)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("RECENT AUTO-SYNCED TASKS", style = MaterialTheme.typography.labelSmall, color = gymTheme.secondary)
                            syncStatus.recentEvents.take(6).forEach { ev ->
                                val badge = if (ev.deliveredToWatch) "✓" else "◷"
                                Text(
                                    text = "$badge [${ev.type}] ${ev.summary}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (ev.deliveredToWatch) gymTheme.primary else gymTheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // ---- Watch Setup & Companion Guide ----
            IronCard(borderColor = gymTheme.cardBorderTint) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (selectedWatch.wearOsNative) "WEAR OS COMPANION PACKAGE" else "FITNESS WATCH BRIDGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = selectedWatch.accent
                    )
                    Text(selectedWatch.models, style = MaterialTheme.typography.titleMedium, color = gymTheme.onSurface)
                    Text(selectedWatch.companionNote, style = MaterialTheme.typography.bodyMedium, color = gymTheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    selectedWatch.setupSteps.forEachIndexed { idx, step ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text("${idx + 1}.", style = MaterialTheme.typography.labelMedium, color = selectedWatch.accent)
                            Spacer(Modifier.width(6.dp))
                            Text(step, style = MaterialTheme.typography.bodyMedium, color = gymTheme.onSurface)
                        }
                    }
                }
            }

            // ---- Action Buttons ----
            Button(
                onClick = { WatchIntentHelper.openCompanionAppOrStore(context, selectedWatch) },
                colors = ButtonDefaults.buttonColors(containerColor = selectedWatch.accent, contentColor = IronObsidian),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("watch_open_store_btn")
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "OPEN ${selectedWatch.companionAppName.uppercase()}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Export CSV")
                }
                OutlinedButton(
                    onClick = { WatchIntentHelper.shareWatchSetupGuide(context, selectedWatch) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share Guide")
                }
            }

            // ---- Auto-sync toggle + Android Studio :wear module spec ----
            IronCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Sync Completed Tasks", style = MaterialTheme.typography.titleMedium, color = gymTheme.onSurface)
                            Text("Pushes every set, workout, PR, meal & water log to paired watch: ${if (autoSync) "ON" else "OFF"}", style = MaterialTheme.typography.labelSmall, color = gymTheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = autoSync,
                            onCheckedChange = { scope.launch { prefs.setAutoSync(it) } }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showModuleSpec = !showModuleSpec }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Code, contentDescription = null, tint = gymTheme.secondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (showModuleSpec) "Hide :wear APK Module Spec" else "View :wear APK Module Spec (Play Multi-APK)",
                            style = MaterialTheme.typography.labelLarge,
                            color = gymTheme.secondary
                        )
                    }

                    AnimatedVisibility(visible = showModuleSpec) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(gymTheme.surfaceHigh)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("• Module: :wear (separate APK, NOT embedded inside :app)", style = MaterialTheme.typography.labelSmall, color = gymTheme.primary)
                            Text("• Package ID: com.aistudio.ironcore.vknqzr (must match phone)", style = MaterialTheme.typography.labelSmall, color = gymTheme.onSurface)
                            Text("• Min SDK: 30 (Wear OS 3+), Compose for Wear OS", style = MaterialTheme.typography.labelSmall, color = gymTheme.onSurface)
                            Text("• Outbound Data paths: /ironcore/activity/daily, /cycling, /exercise, /workout, /task_completed", style = MaterialTheme.typography.labelSmall, color = gymTheme.onSurface)
                            Text("• Instant push path: /ironcore/event/task_completed (MessageClient)", style = MaterialTheme.typography.labelSmall, color = gymTheme.onSurface)
                            Text("• Inbound paths: /ironcore/watch/steps, /heart_rate, /workout", style = MaterialTheme.typography.labelSmall, color = gymTheme.onSurface)
                            Text("• Distribution: Upload both APKs/AABs to the same Play Console release.", style = MaterialTheme.typography.labelSmall, color = gymTheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Text(
                text = "Jimku Polam v${com.example.BuildConfig.VERSION_NAME} (Build ${com.example.BuildConfig.VERSION_CODE}) • ${WatchCatalog.options.size} watch ecosystems supported",
                style = MaterialTheme.typography.labelSmall,
                color = gymTheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(20.dp))
        }
    }

    if (showCyclingDialog) {
        LogCyclingSyncDialog(
            defaultHr = heartRateBpm,
            onDismiss = { showCyclingDialog = false },
            onSave = { distKm, mins, hr, kcal ->
                onLogCycling(distKm, mins, hr, kcal)
                showCyclingDialog = false
            }
        )
    }
}

@Composable
private fun LogCyclingSyncDialog(
    defaultHr: Long,
    onDismiss: () -> Unit,
    onSave: (Double, Int, Long, Long) -> Unit
) {
    val gymTheme = LocalGymTheme.current
    var distance by remember { mutableStateOf("10.0") }
    var duration by remember { mutableStateOf("30") }
    var avgHr by remember { mutableStateOf(defaultHr.coerceAtLeast(110L).toString()) }
    var calories by remember { mutableStateOf("280") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = gymTheme.surface,
        titleContentColor = gymTheme.onSurface,
        textContentColor = gymTheme.onSurface,
        title = { Text("Log & Sync Cycling Session") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Sends cycling distance, time, HR & calories directly to the Wear OS Data Layer.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = gymTheme.onSurfaceVariant
                )
                OutlinedTextField(distance, { distance = it }, label = { Text("Distance (km)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(duration, { duration = it }, label = { Text("Duration (min)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(avgHr, { avgHr = it }, label = { Text("Avg Heart Rate (bpm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(calories, { calories = it }, label = { Text("Calories Burned") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val d = distance.toDoubleOrNull() ?: 5.0
                    val m = duration.toIntOrNull() ?: 20
                    val h = avgHr.toLongOrNull() ?: 125L
                    val c = calories.toLongOrNull() ?: 200L
                    onSave(d.coerceAtLeast(0.1), m.coerceAtLeast(1), h.coerceAtLeast(40L), c.coerceAtLeast(10L))
                },
                colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary)
            ) { Text("Sync Cycling") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun LiveAdaptiveWatchFace(
    watch: SmartWatchOption,
    heartRate: Long,
    steps: Long,
    waterMl: Long,
    timerText: String,
    setsCompleted: Int
) {
    val pulse = rememberInfiniteTransition(label = "watch_pulse")
    val glow by pulse.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "watch_glow"
    )
    val isRound = watch.shape == WatchShape.ROUND
    val shape = if (isRound) CircleShape else RoundedCornerShape(38.dp)
    val stepsProgress = (steps / 10000f).coerceIn(0.08f, 1f)

    Box(
        modifier = Modifier
            .size(width = if (isRound) 186.dp else 172.dp, height = 186.dp)
            .clip(shape)
            .background(
                Brush.radialGradient(
                    listOf(watch.accent.copy(alpha = 0.14f * glow), IronObsidian, Color.Black)
                )
            )
            .border(3.dp, watch.accent.copy(alpha = 0.55f + 0.35f * glow), shape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val stroke = 7.dp.toPx()
            if (isRound) {
                drawCircle(color = IronSurfaceHigh, style = Stroke(stroke))
                drawArc(
                    color = watch.accent,
                    startAngle = -90f,
                    sweepAngle = 360f * stepsProgress,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke)
                )
            } else {
                drawRoundRect(
                    color = IronSurfaceHigh,
                    cornerRadius = CornerRadius(30.dp.toPx(), 30.dp.toPx()),
                    style = Stroke(stroke)
                )
                drawRoundRect(
                    color = watch.accent.copy(alpha = 0.85f),
                    cornerRadius = CornerRadius(30.dp.toPx(), 30.dp.toPx()),
                    size = Size(size.width, size.height),
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "IRONCORE",
                style = MaterialTheme.typography.labelSmall,
                color = watch.accent
            )
            Text(
                text = timerText,
                style = MaterialTheme.typography.displayMedium,
                color = Color.White
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = CoralPulse, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(2.dp))
                    Text("$heartRate", style = MaterialTheme.typography.labelSmall, color = CoralPulse)
                }
                Text("$setsCompleted sets", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "$steps steps • ${waterMl}ml",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
