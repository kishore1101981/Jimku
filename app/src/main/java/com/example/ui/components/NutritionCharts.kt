package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MealLog
import com.example.data.NutritionSettings
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.GlassBlue
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassPearl
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnGlassPearl
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

data class DailyNutritionBucket(
    val dateKey: String,
    val shortLabel: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val mealCount: Int
)

fun formatFriendlyDateLabel(dateKey: String, todayKey: String): String {
    if (dateKey == todayKey) return "Today"
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(dateKey) ?: return dateKey
        val cal = Calendar.getInstance().apply { time = date }
        val todayCal = Calendar.getInstance().apply { time = parser.parse(todayKey) ?: time }
        todayCal.add(Calendar.DAY_OF_YEAR, -1)
        if (cal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
            cal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)
        ) {
            "Yesterday"
        } else {
            SimpleDateFormat("EEE, MMM d", Locale.US).format(date)
        }
    } catch (_: Exception) {
        dateKey
    }
}

fun shiftDateKey(dateKey: String, dayDelta: Int): String {
    return try {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance().apply {
            time = fmt.parse(dateKey) ?: return dateKey
            add(Calendar.DAY_OF_YEAR, dayDelta)
        }
        fmt.format(cal.time)
    } catch (_: Exception) {
        dateKey
    }
}

fun buildNutritionBuckets(meals: List<MealLog>, todayKey: String, days: Int): List<DailyNutritionBucket> {
    val safeDays = days.coerceIn(7, 30)
    val byDate = meals.groupBy { it.dateKey }
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val shortFmt = SimpleDateFormat(if (safeDays <= 7) "EEE" else "d", Locale.US)
    val baseCal = Calendar.getInstance().apply {
        time = try {
            fmt.parse(todayKey) ?: time
        } catch (_: Exception) {
            time
        }
    }
    return (safeDays - 1 downTo 0).map { offset ->
        val dayCal = (baseCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, -offset)
        }
        val key = fmt.format(dayCal.time)
        val dayMeals = byDate[key].orEmpty()
        DailyNutritionBucket(
            dateKey = key,
            shortLabel = shortFmt.format(dayCal.time),
            calories = dayMeals.sumOf { it.calories.toInt() },
            proteinG = dayMeals.sumOf { it.proteinG },
            carbsG = dayMeals.sumOf { it.carbsG },
            fatG = dayMeals.sumOf { it.fatG },
            fiberG = dayMeals.sumOf { it.fiberG },
            mealCount = dayMeals.size
        )
    }
}

