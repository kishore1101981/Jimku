package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExerciseCatalog
import com.example.data.NothingWidgetBridge
import com.example.data.NothingWidgetSnapshot
import com.example.data.NothingWidgetThemeStyle
import com.example.data.PinWidgetOutcome
import com.example.data.WorkoutRoutine
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.LocalGymTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NothingWidgetSheet(
    customRoutines: List<WorkoutRoutine>,
    onStartRoutineFromPreview: (String) -> Unit,
    onOpenChallengesFromPreview: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val gymTheme = LocalGymTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var snapshot by remember { mutableStateOf(NothingWidgetBridge.loadSnapshot(context)) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val availableRoutines = remember(customRoutines) {
        val customs = customRoutines.map { it.id to it.name }
        val starters = ExerciseCatalog.starterRoutines.map { it.id to it.name }
        (customs + starters).distinctBy { it.first }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = gymTheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    LiquidGlassSquircleIcon(
                        icon = Icons.Rounded.Widgets,
                        contentDescription = "Nothing OS Phone Widgets",
                        size = 44.dp,
                        iconSize = 22.dp,
                        accentWash = Color(0xFFD71920)
                    )
                    Column {
                        Text(
                            text = "Phone Home Widgets",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Nothing OS dot-matrix hub • daily, weekly, challenge, HR & steps",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                GlassPillTag(
                    text = "NOTHING OS",
                    containerColor = Color(0xFFD71920),
                    contentColor = Color.White
                )
            }

            // ---- Live Interactive Nothing OS 4x2 Hub Preview ----
            NothingHubLivePreviewCard(
                snapshot = snapshot,
                onTapStartWorkout = {
                    onDismiss()
                    onStartRoutineFromPreview(snapshot.quickRoutineId)
                },
                onTapChallenge = {
                    onDismiss()
                    onOpenChallengesFromPreview()
                }
            )

            // ---- Widget Visual Style Selector ----
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Widget Theme",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NothingWidgetThemeStyle.entries.forEach { style ->
                        val selected = snapshot.style == style
                        FilterChip(
                            selected = selected,
                            onClick = {
                                NothingWidgetBridge.saveWidgetPreferences(
                                    context = context,
                                    style = style,
                                    showSensors = snapshot.showSensors,
                                    preferredRoutineId = snapshot.quickRoutineId,
                                    preferredRoutineName = snapshot.quickRoutineName
                                )
                                snapshot = NothingWidgetBridge.loadSnapshot(context)
                            },
                            label = { Text(style.label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFD71920),
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("widget_style_chip_${style.wireName}")
                        )
                    }
                }
            }

            // ---- Quick-Start Routine Picker for Widget Button ----
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Quick-Start Routine on Widget",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableRoutines.forEach { (id, name) ->
                        val selected = snapshot.quickRoutineId == id
                        FilterChip(
                            selected = selected,
                            onClick = {
                                NothingWidgetBridge.saveWidgetPreferences(
                                    context = context,
                                    style = snapshot.style,
                                    showSensors = snapshot.showSensors,
                                    preferredRoutineId = id,
                                    preferredRoutineName = name
                                )
                                snapshot = NothingWidgetBridge.loadSnapshot(context)
                            },
                            label = { Text(name, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = gymTheme.primary,
                                selectedLabelColor = gymTheme.onPrimary
                            ),
                            modifier = Modifier.testTag("widget_routine_chip_$id")
                        )
                    }
                }
            }

            // ---- Show Live HR & Steps Toggle ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(gymTheme.surfaceContainer)
                    .border(1.dp, FrostedBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = "Show Live HR & Steps Count",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Display Nothing red BPM badge and dotted step tracker",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = snapshot.showSensors,
                    onCheckedChange = { enabled ->
                        NothingWidgetBridge.saveWidgetPreferences(
                            context = context,
                            style = snapshot.style,
                            showSensors = enabled,
                            preferredRoutineId = snapshot.quickRoutineId,
                            preferredRoutineName = snapshot.quickRoutineName
                        )
                        snapshot = NothingWidgetBridge.loadSnapshot(context)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFFD71920)
                    ),
                    modifier = Modifier.testTag("widget_show_sensors_toggle")
                )
            }

            statusMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassEmerald.copy(alpha = 0.16f))
                        .border(1.dp, GlassEmerald.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = Color.White)
                }
            }

            // ---- Pin to Phone Home Screen Buttons ----
            Button(
                onClick = {
                    statusMessage = when (NothingWidgetBridge.requestPinNothingWidget(context, isCompact = false)) {
                        PinWidgetOutcome.REQUESTED -> "Pin request sent! Confirm 'Add' in your phone launcher popup to place the 4×2 Workout Hub widget."
                        PinWidgetOutcome.UNSUPPORTED_LAUNCHER, PinWidgetOutcome.SDK_TOO_OLD ->
                            "Long-press an empty spot on your phone Home screen → Widgets → Jimku Polam → Jimku Workout & Health Hub."
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD71920),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("pin_nothing_hub_widget_btn")
            ) {
                Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Add 4×2 Nothing Hub Widget to Phone", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    statusMessage = when (NothingWidgetBridge.requestPinNothingWidget(context, isCompact = true)) {
                        PinWidgetOutcome.REQUESTED -> "Pin request sent! Confirm 'Add' in your phone launcher popup to place the 2×2 Quick Workout widget."
                        PinWidgetOutcome.UNSUPPORTED_LAUNCHER, PinWidgetOutcome.SDK_TOO_OLD ->
                            "Long-press your phone Home screen → Widgets → Jimku Polam → Jimku Quick Workout (2×2)."
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pin_nothing_compact_widget_btn")
            ) {
                Icon(Icons.Rounded.Widgets, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Add 2×2 Quick Workout Widget", color = Color.White, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun NothingHubLivePreviewCard(
    snapshot: NothingWidgetSnapshot,
    onTapStartWorkout: () -> Unit,
    onTapChallenge: () -> Unit
) {
    val isLight = snapshot.style == NothingWidgetThemeStyle.NOTHING_CERAMIC
    val bgColor = when (snapshot.style) {
        NothingWidgetThemeStyle.NOTHING_OBSIDIAN -> Color(0xFF141517)
        NothingWidgetThemeStyle.NOTHING_CERAMIC -> Color(0xFFF4F4F6)
        NothingWidgetThemeStyle.COLOR_OS_GLASS -> Color(0xFF1E2534)
    }
    val cardColor = when (snapshot.style) {
        NothingWidgetThemeStyle.NOTHING_OBSIDIAN -> Color(0xFF1C1E22)
        NothingWidgetThemeStyle.NOTHING_CERAMIC -> Color(0xFFE6E7EB)
        NothingWidgetThemeStyle.COLOR_OS_GLASS -> Color(0x2EFFFFFF)
    }
    val primaryText = if (isLight) Color(0xFF121316) else Color.White
    val secondaryText = if (isLight) Color(0xFF5D626B) else Color(0xFF9EA2AA)
    val idleDot = if (isLight) Color(0xFFC5C8D0) else Color(0xFF34373D)
    val nothingRed = Color(0xFFD71920)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .border(1.dp, if (isLight) Color(0xFFD0D3D8) else Color(0xFF32363E), RoundedCornerShape(24.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header: Dot + JIMKU + Daily + HR circle badge + Steps pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(nothingRed))
                Text(
                    text = "JIMKU • ${snapshot.dailyWorkoutsCount}D ${snapshot.dailySetsCount}S",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                    color = primaryText
                )
            }
            if (snapshot.showSensors) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(nothingRed)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (snapshot.heartRateBpm > 0L) "${snapshot.heartRateBpm} BPM" else "-- BPM",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(cardColor)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${snapshot.stepsToday} STP",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                            color = primaryText
                        )
                    }
                }
            }
        }

        // Middle Row: MON-SUN 3-dot weekly columns & Challenge progress
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
                modifier = Modifier
                    .weight(1.15f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardColor)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = "WEEKLY",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = secondaryText
                    )
                    Text(
                        text = "${snapshot.weeklyVolumeKg} KG",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                        color = primaryText
                    )
                }
                val days = listOf("M", "T", "W", "T", "F", "S", "S")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    days.forEachIndexed { idx, d ->
                        val lvl = snapshot.weeklyDayDots.getOrElse(idx) { 0 }
                        val isToday = idx == snapshot.todayDayIndex
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            for (tier in 3 downTo 1) {
                                val lit = tier <= lvl || (isToday && tier == 1)
                                Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                                    repeat(3) {
                                        Box(
                                            modifier = Modifier
                                                .size(3.5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isToday && lit -> nothingRed
                                                        lit -> primaryText
                                                        else -> idleDot
                                                    }
                                                )
                                        )
                                    }
                                }
                            }
                            Text(
                                text = d,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                color = if (isToday) primaryText else secondaryText
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(cardColor)
                    .clickable(onClick = onTapChallenge)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "GROUP CHALLENGE",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = secondaryText,
                    maxLines = 1
                )
                Text(
                    text = snapshot.challengeTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = primaryText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val done = snapshot.challengeDoneCount
                val total = snapshot.challengeTotalCount.coerceAtLeast(1)
                val filledDots = ((done.toFloat() / total.toFloat()) * 8f).toInt().coerceIn(0, 8)
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (i in 0 until 8) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (i < filledDots) nothingRed else idleDot)
                        )
                    }
                }
                Text(
                    text = if (snapshot.challengeTotalCount > 0) {
                        "$done/${snapshot.challengeTotalCount} • ${snapshot.challengeDaysLeft}D LEFT"
                    } else {
                        "${snapshot.challengeDaysLeft}D • TAP GROUP"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = secondaryText,
                    maxLines = 1
                )
            }
        }

        // Bottom Bar: Current Workout + Signal Red Start Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(cardColor)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = if (snapshot.isWorkoutActive) "CURRENT WORKOUT" else "WIDGET QUICK START",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = secondaryText
                )
                Text(
                    text = snapshot.currentWorkoutTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = primaryText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(nothingRed)
                    .clickable(onClick = onTapStartWorkout)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("widget_preview_start_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Text(
                    text = if (snapshot.isWorkoutActive) "RESUME" else "START",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}
