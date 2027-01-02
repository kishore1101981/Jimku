package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FocusArea
import com.example.data.WorkoutLog
import com.example.ui.theme.GlassBlue
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.SteelCyan
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class MuscleFillOrigin(val label: String) {
    CENTER("Center"),
    MIXED("Mixed"),
    TOP("Top"),
    BOTTOM("Bottom")
}

enum class MuscleEasingPreset(
    val label: String,
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float
) {
    LINEAR("Linear", 0.00f, 0.00f, 1.00f, 1.00f),
    STRONG_OUT("Strong Out", 0.22f, 1.00f, 0.32f, 1.00f),
    STRONG_IN("Strong In", 0.68f, 0.00f, 0.78f, 0.00f),
    STRONG_IN_OUT("Strong In-Out", 0.85f, 0.00f, 0.15f, 1.00f),
    SMOOTH_IN_OUT("Smooth In-Out", 0.42f, 0.00f, 0.58f, 1.00f);

    fun toEasing(): CubicBezierEasing = CubicBezierEasing(x1, y1, x2, y2)
    fun coordsText(): String = String.format(Locale.US, "%.2f, %.2f, %.2f, %.2f", x1, y1, x2, y2)
}

private enum class MuscleZone(
    val orderTop: Float,
    val orderBottom: Float,
    val orderCenter: Float,
    val orderMixed: Float
) {
    TRAPS(0.08f, 0.90f, 0.50f, 0.35f),
    SHOULDERS(0.14f, 0.82f, 0.38f, 0.10f),
    CHEST(0.24f, 0.70f, 0.12f, 0.45f),
    BACK(0.24f, 0.70f, 0.15f, 0.25f),
    ABS(0.40f, 0.56f, 0.04f, 0.60f),
    BICEPS(0.32f, 0.64f, 0.56f, 0.75f),
    TRICEPS(0.32f, 0.64f, 0.56f, 0.50f),
    FOREARMS(0.48f, 0.48f, 0.78f, 0.85f),
    GLUTES(0.54f, 0.42f, 0.28f, 0.20f),
    QUADS(0.68f, 0.26f, 0.46f, 0.65f),
    HAMSTRINGS(0.68f, 0.26f, 0.48f, 0.40f),
    CALVES(0.88f, 0.08f, 0.86f, 0.90f);

    fun staggerOffset(origin: MuscleFillOrigin): Float = when (origin) {
        MuscleFillOrigin.TOP -> orderTop
        MuscleFillOrigin.BOTTOM -> orderBottom
        MuscleFillOrigin.CENTER -> orderCenter
        MuscleFillOrigin.MIXED -> orderMixed
    }
}

private val HeatNotWorked = Color(0xFFDADEE2)
private val HeatLight = Color(0xFFD8E565)
private val HeatModerate = Color(0xFF83DB63)
private val HeatStrong = Color(0xFF39B54A)
private val HeatMax = Color(0xFF17782C)

private fun heatColor(level: Int): Color = when (level.coerceIn(0, 4)) {
    1 -> HeatLight
    2 -> HeatModerate
    3 -> HeatStrong
    4 -> HeatMax
    else -> HeatNotWorked
}

private data class MuscleDayBucket(
    val dateKey: String,
    val dayShort: String,
    val dayNum: String,
    val workoutCount: Int,
    val totalSets: Long,
    val zoneLevels: Map<MuscleZone, Int>
)

