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
import com.google.android.gms.wearable.Node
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
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume

data class WearSyncEvent(
    val id: String,
    val type: String,       // "STEPS", "CYCLING", "WORKOUT", "EXERCISE", "SET", "PR", "MEAL", "HYDRATION", "TASK", "WATCH_IN"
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
    val lastWatchMetricsMs: Long = 0L,
    val statusMessage: String = "Checking Wear OS connection…",
    val recentEvents: List<WearSyncEvent> = emptyList()
)

object WearSyncPaths {
    const val DAILY_METRICS = "/ironcore/activity/daily"
    const val ACTIVE_WORKOUT = "/ironcore/activity/active_workout"
    const val COMPLETED_WORKOUT = "/ironcore/activity/workout"
    const val EXERCISE_EVENT = "/ironcore/activity/exercise"
    const val CYCLING_EVENT = "/ironcore/activity/cycling"
    const val TASK_COMPLETED = "/ironcore/activity/task_completed"

    // Instant MessageClient push path so the paired watch wakes up with real-time alert/haptics
    const val TASK_MESSAGE_PUSH = "/ironcore/event/task_completed"

    // Incoming paths written by the paired Wear OS companion app
    const val WATCH_STEPS_IN = "/ironcore/watch/steps"
    const val WATCH_HEART_RATE_IN = "/ironcore/watch/heart_rate"
    const val WATCH_SLEEP_IN = "/ironcore/watch/sleep"
    const val WATCH_CALORIES_IN = "/ironcore/watch/calories"
    const val WATCH_WORKOUT_IN = "/ironcore/watch/workout"
}

