package com.example.data

import android.content.Context
import android.os.Build
import android.util.Base64
import com.google.firebase.auth.auth
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

const val OWNER_ADMIN_EMAIL = "kishore1101981@gmail.com"

data class LocalActivityEntry(
    val category: String,
    val detail: String,
    val timestampMs: Long
)

data class LocalUsageSnapshot(
    val daysUsed: Int = 1,
    val totalOpens: Int = 1,
    val lastOpenedEpochMs: Long = 0L,
    val lastOpenedDateKey: String = "",
    val activeDateKeys: List<String> = emptyList(),
    val recentActivities: List<LocalActivityEntry> = emptyList(),
    val inactivityAlertsEnabled: Boolean = true,
    val inactivityCheckHour: Int = 19,
    val inactivityCheckMinute: Int = 0
)

data class AppUsageTelemetryDoc(
    val userId: String,
    val displayName: String,
    val email: String,
    val watchBrand: String,
    val daysUsed: Int,
    val totalOpens: Int,
    val lastOpenedAtMs: Long,
    val lastDateKey: String,
    val lastActivity: String,
    val activitiesCount: Int
)

data class OwnerGroupSummary(
    val id: String,
    val title: String,
    val description: String = "",
    val creatorUid: String,
    val creatorName: String,
    val focusArea: String,
    val targetLabel: String,
    val durationDays: Long = 30L,
    val participantsCount: Long,
    val tasksCount: Int,
    val completionsCount: Int,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    val isUnused: Boolean
        get() = participantsCount <= 1L && completionsCount == 0
}

sealed interface PinVerifyResult {
    data object Success : PinVerifyResult
    data class Wrong(val attemptsRemaining: Int) : PinVerifyResult
    data class LockedOut(val remainingSeconds: Int) : PinVerifyResult
}

/**
 * Secure salted PIN/password verifier for the Owner/Developer menu.
 * No default password or PIN is hardcoded; first-run setup requires creating one.
 */
class OwnerPinStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "jimku_owner_security"
        private const val KEY_HASH = "pin_hash"
        private const val KEY_SALT = "pin_salt"
        private const val KEY_ALGO = "pin_algo"
        private const val KEY_FAILED_ATTEMPTS = "failed_attempts"
        private const val KEY_LOCKED_UNTIL_MS = "locked_until_ms"

        private const val ALGO_PBKDF2 = "pbkdf2_hmac_sha256_v1"
        private const val ALGO_SHA256 = "iter_sha256_v1"
        private const val PBKDF2_ITERATIONS = 12_000
        private const val SHA256_ITERATIONS = 10_000
        private const val KEY_LENGTH_BITS = 256
        private const val SALT_BYTES = 16

        const val MIN_PIN_LENGTH = 4
        const val MAX_FAILED_ATTEMPTS = 5
        const val LOCKOUT_DURATION_MS = 30_000L
    }

    fun isPinSet(): Boolean =
        !prefs.getString(KEY_HASH, null).isNullOrBlank() &&
            !prefs.getString(KEY_SALT, null).isNullOrBlank()

    fun getLockoutRemainingSeconds(nowMs: Long = System.currentTimeMillis()): Int {
        val lockedUntil = prefs.getLong(KEY_LOCKED_UNTIL_MS, 0L)
        if (lockedUntil <= nowMs) return 0
        return ((lockedUntil - nowMs + 999L) / 1000L).toInt().coerceAtLeast(1)
    }

    fun setPin(rawPin: String) {
        val normalized = rawPin.trim()
        require(normalized.length >= MIN_PIN_LENGTH) {
            "PIN or password must be at least $MIN_PIN_LENGTH characters."
        }
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        val algo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ALGO_PBKDF2 else ALGO_SHA256
        val hash = deriveHash(normalized, salt, algo)
        prefs.edit()
            .putString(KEY_ALGO, algo)
            .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKED_UNTIL_MS, 0L)
            .apply()
    }

    fun verifyPin(rawPin: String, nowMs: Long = System.currentTimeMillis()): PinVerifyResult {
        val lockoutSecs = getLockoutRemainingSeconds(nowMs)
        if (lockoutSecs > 0) return PinVerifyResult.LockedOut(lockoutSecs)

        val algo = prefs.getString(KEY_ALGO, ALGO_SHA256) ?: ALGO_SHA256
        val saltB64 = prefs.getString(KEY_SALT, null) ?: return PinVerifyResult.Wrong(MAX_FAILED_ATTEMPTS)
        val expectedB64 = prefs.getString(KEY_HASH, null) ?: return PinVerifyResult.Wrong(MAX_FAILED_ATTEMPTS)

        val salt = Base64.decode(saltB64, Base64.NO_WRAP)
        val expected = Base64.decode(expectedB64, Base64.NO_WRAP)
        val actual = deriveHash(rawPin.trim(), salt, algo)

        return if (MessageDigest.isEqual(expected, actual)) {
            prefs.edit()
                .putInt(KEY_FAILED_ATTEMPTS, 0)
                .putLong(KEY_LOCKED_UNTIL_MS, 0L)
                .apply()
            PinVerifyResult.Success
        } else {
            val attempts = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                prefs.edit()
                    .putInt(KEY_FAILED_ATTEMPTS, 0)
                    .putLong(KEY_LOCKED_UNTIL_MS, nowMs + LOCKOUT_DURATION_MS)
                    .apply()
                PinVerifyResult.LockedOut((LOCKOUT_DURATION_MS / 1000L).toInt())
            } else {
                prefs.edit()
                    .putInt(KEY_FAILED_ATTEMPTS, attempts)
                    .apply()
                PinVerifyResult.Wrong(MAX_FAILED_ATTEMPTS - attempts)
            }
        }
    }

    private fun deriveHash(secret: String, salt: ByteArray, algo: String): ByteArray {
        return if (algo == ALGO_PBKDF2 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val spec = PBEKeySpec(secret.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
            try {
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            } finally {
                spec.clearPassword()
            }
        } else {
            val md = MessageDigest.getInstance("SHA-256")
            var digest = md.digest(salt + secret.toByteArray(Charsets.UTF_8))
            repeat(SHA256_ITERATIONS) {
                md.reset()
                md.update(salt)
                digest = md.digest(digest)
            }
            digest
        }
    }
}

/**
 * Tracks distinct usage days, total opens, last-opened timestamps, recent activity entries,
 * and daily inactivity reminder preferences locally via private SharedPreferences so
 * BroadcastReceiver can evaluate inactivity synchronously without blocking on disk I/O coroutines.
 */
object AppUsageTracker {
    private const val PREFS_NAME = "jimku_usage_prefs"
    private const val KEY_ACTIVE_DAYS = "active_days_json"
    private const val KEY_TOTAL_OPENS = "total_opens"
    private const val KEY_LAST_OPEN_MS = "last_open_ms"
    private const val KEY_LAST_OPEN_DATE = "last_open_date"
    private const val KEY_ACTIVITIES = "activities_json"
    private const val KEY_INACTIVITY_ENABLED = "inactivity_alerts_enabled"
    private const val KEY_INACTIVITY_HOUR = "inactivity_check_hour"
    private const val KEY_INACTIVITY_MINUTE = "inactivity_check_minute"
    private const val MAX_ACTIVITIES = 40
    private const val MAX_DAYS_RETAINED = 365

    private val _snapshot = MutableStateFlow(LocalUsageSnapshot())
    val snapshot: StateFlow<LocalUsageSnapshot> = _snapshot.asStateFlow()

