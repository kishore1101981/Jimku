package com.example.data

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.ui.viewmodel.ActiveWorkoutState
import com.example.widget.JimkuNothingCompactWidgetProvider
import com.example.widget.JimkuNothingDashboardWidgetProvider
import java.util.Calendar
import kotlin.math.roundToLong

enum class NothingWidgetThemeStyle(val wireName: String, val label: String) {
    NOTHING_OBSIDIAN("nothing_obsidian", "Nothing Obsidian"),
    NOTHING_CERAMIC("nothing_ceramic", "Nothing Ceramic"),
    COLOR_OS_GLASS("color_os_glass", "Frosted Glass");

    companion object {
        fun fromWire(raw: String?): NothingWidgetThemeStyle =
            entries.firstOrNull { it.wireName == raw } ?: NOTHING_OBSIDIAN
    }
}

enum class PinWidgetOutcome {
    REQUESTED,
    UNSUPPORTED_LAUNCHER,
    SDK_TOO_OLD
}

data class NothingWidgetSnapshot(
    val dailyWorkoutsCount: Int = 0,
    val dailySetsCount: Int = 0,
    val dailyCaloriesBurned: Long = 0L,
    val weeklyDayDots: List<Int> = List(7) { 0 }, // Mon..Sun, each 0..3 intensity dots
    val todayDayIndex: Int = 0, // 0=Mon..6=Sun
    val weeklyWorkoutsCount: Int = 0,
    val weeklyVolumeKg: Long = 0L,
    val challengeTitle: String = "No Group Joined",
    val challengeDoneCount: Int = 0,
    val challengeTotalCount: Int = 0,
    val challengeDaysLeft: Long = 0L,
    val currentWorkoutTitle: String = "Full Body Starter",
    val isWorkoutActive: Boolean = false,
    val currentWorkoutDoneSets: Int = 0,
    val currentWorkoutTotalSets: Int = 0,
    val quickRoutineId: String = "r_full",
    val quickRoutineName: String = "Full Body",
    val heartRateBpm: Long = 0L,
    val stepsToday: Long = 0L,
    val stepGoal: Long = 8000L,
    val style: NothingWidgetThemeStyle = NothingWidgetThemeStyle.NOTHING_OBSIDIAN,
    val showSensors: Boolean = true,
    val updatedAtMs: Long = 0L
)

object NothingWidgetBridge {
    private const val PREFS_NAME = "jimku_nothing_widget_prefs"
    const val EXTRA_WIDGET_ACTION = "com.example.extra.WIDGET_ACTION"
    const val EXTRA_WIDGET_ROUTINE_ID = "com.example.extra.WIDGET_ROUTINE_ID"
    const val ACTION_START_WORKOUT = "start_workout"
    const val ACTION_OPEN_CHALLENGES = "open_challenges"
    const val ACTION_OPEN_HOME = "open_home"

    private const val KEY_DAILY_WORKOUTS = "daily_workouts"
    private const val KEY_DAILY_SETS = "daily_sets"
    private const val KEY_DAILY_CAL = "daily_cal"
    private const val KEY_WEEKLY_DOTS = "weekly_dots"
    private const val KEY_TODAY_IDX = "today_idx"
    private const val KEY_WEEKLY_WORKOUTS = "weekly_workouts"
    private const val KEY_WEEKLY_VOLUME = "weekly_volume"
    private const val KEY_CHALLENGE_TITLE = "challenge_title"
    private const val KEY_CHALLENGE_DONE = "challenge_done"
    private const val KEY_CHALLENGE_TOTAL = "challenge_total"
    private const val KEY_CHALLENGE_DAYS = "challenge_days"
    private const val KEY_CURRENT_TITLE = "current_title"
    private const val KEY_WORKOUT_ACTIVE = "workout_active"
    private const val KEY_ACTIVE_DONE_SETS = "active_done_sets"
    private const val KEY_ACTIVE_TOTAL_SETS = "active_total_sets"
    private const val KEY_QUICK_ROUTINE_ID = "quick_routine_id"
    private const val KEY_QUICK_ROUTINE_NAME = "quick_routine_name"
    private const val KEY_HR_BPM = "hr_bpm"
    private const val KEY_STEPS_TODAY = "steps_today"
    private const val KEY_STEP_GOAL = "step_goal"
    private const val KEY_STYLE = "widget_style"
    private const val KEY_SHOW_SENSORS = "show_sensors"
    private const val KEY_UPDATED_MS = "updated_ms"

