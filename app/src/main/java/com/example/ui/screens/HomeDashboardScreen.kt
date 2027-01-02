package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Widgets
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppUpdateUiState
import com.example.data.Exercise
import com.example.data.ExerciseCatalog
import com.example.data.FocusArea
import com.example.data.GymIconPackCatalog
import com.example.data.HealthDailyLog
import com.example.data.IronCoreRepository
import com.example.data.LocalIconPack
import com.example.data.MealLog
import com.example.data.NothingWidgetBridge
import com.example.data.PersonalRecord
import com.example.data.PhoneSensorTracker
import com.example.data.SensorAvailability
import com.example.data.UserProfile
import com.example.data.WorkoutLog
import com.example.ui.components.BmiGaugeBar
import com.example.ui.components.CameraHeartRateDialog
import com.example.ui.components.ExerciseMiniSample
import com.example.ui.components.ExerciseSampleDialog
import com.example.ui.components.GlassPillTag
import com.example.ui.components.IronCard
import com.example.ui.components.LiquidGlassSquareWidget
import com.example.ui.components.LiquidGlassSquircleIcon
import com.example.ui.components.MacroRings
import com.example.ui.components.SparklineChart
import com.example.ui.components.WeeklyVolumeProgressCard
import com.example.ui.components.sampleExerciseForFocus
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.GlassAmber
import com.example.ui.theme.GlassBlue
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassPearl
import com.example.ui.theme.GlassRose
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.LocalGymTheme
import com.example.ui.theme.OnGlassPearl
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
    onAutoSyncHealth: (Double, Long, Long, Long, Double, Long) -> Unit = onSaveHealth,
    onUpdateHeight: (Double) -> Unit = {},
    onOpenScanner: () -> Unit,
    onStartQuickRoutine: (FocusArea) -> Unit,
    onOpenWearPreview: () -> Unit,
    onOpenSecretOwnerMenu: () -> Unit = {},
    onTriggerMeaningEasterEgg: () -> Unit = {},
    onOpenGymThemes: () -> Unit = {},
    onOpenIconPacks: () -> Unit = {},
    onOpenPhoneWidgets: () -> Unit = {},
    onOpenNfcShare: () -> Unit = {},
    appUpdateState: AppUpdateUiState = AppUpdateUiState.Idle,
    onOpenAppUpdates: () -> Unit = {},
    onOpenHeartRate: () -> Unit = {},
    watchMetricsSynced: Boolean = false
) {
    val context = LocalContext.current
    val gymTheme = LocalGymTheme.current
    val activeIconPack = LocalIconPack.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isPreview = LocalInspectionMode.current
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
    var showCameraHrDialog by remember { mutableStateOf(false) }
    var lastMeasuredCameraHr by remember { mutableLongStateOf(0L) }
    var sampleExercise by remember { mutableStateOf<Exercise?>(null) }

    // Real phone motion & heart rate sensor tracking (strictly hardware-backed; never typed manually)
    val sensorTracker = remember(context) { PhoneSensorTracker(context.applicationContext) }
    val sensorState by sensorTracker.state.collectAsStateWithLifecycle()
    var permissionDeniedOnce by remember { mutableStateOf(false) }
    var lastSyncedSteps by remember { mutableLongStateOf(-1L) }

    val sensorPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val anyGranted = grants.values.any { it }
        permissionDeniedOnce = !anyGranted
        sensorTracker.start()
    }

    DisposableEffect(lifecycleOwner, sensorTracker, isPreview) {
        if (!isPreview) {
            sensorTracker.start()
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> sensorTracker.start()
                    Lifecycle.Event.ON_PAUSE -> sensorTracker.stop()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                sensorTracker.stop()
            }
        } else {
            onDispose { }
        }
    }

    // Persist live motion-captured steps & real hardware HR automatically without manual entry
    val liveSteps = sensorState.stepsToday
    val liveHr = sensorState.heartRateBpm
    LaunchedEffect(liveSteps, liveHr) {
        if (!isPreview) {
            NothingWidgetBridge.updateSensors(context, liveSteps, liveHr)
        }
        if (sensorState.lastUpdatedEpochMs > 0L && (liveSteps != lastSyncedSteps)) {
            if (lastSyncedSteps == -1L || liveSteps - lastSyncedSteps >= 10L || (liveHr > 0L && liveHr != todayLog?.heartRateBpm)) {
                lastSyncedSteps = liveSteps
                onAutoSyncHealth(
                    weightKg,
                    liveSteps,
                    todayLog?.waterMl ?: 0L,
                    if (liveHr > 0L) liveHr else (todayLog?.heartRateBpm ?: 0L),
                    todayLog?.sleepHours ?: 0.0,
                    todayLog?.caloriesBurned ?: 0L
                )
            }
        }
    }

    val heroPreview = if (isPreview) painterResource(R.drawable.img_ironcore_hero_1798691487388) else null
    val badgePreview = if (isPreview) painterResource(R.drawable.img_badge_trophy_1798691494448) else null
    val needsPermission = sensorState.stepStatus == SensorAvailability.PERMISSION_REQUIRED ||
        sensorState.hrStatus == SensorAvailability.PERMISSION_REQUIRED

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ---- Frosted Glass Hero Card ----
        item {
            IronCard(containerColor = gymTheme.cardTint, borderColor = gymTheme.primary.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Left rounded portrait thumbnail with clean glass bezel
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(124.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, gymTheme.primary.copy(alpha = 0.40f), RoundedCornerShape(18.dp))
                    ) {
                        AsyncImage(
                            model = R.drawable.img_ironcore_hero_1798691487388,
                            contentDescription = "Training overview banner",
                            placeholder = heroPreview,
                            error = heroPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        1.0f to IronObsidian.copy(alpha = 0.45f)
                                    )
                                )
                        )
                    }

                    // Right editorial metadata + semantic pill tags
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = (profile?.displayName ?: "Athlete").substringBefore(" "),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = "${maxOf(profile?.totalWorkouts ?: 0L, workoutLogs.size.toLong())} sessions logged",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassPillTag("Strength", gymTheme.primary, gymTheme.onPrimary)
                            GlassPillTag("${profile?.streakDays ?: 0}d Streak", gymTheme.secondary, gymTheme.onSecondary)
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassPillTag("${prs.size} PRs", GlassPearl, OnGlassPearl)
                            Button(
                                onClick = { onStartQuickRoutine(FocusArea.FULL_BODY) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = gymTheme.primary,
                                    contentColor = gymTheme.onPrimary
                                ),
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_start_workout_btn")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Train", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // ---- 2x2 Frosted Square Widgets + 4-Icon Style-Aware Dock ----
        item {
            val packSpec = remember(activeIconPack) { GymIconPackCatalog.findById(activeIconPack) }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassSquareWidget(
                        modifier = Modifier
                            .weight(1f)
                            .height(114.dp)
                            .clickable { onStartQuickRoutine(FocusArea.FULL_BODY) }
                            .testTag("glass_widget_workout"),
                        badgeIcon = Icons.Rounded.PlayArrow,
                        badgeTint = Color.White,
                        accentWash = gymTheme.primary
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "QUICK WORKOUT",
                                style = MaterialTheme.typography.labelSmall,
                                color = gymTheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Column {
                                Text(
                                    text = "Full Body",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${maxOf(profile?.totalWorkouts ?: 0L, workoutLogs.size.toLong())} total sessions",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    LiquidGlassSquareWidget(
                        modifier = Modifier
                            .weight(1f)
                            .height(114.dp)
                            .clickable(onClick = onOpenPhoneWidgets)
                            .testTag("glass_widget_phone_hub"),
                        badgeIcon = Icons.Rounded.Widgets,
                        badgeTint = Color.White,
                        accentWash = Color(0xFFD71920)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "NOTHING WIDGET",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFF6B70),
                                fontWeight = FontWeight.Bold
                            )
                            Column {
                                Text(
                                    text = "Add to Phone",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${packSpec.name} • 4×2 & 2×2",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // ColorOS 17 Touch to Share Quick Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF00F0FF).copy(alpha = 0.22f),
                                    gymTheme.surfaceContainer.copy(alpha = 0.88f)
                                )
                            )
                        )
                        .border(1.2.dp, Color(0xFF00F0FF).copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenNfcShare)
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                        .testTag("home_touch_to_share_banner")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                Color(0xFF00F0FF),
                                                Color(0xFF8B5CF6)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Nfc,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Touch to Share (NFC)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Tap phones top-to-top to beam workouts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF00F0FF).copy(alpha = 0.20f))
                                .border(0.8.dp, Color(0xFF00F0FF), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "ColorOS 17",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF00F0FF),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HomeDockIconButton(
                        label = "Train",
                        icon = Icons.Rounded.FitnessCenter,
                        accent = gymTheme.primary,
                        highlighted = true,
                        modifier = Modifier.weight(1f).testTag("home_dock_train_btn"),
                        onClick = { onStartQuickRoutine(FocusArea.FULL_BODY) }
                    )
                    HomeDockIconButton(
                        label = "Macros",
                        icon = Icons.Rounded.CameraAlt,
                        accent = GlassEmerald,
                        modifier = Modifier.weight(1f).testTag("home_dock_macros_btn"),
                        onClick = onOpenScanner
                    )
                    HomeDockIconButton(
                        label = "Widgets",
                        icon = Icons.Rounded.Widgets,
                        accent = Color(0xFFD71920),
                        badgeCount = 1,
                        modifier = Modifier.weight(1f).testTag("home_open_widgets_btn"),
                        onClick = onOpenPhoneWidgets
                    )
                    HomeDockIconButton(
                        label = "Icons",
                        icon = Icons.Rounded.Style,
                        accent = gymTheme.secondary,
                        modifier = Modifier.weight(1f).testTag("home_open_icon_packs_btn"),
                        onClick = onOpenIconPacks
                    )
                }
            }
        }

        // ---- Weekly Workout Volume & Progress Graphical Chart + Gym Theme Quick Pill ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Weekly Progress",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    OutlinedButton(
                        onClick = onOpenGymThemes,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, gymTheme.primary.copy(alpha = 0.50f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("home_gym_theme_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Change Gym Theme",
                            tint = gymTheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = gymTheme.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                WeeklyVolumeProgressCard(
                    workoutLogs = workoutLogs,
                    prs = prs,
                    onStartWorkout = { onStartQuickRoutine(FocusArea.FULL_BODY) }
                )
            }
        }

        // ---- Live Phone Sensors Section (Steps & Heart Rate captured strictly from phone hardware) ----
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Live Activity Sensors", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                GlassPillTag(
                    text = if (needsPermission) "Permission needed" else "Auto-tracking",
                    containerColor = if (needsPermission) GlassBlue else GlassEmerald,
                    contentColor = Color.White
                )
            }
        }

        if (needsPermission) {
            item {
                IronCard(
                    borderColor = GlassBlue.copy(alpha = 0.45f),
                    containerColor = GlassBlue.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassBlue.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Sensors, contentDescription = "Phone sensors", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Enable Phone Motion Sensors", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(
                                text = if (permissionDeniedOnce) {
                                    "Permission denied. Enable Physical Activity & Body Sensors in Settings to capture steps and HR."
                                } else {
                                    "Steps and heart rate are read automatically from your phone sensors — manual entry is disabled."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.80f)
                            )
                        }
                        Button(
                            onClick = {
                                sensorPermissionLauncher.launch(PhoneSensorTracker.requiredPermissions())
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GlassBlue, contentColor = Color.White),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("grant_sensor_permission_btn")
                        ) {
                            Text("Allow", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Live Steps Sensor Card
                IronCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("live_steps_sensor_card"),
                    containerColor = Color(0x3825303A)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LiquidGlassSquircleIcon(
                                icon = Icons.Rounded.DirectionsWalk,
                                contentDescription = "Live steps",
                                size = 34.dp,
                                iconSize = 18.dp,
                                cornerRadius = 11.dp,
                                tint = GlassBlue,
                                accentWash = GlassBlue
                            )
                            GlassPillTag(
                                text = when (sensorState.stepStatus) {
                                    SensorAvailability.ACTIVE -> "Live"
                                    SensorAvailability.PERMISSION_REQUIRED -> "Allow"
                                    SensorAvailability.NO_HARDWARE_SENSOR -> "N/A"
                                },
                                containerColor = when (sensorState.stepStatus) {
                                    SensorAvailability.ACTIVE -> GlassEmerald
                                    SensorAvailability.PERMISSION_REQUIRED -> GlassBlue
                                    SensorAvailability.NO_HARDWARE_SENSOR -> GlassPearl
                                },
                                contentColor = if (sensorState.stepStatus == SensorAvailability.NO_HARDWARE_SENSOR) OnGlassPearl else Color.White
                            )
                        }
                        Text(
                            text = if (sensorState.stepStatus == SensorAvailability.ACTIVE) "$liveSteps" else "—",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "Steps • ${sensorState.stepSourceLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                // Heart Rate Card: hardware TYPE_HEART_RATE when present, plus tap-to-capture optical rear-camera pulse
                val displayHr = when {
                    liveHr > 0L -> liveHr
                    lastMeasuredCameraHr > 0L -> lastMeasuredCameraHr
                    else -> todayLog?.heartRateBpm ?: 0L
                }
                IronCard(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { showCameraHrDialog = true }
                        .testTag("live_hr_sensor_card"),
                    containerColor = Color(0x3825303A)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LiquidGlassSquircleIcon(
                                icon = Icons.Rounded.Favorite,
                                contentDescription = "Measure heart rate",
                                size = 34.dp,
                                iconSize = 18.dp,
                                cornerRadius = 11.dp,
                                tint = GlassRose,
                                accentWash = GlassRose
                            )
                            GlassPillTag(
                                text = when {
                                    sensorState.hrStatus == SensorAvailability.ACTIVE && liveHr > 0L -> "Live"
                                    sensorState.hrStatus == SensorAvailability.ACTIVE -> "Scan"
                                    displayHr > 0L -> "Saved"
                                    else -> "Measure"
                                },
                                containerColor = when {
                                    sensorState.hrStatus == SensorAvailability.ACTIVE && liveHr > 0L -> GlassEmerald
                                    sensorState.hrStatus == SensorAvailability.ACTIVE -> GlassAmber
                                    displayHr > 0L -> GlassEmerald
                                    else -> GlassBlue
                                },
                                contentColor = Color.White
                            )
                        }
                        Text(
                            text = if (displayHr > 0L) "$displayHr bpm" else "—",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = "Tap to capture heart rate",
                                tint = GlassBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = when {
                                    liveHr > 0L -> sensorState.hrSourceLabel
                                    displayHr > 0L -> "Optical • Tap to re-scan"
                                    else -> "Tap to capture pulse"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // ---- Body Metrics Header (Only Height & Water Intake are manually editable) ----
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Body Metrics", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                IconButton(
                    onClick = { showEditHealthDialog = true },
                    modifier = Modifier.testTag("edit_health_btn")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Update height and water intake", tint = Color.White)
                }
            }
        }

        // ---- BMI & Height Glass Card ----
        item {
            val weightSeries = healthLogs.take(10).reversed().map { it.weightKg.toFloat() }
            val hasWeightTrend = weightSeries.distinct().size >= 2
            IronCard(containerColor = Color(0x3625303A)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    BmiGaugeBar(bmi = bmi)
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Body Weight", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${"%.1f".format(weightKg)} kg", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        }
                        if (hasWeightTrend) {
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Weight Trend", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                SparklineChart(
                                    values = weightSeries,
                                    color = gymTheme.primary,
                                    modifier = Modifier
                                        .width(136.dp)
                                        .height(36.dp)
                                )
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Height", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${"%.0f".format(heightCm)} cm", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // ---- Water Intake Glass Card ----
        item {
            val water = todayLog?.waterMl ?: 0L
            val target = 3000L
            IronCard(containerColor = Color(0x3625303A)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LiquidGlassSquircleIcon(
                            icon = Icons.Rounded.WaterDrop,
                            contentDescription = "Hydration",
                            size = 44.dp,
                            iconSize = 22.dp,
                            cornerRadius = 14.dp,
                            tint = Color.White,
                            accentWash = GlassBlue
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Hydration", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$water / $target ml", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onQuickWater(250L) },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, FrostedBorder),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("water_add_250_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("250", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                        OutlinedButton(
                            onClick = { onQuickWater(500L) },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, FrostedBorder),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("+500", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }
            }
        }

        // ---- Nutrition & Macros Glass Card ----
        item {
            IronCard(containerColor = Color(0x3625303A)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Today's Nutrition", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("$calIn kcal", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        }
                        Button(
                            onClick = onOpenScanner,
                            colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("home_scan_meal_btn")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Log Meal", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    MacroRings(proteinG = proteinIn, carbsG = carbsIn, fatG = fatIn)
                }
            }
        }

        // ---- Quick Form Reference Strip ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Quick Form Reference", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FocusArea.entries.forEach { area ->
                        val ex = remember(area) { sampleExerciseForFocus(area) }
                        IronCard(
                            containerColor = Color(0x3225303A),
                            modifier = Modifier.clickable { sampleExercise = ex }
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ExerciseMiniSample(exercise = ex, size = 56.dp, showLabel = false)
                                Spacer(Modifier.height(6.dp))
                                Text(area.label, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // ---- Daily Note (restrained, editorial) ----
        item {
            IronCard(containerColor = Color(0x2F25303A)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassPillTag("Daily Note", GlassPearl, OnGlassPearl)
                    Text(
                        text = "\"${dailyQuote.quote}\"",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                    Text(
                        text = "${dailyQuote.author} • ${dailyQuote.era}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---- Milestones ----
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Milestones", style = MaterialTheme.typography.titleLarge, color = Color.White)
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
                            borderColor = if (unlocked) GlassEmerald.copy(alpha = 0.55f) else FrostedBorder,
                            containerColor = if (unlocked) GlassEmerald.copy(alpha = 0.14f) else Color(0x2825303A),
                            modifier = Modifier.width(128.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AsyncImage(
                                    model = R.drawable.img_badge_trophy_1798691494448,
                                    contentDescription = badge.title,
                                    placeholder = badgePreview,
                                    error = badgePreview,
                                    alpha = if (unlocked) 1f else 0.25f,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                )
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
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
    }

    if (showEditHealthDialog) {
        EditHealthMetricsDialog(
            initial = todayLog,
            initialHeightCm = heightCm,
            sensorSteps = sensorState.stepsToday,
            sensorHr = sensorState.heartRateBpm,
            onDismiss = { showEditHealthDialog = false },
            onSave = { newHeightCm, w, s, wa, hr, sl, burn ->
                onUpdateHeight(newHeightCm)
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

    if (showCameraHrDialog) {
        CameraHeartRateDialog(
            onSaveBpm = { measuredBpm ->
                lastMeasuredCameraHr = measuredBpm
                onAutoSyncHealth(
                    weightKg,
                    maxOf(liveSteps, todayLog?.steps ?: 0L),
                    todayLog?.waterMl ?: 0L,
                    measuredBpm,
                    todayLog?.sleepHours ?: 0.0,
                    todayLog?.caloriesBurned ?: 0L
                )
                showCameraHrDialog = false
            },
            onDismiss = { showCameraHrDialog = false }
        )
    }
}

@Composable
private fun EditHealthMetricsDialog(
    initial: HealthDailyLog?,
    initialHeightCm: Double,
    sensorSteps: Long,
    sensorHr: Long,
    onDismiss: () -> Unit,
    onSave: (Double, Double, Long, Long, Long, Double, Long) -> Unit
) {
    var height by remember { mutableStateOf("%.0f".format(initialHeightCm)) }
    var water by remember { mutableStateOf((initial?.waterMl ?: 2000L).toString()) }

    val keptWeight = initial?.weightKg ?: 75.0
    val keptSteps = maxOf(sensorSteps, initial?.steps ?: 0L)
    val keptHr = if (sensorHr > 0L) sensorHr else (initial?.heartRateBpm ?: 0L)
    val keptSleep = initial?.sleepHours ?: 0.0
    val keptCalories = initial?.caloriesBurned ?: 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Height & Water") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it },
                    label = { Text("Height (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("manual_height_input")
                )
                OutlinedTextField(
                    value = water,
                    onValueChange = { water = it },
                    label = { Text("Water intake (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.testTag("manual_water_input")
                )
                Text(
                    text = "Only height and water intake are entered manually. Steps and heart rate are captured automatically from your phone sensors.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        (height.toDoubleOrNull() ?: initialHeightCm).coerceIn(80.0, 260.0),
                        keptWeight,
                        keptSteps,
                        (water.toLongOrNull() ?: 0L).coerceIn(0L, 20000L),
                        keptHr,
                        keptSleep,
                        keptCalories
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = GlassBlue, contentColor = Color.White),
                modifier = Modifier.testTag("save_height_water_btn")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun HomeDockIconButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    highlighted: Boolean = false,
    badgeCount: Int = 0,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        LiquidGlassSquircleIcon(
            icon = icon,
            contentDescription = label,
            size = 52.dp,
            iconSize = 24.dp,
            accentWash = accent,
            badgeCount = badgeCount,
            activeHighlight = highlighted
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
