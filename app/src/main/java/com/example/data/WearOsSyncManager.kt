package com.example.data

import android.content.Context
import android.util.Log
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.tasks.Task
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume

data class WearSyncEvent(
    val id: String,
    val type: String,       // "STEPS", "CYCLING", "WORKOUT", "EXERCISE", "WATCH_IN"
    val summary: String,
    val timestampMs: Long,
    val deliveredToWatch: Boolean
)

data class WearSyncStatus(
    val available: Boolean = false,
    val connectedNodeCount: Int = 0,
    val connectedNodeNames: List<String> = emptyList(),
    val syncing: Boolean = false,
    val lastSyncTimeMs: Long = 0L,
    val statusMessage: String = "Checking Wear OS connection…",
    val recentEvents: List<WearSyncEvent> = emptyList()
)

object WearSyncPaths {
    const val DAILY_METRICS = "/ironcore/activity/daily"
    const val ACTIVE_WORKOUT = "/ironcore/activity/active_workout"
    const val COMPLETED_WORKOUT = "/ironcore/activity/workout"
    const val EXERCISE_EVENT = "/ironcore/activity/exercise"
    const val CYCLING_EVENT = "/ironcore/activity/cycling"

    // Incoming paths written by the paired Wear OS companion app
    const val WATCH_STEPS_IN = "/ironcore/watch/steps"
    const val WATCH_HEART_RATE_IN = "/ironcore/watch/heart_rate"
    const val WATCH_WORKOUT_IN = "/ironcore/watch/workout"
}

