package com.example.data

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.launch
import java.io.File
import java.io.InputStream
import java.security.KeyStore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object ReportExporter {
    fun shareCsvAndReport(
        context: Context,
        displayName: String,
        workouts: List<WorkoutLog>,
        prs: List<PersonalRecord>,
        healthLogs: List<HealthDailyLog>,
        meals: List<MealLog>,
        asTrainerSummary: Boolean
    ) {
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val fileName = if (asTrainerSummary) "ironcore_trainer_report_$stamp.txt" else "ironcore_export_$stamp.csv"
        val file = File(exportsDir, fileName)

        val content = if (asTrainerSummary) {
            buildTrainerReport(displayName, workouts, prs, healthLogs, meals)
        } else {
            buildCsv(workouts, prs, healthLogs, meals)
        }
        file.writeText(content)

        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val mime = if (asTrainerSummary) "text/plain" else "text/csv"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, if (asTrainerSummary) "IronCore Trainer Report" else "IronCore Data Export")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export IronCore Report"))
    }

    private fun buildTrainerReport(
        name: String,
        workouts: List<WorkoutLog>,
        prs: List<PersonalRecord>,
        healthLogs: List<HealthDailyLog>,
        meals: List<MealLog>
    ): String = buildString {
        appendLine("IRONCORE — ATHLETE & TRAINER REPORT")
        appendLine("Athlete: $name")
        appendLine("Generated: ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())}")
        appendLine("=============================================")
        appendLine()
        appendLine("PERSONAL RECORDS (${prs.size})")
        if (prs.isEmpty()) appendLine("- No PRs recorded yet.")
        prs.take(20).forEach {
            appendLine("- ${it.exerciseName} [${it.focusArea}]: ${it.value} ${it.unit} x ${it.reps} reps")
        }
        appendLine()
        appendLine("RECENT WORKOUTS (${workouts.size})")
        if (workouts.isEmpty()) appendLine("- No workouts logged yet.")
        workouts.take(20).forEach {
            val mins = it.durationSeconds / 60
            appendLine("- ${it.routineName}: ${mins}m | ${it.setsCompleted} sets | ${it.totalVolumeKg.toInt()} kg vol | ${it.caloriesBurned} kcal")
        }
        appendLine()
        appendLine("RECENT HEALTH METRICS (${healthLogs.size})")
        healthLogs.take(10).forEach {
            appendLine("- ${it.dateKey}: Weight ${it.weightKg}kg | Steps ${it.steps} | Water ${it.waterMl}ml | HR ${it.heartRateBpm}bpm | Sleep ${it.sleepHours}h")
        }
        appendLine()
        appendLine("RECENT MEALS (${meals.size})")
        meals.take(15).forEach {
            appendLine("- ${it.dateKey} ${it.mealName}: ${it.calories} kcal (P:${it.proteinG.toInt()}g C:${it.carbsG.toInt()}g F:${it.fatG.toInt()}g)")
        }
    }

    private fun buildCsv(
        workouts: List<WorkoutLog>,
        prs: List<PersonalRecord>,
        healthLogs: List<HealthDailyLog>,
        meals: List<MealLog>
    ): String = buildString {
        appendLine("SECTION,NAME,FOCUS_OR_DATE,METRIC_1,METRIC_2,METRIC_3,EXTRA")
        workouts.forEach {
            appendLine("WORKOUT,\"${it.routineName.replace("\"", "'")}\",${it.focusArea},${it.durationSeconds}s,${it.setsCompleted}sets,${it.totalVolumeKg}kg,${it.caloriesBurned}kcal")
        }
        prs.forEach {
            appendLine("PR,\"${it.exerciseName.replace("\"", "'")}\",${it.focusArea},${it.value},${it.unit},${it.reps},")
        }
        healthLogs.forEach {
            appendLine("HEALTH,${it.dateKey},WEIGHT_STEPS_WATER,${it.weightKg},${it.steps},${it.waterMl},${it.heartRateBpm}bpm/${it.sleepHours}h")
        }
        meals.forEach {
            appendLine("MEAL,\"${it.mealName.replace("\"", "'")}\",${it.dateKey},${it.calories}kcal,P${it.proteinG},C${it.carbsG},F${it.fatG}")
        }
    }

    fun shareWorkoutText(context: Context, title: String, summary: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        context.startActivity(Intent.createChooser(intent, "Share Workout"))
    }
}

