package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class IronCoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        createDatabase(context.applicationContext)
    )

    private val auth = Firebase.auth

    companion object {
        @Volatile
        private var configured = false

        fun createDatabase(appContext: Context): FirebaseFirestore {
            val dbId = appContext.getString(R.string.firestore_database_id)
            val instance = FirebaseFirestore.getInstance(dbId)
            if (!configured) {
                synchronized(this) {
                    if (!configured) {
                        try {
                            instance.firestoreSettings = FirebaseFirestoreSettings.Builder()
                                .setLocalCacheSettings(
                                    PersistentCacheSettings.newBuilder()
                                        .setSizeBytes(50L * 1024L * 1024L)
                                        .build()
                                )
                                .build()
                            configured = true
                        } catch (_: IllegalStateException) {
                            configured = true
                        }
                    }
                }
            }
            return instance
        }

        fun todayDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in with Google to access IronCore cloud data.")

    private fun <T> Flow<T>.handleStreamErrors(
        uid: String,
        path: String,
        op: OperationType
    ): Flow<T> = catch { error ->
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        val exceptionToLog = fsError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    private fun isValidDocId(id: String): Boolean =
        id.isNotBlank() && id.length <= 128 && id.matches(Regex("^[a-zA-Z0-9_\\-]+$"))

    // ---- Profile ----
    suspend fun ensureUserProfile(): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("Not signed in")
            val uid = user.uid
            val ref = db.collection("users").document(uid)
            path = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val displayName = (user.displayName?.takeIf { it.isNotBlank() } ?: "Iron Athlete").take(60)
                val email = user.email?.take(120)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName,
                    "email" to email,
                    "heightCm" to 175.0,
                    "streakDays" to 0L,
                    "totalWorkouts" to 0L,
                    "proUnlocked" to false,
                    "unitSystem" to "KG",
                    "reminderEnabled" to false,
                    "reminderHour" to 7L,
                    "reminderMinute" to 30L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamErrors(uid, path, OperationType.GET)
        )
    }

    suspend fun updateProfile(
        displayName: String? = null,
        heightCm: Double? = null,
        unitSystem: String? = null,
        proUnlocked: Boolean? = null,
        reminderEnabled: Boolean? = null,
        reminderHour: Long? = null,
        reminderMinute: Long? = null
    ): Result<Unit> {
        var path = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            displayName?.let { updates["displayName"] = it.trim().ifBlank { "Iron Athlete" }.take(60) }
            heightCm?.let { updates["heightCm"] = it.coerceIn(80.0, 260.0) }
            unitSystem?.let { if (it in listOf("KG", "LB")) updates["unitSystem"] = it }
            proUnlocked?.let { updates["proUnlocked"] = it }
            reminderEnabled?.let { updates["reminderEnabled"] = it }
            reminderHour?.let { updates["reminderHour"] = it.coerceIn(0L, 23L) }
            reminderMinute?.let { updates["reminderMinute"] = it.coerceIn(0L, 59L) }
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- Personal Records ----
    fun observePersonalRecords(): Flow<List<PersonalRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/personalRecords"
        emitAll(
            db.collection("users").document(uid).collection("personalRecords")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(PersonalRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun addPersonalRecord(
        exerciseId: String,
        exerciseName: String,
        focusArea: FocusArea,
        value: Double,
        unit: String,
        reps: Int,
        notes: String
    ): Result<Unit> {
        var path = "users/unauthenticated/personalRecords"
        return try {
            val uid = requireUserId()
            require(value > 0 && value <= 5000) { "Value must be between 0.1 and 5000" }
            require(reps in 1..5000) { "Reps must be between 1 and 5000" }
            val ref = db.collection("users").document(uid).collection("personalRecords").document()
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "exerciseId" to exerciseId.take(64),
                "exerciseName" to exerciseName.trim().take(80),
                "focusArea" to focusArea.wireName,
                "value" to value,
                "unit" to unit.trim().ifBlank { "kg" }.take(16),
                "reps" to reps.toLong(),
                "notes" to notes.trim().take(240).ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePersonalRecord(recordId: String): Result<Unit> {
        var path = "users/unauthenticated/personalRecords/$recordId"
        return try {
            val uid = requireUserId()
            require(isValidDocId(recordId)) { "Invalid record ID" }
            val ref = db.collection("users").document(uid).collection("personalRecords").document(recordId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- Custom Routines ----
    fun observeRoutines(): Flow<List<WorkoutRoutine>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/routines"
        emitAll(
            db.collection("users").document(uid).collection("routines")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(WorkoutRoutine::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun addRoutine(
        name: String,
        focusArea: FocusArea,
        level: DifficultyLevel,
        exerciseIds: List<String>,
        restSeconds: Int,
        estimatedMinutes: Int
    ): Result<Unit> {
        var path = "users/unauthenticated/routines"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            require(cleanName.isNotEmpty() && cleanName.length <= 60) { "Routine name required (max 60 chars)" }
            require(exerciseIds.isNotEmpty() && exerciseIds.size <= 25) { "Select 1 to 25 exercises" }
            val ref = db.collection("users").document(uid).collection("routines").document()
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "name" to cleanName,
                "focusArea" to focusArea.wireName,
                "level" to level.wireName,
                "exerciseIds" to exerciseIds,
                "restSeconds" to restSeconds.coerceIn(10, 600).toLong(),
                "estimatedMinutes" to estimatedMinutes.coerceIn(5, 240).toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteRoutine(routineId: String): Result<Unit> {
        var path = "users/unauthenticated/routines/$routineId"
        return try {
            val uid = requireUserId()
            require(isValidDocId(routineId)) { "Invalid routine ID" }
            val ref = db.collection("users").document(uid).collection("routines").document(routineId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- Workout Logs ----
    fun observeWorkoutLogs(): Flow<List<WorkoutLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/workoutLogs"
        emitAll(
            db.collection("users").document(uid).collection("workoutLogs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(WorkoutLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun logCompletedWorkout(
        routineName: String,
        focusArea: FocusArea,
        durationSeconds: Long,
        setsCompleted: Long,
        totalVolumeKg: Double,
        caloriesBurned: Long,
        notes: String,
        postToFeed: Boolean,
        authorName: String,
        currentStreak: Long
    ): Result<Unit> {
        var path = "users/unauthenticated/workoutLogs"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val logRef = db.collection("users").document(uid).collection("workoutLogs").document()
            path = logRef.path
            val safeDuration = durationSeconds.coerceIn(0L, 86400L)
            val safeSets = setsCompleted.coerceIn(0L, 500L)
            val safeVol = totalVolumeKg.coerceIn(0.0, 500000.0)
            val safeCals = caloriesBurned.coerceIn(0L, 10000L)
            val safeName = routineName.trim().ifBlank { "Custom Workout" }.take(80)

            val logPayload = mapOf(
                "userId" to uid,
                "routineName" to safeName,
                "focusArea" to focusArea.wireName,
                "durationSeconds" to safeDuration,
                "setsCompleted" to safeSets,
                "totalVolumeKg" to safeVol,
                "caloriesBurned" to safeCals,
                "notes" to notes.trim().take(300).ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            batch.set(logRef, logPayload)

            val newStreak = (currentStreak + 1L).coerceAtLeast(1L)
            val userRef = db.collection("users").document(uid)
            batch.update(
                userRef,
                mapOf(
                    "totalWorkouts" to FieldValue.increment(1L),
                    "streakDays" to newStreak,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            if (postToFeed) {
                val postRef = db.collection("feedPosts").document()
                val caption = notes.trim().ifBlank { "Crushed $safeName — $safeSets sets complete!" }.take(280)
                val postPayload = mapOf(
                    "userId" to uid,
                    "authorName" to authorName.trim().ifBlank { "Iron Athlete" }.take(60),
                    "visibility" to "public",
                    "routineName" to safeName,
                    "focusArea" to focusArea.wireName,
                    "durationSeconds" to safeDuration,
                    "setsCompleted" to safeSets,
                    "totalVolumeKg" to safeVol,
                    "caption" to caption,
                    "streakDays" to newStreak,
                    "likesCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(postRef, postPayload)
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ---- Health Logs ----
    fun observeHealthLogs(): Flow<List<HealthDailyLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/healthLogs"
        emitAll(
            db.collection("users").document(uid).collection("healthLogs")
                .orderBy("dateKey", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(HealthDailyLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun upsertTodayHealthLog(
        dateKey: String = todayDateKey(),
        weightKg: Double,
        steps: Long,
        waterMl: Long,
        heartRateBpm: Long,
        sleepHours: Double,
        caloriesBurned: Long
    ): Result<Unit> {
        var path = "users/unauthenticated/healthLogs/$dateKey"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("healthLogs").document(dateKey)
            path = ref.path
            val snap = ref.get().await()
            val safeWeight = weightKg.coerceIn(20.0, 400.0)
            val safeSteps = steps.coerceIn(0L, 200000L)
            val safeWater = waterMl.coerceIn(0L, 20000L)
            val safeHr = heartRateBpm.coerceIn(30L, 250L)
            val safeSleep = sleepHours.coerceIn(0.0, 24.0)
            val safeBurned = caloriesBurned.coerceIn(0L, 15000L)

            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "weightKg" to safeWeight,
                        "steps" to safeSteps,
                        "waterMl" to safeWater,
                        "heartRateBpm" to safeHr,
                        "sleepHours" to safeSleep,
                        "caloriesBurned" to safeBurned,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "weightKg" to safeWeight,
                        "steps" to safeSteps,
                        "waterMl" to safeWater,
                        "heartRateBpm" to safeHr,
                        "sleepHours" to safeSleep,
                        "caloriesBurned" to safeBurned,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // ---- Meal Logs ----
    fun observeMeals(): Flow<List<MealLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/meals"
        emitAll(
            db.collection("users").document(uid).collection("meals")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(MealLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun addMeal(
        dateKey: String = todayDateKey(),
        mealName: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        fiberG: Double,
        aiAnalyzed: Boolean,
        notes: String
    ): Result<String> {
        var path = "users/unauthenticated/meals"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("meals").document()
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "dateKey" to dateKey,
                "mealName" to mealName.trim().ifBlank { "Meal" }.take(100),
                "calories" to calories.coerceIn(0, 10000).toLong(),
                "proteinG" to proteinG.coerceIn(0.0, 500.0),
                "carbsG" to carbsG.coerceIn(0.0, 1000.0),
                "fatG" to fatG.coerceIn(0.0, 500.0),
                "fiberG" to fiberG.coerceIn(0.0, 200.0),
                "aiAnalyzed" to aiAnalyzed,
                "notes" to notes.trim().take(500).ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMeal(
        mealId: String,
        mealName: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        fiberG: Double,
        notes: String
    ): Result<Unit> {
        var path = "users/unauthenticated/meals/$mealId"
        return try {
            val uid = requireUserId()
            require(isValidDocId(mealId)) { "Invalid meal ID" }
            val ref = db.collection("users").document(uid).collection("meals").document(mealId)
            path = ref.path
            val payload = mapOf<String, Any>(
                "mealName" to mealName.trim().ifBlank { "Meal" }.take(100),
                "calories" to calories.coerceIn(0, 10000).toLong(),
                "proteinG" to proteinG.coerceIn(0.0, 500.0),
                "carbsG" to carbsG.coerceIn(0.0, 1000.0),
                "fatG" to fatG.coerceIn(0.0, 500.0),
                "fiberG" to fiberG.coerceIn(0.0, 200.0),
                "notes" to notes.trim().take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMeal(mealId: String): Result<Unit> {
        var path = "users/unauthenticated/meals/$mealId"
        return try {
            val uid = requireUserId()
            require(isValidDocId(mealId)) { "Invalid meal ID" }
            val ref = db.collection("users").document(uid).collection("meals").document(mealId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- Progress Photo Metadata ----
    fun observeProgressPhotos(): Flow<List<ProgressPhotoMeta>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/progressPhotos"
        emitAll(
            db.collection("users").document(uid).collection("progressPhotos")
                .orderBy("dayNumber", Query.Direction.ASCENDING)
                .snapshots()
                .map { it.toObjects(ProgressPhotoMeta::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun addProgressPhotoMeta(
        localFileName: String,
        label: String,
        weightKg: Double,
        dayNumber: Int
    ): Result<Unit> {
        var path = "users/unauthenticated/progressPhotos"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("progressPhotos").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "localFileName" to localFileName.take(120),
                    "label" to label.trim().ifBlank { "Day $dayNumber" }.take(60),
                    "weightKg" to weightKg.coerceIn(20.0, 400.0),
                    "dayNumber" to dayNumber.coerceIn(1, 36500).toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ---- Shared Community Feed ----
    fun observeFeedPosts(): Flow<List<FeedPost>> = flow {
        val uid = requireUserId()
        val path = "feedPosts"
        emitAll(
            db.collection("feedPosts")
                .whereEqualTo("visibility", "public")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { it.toObjects(FeedPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun createFeedPost(
        authorName: String,
        routineName: String,
        focusArea: FocusArea,
        durationSeconds: Long,
        setsCompleted: Long,
        totalVolumeKg: Double,
        caption: String,
        streakDays: Long
    ): Result<Unit> {
        var path = "feedPosts"
        return try {
            val uid = requireUserId()
            val ref = db.collection("feedPosts").document()
            path = ref.path
            ref.set(
                mapOf(
                    "userId" to uid,
                    "authorName" to authorName.trim().ifBlank { "Iron Athlete" }.take(60),
                    "visibility" to "public",
                    "routineName" to routineName.trim().ifBlank { "Freestyle Session" }.take(80),
                    "focusArea" to focusArea.wireName,
                    "durationSeconds" to durationSeconds.coerceIn(0L, 86400L),
                    "setsCompleted" to setsCompleted.coerceIn(0L, 500L),
                    "totalVolumeKg" to totalVolumeKg.coerceIn(0.0, 500000.0),
                    "caption" to caption.trim().take(280),
                    "streakDays" to streakDays.coerceIn(0L, 10000L),
                    "likesCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFeedLike(postId: String): Result<Boolean> {
        var path = "feedPosts/$postId"
        return try {
            val uid = requireUserId()
            require(isValidDocId(postId)) { "Invalid post ID" }
            val postRef = db.collection("feedPosts").document(postId)
            val likeRef = postRef.collection("likes").document(uid)
            val existingLike = likeRef.get().await()
            val batch = db.batch()
            if (existingLike.exists()) {
                batch.delete(likeRef)
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to FieldValue.increment(-1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
                Result.success(false)
            } else {
                batch.set(
                    likeRef,
                    mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFeedPost(postId: String): Result<Unit> {
        var path = "feedPosts/$postId"
        return try {
            requireUserId()
            require(isValidDocId(postId)) { "Invalid post ID" }
            db.collection("feedPosts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- Shared Group Challenges ----
    fun observeChallenges(): Flow<List<Challenge>> = flow {
        val uid = requireUserId()
        val path = "challenges"
        emitAll(
            db.collection("challenges")
                .whereEqualTo("visibility", "public")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { it.toObjects(Challenge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path, OperationType.LIST)
        )
    }

    private fun starterTasksForFocus(
        focusArea: FocusArea,
        exerciseIds: List<String> = emptyList()
    ): List<Triple<String, String, Long>> {
        val resolvedIds = exerciseIds.ifEmpty {
            ExerciseCatalog.starterRoutines.firstOrNull { it.focusArea == focusArea }?.exerciseIds
                ?: ExerciseCatalog.starterRoutines.first().exerciseIds
        }
        val catalogExercises = resolvedIds.mapNotNull { ExerciseCatalog.byId(it) }
        if (catalogExercises.isNotEmpty()) {
            return catalogExercises.mapIndexed { idx, ex ->
                Triple(
                    ex.name.take(80),
                    "${ex.defaultSets} sets x ${ex.defaultReps} (${ex.focusArea.label})".take(60),
                    (idx + 1).toLong()
                )
            }
        }
        val fallback = ExerciseCatalog.exercises.filter { it.focusArea == focusArea }.ifEmpty {
            ExerciseCatalog.exercises.take(4)
        }
        return fallback.take(4).mapIndexed { idx, ex ->
            Triple(
                ex.name.take(80),
                "${ex.defaultSets} sets x ${ex.defaultReps} (${ex.focusArea.label})".take(60),
                (idx + 1).toLong()
            )
        }
    }

    fun observeChallengeParticipants(challengeId: String): Flow<List<ChallengeParticipant>> = flow {
        val uid = requireUserId()
        require(isValidDocId(challengeId)) { "Invalid challenge ID" }
        val path = "challenges/$challengeId/participants"
        emitAll(
            db.collection("challenges").document(challengeId).collection("participants")
                .orderBy("progressValue", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(ChallengeParticipant::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path, OperationType.LIST)
        )
    }

    fun observeChallengeTasks(challengeId: String): Flow<List<ChallengeTask>> = flow {
        val uid = requireUserId()
        require(isValidDocId(challengeId)) { "Invalid challenge ID" }
        val path = "challenges/$challengeId/tasks"
        emitAll(
            db.collection("challenges").document(challengeId).collection("tasks")
                .orderBy("dayNumber", Query.Direction.ASCENDING)
                .snapshots()
                .map { it.toObjects(ChallengeTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path, OperationType.LIST)
        )
    }

    fun observeChallengeCompletions(challengeId: String): Flow<List<ChallengeCompletion>> = flow {
        val uid = requireUserId()
        require(isValidDocId(challengeId)) { "Invalid challenge ID" }
        val path = "challenges/$challengeId/completions"
        emitAll(
            db.collection("challenges").document(challengeId).collection("completions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(ChallengeCompletion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path, OperationType.LIST)
        )
    }

    fun observeChallengeEvents(challengeId: String): Flow<List<ChallengeActivityEvent>> = flow {
        val uid = requireUserId()
        require(isValidDocId(challengeId)) { "Invalid challenge ID" }
        val path = "challenges/$challengeId/activityEvents"
        emitAll(
            db.collection("challenges").document(challengeId).collection("activityEvents")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { it.toObjects(ChallengeActivityEvent::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun createChallenge(
        creatorName: String,
        title: String,
        description: String,
        targetLabel: String,
        focusArea: FocusArea,
        durationDays: Int,
        exerciseIds: List<String> = emptyList()
    ): Result<String> {
        var path = "challenges"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            require(cleanTitle.length >= 3 && cleanTitle.length <= 60) { "Title must be 3-60 chars" }
            val cleanDesc = description.trim()
            require(cleanDesc.length >= 3 && cleanDesc.length <= 240) { "Description must be 3-240 chars" }
            val safeName = creatorName.trim().ifBlank { "Iron Athlete" }.take(60)
            val safeTarget = targetLabel.trim().ifBlank { "30 workouts" }.take(40)
            val chId = "ch_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val chRef = db.collection("challenges").document(chId)
            path = chRef.path
            val partRef = chRef.collection("participants").document(uid)
            val starterTasks = starterTasksForFocus(focusArea, exerciseIds)
            val batch = db.batch()
            batch.set(
                chRef,
                mapOf(
                    "userId" to uid,
                    "creatorName" to safeName,
                    "visibility" to "public",
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "targetLabel" to safeTarget,
                    "focusArea" to focusArea.wireName,
                    "durationDays" to durationDays.coerceIn(1, 365).toLong(),
                    "participantsCount" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                partRef,
                mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "progressValue" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            starterTasks.forEachIndexed { idx, (taskTitle, taskTarget, dayNum) ->
                val taskRef = chRef.collection("tasks").document("task_${idx + 1}_${UUID.randomUUID().toString().take(8)}")
                batch.set(
                    taskRef,
                    mapOf(
                        "challengeId" to chId,
                        "title" to taskTitle.take(80),
                        "targetLabel" to taskTarget.take(60),
                        "dayNumber" to dayNum.coerceIn(1L, 365L),
                        "createdByUid" to uid,
                        "createdByName" to safeName,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val eventRef = chRef.collection("activityEvents").document("ev_${UUID.randomUUID().toString().replace("-", "").take(16)}")
            batch.set(
                eventRef,
                mapOf(
                    "challengeId" to chId,
                    "groupName" to cleanTitle.take(60),
                    "eventType" to "JOINED",
                    "actorUid" to uid,
                    "actorName" to safeName,
                    "taskTitle" to "",
                    "tasksLeftCount" to starterTasks.size.toLong(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(chId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinChallenge(
        challengeId: String,
        displayName: String,
        groupName: String = "Group Challenge",
        tasksLeftCount: Long = 0L
    ): Result<Unit> {
        var path = "challenges/$challengeId"
        return try {
            val uid = requireUserId()
            require(isValidDocId(challengeId)) { "Invalid challenge ID" }
            val safeName = displayName.trim().ifBlank { "Iron Athlete" }.take(60)
            val safeGroup = groupName.trim().ifBlank { "Group Challenge" }.take(60)
            val chRef = db.collection("challenges").document(challengeId)
            val partRef = chRef.collection("participants").document(uid)
            val existing = partRef.get().await()
            if (existing.exists()) {
                return Result.success(Unit)
            }
            val batch = db.batch()
            batch.set(
                partRef,
                mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "progressValue" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                chRef,
                mapOf(
                    "participantsCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val eventRef = chRef.collection("activityEvents").document("ev_${UUID.randomUUID().toString().replace("-", "").take(16)}")
            batch.set(
                eventRef,
                mapOf(
                    "challengeId" to challengeId,
                    "groupName" to safeGroup,
                    "eventType" to "JOINED",
                    "actorUid" to uid,
                    "actorName" to safeName,
                    "taskTitle" to "",
                    "tasksLeftCount" to tasksLeftCount.coerceIn(0L, 1000L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addChallengeTask(
        challengeId: String,
        groupName: String,
        actorName: String,
        title: String,
        targetLabel: String,
        dayNumber: Int,
        tasksLeftAfterAdd: Long
    ): Result<Unit> {
        var path = "challenges/$challengeId/tasks"
        return try {
            val uid = requireUserId()
            require(isValidDocId(challengeId)) { "Invalid challenge ID" }
            val cleanTitle = title.trim()
            require(cleanTitle.length >= 2 && cleanTitle.length <= 80) { "Activity title must be 2-80 chars" }
            val safeName = actorName.trim().ifBlank { "Iron Athlete" }.take(60)
            val safeGroup = groupName.trim().ifBlank { "Group Challenge" }.take(60)
            val chRef = db.collection("challenges").document(challengeId)
            val taskId = "task_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val taskRef = chRef.collection("tasks").document(taskId)
            path = taskRef.path
            val eventRef = chRef.collection("activityEvents").document("ev_${UUID.randomUUID().toString().replace("-", "").take(16)}")
            val batch = db.batch()
            batch.set(
                taskRef,
                mapOf(
                    "challengeId" to challengeId,
                    "title" to cleanTitle,
                    "targetLabel" to targetLabel.trim().take(60),
                    "dayNumber" to dayNumber.coerceIn(1, 365).toLong(),
                    "createdByUid" to uid,
                    "createdByName" to safeName,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                eventRef,
                mapOf(
                    "challengeId" to challengeId,
                    "groupName" to safeGroup,
                    "eventType" to "TASK_ADDED",
                    "actorUid" to uid,
                    "actorName" to safeName,
                    "taskTitle" to cleanTitle,
                    "tasksLeftCount" to tasksLeftAfterAdd.coerceIn(0L, 1000L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteChallengeTask(challengeId: String, taskId: String): Result<Unit> {
        var path = "challenges/$challengeId/tasks/$taskId"
        return try {
            requireUserId()
            require(isValidDocId(challengeId) && isValidDocId(taskId)) { "Invalid task ID" }
            db.collection("challenges").document(challengeId).collection("tasks").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateChallenge(
        challengeId: String,
        title: String,
        description: String,
        targetLabel: String,
        focusArea: FocusArea,
        durationDays: Int
    ): Result<Unit> {
        var path = "challenges/$challengeId"
        return try {
            requireUserId()
            require(isValidDocId(challengeId)) { "Invalid challenge ID" }
            val cleanTitle = title.trim()
            require(cleanTitle.length in 3..60) { "Title must be 3-60 chars" }
            val cleanDesc = description.trim()
            require(cleanDesc.length in 3..240) { "Description must be 3-240 chars" }
            val safeTarget = targetLabel.trim().ifBlank { "30 workouts" }.take(40)
            val safeDays = durationDays.coerceIn(1, 365).toLong()
            db.collection("challenges").document(challengeId).update(
                mapOf(
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "targetLabel" to safeTarget,
                    "focusArea" to focusArea.wireName,
                    "durationDays" to safeDays,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteChallengeCascade(challengeId: String): Result<Unit> {
        var path = "challenges/$challengeId"
        return try {
            requireUserId()
            require(isValidDocId(challengeId)) { "Invalid challenge ID" }
            val chRef = db.collection("challenges").document(challengeId)
            val subcollections = listOf("participants", "tasks", "completions", "activityEvents")
            for (sub in subcollections) {
                val snap = chRef.collection(sub).limit(400).get().await()
                if (!snap.isEmpty) {
                    snap.documents.chunked(400).forEach { chunk ->
                        val batch = db.batch()
                        chunk.forEach { doc -> batch.delete(doc.reference) }
                        batch.commit().await()
                    }
                }
            }
            chRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleChallengeTaskCompletion(
        challengeId: String,
        groupName: String,
        taskId: String,
        taskTitle: String,
        userName: String,
        markDone: Boolean,
        totalTasks: Long,
        myCompletedBefore: Long
    ): Result<Unit> {
        var path = "challenges/$challengeId/completions"
        return try {
            val uid = requireUserId()
            require(isValidDocId(challengeId) && isValidDocId(taskId)) { "Invalid ID" }
            val safeName = userName.trim().ifBlank { "Iron Athlete" }.take(60)
            val safeGroup = groupName.trim().ifBlank { "Group Challenge" }.take(60)
            val safeTask = taskTitle.trim().ifBlank { "Activity" }.take(80)
            val chRef = db.collection("challenges").document(challengeId)
            val completionId = "${taskId}_${uid}".take(128)
            val compRef = chRef.collection("completions").document(completionId)
            path = compRef.path
            val partRef = chRef.collection("participants").document(uid)
            val eventRef = chRef.collection("activityEvents").document("ev_${UUID.randomUUID().toString().replace("-", "").take(16)}")

            val nextCompleted = if (markDone) {
                (myCompletedBefore + 1L).coerceAtLeast(1L)
            } else {
                (myCompletedBefore - 1L).coerceAtLeast(0L)
            }
            val tasksLeft = (totalTasks - nextCompleted).coerceIn(0L, 1000L)

            val batch = db.batch()
            if (markDone) {
                batch.set(
                    compRef,
                    mapOf(
                        "challengeId" to challengeId,
                        "taskId" to taskId,
                        "taskTitle" to safeTask,
                        "userId" to uid,
                        "userName" to safeName,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.delete(compRef)
            }
            batch.update(
                partRef,
                mapOf(
                    "displayName" to safeName,
                    "progressValue" to nextCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                eventRef,
                mapOf(
                    "challengeId" to challengeId,
                    "groupName" to safeGroup,
                    "eventType" to if (markDone) "TASK_COMPLETED" else "TASK_UNCOMPLETED",
                    "actorUid" to uid,
                    "actorName" to safeName,
                    "taskTitle" to safeTask,
                    "tasksLeftCount" to tasksLeft,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Automatically marks matching group challenge exercises complete when a member finishes
     * an exercise inside the Train section, updating group progress & notifying all group members.
     * Returns pairs of (challengeId, tasksLeftAfter) for every group challenge updated.
     */
    suspend fun syncTrainExerciseToJoinedGroups(
        challengeIds: Collection<String>,
        exerciseId: String,
        exerciseName: String,
        userName: String
    ): List<Pair<String, Long>> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: return emptyList()
        val catalogName = ExerciseCatalog.byId(exerciseId)?.name.orEmpty()
        val candidateNames = listOf(exerciseName.trim(), catalogName.trim())
            .filter { it.isNotEmpty() }
            .map { it.lowercase(Locale.US) }
        if (candidateNames.isEmpty()) return emptyList()

        val synced = mutableListOf<Pair<String, Long>>()
        for (chId in challengeIds.distinct()) {
            if (!isValidDocId(chId)) continue
            try {
                val chRef = db.collection("challenges").document(chId)
                val partSnap = chRef.collection("participants").document(uid).get().await()
                if (!partSnap.exists()) continue
                val chSnap = chRef.get().await()
                val groupName = chSnap.getString("title")?.takeIf { it.isNotBlank() } ?: "Group Challenge"

                val tasks = chRef.collection("tasks").get().await()
                    .toObjects(ChallengeTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (tasks.isEmpty()) continue

                val myCompletedIds = chRef.collection("completions")
                    .whereEqualTo("userId", uid)
                    .get()
                    .await()
                    .documents
                    .mapNotNull { it.getString("taskId") }
                    .toSet()

                val matchingTask = tasks.firstOrNull { task ->
                    if (task.id in myCompletedIds) return@firstOrNull false
                    val taskNorm = task.title.trim().lowercase(Locale.US)
                    candidateNames.any { cand ->
                        taskNorm == cand || taskNorm.contains(cand) || cand.contains(taskNorm)
                    }
                } ?: continue

                val totalTasks = tasks.size.toLong()
                val myDoneBefore = myCompletedIds.size.toLong()
                val res = toggleChallengeTaskCompletion(
                    challengeId = chId,
                    groupName = groupName,
                    taskId = matchingTask.id,
                    taskTitle = matchingTask.title,
                    userName = userName,
                    markDone = true,
                    totalTasks = totalTasks,
                    myCompletedBefore = myDoneBefore
                )
                if (res.isSuccess) {
                    val leftAfter = (totalTasks - (myDoneBefore + 1L)).coerceAtLeast(0L)
                    synced.add(chId to leftAfter)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Non-fatal sync error on an individual group; continue syncing remaining groups
            }
        }
        return synced
    }
}
