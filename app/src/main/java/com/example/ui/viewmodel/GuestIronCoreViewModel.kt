package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveSetState
import com.example.data.Challenge
import com.example.data.ChallengeActivityEvent
import com.example.data.ChallengeCompletion
import com.example.data.ChallengeParticipant
import com.example.data.ChallengeTask
import com.example.data.DifficultyLevel
import com.example.data.ExerciseCatalog
import com.example.data.FeedPost
import com.example.data.FocusArea
import com.example.data.HealthDailyLog
import com.example.data.IronCoreRepository
import com.example.data.MealAiScanner
import com.example.data.MealLog
import com.example.data.PersonalRecord
import com.example.data.ProgressPhotoMeta
import com.example.data.UserProfile
import com.example.data.WorkoutLog
import com.example.data.WorkoutRoutine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

private const val GUEST_TAG = "GuestIronCoreVM"

/**
 * Local offline ViewModel for Guest Mode. Never calls Firebase Auth anonymous sign-in
 * or Firestore, so guests can immediately explore exercises, run live workouts/timers,
 * log PRs, track health metrics, and scan meal macros locally.
 */
class GuestIronCoreViewModel(
    private val aiScanner: MealAiScanner = MealAiScanner()
) : ViewModel() {

    private val today = IronCoreRepository.todayDateKey()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val profile = MutableStateFlow(
        UserProfile(
            id = "guest",
            userId = "guest",
            displayName = "Guest Lifter",
            email = "Local Guest Session",
            heightCm = 176.0,
            streakDays = 3L,
            totalWorkouts = 1L,
            proUnlocked = false,
            unitSystem = "KG",
            reminderEnabled = false
        )
    )

    val healthLogs = MutableStateFlow(
        listOf(
            HealthDailyLog(
                id = today,
                userId = "guest",
                dateKey = today,
                weightKg = 76.2,
                steps = 6420L,
                waterMl = 1250L,
                heartRateBpm = 64L,
                sleepHours = 7.4,
                caloriesBurned = 2180L
            )
        )
    )

    val personalRecords = MutableStateFlow<List<PersonalRecord>>(
        listOf(
            PersonalRecord(
                id = "guest_pr_1",
                userId = "guest",
                exerciseId = "barbell_bench_press",
                exerciseName = "Barbell Bench Press",
                focusArea = FocusArea.CHEST.wireName,
                value = 85.0,
                unit = "kg",
                reps = 5L,
                notes = "Sample guest record"
            )
        )
    )

    val customRoutines = MutableStateFlow<List<WorkoutRoutine>>(emptyList())
    val workoutLogs = MutableStateFlow<List<WorkoutLog>>(emptyList())
    val meals = MutableStateFlow<List<MealLog>>(emptyList())
    val progressPhotos = MutableStateFlow<List<ProgressPhotoMeta>>(emptyList())

    val feedPosts = MutableStateFlow(
        listOf(
            FeedPost(
                id = "guest_sample_feed",
                userId = "ironcore_demo",
                authorName = "IronCore Coach",
                visibility = "public",
                routineName = "Chest & Press Armor",
                focusArea = FocusArea.CHEST.wireName,
                durationSeconds = 2640L,
                setsCompleted = 14L,
                totalVolumeKg = 4820.0,
                caption = "Sign in with Google to post your sessions live & connect with athletes.",
                streakDays = 14L,
                likesCount = 12L
            )
        )
    )

    val challenges = MutableStateFlow(
        listOf(
            Challenge(
                id = "guest_sample_ch",
                userId = "ironcore_demo",
                creatorName = "IronCore Coach",
                visibility = "public",
                title = "30-Day Core Furnace",
                description = "15 minutes of abs & core bracing every single day.",
                targetLabel = "30 sessions",
                focusArea = FocusArea.ABS.wireName,
                durationDays = 30L,
                participantsCount = 2L
            )
        )
    )

    val selectedChallengeId = MutableStateFlow<String?>(null)
    val challengeParticipants = MutableStateFlow(
        listOf(
            ChallengeParticipant(id = "ironcore_demo", userId = "ironcore_demo", displayName = "Coach", progressValue = 1L),
            ChallengeParticipant(id = "guest", userId = "guest", displayName = "Guest Lifter", progressValue = 0L)
        )
    )
    val challengeTasks = MutableStateFlow(
        listOf(
            ChallengeTask(id = "gt_1", challengeId = "guest_sample_ch", title = "Core Plank Hold", targetLabel = "3 x 60 sec", dayNumber = 1L, createdByUid = "ironcore_demo", createdByName = "Coach"),
            ChallengeTask(id = "gt_2", challengeId = "guest_sample_ch", title = "Controlled Crunches", targetLabel = "4 x 20 reps", dayNumber = 2L, createdByUid = "ironcore_demo", createdByName = "Coach"),
            ChallengeTask(id = "gt_3", challengeId = "guest_sample_ch", title = "Leg Raises", targetLabel = "3 x 15 reps", dayNumber = 3L, createdByUid = "ironcore_demo", createdByName = "Coach")
        )
    )
    val challengeCompletions = MutableStateFlow(
        listOf(
            ChallengeCompletion(id = "gt_1_ironcore_demo", challengeId = "guest_sample_ch", taskId = "gt_1", taskTitle = "Core Plank Hold", userId = "ironcore_demo", userName = "Coach")
        )
    )
    val challengeEvents = MutableStateFlow(
        listOf(
            ChallengeActivityEvent(id = "ge_1", challengeId = "guest_sample_ch", groupName = "30-Day Core Furnace", eventType = "TASK_COMPLETED", actorUid = "ironcore_demo", actorName = "Coach", taskTitle = "Core Plank Hold", tasksLeftCount = 2L)
        )
    )

    fun selectChallenge(challengeId: String?) {
        selectedChallengeId.value = challengeId
    }

    private val _mealScanState = MutableStateFlow<MealScanUiState>(MealScanUiState.Idle)
    val mealScanState: StateFlow<MealScanUiState> = _mealScanState.asStateFlow()

    private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutState?> = _activeWorkout.asStateFlow()
    private var timerJob: Job? = null

    fun scanMealBitmap(bitmap: Bitmap, hint: String = "", autoLog: Boolean = false, dateKey: String = today) {
        viewModelScope.launch {
            _mealScanState.value = MealScanUiState.Scanning
            try {
                val result = aiScanner.analyzeMealPhoto(bitmap, hint)
                if (autoLog) {
                    val newId = "guest_m_${UUID.randomUUID().toString().take(8)}"
                    val notes = result.items.joinToString(", ")
                    meals.value = listOf(
                        MealLog(
                            id = newId,
                            userId = "guest",
                            dateKey = dateKey,
                            mealName = result.mealName,
                            calories = result.calories.toLong(),
                            proteinG = result.proteinG,
                            carbsG = result.carbsG,
                            fatG = result.fatG,
                            fiberG = result.fiberG,
                            aiAnalyzed = true,
                            notes = notes
                        )
                    ) + meals.value
                    _mealScanState.value = MealScanUiState.AutoLogged(result, newId, dateKey)
                    _events.tryEmit("Auto-logged '${result.mealName}' (${result.calories} kcal)")
                } else {
                    _mealScanState.value = MealScanUiState.Success(result)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(GUEST_TAG, "AI meal scan timed out", e)
                _mealScanState.value = MealScanUiState.Error("Analysis timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(GUEST_TAG, "AI meal scan failed", e)
                _mealScanState.value = MealScanUiState.Error(e.localizedMessage ?: "Failed to analyze meal photo.")
            }
        }
    }

    fun clearMealScan() {
        _mealScanState.value = MealScanUiState.Idle
    }

    fun startWorkout(name: String, focusArea: FocusArea, exerciseIds: List<String>, restSeconds: Int) {
        val sets = exerciseIds.flatMap { id ->
            val ex = ExerciseCatalog.byId(id)
            val displayName = ex?.name ?: id
            val count = ex?.defaultSets ?: 3
            val target = ex?.defaultReps ?: "10"
            (1..count).map { num ->
                ActiveSetState(id, displayName, num, target, 40.0, 10, false)
            }
        }
        timerJob?.cancel()
        _activeWorkout.value = ActiveWorkoutState(
            routineName = name,
            focusArea = focusArea,
            restSecondsDefault = restSeconds.coerceIn(15, 300),
            sets = sets,
            elapsedSeconds = 0L,
            timerRunning = false
        )
    }

    fun toggleWorkoutTimer() {
        val curr = _activeWorkout.value ?: return
        val nextRunning = !curr.timerRunning
        _activeWorkout.value = curr.copy(timerRunning = nextRunning)
        if (nextRunning) {
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val c = _activeWorkout.value ?: break
                    if (!c.timerRunning) break
                    val nextRest = if (c.resting && c.restRemainingSeconds > 0) c.restRemainingSeconds - 1 else 0
                    _activeWorkout.value = c.copy(
                        elapsedSeconds = c.elapsedSeconds + 1L,
                        restRemainingSeconds = nextRest,
                        resting = c.resting && nextRest > 0
                    )
                }
            }
        } else {
            timerJob?.cancel()
        }
    }

    fun toggleSetDone(index: Int) {
        val curr = _activeWorkout.value ?: return
        if (index !in curr.sets.indices) return
        val updated = curr.sets.toMutableList()
        val nowDone = !updated[index].done
        updated[index] = updated[index].copy(done = nowDone)
        _activeWorkout.value = curr.copy(
            sets = updated,
            resting = if (nowDone) true else curr.resting,
            restRemainingSeconds = if (nowDone) curr.restSecondsDefault else curr.restRemainingSeconds
        )
    }

    fun updateSetWeightReps(index: Int, weightKg: Double, reps: Int) {
        val curr = _activeWorkout.value ?: return
        if (index !in curr.sets.indices) return
        val updated = curr.sets.toMutableList()
        updated[index] = updated[index].copy(weightKg = weightKg.coerceIn(0.0, 1000.0), reps = reps.coerceIn(1, 500))
        _activeWorkout.value = curr.copy(sets = updated)
    }

    fun adjustRest(deltaSeconds: Int) {
        val curr = _activeWorkout.value ?: return
        val next = (curr.restRemainingSeconds + deltaSeconds).coerceIn(0, 600)
        _activeWorkout.value = curr.copy(restRemainingSeconds = next, resting = next > 0)
    }

    fun cancelActiveWorkout() {
        timerJob?.cancel()
        _activeWorkout.value = null
    }

    fun finishActiveWorkout(notes: String, postToFeed: Boolean) {
        val curr = _activeWorkout.value ?: return
        val completed = curr.sets.filter { it.done }
        val vol = completed.sumOf { it.weightKg * it.reps }
        val cal = ((curr.elapsedSeconds / 60.0) * 7.5 + completed.size * 8.0).toLong().coerceAtLeast(25L)
        workoutLogs.value = listOf(
            WorkoutLog(
                id = "guest_wl_${UUID.randomUUID().toString().take(8)}",
                userId = "guest",
                routineName = curr.routineName,
                focusArea = curr.focusArea.wireName,
                durationSeconds = curr.elapsedSeconds,
                setsCompleted = completed.size.toLong(),
                totalVolumeKg = vol,
                caloriesBurned = cal,
                notes = notes,
                createdAt = com.google.firebase.Timestamp.now()
            )
        ) + workoutLogs.value
        profile.value = profile.value.copy(
            streakDays = profile.value.streakDays + 1L,
            totalWorkouts = profile.value.totalWorkouts + 1L
        )
        if (postToFeed) {
            feedPosts.value = listOf(
                FeedPost(
                    id = "guest_fp_${UUID.randomUUID().toString().take(8)}",
                    userId = "guest",
                    authorName = profile.value.displayName,
                    visibility = "public",
                    routineName = curr.routineName,
                    focusArea = curr.focusArea.wireName,
                    durationSeconds = curr.elapsedSeconds,
                    setsCompleted = completed.size.toLong(),
                    totalVolumeKg = vol,
                    caption = notes.ifBlank { "Crushed ${curr.routineName} in guest mode!" },
                    streakDays = profile.value.streakDays,
                    likesCount = 0L
                )
            ) + feedPosts.value
        }
        timerJob?.cancel()
        _activeWorkout.value = null
        _events.tryEmit("Saved locally in Guest Mode — sign in with Google to cloud sync!")
    }

    fun saveTodayHealth(
        weightKg: Double,
        steps: Long,
        waterMl: Long,
        heartRateBpm: Long,
        sleepHours: Double,
        caloriesBurned: Long,
        silent: Boolean = false
    ) {
        val log = HealthDailyLog(
            id = today,
            userId = "guest",
            dateKey = today,
            weightKg = weightKg.coerceIn(20.0, 400.0),
            steps = steps.coerceIn(0L, 200000L),
            waterMl = waterMl.coerceIn(0L, 20000L),
            heartRateBpm = heartRateBpm.coerceIn(0L, 250L),
            sleepHours = sleepHours.coerceIn(0.0, 24.0),
            caloriesBurned = caloriesBurned.coerceIn(0L, 15000L)
        )
        healthLogs.value = listOf(log) + healthLogs.value.filterNot { it.dateKey == today }
        if (!silent) _events.tryEmit("Hydration and height updated locally")
    }

    fun addWaterQuick(addMl: Long) {
        val curr = healthLogs.value.firstOrNull { it.dateKey == today } ?: healthLogs.value.firstOrNull()
        saveTodayHealth(
            weightKg = curr?.weightKg ?: 76.2,
            steps = curr?.steps ?: 6420L,
            waterMl = (curr?.waterMl ?: 0L) + addMl,
            heartRateBpm = curr?.heartRateBpm ?: 64L,
            sleepHours = curr?.sleepHours ?: 7.4,
            caloriesBurned = curr?.caloriesBurned ?: 2180L
        )
    }

    fun addPr(exerciseId: String, exerciseName: String, focusArea: FocusArea, value: Double, unit: String, reps: Int, notes: String) {
        personalRecords.value = listOf(
            PersonalRecord(
                id = "guest_pr_${UUID.randomUUID().toString().take(8)}",
                userId = "guest",
                exerciseId = exerciseId,
                exerciseName = exerciseName,
                focusArea = focusArea.wireName,
                value = value,
                unit = unit,
                reps = reps.toLong(),
                notes = notes
            )
        ) + personalRecords.value
        _events.tryEmit("PR saved locally for $exerciseName!")
    }

    fun deletePr(id: String) {
        personalRecords.value = personalRecords.value.filterNot { it.id == id }
    }

    fun addCustomRoutine(name: String, focusArea: FocusArea, level: DifficultyLevel, exerciseIds: List<String>, restSeconds: Int) {
        customRoutines.value = listOf(
            WorkoutRoutine(
                id = "guest_rt_${UUID.randomUUID().toString().take(8)}",
                userId = "guest",
                name = name,
                focusArea = focusArea.wireName,
                level = level.wireName,
                exerciseIds = exerciseIds,
                restSeconds = restSeconds.toLong(),
                estimatedMinutes = (exerciseIds.size * 9).coerceIn(15, 120).toLong()
            )
        ) + customRoutines.value
        _events.tryEmit("Routine '$name' created locally!")
    }

    fun deleteRoutine(id: String) {
        customRoutines.value = customRoutines.value.filterNot { it.id == id }
    }

    fun saveMeal(
        mealName: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        fiberG: Double,
        aiAnalyzed: Boolean,
        notes: String,
        dateKey: String = today
    ) {
        meals.value = listOf(
            MealLog(
                id = "guest_m_${UUID.randomUUID().toString().take(8)}",
                userId = "guest",
                dateKey = dateKey,
                mealName = mealName,
                calories = calories.toLong(),
                proteinG = proteinG,
                carbsG = carbsG,
                fatG = fatG,
                fiberG = fiberG,
                aiAnalyzed = aiAnalyzed,
                notes = notes
            )
        ) + meals.value
        _mealScanState.value = MealScanUiState.Idle
        _events.tryEmit("Meal '$mealName' logged locally!")
    }

    fun updateMeal(
        id: String,
        mealName: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        fiberG: Double,
        notes: String
    ) {
        meals.value = meals.value.map { existing ->
            if (existing.id == id) {
                existing.copy(
                    mealName = mealName.trim().ifBlank { existing.mealName },
                    calories = calories.coerceIn(0, 10000).toLong(),
                    proteinG = proteinG.coerceIn(0.0, 500.0),
                    carbsG = carbsG.coerceIn(0.0, 1000.0),
                    fatG = fatG.coerceIn(0.0, 500.0),
                    fiberG = fiberG.coerceIn(0.0, 200.0),
                    notes = notes.trim().take(500)
                )
            } else {
                existing
            }
        }
        _events.tryEmit("Meal '$mealName' updated!")
    }

    fun deleteMeal(id: String) {
        meals.value = meals.value.filterNot { it.id == id }
        if ((_mealScanState.value as? MealScanUiState.AutoLogged)?.mealId == id) {
            _mealScanState.value = MealScanUiState.Idle
        }
    }

    fun addProgressPhoto(fileName: String, label: String, weightKg: Double, dayNumber: Int) {
        progressPhotos.value = progressPhotos.value + ProgressPhotoMeta(
            id = "guest_p_${UUID.randomUUID().toString().take(8)}",
            userId = "guest",
            localFileName = fileName,
            label = label,
            weightKg = weightKg,
            dayNumber = dayNumber.toLong()
        )
        _events.tryEmit("Encrypted Day-$dayNumber photo saved locally!")
    }

    fun createPost(routineName: String, focusArea: FocusArea, caption: String) {
        _events.tryEmit("Sign in with Google to publish posts to the live cloud feed.")
        feedPosts.value = listOf(
            FeedPost(
                id = "guest_fp_${UUID.randomUUID().toString().take(8)}",
                userId = "guest",
                authorName = profile.value.displayName,
                visibility = "public",
                routineName = routineName,
                focusArea = focusArea.wireName,
                durationSeconds = 2400L,
                setsCompleted = 12L,
                totalVolumeKg = 3200.0,
                caption = caption.ifBlank { "Local guest draft" },
                streakDays = profile.value.streakDays,
                likesCount = 0L
            )
        ) + feedPosts.value
    }

    fun toggleLike(postId: String) {
        feedPosts.value = feedPosts.value.map { p ->
            if (p.id == postId) p.copy(likesCount = p.likesCount + 1L) else p
        }
    }

    fun deletePost(postId: String) {
        feedPosts.value = feedPosts.value.filterNot { it.id == postId }
    }

    fun createChallenge(
        title: String,
        desc: String,
        target: String,
        area: FocusArea,
        days: Int,
        exerciseIds: List<String> = emptyList()
    ) {
        val id = "guest_ch_${UUID.randomUUID().toString().take(8)}"
        challenges.value = listOf(
            Challenge(
                id = id,
                userId = "guest",
                creatorName = profile.value.displayName,
                visibility = "public",
                title = title,
                description = desc,
                targetLabel = target,
                focusArea = area.wireName,
                durationDays = days.toLong(),
                participantsCount = 1L
            )
        ) + challenges.value
        val resolvedIds = exerciseIds.ifEmpty {
            ExerciseCatalog.starterRoutines.firstOrNull { it.focusArea == area }?.exerciseIds
                ?: ExerciseCatalog.starterRoutines.first().exerciseIds
        }
        val trainTasks = resolvedIds.mapNotNull { ExerciseCatalog.byId(it) }.mapIndexed { idx, ex ->
            ChallengeTask(
                id = "gt_${id}_${idx + 1}",
                challengeId = id,
                title = ex.name,
                targetLabel = "${ex.defaultSets} sets x ${ex.defaultReps} (${ex.focusArea.label})",
                dayNumber = (idx + 1).toLong(),
                createdByUid = "guest",
                createdByName = profile.value.displayName
            )
        }
        challengeTasks.value = challengeTasks.value + trainTasks
        challengeParticipants.value = listOf(
            ChallengeParticipant(id = "guest", userId = "guest", displayName = profile.value.displayName, progressValue = 0L)
        ) + challengeParticipants.value.filterNot { it.userId == "guest" }
        selectedChallengeId.value = id
        _events.tryEmit("Challenge launched from Train routine (sign in to share live)!")
    }

    fun joinChallenge(challengeId: String, groupName: String = "Group Challenge") {
        challenges.value = challenges.value.map { ch ->
            if (ch.id == challengeId) ch.copy(participantsCount = ch.participantsCount + 1L) else ch
        }
        selectedChallengeId.value = challengeId
        _events.tryEmit("Joined \"$groupName\" locally! Sign in with Google to notify other members live.")
    }

    fun updateChallenge(
        challengeId: String,
        title: String,
        desc: String,
        target: String,
        area: FocusArea,
        days: Int
    ) {
        val cleanTitle = title.trim()
        val cleanDesc = desc.trim()
        val safeTarget = target.trim().ifBlank { "30 workouts" }.take(40)
        val safeDays = days.coerceIn(1, 365).toLong()
        challenges.value = challenges.value.map { ch ->
            if (ch.id == challengeId) {
                ch.copy(
                    title = cleanTitle.take(60),
                    description = cleanDesc.take(240),
                    targetLabel = safeTarget,
                    focusArea = area.wireName,
                    durationDays = safeDays
                )
            } else {
                ch
            }
        }
        challengeEvents.value = challengeEvents.value.map { ev ->
            if (ev.challengeId == challengeId) ev.copy(groupName = cleanTitle.take(60)) else ev
        }
        _events.tryEmit("Group updated locally")
    }

    fun deleteChallenge(challengeId: String) {
        challenges.value = challenges.value.filterNot { it.id == challengeId }
        challengeTasks.value = challengeTasks.value.filterNot { it.challengeId == challengeId }
        challengeCompletions.value = challengeCompletions.value.filterNot { it.challengeId == challengeId }
        challengeEvents.value = challengeEvents.value.filterNot { it.challengeId == challengeId }
        if (selectedChallengeId.value == challengeId) {
            selectedChallengeId.value = null
        }
        _events.tryEmit("Group deleted")
    }

    fun syncCompletedExerciseToGroups(exerciseId: String, exerciseName: String) {
        val catalogName = ExerciseCatalog.byId(exerciseId)?.name.orEmpty()
        val candidates = listOf(exerciseName.trim(), catalogName.trim())
            .filter { it.isNotEmpty() }
            .map { it.lowercase() }
        if (candidates.isEmpty()) return
        val myCompletedTaskIds = challengeCompletions.value
            .filter { it.userId == "guest" }
            .map { it.taskId }
            .toSet()
        val matched = challengeTasks.value.filter { task ->
            task.id !in myCompletedTaskIds &&
                candidates.any { cand ->
                    val t = task.title.trim().lowercase()
                    t == cand || t.contains(cand) || cand.contains(t)
                }
        }
        matched.forEach { task ->
            val groupName = challenges.value.firstOrNull { it.id == task.challengeId }?.title ?: "Group Challenge"
            toggleChallengeTask(task.challengeId, groupName, task, true)
        }
    }

    fun toggleChallengeTask(challengeId: String, groupName: String, task: ChallengeTask, markDone: Boolean) {
        val compId = "${task.id}_guest"
        challengeCompletions.value = if (markDone) {
            listOf(
                ChallengeCompletion(
                    id = compId,
                    challengeId = challengeId,
                    taskId = task.id,
                    taskTitle = task.title,
                    userId = "guest",
                    userName = profile.value.displayName
                )
            ) + challengeCompletions.value.filterNot { it.id == compId }
        } else {
            challengeCompletions.value.filterNot { it.id == compId }
        }
        val total = challengeTasks.value.count { it.challengeId == challengeId }.toLong()
        val done = challengeCompletions.value.count { it.challengeId == challengeId && it.userId == "guest" }.toLong()
        val left = (total - done).coerceAtLeast(0L)
        challengeParticipants.value = challengeParticipants.value.map {
            if (it.userId == "guest") it.copy(progressValue = done) else it
        }
        challengeEvents.value = listOf(
            ChallengeActivityEvent(
                id = "ge_${UUID.randomUUID().toString().take(8)}",
                challengeId = challengeId,
                groupName = groupName,
                eventType = if (markDone) "TASK_COMPLETED" else "TASK_UNCOMPLETED",
                actorUid = "guest",
                actorName = profile.value.displayName,
                taskTitle = task.title,
                tasksLeftCount = left
            )
        ) + challengeEvents.value
        _events.tryEmit(if (markDone) "Completed \"${task.title}\" • $left left to go!" else "Unchecked \"${task.title}\"")
    }

    fun unlockPro() {
        profile.value = profile.value.copy(proUnlocked = true)
        _events.tryEmit("Pro preview unlocked!")
    }

    fun toggleReminder(enabled: Boolean) {
        profile.value = profile.value.copy(reminderEnabled = enabled)
    }

    fun updateHeightCm(heightCm: Double) {
        profile.value = profile.value.copy(heightCm = heightCm.coerceIn(80.0, 260.0))
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
