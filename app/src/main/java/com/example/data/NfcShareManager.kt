package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.nio.charset.StandardCharsets

enum class NfcStatus {
    READY,
    DISABLED,
    NOT_SUPPORTED
}

enum class JimkuShareType(val wireName: String, val displayName: String) {
    WORKOUT_ROUTINE("routine", "Workout Routine"),
    ATHLETE_CARD("athlete_card", "Athlete Card & Stats"),
    CHALLENGE("challenge", "Fitness Challenge")
}

data class JimkuNfcPayload(
    val id: String,
    val type: JimkuShareType,
    val title: String,
    val subtitle: String,
    val senderName: String,
    val payloadJson: String,
    val timestampEpochMs: Long = System.currentTimeMillis()
) {
    fun serialize(): String {
        val root = JSONObject()
        root.put("id", id)
        root.put("type", type.wireName)
        root.put("title", title)
        root.put("subtitle", subtitle)
        root.put("senderName", senderName)
        root.put("payloadJson", payloadJson)
        root.put("timestampEpochMs", timestampEpochMs)
        return root.toString()
    }

    companion object {
        const val MIME_TYPE = "application/vnd.com.example.jimku.share"

        fun deserialize(jsonStr: String): JimkuNfcPayload? {
            return try {
                val root = JSONObject(jsonStr)
                val typeStr = root.optString("type", "routine")
                val resolvedType = JimkuShareType.entries.firstOrNull { it.wireName == typeStr }
                    ?: JimkuShareType.WORKOUT_ROUTINE
                JimkuNfcPayload(
                    id = root.optString("id", System.currentTimeMillis().toString()),
                    type = resolvedType,
                    title = root.optString("title", "Jimku Workout"),
                    subtitle = root.optString("subtitle", "Shared via Touch to Share"),
                    senderName = root.optString("senderName", "Nearby Athlete"),
                    payloadJson = root.optString("payloadJson", "{}"),
                    timestampEpochMs = root.optLong("timestampEpochMs", System.currentTimeMillis())
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}

data class NfcGlowEvent(
    val payload: JimkuNfcPayload,
    val isSender: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

object NfcShareManager {
    private val _activePayloadToShare = MutableStateFlow<JimkuNfcPayload?>(null)
    val activePayloadToShare = _activePayloadToShare.asStateFlow()

    private val _glowEvents = MutableSharedFlow<NfcGlowEvent>(extraBufferCapacity = 8)
    val glowEvents = _glowEvents.asSharedFlow()

    private val _receivedPayloads = MutableSharedFlow<JimkuNfcPayload>(extraBufferCapacity = 8)
    val receivedPayloads = _receivedPayloads.asSharedFlow()

    fun checkNfcStatus(context: Context): NfcStatus {
        val hasNfcFeature = context.packageManager.hasSystemFeature(PackageManager.FEATURE_NFC)
        if (!hasNfcFeature) return NfcStatus.NOT_SUPPORTED
        val adapter = try {
            NfcAdapter.getDefaultAdapter(context)
        } catch (_: Exception) {
            null
        } ?: return NfcStatus.NOT_SUPPORTED

        return if (adapter.isEnabled) NfcStatus.READY else NfcStatus.DISABLED
    }

    fun setOutgoingPayload(payload: JimkuNfcPayload?) {
        _activePayloadToShare.value = payload
    }

    fun buildDefaultRoutinePayload(
        routineId: String = "hypertrophy_fullbody",
        title: String = "ColorOS Full-Body Hypertrophy",
        subtitle: String = "4 exercises • Chest, Legs, Arms • 45 min",
        senderName: String = "Athlete"
    ): JimkuNfcPayload {
        val routineJson = JSONObject().apply {
            put("routineId", routineId)
            put("title", title)
            put("focusArea", "Full Body")
            put("exercisesCount", 4)
            put("difficulty", "Intermediate")
        }
        return JimkuNfcPayload(
            id = routineId,
            type = JimkuShareType.WORKOUT_ROUTINE,
            title = title,
            subtitle = subtitle,
            senderName = senderName,
            payloadJson = routineJson.toString()
        )
    }

    fun buildDefaultAthleteCardPayload(
        athleteName: String,
        streakDays: Long,
        totalWorkouts: Long
    ): JimkuNfcPayload {
        val cardJson = JSONObject().apply {
            put("name", athleteName)
            put("streak", streakDays)
            put("workouts", totalWorkouts)
            put("badge", "Thor Thunder Master")
        }
        return JimkuNfcPayload(
            id = "athlete_${System.currentTimeMillis()}",
            type = JimkuShareType.ATHLETE_CARD,
            title = "$athleteName's Athlete Card",
            subtitle = "Streak: $streakDays days • $totalWorkouts sessions logged",
            senderName = athleteName,
            payloadJson = cardJson.toString()
        )
    }

    fun buildDefaultChallengePayload(
        challengeTitle: String = "30-Day Beast Mode",
        targetDays: Int = 30
    ): JimkuNfcPayload {
        val challengeJson = JSONObject().apply {
            put("title", challengeTitle)
            put("days", targetDays)
            put("reward", "Thor Titanium Crest")
        }
        return JimkuNfcPayload(
            id = "challenge_${System.currentTimeMillis()}",
            type = JimkuShareType.CHALLENGE,
            title = challengeTitle,
            subtitle = "Goal: $targetDays consecutive days of training",
            senderName = "Jimku Community",
            payloadJson = challengeJson.toString()
        )
    }

    fun createNdefMessage(payload: JimkuNfcPayload, packageName: String): NdefMessage {
        val dataBytes = payload.serialize().toByteArray(StandardCharsets.UTF_8)
        val mimeRecord = NdefRecord.createMime(JimkuNfcPayload.MIME_TYPE, dataBytes)
        val appRecord = NdefRecord.createApplicationRecord(packageName)
        return NdefMessage(arrayOf(mimeRecord, appRecord))
    }

    fun parseNdefIntent(intent: Intent?): JimkuNfcPayload? {
        if (intent == null) return null
        val action = intent.action ?: return null
        if (action != NfcAdapter.ACTION_NDEF_DISCOVERED &&
            action != NfcAdapter.ACTION_TECH_DISCOVERED &&
            action != NfcAdapter.ACTION_TAG_DISCOVERED
        ) {
            return null
        }

        val rawMsgs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES, android.os.Parcelable::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)
        } ?: return null

        for (rawMsg in rawMsgs) {
            val ndefMsg = rawMsg as? NdefMessage ?: continue
            val parsed = parseNdefMessage(ndefMsg)
            if (parsed != null) return parsed
        }
        return null
    }

    fun parseNdefMessage(ndefMsg: NdefMessage): JimkuNfcPayload? {
        for (record in ndefMsg.records) {
            val payloadBytes = record.payload ?: continue
            val text = String(payloadBytes, StandardCharsets.UTF_8)
            val parsed = JimkuNfcPayload.deserialize(text)
            if (parsed != null) return parsed
        }
        return null
    }

    fun triggerSuccessfulShare(context: Context, payload: JimkuNfcPayload, isSender: Boolean) {
        performColorOsHapticPulse(context)
        _glowEvents.tryEmit(NfcGlowEvent(payload, isSender))
        if (!isSender) {
            _receivedPayloads.tryEmit(payload)
        }
    }

    fun performColorOsHapticPulse(context: Context) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    // ColorOS 17 signature rhythmic double heartbeat tap (soft cue then crisp confirmation)
                    val timings = longArrayOf(0, 45, 70, 65)
                    val amplitudes = intArrayOf(0, 160, 0, 255)
                    val effect = VibrationEffect.createWaveform(timings, amplitudes, -1)
                    vibrator.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(longArrayOf(0, 50, 70, 60), -1)
                }
            }
        } catch (_: Exception) {
            // Ignore if vibration fails or is unsupported
        }
    }
}