private fun mapFocusAreaToZones(focus: FocusArea, sets: Long): Map<MuscleZone, Int> {
    val intensity = when {
        sets >= 16L -> 4
        sets >= 10L -> 3
        sets >= 5L -> 2
        sets >= 1L -> 1
        else -> 1
    }
    val secondary = (intensity - 1).coerceAtLeast(1)
    return when (focus) {
        FocusArea.CHEST -> mapOf(
            MuscleZone.CHEST to intensity,
            MuscleZone.SHOULDERS to secondary,
            MuscleZone.TRICEPS to secondary
        )
        FocusArea.BACK -> mapOf(
            MuscleZone.BACK to intensity,
            MuscleZone.TRAPS to secondary,
            MuscleZone.BICEPS to secondary,
            MuscleZone.FOREARMS to 1
        )
        FocusArea.SHOULDERS -> mapOf(
            MuscleZone.SHOULDERS to intensity,
            MuscleZone.TRAPS to secondary,
            MuscleZone.TRICEPS to 1
        )
        FocusArea.ARMS -> mapOf(
            MuscleZone.BICEPS to intensity,
            MuscleZone.TRICEPS to intensity,
            MuscleZone.FOREARMS to secondary
        )
        FocusArea.ABS -> mapOf(
            MuscleZone.ABS to intensity,
            MuscleZone.BACK to 1
        )
        FocusArea.LEGS -> mapOf(
            MuscleZone.QUADS to intensity,
            MuscleZone.HAMSTRINGS to secondary,
            MuscleZone.GLUTES to intensity,
            MuscleZone.CALVES to secondary
        )
        FocusArea.CARDIO -> mapOf(
            MuscleZone.QUADS to secondary,
            MuscleZone.CALVES to intensity,
            MuscleZone.ABS to 1,
            MuscleZone.GLUTES to 1
        )
        FocusArea.FULL_BODY -> mapOf(
            MuscleZone.CHEST to intensity,
            MuscleZone.BACK to intensity,
            MuscleZone.SHOULDERS to secondary,
            MuscleZone.ABS to secondary,
            MuscleZone.QUADS to intensity,
            MuscleZone.HAMSTRINGS to secondary,
            MuscleZone.GLUTES to secondary,
            MuscleZone.BICEPS to 1,
            MuscleZone.TRICEPS to 1,
            MuscleZone.CALVES to 1
        )
    }
}

private fun buildWeekMuscleBuckets(workoutLogs: List<WorkoutLog>): List<MuscleDayBucket> {
    val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val dayShortFmt = SimpleDateFormat("EEE", Locale.US)
    val dayNumFmt = SimpleDateFormat("d", Locale.US)
    val byDate = workoutLogs.groupBy { log ->
        val dt = log.createdAt?.toDate()
        if (dt != null) keyFmt.format(dt) else keyFmt.format(Calendar.getInstance().time)
    }
    val today = Calendar.getInstance()
    return (6 downTo 0).map { back ->
        val cal = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -back) }
        val key = keyFmt.format(cal.time)
        val logs = byDate[key].orEmpty()
        val combined = mutableMapOf<MuscleZone, Int>()
        logs.forEach { log ->
            val area = FocusArea.fromWire(log.focusArea)
            val mapped = mapFocusAreaToZones(area, log.setsCompleted)
            mapped.forEach { (zone, lvl) ->
                combined[zone] = maxOf(combined[zone] ?: 0, lvl)
            }
        }
        MuscleDayBucket(
            dateKey = key,
            dayShort = dayShortFmt.format(cal.time).uppercase(Locale.US),
            dayNum = dayNumFmt.format(cal.time),
            workoutCount = logs.size,
            totalSets = logs.sumOf { it.setsCompleted },
            zoneLevels = combined
        )
    }
}

private val PreviewDemoZones: Map<MuscleZone, Int> = mapOf(
    MuscleZone.CHEST to 3,
    MuscleZone.ABS to 1,
    MuscleZone.SHOULDERS to 2,
    MuscleZone.BACK to 4,
    MuscleZone.TRAPS to 4,
    MuscleZone.BICEPS to 2,
    MuscleZone.TRICEPS to 3,
    MuscleZone.FOREARMS to 1,
    MuscleZone.GLUTES to 3,
    MuscleZone.QUADS to 2,
    MuscleZone.HAMSTRINGS to 3,
    MuscleZone.CALVES to 2
)

/**
 * Compact interactive Home Dashboard card launching the live Muscle Map & Animation Control Studio.
 */
