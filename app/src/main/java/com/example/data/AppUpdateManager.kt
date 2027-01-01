package com.example.data

import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallException
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallErrorCode
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val Context.updateDataStore by preferencesDataStore(name = "jimku_update_prefs")
private const val GITHUB_REPO_PREFS = "jimku_github_update_prefs"
private const val KEY_GITHUB_REPO = "github_repo_override"
private const val KEY_PLAY_STORE_UPDATES = "play_store_updates_enabled"
private const val KEY_LAST_DOWNLOAD_ID = "last_download_id"
private const val KEY_LAST_DOWNLOAD_TAG = "last_download_tag"
private const val KEY_LAST_DOWNLOAD_FILE = "last_download_file"
private const val KEY_LAST_DOWNLOAD_SIZE = "last_download_size"
private const val KEY_LAST_DOWNLOAD_URL = "last_download_url"
private const val KEY_LAST_DOWNLOAD_RELEASE_URL = "last_download_release_url"
private const val KEY_LAST_NOTIFIED_UPDATE_TAG = "last_notified_update_tag"
private const val KEY_LAST_NOTIFIED_READY_TAG = "last_notified_ready_tag"
private const val KEY_LAST_PROMPTED_UPDATE_TAG = "last_prompted_update_tag"
private const val KEY_LAST_PROMPTED_READY_TAG = "last_prompted_ready_tag"
private const val KEY_LAST_NOTIFIED_PLAY_CODE = "last_notified_play_code"
private const val KEY_LAST_PROMPTED_PLAY_CODE = "last_prompted_play_code"
private const val MIN_VALID_APK_BYTES = 500_000L

/**
 * Persists which release tags have already notified or auto-opened the in-app update sheet
 * so each new version alerts the user once instead of repeating across resumes or restarts.
 */
object UpdateAlertHistory {
    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)

    fun claimUpdateNotification(context: Context, tag: String): Boolean {
        val clean = tag.trim()
        if (clean.isEmpty()) return false
        val p = prefs(context)
        if (p.getString(KEY_LAST_NOTIFIED_UPDATE_TAG, "") == clean) return false
        p.edit().putString(KEY_LAST_NOTIFIED_UPDATE_TAG, clean).apply()
        return true
    }

    fun claimReadyNotification(context: Context, tag: String): Boolean {
        val clean = tag.trim()
        if (clean.isEmpty()) return false
        val p = prefs(context)
        if (p.getString(KEY_LAST_NOTIFIED_READY_TAG, "") == clean) return false
        p.edit().putString(KEY_LAST_NOTIFIED_READY_TAG, clean).apply()
        return true
    }

    fun claimUpdatePrompt(context: Context, tag: String): Boolean {
        val clean = tag.trim()
        if (clean.isEmpty()) return false
        val p = prefs(context)
        if (p.getString(KEY_LAST_PROMPTED_UPDATE_TAG, "") == clean) return false
        p.edit().putString(KEY_LAST_PROMPTED_UPDATE_TAG, clean).apply()
        return true
    }

    fun claimReadyPrompt(context: Context, tag: String): Boolean {
        val clean = tag.trim()
        if (clean.isEmpty()) return false
        val p = prefs(context)
        if (p.getString(KEY_LAST_PROMPTED_READY_TAG, "") == clean) return false
        p.edit().putString(KEY_LAST_PROMPTED_READY_TAG, clean).apply()
        return true
    }

    fun claimPlayNotification(context: Context, versionCode: Int): Boolean {
        val p = prefs(context)
        if (p.getInt(KEY_LAST_NOTIFIED_PLAY_CODE, -1) == versionCode) return false
        p.edit().putInt(KEY_LAST_NOTIFIED_PLAY_CODE, versionCode).apply()
        return true
    }

    fun claimPlayPrompt(context: Context, versionCode: Int): Boolean {
        val p = prefs(context)
        if (p.getInt(KEY_LAST_PROMPTED_PLAY_CODE, -1) == versionCode) return false
        p.edit().putInt(KEY_LAST_PROMPTED_PLAY_CODE, versionCode).apply()
        return true
    }
}

class UpdatePreferences(private val context: Context) {
    private val autoCheckKey = booleanPreferencesKey("auto_check_enabled")
    private val silentDownloadKey = booleanPreferencesKey("silent_download_enabled")
    private val notifyOnOpenKey = booleanPreferencesKey("notify_on_open_enabled")
    private val backgroundAlertsKey = booleanPreferencesKey("background_alerts_enabled")
    private val lastCheckedKey = longPreferencesKey("last_checked_epoch_ms")
    private val githubRepoKey = stringPreferencesKey("github_repo_override")
    private val playStoreUpdatesKey = booleanPreferencesKey("play_store_updates_enabled")

    val autoCheckEnabled: Flow<Boolean> = context.updateDataStore.data.map { prefs ->
        prefs[autoCheckKey] ?: true
    }

    val silentDownloadEnabled: Flow<Boolean> = context.updateDataStore.data.map { prefs ->
        prefs[silentDownloadKey] ?: true
    }

    val notifyOnOpenEnabled: Flow<Boolean> = context.updateDataStore.data.map { prefs ->
        prefs[notifyOnOpenKey] ?: true
    }

    val backgroundAlertsEnabled: Flow<Boolean> = context.updateDataStore.data.map { prefs ->
        prefs[backgroundAlertsKey] ?: true
    }

    val lastCheckedEpochMs: Flow<Long> = context.updateDataStore.data.map { prefs ->
        prefs[lastCheckedKey] ?: 0L
    }

    val githubRepoOverride: Flow<String> = context.updateDataStore.data.map { prefs ->
        prefs[githubRepoKey] ?: ""
    }

    // Default false: use GitHub Releases until the app is published on Google Play.
    val playStoreUpdatesEnabled: Flow<Boolean> = context.updateDataStore.data.map { prefs ->
        prefs[playStoreUpdatesKey] ?: false
    }

    suspend fun setAutoCheckEnabled(enabled: Boolean) {
        context.updateDataStore.edit { it[autoCheckKey] = enabled }
    }