object LocalPhotoVault {
    private const val KEY_ALIAS = "ironcore_vault_aes_key"
    private const val DIR_NAME = "progress_vault"

    private fun getOrCreateKey(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = ks.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
        if (existing != null) return existing.secretKey

        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
        )
        return gen.generateKey()
    }

    /** Saves a user-selected progress photo encrypted at rest via Android Keystore AES-256-GCM. */
    fun saveEncryptedPhoto(context: Context, uri: Uri, fileName: String): Boolean = try {
        val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
        val input: InputStream = context.contentResolver.openInputStream(uri) ?: return false
        val plainBytes = input.use { it.readBytes() }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plainBytes)
        File(dir, fileName).outputStream().use { out ->
            out.write(iv.size)
            out.write(iv)
            out.write(encrypted)
        }
        true
    } catch (_: Exception) {
        false
    }

    /** Decrypts a stored progress photo into memory bytes (never written plaintext to disk). */
    fun loadDecryptedBytes(context: Context, fileName: String): ByteArray? = try {
        val file = File(File(context.filesDir, DIR_NAME), fileName)
        if (!file.exists()) return null
        val bytes = file.readBytes()
        if (bytes.size < 13) return null
        val ivLen = bytes[0].toInt() and 0xFF
        val iv = bytes.copyOfRange(1, 1 + ivLen)
        val cipherData = bytes.copyOfRange(1 + ivLen, bytes.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
        cipher.doFinal(cipherData)
    } catch (_: Exception) {
        null
    }
}