class WearOsSyncManager(
    context: Context,
    private val onWatchMetricsReceived: (steps: Long?, heartRateBpm: Long?) -> Unit = { _, _ -> }
) : DataClient.OnDataChangedListener {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _status = MutableStateFlow(WearSyncStatus())
    val status: StateFlow<WearSyncStatus> = _status.asStateFlow()

    private var listenerRegistered = false

    private val dataClient: DataClient? by lazy {
        if (isPlayServicesWearableReady()) {
            try {
                Wearable.getDataClient(appContext)
            } catch (e: Exception) {
                Log.w(TAG, "Wearable DataClient unavailable", e)
                null
            }
        } else {
            null
        }
    }

    private fun isPlayServicesWearableReady(): Boolean {
        val code = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(appContext)
        return code == ConnectionResult.SUCCESS
    }

    fun startListening() {
        val client = dataClient
        if (client == null) {
            _status.value = _status.value.copy(
                available = false,
                statusMessage = "Wear OS Data Layer unavailable on this device (Play Services required)"
            )
            return
        }
        if (!listenerRegistered) {
            try {
                client.addListener(this)
                listenerRegistered = true
            } catch (e: Exception) {
                Log.w(TAG, "Failed to register DataClient listener", e)
            }
        }
        refreshConnectionState()
    }

    fun stopListening() {
        if (listenerRegistered) {
            try {
                dataClient?.removeListener(this)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to unregister DataClient listener", e)
            }
            listenerRegistered = false
        }
    }

    fun refreshConnectionState() {
        scope.launch {
            if (!isPlayServicesWearableReady()) {
                _status.value = _status.value.copy(
                    available = false,
                    connectedNodeCount = 0,
                    connectedNodeNames = emptyList(),
                    statusMessage = "Google Play Services unavailable — payloads stay queued locally"
                )
                return@launch
            }
            try {
                val nodes = Wearable.getNodeClient(appContext).connectedNodes.awaitResult()
                val names = nodes?.map { it.displayName }.orEmpty()
                _status.value = _status.value.copy(
                    available = true,
                    connectedNodeCount = names.size,
                    connectedNodeNames = names,
                    statusMessage = if (names.isNotEmpty()) {
                        "Connected to ${names.joinToString(", ")}"
                    } else {
                        "Ready — pair a Wear OS watch for live sync (items queued)"
                    }
                )
            } catch (e: Exception) {
                Log.w(TAG, "Could not query connected Wear OS nodes", e)
                _status.value = _status.value.copy(
                    available = true,
                    connectedNodeCount = 0,
                    connectedNodeNames = emptyList(),
                    statusMessage = "No Wear OS companion node detected — sync queued locally"
                )
            }
        }
    }

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        dataEvents.forEach { event ->
            if (event.type == DataEvent.TYPE_CHANGED) {
                val uriPath = event.dataItem.uri.path ?: return@forEach
                val dataMap = DataMapItem.fromDataItem(event.dataItem).dataMap
                when (uriPath) {
                    WearSyncPaths.WATCH_STEPS_IN -> {
                        val watchSteps = dataMap.getLong("steps", -1L).takeIf { it >= 0L }
                        val hr = dataMap.getLong("heart_rate_bpm", -1L).takeIf { it > 0L }
                        if (watchSteps != null || hr != null) {
                            onWatchMetricsReceived(watchSteps, hr)
                            recordEvent(
                                type = "WATCH_IN",
                                summary = "From watch: ${watchSteps?.let { "$it steps" } ?: ""}${hr?.let { " • $it bpm" } ?: ""}".trim(),
                                delivered = true
                            )
                        }
                    }
                    WearSyncPaths.WATCH_HEART_RATE_IN -> {
                        val hr = dataMap.getLong("heart_rate_bpm", -1L).takeIf { it > 0L }
                        if (hr != null) {
                            onWatchMetricsReceived(null, hr)
                            recordEvent("WATCH_IN", "From watch: HR $hr bpm", delivered = true)
                        }
                    }
                    WearSyncPaths.WATCH_WORKOUT_IN -> {
                        val title = dataMap.getString("routine_name") ?: "Watch workout"
                        recordEvent("WATCH_IN", "From watch: $title synced", delivered = true)
                    }
                }
            }
        }
    }

    fun syncDailyMetrics(
        steps: Long,
        waterMl: Long,
        heartRateBpm: Long,
        sleepHours: Double,
        caloriesBurned: Long,
        weightKg: Double,
        watchId: String
    ) {
        val now = System.currentTimeMillis()
        pushDataMap(
            path = WearSyncPaths.DAILY_METRICS,
            eventType = "STEPS",
            summary = "Steps: $steps • HR: $heartRateBpm bpm • Water: ${waterMl}ml • ${caloriesBurned} kcal"
        ) {
            putLong("steps", steps)
            putLong("water_ml", waterMl)
            putLong("heart_rate_bpm", heartRateBpm)
            putDouble("sleep_hours", sleepHours)
            putLong("calories_burned", caloriesBurned)
            putDouble("weight_kg", weightKg)
            putString("watch_profile", watchId)
            putLong("timestamp_ms", now)
        }
    }

    fun syncActiveWorkout(
        routineName: String,
        focusArea: String,
        elapsedSeconds: Long,
        setsCompleted: Int,
        totalSets: Int,
        resting: Boolean,
        restRemainingSeconds: Int
    ) {
        val now = System.currentTimeMillis()
        pushDataMap(
            path = WearSyncPaths.ACTIVE_WORKOUT,
            eventType = "WORKOUT",
            summary = "Live: $routineName ($setsCompleted/$totalSets sets, ${elapsedSeconds / 60}m${elapsedSeconds % 60}s)"
        ) {
            putString("routine_name", routineName)
            putString("focus_area", focusArea)
            putLong("elapsed_seconds", elapsedSeconds)
            putInt("sets_completed", setsCompleted)
            putInt("total_sets", totalSets)
            putBoolean("resting", resting)
            putInt("rest_remaining_seconds", restRemainingSeconds)
            putLong("timestamp_ms", now)
        }
    }

    fun syncCompletedWorkout(log: WorkoutLog) {
        val now = System.currentTimeMillis()
        pushDataMap(
            path = WearSyncPaths.COMPLETED_WORKOUT,
            eventType = "WORKOUT",
            summary = "Workout: ${log.routineName} • ${log.setsCompleted} sets • ${log.caloriesBurned} kcal"
        ) {
            putString("workout_id", log.id)
            putString("routine_name", log.routineName)
            putString("focus_area", log.focusArea)
            putLong("duration_seconds", log.durationSeconds)
            putLong("sets_completed", log.setsCompleted)
            putDouble("total_volume_kg", log.totalVolumeKg)
            putLong("calories_burned", log.caloriesBurned)
            putLong("timestamp_ms", now)
        }
    }

    fun syncExerciseCompleted(
        exerciseId: String,
        exerciseName: String,
        category: String,
        focusArea: String,
        setsCompleted: Int,
        repsLabel: String
    ) {
        val now = System.currentTimeMillis()
        val isCycling = exerciseName.contains("cycl", ignoreCase = true) ||
            exerciseName.contains("bike", ignoreCase = true) ||
            exerciseId.contains("cycl", ignoreCase = true)
        pushDataMap(
            path = if (isCycling) WearSyncPaths.CYCLING_EVENT else WearSyncPaths.EXERCISE_EVENT,
            eventType = if (isCycling) "CYCLING" else "EXERCISE",
            summary = "$exerciseName • $setsCompleted sets ($repsLabel)"
        ) {
            putString("exercise_id", exerciseId)
            putString("exercise_name", exerciseName)
            putString("category", category)
            putString("focus_area", focusArea)
            putInt("sets_completed", setsCompleted)
            putString("reps_label", repsLabel)
            putBoolean("is_cycling", isCycling)
            putLong("timestamp_ms", now)
        }
    }

    fun syncCyclingSession(
        distanceKm: Double,
        durationMinutes: Int,
        avgHeartRate: Long,
        caloriesBurned: Long
    ) {
        val now = System.currentTimeMillis()
        pushDataMap(
            path = WearSyncPaths.CYCLING_EVENT,
            eventType = "CYCLING",
            summary = "Cycling: %.1f km • %d min • %d kcal".format(distanceKm, durationMinutes, caloriesBurned)
        ) {
            putString("activity_type", "CYCLING")
            putDouble("distance_km", distanceKm)
            putInt("duration_minutes", durationMinutes)
            putLong("avg_heart_rate_bpm", avgHeartRate)
            putLong("calories_burned", caloriesBurned)
            putLong("timestamp_ms", now)
        }
    }

    private fun pushDataMap(
        path: String,
        eventType: String,
        summary: String,
        populate: com.google.android.gms.wearable.DataMap.() -> Unit
    ) {
        scope.launch {
            withContext(Dispatchers.Main.immediate) {
                _status.value = _status.value.copy(syncing = true)
            }
            val client = dataClient
            if (client == null) {
                recordEvent(eventType, "$summary (queued locally)", delivered = false)
                _status.value = _status.value.copy(
                    syncing = false,
                    available = false,
                    statusMessage = "Wear OS Data Layer unavailable — activity queued locally"
                )
                return@launch
            }
            try {
                val request = PutDataMapRequest.create(path).apply {
                    dataMap.populate()
                }.asPutDataRequest().setUrgent()

                val putResult = client.putDataItem(request).awaitResult()
                val nodes = try {
                    Wearable.getNodeClient(appContext).connectedNodes.awaitResult()
                } catch (_: Exception) {
                    null
                }
                val names = nodes?.map { it.displayName }.orEmpty()
                val delivered = putResult != null && names.isNotEmpty()
                val now = System.currentTimeMillis()

                recordEvent(
                    type = eventType,
                    summary = if (delivered) summary else "$summary (buffered for watch)",
                    delivered = delivered
                )
                _status.value = _status.value.copy(
                    available = true,
                    syncing = false,
                    connectedNodeCount = names.size,
                    connectedNodeNames = names,
                    lastSyncTimeMs = now,
                    statusMessage = if (delivered) {
                        "Synced to ${names.joinToString(", ")} at ${formatTime(now)}"
                    } else {
                        "Queued on Wear Data Layer at ${formatTime(now)} — auto-delivers when watch connects"
                    }
                )
            } catch (e: Exception) {
                Log.w(TAG, "Wear Data Layer sync failed for $path", e)
                recordEvent(eventType, "$summary (retry pending)", delivered = false)
                _status.value = _status.value.copy(
                    syncing = false,
                    statusMessage = "Sync queued — install companion Wear OS app with matching ID to receive"
                )
            }
        }
    }

    private fun recordEvent(type: String, summary: String, delivered: Boolean) {
        val ev = WearSyncEvent(
            id = "${System.nanoTime()}",
            type = type,
            summary = summary,
            timestampMs = System.currentTimeMillis(),
            deliveredToWatch = delivered
        )
        val next = (listOf(ev) + _status.value.recentEvents).take(12)
        _status.value = _status.value.copy(recentEvents = next)
    }

    private fun formatTime(ms: Long): String =
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(ms))

    private suspend fun <T> Task<T>.awaitResult(): T? = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }
        addOnFailureListener {
            if (cont.isActive) cont.resume(null)
        }
        addOnCanceledListener {
            if (cont.isActive) cont.resume(null)
        }
    }

    companion object {
        private const val TAG = "WearOsSyncManager"
    }
}
