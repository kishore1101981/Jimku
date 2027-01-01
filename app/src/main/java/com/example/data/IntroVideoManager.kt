package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

data class IntroVideoSettings(
    val customVideoPath: String? = null,
    val customVideoLabel: String = "",
    val customVideoSizeBytes: Long = 0L,
    val customVideoDurationMs: Long = 0L,
    val useCustomForBackdrop: Boolean = true,
    val backgroundVideoLoopEnabled: Boolean = true
) {
    val activeCustomPath: String?
        get() = customVideoPath?.takeIf { path ->
            val f = File(path)
            f.exists() && f.length() > 0L
        }

    val hasCustomVideo: Boolean
        get() = activeCustomPath != null
}

/**
 * Stores and manages a user-selected opening app video inside app-private storage.
 * Uses zero storage permissions — videos are picked via Android Photo Picker (PickVisualMedia).
 */
object IntroVideoManager {
    private const val PREFS_NAME = "jimku_intro_video_prefs"
    private const val KEY_PATH = "custom_video_path"
    private const val KEY_LABEL = "custom_video_label"
    private const val KEY_SIZE = "custom_video_size_bytes"
    private const val KEY_DURATION = "custom_video_duration_ms"
    private const val KEY_USE_BACKDROP = "use_custom_for_backdrop"
    private const val KEY_BACKDROP_LOOP_ENABLED = "background_video_loop_enabled"
    private const val CUSTOM_FILE_NAME = "custom_intro_video.mp4"
    private const val TEMP_FILE_NAME = "custom_intro_video.tmp"
    private const val MAX_VIDEO_BYTES = 250L * 1024L * 1024L

    @Volatile
    private var stateFlow: MutableStateFlow<IntroVideoSettings>? = null

    fun observe(context: Context): StateFlow<IntroVideoSettings> {
        val existing = stateFlow
        if (existing != null) return existing.asStateFlow()
        return synchronized(this) {
            stateFlow ?: MutableStateFlow(readFromPrefs(context.applicationContext)).also {
                stateFlow = it
            }
        }.asStateFlow()
    }

    private fun readFromPrefs(context: Context): IntroVideoSettings {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawPath = prefs.getString(KEY_PATH, null)
        val validPath = rawPath?.takeIf {
            val f = File(it)
            f.exists() && f.length() > 0L
        }
        return IntroVideoSettings(
            customVideoPath = validPath,
            customVideoLabel = if (validPath != null) prefs.getString(KEY_LABEL, "Custom Video").orEmpty() else "",
            customVideoSizeBytes = if (validPath != null) prefs.getLong(KEY_SIZE, 0L) else 0L,
            customVideoDurationMs = if (validPath != null) prefs.getLong(KEY_DURATION, 0L) else 0L,
            useCustomForBackdrop = prefs.getBoolean(KEY_USE_BACKDROP, true),
            backgroundVideoLoopEnabled = prefs.getBoolean(KEY_BACKDROP_LOOP_ENABLED, true)
        )
    }