@Composable
fun DailyIntakeSummaryCard(
    selectedDateKey: String,
    todayKey: String,
    dayMeals: List<MealLog>,
    settings: NutritionSettings,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onResetToToday: () -> Unit,
    onEditGoals: () -> Unit
) {
    val totalCals = dayMeals.sumOf { it.calories.toInt() }
    val totalP = dayMeals.sumOf { it.proteinG }
    val totalC = dayMeals.sumOf { it.carbsG }
    val totalF = dayMeals.sumOf { it.fatG }
    val totalFiber = dayMeals.sumOf { it.fiberG }
    val goal = settings.dailyCalorieGoal.coerceAtLeast(1)
    val progress = (totalCals.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    val delta = goal - totalCals
    val isToday = selectedDateKey == todayKey
    val dateTitle = formatFriendlyDateLabel(selectedDateKey, todayKey)

    IronCard(containerColor = Color(0x3625303A)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPreviousDay,
                        modifier = Modifier.testTag("nutrition_prev_day_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Previous day",
                            tint = Color.White
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = dateTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                        if (!isToday) {
                            Text(
                                text = "Tap to return to Today",
                                style = MaterialTheme.typography.labelSmall,
                                color = SteelCyan,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onResetToToday)
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        } else {
                            Text(
                                text = "${dayMeals.size} ${if (dayMeals.size == 1) "meal" else "meals"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = onNextDay,
                        enabled = !isToday,
                        modifier = Modifier.testTag("nutrition_next_day_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Next day",
                            tint = if (isToday) Color.White.copy(alpha = 0.25f) else Color.White
                        )
                    }
                }

                IconButton(
                    onClick = onEditGoals,
                    modifier = Modifier.testTag("edit_nutrition_goals_btn")
                ) {
                    Icon(
                        Icons.Rounded.Edit,
                        contentDescription = "Edit daily nutrition goals",
                        tint = SteelCyan
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "$totalCals kcal",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White
                    )
                    Text(
                        text = "of $goal kcal goal",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                GlassPillTag(
                    text = if (delta >= 0) "$delta left" else "${-delta} over",
                    containerColor = if (delta >= 0) GlassEmerald.copy(alpha = 0.85f) else CoralPulse.copy(alpha = 0.9f),
                    contentColor = Color.White
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (totalCals > goal) CoralPulse else NeonVolt,
                trackColor = Color.White.copy(alpha = 0.14f),
                strokeCap = StrokeCap.Round
            )

            MacroRings(
                proteinG = totalP,
                carbsG = totalC,
                fatG = totalF,
                targetProtein = settings.dailyProteinGoal.toDouble(),
                targetCarbs = settings.dailyCarbsGoal.toDouble(),
                targetFat = settings.dailyFatGoal.toDouble()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassPillTag(
                    text = "Fiber ${totalFiber.toInt()}g / ${settings.dailyFiberGoal}g",
                    containerColor = GlassPearl.copy(alpha = 0.92f),
                    contentColor = OnGlassPearl
                )
                GlassPillTag(
                    text = "P ${settings.dailyProteinGoal}g • C ${settings.dailyCarbsGoal}g • F ${settings.dailyFatGoal}g",
                    containerColor = Color.White.copy(alpha = 0.12f),
                    contentColor = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun NutritionTrendsCard(
    meals: List<MealLog>,
    todayKey: String,
    selectedDateKey: String,
    selectedRangeDays: Int,
    calorieGoal: Int,
    onSelectRange: (Int) -> Unit,
    onSelectDate: (String) -> Unit
) {
    val buckets = remember(meals, todayKey, selectedRangeDays) {
        buildNutritionBuckets(meals, todayKey, selectedRangeDays)
    }
    val loggedBuckets = remember(buckets) { buckets.filter { it.calories > 0 } }
    val avgCalories = if (loggedBuckets.isNotEmpty()) loggedBuckets.sumOf { it.calories } / loggedBuckets.size else 0
    val avgProtein = if (loggedBuckets.isNotEmpty()) (loggedBuckets.sumOf { it.proteinG } / loggedBuckets.size).roundToInt() else 0
    val avgCarbs = if (loggedBuckets.isNotEmpty()) (loggedBuckets.sumOf { it.carbsG } / loggedBuckets.size).roundToInt() else 0
    val avgFat = if (loggedBuckets.isNotEmpty()) (loggedBuckets.sumOf { it.fatG } / loggedBuckets.size).roundToInt() else 0
    val maxVal = remember(buckets, calorieGoal) {
        maxOf(calorieGoal, buckets.maxOfOrNull { it.calories } ?: 0, 500) * 1.12f
    }

    IronCard(containerColor = Color(0x3625303A)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        Icons.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = SteelCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "Intake Over Time",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                        Text(
                            text = "${loggedBuckets.size}/$selectedRangeDays days logged • Avg $avgCalories kcal",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(7, 14, 30).forEach { range ->
                    val selected = selectedRangeDays == range
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) GlassBlue else Color.Transparent)
                            .clickable { onSelectRange(range) }
                            .testTag("nutrition_range_${range}d"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${range}D",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.72f)
                        )
                    }
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .pointerInput(buckets) {
                        detectTapGestures { offset ->
                            if (buckets.isEmpty()) return@detectTapGestures
                            val idx = ((offset.x / size.width) * buckets.size)
                                .toInt()
                                .coerceIn(0, buckets.lastIndex)
                            onSelectDate(buckets[idx].dateKey)
                        }
                    }
                    .testTag("nutrition_trend_chart")
            ) {
                val goalY = size.height - (calorieGoal.toFloat() / maxVal) * (size.height - 12.dp.toPx())
                drawLine(
                    color = SteelCyan.copy(alpha = 0.65f),
                    start = Offset(0f, goalY),
                    end = Offset(size.width, goalY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )

                val slotWidth = size.width / buckets.size.coerceAtLeast(1)
                val barWidth = (slotWidth * 0.62f).coerceIn(4.dp.toPx(), 24.dp.toPx())
                buckets.forEachIndexed { idx, bucket ->
                    val centerX = slotWidth * idx + slotWidth / 2f
                    val isSelected = bucket.dateKey == selectedDateKey
                    val barHeight = if (bucket.calories > 0) {
                        ((bucket.calories.toFloat() / maxVal) * (size.height - 12.dp.toPx())).coerceAtLeast(4.dp.toPx())
                    } else {
                        3.dp.toPx()
                    }
                    val topY = size.height - barHeight
                    val barColor = when {
                        isSelected -> NeonVolt
                        bucket.calories == 0 -> Color.White.copy(alpha = 0.14f)
                        bucket.calories > calorieGoal -> CoralPulse.copy(alpha = 0.85f)
                        else -> GlassEmerald.copy(alpha = 0.88f)
                    }
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(centerX - barWidth / 2f, topY),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                    if (isSelected) {
                        drawCircle(
                            color = Color.White,
                            radius = 3.dp.toPx(),
                            center = Offset(centerX, (topY - 6.dp.toPx()).coerceAtLeast(3.dp.toPx()))
                        )
                    }
                }
            }

            if (selectedRangeDays <= 14) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val step = if (selectedRangeDays == 7) 1 else 2
                    buckets.forEachIndexed { idx, bucket ->
                        val show = idx % step == 0 || bucket.dateKey == selectedDateKey
                        Text(
                            text = if (show) bucket.shortLabel else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (bucket.dateKey == selectedDateKey) NeonVolt else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(buckets.firstOrNull()?.dateKey.orEmpty(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Goal: $calorieGoal kcal", style = MaterialTheme.typography.labelSmall, color = SteelCyan)
                    Text("Today", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniAvgChip("Avg P", "${avgProtein}g", GlassBlue, Modifier.weight(1f))
                MiniAvgChip("Avg C", "${avgCarbs}g", GlassEmerald, Modifier.weight(1f))
                MiniAvgChip("Avg F", "${avgFat}g", EmberAmber, Modifier.weight(1f))
            }

            if (loggedBuckets.isEmpty()) {
                Text(
                    text = "Tap Snap Photo above to auto-log meals and populate your trend chart.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MiniAvgChip(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, FrostedBorder.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(value, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
    }
}

@Composable
fun MealEntryDialog(
    initialMeal: MealLog? = null,
    targetDateLabel: String,
    onDismiss: () -> Unit,
    onSave: (String, Int, Double, Double, Double, Double, String) -> Unit
) {
    var name by remember { mutableStateOf(initialMeal?.mealName.orEmpty()) }
    var cals by remember { mutableStateOf(initialMeal?.calories?.toString() ?: "450") }
    var p by remember { mutableStateOf(initialMeal?.proteinG?.toInt()?.toString() ?: "30") }
    var c by remember { mutableStateOf(initialMeal?.carbsG?.toInt()?.toString() ?: "45") }
    var f by remember { mutableStateOf(initialMeal?.fatG?.toInt()?.toString() ?: "15") }
    var fib by remember { mutableStateOf(initialMeal?.fiberG?.toInt()?.toString() ?: "5") }
    var notes by remember { mutableStateOf(initialMeal?.notes.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialMeal == null) "Add Meal ($targetDateLabel)" else "Edit Meal") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(name, { name = it }, label = { Text("Meal Name") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("meal_name_input"))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        cals,
                        { cals = it },
                        label = { Text("Calories (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            val est = (
                                (p.toDoubleOrNull() ?: 0.0) * 4.0 +
                                    (c.toDoubleOrNull() ?: 0.0) * 4.0 +
                                    (f.toDoubleOrNull() ?: 0.0) * 9.0
                                ).roundToInt()
                            cals = est.toString()
                        },
                        modifier = Modifier.testTag("auto_calc_calories_btn")
                    ) {
                        Icon(Icons.Rounded.Calculate, contentDescription = "Estimate calories from macros", tint = NeonVolt)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(p, { p = it }, label = { Text("Protein (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(c, { c = it }, label = { Text("Carbs (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(f, { f = it }, label = { Text("Fat (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(fib, { fib = it }, label = { Text("Fiber (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(notes, { notes = it }, label = { Text("Items / Notes") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isNotEmpty()) {
                        onSave(
                            trimmed,
                            cals.toIntOrNull() ?: 0,
                            p.toDoubleOrNull() ?: 0.0,
                            c.toDoubleOrNull() ?: 0.0,
                            f.toDoubleOrNull() ?: 0.0,
                            fib.toDoubleOrNull() ?: 0.0,
                            notes.trim()
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                modifier = Modifier.testTag("meal_dialog_save_btn")
            ) { Text(if (initialMeal == null) "Save" else "Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun NutritionGoalsDialog(
    current: NutritionSettings,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int, Int, Int) -> Unit
) {
    var cals by remember { mutableStateOf(current.dailyCalorieGoal.toString()) }
    var p by remember { mutableStateOf(current.dailyProteinGoal.toString()) }
    var c by remember { mutableStateOf(current.dailyCarbsGoal.toString()) }
    var f by remember { mutableStateOf(current.dailyFatGoal.toString()) }
    var fib by remember { mutableStateOf(current.dailyFiberGoal.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daily Nutrition Goals") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(cals, { cals = it }, label = { Text("Calories (kcal)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(p, { p = it }, label = { Text("Protein (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(c, { c = it }, label = { Text("Carbs (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(f, { f = it }, label = { Text("Fat (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(fib, { fib = it }, label = { Text("Fiber (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        cals.toIntOrNull() ?: current.dailyCalorieGoal,
                        p.toIntOrNull() ?: current.dailyProteinGoal,
                        c.toIntOrNull() ?: current.dailyCarbsGoal,
                        f.toIntOrNull() ?: current.dailyFatGoal,
                        fib.toIntOrNull() ?: current.dailyFiberGoal
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                modifier = Modifier.testTag("save_nutrition_goals_btn")
            ) { Text("Save Goals") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