@Composable
fun MuscleMapDashboardCard(
    workoutLogs: List<WorkoutLog>,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val buckets = remember(workoutLogs) { buildWeekMuscleBuckets(workoutLogs) }
    val weeklyZones = remember(buckets) {
        val merged = mutableMapOf<MuscleZone, Int>()
        buckets.forEach { b ->
            b.zoneLevels.forEach { (z, lvl) -> merged[z] = maxOf(merged[z] ?: 0, lvl) }
        }
        merged
    }
    val hasRealData = weeklyZones.isNotEmpty()
    val displayZones = if (hasRealData) weeklyZones else PreviewDemoZones
    var replaySeed by remember { mutableIntStateOf(0) }
    val anim = remember { Animatable(1f) }

    LaunchedEffect(replaySeed) {
        if (replaySeed > 0) {
            anim.snapTo(0f)
            anim.animateTo(1f, tween(1100, easing = MuscleEasingPreset.STRONG_OUT.toEasing()))
        }
    }

    IronCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenStudio)
            .testTag("home_muscle_map_card"),
        containerColor = Color(0x3625303A)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidGlassSquircleIcon(
                        icon = Icons.Rounded.AccessibilityNew,
                        contentDescription = "Muscle Map",
                        size = 38.dp,
                        iconSize = 20.dp,
                        cornerRadius = 12.dp,
                        tint = Color.White,
                        accentWash = GlassEmerald
                    )
                    Column {
                        Text(
                            text = "Muscle Map & Animation",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = if (hasRealData) {
                                "${weeklyZones.size} muscle groups trained this week"
                            } else {
                                "Previewing recovery wave • Tap to customize"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                GlassPillTag(
                    text = "Studio",
                    containerColor = NeonVolt,
                    contentColor = Color.White
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF6F7F8))
                    .padding(vertical = 8.dp, horizontal = 12.dp)
            ) {
                DualMuscleAnatomyCanvas(
                    zoneLevels = displayZones,
                    progress = anim.value,
                    femaleMorph = 0f,
                    buildScale = 1.0f,
                    fillOrigin = MuscleFillOrigin.CENTER,
                    glowSoftnessPx = 4f,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { replaySeed++ },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("home_muscle_load_in_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Load In", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onOpenStudio,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF0B2C2F)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("home_open_animation_studio_btn")
                ) {
                    Icon(Icons.Rounded.Animation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Controls", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

/**
 * Full real-time Muscle Map & Animation Control Studio bottom sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuscleMapAnimationSheet(
    workoutLogs: List<WorkoutLog>,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val buckets = remember(workoutLogs) { buildWeekMuscleBuckets(workoutLogs) }

    var selectedDayIndex by remember { mutableIntStateOf(buckets.lastIndex.coerceAtLeast(0)) }
    var usePreviewData by remember { mutableStateOf(workoutLogs.isEmpty()) }
    var isFemale by remember { mutableStateOf(false) }
    var fillOrigin by remember { mutableStateOf(MuscleFillOrigin.BOTTOM) }
    var buildScale by remember { mutableFloatStateOf(1.0f) }
    var durationSec by remember { mutableFloatStateOf(1.28f) }
    var glowBlurPx by remember { mutableFloatStateOf(4f) }
    var easingPreset by remember { mutableStateOf(MuscleEasingPreset.STRONG_OUT) }
    var triggerCount by remember { mutableIntStateOf(1) }

    val femaleMorph by animateFloatAsState(
        targetValue = if (isFemale) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "anatomy_gender_morph"
    )
    val animProgress = remember { Animatable(0f) }

    LaunchedEffect(triggerCount, selectedDayIndex, fillOrigin, durationSec, easingPreset, usePreviewData) {
        animProgress.snapTo(0f)
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = (durationSec * 1000f).toInt().coerceIn(250, 3000),
                easing = easingPreset.toEasing()
            )
        )
    }

    val activeBucket = buckets.getOrNull(selectedDayIndex)
    val activeZones = when {
        usePreviewData -> PreviewDemoZones
        activeBucket != null && activeBucket.zoneLevels.isNotEmpty() -> activeBucket.zoneLevels
        else -> emptyMap()
    }
    val monthHeader = remember {
        SimpleDateFormat("MMMM, yyyy", Locale.US).format(Calendar.getInstance().time)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFEDEDEF),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Animation Control",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF6B7280)
                    )
                    Text(
                        text = "Muscle Map",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF14171A)
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_muscle_studio_btn")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close animation studio", tint = Color(0xFF14171A))
                }
            }

            // Live Muscle Map Canvas Card (with weekly calendar strip & intensity legend)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE0E3E6), RoundedCornerShape(24.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = monthHeader,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF14171A)
                    )
                    TextButton(
                        onClick = { usePreviewData = !usePreviewData },
                        modifier = Modifier.height(48.dp).testTag("muscle_toggle_preview_btn")
                    ) {
                        Text(
                            text = if (usePreviewData) "Preview Data" else "My Workouts",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (usePreviewData) Color(0xFFFF6D00) else HeatMax
                        )
                    }
                }

                // Weekly Calendar Strip with activity rings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    buckets.forEachIndexed { idx, bucket ->
                        val isSelected = idx == selectedDayIndex
                        val hasWork = bucket.workoutCount > 0 || (usePreviewData && idx == buckets.lastIndex)
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Color(0xFFEAF6EC) else Color.Transparent)
                                .clickable { selectedDayIndex = idx }
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                .testTag("muscle_day_$idx"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = bucket.dayShort,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                                color = if (isSelected) HeatMax else Color(0xFF8A929A)
                            )
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 2.dp,
                                        color = if (hasWork) HeatStrong else Color(0xFFDADEE2),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (hasWork) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = HeatMax,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = bucket.dayNum,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF3E454C)
                                    )
                                }
                            }
                        }
                    }
                }

                // Front & Back Animated Vector Muscle Silhouettes
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(215.dp)
                        .testTag("muscle_map_canvas")
                ) {
                    DualMuscleAnatomyCanvas(
                        zoneLevels = activeZones,
                        progress = animProgress.value,
                        femaleMorph = femaleMorph,
                        buildScale = buildScale,
                        fillOrigin = fillOrigin,
                        glowSoftnessPx = glowBlurPx,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Color Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LegendDot("None", HeatNotWorked)
                    LegendDot("Light", HeatLight)
                    LegendDot("Mod", HeatModerate)
                    LegendDot("Strong", HeatStrong)
                    LegendDot("Max", HeatMax)
                }
            }

            // Action Row: Load in + Male / Female Segmented Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { triggerCount++ },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF14171A)),
                    modifier = Modifier.height(48.dp).testTag("muscle_load_in_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Load in", fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFDFE2E6))
                        .padding(4.dp)
                ) {
                    SegmentOption("Male", !isFemale, { isFemale = false }, Modifier.weight(1f), "muscle_gender_male")
                    SegmentOption("Female", isFemale, { isFemale = true }, Modifier.weight(1f), "muscle_gender_female")
                }
            }

            // Fill Origin 4-Way Selector (Center / Mixed / Top / Bottom)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MuscleFillOrigin.entries.forEach { origin ->
                    val selected = fillOrigin == origin
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Color(0xFFE7EAEE) else Color.Transparent)
                            .clickable { fillOrigin = origin }
                            .testTag("muscle_origin_${origin.name.lowercase(Locale.US)}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (selected) Color(0xFF14171A) else Color(0xFFB0B7BF))
                            )
                            Text(
                                text = origin.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) Color(0xFF14171A) else Color(0xFF6B7280),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Real-Time Sliders: Build Width, Duration/Speed, Softness/Blur Glow
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                LabeledSliderRow(
                    label = "Build",
                    readout = String.format(Locale.US, "%.0f%%", buildScale * 100f),
                    value = buildScale,
                    range = 0.85f..1.20f,
                    onValueChange = { buildScale = it }
                )
                LabeledSliderRow(
                    label = "Speed",
                    readout = String.format(Locale.US, "%.2fs", durationSec),
                    value = durationSec,
                    range = 0.30f..2.50f,
                    onValueChange = { durationSec = it }
                )
                LabeledSliderRow(
                    label = "Softness",
                    readout = "${glowBlurPx.toInt()}px",
                    value = glowBlurPx,
                    range = 0f..12f,
                    onValueChange = { glowBlurPx = it }
                )
            }

            // Easing Curve Canvas + Presets
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Easing Curve",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF14171A)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        EasingCurveGraph(
                            preset = easingPreset,
                            progress = animProgress.value,
                            modifier = Modifier
                                .size(112.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF6F7F8))
                                .border(1.dp, Color(0xFFE0E3E6), RoundedCornerShape(14.dp))
                        )
                        Text(
                            text = easingPreset.coordsText(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = Color(0xFF6B7280)
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        MuscleEasingPreset.entries.forEach { preset ->
                            val selected = easingPreset == preset
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) Color(0xFF14171A) else Color(0xFFF1F3F5))
                                    .clickable { easingPreset = preset }
                                    .padding(horizontal = 10.dp)
                                    .testTag("muscle_easing_${preset.name.lowercase(Locale.US)}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) Color.White else Color(0xFF4B5563),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Reset to defaults
            Button(
                onClick = {
                    isFemale = false
                    fillOrigin = MuscleFillOrigin.BOTTOM
                    buildScale = 1.0f
                    durationSec = 1.28f
                    glowBlurPx = 4f
                    easingPreset = MuscleEasingPreset.STRONG_OUT
                    triggerCount++
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF14171A)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("muscle_reset_defaults_btn")
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Reset to defaults", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SegmentOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) Color.White else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) Color(0xFF14171A) else Color(0xFF6B7280)
        )
    }
}

@Composable
private fun LabeledSliderRow(
    label: String,
    readout: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF3E454C))
            Text(readout, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = HeatMax)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF14171A),
                activeTrackColor = HeatStrong,
                inactiveTrackColor = Color(0xFFE0E3E6)
            )
        )
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color(0xFF4B5563))
    }
}

@Composable
private fun EasingCurveGraph(
    preset: MuscleEasingPreset,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.padding(10.dp)) {
        val w = size.width
        val h = size.height
        // Grid lines
        for (i in 1..3) {
            val f = i / 4f
            drawLine(Color(0xFFE5E7EB), Offset(w * f, 0f), Offset(w * f, h), 1.dp.toPx())
            drawLine(Color(0xFFE5E7EB), Offset(0f, h * f), Offset(w, h * f), 1.dp.toPx())
        }
        val path = Path().apply {
            moveTo(0f, h)
            cubicTo(
                w * preset.x1,
                h * (1f - preset.y1),
                w * preset.x2,
                h * (1f - preset.y2),
                w,
                0f
            )
        }
        drawPath(path, color = Color(0xFF14171A), style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))

        val eased = preset.toEasing().transform(progress.coerceIn(0f, 1f))
        val dotX = w * progress.coerceIn(0f, 1f)
        val dotY = h * (1f - eased.coerceIn(0f, 1f))
        drawCircle(HeatStrong.copy(alpha = 0.28f), radius = 8.dp.toPx(), center = Offset(dotX, dotY))
        drawCircle(Color.White, radius = 4.5.dp.toPx(), center = Offset(dotX, dotY))
        drawCircle(Color(0xFF14171A), radius = 4.5.dp.toPx(), center = Offset(dotX, dotY), style = Stroke(width = 2.dp.toPx()))
    }
}

@Composable
private fun DualMuscleAnatomyCanvas(
    zoneLevels: Map<MuscleZone, Int>,
    progress: Float,
    femaleMorph: Float,
    buildScale: Float,
    fillOrigin: MuscleFillOrigin,
    glowSoftnessPx: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val halfW = size.width / 2f
        val bodyH = size.height
        drawFigure(
            centerX = halfW * 0.5f,
            height = bodyH,
            isBack = false,
            zoneLevels = zoneLevels,
            progress = progress,
            femaleMorph = femaleMorph,
            buildScale = buildScale,
            fillOrigin = fillOrigin,
            glowSoftnessPx = glowSoftnessPx
        )
        drawFigure(
            centerX = halfW + halfW * 0.5f,
            height = bodyH,
            isBack = true,
            zoneLevels = zoneLevels,
            progress = progress,
            femaleMorph = femaleMorph,
            buildScale = buildScale,
            fillOrigin = fillOrigin,
            glowSoftnessPx = glowSoftnessPx
        )
    }
}

private fun DrawScope.drawFigure(
    centerX: Float,
    height: Float,
    isBack: Boolean,
    zoneLevels: Map<MuscleZone, Int>,
    progress: Float,
    femaleMorph: Float,
    buildScale: Float,
    fillOrigin: MuscleFillOrigin,
    glowSoftnessPx: Float
) {
    fun zoneColor(zone: MuscleZone): Color {
        val lvl = zoneLevels[zone] ?: 0
        if (lvl == 0) return HeatNotWorked
        val delay = zone.staggerOffset(fillOrigin) * 0.45f
        val local = ((progress - delay) / 0.55f).coerceIn(0f, 1f)
        return lerp(HeatNotWorked, heatColor(lvl), local)
    }

    fun drawZoneRect(
        zone: MuscleZone,
        topLeft: Offset,
        size: Size,
        radius: Float
    ) {
        val col = zoneColor(zone)
        if ((zoneLevels[zone] ?: 0) > 0 && glowSoftnessPx > 0.5f) {
            drawRoundRect(
                color = col.copy(alpha = 0.24f),
                topLeft = Offset(topLeft.x - glowSoftnessPx * 0.5f, topLeft.y - glowSoftnessPx * 0.5f),
                size = Size(size.width + glowSoftnessPx, size.height + glowSoftnessPx),
                cornerRadius = CornerRadius(radius + glowSoftnessPx * 0.5f, radius + glowSoftnessPx * 0.5f)
            )
        }
        drawRoundRect(
            color = col,
            topLeft = topLeft,
            size = size,
            cornerRadius = CornerRadius(radius, radius)
        )
    }

    val shoulderW = height * (0.28f - 0.04f * femaleMorph) * buildScale
    val torsoW = height * (0.21f - 0.03f * femaleMorph) * buildScale
    val hipW = height * (0.19f + 0.05f * femaleMorph) * buildScale
    val headR = height * 0.068f

    // Head & neck
    drawCircle(color = Color(0xFFDADEE2), radius = headR, center = Offset(centerX, height * 0.09f))
    drawRoundRect(
        color = zoneColor(MuscleZone.TRAPS),
        topLeft = Offset(centerX - torsoW * 0.24f, height * 0.155f),
        size = Size(torsoW * 0.48f, height * 0.045f),
        cornerRadius = CornerRadius(8f, 8f)
    )

    // Shoulders / Delts
    val deltW = shoulderW * 0.22f
    val deltH = height * 0.105f
    drawZoneRect(MuscleZone.SHOULDERS, Offset(centerX - shoulderW * 0.5f - deltW * 0.3f, height * 0.19f), Size(deltW, deltH), 14f)
    drawZoneRect(MuscleZone.SHOULDERS, Offset(centerX + shoulderW * 0.5f - deltW * 0.7f, height * 0.19f), Size(deltW, deltH), 14f)

    if (!isBack) {
        // Chest (left/right pecs)
        val pecW = torsoW * 0.44f
        drawZoneRect(MuscleZone.CHEST, Offset(centerX - pecW - 3f, height * 0.20f), Size(pecW, height * 0.10f), 10f)
        drawZoneRect(MuscleZone.CHEST, Offset(centerX + 3f, height * 0.20f), Size(pecW, height * 0.10f), 10f)

        // Abs (3x2 core blocks)
        val abW = torsoW * 0.26f
        val abH = height * 0.052f
        for (row in 0..2) {
            val y = height * 0.315f + row * (abH + 4f)
            drawZoneRect(MuscleZone.ABS, Offset(centerX - abW - 2f, y), Size(abW, abH), 6f)
            drawZoneRect(MuscleZone.ABS, Offset(centerX + 2f, y), Size(abW, abH), 6f)
        }
    } else {
        // Upper / Mid Back & Lats
        drawZoneRect(MuscleZone.TRAPS, Offset(centerX - torsoW * 0.4f, height * 0.185f), Size(torsoW * 0.8f, height * 0.075f), 10f)
        drawZoneRect(MuscleZone.BACK, Offset(centerX - torsoW * 0.48f, height * 0.22f), Size(torsoW * 0.45f, height * 0.19f), 12f)
        drawZoneRect(MuscleZone.BACK, Offset(centerX + torsoW * 0.03f, height * 0.22f), Size(torsoW * 0.45f, height * 0.19f), 12f)
        drawZoneRect(MuscleZone.BACK, Offset(centerX - torsoW * 0.22f, height * 0.40f), Size(torsoW * 0.44f, height * 0.065f), 8f)
    }

    // Arms (Biceps / Triceps + Forearms)
    val armZone = if (isBack) MuscleZone.TRICEPS else MuscleZone.BICEPS
    val armW = height * 0.055f * buildScale
    drawZoneRect(armZone, Offset(centerX - shoulderW * 0.56f - armW * 0.45f, height * 0.295f), Size(armW, height * 0.135f), 12f)
    drawZoneRect(armZone, Offset(centerX + shoulderW * 0.56f - armW * 0.55f, height * 0.295f), Size(armW, height * 0.135f), 12f)
    drawZoneRect(MuscleZone.FOREARMS, Offset(centerX - shoulderW * 0.62f - armW * 0.4f, height * 0.44f), Size(armW * 0.85f, height * 0.125f), 10f)
    drawZoneRect(MuscleZone.FOREARMS, Offset(centerX + shoulderW * 0.62f - armW * 0.45f, height * 0.44f), Size(armW * 0.85f, height * 0.125f), 10f)

    // Glutes (Back) or Hip bridge (Front)
    if (isBack) {
        drawZoneRect(MuscleZone.GLUTES, Offset(centerX - hipW * 0.48f, height * 0.475f), Size(hipW * 0.46f, height * 0.095f), 16f)
        drawZoneRect(MuscleZone.GLUTES, Offset(centerX + hipW * 0.02f, height * 0.475f), Size(hipW * 0.46f, height * 0.095f), 16f)
    } else {
        drawRoundRect(
            color = HeatNotWorked,
            topLeft = Offset(centerX - hipW * 0.42f, height * 0.475f),
            size = Size(hipW * 0.84f, height * 0.065f),
            cornerRadius = CornerRadius(12f, 12f)
        )
    }

    // Thighs (Quads / Hamstrings)
    val thighZone = if (isBack) MuscleZone.HAMSTRINGS else MuscleZone.QUADS
    val legW = hipW * 0.40f
    drawZoneRect(thighZone, Offset(centerX - hipW * 0.46f, height * 0.55f), Size(legW, height * 0.205f), 16f)
    drawZoneRect(thighZone, Offset(centerX + hipW * 0.46f - legW, height * 0.55f), Size(legW, height * 0.205f), 16f)

    // Calves
    val calfW = legW * 0.72f
    drawZoneRect(MuscleZone.CALVES, Offset(centerX - hipW * 0.42f + (legW - calfW) * 0.3f, height * 0.775f), Size(calfW, height * 0.165f), 14f)
    drawZoneRect(MuscleZone.CALVES, Offset(centerX + hipW * 0.42f - calfW - (legW - calfW) * 0.3f, height * 0.775f), Size(calfW, height * 0.165f), 14f)
}
