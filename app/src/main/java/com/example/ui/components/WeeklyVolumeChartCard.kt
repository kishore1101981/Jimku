package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PersonalRecord
import com.example.data.WorkoutLog
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.LocalGymTheme
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private enum class ChartMetricMode(val label: String) {
    VOLUME("Volume (kg)"),
    SETS("Sets & Focus")
}

private data class DailyWorkoutBucket(
    val dayKey: String,
    val shortLabel: String,
    val fullLabel: String,
    val isToday: Boolean,
    val volumeKg: Double,
    val setsCompleted: Long,
    val durationMinutes: Long,
    val caloriesBurned: Long,
    val sessionCount: Int,
    val routineTitles: List<String>
)

private data class WeeklyVolumeSummary(
    val days: List<DailyWorkoutBucket>,
    val totalVolumeKg: Double,
    val priorWeekVolumeKg: Double,
    val totalSets: Long,
    val totalSessions: Int,
    val activeDays: Int,
    val totalMinutes: Long
)

private fun buildWeeklyVolumeSummary(workoutLogs: List<WorkoutLog>): WeeklyVolumeSummary {
    val dayKeyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val shortFmt = SimpleDateFormat("EEE", Locale.US)
    val fullFmt = SimpleDateFormat("EEE, MMM d", Locale.US)
    val todayCal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val todayKey = dayKeyFmt.format(todayCal.time)

    val dayKeys = mutableListOf<String>()
    val shortLabels = mutableMapOf<String, String>()
    val fullLabels = mutableMapOf<String, String>()
    for (daysAgo in 6 downTo 0) {
        val c = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
        val key = dayKeyFmt.format(c.time)
        dayKeys.add(key)
        shortLabels[key] = if (daysAgo == 0) "Today" else shortFmt.format(c.time).take(3)
        fullLabels[key] = if (daysAgo == 0) "Today" else fullFmt.format(c.time)
    }

    val priorWeekKeys = mutableSetOf<String>()
    for (daysAgo in 13 downTo 7) {
        val c = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
        priorWeekKeys.add(dayKeyFmt.format(c.time))
    }

    val logsByDay = mutableMapOf<String, MutableList<WorkoutLog>>()
    var priorVolume = 0.0
    workoutLogs.forEach { log ->
        val date = log.createdAt?.toDate() ?: log.updatedAt?.toDate() ?: Date()
        val key = dayKeyFmt.format(date)
        when {
            key in shortLabels -> logsByDay.getOrPut(key) { mutableListOf() }.add(log)
            key in priorWeekKeys -> priorVolume += log.totalVolumeKg
        }
    }

    val buckets = dayKeys.map { key ->
        val entries = logsByDay[key].orEmpty()
        DailyWorkoutBucket(
            dayKey = key,
            shortLabel = shortLabels[key] ?: key,
            fullLabel = fullLabels[key] ?: key,
            isToday = key == todayKey,
            volumeKg = entries.sumOf { it.totalVolumeKg },
            setsCompleted = entries.sumOf { it.setsCompleted },
            durationMinutes = (entries.sumOf { it.durationSeconds } / 60L),
            caloriesBurned = entries.sumOf { it.caloriesBurned },
            sessionCount = entries.size,
            routineTitles = entries.mapNotNull { it.routineName.takeIf { name -> name.isNotBlank() } }.distinct()
        )
    }

    return WeeklyVolumeSummary(
        days = buckets,
        totalVolumeKg = buckets.sumOf { it.volumeKg },
        priorWeekVolumeKg = priorVolume,
        totalSets = buckets.sumOf { it.setsCompleted },
        totalSessions = buckets.sumOf { it.sessionCount },
        activeDays = buckets.count { it.sessionCount > 0 },
        totalMinutes = buckets.sumOf { it.durationMinutes }
    )
}