    suspend fun saveCustomVideo(context: Context, uri: Uri): Result<IntroVideoSettings> =
        withContext(Dispatchers.IO) {
            val appCtx = context.applicationContext
            val tempFile = File(appCtx.filesDir, TEMP_FILE_NAME)
            val targetFile = File(appCtx.filesDir, CUSTOM_FILE_NAME)
            try {
                // Read display name safely via ContentResolver
                var displayName = "Custom Opening Video"
                var reportedSize = -1L
                appCtx.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                            val name = cursor.getString(nameIdx)?.trim().orEmpty()
                            if (name.isNotEmpty()) displayName = name
                        }
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                            reportedSize = cursor.getLong(sizeIdx)
                        }
                    }
                }

                if (reportedSize > MAX_VIDEO_BYTES) {
                    return@withContext Result.failure(
                        IllegalArgumentException("Video is too large (${formatBytes(reportedSize)}). Please pick a video under 250 MB.")
                    )
                }

                val inputStream = appCtx.contentResolver.openInputStream(uri)
                    ?: return@withContext Result.failure(IllegalStateException("Could not open the selected video."))

                var totalCopied = 0L
                inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            totalCopied += read
                            if (totalCopied > MAX_VIDEO_BYTES) {
                                throw IllegalArgumentException("Video exceeds 250 MB limit. Please pick a shorter clip.")
                            }
                            output.write(buffer, 0, read)
                        }
                        output.flush()
                    }
                }

                if (totalCopied <= 0L) {
                    tempFile.delete()
                    return@withContext Result.failure(IllegalStateException("Selected video file was empty."))
                }

                // Validate video metadata so corrupt files don't break the splash screen
                val retriever = MediaMetadataRetriever()
                val durationMs: Long
                val hasVideo: Boolean
                try {
                    retriever.setDataSource(tempFile.absolutePath)
                    durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull() ?: 0L
                    hasVideo = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)
                        ?.equals("yes", ignoreCase = true) ?: (durationMs > 0L)
                } finally {
                    try {
                        retriever.release()
                    } catch (_: Exception) {
                    }
                }

                if (!hasVideo && durationMs <= 0L) {
                    tempFile.delete()
                    return@withContext Result.failure(
                        IllegalArgumentException("That file does not appear to be a playable video.")
                    )
                }

                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }

                val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val keepBackdrop = prefs.getBoolean(KEY_USE_BACKDROP, true)
                val keepLoopEnabled = prefs.getBoolean(KEY_BACKDROP_LOOP_ENABLED, true)
                prefs.edit()
                    .putString(KEY_PATH, targetFile.absolutePath)
                    .putString(KEY_LABEL, displayName)
                    .putLong(KEY_SIZE, totalCopied)
                    .putLong(KEY_DURATION, durationMs)
                    .apply()

                val updated = IntroVideoSettings(
                    customVideoPath = targetFile.absolutePath,
                    customVideoLabel = displayName,
                    customVideoSizeBytes = totalCopied,
                    customVideoDurationMs = durationMs,
                    useCustomForBackdrop = keepBackdrop,
                    backgroundVideoLoopEnabled = keepLoopEnabled
                )
                ensureFlow(appCtx).value = updated
                Result.success(updated)
            } catch (e: Exception) {
                try {
                    tempFile.delete()
                } catch (_: Exception) {
                }
                Result.failure(e)
            }
        }

    fun setUseCustomForBackdrop(context: Context, enabled: Boolean) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_USE_BACKDROP, enabled).apply()
        val flow = ensureFlow(appCtx)
        flow.value = flow.value.copy(useCustomForBackdrop = enabled)
    }

    fun setBackgroundVideoLoopEnabled(context: Context, enabled: Boolean) {
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_BACKDROP_LOOP_ENABLED, enabled).apply()
        val flow = ensureFlow(appCtx)
        flow.value = flow.value.copy(backgroundVideoLoopEnabled = enabled)
    }

    fun resetToDefault(context: Context) {
        val appCtx = context.applicationContext
        try {
            File(appCtx.filesDir, CUSTOM_FILE_NAME).delete()
            File(appCtx.filesDir, TEMP_FILE_NAME).delete()
        } catch (_: Exception) {
        }
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val keepBackdrop = prefs.getBoolean(KEY_USE_BACKDROP, true)
        val keepLoopEnabled = prefs.getBoolean(KEY_BACKDROP_LOOP_ENABLED, true)
        prefs.edit()
            .remove(KEY_PATH)
            .remove(KEY_LABEL)
            .remove(KEY_SIZE)
            .remove(KEY_DURATION)
            .apply()
        ensureFlow(appCtx).value = IntroVideoSettings(
            useCustomForBackdrop = keepBackdrop,
            backgroundVideoLoopEnabled = keepLoopEnabled
        )
    }

    suspend fun loadVideoThumbnail(path: String): Bitmap? = withContext(Dispatchers.IO) {
        val file = File(path)
        if (!file.exists() || file.length() <= 0L) return@withContext null
        val retriever = MediaMetadataRetriever()
        return@withContext try {
            retriever.setDataSource(file.absolutePath)
            retriever.getFrameAtTime(500_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun ensureFlow(appCtx: Context): MutableStateFlow<IntroVideoSettings> {
        return stateFlow ?: synchronized(this) {
            stateFlow ?: MutableStateFlow(readFromPrefs(appCtx)).also { stateFlow = it }
        }
    }

    fun formatBytes(bytes: Long): String = when {
        bytes >= 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        bytes >= 1024L -> String.format(Locale.US, "%.0f KB", bytes / 1024.0)
        else -> "$bytes B"
    }

    fun formatDuration(durationMs: Long): String {
        if (durationMs <= 0L) return ""
        val totalSec = (durationMs / 1000L).coerceAtLeast(1L)
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        return if (mins > 0L) String.format(Locale.US, "%d:%02d", mins, secs) else "${secs}s"
    }
}
