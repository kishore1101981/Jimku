package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Exercise
import com.example.data.ExerciseCatalog
import com.example.data.ExerciseCategory
import com.example.data.FocusArea
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.LocalGymTheme

fun sampleExerciseForFocus(area: FocusArea): Exercise =
    ExerciseCatalog.exercises.firstOrNull { it.focusArea == area }
        ?: ExerciseCatalog.exercises.first()

@Composable
fun ExerciseMiniSample(
    exercise: Exercise,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    showLabel: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val gymTheme = LocalGymTheme.current
    val accent = if (exercise.category == ExerciseCategory.CARDIO) gymTheme.secondary else gymTheme.primary
    val clickMod = if (onClick != null) {
        Modifier.clickable { onClick() }
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .then(if (showLabel) Modifier.width(size + 14.dp) else Modifier)
            .clip(RoundedCornerShape(12.dp))
            .then(clickMod)
            .padding(vertical = if (showLabel) 2.dp else 0.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BiomechanicsMotionGuide(
            anim = exercise.anim,
            animated = false,
            showPhaseBadge = false,
            compact = true,
            accentColor = accent,
            modifier = Modifier.size(size)
        )
        if (showLabel) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = exercise.name.split(" ").take(2).joinToString(" "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ExerciseSampleDialog(
    exercise: Exercise,
    onDismiss: () -> Unit
) {
    val gymTheme = LocalGymTheme.current
    var playing by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(1f) }
    var showVideoClip by remember { mutableStateOf(false) }
    val accent = if (exercise.category == ExerciseCategory.CARDIO) gymTheme.secondary else gymTheme.primary
    val onAccent = if (exercise.category == ExerciseCategory.CARDIO) gymTheme.onSecondary else gymTheme.onPrimary

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = gymTheme.surface,
            contentColor = gymTheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .border(1.dp, gymTheme.cardBorderTint, RoundedCornerShape(24.dp))
                .testTag("exercise_sample_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Text(
                    text = "${exercise.focusArea.label} • ${exercise.level.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = gymTheme.onSurface
                )
                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showVideoClip,
                        onClick = { showVideoClip = false },
                        label = { Text("Form Diagram") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent,
                            selectedLabelColor = onAccent
                        )
                    )
                    FilterChip(
                        selected = showVideoClip,
                        onClick = { showVideoClip = true },
                        label = { Text("Video Clip") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accent,
                            selectedLabelColor = onAccent
                        )
                    )
                }
                Spacer(Modifier.height(10.dp))

                if (showVideoClip) {
                    RealisticExerciseVideoGuide(
                        anim = exercise.anim,
                        playing = playing,
                        speedMultiplier = speed,
                        accentColor = accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .border(1.dp, gymTheme.cardBorderTint, RoundedCornerShape(18.dp))
                    )
                } else {
                    BiomechanicsMotionGuide(
                        anim = exercise.anim,
                        animated = true,
                        playing = playing,
                        speedMultiplier = speed,
                        showPhaseBadge = true,
                        accentColor = accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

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
                        Spacer(Modifier.width(4.dp))
                        Text(if (playing) "Pause" else "Play")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0.5f to "0.5x", 1f to "1x", 1.5f to "1.5x").forEach { (spd, lbl) ->
                            FilterChip(
                                selected = speed == spd,
                                onClick = { speed = spd },
                                label = { Text(lbl) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent,
                                    selectedLabelColor = onAccent
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SampleMetaChip("SETS × REPS", "${exercise.defaultSets} × ${exercise.defaultReps}", Modifier.weight(1f))
                    SampleMetaChip("TEMPO", exercise.tempo, Modifier.weight(1f))
                    SampleMetaChip("REST", "${exercise.restSeconds}s", Modifier.weight(1f))
                }

                Spacer(Modifier.height(12.dp))
                Text("QUICK FORM CUES", style = MaterialTheme.typography.labelSmall, color = gymTheme.primary)
                Spacer(Modifier.height(4.dp))
                exercise.formCues.forEach { cue ->
                    Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = gymTheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(cue, style = MaterialTheme.typography.bodyMedium, color = gymTheme.onSurface)
                    }
                }

                if (exercise.mistakes.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text("AVOID", style = MaterialTheme.typography.labelSmall, color = CoralPulse)
                    exercise.mistakes.forEach { mistake ->
                        Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Warning, contentDescription = null, tint = CoralPulse, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(mistake, style = MaterialTheme.typography.bodyMedium, color = gymTheme.onSurfaceVariant)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("GOT IT", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun SampleMetaChip(label: String, value: String, modifier: Modifier = Modifier) {
    val gymTheme = LocalGymTheme.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(gymTheme.surfaceHigh)
            .border(1.dp, gymTheme.cardBorderTint, RoundedCornerShape(10.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = gymTheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, color = gymTheme.onSurface)
    }
}
