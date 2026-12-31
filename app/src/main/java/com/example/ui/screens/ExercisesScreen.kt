package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DifficultyLevel
import com.example.data.Exercise
import com.example.data.ExerciseCatalog
import com.example.data.FocusArea
import com.example.ui.components.CelebrationData
import com.example.ui.components.CelebrationMessages
import com.example.ui.components.IronCard
import com.example.ui.components.RealisticExerciseThumbnail
import com.example.ui.components.RealisticExerciseVideoGuide
import com.example.ui.components.StickManCelebrationDialog
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronOutline
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisesScreen(
    onLogPr: (Exercise, Double, String, Int, String) -> Unit,
    onExerciseCompleted: (Exercise) -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var selectedFocus by remember { mutableStateOf<FocusArea?>(null) }
    var selectedLevel by remember { mutableStateOf<DifficultyLevel?>(null) }
    var detailExercise by remember { mutableStateOf<Exercise?>(null) }
    var celebrationData by remember { mutableStateOf<CelebrationData?>(null) }
    var nextExerciseTarget by remember { mutableStateOf<Exercise?>(null) }

    val filtered = remember(query, selectedFocus, selectedLevel) {
        ExerciseCatalog.exercises.filter { ex ->
            (selectedFocus == null || ex.focusArea == selectedFocus) &&
                (selectedLevel == null || ex.level == selectedLevel) &&
                (query.isBlank() || ex.name.contains(query, true) || ex.primaryMuscles.contains(query, true) || ex.equipment.contains(query, true))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("REALISTIC VIDEO ATLAS", style = MaterialTheme.typography.headlineLarge, color = Color.White)
        Text(
            text = "${filtered.size} weightlifting & cardio guides with realistic HD video",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = NeonVolt) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            },
            placeholder = { Text("Search exercise, muscle, equipment...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exercise_search_input")
        )

        Spacer(Modifier.height(10.dp))

        // Focus area chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedFocus == null,
                onClick = { selectedFocus = null },
                label = { Text("All Areas") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NeonVolt,
                    selectedLabelColor = OnNeonVolt
                )
            )
            FocusArea.entries.forEach { area ->
                FilterChip(
                    selected = selectedFocus == area,
                    onClick = { selectedFocus = if (selectedFocus == area) null else area },
                    label = { Text(area.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonVolt,
                        selectedLabelColor = OnNeonVolt
                    )
                )
            }
        }

        // Level chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedLevel == null,
                onClick = { selectedLevel = null },
                label = { Text("All Levels") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SteelCyan,
                    selectedLabelColor = IronObsidian
                )
            )
            DifficultyLevel.entries.forEach { level ->
                FilterChip(
                    selected = selectedLevel == level,
                    onClick = { selectedLevel = if (selectedLevel == level) null else level },
                    label = { Text(level.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SteelCyan,
                        selectedLabelColor = IronObsidian
                    )
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { ex ->
                IronCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { detailExercise = ex }
                        .testTag("exercise_card_${ex.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RealisticExerciseThumbnail(
                            anim = ex.anim,
                            accentColor = when (ex.category) {
                                com.example.data.ExerciseCategory.CARDIO -> SteelCyan
                                else -> NeonVolt
                            },
                            contentDescription = "${ex.name} realistic form video thumbnail",
                            modifier = Modifier
                                .size(84.dp)
                                .border(1.dp, IronOutline, RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${ex.focusArea.label.uppercase()} • ${ex.level.label.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = when (ex.level) {
                                    DifficultyLevel.BEGINNER -> NeonVolt
                                    DifficultyLevel.INTERMEDIATE -> SteelCyan
                                    DifficultyLevel.ADVANCED -> EmberAmber
                                }
                            )
                            Text(
                                text = ex.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = ex.primaryMuscles,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${ex.defaultSets} × ${ex.defaultReps}  •  ${ex.equipment}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    detailExercise?.let { ex ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var playing by remember { mutableStateOf(true) }
        var speed by remember { mutableFloatStateOf(1f) }
        var showPrDialog by remember { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = { detailExercise = null },
            sheetState = sheetState,
            containerColor = IronObsidian
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "${ex.focusArea.label.uppercase()} • ${ex.category.label.uppercase()} • ${ex.level.label.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonVolt
                )
                Text(text = ex.name, style = MaterialTheme.typography.displayMedium, color = Color.White)
                Spacer(Modifier.height(10.dp))

                RealisticExerciseVideoGuide(
                    anim = ex.anim,
                    playing = playing,
                    speedMultiplier = speed,
                    accentColor = if (ex.category == com.example.data.ExerciseCategory.CARDIO) SteelCyan else NeonVolt,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .border(1.dp, NeonVolt.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                )

                Spacer(Modifier.height(10.dp))

                // Playback controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { playing = !playing },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (playing) "Pause" else "Play")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0.5f to "0.5x", 1f to "1x", 1.5f to "1.5x").forEach { (valSpd, lbl) ->
                            FilterChip(
                                selected = speed == valSpd,
                                onClick = { speed = valSpd },
                                label = { Text(lbl) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonVolt,
                                    selectedLabelColor = OnNeonVolt
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InfoMiniChip("PRESCRIPTION", "${ex.defaultSets} × ${ex.defaultReps}", Modifier.weight(1f))
                    InfoMiniChip("TEMPO", ex.tempo, Modifier.weight(1f))
                    InfoMiniChip("REST", "${ex.restSeconds}s", Modifier.weight(1f))
                }

                Spacer(Modifier.height(14.dp))
                Text("TARGET MUSCLES", style = MaterialTheme.typography.labelSmall, color = SteelCyan)
                Text("${ex.primaryMuscles} (${ex.secondaryMuscles})", style = MaterialTheme.typography.bodyLarge, color = Color.White)

                Spacer(Modifier.height(14.dp))
                Text("FORM CUES", style = MaterialTheme.typography.labelSmall, color = NeonVolt)
                Spacer(Modifier.height(6.dp))
                ex.formCues.forEach { cue ->
                    Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NeonVolt, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(cue, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text("AVOID THESE MISTAKES", style = MaterialTheme.typography.labelSmall, color = CoralPulse)
                Spacer(Modifier.height(6.dp))
                ex.mistakes.forEach { mistake ->
                    Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = CoralPulse, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(mistake, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(Modifier.height(18.dp))
                Button(
                        onClick = {
                            val currentIndex = filtered.indexOfFirst { it.id == ex.id }
                            nextExerciseTarget = if (currentIndex in filtered.indices && currentIndex + 1 < filtered.size) {
                                filtered[currentIndex + 1]
                            } else {
                                null
                            }
                            onExerciseCompleted(ex)
                            detailExercise = null
                            celebrationData = CelebrationData(
                                badgeLabel = "EXERCISE COMPLETED",
                                title = ex.name,
                                greeting = CelebrationMessages.forExercise(currentIndex.coerceAtLeast(0)),
                                nextLevelCta = if (nextExerciseTarget != null) "MOVE TO NEXT EXERCISE" else "MOVE TO NEXT LEVEL",
                                statsText = "${ex.defaultSets} × ${ex.defaultReps} • ${ex.level.label}"
                            )
                        },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("mark_exercise_complete_btn")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("MARK EXERCISE COMPLETED", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showPrDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = EmberAmber)
                    Spacer(Modifier.width(8.dp))
                    Text("LOG PERSONAL RECORD", color = EmberAmber, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        if (showPrDialog) {
            LogPrDialog(
                exerciseName = ex.name,
                onDismiss = { showPrDialog = false },
                onSave = { value, unit, reps, note ->
                    onLogPr(ex, value, unit, reps, note)
                    showPrDialog = false
                    nextExerciseTarget = null
                    detailExercise = null
                    celebrationData = CelebrationData(
                        badgeLabel = "NEW PR LOGGED!",
                        title = ex.name,
                        greeting = CelebrationMessages.forExercise(reps),
                        nextLevelCta = "MOVE TO NEXT LEVEL",
                        statsText = "$value $unit × $reps reps"
                    )
                }
            )
        }
    }

    celebrationData?.let { data ->
        StickManCelebrationDialog(
            data = data,
            onNextLevel = {
                val target = nextExerciseTarget
                celebrationData = null
                nextExerciseTarget = null
                if (target != null) {
                    detailExercise = target
                }
            },
            onDismiss = {
                celebrationData = null
                nextExerciseTarget = null
            }
        )
    }
}

@Composable
private fun InfoMiniChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(IronSurfaceHigh)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White)
    }
}

@Composable
fun LogPrDialog(
    exerciseName: String,
    onDismiss: () -> Unit,
    onSave: (Double, String, Int, String) -> Unit
) {
    var value by remember { mutableStateOf("80") }
    var unit by remember { mutableStateOf("kg") }
    var reps by remember { mutableStateOf("5") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log PR — $exerciseName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value, { value = it }, label = { Text("Value (weight / time)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                OutlinedTextField(unit, { unit = it }, label = { Text("Unit (kg, lb, s, reps)") }, singleLine = true)
                OutlinedTextField(reps, { reps = it }, label = { Text("Reps") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes (optional)") }, maxLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = value.toDoubleOrNull() ?: 0.0
                    val r = reps.toIntOrNull() ?: 1
                    if (v > 0) onSave(v, unit.ifBlank { "kg" }, r.coerceAtLeast(1), notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt)
            ) { Text("Save PR") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
