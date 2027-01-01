package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class FocusArea(val label: String, val wireName: String) {
    FULL_BODY("Full Body", "FULL_BODY"),
    CHEST("Chest", "CHEST"),
    BACK("Back", "BACK"),
    SHOULDERS("Shoulders", "SHOULDERS"),
    ARMS("Arms", "ARMS"),
    LEGS("Legs & Glutes", "LEGS"),
    ABS("Core & Abs", "ABS"),
    CARDIO("Cardio", "CARDIO");

    companion object {
        fun fromWire(raw: String?): FocusArea =
            entries.firstOrNull { it.wireName == raw } ?: FULL_BODY
    }
}

enum class DifficultyLevel(val label: String, val wireName: String) {
    BEGINNER("Beginner", "BEGINNER"),
    INTERMEDIATE("Intermediate", "INTERMEDIATE"),
    ADVANCED("Advanced", "ADVANCED");

    companion object {
        fun fromWire(raw: String?): DifficultyLevel =
            entries.firstOrNull { it.wireName == raw } ?: BEGINNER
    }
}

enum class ExerciseCategory(val label: String) {
    WEIGHTLIFTING("Strength"),
    CARDIO("Cardio"),
    BODYWEIGHT("Bodyweight")
}

enum class StickFigureAnim {
    BENCH_PRESS,
    CHEST_PRESS_ALT,
    PUSH_UP,
    SQUAT,
    SQUAT_ALT,
    DEADLIFT,
    OVERHEAD_PRESS,
    ARNOLD_PRESS,
    PULL_UP,
    LAT_PULLDOWN,
    ROW,
    CURL,
    HAMMER_CURL,
    TRICEP_EXTENSION,
    PLANK,
    CRUNCH,
    LEG_RAISE,
    LUNGE,
    LUNGE_ALT,
    BURPEE,
    JUMPING_JACK,
    SPRINT,
    TREADMILL,
    JUMP_ROPE,
    KETTLEBELL_SWING,
    DIP
}

data class Exercise(
    val id: String,
    val name: String,
    val focusArea: FocusArea,
    val level: DifficultyLevel,
    val category: ExerciseCategory,
    val anim: StickFigureAnim,
    val equipment: String,
    val primaryMuscles: String,
    val secondaryMuscles: String,
    val defaultSets: Int,
    val defaultReps: String,
    val restSeconds: Int,
    val formCues: List<String>,
    val mistakes: List<String>,
    val tempo: String = "3-1-1-0"
)

data class StarterRoutine(
    val id: String,
    val name: String,
    val focusArea: FocusArea,
    val level: DifficultyLevel,
    val exerciseIds: List<String>,
    val restSeconds: Int,
    val estimatedMinutes: Int,
    val subtitle: String
)

data class MotivationalQuote(
    val quote: String,
    val author: String,
    val era: String
)

data class BadgeItem(
    val id: String,
    val title: String,
    val requirement: String,
    val threshold: Int,
    val type: String // "streak", "workouts", "prs", "meals"
)

// ---- Firestore Data Models (All properties defaulted, @Keep, @IgnoreExtraProperties, no `is`-prefix booleans) ----

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Athlete",
    val email: String = "",
    val heightCm: Double = 175.0,
    val streakDays: Long = 0L,
    val totalWorkouts: Long = 0L,
    val proUnlocked: Boolean = false,
    val unitSystem: String = "KG",
    val reminderEnabled: Boolean = false,
    val reminderHour: Long = 7L,
    val reminderMinute: Long = 30L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PersonalRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val exerciseId: String = "",
    val exerciseName: String = "",
    val focusArea: String = FocusArea.FULL_BODY.wireName,
    val value: Double = 0.0,
    val unit: String = "kg",
    val reps: Long = 1L,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkoutRoutine(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val focusArea: String = FocusArea.FULL_BODY.wireName,
    val level: String = DifficultyLevel.BEGINNER.wireName,
    val exerciseIds: List<String> = emptyList(),
    val restSeconds: Long = 90L,
    val estimatedMinutes: Long = 45L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkoutLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val routineName: String = "",
    val focusArea: String = FocusArea.FULL_BODY.wireName,
    val durationSeconds: Long = 0L,
    val setsCompleted: Long = 0L,
    val totalVolumeKg: Double = 0.0,
    val caloriesBurned: Long = 0L,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HealthDailyLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val weightKg: Double = 75.0,
    val steps: Long = 0L,
    val waterMl: Long = 0L,
    val heartRateBpm: Long = 68L,
    val sleepHours: Double = 7.0,
    val caloriesBurned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MealLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val mealName: String = "",
    val calories: Long = 0L,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0,
    val aiAnalyzed: Boolean = false,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProgressPhotoMeta(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localFileName: String = "",
    val label: String = "",
    val weightKg: Double = 75.0,
    val dayNumber: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeedPost(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val visibility: String = "public",
    val routineName: String = "",
    val focusArea: String = FocusArea.FULL_BODY.wireName,
    val durationSeconds: Long = 0L,
    val setsCompleted: Long = 0L,
    val totalVolumeKg: Double = 0.0,
    val caption: String = "",
    val streakDays: Long = 0L,
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Challenge(
    @DocumentId val id: String = "",
    val userId: String = "",
    val creatorName: String = "",
    val visibility: String = "public",
    val title: String = "",
    val description: String = "",
    val targetLabel: String = "",
    val focusArea: String = FocusArea.FULL_BODY.wireName,
    val durationDays: Long = 30L,
    val participantsCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChallengeParticipant(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val progressValue: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChallengeTask(
    @DocumentId val id: String = "",
    val challengeId: String = "",
    val title: String = "",
    val targetLabel: String = "",
    val dayNumber: Long = 1L,
    val createdByUid: String = "",
    val createdByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChallengeCompletion(
    @DocumentId val id: String = "",
    val challengeId: String = "",
    val taskId: String = "",
    val taskTitle: String = "",
    val userId: String = "",
    val userName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChallengeActivityEvent(
    @DocumentId val id: String = "",
    val challengeId: String = "",
    val groupName: String = "",
    val eventType: String = "TASK_COMPLETED",
    val actorUid: String = "",
    val actorName: String = "",
    val taskTitle: String = "",
    val tasksLeftCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class GroupChallengeDetail(
    val challenge: Challenge,
    val participants: List<ChallengeParticipant> = emptyList(),
    val tasks: List<ChallengeTask> = emptyList(),
    val completions: List<ChallengeCompletion> = emptyList(),
    val events: List<ChallengeActivityEvent> = emptyList()
) {
    fun pendingDaysLeft(nowMs: Long = System.currentTimeMillis()): Long {
        val startMs = challenge.createdAt?.toDate()?.time ?: nowMs
        val elapsedDays = ((nowMs - startMs).coerceAtLeast(0L) / 86_400_000L)
        return (challenge.durationDays - elapsedDays).coerceAtLeast(0L)
    }
}

data class MealMacroEstimate(
    val mealName: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val items: List<String>,
    val confidenceNote: String
)

data class ActiveSetState(
    val exerciseId: String,
    val exerciseName: String,
    val setNumber: Int,
    val targetReps: String,
    val weightKg: Double,
    val reps: Int,
    val done: Boolean
)