    suspend fun setSilentDownloadEnabled(enabled: Boolean) {
        context.updateDataStore.edit { it[silentDownloadKey] = enabled }
    }

    suspend fun setNotifyOnOpenEnabled(enabled: Boolean) {
        context.updateDataStore.edit { it[notifyOnOpenKey] = enabled }
    }

    suspend fun setBackgroundAlertsEnabled(enabled: Boolean) {
        context.updateDataStore.edit { it[backgroundAlertsKey] = enabled }
    }

    suspend fun setPlayStoreUpdatesEnabled(enabled: Boolean) {
        context.updateDataStore.edit { it[playStoreUpdatesKey] = enabled }
        context.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PLAY_STORE_UPDATES, enabled)
            .apply()
    }

    suspend fun setGithubRepoOverride(repo: String) {
        val cleaned = GitHubReleaseChecker.normalizeRepo(repo)
        context.updateDataStore.edit { it[githubRepoKey] = cleaned }
        // Mirror synchronously so background BroadcastReceiver can read without blocking on DataStore.
        context.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_GITHUB_REPO, cleaned)
            .apply()
    }

    suspend fun recordCheckTimestamp(epochMs: Long = System.currentTimeMillis()) {
        context.updateDataStore.edit { it[lastCheckedKey] = epochMs }
    }
}

sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState
    data object Checking : AppUpdateUiState
    data class UpToDate(
        val versionName: String,
        val versionCode: Int,
        val note: String,
        val playConnected: Boolean,
        val githubChecked: Boolean = false,
        val githubRepo: String = ""
    ) : AppUpdateUiState

    data class UpdateAvailable(
        val availableVersionCode: Int,
        val totalBytes: Long
    ) : AppUpdateUiState

    data class GitHubUpdateAvailable(
        val repo: String,
        val tagName: String,
        val releaseName: String,
        val releaseNotes: String,
        val releaseUrl: String,
        val latestVersionCode: Int?,
        val latestVersionName: String?,
        val apkDownloadUrl: String? = null,
        val apkFileName: String? = null,
        val apkSizeBytes: Long = 0L
    ) : AppUpdateUiState

    data class Downloading(
        val progressPercent: Int,
        val bytesDownloaded: Long,
        val totalBytes: Long,
        val isPreviewAnimation: Boolean = false
    ) : AppUpdateUiState

    data class ReadyToInstall(
        val availableVersionCode: Int?,
        val isPreviewAnimation: Boolean = false
    ) : AppUpdateUiState

    data class DownloadedToDevice(
        val fileName: String,
        val tagName: String,
        val sizeBytes: Long,
        val downloadId: Long = -1L,
        val apkDownloadUrl: String? = null,
        val releaseUrl: String = ""
    ) : AppUpdateUiState

    data object Installing : AppUpdateUiState

    data class Error(
        val message: String,
        val storeFallbackAvailable: Boolean = true
    ) : AppUpdateUiState
}

data class DownloadedApkRecord(
    val downloadId: Long,
    val title: String,
    val fileName: String,
    val sizeBytes: Long,
    val modifiedAtMs: Long
)

data class GitHubReleaseInfo(
    val repo: String,
    val tagName: String,
    val releaseName: String,
    val releaseNotes: String,
    val releaseUrl: String,
    val latestVersionCode: Int?,
    val latestVersionName: String?,
    val isNewer: Boolean,
    val apkDownloadUrl: String? = null,
    val apkFileName: String? = null,
    val apkSizeBytes: Long = 0L
)

/**
 * Queries GitHub Releases API to detect new builds pushed by CI/CD (.github/workflows/android-release.yml).
 * Never downloads or installs APKs inside the app; only notifies and opens the release page in the browser.
 */
object GitHubReleaseChecker {
    private val buildCodeRegex = Regex("-b(\\d+)", RegexOption.IGNORE_CASE)
    private val semverRegex = Regex("(\\d+(?:\\.\\d+)+)")
    private val repoRegex = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")

    fun normalizeRepo(input: String): String {
        val trimmed = input.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removeSuffix(".git")
            .trim('/')
        return if (repoRegex.matches(trimmed)) trimmed else ""
    }

    private const val DEFAULT_GITHUB_REPO = "kishore1101981/Jimku"

