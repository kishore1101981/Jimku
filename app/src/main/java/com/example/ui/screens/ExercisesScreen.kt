package com.example.ui.screens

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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DifficultyLevel
import com.example.data.Exercise
import com.example.data.ExerciseCatalog
import com.example.data.ExerciseCategory
import com.example.data.FocusArea
import com.example.ui.components.BiomechanicsMotionGuide
import com.example.ui.components.CelebrationData
import com.example.ui.components.CelebrationMessages
import com.example.ui.components.GlassPillTag
import com.example.ui.components.IronCard
import com.example.ui.components.RealisticExerciseThumbnail
import com.example.ui.components.RealisticExerciseVideoGuide
import com.example.ui.components.StickManCelebrationDialog
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.GlassAmber
import com.example.ui.theme.GlassBlue
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassPearl
import com.example.ui.theme.GlassRose
import com.example.ui.theme.IronSurface
import com.example.ui.theme.OnGlassPearl

val orderedMuscleSections = listOf(
    "Chest",
    "Shoulders",
    "Lats",
    "Back",
    "Arms",
    "Squats",
    "Legs",
    "Core & Abs",
    "Full Body & Cardio"
)

fun muscleSectionFor(ex: Exercise): String {
    val name = ex.name.lowercase()
    val primary = ex.primaryMuscles.lowercase()
    return when {
        name.contains("lat") || name.contains("pulldown") || name.contains("pull-up") ||
            name.contains("pullup") || name.contains("chin-up") || name.contains("pullover") ||
            (ex.focusArea == FocusArea.BACK && primary.contains("lat")) -> "Lats"
        name.contains("squat") -> "Squats"
        ex.focusArea == FocusArea.CHEST -> "Chest"
        ex.focusArea == FocusArea.SHOULDERS -> "Shoulders"
        ex.focusArea == FocusArea.BACK -> "Back"
        ex.focusArea == FocusArea.ARMS -> "Arms"
        ex.focusArea == FocusArea.LEGS -> "Legs"
        ex.focusArea == FocusArea.ABS -> "Core & Abs"
        else -> "Full Body & Cardio"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisesScreen(
    onLogPr: (Exercise, Double, String, Int, String) -> Unit,
    onExerciseCompleted: (Exercise) -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var selectedSection by remember { mutableStateOf<String?>(null) }
    var selectedLevel by remember { mutableStateOf<DifficultyLevel?>(null) }
    var detailExercise by remember { mutableStateOf<Exercise?>(null) }
    var celebrationData by remember { mutableStateOf<CelebrationData?>(null) }
    var nextExerciseTarget by remember { mutableStateOf<Exercise?>(null) }

    val filtered = remember(query, selectedSection, selectedLevel) {
        ExerciseCatalog.exercises.filter { ex ->
            (selectedSection == null || muscleSectionFor(ex) == selectedSection) &&
                (selectedLevel == null || ex.level == selectedLevel) &&
                (query.isBlank() || ex.name.contains(query, true) || ex.primaryMuscles.contains(query, true) || ex.equipment.contains(query, true))
        }
    }

    val groupedBySection = remember(filtered) {
        val buckets = filtered.groupBy { muscleSectionFor(it) }
        orderedMuscleSections.mapNotNull { section ->
            buckets[section]?.takeIf { it.isNotEmpty() }?.let { section to it }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("Exercise Atlas", style = MaterialTheme.typography.headlineLarge, color = Color.White)
        Text(
            text = "${filtered.size} movements with HD form guidance",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            },
            placeholder = { Text("Search exercise, muscle, equipment") },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("exercise_search_input")
        )

        Spacer(Modifier.height(10.dp))

        // Muscle section chips (Chest, Shoulders, Lats, Back, Arms, Squats, Legs, Core & Abs, Cardio)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedSection == null,
                onClick = { selectedSection = null },
                label = { Text("All Groups") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GlassBlue,
                    selectedLabelColor = Color.White
                )
            )
            orderedMuscleSections.forEach { section ->
                FilterChip(
                    selected = selectedSection == section,
                    onClick = { selectedSection = if (selectedSection == section) null else section },
                    label = { Text(section) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GlassBlue,
                        selectedLabelColor = Color.White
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
                    selectedContainerColor = GlassPearl,
                    selectedLabelColor = OnGlassPearl
                )
            )
            DifficultyLevel.entries.forEach { level ->
                FilterChip(
                    selected = selectedLevel == level,
                    onClick = { selectedLevel = if (selectedLevel == level) null else level },
                    label = { Text(level.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GlassPearl,
                        selectedLabelColor = OnGlassPearl
                    )
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Grouped Muscle Sections (Chest, Shoulders, Lats, Back, Arms, Squats, Legs, etc.)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            groupedBySection.forEach { (section, sectionExercises) ->
                item(key = "section_header_$section") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 2.dp, start = 2.dp, end = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = section,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        GlassPillTag(
                            text = "${sectionExercises.size}",
                            containerColor = Color(0x451D2630),
                            contentColor = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
                items(sectionExercises, key = { it.id }) { ex ->
                    val levelColor = when (ex.level) {
                        DifficultyLevel.BEGINNER -> GlassEmerald
                        DifficultyLevel.INTERMEDIATE -> GlassAmber
                        DifficultyLevel.ADVANCED -> GlassRose
                    }
                    IronCard(
                        containerColor = Color(0x3D26313B),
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
                                accentColor = if (ex.category == ExerciseCategory.CARDIO) GlassEmerald else GlassBlue,
                                contentDescription = "${ex.name} form video thumbnail",
                                modifier = Modifier
                                    .width(88.dp)
                                    .height(112.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = ex.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GlassPillTag(section, GlassBlue, Color.White)
                                    GlassPillTag(ex.level.label, levelColor, Color.White)
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GlassPillTag("${ex.defaultSets}×${ex.defaultReps}", GlassPearl, OnGlassPearl)
                                    GlassPillTag(ex.equipment, Color(0x30FFFFFF), Color.White)
                                }
                                Text(
                                    text = ex.primaryMuscles,
                                    style = MaterialTheme.typography.bodyMedium,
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

    detailExercise?.let { ex ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var playing by remember { mutableStateOf(true) }
        var speed by remember { mutableFloatStateOf(1f) }
        var showVideoClip by remember { mutableStateOf(false) }
        var showPrDialog by remember { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = { detailExercise = null },
            sheetState = sheetState,
            containerColor = IronSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassPillTag(muscleSectionFor(ex), GlassBlue, Color.White)
                    GlassPillTag(ex.category.label, GlassPearl, OnGlassPearl)
                    GlassPillTag(ex.level.label, GlassEmerald, Color.White)
                }
                Text(text = ex.name, style = MaterialTheme.typography.displayMedium, color = Color.White)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !showVideoClip,
                        onClick = { showVideoClip = false },
                        label = { Text("Form Diagram") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GlassBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = showVideoClip,
                        onClick = { showVideoClip = true },
                        label = { Text("Video Clip") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GlassBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                if (showVideoClip) {
                    RealisticExerciseVideoGuide(
                        anim = ex.anim,
                        playing = playing,
                        speedMultiplier = speed,
                        accentColor = GlassBlue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(1.dp, FrostedBorder, RoundedCornerShape(20.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF1A222B))
                            .border(1.dp, FrostedBorder, RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BiomechanicsMotionGuide(
                            anim = ex.anim,
                            playing = playing,
                            speedMultiplier = speed,
                            accentColor = GlassBlue,
                            animated = true,
                            compact = false,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { playing = !playing },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, FrostedBorder),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text(if (playing) "Pause" else "Play", color = Color.White)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0.5f to "0.5x", 1f to "1x", 1.5f to "1.5x").forEach { (valSpd, lbl) ->
                            FilterChip(
                                selected = speed == valSpd,
                                onClick = { speed = valSpd },
                                label = { Text(lbl) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GlassBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InfoMiniChip("Volume", "${ex.defaultSets} × ${ex.defaultReps}", Modifier.weight(1f))
                    InfoMiniChip("Tempo", ex.tempo, Modifier.weight(1f))
                    InfoMiniChip("Rest", "${ex.restSeconds}s", Modifier.weight(1f))
                }

                IronCard(containerColor = Color(0x302A343F)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Target Muscles", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${ex.primaryMuscles} (${ex.secondaryMuscles})", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Form Cues", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    ex.formCues.forEach { cue ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = GlassEmerald, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(cue, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Common Mistakes", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    ex.mistakes.forEach { mistake ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = GlassRose, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(mistake, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = {
                        val currentIndex = filtered.indexOfFirst { it.id == ex.id }
                        nextExerciseTarget = if (currentIndex in filtered.indices && currentIndex + 1 < filtered.size) {
                            filtered[currentIndex + 1]
                        } else null
                        onExerciseCompleted(ex)
                        detailExercise = null
                        celebrationData = CelebrationData(
                            badgeLabel = "Completed",
                            title = ex.name,
                            greeting = CelebrationMessages.forExercise(currentIndex.coerceAtLeast(0)),
                            nextLevelCta = if (nextExerciseTarget != null) "Next Exercise" else "Continue",
                            statsText = "${ex.defaultSets} × ${ex.defaultReps} • ${ex.level.label}"
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("mark_exercise_complete_btn")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Mark Completed", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = { showPrDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, FrostedBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GlassAmber)
                    Spacer(Modifier.width(8.dp))
                    Text("Log Personal Record", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(20.dp))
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
                        badgeLabel = "PR Logged",
                        title = ex.name,
                        greeting = CelebrationMessages.forExercise(reps),
                        nextLevelCta = "Continue",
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
                if (target != null) detailExercise = target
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
    IronCard(modifier = modifier, containerColor = Color(0x302B3540)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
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
                colors = ButtonDefaults.buttonColors(containerColor = GlassBlue, contentColor = Color.White)
            ) { Text("Save PR") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