class WearOsSyncManager(
    context: Context,
    private val onWatchMetricsReceived: (
        steps: Long?,
        heartRateBpm: Long?,
        sleepHours: Double?,
        caloriesBurned: Long?
    ) -> Unit = { _, _, _, _ -> },
    private val onTaskSynced: (summary: String, delivered: Boolean, nodeName: String?) -> Unit = { _, _, _ -> }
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

    private fun isPlayServicesWearableReady(): Boolean = try {
        val code = GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(appContext)
        code == ConnectionResult.SUCCESS
    } catch (_: Exception) {
        false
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
                    WearSyncPaths.WATCH_STEPS_IN,
                    WearSyncPaths.WATCH_HEART_RATE_IN,
                    WearSyncPaths.WATCH_SLEEP_IN,
                    WearSyncPaths.WATCH_CALORIES_IN -> {
                        val watchSteps = dataMap.getLong("steps", -1L).takeIf { it >= 0L }
                        val hr = dataMap.getLong("heart_rate_bpm", -1L).takeIf { it > 0L }
                            ?: dataMap.getLong("resting_hr_bpm", -1L).takeIf { it > 0L }
                        val sleep = dataMap.getDouble("sleep_hours", -1.0).takeIf { it > 0.0 }
                        val calories = dataMap.getLong("calories_burned", -1L).takeIf { it >= 0L }
                            ?: dataMap.getLong("active_calories", -1L).takeIf { it >= 0L }
                        if (watchSteps != null || hr != null || sleep != null || calories != null) {
                            _status.value = _status.value.copy(lastWatchMetricsMs = System.currentTimeMillis())
                            onWatchMetricsReceived(watchSteps, hr, sleep, calories)
                            val parts = buildList {
                                watchSteps?.let { add("$it steps") }
                                hr?.let { add("$it bpm") }
                                sleep?.let { add("%.1fh sleep".format(it)) }
                                calories?.let { add("$it kcal") }
                            }
                            recordEvent(
                                type = "WATCH_IN",
                                summary = "From watch: ${parts.joinToString(" • ")}",
                                delivered = true
                            )
                        }
                    }
                    WearSyncPaths.WATCH_WORKOUT_IN -> {
                        val title = dataMap.getString("routine_name") ?: "Watch workout"
                        val calories = dataMap.getLong("calories_burned", -1L).takeIf { it > 0L }
                        val hr = dataMap.getLong("heart_rate_bpm", -1L).takeIf { it > 0L }
                        if (calories != null || hr != null) {
                            _status.value = _status.value.copy(lastWatchMetricsMs = System.currentTimeMillis())
                            onWatchMetricsReceived(null, hr, null, calories)
                        }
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
        val payload = JSONObject()
            .put("type", "WORKOUT")
            .put("title", log.routineName)
            .put("detail", "${log.setsCompleted} sets • ${log.caloriesBurned} kcal")
            .put("workout_id", log.id)
            .put("duration_seconds", log.durationSeconds)
            .put("sets_completed", log.setsCompleted)
            .put("total_volume_kg", log.totalVolumeKg)
            .put("calories_burned", log.caloriesBurned)
            .put("timestamp_ms", now)
            .toString()
        pushDataMap(
            path = WearSyncPaths.COMPLETED_WORKOUT,
            eventType = "WORKOUT",
            summary = "Workout: ${log.routineName} • ${log.setsCompleted} sets • ${log.caloriesBurned} kcal",
            pushMessage = true,
            messagePayload = payload,
            notifyCallback = true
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
        val type = if (isCycling) "CYCLING" else "EXERCISE"
        val payload = JSONObject()
            .put("type", type)
            .put("title", exerciseName)
            .put("detail", "$setsCompleted sets ($repsLabel)")
            .put("exercise_id", exerciseId)
            .put("category", category)
            .put("focus_area", focusArea)
            .put("sets_completed", setsCompleted)
            .put("reps_label", repsLabel)
            .put("is_cycling", isCycling)
            .put("timestamp_ms", now)
            .toString()
        pushDataMap(
            path = if (isCycling) WearSyncPaths.CYCLING_EVENT else WearSyncPaths.EXERCISE_EVENT,
            eventType = type,
            summary = "$exerciseName • $setsCompleted sets ($repsLabel)",
            pushMessage = true,
            messagePayload = payload,
            notifyCallback = true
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
        val summary = "Cycling: %.1f km • %d min • %d kcal".format(distanceKm, durationMinutes, caloriesBurned)
        val payload = JSONObject()
            .put("type", "CYCLING")
            .put("title", "Cycling Session")
            .put("detail", "%.1f km • %d min • %d kcal".format(distanceKm, durationMinutes, caloriesBurned))
            .put("distance_km", distanceKm)
            .put("duration_minutes", durationMinutes)
            .put("avg_heart_rate_bpm", avgHeartRate)
            .put("calories_burned", caloriesBurned)
            .put("timestamp_ms", now)
            .toString()
        pushDataMap(
            path = WearSyncPaths.CYCLING_EVENT,
            eventType = "CYCLING",
            summary = summary,
            pushMessage = true,
            messagePayload = payload,
            notifyCallback = true
        ) {
            putString("activity_type", "CYCLING")
            putDouble("distance_km", distanceKm)
            putInt("duration_minutes", durationMinutes)
            putLong("avg_heart_rate_bpm", avgHeartRate)
            putLong("calories_burned", caloriesBurned)
            putLong("timestamp_ms", now)
        }
    }

    /**
     * Automatically syncs ANY completed task (set, PR, meal, hydration, challenge, routine, post, check-in)
     * to the paired watch using BOTH an urgent Wear OS DataClient item (survives reconnects) and an
     * instant MessageClient push so the connected watch receives real-time feedback immediately.
     */
    fun syncTaskCompleted(
        taskType: String,
        title: String,
        detail: String,
        watchId: String,
        timestampMs: Long = System.currentTimeMillis(),
        notifyCallback: Boolean = true
    ) {
        val cleanType = taskType.uppercase(Locale.US)
        val summary = if (detail.isNotBlank()) "$title • $detail" else title
        val payload = JSONObject()
            .put("type", cleanType)
            .put("title", title)
            .put("detail", detail)
            .put("watch_profile", watchId)
            .put("timestamp_ms", timestampMs)
            .toString()
        pushDataMap(
            path = WearSyncPaths.TASK_COMPLETED,
            eventType = cleanType,
            summary = summary,
            pushMessage = true,
            messagePayload = payload,
            notifyCallback = notifyCallback
        ) {
            putString("task_type", cleanType)
            putString("title", title)
            putString("detail", detail)
            putString("watch_profile", watchId)
            putLong("timestamp_ms", timestampMs)
        }
    }

    private suspend fun pushInstantMessage(
        path: String,
        jsonPayload: String,
        nodes: List<Node>
    ): Int {
        if (nodes.isEmpty()) return 0
        val bytes = jsonPayload.toByteArray(Charsets.UTF_8)
        val messageClient = try {
            Wearable.getMessageClient(appContext)
        } catch (e: Exception) {
            Log.w(TAG, "Wearable MessageClient unavailable", e)
            return 0
        }
        var deliveredCount = 0
        for (node in nodes) {
            try {
                val res = messageClient.sendMessage(node.id, path, bytes).awaitResult()
                if (res != null) deliveredCount++
            } catch (e: Exception) {
                Log.w(TAG, "Instant message push failed for node ${node.displayName}", e)
            }
        }
        return deliveredCount
    }

    private fun pushDataMap(
        path: String,
        eventType: String,
        summary: String,
        pushMessage: Boolean = false,
        messagePayload: String? = null,
        notifyCallback: Boolean = false,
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
                    Wearable.getNodeClient(appContext).connectedNodes.awaitResult().orEmpty()
                } catch (_: Exception) {
                    emptyList()
                }
                val names = nodes.map { it.displayName }

                var messageDeliveredCount = 0
                if (pushMessage && messagePayload != null && nodes.isNotEmpty()) {
                    messageDeliveredCount = pushInstantMessage(
                        path = WearSyncPaths.TASK_MESSAGE_PUSH,
                        jsonPayload = messagePayload,
                        nodes = nodes
                    )
                }

                val delivered = (putResult != null && names.isNotEmpty()) || messageDeliveredCount > 0
                val now = System.currentTimeMillis()
                val nodeLabel = names.joinToString(", ").takeIf { it.isNotBlank() }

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
                        "Auto-synced to ${nodeLabel ?: "paired watch"} at ${formatTime(now)}"
                    } else {
                        "Queued on Wear Data Layer at ${formatTime(now)} — auto-delivers when watch connects"
                    }
                )
                if (notifyCallback) {
                    withContext(Dispatchers.Main.immediate) {
                        onTaskSynced(summary, delivered, nodeLabel)
                    }
                }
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
