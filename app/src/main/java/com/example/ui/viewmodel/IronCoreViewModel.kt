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
import com.example.data.GroupChallengeDetail
import com.example.data.HealthDailyLog
import com.example.data.IronCoreRepository
import com.example.data.MealAiScanner
import com.example.data.MealLog
import com.example.data.MealMacroEstimate
import com.example.data.PersonalRecord
import com.example.data.ProgressPhotoMeta
import com.example.data.UserProfile
import com.example.data.WorkoutLog
import com.example.data.WorkoutRoutine
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi

private const val TAG = "IronCoreVM"

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

sealed interface MealScanUiState {
    data object Idle : MealScanUiState
    data object Scanning : MealScanUiState
    data class Success(val estimate: MealMacroEstimate) : MealScanUiState
    data class AutoLogged(val estimate: MealMacroEstimate, val mealId: String?, val dateKey: String) : MealScanUiState
    data class Error(val message: String) : MealScanUiState
}

data class ActiveWorkoutState(
    val routineName: String,
    val focusArea: FocusArea,
    val restSecondsDefault: Int,
    val sets: List<ActiveSetState>,
    val elapsedSeconds: Long = 0L,
    val restRemainingSeconds: Int = 0,
    val resting: Boolean = false,
    val timerRunning: Boolean = false
)