    @Volatile
    private var openedRecordedThisProcess = false

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun todayKey(nowMs: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMs))

    fun hasOpenedToday(context: Context): Boolean {
        val lastDate = prefs(context).getString(KEY_LAST_OPEN_DATE, "") ?: ""
        return lastDate == todayKey()
    }

    fun getLastOpenedEpochMs(context: Context): Long =
        prefs(context).getLong(KEY_LAST_OPEN_MS, 0L)

    fun isInactivityAlertsEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_INACTIVITY_ENABLED, true)

    fun getInactivityCheckTime(context: Context): Pair<Int, Int> {
        val p = prefs(context)
        return p.getInt(KEY_INACTIVITY_HOUR, 19) to p.getInt(KEY_INACTIVITY_MINUTE, 0)
    }

    fun loadSnapshot(context: Context): LocalUsageSnapshot {
        val p = prefs(context)
        val days = parseStringList(p.getString(KEY_ACTIVE_DAYS, "[]"))
        val activities = parseActivities(p.getString(KEY_ACTIVITIES, "[]"))
        val snap = LocalUsageSnapshot(
            daysUsed = days.size.coerceAtLeast(if (p.getInt(KEY_TOTAL_OPENS, 0) > 0) 1 else 0),
            totalOpens = p.getInt(KEY_TOTAL_OPENS, 0),
            lastOpenedEpochMs = p.getLong(KEY_LAST_OPEN_MS, 0L),
            lastOpenedDateKey = p.getString(KEY_LAST_OPEN_DATE, "") ?: "",
            activeDateKeys = days,
            recentActivities = activities,
            inactivityAlertsEnabled = p.getBoolean(KEY_INACTIVITY_ENABLED, true),
            inactivityCheckHour = p.getInt(KEY_INACTIVITY_HOUR, 19),
            inactivityCheckMinute = p.getInt(KEY_INACTIVITY_MINUTE, 0)
        )
        _snapshot.value = snap
        return snap
    }

    fun recordAppOpen(context: Context): LocalUsageSnapshot {
        val appCtx = context.applicationContext
        val p = prefs(appCtx)
        val nowMs = System.currentTimeMillis()
        val today = todayKey(nowMs)
        val days = parseStringList(p.getString(KEY_ACTIVE_DAYS, "[]")).toMutableList()
        val isNewDay = !days.contains(today)
        if (isNewDay) {
            days.add(today)
            while (days.size > MAX_DAYS_RETAINED) {
                days.removeAt(0)
            }
        }
        val currentOpens = p.getInt(KEY_TOTAL_OPENS, 0)
        val nextOpens = if (!openedRecordedThisProcess || isNewDay) currentOpens + 1 else currentOpens
        val shouldLogOpen = !openedRecordedThisProcess || isNewDay
        openedRecordedThisProcess = true

        val activities = parseActivities(p.getString(KEY_ACTIVITIES, "[]")).toMutableList()
        if (shouldLogOpen) {
            activities.add(
                0,
                LocalActivityEntry(
                    category = "APP_OPEN",
                    detail = if (isNewDay) "First session on $today" else "Opened Jimku Polam",
                    timestampMs = nowMs
                )
            )
            while (activities.size > MAX_ACTIVITIES) {
                activities.removeAt(activities.lastIndex)
            }
        }

        p.edit()
            .putString(KEY_ACTIVE_DAYS, encodeStringList(days))
            .putInt(KEY_TOTAL_OPENS, nextOpens)
            .putLong(KEY_LAST_OPEN_MS, nowMs)
            .putString(KEY_LAST_OPEN_DATE, today)
            .putString(KEY_ACTIVITIES, encodeActivities(activities))
            .apply()

        return loadSnapshot(appCtx)
    }

    fun logActivity(context: Context, category: String, detail: String): LocalUsageSnapshot {
        val appCtx = context.applicationContext
        val p = prefs(appCtx)
        val nowMs = System.currentTimeMillis()
        val activities = parseActivities(p.getString(KEY_ACTIVITIES, "[]")).toMutableList()
        activities.add(
            0,
            LocalActivityEntry(
                category = category.trim().uppercase(Locale.US).take(24),
                detail = detail.trim().take(120),
                timestampMs = nowMs
            )
        )
        while (activities.size > MAX_ACTIVITIES) {
            activities.removeAt(activities.lastIndex)
        }
        p.edit()
            .putString(KEY_ACTIVITIES, encodeActivities(activities))
            .putLong(KEY_LAST_OPEN_MS, nowMs)
            .putString(KEY_LAST_OPEN_DATE, todayKey(nowMs))
            .apply()
        return loadSnapshot(appCtx)
    }

    fun setInactivityAlerts(
        context: Context,
        enabled: Boolean,
        hour: Int,
        minute: Int
    ): LocalUsageSnapshot {
        val appCtx = context.applicationContext
        val clampedHour = hour.coerceIn(0, 23)
        val clampedMinute = minute.coerceIn(0, 59)
        prefs(appCtx).edit()
            .putBoolean(KEY_INACTIVITY_ENABLED, enabled)
            .putInt(KEY_INACTIVITY_HOUR, clampedHour)
            .putInt(KEY_INACTIVITY_MINUTE, clampedMinute)
            .apply()
        if (enabled) {
            ReminderScheduler.scheduleInactivityCheck(appCtx, clampedHour, clampedMinute)
        } else {
            ReminderScheduler.cancelInactivityCheck(appCtx)
        }
        return loadSnapshot(appCtx)
    }

    private fun parseStringList(raw: String?): List<String> = try {
        val arr = JSONArray(raw ?: "[]")
        buildList {
            for (i in 0 until arr.length()) {
                val item = arr.optString(i)
                if (item.isNotBlank()) add(item)
            }
        }
    } catch (_: Exception) {
        emptyList()
    }

    private fun encodeStringList(list: List<String>): String = JSONArray().apply {
        list.forEach { put(it) }
    }.toString()

    private fun parseActivities(raw: String?): List<LocalActivityEntry> = try {
        val arr = JSONArray(raw ?: "[]")
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                add(
                    LocalActivityEntry(
                        category = obj.optString("category", "ACTIVITY"),
                        detail = obj.optString("detail", ""),
                        timestampMs = obj.optLong("timestampMs", 0L)
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }

    private fun encodeActivities(list: List<LocalActivityEntry>): String = JSONArray().apply {
        list.forEach { entry ->
            put(
                JSONObject().apply {
                    put("category", entry.category)
                    put("detail", entry.detail)
                    put("timestampMs", entry.timestampMs)
                }
            )
        }
    }.toString()
}

/**
 * Syncs minimal, non-clinical app usage telemetry to Firestore `appUsage/{uid}` so the
 * verified app owner account can view connected athletes, days used, and latest activity.
 */
class OwnerTelemetryRepository(context: Context) {
    private val appContext = context.applicationContext
    private val db by lazy {
        if (isFirebaseReady(appContext)) {
            try {
                IronCoreRepository.createDatabase(appContext)
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }
    private val auth by lazy { safeFirebaseAuth(appContext) }

    fun isVerifiedOwnerSignedIn(): Boolean {
        val user = auth?.currentUser ?: return false
        return user.email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    fun currentSignedInEmail(): String? = auth?.currentUser?.email

    suspend fun syncMyUsageToCloud(
        displayName: String,
        watchBrand: String,
        snapshot: LocalUsageSnapshot
    ): Result<Unit> {
        val user = auth?.currentUser ?: return Result.success(Unit)
        val firestore = db ?: return Result.success(Unit)
        val uid = user.uid
        val ref = firestore.collection("appUsage").document(uid)
        return try {
            val safeName = (displayName.ifBlank { user.displayName ?: "Athlete" }).take(60)
            val safeEmail = (user.email ?: "").take(120)
            val safeWatch = watchBrand.ifBlank { "None" }.take(40)
            val lastActivity = snapshot.recentActivities.firstOrNull()
                ?.let { "${it.category}: ${it.detail}" }
                ?.take(140)
                ?: "App opened"
            val dateKey = snapshot.lastOpenedDateKey.ifBlank { AppUsageTracker.todayKey() }
            val nowMs = snapshot.lastOpenedEpochMs.takeIf { it > 0L } ?: System.currentTimeMillis()
            val exists = ref.get().await().exists()

            val baseData = mutableMapOf<String, Any>(
                "userId" to uid,
                "displayName" to safeName,
                "email" to safeEmail,
                "watchBrand" to safeWatch,
                "daysUsed" to snapshot.daysUsed.coerceIn(1, 36500).toLong(),
                "totalOpens" to snapshot.totalOpens.coerceIn(1, 1000000).toLong(),
                "lastOpenedAtMs" to nowMs,
                "lastDateKey" to dateKey,
                "lastActivity" to lastActivity,
                "activitiesCount" to snapshot.recentActivities.size.coerceIn(0, 100000).toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!exists) {
                baseData["createdAt"] = FieldValue.serverTimestamp()
                ref.set(baseData).await()
            } else {
                ref.update(baseData).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun fetchAllConnectedUsersForOwner(): Result<List<AppUsageTelemetryDoc>> {
        if (!isVerifiedOwnerSignedIn()) {
            return Result.failure(
                SecurityException("Sign in with the verified owner Google account to view cloud connected users.")
            )
        }
        val firestore = db ?: return Result.failure(
            IllegalStateException("Cloud database is not configured in this build.")
        )
        return try {
            val snap = firestore.collection("appUsage")
                .orderBy("lastOpenedAtMs", Query.Direction.DESCENDING)
                .limit(100)
                .get()
                .await()
            Result.success(snap.documents.mapNotNull(::toTelemetryDoc))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "appUsage")
            Result.failure(e)
        }
    }

    suspend fun fetchAllGroupsForOwner(): Result<List<OwnerGroupSummary>> {
        if (!isVerifiedOwnerSignedIn()) {
            return Result.failure(
                SecurityException("Sign in with the verified owner Google account to manage cloud groups.")
            )
        }
        val firestore = db ?: return Result.failure(
            IllegalStateException("Cloud database is not configured in this build.")
        )
        return try {
            val snap = firestore.collection("challenges")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .get()
                .await()
            val list = snap.documents.mapNotNull { doc ->
                val id = doc.id
                if (id.isBlank()) return@mapNotNull null
                val chRef = firestore.collection("challenges").document(id)
                val tasksCount = try {
                    chRef.collection("tasks").limit(100).get().await().size()
                } catch (_: Exception) { 0 }
                val completionsCount = try {
                    chRef.collection("completions").limit(100).get().await().size()
                } catch (_: Exception) { 0 }
                OwnerGroupSummary(
                    id = id,
                    title = doc.getString("title") ?: "Untitled Group",
                    description = doc.getString("description") ?: "",
                    creatorUid = doc.getString("userId") ?: "",
                    creatorName = doc.getString("creatorName") ?: "Athlete",
                    focusArea = doc.getString("focusArea") ?: "FULL_BODY",
                    targetLabel = doc.getString("targetLabel") ?: "",
                    durationDays = doc.getLong("durationDays") ?: 30L,
                    participantsCount = doc.getLong("participantsCount") ?: 0L,
                    tasksCount = tasksCount,
                    completionsCount = completionsCount,
                    createdAtMs = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L,
                    updatedAtMs = doc.getTimestamp("updatedAt")?.toDate()?.time ?: 0L
                )
            }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "challenges")
            Result.failure(e)
        }
    }

    suspend fun updateGroupAsOwner(
        challengeId: String,
        title: String,
        description: String,
        targetLabel: String,
        focusArea: FocusArea,
        durationDays: Int
    ): Result<Unit> {
        if (!isVerifiedOwnerSignedIn()) {
            return Result.failure(
                SecurityException("Sign in with the verified owner Google account ($OWNER_ADMIN_EMAIL) to edit any group.")
            )
        }
        val firestore = db ?: return Result.failure(
            IllegalStateException("Cloud database is not configured in this build.")
        )
        return try {
            val cleanTitle = title.trim()
            require(cleanTitle.length in 3..60) { "Title must be 3-60 chars" }
            val cleanDesc = description.trim()
            require(cleanDesc.length in 3..240) { "Description must be 3-240 chars" }
            val safeTarget = targetLabel.trim().ifBlank { "30 workouts" }.take(40)
            val safeDays = durationDays.coerceIn(1, 365).toLong()
            firestore.collection("challenges").document(challengeId).update(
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
            handleFirestoreError(e, OperationType.UPDATE, "challenges/$challengeId")
            Result.failure(e)
        }
    }

    suspend fun deleteGroupAsOwner(challengeId: String): Result<Unit> {
        if (!isVerifiedOwnerSignedIn()) {
            return Result.failure(
                SecurityException("Sign in with the verified owner Google account ($OWNER_ADMIN_EMAIL) to delete any group.")
            )
        }
        val firestore = db ?: return Result.failure(
            IllegalStateException("Cloud database is not configured in this build.")
        )
        return try {
            val chRef = firestore.collection("challenges").document(challengeId)
            val subcollections = listOf("participants", "tasks", "completions", "activityEvents")
            for (sub in subcollections) {
                val snap = chRef.collection(sub).limit(400).get().await()
                if (!snap.isEmpty) {
                    snap.documents.chunked(400).forEach { chunk ->
                        val batch = firestore.batch()
                        chunk.forEach { d -> batch.delete(d.reference) }
                        batch.commit().await()
                    }
                }
            }
            chRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "challenges/$challengeId")
            Result.failure(e)
        }
    }

    suspend fun deleteUnusedGroupsAsOwner(groups: List<OwnerGroupSummary>): Result<Int> {
        if (!isVerifiedOwnerSignedIn()) {
            return Result.failure(
                SecurityException("Sign in with the verified owner Google account ($OWNER_ADMIN_EMAIL) to purge unused groups.")
            )
        }
        val unused = groups.filter { it.isUnused }
        var deleted = 0
        for (group in unused) {
            deleteGroupAsOwner(group.id).onSuccess { deleted++ }
        }
        return Result.success(deleted)
    }

    suspend fun fetchAllFeedPostsForOwner(): Result<List<FeedPost>> {
        if (!isVerifiedOwnerSignedIn()) {
            return Result.failure(
                SecurityException("Sign in with the verified owner Google account to moderate community posts.")
            )
        }
        val firestore = db ?: return Result.failure(
            IllegalStateException("Cloud database is not configured in this build.")
        )
        return try {
            val snap = firestore.collection("feedPosts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .get()
                .await()
            val posts = snap.toObjects(FeedPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(posts)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "feedPosts")
            Result.failure(e)
        }
    }

    suspend fun deleteFeedPostAsOwner(postId: String): Result<Unit> {
        if (!isVerifiedOwnerSignedIn()) {
            return Result.failure(
                SecurityException("Sign in with the verified owner Google account ($OWNER_ADMIN_EMAIL) to delete posts.")
            )
        }
        val firestore = db ?: return Result.failure(
            IllegalStateException("Cloud database is not configured in this build.")
        )
        return try {
            firestore.collection("feedPosts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "feedPosts/$postId")
            Result.failure(e)
        }
    }

    suspend fun deleteUserTelemetryAsOwner(userId: String): Result<Unit> {
        if (!isVerifiedOwnerSignedIn()) {
            return Result.failure(
                SecurityException("Sign in with the verified owner Google account to remove telemetry entries.")
            )
        }
        val firestore = db ?: return Result.failure(
            IllegalStateException("Cloud database is not configured in this build.")
        )
        return try {
            firestore.collection("appUsage").document(userId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "appUsage/$userId")
            Result.failure(e)
        }
    }

    private fun toTelemetryDoc(doc: DocumentSnapshot): AppUsageTelemetryDoc? {
        val uid = doc.getString("userId") ?: doc.id
        if (uid.isBlank()) return null
        return AppUsageTelemetryDoc(
            userId = uid,
            displayName = doc.getString("displayName") ?: "Athlete",
            email = doc.getString("email") ?: "",
            watchBrand = doc.getString("watchBrand") ?: "None",
            daysUsed = (doc.getLong("daysUsed") ?: 1L).toInt(),
            totalOpens = (doc.getLong("totalOpens") ?: 1L).toInt(),
            lastOpenedAtMs = doc.getLong("lastOpenedAtMs") ?: 0L,
            lastDateKey = doc.getString("lastDateKey") ?: "",
            lastActivity = doc.getString("lastActivity") ?: "Active",
            activitiesCount = (doc.getLong("activitiesCount") ?: 0L).toInt()
        )
    }
}