object ReminderScheduler {
    const val CHANNEL_ID = "ironcore_daily_reminders"
    const val INACTIVITY_CHANNEL_ID = "jimku_inactivity_motivation"
    const val UPDATES_CHANNEL_ID = "jimku_app_updates"
    const val GROUP_CHALLENGE_CHANNEL_ID = "jimku_group_challenges"
    const val ACTION_DAILY_REMINDER = "com.example.ACTION_DAILY_REMINDER"
    const val ACTION_INACTIVITY_CHECK = "com.example.ACTION_INACTIVITY_CHECK"
    const val ACTION_APP_UPDATE_CHECK = "com.example.ACTION_APP_UPDATE_CHECK"
    const val ACTION_GROUP_CHALLENGE_REMINDER = "com.example.ACTION_GROUP_CHALLENGE_REMINDER"
    const val EXTRA_OPEN_CHALLENGES_TAB = "open_challenges_tab"
    private const val REQUEST_CODE = 4401
    private const val INACTIVITY_REQUEST_CODE = 4402
    private const val UPDATE_CHECK_REQUEST_CODE = 4403
    private const val GROUP_REMINDER_REQUEST_CODE = 4404
    private const val AUTO_UPDATE_JOB_ID = 4410
    private const val UPDATE_ALARM_PREFS = "jimku_update_scheduler_prefs"
    private const val KEY_NEXT_ALARM_TRIGGER_MS = "next_alarm_trigger_ms"
    private const val INACTIVITY_NOTIF_ID = 1002
    private const val UPDATE_NOTIF_ID = 1003
    private const val GROUP_DAILY_NOTIF_ID = 1004

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(NotificationManager::class.java)
            if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Daily Workout Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Keep your Jimku Polam training streak alive."
                }
                mgr.createNotificationChannel(channel)
            }
            if (mgr.getNotificationChannel(INACTIVITY_CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    INACTIVITY_CHANNEL_ID,
                    "Daily Motivation Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Motivational nudge when you haven't opened Jimku Polam today."
                }
                mgr.createNotificationChannel(channel)
            }
            if (mgr.getNotificationChannel(UPDATES_CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    UPDATES_CHANNEL_ID,
                    "App Update Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts when a new Jimku Polam version is ready to download or install."
                }
                mgr.createNotificationChannel(channel)
            }
            if (mgr.getNotificationChannel(GROUP_CHALLENGE_CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    GROUP_CHALLENGE_CHANNEL_ID,
                    "Group Challenge Updates",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Live task completions, member joins, and daily pending-days reminders for your group challenges."
                }
                mgr.createNotificationChannel(channel)
            }
        }
    }

    fun showGroupActivityNotification(
        context: Context,
        title: String,
        body: String,
        notificationId: Int = (2000 + (System.currentTimeMillis() % 5000).toInt())
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_CHALLENGES_TAB, true)
        }
        val pi = PendingIntent.getActivity(
            context,
            30 + (notificationId % 20),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, GROUP_CHALLENGE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_frosted)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun scheduleGroupChallengeDailyReminder(context: Context, hour: Int = 9, minute: Int = 0) {
        try {
            ensureChannel(context)
            val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_GROUP_CHALLENGE_REMINDER
            }
            val pi = PendingIntent.getBroadcast(
                context,
                GROUP_REMINDER_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
                set(Calendar.MINUTE, minute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                if (before(Calendar.getInstance())) add(Calendar.DAY_OF_YEAR, 1)
            }
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pi
            )
        } catch (_: Exception) {
            // Gracefully skip on restricted OEM devices
        }
    }

    fun cancelGroupChallengeDailyReminder(context: Context) {
        try {
            val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_GROUP_CHALLENGE_REMINDER
            }
            val pi = PendingIntent.getBroadcast(
                context,
                GROUP_REMINDER_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pi)
        } catch (_: Exception) {
            // Ignore cancel failure
        }
    }

    const val EXTRA_AUTO_START_UPDATE = "auto_start_app_update"

    fun showAppUpdateNotification(
        context: Context,
        title: String,
        body: String,
        notificationId: Int = UPDATE_NOTIF_ID
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("open_app_update_sheet", true)
        }
        val pi = PendingIntent.getActivity(
            context,
            20,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val installNowIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("open_app_update_sheet", true)
            putExtra(EXTRA_AUTO_START_UPDATE, true)
        }
        val installNowPi = PendingIntent.getActivity(
            context,
            21,
            installNowIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, UPDATES_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_frosted)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun scheduleAutoUpdateCheck(context: Context, intervalHours: Long = 2L) {
        val appCtx = context.applicationContext
        val intervalMs = (intervalHours.coerceAtLeast(1L)) * 60L * 60L * 1000L
        try {
            ensureChannel(appCtx)
            val jobScheduler = appCtx.getSystemService(JobScheduler::class.java)
            if (jobScheduler != null) {
                val alreadyScheduled = jobScheduler.getPendingJob(AUTO_UPDATE_JOB_ID) != null
                if (!alreadyScheduled) {
                    val job = JobInfo.Builder(
                        AUTO_UPDATE_JOB_ID,
                        ComponentName(appCtx, AutoUpdateJobService::class.java)
                    )
                        .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                        .setPersisted(true)
                        .setPeriodic(intervalMs, 30L * 60L * 1000L)
                        .build()
                    jobScheduler.schedule(job)
                }
            }
        } catch (_: Exception) {
            // Fall through to AlarmManager backup below
        }
        try {
            ensureChannel(appCtx)
            val alarmManager = appCtx.getSystemService(AlarmManager::class.java) ?: return
            val prefs = appCtx.getSharedPreferences(UPDATE_ALARM_PREFS, Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()
            val savedNext = prefs.getLong(KEY_NEXT_ALARM_TRIGGER_MS, 0L)
            // Never reset an active future alarm every time the user opens the app
            if (savedNext > now + 60_000L && savedNext <= now + intervalMs * 2L) {
                return
            }
            val triggerAt = now + intervalMs
            prefs.edit().putLong(KEY_NEXT_ALARM_TRIGGER_MS, triggerAt).apply()
            val intent = Intent(appCtx, ReminderReceiver::class.java).apply {
                action = ACTION_APP_UPDATE_CHECK
            }
            val pi = PendingIntent.getBroadcast(
                appCtx,
                UPDATE_CHECK_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                intervalMs,
                pi
            )
        } catch (_: Exception) {
            // Gracefully skip scheduling on restricted OEM devices
        }
    }

    fun cancelAutoUpdateCheck(context: Context) {
        val appCtx = context.applicationContext
        try {
            appCtx.getSystemService(JobScheduler::class.java)?.cancel(AUTO_UPDATE_JOB_ID)
        } catch (_: Exception) {
        }
        try {
            appCtx.getSharedPreferences(UPDATE_ALARM_PREFS, Context.MODE_PRIVATE)
                .edit().remove(KEY_NEXT_ALARM_TRIGGER_MS).apply()
            val alarmManager = appCtx.getSystemService(AlarmManager::class.java) ?: return
            val intent = Intent(appCtx, ReminderReceiver::class.java).apply {
                action = ACTION_APP_UPDATE_CHECK
            }
            val pi = PendingIntent.getBroadcast(
                appCtx,
                UPDATE_CHECK_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pi)
        } catch (_: Exception) {
            // Gracefully ignore cancel failure
        }
    }

    fun scheduleDaily(context: Context, hour: Int, minute: Int) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_DAILY_REMINDER
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) add(Calendar.DAY_OF_YEAR, 1)
        }
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_DAILY_REMINDER
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }

    fun scheduleInactivityCheck(context: Context, hour: Int = 19, minute: Int = 0) {
        try {
            ensureChannel(context)
            val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_INACTIVITY_CHECK
            }
            val pi = PendingIntent.getBroadcast(
                context,
                INACTIVITY_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
                set(Calendar.MINUTE, minute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                if (before(Calendar.getInstance())) add(Calendar.DAY_OF_YEAR, 1)
            }
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pi
            )
        } catch (_: Exception) {
            // Gracefully skip scheduling on restricted OEM devices
        }
    }

    fun cancelInactivityCheck(context: Context) {
        try {
            val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_INACTIVITY_CHECK
            }
            val pi = PendingIntent.getBroadcast(
                context,
                INACTIVITY_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pi)
        } catch (_: Exception) {
            // Gracefully ignore cancel failure
        }
    }

    fun showMotivationalNotification(context: Context, isTest: Boolean = false): Boolean {
        ensureChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pi = PendingIntent.getActivity(
            context,
            10,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val quote = ExerciseCatalog.quotes[
            (Calendar.getInstance().get(Calendar.DAY_OF_YEAR) + if (isTest) 1 else 0) %
                ExerciseCatalog.quotes.size
        ]
        val title = if (isTest) {
            "Jimku Polam • Daily Comeback Test"
        } else {
            "We Miss You on the Iron Today!"
        }
        val body = if (isTest) {
            "Don't break your streak! \"${quote.quote}\" — ${quote.author}"
        } else {
            "Open Jimku Polam to keep your daily streak alive. \"${quote.quote}\" — ${quote.author}"
        }
        val notification = NotificationCompat.Builder(context, INACTIVITY_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_frosted)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(INACTIVITY_NOTIF_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            ReminderScheduler.ACTION_INACTIVITY_CHECK -> {
                if (AppUsageTracker.isInactivityAlertsEnabled(context) &&
                    !AppUsageTracker.hasOpenedToday(context)
                ) {
                    ReminderScheduler.showMotivationalNotification(context, isTest = false)
                }
                return
            }
            ReminderScheduler.ACTION_GROUP_CHALLENGE_REMINDER -> {
                val msg = GroupChallengeAlertCache.buildDailyPendingDaysMessage(context)
                if (msg != null) {
                    ReminderScheduler.showGroupActivityNotification(
                        context = context,
                        title = msg.first,
                        body = msg.second,
                        notificationId = 1004
                    )
                }
                return
            }
            ReminderScheduler.ACTION_APP_UPDATE_CHECK -> {
                val pendingResult = goAsync()
                val appCtx = context.applicationContext
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    try {
                        runBackgroundUpdateCheckAndNotify(appCtx)
                    } finally {
                        pendingResult.finish()
                    }
                }
                return
            }
        }

        ReminderScheduler.ensureChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pi = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val quote = ExerciseCatalog.quotes[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % ExerciseCatalog.quotes.size]
        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_frosted)
            .setContentTitle("Time to Hit the Iron")
            .setContentText("\"${quote.quote}\" — ${quote.author}")
            .setStyle(NotificationCompat.BigTextStyle().bigText("\"${quote.quote}\" — ${quote.author}"))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(1001, notification)
        } catch (_: SecurityException) {
            // Permission not granted
        }
    }
}

