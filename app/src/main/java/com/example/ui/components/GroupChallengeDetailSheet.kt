package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.Challenge
import com.example.data.ChallengeActivityEvent
import com.example.data.ChallengeCompletion
import com.example.data.ChallengeParticipant
import com.example.data.ChallengeTask
import com.example.data.FocusArea
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.GlassAmber
import com.example.ui.theme.GlassBlue
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassPearl
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnGlassPearl
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupChallengeDetailSheet(
    challenge: Challenge,
    currentUid: String,
    participants: List<ChallengeParticipant>,
    tasks: List<ChallengeTask>,
    completions: List<ChallengeCompletion>,
    events: List<ChallengeActivityEvent>,
    onJoin: () -> Unit,
    onShare: () -> Unit,
    onStartInTrain: () -> Unit,
    onToggleTask: (task: ChallengeTask, markDone: Boolean) -> Unit,
    onSendTestReminder: () -> Unit,
    isOwner: Boolean = false,
    onEditGroup: (title: String, description: String, targetLabel: String, focusArea: FocusArea, durationDays: Int) -> Unit = { _, _, _, _, _ -> },
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showEditDialog by remember { mutableStateOf(false) }

    val canEdit = challenge.userId == currentUid || isOwner
    val isMember = participants.any { it.userId == currentUid } || challenge.userId == currentUid
    val startMs = challenge.createdAt?.toDate()?.time ?: System.currentTimeMillis()
    val elapsedDays = ((System.currentTimeMillis() - startMs).coerceAtLeast(0L) / 86_400_000L)
    val daysLeft = (challenge.durationDays - elapsedDays).coerceAtLeast(0L)

    val completionsByTask = remember(completions) { completions.groupBy { it.taskId } }
    val completionsByUser = remember(completions) { completions.groupBy { it.userId } }
    val myCompletedIds = remember(completions, currentUid) {
        completions.filter { it.userId == currentUid }.map { it.taskId }.toSet()
    }
    val myCompletedCount = myCompletedIds.size
    val totalTasks = tasks.size
    val leftToGo = (totalTasks - myCompletedCount).coerceAtLeast(0)
    val myFraction = if (totalTasks > 0) (myCompletedCount.toFloat() / totalTasks.toFloat()).coerceIn(0f, 1f) else 0f

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = IronObsidian
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ---- Header ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        GlassPillTag(FocusArea.fromWire(challenge.focusArea).label, GlassBlue, Color.White)
                        GlassPillTag(
                            text = if (daysLeft > 0L) "${daysLeft}d left" else "Final day",
                            containerColor = if (daysLeft <= 3L) GlassAmber else GlassEmerald,
                            contentColor = Color.White
                        )
                    }
                    Text(
                        text = challenge.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = challenge.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (canEdit) {
                        IconButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.testTag("group_detail_edit_btn")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit group ${challenge.title}", tint = NeonVolt)
                        }
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("group_detail_share_btn")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share challenge and APK", tint = GlassBlue)
                    }
                }
            }

            // ---- Progress & Daily Reminder Card ----
            IronCard(containerColor = Color(0x3825303A)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$myCompletedCount of $totalTasks Train exercises done",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        GlassPillTag(
                            text = if (leftToGo > 0) "$leftToGo left to go" else "All done",
                            containerColor = if (leftToGo > 0) GlassAmber else GlassEmerald,
                            contentColor = Color.White
                        )
                    }
                    LinearProgressIndicator(
                        progress = { myFraction },
                        color = if (leftToGo == 0 && totalTasks > 0) GlassEmerald else GlassBlue,
                        trackColor = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = "Daily group reminder active",
                                tint = GlassEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Daily 9:00 AM reminder: $daysLeft pending day${if (daysLeft == 1L) "" else "s"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.80f)
                            )
                        }
                        if (isMember) {
                            TextButton(
                                onClick = onSendTestReminder,
                                modifier = Modifier.testTag("group_test_reminder_btn")
                            ) {
                                Text("Test alert", color = GlassBlue)
                            }
                        }
                    }
                }
            }

            if (!isMember) {
                Button(
                    onClick = onJoin,
                    colors = ButtonDefaults.buttonColors(containerColor = GlassBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("group_detail_join_btn")
                ) {
                    Icon(Icons.Rounded.Group, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Join Group & Train Together", fontWeight = FontWeight.SemiBold)
                }
            } else {
                Button(
                    onClick = onStartInTrain,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("group_start_train_btn")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Start Group Workout in Train", fontWeight = FontWeight.ExtraBold)
                }
            }

            // ---- Connected Train Exercises Checklist ----
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Train Exercises ($totalTasks)",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = "Linked from the Train section. Complete exercises in Train (or tap here) to update group progress and notify members.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (tasks.isEmpty()) {
                IronCard(containerColor = Color(0x2825303A)) {
                    Text(
                        text = if (isMember) {
                            "Tap \"Start Group Workout in Train\" above to train with your group."
                        } else {
                            "Join this group to connect your Train exercises and see everyone's progress."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    tasks.forEach { task ->
                        val doneByMe = myCompletedIds.contains(task.id)
                        val doneList = completionsByTask[task.id].orEmpty()
                        val doneNames = doneList.map { it.userName }.distinct()
                        IronCard(
                            borderColor = if (doneByMe) GlassEmerald.copy(alpha = 0.45f) else FrostedBorder,
                            containerColor = if (doneByMe) GlassEmerald.copy(alpha = 0.12f) else Color(0x3025303A)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = isMember) {
                                        onToggleTask(task, !doneByMe)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                IconButton(
                                    onClick = { if (isMember) onToggleTask(task, !doneByMe) },
                                    enabled = isMember,
                                    modifier = Modifier.testTag("group_task_toggle_${task.id}")
                                ) {
                                    Icon(
                                        imageVector = if (doneByMe) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = if (doneByMe) "Mark incomplete" else "Mark completed",
                                        tint = if (doneByMe) GlassEmerald else Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        GlassPillTag("Train #${task.dayNumber}", GlassPearl, OnGlassPearl)
                                        Text(
                                            text = "Synced",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        textDecoration = if (doneByMe) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    if (task.targetLabel.isNotBlank()) {
                                        Text(
                                            text = task.targetLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GlassBlue
                                        )
                                    }
                                    Text(
                                        text = if (doneNames.isEmpty()) {
                                            "Not completed by any member yet"
                                        } else {
                                            "Completed by: ${doneNames.joinToString(", ")}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (doneNames.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else GlassEmerald
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ---- Member Progress Tracker ("Who Completed What") ----
            Text(
                text = "Member Progress (${maxOf(participants.size, challenge.participantsCount.toInt())})",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            if (participants.isEmpty()) {
                Text(
                    text = "Loading group members...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    participants.sortedByDescending { completionsByUser[it.userId]?.size ?: it.progressValue.toInt() }.forEach { member ->
                        val memberCompletions = completionsByUser[member.userId].orEmpty()
                        val doneCount = memberCompletions.size
                        val pct = if (totalTasks > 0) (doneCount.toFloat() / totalTasks.toFloat()).coerceIn(0f, 1f) else 0f
                        val memberLeft = (totalTasks - doneCount).coerceAtLeast(0)
                        IronCard(containerColor = Color(0x2E25303A)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(GlassBlue.copy(alpha = 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = member.displayName.take(1).uppercase(),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = if (member.userId == currentUid) "${member.displayName} (You)" else member.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "$doneCount/$totalTasks • ${memberLeft} left",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (memberLeft == 0 && totalTasks > 0) GlassEmerald else GlassBlue,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { pct },
                                    color = if (memberLeft == 0 && totalTasks > 0) GlassEmerald else GlassBlue,
                                    trackColor = Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                                if (memberCompletions.isNotEmpty()) {
                                    Text(
                                        text = "Done: ${memberCompletions.take(4).joinToString(", ") { it.taskTitle }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ---- Recent Group Activity Updates ----
            Text(
                text = "Recent Updates",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            if (events.isEmpty()) {
                Text(
                    text = "Activity notifications will appear here when members join or complete Train exercises.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    events.take(12).forEach { ev ->
                        val summary = when (ev.eventType) {
                            "TASK_COMPLETED" -> "${ev.actorName} completed \"${ev.taskTitle}\" • ${ev.tasksLeftCount} left to go"
                            "TASK_UNCOMPLETED" -> "${ev.actorName} unchecked \"${ev.taskTitle}\" • ${ev.tasksLeftCount} left to go"
                            "JOINED" -> "${ev.actorName} joined ${ev.groupName}"
                            else -> "${ev.actorName} updated ${ev.groupName}"
                        }
                        val dotColor = when (ev.eventType) {
                            "TASK_COMPLETED" -> GlassEmerald
                            "TASK_ADDED" -> GlassBlue
                            "JOINED" -> GlassAmber
                            else -> Color.White.copy(alpha = 0.6f)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x2425303A))
                                .border(1.dp, FrostedBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }

    if (showEditDialog) {
        EditChallengeDialog(
            initialTitle = challenge.title,
            initialDescription = challenge.description,
            initialTargetLabel = challenge.targetLabel,
            initialFocusArea = FocusArea.fromWire(challenge.focusArea),
            initialDurationDays = challenge.durationDays.toInt().coerceIn(1, 365),
            onDismiss = { showEditDialog = false },
            onSave = { title, desc, target, area, days ->
                showEditDialog = false
                onEditGroup(title, desc, target, area, days)
            }
        )
    }
}

@Composable
fun EditChallengeDialog(
    initialTitle: String,
    initialDescription: String,
    initialTargetLabel: String,
    initialFocusArea: FocusArea,
    initialDurationDays: Int,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, targetLabel: String, focusArea: FocusArea, durationDays: Int) -> Unit
) {
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var desc by remember(initialDescription) { mutableStateOf(initialDescription) }
    var target by remember(initialTargetLabel) { mutableStateOf(initialTargetLabel) }
    var days by remember(initialDurationDays) { mutableStateOf(initialDurationDays.toString()) }
    var area by remember(initialFocusArea) { mutableStateOf(initialFocusArea) }

    val parsedDays = days.trim().toIntOrNull()
    val validTitle = title.trim().length in 3..60
    val validDesc = desc.trim().length in 3..240
    val validTarget = target.trim().length in 1..40
    val validDays = parsedDays != null && parsedDays in 1..365
    val canSave = validTitle && validDesc && validTarget && validDays

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E2630),
        title = { Text("Edit Group", color = Color.White) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 60) title = it },
                    label = { Text("Group Title (3–60 chars)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_group_title_input")
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { if (it.length <= 240) desc = it },
                    label = { Text("Description (3–240 chars)") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_group_desc_input")
                )
                OutlinedTextField(
                    value = target,
                    onValueChange = { if (it.length <= 40) target = it },
                    label = { Text("Goal (1–40 chars)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_group_target_input")
                )
                OutlinedTextField(
                    value = days,
                    onValueChange = { days = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("Duration (1–365 days)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_group_days_input")
                )
                Text("Focus Area:", style = MaterialTheme.typography.labelSmall, color = SteelCyan)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FocusArea.entries.forEach { a ->
                        FilterChip(
                            selected = area == a,
                            onClick = { area = a },
                            label = { Text(a.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (canSave && parsedDays != null) {
                        onSave(title.trim(), desc.trim(), target.trim(), area, parsedDays)
                    }
                },
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_edit_group_btn")
            ) { Text("Save Changes") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.White.copy(alpha = 0.85f)) }
        }
    )
}
