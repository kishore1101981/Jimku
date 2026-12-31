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
import com.example.ui.components.IronCard
import com.example.ui.components.SparklineChart
import com.example.ui.components.StickFigureGuide
import com.example.ui.components.StickManCelebrationDialog
import com.example.ui.components.sampleExerciseForFocus
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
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
                            badgeLabel = "EXERCISE COMPLETED",
                            title = set.exerciseName,
                            greeting = CelebrationMessages.forExercise(completedExCount),
                            nextLevelCta = if (completedExCount < totalExCount) "MOVE TO NEXT EXERCISE" else "READY TO FINISH!",
                            statsText = "${exSets.size} sets done • $completedExCount/$totalExCount exercises"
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
                    badgeLabel = "WORKOUT COMPLETED",
                    title = routineName,
                    greeting = CelebrationMessages.forWorkout(doneSets),
                    nextLevelCta = "MOVE TO NEXT LEVEL",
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
                text = "TRAINING & RECORDS",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = NeonVolt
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
                            Text("PRO & STARTER PLANS", style = MaterialTheme.typography.labelSmall, color = NeonVolt)
                        }
                        items(ExerciseCatalog.starterRoutines, key = { it.id }) { rt ->
                            IronCard(borderColor = NeonVolt.copy(alpha = 0.25f)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${rt.focusArea.label.uppercase()} • ${rt.level.label.uppercase()}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SteelCyan
                                            )
                                            Text(rt.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                                            Text(rt.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                "${rt.exerciseIds.size} exercises • ~${rt.estimatedMinutes} min • ${rt.restSeconds}s rest • Tap sample for form",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Button(
                                            onClick = { onStartWorkout(rt.name, rt.focusArea, rt.exerciseIds, rt.restSeconds) },
                                            colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("start_routine_${rt.id}")
                                        ) {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Start ${rt.name}")
                                            Text("GO")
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
                                Text("YOUR CUSTOM ROUTINES", style = MaterialTheme.typography.labelSmall, color = EmberAmber)
                            }
                            items(customRoutines, key = { it.id }) { rt ->
                                IronCard {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    "${FocusArea.fromWire(rt.focusArea).label.uppercase()} • ${DifficultyLevel.fromWire(rt.level).label.uppercase()}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EmberAmber
                                                )
                                                Text(rt.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                                                Text(
                                                    "${rt.exerciseIds.size} exercises • ${rt.restSeconds}s rest • Tap sample for form",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                                    colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                                                    modifier = Modifier.height(48.dp)
                                                ) {
                                                    Text("START")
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
                                IronCard(borderColor = EmberAmber.copy(alpha = 0.3f)) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("PR MOMENTUM", style = MaterialTheme.typography.labelSmall, color = EmberAmber)
                                        Spacer(Modifier.height(8.dp))
                                        SparklineChart(
                                            values = prs.take(12).reversed().map { it.value.toFloat() },
                                            color = EmberAmber,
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
                                        Text("No Personal Records yet", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                        Text(
                                            "Tap + to log your heaviest lift or fastest sprint.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                        Text(pr.exerciseName, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 1)
                                        if (pr.notes.isNotBlank()) {
                                            Text(pr.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("${pr.value} ${pr.unit}", style = MaterialTheme.typography.headlineMedium, color = NeonVolt)
                                            Text("× ${pr.reps} reps", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = SteelCyan, modifier = Modifier.size(40.dp))
                                        Spacer(Modifier.height(8.dp))
                                        Text("No completed sessions yet", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                        Text(
                                            "Start any routine to track sets, timer, and volume.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                            Text(log.routineName, style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.weight(1f))
                                            Text(
                                                "${log.durationSeconds / 60}m ${log.durationSeconds % 60}s",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = NeonVolt
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            "${log.setsCompleted} sets  •  ${log.totalVolumeKg.toInt()} kg  •  ${log.caloriesBurned} kcal",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SteelCyan
                                        )
                                        if (log.notes.isNotBlank()) {
                                            Text(log.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                containerColor = NeonVolt,
                contentColor = OnNeonVolt,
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
                    badgeLabel = "NEW PR LOGGED!",
                    title = exName,
                    greeting = CelebrationMessages.forExercise(reps),
                    nextLevelCta = "LEVEL UP!",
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
            .background(IronObsidian)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("LIVE SESSION • ${state.focusArea.label.uppercase()}", style = MaterialTheme.typography.labelSmall, color = NeonVolt)
                Text(state.routineName, style = MaterialTheme.typography.headlineLarge, color = Color.White)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "%02d:%02d".format(mins, secs),
                    style = MaterialTheme.typography.displayMedium,
                    color = if (state.timerRunning) NeonVolt else EmberAmber
                )
                Text(
                    text = when {
                        state.timerRunning -> "RUNNING"
                        state.elapsedSeconds == 0L -> "READY"
                        else -> "PAUSED"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (state.timerRunning) NeonVolt else EmberAmber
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
                        tint = NeonVolt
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
                borderColor = NeonVolt,
                containerColor = NeonVolt.copy(alpha = 0.12f)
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
                            text = if (state.elapsedSeconds == 0L) "READY TO TRAIN" else "TIMER PAUSED",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonVolt
                        )
                        Text(
                            text = if (state.elapsedSeconds == 0L) "Tap Start to begin your session timer" else "Tap Resume to continue counting",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = onToggleTimer,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("start_workout_timer_btn")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (state.elapsedSeconds == 0L) "START" else "RESUME",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        if (state.resting) {
            Spacer(Modifier.height(8.dp))
            IronCard(borderColor = SteelCyan, containerColor = SteelCyan.copy(alpha = 0.12f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("REST TIMER", style = MaterialTheme.typography.labelSmall, color = SteelCyan)
                        Text("${state.restRemainingSeconds}s remaining", style = MaterialTheme.typography.headlineMedium, color = Color.White)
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
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(state.sets) { index, set ->
                var weightText by remember(index, set.weightKg) { mutableStateOf(set.weightKg.toInt().toString()) }
                var repsText by remember(index, set.reps) { mutableStateOf(set.reps.toString()) }
                val exObj = remember(set.exerciseId, state.focusArea) {
                    ExerciseCatalog.byId(set.exerciseId) ?: sampleExerciseForFocus(state.focusArea)
                }

                IronCard(
                    borderColor = if (set.done) NeonVolt else Color(0xFF2D3843),
                    containerColor = if (set.done) NeonVolt.copy(alpha = 0.08f) else IronSurfaceHigh
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExerciseMiniSample(
                            exercise = exObj,
                            size = 50.dp,
                            onClick = { activeSampleExercise = exObj }
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1.2f)) {
                            Text(set.exerciseName, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1)
                            Text("Set ${set.setNumber} • Target ${set.targetReps}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = {
                                weightText = it
                                onUpdateSet(index, it.toDoubleOrNull() ?: set.weightKg, set.reps)
                            },
                            label = { Text("kg") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.width(68.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        OutlinedTextField(
                            value = repsText,
                            onValueChange = {
                                repsText = it
                                onUpdateSet(index, set.weightKg, it.toIntOrNull() ?: set.reps)
                            },
                            label = { Text("reps") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.width(68.dp)
                        )
                        IconButton(onClick = { onToggleSetDone(index) }) {
                            Icon(
                                imageVector = if (set.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = if (set.done) "Mark incomplete" else "Mark done",
                                tint = if (set.done) NeonVolt else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { showFinishDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("finish_workout_btn")
        ) {
            Text("COMPLETE WORKOUT", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        }
        Spacer(Modifier.height(12.dp))
    }

    if (showFinishDialog) {
        var notes by remember { mutableStateOf("") }
        var postToFeed by remember { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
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
                    colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt)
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
    var name by remember { mutableStateOf("") }
    var area by remember { mutableStateOf(FocusArea.FULL_BODY) }
    var level by remember { mutableStateOf(DifficultyLevel.INTERMEDIATE) }
    var rest by remember { mutableStateOf("90") }
    val selectedIds = remember { mutableStateListOf("barbell_bench_press", "barbell_back_squat") }

    AlertDialog(
        onDismissRequest = onDismiss,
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
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonVolt, selectedLabelColor = OnNeonVolt)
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
                LazyColumn(modifier = Modifier.height(160.dp)) {
                    items(ExerciseCatalog.exercises, key = { it.id }) { ex ->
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
                            Text(ex.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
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
                colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt)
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
    var selectedEx by remember { mutableStateOf(ExerciseCatalog.exercises.first()) }
    var value by remember { mutableStateOf("100") }
    var unit by remember { mutableStateOf("kg") }
    var reps by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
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
                        .border(1.dp, NeonVolt.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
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
                colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt)
            ) { Text("Save PR") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
