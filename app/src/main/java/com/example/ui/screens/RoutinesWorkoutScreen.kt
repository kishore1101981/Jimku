package com.example.ui.screens

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DifficultyLevel
import com.example.data.Exercise
import com.example.data.ExerciseCatalog
import com.example.data.FocusArea
import com.example.data.PersonalRecord
import com.example.data.WorkoutLog
import com.example.data.WorkoutRoutine
import com.example.ui.components.CelebrationData
import com.example.ui.components.CelebrationMessages
import com.example.ui.components.ExerciseMiniSample
import com.example.ui.components.ExerciseSampleDialog
import com.example.ui.components.GlassPillTag
import com.example.ui.components.IronCard
import com.example.ui.components.SparklineChart
import com.example.ui.components.StickFigureGuide
import com.example.ui.components.StickManCelebrationDialog
import com.example.ui.components.sampleExerciseForFocus
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.GlassAmber
import com.example.ui.theme.GlassBlue
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassPearl
import com.example.ui.theme.GlassRose
import com.example.ui.theme.LocalGymTheme
import com.example.ui.theme.OnGlassPearl
import com.example.ui.theme.SteelCyan
import com.example.ui.viewmodel.ActiveWorkoutState

@Composable
fun RoutinesWorkoutScreen(
    customRoutines: List<WorkoutRoutine>,
    workoutLogs: List<WorkoutLog>,
    prs: List<PersonalRecord>,
    activeWorkout: ActiveWorkoutState?,
    onStartWorkout: (String, FocusArea, List<String>, Int) -> Unit,
    onToggleWorkoutTimer: () -> Unit = {},
    onToggleSetDone: (Int) -> Unit,
    onUpdateSet: (Int, Double, Int) -> Unit,
    onAdjustRest: (Int) -> Unit,
    onCancelWorkout: () -> Unit,
    onFinishWorkout: (String, Boolean) -> Unit,
    onCreateRoutine: (String, FocusArea, DifficultyLevel, List<String>, Int) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onAddPr: (String, String, FocusArea, Double, String, Int, String) -> Unit,
    onDeletePr: (String) -> Unit,
    onExerciseCompleted: (String, String, FocusArea, Int, String) -> Unit = { _, _, _, _, _ -> }
) {
    val gymTheme = LocalGymTheme.current
    var celebrationData by remember { mutableStateOf<CelebrationData?>(null) }

    if (activeWorkout != null) {
        ActiveWorkoutView(
            state = activeWorkout,
            onToggleTimer = onToggleWorkoutTimer,
            onToggleSetDone = { idx ->
                val set = activeWorkout.sets.getOrNull(idx)
                val wasDone = set?.done == true
                onToggleSetDone(idx)
                if (set != null && !wasDone) {
                    val exSets = activeWorkout.sets.filter { it.exerciseId == set.exerciseId }
                    val remainingOther = exSets.count { !it.done && it.setNumber != set.setNumber }
                    if (remainingOther == 0) {
                        val completedExCount = activeWorkout.sets
                            .groupBy { it.exerciseId }
                            .count { (id, list) ->
                                id == set.exerciseId || list.all { it.done }
                            }
                        val totalExCount = activeWorkout.sets.map { it.exerciseId }.distinct().size
                        onExerciseCompleted(
                            set.exerciseId,
                            set.exerciseName,
                            activeWorkout.focusArea,
                            exSets.size,
                            set.targetReps
                        )
                        celebrationData = CelebrationData(
                            badgeLabel = "Exercise Complete",
                            title = set.exerciseName,
                            greeting = CelebrationMessages.forExercise(completedExCount),
                            nextLevelCta = if (completedExCount < totalExCount) "Next Exercise" else "Ready to Finish",
                            statsText = "${exSets.size} sets logged • $completedExCount/$totalExCount exercises"
                        )
                    }
                }
            },
            onUpdateSet = onUpdateSet,
            onAdjustRest = onAdjustRest,
            onCancel = onCancelWorkout,
            onFinish = { notes, postToFeed ->
                val doneSets = activeWorkout.sets.count { it.done }
                val mins = activeWorkout.elapsedSeconds / 60
                val secs = activeWorkout.elapsedSeconds % 60
                val routineName = activeWorkout.routineName
                val totalVol = activeWorkout.sets.filter { it.done }.sumOf { it.weightKg * it.reps }.toInt()
                onFinishWorkout(notes, postToFeed)
                celebrationData = CelebrationData(
                    badgeLabel = "Session Complete",
                    title = routineName,
                    greeting = CelebrationMessages.forWorkout(doneSets),
                    nextLevelCta = "Done",
                    statsText = "$doneSets sets • %02d:%02d • ${totalVol} kg".format(mins, secs)
                )
            }
        )
        celebrationData?.let { data ->
            StickManCelebrationDialog(
                data = data,
                onNextLevel = { celebrationData = null },
                onDismiss = { celebrationData = null }
            )
        }
        return
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showCreateRoutine by remember { mutableStateOf(false) }
    var showAddPr by remember { mutableStateOf(false) }
    var sampleExercise by remember { mutableStateOf<Exercise?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Training & Records",
                style = MaterialTheme.typography.headlineLarge,
                color = gymTheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = gymTheme.primary
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Routines") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("PR Log (${prs.size})") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("History") })
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text("Structured Plans", style = MaterialTheme.typography.titleMedium, color = gymTheme.onSurface.copy(alpha = 0.85f))
                        }
                        items(ExerciseCatalog.starterRoutines, key = { it.id }) { rt ->
                            val levelColor = when (rt.level) {
                                DifficultyLevel.BEGINNER -> GlassEmerald
                                DifficultyLevel.INTERMEDIATE -> GlassAmber
                                DifficultyLevel.ADVANCED -> GlassRose
                            }
                            IronCard(containerColor = gymTheme.cardTint, borderColor = gymTheme.cardBorderTint) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(rt.name, style = MaterialTheme.typography.titleLarge, color = gymTheme.onSurface)
                                            Row(
                                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                GlassPillTag(rt.focusArea.label, gymTheme.primary, gymTheme.onPrimary)
                                                GlassPillTag(rt.level.label, levelColor, Color.White)
                                                GlassPillTag("${rt.estimatedMinutes} min", GlassPearl, OnGlassPearl)
                                            }
                                            Text(rt.subtitle, style = MaterialTheme.typography.bodyMedium, color = gymTheme.onSurfaceVariant)
                                            Text(
                                                "${rt.exerciseIds.size} exercises • ${rt.restSeconds}s rest",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = gymTheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Button(
                                            onClick = { onStartWorkout(rt.name, rt.focusArea, rt.exerciseIds, rt.restSeconds) },
                                            colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("start_routine_${rt.id}")
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Start ${rt.name}")
                                            Text("Start")
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rt.exerciseIds.mapNotNull { ExerciseCatalog.byId(it) }.forEach { ex ->
                                            ExerciseMiniSample(
                                                exercise = ex,
                                                size = 56.dp,
                                                showLabel = true,
                                                onClick = { sampleExercise = ex }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (customRoutines.isNotEmpty()) {
                            item {
                                Spacer(Modifier.height(4.dp))
                                Text("Custom Routines", style = MaterialTheme.typography.titleMedium, color = gymTheme.onSurface.copy(alpha = 0.85f))
                            }
                            items(customRoutines, key = { it.id }) { rt ->
                                val customLevel = DifficultyLevel.fromWire(rt.level)
                                val customLevelColor = when (customLevel) {
                                    DifficultyLevel.BEGINNER -> GlassEmerald
                                    DifficultyLevel.INTERMEDIATE -> GlassAmber
                                    DifficultyLevel.ADVANCED -> GlassRose
                                }
                                IronCard(containerColor = gymTheme.cardTint, borderColor = gymTheme.cardBorderTint) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                                Text(rt.name, style = MaterialTheme.typography.titleLarge, color = gymTheme.onSurface)
                                                Row(
                                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    GlassPillTag(FocusArea.fromWire(rt.focusArea).label, gymTheme.primary, gymTheme.onPrimary)
                                                    GlassPillTag(customLevel.label, customLevelColor, Color.White)
                                                }
                                                Text(
                                                    "${rt.exerciseIds.size} exercises • ${rt.restSeconds}s rest",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = gymTheme.onSurfaceVariant
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(onClick = { onDeleteRoutine(rt.id) }) {
                                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete routine", tint = CoralPulse)
                                                }
                                                Button(
                                                    onClick = {
                                                        onStartWorkout(rt.name, FocusArea.fromWire(rt.focusArea), rt.exerciseIds, rt.restSeconds.toInt())
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
                                                    shape = RoundedCornerShape(50),
                                                    modifier = Modifier.height(48.dp)
                                                ) {
                                                    Text("Start")
                                                }
                                            }
                                        }
                                        if (rt.exerciseIds.isNotEmpty()) {
                                            Spacer(Modifier.height(10.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                rt.exerciseIds.mapNotNull { ExerciseCatalog.byId(it) }.forEach { ex ->
                                                    ExerciseMiniSample(
                                                        exercise = ex,
                                                        size = 54.dp,
                                                        showLabel = true,
                                                        onClick = { sampleExercise = ex }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (prs.size >= 2) {
                            item {
                                IronCard(containerColor = gymTheme.cardTint, borderColor = gymTheme.cardBorderTint) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("PR Progression", style = MaterialTheme.typography.labelSmall, color = gymTheme.onSurfaceVariant)
                                        Spacer(Modifier.height(8.dp))
                                        SparklineChart(
                                            values = prs.take(12).reversed().map { it.value.toFloat() },
                                            color = GlassAmber,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(64.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (prs.isEmpty()) {
                            item {
                                IronCard {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = EmberAmber, modifier = Modifier.size(40.dp))
                                        Spacer(Modifier.height(8.dp))
                                        Text("No Personal Records yet", style = MaterialTheme.typography.titleLarge, color = gymTheme.onSurface)
                                        Text(
                                            "Tap + to log your heaviest lift or fastest sprint.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = gymTheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        items(prs, key = { it.id }) { pr ->
                            val prEx = remember(pr.exerciseId, pr.focusArea) {
                                ExerciseCatalog.byId(pr.exerciseId)
                                    ?: sampleExerciseForFocus(FocusArea.fromWire(pr.focusArea))
                            }
                            IronCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ExerciseMiniSample(
                                        exercise = prEx,
                                        size = 54.dp,
                                        onClick = { sampleExercise = prEx }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(FocusArea.fromWire(pr.focusArea).label.uppercase(), style = MaterialTheme.typography.labelSmall, color = EmberAmber)
                                        Text(pr.exerciseName, style = MaterialTheme.typography.titleLarge, color = gymTheme.onSurface, maxLines = 1)
                                        if (pr.notes.isNotBlank()) {
                                            Text(pr.notes, style = MaterialTheme.typography.bodyMedium, color = gymTheme.onSurfaceVariant, maxLines = 2)
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("${pr.value} ${pr.unit}", style = MaterialTheme.typography.headlineMedium, color = gymTheme.primary)
                                            Text("× ${pr.reps} reps", style = MaterialTheme.typography.labelSmall, color = gymTheme.onSurfaceVariant)
                                        }
                                        IconButton(onClick = { onDeletePr(pr.id) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete PR", tint = CoralPulse)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (workoutLogs.isEmpty()) {
                            item {
                                IronCard {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = gymTheme.primary, modifier = Modifier.size(40.dp))
                                        Spacer(Modifier.height(8.dp))
                                        Text("No completed sessions yet", style = MaterialTheme.typography.titleLarge, color = gymTheme.onSurface)
                                        Text(
                                            "Start any routine to track sets, timer, and volume.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = gymTheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        items(workoutLogs, key = { it.id }) { log ->
                            val logEx = remember(log.focusArea) {
                                sampleExerciseForFocus(FocusArea.fromWire(log.focusArea))
                            }
                            IronCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    ExerciseMiniSample(
                                        exercise = logEx,
                                        size = 54.dp,
                                        onClick = { sampleExercise = logEx }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(log.routineName, style = MaterialTheme.typography.titleLarge, color = gymTheme.onSurface, modifier = Modifier.weight(1f))
                                            Text(
                                                "${log.durationSeconds / 60}m ${log.durationSeconds % 60}s",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = gymTheme.primary
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            "${log.setsCompleted} sets  •  ${log.totalVolumeKg.toInt()} kg  •  ${log.caloriesBurned} kcal",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = gymTheme.secondary
                                        )
                                        if (log.notes.isNotBlank()) {
                                            Text(log.notes, style = MaterialTheme.typography.bodyMedium, color = gymTheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedTab == 0 || selectedTab == 1) {
            FloatingActionButton(
                onClick = { if (selectedTab == 0) showCreateRoutine = true else showAddPr = true },
                containerColor = gymTheme.primary,
                contentColor = gymTheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
                    .testTag(if (selectedTab == 0) "create_routine_fab" else "add_pr_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = if (selectedTab == 0) "Create routine" else "Add PR")
            }
        }
    }

    if (showCreateRoutine) {
        CreateRoutineDialog(
            onDismiss = { showCreateRoutine = false },
            onSave = { name, area, level, ids, rest ->
                onCreateRoutine(name, area, level, ids, rest)
                showCreateRoutine = false
            }
        )
    }

    if (showAddPr) {
        QuickAddPrDialog(
            onDismiss = { showAddPr = false },
            onSave = { exId, exName, area, valNum, unit, reps, note ->
                onAddPr(exId, exName, area, valNum, unit, reps, note)
                showAddPr = false
                celebrationData = CelebrationData(
                    badgeLabel = "Record Logged",
                    title = exName,
                    greeting = CelebrationMessages.forExercise(reps),
                    nextLevelCta = "Done",
                    statsText = "$valNum $unit × $reps reps"
                )
            }
        )
    }

    celebrationData?.let { data ->
        StickManCelebrationDialog(
            data = data,
            onNextLevel = { celebrationData = null },
            onDismiss = { celebrationData = null }
        )
    }

    sampleExercise?.let { ex ->
        ExerciseSampleDialog(
            exercise = ex,
            onDismiss = { sampleExercise = null }
        )
    }
}

@Composable
private fun ActiveWorkoutView(
    state: ActiveWorkoutState,
    onToggleTimer: () -> Unit,
    onToggleSetDone: (Int) -> Unit,
    onUpdateSet: (Int, Double, Int) -> Unit,
    onAdjustRest: (Int) -> Unit,
    onCancel: () -> Unit,
    onFinish: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val gymTheme = LocalGymTheme.current
    var showFinishDialog by remember { mutableStateOf(false) }
    var activeSampleExercise by remember { mutableStateOf<Exercise?>(null) }

    // Haptic nudge when rest timer hits 0
    LaunchedEffect(state.resting, state.restRemainingSeconds) {
        if (!state.resting && state.restRemainingSeconds == 0 && state.sets.any { it.done }) {
            val vib = context.getSystemService(Vibrator::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib?.vibrate(VibrationEffect.createOneShot(180L, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
    }

    val mins = state.elapsedSeconds / 60
    val secs = state.elapsedSeconds % 60
    val doneCount = state.sets.count { it.done }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GlassPillTag("Active • ${state.focusArea.label}", gymTheme.primary, gymTheme.onPrimary)
                Text(state.routineName, style = MaterialTheme.typography.headlineLarge, color = gymTheme.onSurface)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "%02d:%02d".format(mins, secs),
                    style = MaterialTheme.typography.displayMedium,
                    color = if (state.timerRunning) gymTheme.onSurface else GlassAmber
                )
                Text(
                    text = when {
                        state.timerRunning -> "Running"
                        state.elapsedSeconds == 0L -> "Ready"
                        else -> "Paused"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (state.timerRunning) GlassEmerald else GlassAmber
                )
            }
            if (state.elapsedSeconds > 0L || state.timerRunning) {
                IconButton(
                    onClick = onToggleTimer,
                    modifier = Modifier.testTag("toggle_workout_timer_btn")
                ) {
                    Icon(
                        imageVector = if (state.timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.timerRunning) "Pause timer" else "Resume timer",
                        tint = gymTheme.onSurface
                    )
                }
            }
            IconButton(onClick = onCancel) {
                Icon(Icons.Rounded.Close, contentDescription = "Cancel workout", tint = CoralPulse)
            }
        }

        if (!state.timerRunning) {
            Spacer(Modifier.height(10.dp))
            IronCard(
                borderColor = gymTheme.cardBorderTint,
                containerColor = gymTheme.cardTint
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.elapsedSeconds == 0L) "Ready to Train" else "Session Paused",
                            style = MaterialTheme.typography.labelLarge,
                            color = gymTheme.onSurface
                        )
                        Text(
                            text = if (state.elapsedSeconds == 0L) "Tap Start to begin your session timer." else "Tap Resume to continue counting.",
                            style = MaterialTheme.typography.bodySmall,
                            color = gymTheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = onToggleTimer,
                        colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("start_workout_timer_btn")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (state.elapsedSeconds == 0L) "Start" else "Resume",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }

        if (state.resting) {
            Spacer(Modifier.height(8.dp))
            IronCard(borderColor = gymTheme.primary.copy(alpha = 0.45f), containerColor = gymTheme.primary.copy(alpha = if (gymTheme.isLight) 0.12f else 0.22f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Rest Interval", style = MaterialTheme.typography.labelSmall, color = gymTheme.primary)
                        Text("${state.restRemainingSeconds}s remaining", style = MaterialTheme.typography.headlineMedium, color = gymTheme.onSurface)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onAdjustRest(-15) }, modifier = Modifier.height(48.dp)) { Text("-15s") }
                        OutlinedButton(onClick = { onAdjustRest(15) }, modifier = Modifier.height(48.dp)) { Text("+15s") }
                        TextButton(onClick = { onAdjustRest(-state.restRemainingSeconds) }, modifier = Modifier.height(48.dp)) { Text("Skip") }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = "$doneCount / ${state.sets.size} sets completed",
            style = MaterialTheme.typography.labelMedium,
            color = gymTheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))

        val groupedBySection = remember(state.sets, state.focusArea) {
            val groupedExercises = state.sets
                .mapIndexed { originalIndex, set -> originalIndex to set }
                .groupBy { it.second.exerciseId }
                .entries
                .toList()
            val buckets = groupedExercises.groupBy { entry ->
                val exObj = ExerciseCatalog.byId(entry.value.first().second.exerciseId)
                    ?: sampleExerciseForFocus(state.focusArea)
                muscleSectionFor(exObj)
            }
            orderedMuscleSections.mapNotNull { section ->
                buckets[section]?.takeIf { it.isNotEmpty() }?.let { section to it }
            }
        }
        val showSectionHeaders = groupedBySection.size > 1

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            groupedBySection.forEach { (section, sectionEntries) ->
                if (showSectionHeaders) {
                    item(key = "active_section_$section") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 0.dp, start = 2.dp, end = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = section,
                                style = MaterialTheme.typography.titleMedium,
                                color = gymTheme.onSurface.copy(alpha = 0.90f)
                            )
                            GlassPillTag(
                                text = "${sectionEntries.size}",
                                containerColor = gymTheme.surfaceHigh,
                                contentColor = gymTheme.onSurface
                            )
                        }
                    }
                }
                items(sectionEntries, key = { it.key }) { (_, indexedSets) ->
                    val firstSet = indexedSets.first().second
                    val completedInGroup = indexedSets.count { it.second.done }
                    val allGroupDone = completedInGroup == indexedSets.size
                    val exObj = remember(firstSet.exerciseId, state.focusArea) {
                        ExerciseCatalog.byId(firstSet.exerciseId) ?: sampleExerciseForFocus(state.focusArea)
                    }

                IronCard(
                    borderColor = if (allGroupDone) GlassEmerald.copy(alpha = 0.6f) else gymTheme.cardBorderTint,
                    containerColor = if (allGroupDone) GlassEmerald.copy(alpha = 0.14f) else gymTheme.cardTint
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Single grouped exercise header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ExerciseMiniSample(
                                exercise = exObj,
                                size = 54.dp,
                                onClick = { activeSampleExercise = exObj }
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = firstSet.exerciseName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = gymTheme.onSurface,
                                    maxLines = 2
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    GlassPillTag(
                                        text = if (allGroupDone) "Done" else "$completedInGroup/${indexedSets.size} sets",
                                        containerColor = if (allGroupDone) GlassEmerald else gymTheme.primary,
                                        contentColor = if (allGroupDone) Color.White else gymTheme.onPrimary
                                    )
                                    GlassPillTag(
                                        text = "Target ${firstSet.targetReps}",
                                        containerColor = GlassPearl,
                                        contentColor = OnGlassPearl
                                    )
                                }
                            }
                        }

                        // Compact set rows inside the single card
                        indexedSets.forEach { (originalIndex, set) ->
                            var weightText by remember(originalIndex, set.weightKg) {
                                mutableStateOf(set.weightKg.toInt().toString())
                            }
                            var repsText by remember(originalIndex, set.reps) {
                                mutableStateOf(set.reps.toString())
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (set.done) GlassEmerald.copy(alpha = 0.14f)
                                        else gymTheme.surfaceHigh.copy(alpha = 0.65f)
                                    )
                                    .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Set ${set.setNumber}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (set.done) GlassEmerald else gymTheme.onSurface,
                                    modifier = Modifier.width(46.dp)
                                )
                                OutlinedTextField(
                                    value = weightText,
                                    onValueChange = {
                                        weightText = it
                                        onUpdateSet(originalIndex, it.toDoubleOrNull() ?: set.weightKg, set.reps)
                                    },
                                    label = { Text("kg") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = repsText,
                                    onValueChange = {
                                        repsText = it
                                        onUpdateSet(originalIndex, set.weightKg, it.toIntOrNull() ?: set.reps)
                                    },
                                    label = { Text("reps") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onToggleSetDone(originalIndex) },
                                    modifier = Modifier.testTag("toggle_set_${originalIndex}_btn")
                                ) {
                                    Icon(
                                        imageVector = if (set.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = if (set.done) "Mark set incomplete" else "Mark set done",
                                        tint = if (set.done) GlassEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }
        }

        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { showFinishDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("finish_workout_btn")
        ) {
            Text("Complete Session", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
        }
        Spacer(Modifier.height(12.dp))
    }

    if (showFinishDialog) {
        var notes by remember { mutableStateOf("") }
        var postToFeed by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            containerColor = gymTheme.surface,
            titleContentColor = gymTheme.onSurface,
            textContentColor = gymTheme.onSurface,
            title = { Text("Finish ${state.routineName}?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("$doneCount sets completed in %02d:%02d.".format(mins, secs))
                    OutlinedTextField(notes, { notes = it }, label = { Text("Session note / caption") }, maxLines = 3)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { postToFeed = !postToFeed }
                    ) {
                        Checkbox(checked = postToFeed, onCheckedChange = { postToFeed = it })
                        Text("Post completed workout to live feed")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onFinish(notes, postToFeed)
                        showFinishDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary)
                ) { Text("Save & Done") }
            },
            dismissButton = { TextButton(onClick = { showFinishDialog = false }) { Text("Keep Going") } }
        )
    }

    activeSampleExercise?.let { ex ->
        ExerciseSampleDialog(
            exercise = ex,
            onDismiss = { activeSampleExercise = null }
        )
    }
}

@Composable
private fun CreateRoutineDialog(
    onDismiss: () -> Unit,
    onSave: (String, FocusArea, DifficultyLevel, List<String>, Int) -> Unit
) {
    val gymTheme = LocalGymTheme.current
    var name by remember { mutableStateOf("") }
    var area by remember { mutableStateOf(FocusArea.FULL_BODY) }
    var level by remember { mutableStateOf(DifficultyLevel.INTERMEDIATE) }
    var rest by remember { mutableStateOf("90") }
    val selectedIds = remember { mutableStateListOf("barbell_bench_press", "barbell_back_squat") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = gymTheme.surface,
        titleContentColor = gymTheme.onSurface,
        textContentColor = gymTheme.onSurface,
        title = { Text("Create Custom Routine") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Routine Name") }, singleLine = true)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FocusArea.entries.forEach { a ->
                        FilterChip(
                            selected = area == a,
                            onClick = { area = a },
                            label = { Text(a.label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = gymTheme.primary, selectedLabelColor = gymTheme.onPrimary)
                        )
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DifficultyLevel.entries.forEach { l ->
                        FilterChip(selected = level == l, onClick = { level = l }, label = { Text(l.label) })
                    }
                }
                OutlinedTextField(rest, { rest = it }, label = { Text("Rest (seconds)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                Text("Select exercises (${selectedIds.size}):", style = MaterialTheme.typography.labelSmall)
                val pickerSections = remember {
                    val buckets = ExerciseCatalog.exercises.groupBy { muscleSectionFor(it) }
                    orderedMuscleSections.mapNotNull { section ->
                        buckets[section]?.takeIf { it.isNotEmpty() }?.let { section to it }
                    }
                }
                LazyColumn(modifier = Modifier.height(180.dp)) {
                    pickerSections.forEach { (section, sectionExercises) ->
                        item(key = "picker_header_$section") {
                            Text(
                                text = "$section (${sectionExercises.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = gymTheme.primary,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                        }
                        items(sectionExercises, key = { it.id }) { ex ->
                            val checked = ex.id in selectedIds
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (checked && selectedIds.size > 1) selectedIds.remove(ex.id)
                                        else if (!checked) selectedIds.add(ex.id)
                                    }
                            ) {
                                Checkbox(checked = checked, onCheckedChange = {
                                    if (it) selectedIds.add(ex.id) else if (selectedIds.size > 1) selectedIds.remove(ex.id)
                                })
                                ExerciseMiniSample(exercise = ex, size = 38.dp)
                                Spacer(Modifier.width(8.dp))
                                Text(ex.name, style = MaterialTheme.typography.bodyMedium, color = gymTheme.onSurface, maxLines = 1)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && selectedIds.isNotEmpty()) {
                        onSave(name, area, level, selectedIds.toList(), rest.toIntOrNull() ?: 90)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary)
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun QuickAddPrDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, FocusArea, Double, String, Int, String) -> Unit
) {
    val gymTheme = LocalGymTheme.current
    var selectedEx by remember { mutableStateOf(ExerciseCatalog.exercises.first()) }
    var value by remember { mutableStateOf("100") }
    var unit by remember { mutableStateOf("kg") }
    var reps by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = gymTheme.surface,
        titleContentColor = gymTheme.onSurface,
        textContentColor = gymTheme.onSurface,
        title = { Text("Log Personal Record") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExerciseCatalog.exercises.take(10).forEach { ex ->
                        FilterChip(
                            selected = selectedEx.id == ex.id,
                            onClick = { selectedEx = ex },
                            label = { Text(ex.name.split(" ").take(2).joinToString(" ")) }
                        )
                    }
                }
                StickFigureGuide(
                    anim = selectedEx.anim,
                    showPhaseBadge = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .border(1.dp, gymTheme.primary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                )
                OutlinedTextField(value, { value = it }, label = { Text("Value") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(unit, { unit = it }, label = { Text("Unit (kg, lb, s)") }, singleLine = true)
                OutlinedTextField(reps, { reps = it }, label = { Text("Reps") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = value.toDoubleOrNull() ?: 0.0
                    val r = reps.toIntOrNull() ?: 1
                    if (v > 0) onSave(selectedEx.id, selectedEx.name, selectedEx.focusArea, v, unit.ifBlank { "kg" }, r.coerceAtLeast(1), notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary)
            ) { Text("Save PR") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
