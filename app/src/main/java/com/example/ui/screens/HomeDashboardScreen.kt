package com.example.ui.screens

import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.data.AppUpdateUiState
import com.example.data.Exercise
import com.example.data.ExerciseCatalog
import com.example.data.FocusArea
import com.example.data.HealthDailyLog
import com.example.data.IronCoreRepository
import com.example.data.MealLog
import com.example.data.PersonalRecord
import com.example.data.UserProfile
import com.example.data.WatchCatalog
import com.example.data.WatchPreferences
import com.example.data.WorkoutLog
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.BmiGaugeBar
import com.example.ui.components.ExerciseMiniSample
import com.example.ui.components.ExerciseSampleDialog
import com.example.ui.components.IronCard
import com.example.ui.components.JimkuPolamEmblem
import com.example.ui.components.MacroRings
import com.example.ui.components.MetricPill
import com.example.ui.components.SparklineChart
import com.example.ui.components.TripleTapDetector
import com.example.ui.components.sampleExerciseForFocus
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronOutline
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan
import com.example.ui.theme.VioletSleep
import java.util.Calendar

@Composable
fun HomeDashboardScreen(
    profile: UserProfile?,
    healthLogs: List<HealthDailyLog>,
    meals: List<MealLog>,
    workoutLogs: List<WorkoutLog>,
    prs: List<PersonalRecord>,
    onQuickWater: (Long) -> Unit,
    onSaveHealth: (Double, Long, Long, Long, Double, Long) -> Unit,
    onOpenScanner: () -> Unit,
    onStartQuickRoutine: (FocusArea) -> Unit,
    onOpenWearPreview: () -> Unit,
    onOpenSecretOwnerMenu: () -> Unit = {},
    onTriggerMeaningEasterEgg: () -> Unit = {},
    appUpdateState: AppUpdateUiState = AppUpdateUiState.Idle,
    onOpenAppUpdates: () -> Unit = {}
) {
    val context = LocalContext.current
    val watchPrefs = remember(context) { WatchPreferences(context.applicationContext) }
    val selectedWatchId by watchPrefs.selectedWatchId.collectAsStateWithLifecycle(initialValue = "samsung")
    val selectedWatch = WatchCatalog.byId(selectedWatchId)
    val todayKey = remember { IronCoreRepository.todayDateKey() }
    val todayLog = healthLogs.firstOrNull { it.dateKey == todayKey } ?: healthLogs.firstOrNull()
    val todayMeals = meals.filter { it.dateKey == todayKey }
    val calIn = todayMeals.sumOf { it.calories }
    val proteinIn = todayMeals.sumOf { it.proteinG }
    val carbsIn = todayMeals.sumOf { it.carbsG }
    val fatIn = todayMeals.sumOf { it.fatG }

    val weightKg = todayLog?.weightKg ?: 75.0
    val heightCm = profile?.heightCm ?: 175.0
    val heightM = (heightCm / 100.0).coerceAtLeast(1.0)
    val bmi = weightKg / (heightM * heightM)

    val dayIndex = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val dailyQuote = remember(dayIndex) { ExerciseCatalog.quotes[dayIndex % ExerciseCatalog.quotes.size] }
    var showEditHealthDialog by remember { mutableStateOf(false) }
    var sampleExercise by remember { mutableStateOf<Exercise?>(null) }
    var showFullEmblem by remember { mutableStateOf(false) }
    val logoTripleTap = remember { TripleTapDetector() }
    val appNameTripleTap = remember { TripleTapDetector() }
    val logoGlowTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "home_logo_glow")
    val homeGlowAlpha by logoGlowTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(durationMillis = 1200, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "home_glow_alpha"
    )

    val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_ironcore_hero_1798691487388) else null
    val logoPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_neon_silhouette_1798691489204) else null
    val badgePreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_badge_trophy_1798691494448) else null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ---- Header Hero Card with Logo & Streak ----
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 176.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, NeonVolt.copy(alpha = 0.25f), RoundedCornerShape(22.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_ironcore_hero_1798691487388,
                    contentDescription = "Gym hero banner",
                    placeholder = heroPreview,
                    error = heroPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(IronObsidian.copy(alpha = 0.94f), IronObsidian.copy(alpha = 0.55f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Full-width brand header so "Jimku Polam" never truncates
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.foundation.Canvas(modifier = Modifier.size(48.dp)) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            NeonVolt.copy(alpha = 0.55f * homeGlowAlpha),
                                            NeonVolt.copy(alpha = 0.14f * homeGlowAlpha),
                                            Color.Transparent
                                        )
                                    )
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .border(1.8.dp, NeonVolt.copy(alpha = 0.55f + 0.45f * homeGlowAlpha), CircleShape)
                                    .clickable {
                                        if (logoTripleTap.onTap()) {
                                            onOpenSecretOwnerMenu()
                                        }
                                    }
                                    .testTag("home_gym_logo_secret_trigger")
                            ) {
                                AsyncImage(
                                    model = R.drawable.img_neon_silhouette_1798691489204,
                                    contentDescription = "Jimku Polam glowing gym logo",
                                    placeholder = logoPreview,
                                    error = logoPreview,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Jimku Polam",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            modifier = Modifier
                                .weight(1f)
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                                ) {
                                    if (appNameTripleTap.onTap()) {
                                        onTriggerMeaningEasterEgg()
                                    }
                                }
                                .testTag("home_app_name_easter_egg_trigger")
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(EmberAmber.copy(alpha = 0.18f))
                                .border(1.dp, EmberAmber.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "鉄花",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmberAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Hey, ${(profile?.displayName ?: "Athlete").substringBefore(" ")}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(EmberAmber.copy(alpha = 0.2f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = "Streak", tint = EmberAmber, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${profile?.streakDays ?: 0}d streak",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmberAmber
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(selectedWatch.accent.copy(alpha = 0.16f))
                                        .clickable { onOpenWearPreview() }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                        .testTag("home_watch_hub_btn"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Watch, contentDescription = "Open Smartwatch Hub", tint = selectedWatch.accent, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = selectedWatch.brand,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = selectedWatch.accent,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(10.dp))

                        Button(
                            onClick = { onStartQuickRoutine(FocusArea.FULL_BODY) },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("home_start_workout_btn")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("TRAIN", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    // Prominent Silent Auto-Update bar right on the Home screen
                    val hasNewUpdate = appUpdateState is AppUpdateUiState.UpdateAvailable ||
                        appUpdateState is AppUpdateUiState.GitHubUpdateAvailable ||
                        (appUpdateState is AppUpdateUiState.ReadyToInstall && !appUpdateState.isPreviewAnimation)
                    val updateTint = if (hasNewUpdate) NeonVolt else SteelCyan
                    val updateText = when (appUpdateState) {
                        is AppUpdateUiState.ReadyToInstall -> "Update Ready • Tap to Install (1-Tap)"
                        is AppUpdateUiState.GitHubUpdateAvailable -> "New GitHub Update: ${appUpdateState.tagName} • Tap to Update"
                        is AppUpdateUiState.UpdateAvailable -> "New Play Update • Build ${appUpdateState.availableVersionCode}"
                        is AppUpdateUiState.Downloading -> "Silent Auto-Update • ${appUpdateState.progressPercent}%"
                        is AppUpdateUiState.Checking -> "Checking for updates..."
                        else -> "Silent Auto-Update • v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(updateTint.copy(alpha = if (hasNewUpdate) 0.22f else 0.12f))
                            .border(1.dp, updateTint.copy(alpha = if (hasNewUpdate) 0.85f else 0.38f), RoundedCornerShape(12.dp))
                            .clickable { onOpenAppUpdates() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("home_open_app_updates_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = "Open Silent Auto-Update",
                                tint = updateTint,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = updateText,
                                style = MaterialTheme.typography.labelMedium,
                                color = updateTint,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = if (hasNewUpdate) "OPEN" else "CHECK",
                            style = MaterialTheme.typography.labelSmall,
                            color = updateTint,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // ---- Animated Symbol-to-Gym-Equipment Emblem Card ----
        item {
            JimkuPolamEmblem(
                compact = true,
                modifier = Modifier
                    .clickable { showFullEmblem = true }
                    .testTag("home_jimku_emblem_card")
            )
        }

        // ---- Daily Legendary Bodybuilder Quote ----
        item {
            IronCard(borderColor = NeonVolt.copy(alpha = 0.22f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "DAILY IRON WISDOM",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonVolt
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "\"${dailyQuote.quote}\"",
                        style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                        color = Color.White
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "— ${dailyQuote.author} (${dailyQuote.era})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---- Quick Form Samples Strip (Every Focus Area) ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("QUICK HOW-TO SAMPLES", style = MaterialTheme.typography.labelSmall, color = SteelCyan)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FocusArea.entries.forEach { area ->
                        val ex = remember(area) { sampleExerciseForFocus(area) }
                        IronCard(
                            borderColor = NeonVolt.copy(alpha = 0.22f),
                            modifier = Modifier.clickable { sampleExercise = ex }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ExerciseMiniSample(exercise = ex, size = 56.dp, showLabel = false)
                                Spacer(Modifier.height(4.dp))
                                Text(area.label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // ---- Unified Health Dashboard Header ----
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("UNIFIED HEALTH METRICS", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                IconButton(
                    onClick = { showEditHealthDialog = true },
                    modifier = Modifier.testTag("edit_health_btn")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Log health metrics", tint = NeonVolt)
                }
            }
        }

        // ---- BMI + Weight Trend Card ----
        item {
            IronCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    BmiGaugeBar(bmi = bmi)
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("WEIGHT TREND", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${"%.1f".format(weightKg)} kg", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        }
                        SparklineChart(
                            values = healthLogs.take(10).reversed().map { it.weightKg.toFloat() }.ifEmpty { listOf(weightKg.toFloat()) },
                            color = NeonVolt,
                            modifier = Modifier
                                .width(150.dp)
                                .height(42.dp)
                        )
                    }
                }
            }
        }

        // ---- 2x2 Metrics Grid: Steps, Heart Rate, Sleep, Calories Burned ----
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricPill("Steps", "${todayLog?.steps ?: 0}", NeonVolt, Icons.Rounded.DirectionsWalk, Modifier.weight(1f))
                MetricPill("Heart Rate", "${todayLog?.heartRateBpm ?: 68} bpm", CoralPulse, Icons.Rounded.Favorite, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricPill("Sleep", "${"%.1f".format(todayLog?.sleepHours ?: 7.0)} h", VioletSleep, Icons.Rounded.Bedtime, Modifier.weight(1f))
                MetricPill("Burned", "${todayLog?.caloriesBurned ?: 0} kcal", EmberAmber, Icons.Rounded.LocalFireDepartment, Modifier.weight(1f))
            }
        }

        // ---- Water Intake Quick Card ----
        item {
            val water = todayLog?.waterMl ?: 0L
            val target = 3000L
            IronCard(borderColor = SteelCyan.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(SteelCyan.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.WaterDrop, contentDescription = "Water", tint = SteelCyan)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("WATER INTAKE", style = MaterialTheme.typography.labelSmall, color = SteelCyan)
                            Text("$water / $target ml", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onQuickWater(250L) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("water_add_250_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("250", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onQuickWater(500L) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("+500", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // ---- Nutrition & AI Meal Macro Scanner Card ----
        item {
            IronCard(borderColor = NeonVolt.copy(alpha = 0.25f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("TODAY'S MACROS", style = MaterialTheme.typography.labelSmall, color = NeonVolt)
                            Text("$calIn kcal consumed", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                        Button(
                            onClick = onOpenScanner,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("home_scan_meal_btn")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("SCAN MEAL", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    MacroRings(proteinG = proteinIn, carbsG = carbsIn, fatG = fatIn)
                }
            }
        }

        // ---- Consistency Badges ----
        item {
            Text("CONSISTENCY BADGES", style = MaterialTheme.typography.headlineLarge, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExerciseCatalog.badges.forEach { badge ->
                    val unlocked = when (badge.type) {
                        "streak" -> (profile?.streakDays ?: 0L) >= badge.threshold
                        "workouts" -> maxOf(profile?.totalWorkouts ?: 0L, workoutLogs.size.toLong()) >= badge.threshold
                        "prs" -> prs.size >= badge.threshold
                        "meals" -> meals.size >= badge.threshold
                        else -> false
                    }
                    IronCard(
                        borderColor = if (unlocked) NeonVolt.copy(alpha = 0.65f) else IronOutline,
                        containerColor = if (unlocked) NeonVolt.copy(alpha = 0.08f) else IronSurfaceHigh.copy(alpha = 0.45f),
                        modifier = Modifier.width(126.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AsyncImage(
                                model = R.drawable.img_badge_trophy_1798691494448,
                                contentDescription = badge.title,
                                placeholder = badgePreview,
                                error = badgePreview,
                                alpha = if (unlocked) 1f else 0.25f,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = badge.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (unlocked) NeonVolt else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                text = badge.requirement,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditHealthDialog) {
        EditHealthMetricsDialog(
            initial = todayLog,
            onDismiss = { showEditHealthDialog = false },
            onSave = { w, s, wa, hr, sl, burn ->
                onSaveHealth(w, s, wa, hr, sl, burn)
                showEditHealthDialog = false
            }
        )
    }

    sampleExercise?.let { ex ->
        ExerciseSampleDialog(
            exercise = ex,
            onDismiss = { sampleExercise = null }
        )
    }

    if (showFullEmblem) {
        Dialog(
            onDismissRequest = { showFullEmblem = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                JimkuPolamEmblem(compact = false)
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { showFullEmblem = false },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("CLOSE", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun EditHealthMetricsDialog(
    initial: HealthDailyLog?,
    onDismiss: () -> Unit,
    onSave: (Double, Long, Long, Long, Double, Long) -> Unit
) {
    var weight by remember { mutableStateOf((initial?.weightKg ?: 75.0).toString()) }
    var steps by remember { mutableStateOf((initial?.steps ?: 8000L).toString()) }
    var water by remember { mutableStateOf((initial?.waterMl ?: 2000L).toString()) }
    var hr by remember { mutableStateOf((initial?.heartRateBpm ?: 68L).toString()) }
    var sleep by remember { mutableStateOf((initial?.sleepHours ?: 7.5).toString()) }
    var burn by remember { mutableStateOf((initial?.caloriesBurned ?: 2200L).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Today's Health") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(weight, { weight = it }, label = { Text("Weight (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(steps, { steps = it }, label = { Text("Steps") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(water, { water = it }, label = { Text("Water (ml)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(hr, { hr = it }, label = { Text("Resting HR (bpm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(sleep, { sleep = it }, label = { Text("Sleep (hours)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(burn, { burn = it }, label = { Text("Calories Burned") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        weight.toDoubleOrNull() ?: 75.0,
                        steps.toLongOrNull() ?: 0L,
                        water.toLongOrNull() ?: 0L,
                        hr.toLongOrNull() ?: 68L,
                        sleep.toDoubleOrNull() ?: 7.0,
                        burn.toLongOrNull() ?: 0L
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