internal suspend fun runBackgroundUpdateCheckAndNotify(appCtx: Context): Boolean {
    if (!GitHubReleaseChecker.isBackgroundAlertsEnabled(appCtx)) return true
    val repo = GitHubReleaseChecker.resolveEffectiveRepo(appCtx)
    if (repo.isEmpty()) return true
    val release = GitHubReleaseChecker.fetchLatestRelease(repo) ?: return false
    if (!release.isNewer) return true

    val silentAllowed = GitHubReleaseChecker.isSilentDownloadEnabled(appCtx)
    val cached = if (silentAllowed && !release.apkDownloadUrl.isNullOrBlank()) {
        JimkuAppUpdateController.downloadReleaseToCacheIfNeeded(appCtx, release)
    } else {
        JimkuAppUpdateController.getValidCachedApkForTag(appCtx, release.tagName)
    }

    if (cached != null) {
        if (!UpdateAlertHistory.isReadyNotified(appCtx, release.tagName)) {
            val posted = ReminderScheduler.showAppUpdateNotification(
                context = appCtx,
                title = "Update Ready for 1-Tap Install: ${release.tagName}",
                body = "Jimku Polam ${release.latestVersionName?.let { "v$it" } ?: release.tagName} downloaded silently. Tap to 1-tap install."
            )
            if (posted) {
                UpdateAlertHistory.markReadyNotified(appCtx, release.tagName)
            }
        }
    } else if (!UpdateAlertHistory.isUpdateNotified(appCtx, release.tagName)) {
        val posted = ReminderScheduler.showAppUpdateNotification(
            context = appCtx,
            title = "New Version Update Available: ${release.tagName}",
            body = "Jimku Polam ${release.latestVersionName?.let { "v$it" } ?: release.tagName} is available (you have v${BuildConfig.VERSION_NAME}). Tap to download & install."
        )
        if (posted) {
            UpdateAlertHistory.markUpdateNotified(appCtx, release.tagName)
        }
    }
    return true
}

class AutoUpdateJobService : JobService() {
    private var job: kotlinx.coroutines.Job? = null

    override fun onStartJob(params: JobParameters?): Boolean {
        val appCtx = applicationContext
        job = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            val ok = try {
                runBackgroundUpdateCheckAndNotify(appCtx)
            } catch (_: Exception) {
                false
            }
            jobFinished(params, !ok)
        }
        return true
    }

    override fun onStopJob(params: JobParameters?): Boolean {
        job?.cancel()
        return true
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val appCtx = context.applicationContext
            if (GitHubReleaseChecker.isBackgroundAlertsEnabled(appCtx)) {
                ReminderScheduler.scheduleAutoUpdateCheck(appCtx, intervalHours = 2L)
            }
        }
    }
}