    fun resolveEffectiveRepo(context: Context, overrideRepo: String? = null): String {
        val fromOverride = overrideRepo?.let { normalizeRepo(it) }.orEmpty()
        if (fromOverride.isNotEmpty()) return fromOverride
        val saved = context.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)
            .getString(KEY_GITHUB_REPO, "")
            .orEmpty()
        val fromPrefs = normalizeRepo(saved)
        if (fromPrefs.isNotEmpty()) return fromPrefs
        val fromBuild = normalizeRepo(BuildConfig.GITHUB_REPO)
        return fromBuild.ifEmpty { DEFAULT_GITHUB_REPO }
    }

    fun resolvePlayStoreUpdatesEnabled(context: Context): Boolean =
        context.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_PLAY_STORE_UPDATES, false)

    suspend fun fetchLatestRelease(
        repo: String,
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): GitHubReleaseInfo? = withContext(Dispatchers.IO) {
        val normalized = normalizeRepo(repo)
        if (normalized.isEmpty()) return@withContext null
        var conn: HttpURLConnection? = null
        try {
            val url = URL("https://api.github.com/repos/$normalized/releases/latest")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "JimkuPolam-Android/${BuildConfig.VERSION_NAME}")
            }
            if (conn.responseCode !in 200..299) return@withContext null
            val bodyText = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(bodyText)
            if (json.optBoolean("draft", false)) return@withContext null

            val tagName = json.optString("tag_name").trim()
            val releaseName = json.optString("name").trim().ifEmpty { tagName }
            val releaseNotes = json.optString("body").trim()
            val htmlUrl = json.optString("html_url").trim()
            if (!htmlUrl.startsWith("https://github.com/")) return@withContext null

            val remoteBuildCode = buildCodeRegex.find(tagName)?.groupValues?.getOrNull(1)?.toIntOrNull()
            val remoteVersionName = semverRegex.find(tagName)?.groupValues?.getOrNull(1)
            val newer = isRemoteNewer(
                remoteBuildCode = remoteBuildCode,
                remoteVersionName = remoteVersionName,
                currentBuildCode = currentVersionCode,
                currentVersionName = currentVersionName
            )
            val assetsArray = json.optJSONArray("assets")
            var apkDownloadUrl: String? = null
            var apkFileName: String? = null
            var apkSizeBytes = 0L
            if (assetsArray != null) {
                for (i in 0 until assetsArray.length()) {
                    val asset = assetsArray.optJSONObject(i) ?: continue
                    val name = asset.optString("name").trim()
                    val contentType = asset.optString("content_type").trim()
                    val dlUrl = asset.optString("browser_download_url").trim()
                    val isApkAsset = name.endsWith(".apk", ignoreCase = true) ||
                        contentType.equals("application/vnd.android.package-archive", ignoreCase = true)
                    val isTrustedHost = dlUrl.startsWith("https://github.com/") ||
                        dlUrl.startsWith("https://objects.githubusercontent.com/") ||
                        dlUrl.startsWith("https://release-assets.githubusercontent.com/")
                    if (isApkAsset && isTrustedHost) {
                        apkFileName = name
                        apkDownloadUrl = dlUrl
                        apkSizeBytes = asset.optLong("size", 0L).coerceAtLeast(0L)
                        break
                    }
                }
            }

            GitHubReleaseInfo(
                repo = normalized,
                tagName = tagName,
                releaseName = releaseName,
                releaseNotes = releaseNotes.take(600),
                releaseUrl = htmlUrl,
                latestVersionCode = remoteBuildCode,
                latestVersionName = remoteVersionName,
                isNewer = newer,
                apkDownloadUrl = apkDownloadUrl,
                apkFileName = apkFileName,
                apkSizeBytes = apkSizeBytes
            )
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun isRemoteNewer(
        remoteBuildCode: Int?,
        remoteVersionName: String?,
        currentBuildCode: Int,
        currentVersionName: String
    ): Boolean {
        if (remoteBuildCode != null && remoteBuildCode != currentBuildCode) {
            return remoteBuildCode > currentBuildCode
        }
        if (remoteVersionName != null) {
            val cmp = compareSemver(remoteVersionName, currentVersionName)
            if (cmp != 0) return cmp > 0
        }
        return false
    }

    private fun compareSemver(a: String, b: String): Int {
        val partsA = a.split(".").mapNotNull { it.toIntOrNull() }
        val partsB = b.split(".").mapNotNull { it.toIntOrNull() }
        val max = maxOf(partsA.size, partsB.size)
        for (i in 0 until max) {
            val va = partsA.getOrElse(i) { 0 }
            val vb = partsB.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}

/**
 * Google Play-compliant background ("flexible") updater using Play In-App Updates API.
 * Never requests REQUEST_INSTALL_PACKAGES or sideloads raw APKs.
 */
class JimkuAppUpdateController(private val context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val playUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(appContext)
    private var pendingUpdateInfo: AppUpdateInfo? = null
    private var listenerRegistered = false
    private var downloadPollJob: Job? = null
    private var autoStartedTagThisSession: String? = null
    private val prefs get() = appContext.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Idle)
    val state: StateFlow<AppUpdateUiState> = _state.asStateFlow()

    fun isDownloadOrReadyActive(): Boolean {
        val current = _state.value
        return (current is AppUpdateUiState.Downloading && !current.isPreviewAnimation) ||
            current is AppUpdateUiState.Installing
    }

    private fun saveDownloadedRecord(
        downloadId: Long,
        tagName: String,
        fileName: String,
        sizeBytes: Long,
        apkDownloadUrl: String?,
        releaseUrl: String
    ) {
        prefs.edit()
            .putLong(KEY_LAST_DOWNLOAD_ID, downloadId)
            .putString(KEY_LAST_DOWNLOAD_TAG, tagName)
            .putString(KEY_LAST_DOWNLOAD_FILE, fileName)
            .putLong(KEY_LAST_DOWNLOAD_SIZE, sizeBytes)
            .putString(KEY_LAST_DOWNLOAD_URL, apkDownloadUrl.orEmpty())
            .putString(KEY_LAST_DOWNLOAD_RELEASE_URL, releaseUrl)
            .apply()
    }

    private fun clearDownloadedRecord() {
        prefs.edit()
            .remove(KEY_LAST_DOWNLOAD_ID)
            .remove(KEY_LAST_DOWNLOAD_TAG)
            .remove(KEY_LAST_DOWNLOAD_FILE)
            .remove(KEY_LAST_DOWNLOAD_SIZE)
            .remove(KEY_LAST_DOWNLOAD_URL)
            .remove(KEY_LAST_DOWNLOAD_RELEASE_URL)
            .apply()
    }

    private fun findExistingCompletedDownload(safeName: String, tagName: String): Pair<Long, Long>? {
        val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return null
        return try {
            dm.query(DownloadManager.Query().setFilterByStatus(DownloadManager.STATUS_SUCCESSFUL))?.use { c ->
                val idIdx = c.getColumnIndex(DownloadManager.COLUMN_ID)
                val titleIdx = c.getColumnIndex(DownloadManager.COLUMN_TITLE)
                val localUriIdx = c.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)
                val totalIdx = c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                val soFarIdx = c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val basePrefix = safeName.removeSuffix(".apk")
                while (c.moveToNext()) {
                    val id = if (idIdx >= 0) c.getLong(idIdx) else -1L
                    val title = if (titleIdx >= 0) c.getString(titleIdx).orEmpty() else ""
                    val localUri = if (localUriIdx >= 0) c.getString(localUriIdx).orEmpty() else ""
                    val total = if (totalIdx >= 0) c.getLong(totalIdx).coerceAtLeast(0L) else 0L
                    val soFar = if (soFarIdx >= 0) c.getLong(soFarIdx).coerceAtLeast(0L) else 0L
                    val bytes = maxOf(total, soFar)
                    val matchesName = localUri.contains(basePrefix, ignoreCase = true) ||
                        title.contains(tagName, ignoreCase = true)
                    if (id > 0L && matchesName && bytes >= MIN_VALID_APK_BYTES) {
                        return id to bytes
                    }
                }
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun listDownloadedJimkuApks(): List<DownloadedApkRecord> {
        val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return emptyList()
        val results = mutableListOf<DownloadedApkRecord>()
        try {
            dm.query(DownloadManager.Query().setFilterByStatus(DownloadManager.STATUS_SUCCESSFUL))?.use { c ->
                val idIdx = c.getColumnIndex(DownloadManager.COLUMN_ID)
                val titleIdx = c.getColumnIndex(DownloadManager.COLUMN_TITLE)
                val localUriIdx = c.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)
                val totalIdx = c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                val soFarIdx = c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val modIdx = c.getColumnIndex(DownloadManager.COLUMN_LAST_MODIFIED_TIMESTAMP)
                while (c.moveToNext()) {
                    val id = if (idIdx >= 0) c.getLong(idIdx) else -1L
                    val title = if (titleIdx >= 0) c.getString(titleIdx).orEmpty() else ""
                    val localUri = if (localUriIdx >= 0) c.getString(localUriIdx).orEmpty() else ""
                    val fileName = localUri.substringAfterLast('/').ifBlank { title }
                    val isJimkuApk = (fileName.contains("jimku", ignoreCase = true) || title.contains("jimku", ignoreCase = true)) &&
                        (fileName.endsWith(".apk", ignoreCase = true) || title.contains("v", ignoreCase = true))
                    val total = if (totalIdx >= 0) c.getLong(totalIdx).coerceAtLeast(0L) else 0L
                    val soFar = if (soFarIdx >= 0) c.getLong(soFarIdx).coerceAtLeast(0L) else 0L
                    val bytes = maxOf(total, soFar)
                    val modified = if (modIdx >= 0) c.getLong(modIdx).coerceAtLeast(0L) else 0L
                    if (id > 0L && isJimkuApk && bytes >= MIN_VALID_APK_BYTES) {
                        results.add(
                            DownloadedApkRecord(
                                downloadId = id,
                                title = title.ifBlank { fileName },
                                fileName = fileName,
                                sizeBytes = bytes,
                                modifiedAtMs = modified
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            return emptyList()
        }
        return results.sortedByDescending { it.modifiedAtMs }
    }

    fun cleanupOlderDuplicateDownloads(keepDownloadId: Long): Int {
        val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return 0
        val toRemove = listDownloadedJimkuApks()
            .filter { it.downloadId != keepDownloadId }
            .map { it.downloadId }
            .toLongArray()
        if (toRemove.isEmpty()) return 0
        return try {
            dm.remove(*toRemove)
        } catch (_: Exception) {
            0
        }
    }

    /**
     * Deletes every already-installed or older Jimku Polam APK from Downloads and keeps at most
     * one single newest pending update APK so storage never accumulates across updates.
     */
    fun cleanupAllOldInstalledApks(): Int {
        val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return 0
        val allApks = listDownloadedJimkuApks()
        if (allApks.isEmpty()) return 0
        val newerApks = allApks.filter { rec ->
            isTagNewerThanInstalled(rec.fileName) || isTagNewerThanInstalled(rec.title)
        }
        val keepId = newerApks.firstOrNull()?.downloadId ?: -1L
        val toRemove = allApks
            .filter { it.downloadId != keepId }
            .map { it.downloadId }
            .toLongArray()
        if (keepId == -1L) {
            clearDownloadedRecord()
        }
        if (toRemove.isEmpty()) return 0
        return try {
            dm.remove(*toRemove)
        } catch (_: Exception) {
            0
        }
    }

    private fun queryDownloadSuccessBytes(downloadId: Long): Long? {
        if (downloadId <= 0L) return null
        val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return null
        return try {
            dm.query(DownloadManager.Query().setFilterById(downloadId))?.use { c ->
                if (!c.moveToFirst()) return null
                val statusIdx = c.getColumnIndex(DownloadManager.COLUMN_STATUS)
                val status = if (statusIdx >= 0) c.getInt(statusIdx) else DownloadManager.STATUS_FAILED
                if (status != DownloadManager.STATUS_SUCCESSFUL) return null
                val totalIdx = c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                val soFarIdx = c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val total = if (totalIdx >= 0) c.getLong(totalIdx).coerceAtLeast(0L) else 0L
                val soFar = if (soFarIdx >= 0) c.getLong(soFarIdx).coerceAtLeast(0L) else 0L
                val bytes = maxOf(total, soFar)
                if (bytes >= MIN_VALID_APK_BYTES) bytes else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun isTagNewerThanInstalled(tagName: String): Boolean {
        val buildCodeRegex = Regex("-b(\\d+)", RegexOption.IGNORE_CASE)
        val semverRegex = Regex("(\\d+(?:\\.\\d+)+)")
        val remoteCode = buildCodeRegex.find(tagName)?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (remoteCode != null && remoteCode != BuildConfig.VERSION_CODE) {
            return remoteCode > BuildConfig.VERSION_CODE
        }
        val remoteName = semverRegex.find(tagName)?.groupValues?.getOrNull(1)
        if (remoteName != null) {
            val a = remoteName.split(".").mapNotNull { it.toIntOrNull() }
            val b = BuildConfig.VERSION_NAME.split(".").mapNotNull { it.toIntOrNull() }
            for (i in 0 until maxOf(a.size, b.size)) {
                val va = a.getOrElse(i) { 0 }
                val vb = b.getOrElse(i) { 0 }
                if (va != vb) return va > vb
            }
        }
        return false
    }

    /**
     * Restores a previously completed APK download after process recreation or returning from
     * Android Package Installer / Downloads, preventing the UI from flashing back to 0%.
     */
    fun restorePersistedDownloadIfValid(): Boolean {
        val savedId = prefs.getLong(KEY_LAST_DOWNLOAD_ID, -1L)
        val savedTag = prefs.getString(KEY_LAST_DOWNLOAD_TAG, "").orEmpty()
        val savedFile = prefs.getString(KEY_LAST_DOWNLOAD_FILE, "").orEmpty()
        if (savedId <= 0L || savedTag.isEmpty() || savedFile.isEmpty()) return false
        if (!isTagNewerThanInstalled(savedTag)) {
            clearDownloadedRecord()
            return false
        }
        val validBytes = queryDownloadSuccessBytes(savedId)
        if (validBytes == null) {
            clearDownloadedRecord()
            return false
        }
        val savedUrl = prefs.getString(KEY_LAST_DOWNLOAD_URL, "").orEmpty().ifBlank { null }
        val savedReleaseUrl = prefs.getString(KEY_LAST_DOWNLOAD_RELEASE_URL, "").orEmpty()
        _state.value = AppUpdateUiState.DownloadedToDevice(
            fileName = savedFile,
            tagName = savedTag,
            sizeBytes = validBytes,
            downloadId = savedId,
            apkDownloadUrl = savedUrl,
            releaseUrl = savedReleaseUrl
        )
        return true
    }

    private val installStateListener = InstallStateUpdatedListener { installState ->
        when (installState.installStatus()) {
            InstallStatus.PENDING -> {
                _state.value = AppUpdateUiState.Downloading(
                    progressPercent = 0,
                    bytesDownloaded = 0L,
                    totalBytes = installState.totalBytesToDownload(),
                    isPreviewAnimation = false
                )
            }
            InstallStatus.DOWNLOADING -> {
                val downloaded = installState.bytesDownloaded()
                val total = installState.totalBytesToDownload()
                val pct = if (total > 0L) ((downloaded * 100L) / total).toInt().coerceIn(0, 99) else 0
                _state.value = AppUpdateUiState.Downloading(
                    progressPercent = pct,
                    bytesDownloaded = downloaded,
                    totalBytes = total,
                    isPreviewAnimation = false
                )
            }
            InstallStatus.DOWNLOADED -> {
                _state.value = AppUpdateUiState.ReadyToInstall(
                    availableVersionCode = pendingUpdateInfo?.availableVersionCode(),
                    isPreviewAnimation = false
                )
            }
            InstallStatus.INSTALLING -> {
                _state.value = AppUpdateUiState.Installing
            }
            InstallStatus.INSTALLED -> {
                pendingUpdateInfo = null
                _state.value = AppUpdateUiState.UpToDate(
                    versionName = BuildConfig.VERSION_NAME,
                    versionCode = BuildConfig.VERSION_CODE,
                    note = "Jimku Polam is updated and ready!",
                    playConnected = true
                )
            }
            InstallStatus.FAILED -> {
                val code = installState.installErrorCode()
                _state.value = AppUpdateUiState.Error(
                    message = "Update paused (Play code $code). Tap Check Again or open Google Play."
                )
            }
            InstallStatus.CANCELED -> {
                _state.value = AppUpdateUiState.UpToDate(
                    versionName = BuildConfig.VERSION_NAME,
                    versionCode = BuildConfig.VERSION_CODE,
                    note = "Background download canceled. Check again whenever you're ready.",
                    playConnected = true
                )
            }
            else -> Unit
        }
    }

    fun startListening() {
        if (!listenerRegistered) {
            try {
                playUpdateManager.registerListener(installStateListener)
                listenerRegistered = true
            } catch (_: Exception) {
                // Play Store unavailable on this device
            }
        }
    }

    fun stopListening() {
        if (listenerRegistered) {
            try {
                playUpdateManager.unregisterListener(installStateListener)
            } catch (_: Exception) {
                // Already unregistered or Play unavailable
            }
            listenerRegistered = false
        }
    }

    private fun checkGitHubFallback(
        playConnected: Boolean,
        githubRepoOverride: String?,
        autoStartSilentDownload: Boolean = true
    ) {
        val repo = GitHubReleaseChecker.resolveEffectiveRepo(appContext, githubRepoOverride)
        if (repo.isEmpty()) {
            _state.value = AppUpdateUiState.UpToDate(
                versionName = BuildConfig.VERSION_NAME,
                versionCode = BuildConfig.VERSION_CODE,
                note = if (playConnected) {
                    "You're on the latest available release."
                } else {
                    "Automatic update service is enabled. New builds are detected automatically after sync."
                },
                playConnected = playConnected,
                githubChecked = false,
                githubRepo = ""
            )
            return
        }
        scope.launch {
            val release = GitHubReleaseChecker.fetchLatestRelease(repo)
            if (release != null && release.isNewer) {
                // Reuse already-downloaded APK for this exact release tag instead of creating -1/-2/-3 duplicates.
                val safeCandidateName = release.apkFileName
                    ?.trim()
                    ?.replace(Regex("[^A-Za-z0-9._-]"), "_")
                    ?.takeIf { it.endsWith(".apk", ignoreCase = true) }
                    ?: "jimku-polam-${release.tagName.replace(Regex("[^A-Za-z0-9._-]"), "_")}.apk"
                val savedId = prefs.getLong(KEY_LAST_DOWNLOAD_ID, -1L)
                val savedTag = prefs.getString(KEY_LAST_DOWNLOAD_TAG, "").orEmpty()
                val savedFile = prefs.getString(KEY_LAST_DOWNLOAD_FILE, "").orEmpty()
                val existingPair = when {
                    savedTag == release.tagName && savedId > 0L && savedFile.isNotEmpty() -> {
                        queryDownloadSuccessBytes(savedId)?.let { savedId to it }
                    }
                    else -> findExistingCompletedDownload(safeCandidateName, release.tagName)
                }
                if (existingPair != null) {
                    val (existingId, existingBytes) = existingPair
                    cleanupOlderDuplicateDownloads(keepDownloadId = existingId)
                    val resolvedFile = savedFile.ifBlank { safeCandidateName }
                    saveDownloadedRecord(
                        downloadId = existingId,
                        tagName = release.tagName,
                        fileName = resolvedFile,
                        sizeBytes = existingBytes,
                        apkDownloadUrl = release.apkDownloadUrl,
                        releaseUrl = release.releaseUrl
                    )
                    _state.value = AppUpdateUiState.DownloadedToDevice(
                        fileName = resolvedFile,
                        tagName = release.tagName,
                        sizeBytes = existingBytes,
                        downloadId = existingId,
                        apkDownloadUrl = release.apkDownloadUrl,
                        releaseUrl = release.releaseUrl
                    )
                    return@launch
                }
                _state.value = AppUpdateUiState.GitHubUpdateAvailable(
                    repo = release.repo,
                    tagName = release.tagName,
                    releaseName = release.releaseName,
                    releaseNotes = release.releaseNotes,
                    releaseUrl = release.releaseUrl,
                    latestVersionCode = release.latestVersionCode,
                    latestVersionName = release.latestVersionName,
                    apkDownloadUrl = release.apkDownloadUrl,
                    apkFileName = release.apkFileName,
                    apkSizeBytes = release.apkSizeBytes
                )
                if (autoStartSilentDownload &&
                    !release.apkDownloadUrl.isNullOrBlank() &&
                    autoStartedTagThisSession != release.tagName
                ) {
                    autoStartedTagThisSession = release.tagName
                    startInAppApkDownload(
                        apkDownloadUrl = release.apkDownloadUrl,
                        apkFileName = release.apkFileName,
                        tagName = release.tagName,
                        releaseUrl = release.releaseUrl,
                        bypassExisting = false
                    )
                }
            } else if (release != null) {
                clearDownloadedRecord()
                cleanupAllOldInstalledApks()
                _state.value = AppUpdateUiState.UpToDate(
                    versionName = BuildConfig.VERSION_NAME,
                    versionCode = BuildConfig.VERSION_CODE,
                    note = "You're on the latest version (${release.tagName}).",
                    playConnected = playConnected,
                    githubChecked = true,
                    githubRepo = release.repo
                )
            } else if (_state.value !is AppUpdateUiState.DownloadedToDevice) {
                _state.value = AppUpdateUiState.UpToDate(
                    versionName = BuildConfig.VERSION_NAME,
                    versionCode = BuildConfig.VERSION_CODE,
                    note = "No newer update found yet. Automatic checks will retry in the background.",
                    playConnected = playConnected,
                    githubChecked = false,
                    githubRepo = repo
                )
            }
        }
    }

    fun checkForUpdate(
        autoStartFlexible: Boolean,
        launcher: ActivityResultLauncher<IntentSenderRequest>? = null,
        githubRepoOverride: String? = null,
        usePlayStore: Boolean = false,
        autoStartSilentDownload: Boolean = true,
        forceCheck: Boolean = false,
        onPlayUnavailable: ((String) -> Unit)? = null
    ) {
        // Do not wipe an active download/install when resuming from Package Installer.
        if (!forceCheck && isDownloadOrReadyActive()) {
            return
        }
        val currentState = _state.value
        val alreadyHasDownloaded = currentState is AppUpdateUiState.DownloadedToDevice ||
            (currentState is AppUpdateUiState.ReadyToInstall && !currentState.isPreviewAnimation)
        if (!forceCheck && !alreadyHasDownloaded) {
            restorePersistedDownloadIfValid()
        }
        // Only show Checking spinner if we don't already have a completed download displayed (avoids flashing back to 0%).
        if (forceCheck || !alreadyHasDownloaded) {
            _state.value = AppUpdateUiState.Checking
        }
        // Direct release channel mode: check published releases immediately without Play Store blocking.
        if (!usePlayStore) {
            checkGitHubFallback(
                playConnected = false,
                githubRepoOverride = githubRepoOverride,
                autoStartSilentDownload = autoStartSilentDownload
            )
            return
        }
        val task = try {
            playUpdateManager.appUpdateInfo
        } catch (_: Exception) {
            onPlayUnavailable?.invoke(
                "Automatic 1-tap install activates once Jimku Polam is installed from Google Play. Android blocks apps from silently self-installing raw APKs outside Play Store."
            )
            checkGitHubFallback(playConnected = false, githubRepoOverride = githubRepoOverride)
            return
        }
        task
            .addOnSuccessListener { info ->
                pendingUpdateInfo = info
                when {
                    info.installStatus() == InstallStatus.DOWNLOADED -> {
                        _state.value = AppUpdateUiState.ReadyToInstall(
                            availableVersionCode = info.availableVersionCode(),
                            isPreviewAnimation = false
                        )
                    }
                    info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                        info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE) -> {
                        _state.value = AppUpdateUiState.UpdateAvailable(
                            availableVersionCode = info.availableVersionCode(),
                            totalBytes = info.totalBytesToDownload()
                        )
                        if (autoStartFlexible && launcher != null) {
                            startFlexibleDownload(launcher)
                        }
                    }
                    info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                        _state.value = AppUpdateUiState.Downloading(
                            progressPercent = 10,
                            bytesDownloaded = 0L,
                            totalBytes = info.totalBytesToDownload(),
                            isPreviewAnimation = false
                        )
                    }
                    else -> {
                        onPlayUnavailable?.invoke(
                            "Google Play doesn't have this new build live yet. Once published to your Play Store track, tapping Install Now will download and install it automatically."
                        )
                        checkGitHubFallback(playConnected = true, githubRepoOverride = githubRepoOverride)
                    }
                }
            }
            .addOnFailureListener { err ->
                val isNotPlayOwned = err is InstallException && (
                    err.errorCode == InstallErrorCode.ERROR_APP_NOT_OWNED ||
                        err.errorCode == InstallErrorCode.ERROR_PLAY_STORE_NOT_FOUND ||
                        err.errorCode == InstallErrorCode.ERROR_API_NOT_AVAILABLE
                    )
                if (isNotPlayOwned) {
                    onPlayUnavailable?.invoke(
                        "Automatic 1-tap install activates once Jimku Polam is installed from Google Play. Android blocks apps from silently self-installing raw APKs outside Play Store."
                    )
                    checkGitHubFallback(playConnected = false, githubRepoOverride = githubRepoOverride)
                } else {
                    // Still try GitHub Releases even when Play check encounters a transient error
                    val repo = GitHubReleaseChecker.resolveEffectiveRepo(appContext, githubRepoOverride)
                    if (repo.isNotEmpty()) {
                        onPlayUnavailable?.invoke(
                            "Could not start the automatic Google Play update flow right now. Please try again later or update once live on Google Play."
                        )
                        checkGitHubFallback(playConnected = false, githubRepoOverride = githubRepoOverride)
                    } else {
                        _state.value = AppUpdateUiState.Error(
                            message = "Could not reach Google Play right now. Check your connection or open the Play Store listing."
                        )
                    }
                }
            }
    }

    fun startFlexibleDownload(launcher: ActivityResultLauncher<IntentSenderRequest>): Boolean {
        val info = pendingUpdateInfo ?: return false
        return try {
            playUpdateManager.startUpdateFlowForResult(
                info,
                launcher,
                AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
            )
        } catch (_: Exception) {
            _state.value = AppUpdateUiState.Error(
                message = "Unable to launch Google Play background download. Try opening Google Play directly."
            )
            false
        }
    }

    fun completeOneTapInstall() {
        val current = _state.value
        if (current is AppUpdateUiState.ReadyToInstall && current.isPreviewAnimation) {
            _state.value = AppUpdateUiState.UpToDate(
                versionName = BuildConfig.VERSION_NAME,
                versionCode = BuildConfig.VERSION_CODE,
                note = "Preview finished! On Google Play releases, tapping Install applies the update immediately.",
                playConnected = false
            )
            return
        }
        _state.value = AppUpdateUiState.Installing
        playUpdateManager.completeUpdate()
            .addOnFailureListener {
                _state.value = AppUpdateUiState.Error(
                    message = "Install trigger failed. Restart the app or open Google Play to finish updating."
                )
            }
    }

    fun setPreviewProgress(progressPercent: Int) {
        val clamped = progressPercent.coerceIn(0, 100)
        if (clamped < 100) {
            _state.value = AppUpdateUiState.Downloading(
                progressPercent = clamped,
                bytesDownloaded = clamped * 420_000L,
                totalBytes = 42_000_000L,
                isPreviewAnimation = true
            )
        } else {
            _state.value = AppUpdateUiState.ReadyToInstall(
                availableVersionCode = BuildConfig.VERSION_CODE + 1,
                isPreviewAnimation = true
            )
        }
    }

    fun startInAppApkDownload(
        apkDownloadUrl: String?,
        apkFileName: String?,
        tagName: String,
        releaseUrl: String = "",
        bypassExisting: Boolean = false
    ): Boolean {
        val url = apkDownloadUrl?.trim().orEmpty()
        val isTrusted = url.startsWith("https://github.com/") ||
            url.startsWith("https://objects.githubusercontent.com/") ||
            url.startsWith("https://release-assets.githubusercontent.com/")
        if (url.isEmpty() || !isTrusted) {
            _state.value = AppUpdateUiState.Error(
                message = "Release $tagName does not have an attached APK file yet. Check back shortly after the build finishes."
            )
            return false
        }
        val safeName = apkFileName
            ?.trim()
            ?.replace(Regex("[^A-Za-z0-9._-]"), "_")
            ?.takeIf { it.endsWith(".apk", ignoreCase = true) }
            ?: "jimku-polam-${tagName.replace(Regex("[^A-Za-z0-9._-]"), "_")}.apk"
        if (!bypassExisting) {
            val savedId = prefs.getLong(KEY_LAST_DOWNLOAD_ID, -1L)
            val savedTag = prefs.getString(KEY_LAST_DOWNLOAD_TAG, "").orEmpty()
            val savedFile = prefs.getString(KEY_LAST_DOWNLOAD_FILE, "").orEmpty()
            val existingPair = when {
                savedTag == tagName && savedId > 0L && savedFile.isNotEmpty() -> {
                    queryDownloadSuccessBytes(savedId)?.let { savedId to it }
                }
                else -> findExistingCompletedDownload(safeName, tagName)
            }
            if (existingPair != null) {
                val (existingId, existingBytes) = existingPair
                val resolvedFile = savedFile.ifBlank { safeName }
                saveDownloadedRecord(
                    downloadId = existingId,
                    tagName = tagName,
                    fileName = resolvedFile,
                    sizeBytes = existingBytes,
                    apkDownloadUrl = url,
                    releaseUrl = releaseUrl
                )
                _state.value = AppUpdateUiState.DownloadedToDevice(
                    fileName = resolvedFile,
                    tagName = tagName,
                    sizeBytes = existingBytes,
                    downloadId = existingId,
                    apkDownloadUrl = url,
                    releaseUrl = releaseUrl
                )
                return true
            }
        }
        val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: run {
            _state.value = AppUpdateUiState.Error(
                message = "Download service is unavailable on this device."
            )
            return false
        }

        return try {
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle("Jimku Polam $tagName")
                setDescription("Downloading update in background...")
                setMimeType("application/vnd.android.package-archive")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(false)
            }
            if (bypassExisting) {
                clearDownloadedRecord()
            }
            val downloadId = dm.enqueue(request)
            _state.value = AppUpdateUiState.Downloading(
                progressPercent = 2,
                bytesDownloaded = 0L,
                totalBytes = 0L,
                isPreviewAnimation = false
            )
            downloadPollJob?.cancel()
            downloadPollJob = scope.launch(Dispatchers.IO) {
                var finished = false
                while (!finished) {
                    val query = DownloadManager.Query().setFilterById(downloadId)
                    val cursor = try { dm.query(query) } catch (_: Exception) { null }
                    if (cursor == null) {
                        delay(500L)
                        continue
                    }
                    cursor.use { c ->
                        if (c.moveToFirst()) {
                            val statusIdx = c.getColumnIndex(DownloadManager.COLUMN_STATUS)
                            val soFarIdx = c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                            val totalIdx = c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                            val reasonIdx = c.getColumnIndex(DownloadManager.COLUMN_REASON)
                            val status = if (statusIdx >= 0) c.getInt(statusIdx) else DownloadManager.STATUS_PENDING
                            val soFar = if (soFarIdx >= 0) c.getLong(soFarIdx).coerceAtLeast(0L) else 0L
                            val total = if (totalIdx >= 0) c.getLong(totalIdx).coerceAtLeast(0L) else 0L
                            when (status) {
                                DownloadManager.STATUS_SUCCESSFUL -> {
                                    finished = true
                                    val finalBytes = if (total > 0L) total else soFar
                                    if (finalBytes >= MIN_VALID_APK_BYTES) {
                                        cleanupOlderDuplicateDownloads(keepDownloadId = downloadId)
                                        saveDownloadedRecord(
                                            downloadId = downloadId,
                                            tagName = tagName,
                                            fileName = safeName,
                                            sizeBytes = finalBytes,
                                            apkDownloadUrl = url,
                                            releaseUrl = releaseUrl
                                        )
                                        _state.value = AppUpdateUiState.DownloadedToDevice(
                                            fileName = safeName,
                                            tagName = tagName,
                                            sizeBytes = finalBytes,
                                            downloadId = downloadId,
                                            apkDownloadUrl = url,
                                            releaseUrl = releaseUrl
                                        )
                                    } else {
                                        clearDownloadedRecord()
                                        _state.value = AppUpdateUiState.Error(
                                            message = "Downloaded file for $tagName looks incomplete (${finalBytes / 1024} KB). Open the release in your browser to download directly."
                                        )
                                    }
                                }
                                DownloadManager.STATUS_FAILED -> {
                                    finished = true
                                    val reason = if (reasonIdx >= 0) c.getInt(reasonIdx) else -1
                                    clearDownloadedRecord()
                                    _state.value = AppUpdateUiState.Error(
                                        message = "Download failed for $tagName (code $reason). Check your internet connection or download from your browser."
                                    )
                                }
                                DownloadManager.STATUS_RUNNING -> {
                                    val pct = if (total > 0L) ((soFar * 100L) / total).toInt().coerceIn(2, 99) else 15
                                    _state.value = AppUpdateUiState.Downloading(
                                        progressPercent = pct,
                                        bytesDownloaded = soFar,
                                        totalBytes = total,
                                        isPreviewAnimation = false
                                    )
                                }
                                else -> {
                                    _state.value = AppUpdateUiState.Downloading(
                                        progressPercent = 4,
                                        bytesDownloaded = soFar,
                                        totalBytes = total,
                                        isPreviewAnimation = false
                                    )
                                }
                            }
                        } else {
                            finished = true
                            _state.value = AppUpdateUiState.Error(
                                message = "Download was canceled."
                            )
                        }
                    }
                    if (!finished) delay(350L)
                }
            }
            true
        } catch (e: Exception) {
            _state.value = AppUpdateUiState.Error(
                message = "Could not start in-app download (${e.message?.take(60) ?: "unknown error"})."
            )
            false
        }
    }

    fun resetToIdle() {
        downloadPollJob?.cancel()
        _state.value = AppUpdateUiState.Idle
    }

    companion object {
        fun openDownloadsFolder(context: Context): Boolean {
            val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return try {
                context.startActivity(intent)
                true
            } catch (_: ActivityNotFoundException) {
                false
            }
        }
        fun openReleasePage(context: Context, releaseUrl: String): Boolean {
            val trusted = releaseUrl.startsWith("https://github.com/") ||
                releaseUrl.startsWith("https://objects.githubusercontent.com/") ||
                releaseUrl.startsWith("https://release-assets.githubusercontent.com/")
            if (!trusted) return false
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(releaseUrl)).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            return try {
                context.startActivity(intent)
                true
            } catch (_: ActivityNotFoundException) {
                false
            }
        }

        private fun resolveDefaultBrowserPackage(context: Context): String? {
            return try {
                val probe = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                }
                val resolved = context.packageManager.resolveActivity(probe, 0)
                val pkg = resolved?.activityInfo?.packageName
                // Avoid Android resolver chooser or GitHub app intercepting direct APK links
                if (pkg.isNullOrBlank() || pkg == "android" || pkg.contains("github", ignoreCase = true)) {
                    null
                } else {
                    pkg
                }
            } catch (_: Exception) {
                null
            }
        }

        fun openDirectApkDownload(context: Context, apkDownloadUrl: String?, fallbackReleaseUrl: String): Boolean {
            val hasDirectApk = !apkDownloadUrl.isNullOrBlank() &&
                (apkDownloadUrl.startsWith("https://github.com/") ||
                    apkDownloadUrl.startsWith("https://objects.githubusercontent.com/") ||
                    apkDownloadUrl.startsWith("https://release-assets.githubusercontent.com/")) &&
                apkDownloadUrl.contains(".apk", ignoreCase = true)

            if (hasDirectApk) {
                val browserPkg = resolveDefaultBrowserPackage(context)
                if (browserPkg != null) {
                    val directIntent = Intent(Intent.ACTION_VIEW, Uri.parse(apkDownloadUrl)).apply {
                        addCategory(Intent.CATEGORY_BROWSABLE)
                        setPackage(browserPkg)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(directIntent)
                        return true
                    } catch (_: ActivityNotFoundException) {
                        // Fall through to generic handler
                    }
                }
                return openReleasePage(context, apkDownloadUrl!!)
            }
            return openReleasePage(context, fallbackReleaseUrl)
        }

        fun openReleasesHome(context: Context, repo: String): Boolean {
            val normalized = GitHubReleaseChecker.normalizeRepo(repo)
            val url = if (normalized.isNotEmpty()) {
                "https://github.com/$normalized/releases"
            } else {
                "https://github.com"
            }
            return openReleasePage(context, url)
        }

        fun openPlayStoreListing(context: Context) {
            val pkg = context.packageName
            val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$pkg")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(marketIntent)
            } catch (_: ActivityNotFoundException) {
                try {
                    context.startActivity(webIntent)
                } catch (_: ActivityNotFoundException) {
                    // No browser or Play Store installed
                }
            }
        }
    }
}