    fun loadSnapshot(context: Context): NothingWidgetSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawDots = prefs.getString(KEY_WEEKLY_DOTS, "0,0,0,0,0,0,0").orEmpty()
        val dots = rawDots.split(",").mapNotNull { it.toIntOrNull()?.coerceIn(0, 3) }
            .let { parsed -> if (parsed.size == 7) parsed else List(7) { 0 } }
        return NothingWidgetSnapshot(
            dailyWorkoutsCount = prefs.getInt(KEY_DAILY_WORKOUTS, 0),
            dailySetsCount = prefs.getInt(KEY_DAILY_SETS, 0),
            dailyCaloriesBurned = prefs.getLong(KEY_DAILY_CAL, 0L),
            weeklyDayDots = dots,
            todayDayIndex = prefs.getInt(KEY_TODAY_IDX, currentMondayZeroDayIndex()).coerceIn(0, 6),
            weeklyWorkoutsCount = prefs.getInt(KEY_WEEKLY_WORKOUTS, 0),
            weeklyVolumeKg = prefs.getLong(KEY_WEEKLY_VOLUME, 0L),
            challengeTitle = prefs.getString(KEY_CHALLENGE_TITLE, "Group Challenge") ?: "Group Challenge",
            challengeDoneCount = prefs.getInt(KEY_CHALLENGE_DONE, 0),
            challengeTotalCount = prefs.getInt(KEY_CHALLENGE_TOTAL, 0),
            challengeDaysLeft = prefs.getLong(KEY_CHALLENGE_DAYS, 0L),
            currentWorkoutTitle = prefs.getString(KEY_CURRENT_TITLE, "Full Body Starter") ?: "Full Body Starter",
            isWorkoutActive = prefs.getBoolean(KEY_WORKOUT_ACTIVE, false),
            currentWorkoutDoneSets = prefs.getInt(KEY_ACTIVE_DONE_SETS, 0),
            currentWorkoutTotalSets = prefs.getInt(KEY_ACTIVE_TOTAL_SETS, 0),
            quickRoutineId = prefs.getString(KEY_QUICK_ROUTINE_ID, "r_full") ?: "r_full",
            quickRoutineName = prefs.getString(KEY_QUICK_ROUTINE_NAME, "Full Body") ?: "Full Body",
            heartRateBpm = prefs.getLong(KEY_HR_BPM, 0L),
            stepsToday = prefs.getLong(KEY_STEPS_TODAY, 0L),
            stepGoal = prefs.getLong(KEY_STEP_GOAL, 8000L),
            style = NothingWidgetThemeStyle.fromWire(prefs.getString(KEY_STYLE, null)),
            showSensors = prefs.getBoolean(KEY_SHOW_SENSORS, true),
            updatedAtMs = prefs.getLong(KEY_UPDATED_MS, 0L)
        )
    }

    fun saveSnapshotFromState(
        context: Context,
        workoutLogs: List<WorkoutLog>,
        activeWorkout: ActiveWorkoutState?,
        healthLogs: List<HealthDailyLog>,
        challenges: List<Challenge>,
        selectedChallengeId: String?,
        selectedTasks: List<ChallengeTask>,
        selectedCompletions: List<ChallengeCompletion>,
        routines: List<WorkoutRoutine>,
        currentUserId: String
    ) {
        val appCtx = context.applicationContext
        val prev = loadSnapshot(appCtx)
        val cal = Calendar.getInstance()
        val todayDayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val todayYear = cal.get(Calendar.YEAR)
        val todayIdx = currentMondayZeroDayIndex(cal)

        // Monday start of current week
        val mondayCal = (cal.clone() as Calendar).apply {
            val offsetFromMon = todayIdx
            add(Calendar.DAY_OF_YEAR, -offsetFromMon)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val mondayMs = mondayCal.timeInMillis

        val dayVolumes = DoubleArray(7)
        val dayCounts = IntArray(7)
        var dailyWorkouts = 0
        var dailySets = 0
        var dailyCal = 0L
        var weeklyWorkouts = 0
        var weeklyVolume = 0.0

        val tmpCal = Calendar.getInstance()
        workoutLogs.forEach { log ->
            val ts = log.createdAt?.toDate()?.time ?: return@forEach
            tmpCal.timeInMillis = ts
            if (tmpCal.get(Calendar.YEAR) == todayYear && tmpCal.get(Calendar.DAY_OF_YEAR) == todayDayOfYear) {
                dailyWorkouts++
                dailySets += log.setsCompleted.toInt()
                dailyCal += log.caloriesBurned
            }
            if (ts >= mondayMs) {
                weeklyWorkouts++
                weeklyVolume += log.totalVolumeKg
                val idx = currentMondayZeroDayIndex(tmpCal)
                dayVolumes[idx] += log.totalVolumeKg
                dayCounts[idx]++
            }
        }

        val maxVol = dayVolumes.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
        val weeklyDots = (0..6).map { idx ->
            when {
                dayCounts[idx] == 0 && !(idx == todayIdx && activeWorkout != null) -> 0
                idx == todayIdx && activeWorkout != null && dayCounts[idx] == 0 -> 1
                dayVolumes[idx] >= maxVol * 0.66 || dayCounts[idx] >= 2 -> 3
                dayVolumes[idx] >= maxVol * 0.30 -> 2
                else -> 1
            }
        }

        val todayKey = IronCoreRepository.todayDateKey()
        val todayHealth = healthLogs.firstOrNull { it.dateKey == todayKey } ?: healthLogs.firstOrNull()
        val steps = maxOf(todayHealth?.steps ?: 0L, prev.stepsToday)
        val hr = (todayHealth?.heartRateBpm ?: 0L).let { if (it > 0L) it else prev.heartRateBpm }
        if (dailyCal == 0L) {
            dailyCal = todayHealth?.caloriesBurned ?: 0L
        }

        // Challenge progress
        val primaryChallenge = challenges.firstOrNull { it.id == selectedChallengeId }
            ?: challenges.firstOrNull { it.userId == currentUserId }
            ?: challenges.firstOrNull()
        val totalTasks = if (primaryChallenge != null && primaryChallenge.id == selectedChallengeId) {
            selectedTasks.size
        } else 0
        val doneTasks = if (primaryChallenge != null && primaryChallenge.id == selectedChallengeId) {
            selectedCompletions.count { it.userId == currentUserId || currentUserId.isBlank() }
        } else 0
        val daysLeft = primaryChallenge?.let { ch ->
            val startMs = ch.createdAt?.toDate()?.time ?: System.currentTimeMillis()
            val elapsed = ((System.currentTimeMillis() - startMs).coerceAtLeast(0L) / 86_400_000L)
            (ch.durationDays - elapsed).coerceAtLeast(0L)
        } ?: 0L

        val preferredId = prev.quickRoutineId
        val matchedCustom = routines.firstOrNull { it.id == preferredId }
        val matchedStarter = ExerciseCatalog.starterRoutines.firstOrNull { it.id == preferredId }
            ?: ExerciseCatalog.starterRoutines.first()
        val quickId = matchedCustom?.id ?: matchedStarter.id
        val quickName = matchedCustom?.name ?: matchedStarter.name

        val activeDone = activeWorkout?.sets?.count { it.done } ?: 0
        val activeTotal = activeWorkout?.sets?.size ?: 0
        val currentTitle = activeWorkout?.routineName ?: quickName

        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_DAILY_WORKOUTS, dailyWorkouts)
            .putInt(KEY_DAILY_SETS, dailySets + activeDone)
            .putLong(KEY_DAILY_CAL, dailyCal)
            .putString(KEY_WEEKLY_DOTS, weeklyDots.joinToString(","))
            .putInt(KEY_TODAY_IDX, todayIdx)
            .putInt(KEY_WEEKLY_WORKOUTS, weeklyWorkouts)
            .putLong(KEY_WEEKLY_VOLUME, weeklyVolume.roundToLong())
            .putString(KEY_CHALLENGE_TITLE, primaryChallenge?.title ?: "Group Challenge")
            .putInt(KEY_CHALLENGE_DONE, doneTasks)
            .putInt(KEY_CHALLENGE_TOTAL, totalTasks)
            .putLong(KEY_CHALLENGE_DAYS, daysLeft)
            .putString(KEY_CURRENT_TITLE, currentTitle)
            .putBoolean(KEY_WORKOUT_ACTIVE, activeWorkout != null)
            .putInt(KEY_ACTIVE_DONE_SETS, activeDone)
            .putInt(KEY_ACTIVE_TOTAL_SETS, activeTotal)
            .putString(KEY_QUICK_ROUTINE_ID, quickId)
            .putString(KEY_QUICK_ROUTINE_NAME, quickName)
            .putLong(KEY_HR_BPM, hr)
            .putLong(KEY_STEPS_TODAY, steps)
            .putLong(KEY_UPDATED_MS, System.currentTimeMillis())
            .apply()

        updateAllWidgets(appCtx)
    }

    fun updateSensors(context: Context, steps: Long, heartRateBpm: Long) {
        val appCtx = context.applicationContext
        val prev = loadSnapshot(appCtx)
        val nextSteps = if (steps > 0L) steps else prev.stepsToday
        val nextHr = if (heartRateBpm > 0L) heartRateBpm else prev.heartRateBpm
        if (nextSteps == prev.stepsToday && nextHr == prev.heartRateBpm) return
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_STEPS_TODAY, nextSteps)
            .putLong(KEY_HR_BPM, nextHr)
            .putLong(KEY_UPDATED_MS, System.currentTimeMillis())
            .apply()
        updateAllWidgets(appCtx)
    }

    fun saveWidgetPreferences(
        context: Context,
        style: NothingWidgetThemeStyle,
        showSensors: Boolean,
        preferredRoutineId: String,
        preferredRoutineName: String
    ) {
        val appCtx = context.applicationContext
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_STYLE, style.wireName)
            .putBoolean(KEY_SHOW_SENSORS, showSensors)
            .putString(KEY_QUICK_ROUTINE_ID, preferredRoutineId)
            .putString(KEY_QUICK_ROUTINE_NAME, preferredRoutineName)
            .putLong(KEY_UPDATED_MS, System.currentTimeMillis())
            .apply()
        updateAllWidgets(appCtx)
    }

    fun updateAllWidgets(context: Context) {
        val appCtx = context.applicationContext
        try {
            JimkuNothingDashboardWidgetProvider.updateAll(appCtx)
            JimkuNothingCompactWidgetProvider.updateAll(appCtx)
        } catch (_: Exception) {
            // Safe when running outside full launcher context (e.g. unit test)
        }
    }

    fun requestPinNothingWidget(context: Context, isCompact: Boolean): PinWidgetOutcome {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return PinWidgetOutcome.SDK_TOO_OLD
        }
        val appCtx = context.applicationContext
        val mgr = AppWidgetManager.getInstance(appCtx)
        if (!mgr.isRequestPinAppWidgetSupported) {
            return PinWidgetOutcome.UNSUPPORTED_LAUNCHER
        }
        val provider = ComponentName(
            appCtx,
            if (isCompact) JimkuNothingCompactWidgetProvider::class.java
            else JimkuNothingDashboardWidgetProvider::class.java
        )
        val callbackIntent = Intent(appCtx, Class.forName("${appCtx.packageName}.MainActivity")).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val successCallback = PendingIntent.getActivity(
            appCtx,
            if (isCompact) 7102 else 7101,
            callbackIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val ok = mgr.requestPinAppWidget(provider, null, successCallback)
        return if (ok) PinWidgetOutcome.REQUESTED else PinWidgetOutcome.UNSUPPORTED_LAUNCHER
    }

    private fun currentMondayZeroDayIndex(cal: Calendar = Calendar.getInstance()): Int =
        when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
}