class IronCoreViewModel(
    private val repository: IronCoreRepository,
    private val aiScanner: MealAiScanner = MealAiScanner()
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile().onFailure { err ->
                _events.tryEmit("Profile sync warning: ${err.localizedMessage ?: "offline"}")
            }
        }
    }

    private fun <T> kotlinx.coroutines.flow.Flow<T>.toDataState(label: String): StateFlow<DataUiState<T>> =
        map<T, DataUiState<T>> { DataUiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                emit(DataUiState.Error(root.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = DataUiState.Loading
            )

    val profileState: StateFlow<DataUiState<UserProfile?>> =
        repository.observeProfile().toDataState("profile")

    val personalRecordsState: StateFlow<DataUiState<List<PersonalRecord>>> =
        repository.observePersonalRecords().toDataState("personal records")

    val routinesState: StateFlow<DataUiState<List<WorkoutRoutine>>> =
        repository.observeRoutines().toDataState("routines")

    val workoutLogsState: StateFlow<DataUiState<List<WorkoutLog>>> =
        repository.observeWorkoutLogs().toDataState("workout logs")

    val healthLogsState: StateFlow<DataUiState<List<HealthDailyLog>>> =
        repository.observeHealthLogs().toDataState("health metrics")

    val mealsState: StateFlow<DataUiState<List<MealLog>>> =
        repository.observeMeals().toDataState("meals")

    val progressPhotosState: StateFlow<DataUiState<List<ProgressPhotoMeta>>> =
        repository.observeProgressPhotos().toDataState("progress photos")

    val feedState: StateFlow<DataUiState<List<FeedPost>>> =
        repository.observeFeedPosts().toDataState("community feed")

    val challengesState: StateFlow<DataUiState<List<Challenge>>> =
        repository.observeChallenges().toDataState("challenges")

    // ---- Active Group Challenge Detail (Participants, Tasks, Completions, Events) ----
    private val _selectedChallengeId = MutableStateFlow<String?>(null)
    val selectedChallengeId: StateFlow<String?> = _selectedChallengeId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedChallengeParticipants: StateFlow<List<ChallengeParticipant>> =
        _selectedChallengeId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else repository.observeChallengeParticipants(id).catch { emit(emptyList()) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedChallengeTasks: StateFlow<List<ChallengeTask>> =
        _selectedChallengeId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else repository.observeChallengeTasks(id).catch { emit(emptyList()) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedChallengeCompletions: StateFlow<List<ChallengeCompletion>> =
        _selectedChallengeId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else repository.observeChallengeCompletions(id).catch { emit(emptyList()) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedChallengeEvents: StateFlow<List<ChallengeActivityEvent>> =
        _selectedChallengeId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else repository.observeChallengeEvents(id).catch { emit(emptyList()) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    fun selectChallenge(challengeId: String?) {
        _selectedChallengeId.value = challengeId
    }

    private val _groupEventAlerts = MutableSharedFlow<ChallengeActivityEvent>(extraBufferCapacity = 16)
    val groupEventAlerts: SharedFlow<ChallengeActivityEvent> = _groupEventAlerts.asSharedFlow()

    private val watchedEventJobs = mutableMapOf<String, Job>()

    /** Watches activity events for joined/created challenges so other members receive live app notifications. */
    fun syncWatchedGroupChallenges(challengeIds: Collection<String>) {
        val desired = challengeIds.toSet()
        val toRemove = watchedEventJobs.keys.filterNot { it in desired }
        toRemove.forEach { id ->
            watchedEventJobs.remove(id)?.cancel()
        }
        desired.filterNot { watchedEventJobs.containsKey(it) }.forEach { chId ->
            watchedEventJobs[chId] = viewModelScope.launch {
                var initialized = false
                val seenIds = mutableSetOf<String>()
                repository.observeChallengeEvents(chId)
                    .catch { /* Ignore offline/permission errors silently on background watcher */ }
                    .collect { events ->
                        if (!initialized) {
                            initialized = true
                            seenIds.addAll(events.map { it.id })
                        } else {
                            events.forEach { ev ->
                                if (seenIds.add(ev.id)) {
                                    _groupEventAlerts.tryEmit(ev)
                                }
                            }
                        }
                    }
            }
        }
    }

    private val _newlyCreatedChallengeId = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val newlyCreatedChallengeId: SharedFlow<String> = _newlyCreatedChallengeId.asSharedFlow()

    // ---- AI Meal Photo Scanner State ----
    private val _mealScanState = MutableStateFlow<MealScanUiState>(MealScanUiState.Idle)
    val mealScanState: StateFlow<MealScanUiState> = _mealScanState.asStateFlow()

    fun scanMealBitmap(
        bitmap: Bitmap,
        hint: String = "",
        autoLog: Boolean = false,
        dateKey: String = IronCoreRepository.todayDateKey()
    ) {
        viewModelScope.launch {
            _mealScanState.value = MealScanUiState.Scanning
            try {
                val result = aiScanner.analyzeMealPhoto(bitmap, hint)
                if (autoLog) {
                    val notes = result.items.joinToString(", ")
                    repository.addMeal(
                        dateKey = dateKey,
                        mealName = result.mealName,
                        calories = result.calories,
                        proteinG = result.proteinG,
                        carbsG = result.carbsG,
                        fatG = result.fatG,
                        fiberG = result.fiberG,
                        aiAnalyzed = true,
                        notes = notes
                    ).onSuccess { mealId ->
                        _mealScanState.value = MealScanUiState.AutoLogged(result, mealId, dateKey)
                        _events.tryEmit("Auto-logged '${result.mealName}' (${result.calories} kcal)")
                    }.onFailure { err ->
                        _mealScanState.value = MealScanUiState.Success(result)
                        _events.tryEmit("Scanned, but auto-save failed: ${err.localizedMessage ?: "error"}")
                    }
                } else {
                    _mealScanState.value = MealScanUiState.Success(result)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI meal scan timed out", e)
                _mealScanState.value = MealScanUiState.Error("Analysis timed out. Please retry with a clearer photo.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI meal scan failed", e)
                _mealScanState.value = MealScanUiState.Error(e.localizedMessage ?: "Failed to analyze meal photo.")
            }
        }
    }

    fun clearMealScan() {
        _mealScanState.value = MealScanUiState.Idle
    }

    // ---- Active Workout Session & Timer ----
    private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutState?> = _activeWorkout.asStateFlow()

    private var timerJob: Job? = null

    fun startWorkout(name: String, focusArea: FocusArea, exerciseIds: List<String>, restSeconds: Int) {
        val sets = exerciseIds.flatMap { id ->
            val ex = ExerciseCatalog.byId(id)
            val displayName = ex?.name ?: id
            val count = ex?.defaultSets ?: 3
            val target = ex?.defaultReps ?: "10"
            (1..count).map { num ->
                ActiveSetState(
                    exerciseId = id,
                    exerciseName = displayName,
                    setNumber = num,
                    targetReps = target,
                    weightKg = 40.0,
                    reps = 10,
                    done = false
                )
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
            startTimerLoop()
        } else {
            timerJob?.cancel()
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val curr = _activeWorkout.value ?: break
                if (!curr.timerRunning) break
                val nextRest = if (curr.resting && curr.restRemainingSeconds > 0) {
                    curr.restRemainingSeconds - 1
                } else {
                    0
                }
                val stillResting = curr.resting && nextRest > 0
                _activeWorkout.value = curr.copy(
                    elapsedSeconds = curr.elapsedSeconds + 1L,
                    restRemainingSeconds = nextRest,
                    resting = stillResting
                )
            }
        }
    }

    fun toggleSetDone(index: Int, startRest: Boolean = true) {
        val curr = _activeWorkout.value ?: return
        if (index !in curr.sets.indices) return
        val updated = curr.sets.toMutableList()
        val nowDone = !updated[index].done
        updated[index] = updated[index].copy(done = nowDone)
        _activeWorkout.value = curr.copy(
            sets = updated,
            resting = if (nowDone && startRest) true else curr.resting,
            restRemainingSeconds = if (nowDone && startRest) curr.restSecondsDefault else curr.restRemainingSeconds
        )
    }

    fun updateSetWeightReps(index: Int, weightKg: Double, reps: Int) {
        val curr = _activeWorkout.value ?: return
        if (index !in curr.sets.indices) return
        val updated = curr.sets.toMutableList()
        updated[index] = updated[index].copy(
            weightKg = weightKg.coerceIn(0.0, 1000.0),
            reps = reps.coerceIn(1, 500)
        )
        _activeWorkout.value = curr.copy(sets = updated)
    }

    fun adjustRest(deltaSeconds: Int) {
        val curr = _activeWorkout.value ?: return
        val next = (curr.restRemainingSeconds + deltaSeconds).coerceIn(0, 600)
        _activeWorkout.value = curr.copy(
            restRemainingSeconds = next,
            resting = next > 0
        )
    }

    fun cancelActiveWorkout() {
        timerJob?.cancel()
        _activeWorkout.value = null
    }

    fun finishActiveWorkout(notes: String, postToFeed: Boolean) {
        val curr = _activeWorkout.value ?: return
        val profile = (profileState.value as? DataUiState.Success)?.data
        val completedSets = curr.sets.filter { it.done }
        val volumeKg = completedSets.sumOf { it.weightKg * it.reps }
        val estCalories = ((curr.elapsedSeconds / 60.0) * 7.5 + completedSets.size * 8.0).toLong().coerceAtLeast(25L)

        viewModelScope.launch {
            repository.logCompletedWorkout(
                routineName = curr.routineName,
                focusArea = curr.focusArea,
                durationSeconds = curr.elapsedSeconds,
                setsCompleted = completedSets.size.toLong(),
                totalVolumeKg = volumeKg,
                caloriesBurned = estCalories,
                notes = notes,
                postToFeed = postToFeed,
                authorName = profile?.displayName ?: "Iron Athlete",
                currentStreak = profile?.streakDays ?: 0L
            ).onSuccess {
                timerJob?.cancel()
                _activeWorkout.value = null
                _events.tryEmit(if (postToFeed) "Workout saved & posted to live feed!" else "Workout saved to IronCore!")
            }.onFailure { err ->
                _events.tryEmit("Could not save workout: ${err.localizedMessage ?: "error"}")
            }
        }
    }

    // ---- Mutations ----
    fun updateProfile(
        displayName: String? = null,
        heightCm: Double? = null,
        unitSystem: String? = null,
        proUnlocked: Boolean? = null,
        reminderEnabled: Boolean? = null,
        reminderHour: Long? = null,
        reminderMinute: Long? = null
    ) {
        viewModelScope.launch {
            repository.updateProfile(
                displayName = displayName,
                heightCm = heightCm,
                unitSystem = unitSystem,
                proUnlocked = proUnlocked,
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute
            ).onSuccess {
                _events.tryEmit("Profile updated")
            }.onFailure { err ->
                _events.tryEmit("Update failed: ${err.localizedMessage ?: "error"}")
            }
        }
    }

    fun addPr(exerciseId: String, exerciseName: String, focusArea: FocusArea, value: Double, unit: String, reps: Int, notes: String) {
        viewModelScope.launch {
            repository.addPersonalRecord(exerciseId, exerciseName, focusArea, value, unit, reps, notes)
                .onSuccess { _events.tryEmit("New PR logged for $exerciseName!") }
                .onFailure { err -> _events.tryEmit("PR save failed: ${err.localizedMessage ?: "error"}") }
        }
    }

    fun deletePr(id: String) {
        viewModelScope.launch {
            repository.deletePersonalRecord(id)
                .onFailure { err -> _events.tryEmit("Delete failed: ${err.localizedMessage ?: "error"}") }
        }
    }

    fun addCustomRoutine(name: String, focusArea: FocusArea, level: DifficultyLevel, exerciseIds: List<String>, restSeconds: Int) {
        viewModelScope.launch {
            val estMins = (exerciseIds.size * 9).coerceIn(15, 120)
            repository.addRoutine(name, focusArea, level, exerciseIds, restSeconds, estMins)
                .onSuccess { _events.tryEmit("Routine '$name' created!") }
                .onFailure { err -> _events.tryEmit("Routine error: ${err.localizedMessage ?: "error"}") }
        }
    }

    fun deleteRoutine(id: String) {
        viewModelScope.launch {
            repository.deleteRoutine(id)
                .onFailure { err -> _events.tryEmit("Delete failed: ${err.localizedMessage ?: "error"}") }
        }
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
        viewModelScope.launch {
            repository.upsertTodayHealthLog(
                weightKg = weightKg,
                steps = steps,
                waterMl = waterMl,
                heartRateBpm = heartRateBpm,
                sleepHours = sleepHours,
                caloriesBurned = caloriesBurned
            ).onSuccess {
                if (!silent) _events.tryEmit("Hydration and body metrics updated")
            }.onFailure { err ->
                if (!silent) _events.tryEmit("Update failed: ${err.localizedMessage ?: "error"}")
            }
        }
    }

    fun addWaterQuick(addMl: Long) {
        val list = (healthLogsState.value as? DataUiState.Success)?.data.orEmpty()
        val today = IronCoreRepository.todayDateKey()
        val current = list.firstOrNull { it.dateKey == today } ?: list.firstOrNull()
        saveTodayHealth(
            weightKg = current?.weightKg ?: 75.0,
            steps = current?.steps ?: 0L,
            waterMl = (current?.waterMl ?: 0L) + addMl,
            heartRateBpm = current?.heartRateBpm ?: 68L,
            sleepHours = current?.sleepHours ?: 7.0,
            caloriesBurned = current?.caloriesBurned ?: 1800L
        )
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
        dateKey: String = IronCoreRepository.todayDateKey()
    ) {
        viewModelScope.launch {
            repository.addMeal(
                dateKey = dateKey,
                mealName = mealName,
                calories = calories,
                proteinG = proteinG,
                carbsG = carbsG,
                fatG = fatG,
                fiberG = fiberG,
                aiAnalyzed = aiAnalyzed,
                notes = notes
            ).onSuccess {
                _mealScanState.value = MealScanUiState.Idle
                _events.tryEmit("Meal '$mealName' logged!")
            }.onFailure { err ->
                _events.tryEmit("Meal save failed: ${err.localizedMessage ?: "error"}")
            }
        }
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
        viewModelScope.launch {
            repository.updateMeal(
                mealId = id,
                mealName = mealName,
                calories = calories,
                proteinG = proteinG,
                carbsG = carbsG,
                fatG = fatG,
                fiberG = fiberG,
                notes = notes
            ).onSuccess {
                _events.tryEmit("Meal '$mealName' updated!")
            }.onFailure { err ->
                _events.tryEmit("Update failed: ${err.localizedMessage ?: "error"}")
            }
        }
    }

    fun deleteMeal(id: String) {
        viewModelScope.launch {
            repository.deleteMeal(id)
                .onSuccess { _mealScanState.value = if ((_mealScanState.value as? MealScanUiState.AutoLogged)?.mealId == id) MealScanUiState.Idle else _mealScanState.value }
                .onFailure { err -> _events.tryEmit("Delete failed: ${err.localizedMessage ?: "error"}") }
        }
    }

    fun addProgressPhotoMeta(localFileName: String, label: String, weightKg: Double, dayNumber: Int) {
        viewModelScope.launch {
            repository.addProgressPhotoMeta(localFileName, label, weightKg, dayNumber)
                .onSuccess { _events.tryEmit("Encrypted Day-$dayNumber photo saved!") }
                .onFailure { err -> _events.tryEmit("Photo metadata error: ${err.localizedMessage ?: "error"}") }
        }
    }

    fun createPost(routineName: String, focusArea: FocusArea, caption: String) {
        val profile = (profileState.value as? DataUiState.Success)?.data
        viewModelScope.launch {
            repository.createFeedPost(
                authorName = profile?.displayName ?: "Iron Athlete",
                routineName = routineName,
                focusArea = focusArea,
                durationSeconds = 2400L,
                setsCompleted = 12L,
                totalVolumeKg = 3200.0,
                caption = caption,
                streakDays = profile?.streakDays ?: 1L
            ).onSuccess { _events.tryEmit("Posted to live feed!") }
                .onFailure { err -> _events.tryEmit("Post failed: ${err.localizedMessage ?: "error"}") }
        }
    }

    fun toggleLike(postId: String) {
        viewModelScope.launch {
            repository.toggleFeedLike(postId)
                .onFailure { err -> _events.tryEmit("Could not update fist bump: ${err.localizedMessage ?: "error"}") }
        }
    }

    fun deleteFeedPost(postId: String) {
        viewModelScope.launch {
            repository.deleteFeedPost(postId)
                .onSuccess { _events.tryEmit("Post removed") }
                .onFailure { err -> _events.tryEmit("Delete failed: ${err.localizedMessage ?: "error"}") }
        }
    }

    fun createChallenge(
        title: String,
        description: String,
        targetLabel: String,
        focusArea: FocusArea,
        durationDays: Int,
        exerciseIds: List<String> = emptyList()
    ) {
        val profile = (profileState.value as? DataUiState.Success)?.data
        viewModelScope.launch {
            repository.createChallenge(
                creatorName = profile?.displayName ?: "Iron Athlete",
                title = title,
                description = description,
                targetLabel = targetLabel,
                focusArea = focusArea,
                durationDays = durationDays,
                exerciseIds = exerciseIds
            ).onSuccess { createdId ->
                _newlyCreatedChallengeId.tryEmit(createdId)
                _selectedChallengeId.value = createdId
                _events.tryEmit("Group challenge launched from Train routine!")
            }.onFailure { err ->
                _events.tryEmit("Challenge error: ${err.localizedMessage ?: "error"}")
            }
        }
    }

    fun joinChallenge(challengeId: String, groupName: String = "Group Challenge", tasksLeftCount: Long = 0L) {
        val profile = (profileState.value as? DataUiState.Success)?.data
        viewModelScope.launch {
            repository.joinChallenge(
                challengeId = challengeId,
                displayName = profile?.displayName ?: "Iron Athlete",
                groupName = groupName,
                tasksLeftCount = tasksLeftCount
            ).onSuccess {
                _selectedChallengeId.value = challengeId
                _events.tryEmit("You joined \"$groupName\"! Group notified.")
            }.onFailure { err ->
                _events.tryEmit("Join failed: ${err.localizedMessage ?: "error"}")
            }
        }
    }

    fun updateChallenge(
        challengeId: String,
        title: String,
        description: String,
        targetLabel: String,
        focusArea: FocusArea,
        durationDays: Int
    ) {
        viewModelScope.launch {
            repository.updateChallenge(
                challengeId = challengeId,
                title = title,
                description = description,
                targetLabel = targetLabel,
                focusArea = focusArea,
                durationDays = durationDays
            ).onSuccess {
                _events.tryEmit("Group updated")
            }.onFailure { err ->
                _events.tryEmit("Update group failed: ${err.localizedMessage ?: "error"}")
            }
        }
    }

    fun deleteChallenge(challengeId: String) {
        viewModelScope.launch {
            repository.deleteChallengeCascade(challengeId)
                .onSuccess {
                    if (_selectedChallengeId.value == challengeId) {
                        _selectedChallengeId.value = null
                    }
                    _events.tryEmit("Group deleted")
                }
                .onFailure { err ->
                    _events.tryEmit("Delete group failed: ${err.localizedMessage ?: "error"}")
                }
        }
    }

    fun syncCompletedExerciseToGroups(
        exerciseId: String,
        exerciseName: String,
        candidateChallengeIds: Collection<String>,
        onSynced: (List<Pair<String, Long>>) -> Unit = {}
    ) {
        if (candidateChallengeIds.isEmpty()) return
        val profile = (profileState.value as? DataUiState.Success)?.data
        val userName = profile?.displayName ?: "Iron Athlete"
        viewModelScope.launch {
            val synced = repository.syncTrainExerciseToJoinedGroups(
                challengeIds = candidateChallengeIds,
                exerciseId = exerciseId,
                exerciseName = exerciseName,
                userName = userName
            )
            if (synced.isNotEmpty()) {
                onSynced(synced)
                _events.tryEmit("Synced \"$exerciseName\" to ${synced.size} group challenge${if (synced.size == 1) "" else "s"}!")
            }
        }
    }

    fun toggleChallengeTask(challengeId: String, groupName: String, task: ChallengeTask, markDone: Boolean) {
        val profile = (profileState.value as? DataUiState.Success)?.data
        val uid = profile?.userId.orEmpty()
        val totalTasks = selectedChallengeTasks.value.size.toLong()
        val myDoneBefore = selectedChallengeCompletions.value.count { it.userId == uid }.toLong()
        val nextDone = if (markDone) (myDoneBefore + 1L).coerceAtLeast(1L) else (myDoneBefore - 1L).coerceAtLeast(0L)
        val leftAfter = (totalTasks - nextDone).coerceAtLeast(0L)
        viewModelScope.launch {
            repository.toggleChallengeTaskCompletion(
                challengeId = challengeId,
                groupName = groupName,
                taskId = task.id,
                taskTitle = task.title,
                userName = profile?.displayName ?: "Iron Athlete",
                markDone = markDone,
                totalTasks = totalTasks,
                myCompletedBefore = myDoneBefore
            ).onSuccess {
                _events.tryEmit(
                    if (markDone) {
                        "Completed \"${task.title}\" • $leftAfter left to go! Group notified."
                    } else {
                        "Unchecked \"${task.title}\" • $leftAfter left to go."
                    }
                )
            }.onFailure { err ->
                _events.tryEmit("Update failed: ${err.localizedMessage ?: "error"}")
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        watchedEventJobs.values.forEach { it.cancel() }
        watchedEventJobs.clear()
        super.onCleared()
    }
}
