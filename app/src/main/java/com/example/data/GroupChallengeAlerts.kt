package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class JoinedChallengeSummary(
    val id: String,
    val title: String,
    val startMs: Long,
    val durationDays: Long,
    val tasksLeft: Long
) {
    fun pendingDaysLeft(nowMs: Long = System.currentTimeMillis()): Long {
        val elapsedDays = ((nowMs - startMs).coerceAtLeast(0L) / 86_400_000L)
        return (durationDays - elapsedDays).coerceAtLeast(0L)
    }
}

/**
 * Persists joined group challenge metadata for daily pending-days reminders
 * and deduplicates real-time group activity notification alerts across restarts.
 */
object GroupChallengeAlertCache {
    private const val PREFS_NAME = "jimku_group_challenge_prefs"
    private const val KEY_JOINED = "joined_challenges_json"
    private const val KEY_SEEN_EVENTS = "seen_event_ids"
    private const val KEY_SEEDED_CHALLENGES = "seeded_event_challenges"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadJoinedChallenges(context: Context): List<JoinedChallengeSummary> {
        val raw = prefs(context).getString(KEY_JOINED, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                    val title = obj.optString("title").ifBlank { "Group Challenge" }
                    val startMs = obj.optLong("startMs", System.currentTimeMillis())
                    val durationDays = obj.optLong("durationDays", 30L).coerceAtLeast(1L)
                    val tasksLeft = obj.optLong("tasksLeft", 0L).coerceAtLeast(0L)
                    add(JoinedChallengeSummary(id, title, startMs, durationDays, tasksLeft))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun upsertJoinedChallenge(context: Context, summary: JoinedChallengeSummary) {
        val current = loadJoinedChallenges(context).filterNot { it.id == summary.id } + summary
        saveJoinedChallenges(context, current)
        ReminderScheduler.scheduleGroupChallengeDailyReminder(context, hour = 9, minute = 0)
    }

    fun saveJoinedChallenges(context: Context, list: List<JoinedChallengeSummary>) {
        val arr = JSONArray()
        list.take(25).forEach { item ->
            arr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("title", item.title)
                    .put("startMs", item.startMs)
                    .put("durationDays", item.durationDays)
                    .put("tasksLeft", item.tasksLeft)
            )
        }
        prefs(context).edit().putString(KEY_JOINED, arr.toString()).apply()
        if (list.isEmpty()) {
            ReminderScheduler.cancelGroupChallengeDailyReminder(context)
        }
    }

    /**
     * Marks initial events already in Firestore as seen when a challenge listener first attaches
     * so opening the app never floods the user with old notifications.
     */
    fun seedSeenIfNeeded(context: Context, challengeId: String, existingEventIds: Collection<String>): Boolean {
        val p = prefs(context)
        val seeded = (p.getStringSet(KEY_SEEDED_CHALLENGES, emptySet()) ?: emptySet()).toMutableSet()
        if (seeded.contains(challengeId)) return false
        val seen = (p.getStringSet(KEY_SEEN_EVENTS, emptySet()) ?: emptySet()).toMutableSet()
        seen.addAll(existingEventIds)
        val trimmed = if (seen.size > 400) seen.toList().takeLast(400).toSet() else seen
        seeded.add(challengeId)
        p.edit()
            .putStringSet(KEY_SEEN_EVENTS, trimmed)
            .putStringSet(KEY_SEEDED_CHALLENGES, seeded)
            .apply()
        return true
    }

    /**
     * Claims an event ID atomically in SharedPreferences. Returns true only the FIRST time.
     */
    fun claimEventNotification(context: Context, eventId: String): Boolean {
        if (eventId.isBlank()) return false
        val p = prefs(context)
        val seen = (p.getStringSet(KEY_SEEN_EVENTS, emptySet()) ?: emptySet()).toMutableSet()
        if (seen.contains(eventId)) return false
        seen.add(eventId)
        val trimmed = if (seen.size > 400) seen.toList().takeLast(400).toSet() else seen
        p.edit().putStringSet(KEY_SEEN_EVENTS, trimmed).apply()
        return true
    }

    fun formatActivityNotification(event: ChallengeActivityEvent): Pair<String, String> {
        val group = event.groupName.ifBlank { "Group Challenge" }
        val actor = event.actorName.ifBlank { "A teammate" }
        val task = event.taskTitle.ifBlank { "an activity" }
        val leftText = if (event.tasksLeftCount > 0L) {
            "${event.tasksLeftCount} left to go for this group challenge."
        } else {
            "All activities complete for this group challenge!"
        }
        return when (event.eventType) {
            "TASK_COMPLETED" -> "$group • Task Completed" to "$actor completed \"$task\". $leftText"
            "TASK_ADDED" -> "$group • New Activity Added" to "$actor added \"$task\". $leftText"
            "JOINED" -> "$group • New Member Joined" to "$actor joined the group challenge! $leftText"
            else -> "$group • Activity Updated" to "$actor updated \"$task\". $leftText"
        }
    }

    fun buildDailyPendingDaysMessage(context: Context): Pair<String, String>? {
        val active = loadJoinedChallenges(context)
            .map { it to it.pendingDaysLeft() }
            .filter { (item, daysLeft) -> daysLeft > 0L || item.tasksLeft > 0L }
        if (active.isEmpty()) return null
        if (active.size == 1) {
            val (ch, daysLeft) = active.first()
            val taskNote = if (ch.tasksLeft > 0L) " • ${ch.tasksLeft} activities left" else ""
            return "Group Challenge Reminder: ${ch.title}" to
                "$daysLeft day${if (daysLeft == 1L) "" else "s"} pending to complete \"${ch.title}\"$taskNote. Open Jimku Polam and log today's session!"
        }
        val summary = active.take(3).joinToString(" • ") { (ch, daysLeft) ->
            val tasks = if (ch.tasksLeft > 0L) ", ${ch.tasksLeft} left" else ""
            "${ch.title}: ${daysLeft}d pending$tasks"
        }
        return "${active.size} Group Challenges Pending" to "$summary. Tap to update your progress today!"
    }
}
