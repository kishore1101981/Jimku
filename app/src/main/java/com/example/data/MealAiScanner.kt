package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "MealAiScanner"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class MealAiScanner {

    private val mealSchema = Schema.obj(
        properties = mapOf(
            "mealName" to Schema.string(description = "Concise dish or meal title"),
            "calories" to Schema.integer(description = "Estimated total calories (kcal)"),
            "proteinG" to Schema.double(description = "Estimated protein in grams"),
            "carbsG" to Schema.double(description = "Estimated total carbohydrates in grams"),
            "fatG" to Schema.double(description = "Estimated total fat in grams"),
            "fiberG" to Schema.double(description = "Estimated dietary fiber in grams"),
            "items" to Schema.array(
                items = Schema.string(),
                description = "Detected food items with rough portion estimates"
            ),
            "confidenceNote" to Schema.string(description = "Short note on visual estimate caveats")
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = mealSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun resizeForUpload(bitmap: Bitmap): Bitmap {
        val maxDim = 1024
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDim && h <= maxDim) return bitmap
        val scale = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
        return Bitmap.createScaledBitmap(bitmap, (w * scale).toInt(), (h * scale).toInt(), true)
    }

    suspend fun analyzeMealPhoto(bitmap: Bitmap, extraHint: String = ""): MealMacroEstimate {
        val prepared = resizeForUpload(bitmap)
        val prompt = content {
            image(prepared)
            text(
                buildString {
                    append("Estimate the nutritional macros for the meal shown in this photo. ")
                    append("Provide realistic portion-based estimates for calories, proteinG, carbsG, fatG, fiberG, ")
                    append("list detected items with rough portions, and give a concise confidenceNote.")
                    if (extraHint.isNotBlank()) {
                        append(" User note: ").append(extraHint.trim())
                    }
                }
            )
        }

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI returned an empty nutrition response.")
        }

        val json = JSONObject(jsonText)
        val itemsArr = json.optJSONArray("items")
        val items = if (itemsArr != null) {
            (0 until itemsArr.length()).map { itemsArr.optString(it) }.filter { it.isNotBlank() }
        } else {
            emptyList()
        }

        return MealMacroEstimate(
            mealName = json.optString("mealName", "Scanned Meal").ifBlank { "Scanned Meal" },
            calories = json.optInt("calories", 0).coerceIn(0, 10000),
            proteinG = json.optDouble("proteinG", 0.0).coerceIn(0.0, 500.0),
            carbsG = json.optDouble("carbsG", 0.0).coerceIn(0.0, 1000.0),
            fatG = json.optDouble("fatG", 0.0).coerceIn(0.0, 500.0),
            fiberG = json.optDouble("fiberG", 0.0).coerceIn(0.0, 200.0),
            items = items,
            confidenceNote = json.optString("confidenceNote", "Visual portion estimate")
        )
    }
}