@Composable
fun WeeklyVolumeProgressCard(
    workoutLogs: List<WorkoutLog>,
    prs: List<PersonalRecord>,
    onStartWorkout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gymTheme = LocalGymTheme.current
    val summary = remember(workoutLogs) { buildWeeklyVolumeSummary(workoutLogs) }
    var metricMode by remember { mutableStateOf(ChartMetricMode.VOLUME) }
    var selectedDayIndex by remember(summary) {
        val lastActiveIdx = summary.days.indexOfLast { it.sessionCount > 0 }
        mutableIntStateOf(if (lastActiveIdx >= 0) lastActiveIdx else summary.days.lastIndex)
    }

    val values = remember(summary, metricMode) {
        summary.days.map { day ->
            when (metricMode) {
                ChartMetricMode.VOLUME -> day.volumeKg.toFloat()
                ChartMetricMode.SETS -> day.setsCompleted.toFloat()
            }
        }
    }
    val maxValue = remember(values) {
        (values.maxOrNull() ?: 0f).coerceAtLeast(1f)
    }
    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "weekly_chart_reveal"
    )

    val weekDeltaPercent: Int? = remember(summary) {
        if (summary.priorWeekVolumeKg > 1.0) {
            (((summary.totalVolumeKg - summary.priorWeekVolumeKg) / summary.priorWeekVolumeKg) * 100.0).roundToInt()
        } else null
    }

    val selectedDay = summary.days.getOrNull(selectedDayIndex) ?: summary.days.last()
    val hasAnyWeeklyWorkouts = summary.totalSessions > 0

    IronCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("weekly_volume_chart_card"),
        borderColor = gymTheme.primary.copy(alpha = 0.42f),
        containerColor = gymTheme.cardTint
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + Progress Delta Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(gymTheme.primary.copy(alpha = 0.20f))
                            .border(1.dp, gymTheme.primary.copy(alpha = 0.42f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BarChart,
                            contentDescription = "Weekly workout volume chart",
                            tint = gymTheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Weekly Volume & Progress",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${summary.activeDays}/7 active days • ${summary.totalSessions} sessions • ${prs.size} PRs",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val deltaLabel = when {
                    weekDeltaPercent != null && weekDeltaPercent >= 0 -> "+$weekDeltaPercent% vs last wk"
                    weekDeltaPercent != null -> "$weekDeltaPercent% vs last wk"
                    hasAnyWeeklyWorkouts -> "${summary.totalSets} sets"
                    else -> "7-Day Log"
                }
                GlassPillTag(
                    text = deltaLabel,
                    containerColor = when {
                        weekDeltaPercent != null && weekDeltaPercent >= 0 -> GlassEmerald
                        hasAnyWeeklyWorkouts -> gymTheme.primary
                        else -> gymTheme.surfaceHigh
                    },
                    contentColor = when {
                        weekDeltaPercent != null && weekDeltaPercent >= 0 -> Color.White
                        hasAnyWeeklyWorkouts -> gymTheme.onPrimary
                        else -> Color.White
                    }
                )
            }

            // Big Total + Metric Mode Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (metricMode == ChartMetricMode.VOLUME) {
                            "${formatVolumeKg(summary.totalVolumeKg)} kg"
                        } else {
                            "${summary.totalSets} sets"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (metricMode == ChartMetricMode.VOLUME) {
                            "7-day total lifted tonnage"
                        } else {
                            "${summary.totalMinutes} min active training"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = gymTheme.secondary
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChartMetricMode.entries.forEach { mode ->
                        val active = metricMode == mode
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (active) gymTheme.primary else gymTheme.surfaceHigh.copy(alpha = 0.72f)
                                )
                                .border(
                                    1.dp,
                                    if (active) gymTheme.primary else FrostedBorder,
                                    RoundedCornerShape(50)
                                )
                                .clickable { metricMode = mode }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("weekly_chart_mode_${mode.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (mode == ChartMetricMode.VOLUME) "Volume" else "Sets",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) gymTheme.onPrimary else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Custom Canvas Combo Chart (Bars + Smooth Trend Curve + Gridlines)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(gymTheme.background.copy(alpha = 0.55f))
                    .border(1.dp, FrostedBorder.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                    .padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 8.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Peak Y-axis caption
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (hasAnyWeeklyWorkouts) {
                                val peakText = if (metricMode == ChartMetricMode.VOLUME) {
                                    "Peak ${formatVolumeKg(maxValue.toDouble())} kg"
                                } else {
                                    "Peak ${maxValue.toInt()} sets"
                                }
                                peakText
                            } else {
                                "Peak —"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LegendDot(color = gymTheme.primary, label = "Daily")
                            LegendDot(color = gymTheme.secondary, label = "Trend")
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val count = values.size.coerceAtLeast(1)
                            val slotW = w / count
                            val barW = (slotW * 0.44f).coerceAtMost(24.dp.toPx())
                            val topPad = 6.dp.toPx()
                            val bottomPad = 4.dp.toPx()
                            val usableH = (h - topPad - bottomPad).coerceAtLeast(1f)

                            // Dashed horizontal grid lines (0%, 50%, 100%)
                            val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                            listOf(0f, 0.5f, 1f).forEach { frac ->
                                val gy = topPad + usableH * (1f - frac)
                                drawLine(
                                    color = Color.White.copy(alpha = if (frac == 0f) 0.16f else 0.08f),
                                    start = Offset(0f, gy),
                                    end = Offset(w, gy),
                                    strokeWidth = 1.dp.toPx(),
                                    pathEffect = if (frac == 0f) null else dash
                                )
                            }

                            val nodePoints = mutableListOf<Offset>()
                            values.forEachIndexed { idx, rawVal ->
                                val centerX = slotW * idx + slotW / 2f
                                val ratio = if (hasAnyWeeklyWorkouts) (rawVal / maxValue).coerceIn(0f, 1f) else 0f
                                val barHeight = (usableH * ratio * animProgress).coerceAtLeast(
                                    if (rawVal > 0f) 6.dp.toPx() else 2.dp.toPx()
                                )
                                val barTop = topPad + usableH - barHeight
                                val isSelected = idx == selectedDayIndex

                                // Selected day backdrop halo
                                if (isSelected) {
                                    drawRoundRect(
                                        color = gymTheme.primary.copy(alpha = 0.12f),
                                        topLeft = Offset(centerX - slotW * 0.40f, 0f),
                                        size = Size(slotW * 0.80f, h),
                                        cornerRadius = CornerRadius(10.dp.toPx())
                                    )
                                }

                                // Volume bar
                                val barBrush = if (rawVal > 0f) {
                                    Brush.verticalGradient(
                                        listOf(
                                            if (isSelected) gymTheme.primary else gymTheme.primary.copy(alpha = 0.82f),
                                            gymTheme.primaryContainer.copy(alpha = 0.72f)
                                        )
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.14f),
                                            Color.White.copy(alpha = 0.06f)
                                        )
                                    )
                                }
                                drawRoundRect(
                                    brush = barBrush,
                                    topLeft = Offset(centerX - barW / 2f, barTop),
                                    size = Size(barW, barHeight),
                                    cornerRadius = CornerRadius(6.dp.toPx())
                                )
                                nodePoints.add(Offset(centerX, barTop))
                            }

                            // Trend line + translucent gradient fill when workouts exist
                            if (hasAnyWeeklyWorkouts && nodePoints.size >= 2) {
                                val linePath = Path().apply {
                                    moveTo(nodePoints.first().x, nodePoints.first().y)
                                    for (i in 0 until nodePoints.lastIndex) {
                                        val p0 = nodePoints[i]
                                        val p1 = nodePoints[i + 1]
                                        val midX = (p0.x + p1.x) / 2f
                                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                                    }
                                }
                                val fillPath = Path().apply {
                                    addPath(linePath)
                                    lineTo(nodePoints.last().x, topPad + usableH)
                                    lineTo(nodePoints.first().x, topPad + usableH)
                                    close()
                                }
                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            gymTheme.secondary.copy(alpha = 0.22f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                drawPath(
                                    path = linePath,
                                    color = gymTheme.secondary,
                                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                                )
                                nodePoints.forEachIndexed { idx, pt ->
                                    val activePt = values[idx] > 0f || idx == selectedDayIndex
                                    if (activePt) {
                                        drawCircle(
                                            color = gymTheme.background,
                                            radius = 4.5.dp.toPx(),
                                            center = pt
                                        )
                                        drawCircle(
                                            color = if (idx == selectedDayIndex) gymTheme.primary else gymTheme.secondary,
                                            radius = 3.dp.toPx(),
                                            center = pt
                                        )
                                    }
                                }
                            }
                        }

                        // Invisible touch columns spanning the full bar height for easy tapping
                        Row(modifier = Modifier.fillMaxSize()) {
                            summary.days.forEachIndexed { idx, day ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clickable { selectedDayIndex = idx }
                                        .testTag("weekly_chart_day_${day.dayKey}")
                                )
                            }
                        }
                    }

                    // Day axis labels
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        summary.days.forEachIndexed { idx, day ->
                            val isSelected = idx == selectedDayIndex
                            Text(
                                text = day.shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected || day.isToday) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = when {
                                    isSelected -> gymTheme.primary
                                    day.isToday -> Color.White
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedDayIndex = idx }
                            )
                        }
                    }
                }
            }

            // Selected Day Breakdown / Empty Tip
            if (hasAnyWeeklyWorkouts) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(gymTheme.surface.copy(alpha = 0.72f))
                        .border(1.dp, gymTheme.primary.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                            contentDescription = null,
                            tint = gymTheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = if (selectedDay.sessionCount > 0) {
                                    "${selectedDay.fullLabel} • ${formatVolumeKg(selectedDay.volumeKg)} kg • ${selectedDay.setsCompleted} sets"
                                } else {
                                    "${selectedDay.fullLabel} • Rest & recovery day"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                            val detail = if (selectedDay.sessionCount > 0) {
                                val names = selectedDay.routineTitles.joinToString(", ").ifBlank { "Strength Session" }
                                "$names • ${selectedDay.durationMinutes} min • ${selectedDay.caloriesBurned} kcal"
                            } else {
                                "Tap any bar above to inspect daily workout volume"
                            }
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(gymTheme.surface.copy(alpha = 0.72f))
                        .border(1.dp, FrostedBorder.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FitnessCenter,
                            contentDescription = null,
                            tint = gymTheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Complete a workout in Train to plot your 7-day volume bars & progress trend.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onStartWorkout,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = gymTheme.primary,
                            contentColor = gymTheme.onPrimary
                        ),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("weekly_chart_start_workout_btn")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Train", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun formatVolumeKg(volumeKg: Double): String {
    val rounded = volumeKg.roundToInt()
    return NumberFormat.getIntegerInstance(Locale.US).format(rounded)
}
