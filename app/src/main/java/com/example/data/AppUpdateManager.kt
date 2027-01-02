package com.example.data

import android.app.DownloadManager
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.core.content.FileProvider
import androidx.core.content.IntentCompat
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean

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
private const val KEY_LAST_DOWNLOAD_VERSION_CODE = "last_download_version_code"
private const val KEY_LAST_DOWNLOAD_VERSION_NAME = "last_download_version_name"
private const val KEY_LAST_NOTIFIED_UPDATE_TAG = "last_notified_update_tag"
private const val KEY_LAST_NOTIFIED_READY_TAG = "last_notified_ready_tag"
private const val KEY_LAST_PROMPTED_UPDATE_TAG = "last_prompted_update_tag"
private const val KEY_LAST_PROMPTED_READY_TAG = "last_prompted_ready_tag"
private const val KEY_LAST_NOTIFIED_PLAY_CODE = "last_notified_play_code"
private const val KEY_LAST_PROMPTED_PLAY_CODE = "last_prompted_play_code"
private const val MIN_VALID_APK_BYTES = 500_000L
private const val APK_CACHE_SUBDIR = "apk_updates"

/**
 * Persists which release tags have already notified or auto-opened the in-app update sheet
 * so each new version alerts the user once instead of repeating across resumes or restarts.
 */
object UpdateAlertHistory {
    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)

    fun isUpdateNotified(context: Context, tag: String): Boolean {
        val clean = tag.trim()
        return clean.isNotEmpty() && prefs(context).getString(KEY_LAST_NOTIFIED_UPDATE_TAG, "") == clean
    }

    fun markUpdateNotified(context: Context, tag: String) {
        val clean = tag.trim()
        if (clean.isEmpty()) return
        prefs(context).edit().putString(KEY_LAST_NOTIFIED_UPDATE_TAG, clean).apply()
    }

    fun claimUpdateNotification(context: Context, tag: String): Boolean {
        val clean = tag.trim()
        if (clean.isEmpty()) return false
        val p = prefs(context)
        if (p.getString(KEY_LAST_NOTIFIED_UPDATE_TAG, "") == clean) return false
        p.edit().putString(KEY_LAST_NOTIFIED_UPDATE_TAG, clean).apply()
        return true
    }

    fun isReadyNotified(context: Context, tag: String): Boolean {
        val clean = tag.trim()
        return clean.isNotEmpty() && prefs(context).getString(KEY_LAST_NOTIFIED_READY_TAG, "") == clean
    }

    fun markReadyNotified(context: Context, tag: String) {
        val clean = tag.trim()
        if (clean.isEmpty()) return
        prefs(context).edit().putString(KEY_LAST_NOTIFIED_READY_TAG, clean).apply()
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

    fun isPlayNotified(context: Context, versionCode: Int): Boolean =
        prefs(context).getInt(KEY_LAST_NOTIFIED_PLAY_CODE, -1) == versionCode

    fun markPlayNotified(context: Context, versionCode: Int) {
        prefs(context).edit().putInt(KEY_LAST_NOTIFIED_PLAY_CODE, versionCode).apply()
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
        context.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean("auto_check_enabled", enabled).apply()
    }

    suspend fun setSilentDownloadEnabled(enabled: Boolean) {
        context.updateDataStore.edit { it[silentDownloadKey] = enabled }
        context.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean("silent_download_enabled", enabled).apply()
    }

    suspend fun setNotifyOnOpenEnabled(enabled: Boolean) {
        context.updateDataStore.edit { it[notifyOnOpenKey] = enabled }
    }

    suspend fun setBackgroundAlertsEnabled(enabled: Boolean) {
        context.updateDataStore.edit { it[backgroundAlertsKey] = enabled }
        context.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean("background_alerts_enabled", enabled).apply()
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

    data class CachedApkReady(
        val tagName: String,
        val versionName: String?,
        val versionCode: Int?,
        val filePath: String,
        val apkSizeBytes: Long,
        val releaseUrl: String
    ) : AppUpdateUiState

    data object Installing : AppUpdateUiState

    data class Error(
        val message: String,
        val storeFallbackAvailable: Boolean = true
    ) : AppUpdateUiState
}

data class ApkInstallOutcome(
    val status: Int,
    val message: String,
    val confirmIntent: Intent? = null
)

object ApkInstallStatusBus {
    val foregroundCollectorActive = AtomicBoolean(false)
    private val _outcomes = MutableSharedFlow<ApkInstallOutcome>(extraBufferCapacity = 8)
    val outcomes: SharedFlow<ApkInstallOutcome> = _outcomes.asSharedFlow()

    fun emit(status: Int, message: String, confirmIntent: Intent? = null) {
        _outcomes.tryEmit(ApkInstallOutcome(status, message, confirmIntent))
    }
}

class ApkInstallStatusReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirmIntent = IntentCompat.getParcelableExtra(
                    intent,
                    Intent.EXTRA_INTENT,
                    Intent::class.java
                )
                if (confirmIntent != null) {
                    if (ApkInstallStatusBus.foregroundCollectorActive.get()) {
                        // Launch directly from foreground Activity so Android 12-16 BAL never blocks it
                        ApkInstallStatusBus.emit(
                            PackageInstaller.STATUS_PENDING_USER_ACTION,
                            "Confirm Update to finish installing.",
                            confirmIntent
                        )
                    } else {
                        confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try {
                            context.startActivity(confirmIntent)
                        } catch (e: Exception) {
                            ApkInstallStatusBus.emit(
                                PackageInstaller.STATUS_FAILURE,
                                e.localizedMessage ?: "Could not launch system package installer."
                            )
                        }
                    }
                }
            }
            PackageInstaller.STATUS_SUCCESS -> {
                JimkuAppUpdateController.purgePrivateCacheDir(context)
                ApkInstallStatusBus.emit(
                    PackageInstaller.STATUS_SUCCESS,
                    "Update installed cleanly! Temporary update package cleared."
                )
            }
            PackageInstaller.STATUS_FAILURE_ABORTED -> {
                ApkInstallStatusBus.emit(
                    PackageInstaller.STATUS_FAILURE_ABORTED,
                    "Install canceled. Tap 1-Tap Install whenever you're ready."
                )
            }
            else -> {
                val rawMsg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty()
                val friendly = rawMsg.ifBlank { "Package installer returned status $status." }
                ApkInstallStatusBus.emit(status, friendly)
            }
        }
    }
}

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

    fun isBackgroundAlertsEnabled(context: Context): Boolean =
        context.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)
            .getBoolean("background_alerts_enabled", true)

    fun isSilentDownloadEnabled(context: Context): Boolean =
        context.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)
            .getBoolean("silent_download_enabled", true)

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
 * Hybrid In-App Updater:
 * - Supports Google Play In-App Updates (FLEXIBLE + 1-Tap completeUpdate) when installed via Play.
 * - For direct GitHub Releases, automatically downloads the latest APK silently into app-private
 *   cache (`cacheDir/apk_updates`) without cluttering phone Downloads storage, removes older APKs
 *   automatically, and installs in 1 tap via Android `PackageInstaller`.
 */
class JimkuAppUpdateController(private val context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val playUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(appContext)
    private var pendingUpdateInfo: AppUpdateInfo? = null
    private var listenerRegistered = false
    private var downloadJob: Job? = null
    private var outcomeJob: Job? = null
    private var activeCachedApk: AppUpdateUiState.CachedApkReady? = null
    private var autoStartedTagThisSession: String? = null
    private val prefs get() = appContext.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Idle)
    val state: StateFlow<AppUpdateUiState> = _state.asStateFlow()

    private val _installNotice = MutableStateFlow<String?>(null)
    val installNotice: StateFlow<String?> = _installNotice.asStateFlow()

    private val _confirmInstallIntents = MutableSharedFlow<Intent>(extraBufferCapacity = 4)
    val confirmInstallIntents: SharedFlow<Intent> = _confirmInstallIntents.asSharedFlow()

    fun clearInstallNotice() {
        _installNotice.value = null
    }

    fun isDownloadOrReadyActive(): Boolean {
        val current = _state.value
        return (current is AppUpdateUiState.Downloading && !current.isPreviewAnimation) ||
            current is AppUpdateUiState.ReadyToInstall ||
            current is AppUpdateUiState.CachedApkReady ||
            current is AppUpdateUiState.Installing
    }

    private fun cacheDirFile(): File = cacheDirFor(appContext)

    private fun saveCachedRecord(ready: AppUpdateUiState.CachedApkReady) {
        saveCachedRecord(appContext, ready)
    }

    private fun clearDownloadedRecord() {
        prefs.edit()
            .remove(KEY_LAST_DOWNLOAD_ID)
            .remove(KEY_LAST_DOWNLOAD_TAG)
            .remove(KEY_LAST_DOWNLOAD_FILE)
            .remove(KEY_LAST_DOWNLOAD_SIZE)
            .remove(KEY_LAST_DOWNLOAD_URL)
            .remove(KEY_LAST_DOWNLOAD_RELEASE_URL)
            .remove(KEY_LAST_DOWNLOAD_VERSION_CODE)
            .remove(KEY_LAST_DOWNLOAD_VERSION_NAME)
            .apply()
    }

    /**
     * Restores a valid newer APK already cached privately if the user hasn't installed it yet,
     * or purges it immediately if it's already installed or corrupted.
     */
    fun restoreCachedApkIfValid(): AppUpdateUiState.CachedApkReady? {
        val tag = prefs.getString(KEY_LAST_DOWNLOAD_TAG, "").orEmpty()
        val path = prefs.getString(KEY_LAST_DOWNLOAD_FILE, "").orEmpty()
        val code = prefs.getInt(KEY_LAST_DOWNLOAD_VERSION_CODE, -1).takeIf { it > 0 }
        val vName = prefs.getString(KEY_LAST_DOWNLOAD_VERSION_NAME, "").orEmpty().ifBlank { null }
        val releaseUrl = prefs.getString(KEY_LAST_DOWNLOAD_RELEASE_URL, "").orEmpty()

        if (tag.isBlank() || path.isBlank()) {
            purgePrivateCacheDir(appContext)
            return null
        }
        val file = File(path)
        val isNewerByCode = code != null && code > BuildConfig.VERSION_CODE
        val isNewerByTag = code == null && isTagVersionNewer(tag)
        if (file.exists() && file.length() >= MIN_VALID_APK_BYTES && (isNewerByCode || isNewerByTag)) {
            val ready = AppUpdateUiState.CachedApkReady(
                tagName = tag,
                versionName = vName,
                versionCode = code,
                filePath = file.absolutePath,
                apkSizeBytes = file.length(),
                releaseUrl = releaseUrl
            )
            activeCachedApk = ready
            _state.value = ready
            return ready
        } else {
            purgePrivateCacheDir(appContext)
            clearDownloadedRecord()
            return null
        }
    }

    private fun isTagVersionNewer(tag: String): Boolean {
        val buildCodeMatch = Regex("-b(\\d+)", RegexOption.IGNORE_CASE).find(tag)?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (buildCodeMatch != null) return buildCodeMatch > BuildConfig.VERSION_CODE
        return false
    }

    /**
     * Purges any legacy Jimku Polam APK files previously left in public DownloadManager storage,
     * plus any outdated/installed APK files in private cache.
     */
    fun cleanupAllOldInstalledApks(): Int {
        // 1. Always purge stale private cache files if already on or past that version
        val savedCode = prefs.getInt(KEY_LAST_DOWNLOAD_VERSION_CODE, -1)
        val savedTag = prefs.getString(KEY_LAST_DOWNLOAD_TAG, "").orEmpty()
        val cachedStillNewer = (savedCode > BuildConfig.VERSION_CODE) ||
            (savedCode <= 0 && savedTag.isNotEmpty() && isTagVersionNewer(savedTag))
        if (!cachedStillNewer) {
            purgePrivateCacheDir(appContext)
            clearDownloadedRecord()
        }

        // 2. Purge all legacy public DownloadManager entries for Jimku Polam so phone Downloads stays 0
        val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return 0
        val toRemove = mutableListOf<Long>()
        try {
            dm.query(DownloadManager.Query())?.use { c ->
                val idIdx = c.getColumnIndex(DownloadManager.COLUMN_ID)
                val titleIdx = c.getColumnIndex(DownloadManager.COLUMN_TITLE)
                val localUriIdx = c.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)
                while (c.moveToNext()) {
                    val id = if (idIdx >= 0) c.getLong(idIdx) else -1L
                    val title = if (titleIdx >= 0) c.getString(titleIdx).orEmpty() else ""
                    val localUri = if (localUriIdx >= 0) c.getString(localUriIdx).orEmpty() else ""
                    val fileName = localUri.substringAfterLast('/')
                    val isJimkuApk = fileName.contains("jimku", ignoreCase = true) ||
                        (title.contains("jimku", ignoreCase = true) && fileName.endsWith(".apk", ignoreCase = true))
                    if (id > 0L && isJimkuApk) {
                        toRemove.add(id)
                    }
                }
            }
        } catch (_: Exception) {
            return 0
        }
        if (toRemove.isEmpty()) return 0
        return try {
            dm.remove(*toRemove.toLongArray())
        } catch (_: Exception) {
            0
        }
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
        ApkInstallStatusBus.foregroundCollectorActive.set(true)
        if (outcomeJob == null) {
            outcomeJob = scope.launch {
                ApkInstallStatusBus.outcomes.collect { outcome ->
                    when (outcome.status) {
                        PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                            val confirm = outcome.confirmIntent
                            if (confirm != null) {
                                _confirmInstallIntents.tryEmit(confirm)
                            }
                        }
                        PackageInstaller.STATUS_SUCCESS -> {
                            clearDownloadedRecord()
                            activeCachedApk = null
                            _installNotice.value = outcome.message
                            _state.value = AppUpdateUiState.UpToDate(
                                versionName = BuildConfig.VERSION_NAME,
                                versionCode = BuildConfig.VERSION_CODE,
                                note = "Update installed! Cached update file cleaned up automatically.",
                                playConnected = false
                            )
                        }
                        PackageInstaller.STATUS_FAILURE_ABORTED -> {
                            _installNotice.value = outcome.message
                            val cached = activeCachedApk ?: restoreCachedApkIfValid()
                            if (cached != null) {
                                _state.value = cached
                            }
                        }
                        else -> {
                            _installNotice.value = outcome.message
                            val cached = activeCachedApk ?: restoreCachedApkIfValid()
                            if (cached != null) {
                                _state.value = cached
                            } else {
                                _state.value = AppUpdateUiState.Error(outcome.message)
                            }
                        }
                    }
                }
            }
        }
        restoreCachedApkIfValid()
    }

    fun stopListening() {
        ApkInstallStatusBus.foregroundCollectorActive.set(false)
        if (listenerRegistered) {
            try {
                playUpdateManager.unregisterListener(installStateListener)
            } catch (_: Exception) {
                // Already unregistered or Play unavailable
            }
            listenerRegistered = false
        }
        outcomeJob?.cancel()
        outcomeJob = null
    }

    private fun startPrivateCacheApkDownload(release: GitHubReleaseInfo) {
        val dlUrl = release.apkDownloadUrl ?: return
        if (downloadJob?.isActive == true && autoStartedTagThisSession == release.tagName) return
        autoStartedTagThisSession = release.tagName
        downloadJob?.cancel()

        downloadJob = scope.launch {
            _state.value = AppUpdateUiState.Downloading(
                progressPercent = 0,
                bytesDownloaded = 0L,
                totalBytes = release.apkSizeBytes,
                isPreviewAnimation = false
            )
            val resultFile = withContext(Dispatchers.IO) {
                downloadApkToPrivateCache(
                    apkUrl = dlUrl,
                    tagName = release.tagName,
                    expectedSizeBytes = release.apkSizeBytes
                ) { downloaded, total ->
                    val denom = if (total > 0L) total else release.apkSizeBytes
                    val pct = if (denom > 0L) ((downloaded * 100L) / denom).toInt().coerceIn(0, 99) else 0
                    _state.value = AppUpdateUiState.Downloading(
                        progressPercent = pct,
                        bytesDownloaded = downloaded,
                        totalBytes = denom,
                        isPreviewAnimation = false
                    )
                }
            }

            if (resultFile != null && resultFile.exists() && resultFile.length() >= MIN_VALID_APK_BYTES) {
                val ready = AppUpdateUiState.CachedApkReady(
                    tagName = release.tagName,
                    versionName = release.latestVersionName,
                    versionCode = release.latestVersionCode,
                    filePath = resultFile.absolutePath,
                    apkSizeBytes = resultFile.length(),
                    releaseUrl = release.releaseUrl
                )
                activeCachedApk = ready
                saveCachedRecord(ready)
                _state.value = ready
            } else {
                // Fallback gracefully to release link if asset download failed (e.g. offline mid-stream)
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
            }
        }
    }

    private fun downloadApkToPrivateCache(
        apkUrl: String,
        tagName: String,
        expectedSizeBytes: Long,
        onProgress: (Long, Long) -> Unit
    ): File? = downloadApkFileToPrivateCache(
        appContext = appContext,
        apkUrl = apkUrl,
        tagName = tagName,
        expectedSizeBytes = expectedSizeBytes,
        onProgress = onProgress
    )

    private fun checkGitHubFallback(
        playConnected: Boolean,
        githubRepoOverride: String?,
        autoDownload: Boolean = true
    ) {
        val repo = GitHubReleaseChecker.resolveEffectiveRepo(appContext, githubRepoOverride)
        if (repo.isEmpty()) {
            _state.value = AppUpdateUiState.UpToDate(
                versionName = BuildConfig.VERSION_NAME,
                versionCode = BuildConfig.VERSION_CODE,
                note = if (playConnected) {
                    "You're on the latest available release."
                } else {
                    "Automatic update service is enabled."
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
                val restored = restoreCachedApkIfValid()
                if (restored != null && restored.tagName == release.tagName) {
                    _state.value = restored
                    return@launch
                }
                if (autoDownload && !release.apkDownloadUrl.isNullOrBlank()) {
                    startPrivateCacheApkDownload(release)
                } else {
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
                }
            } else if (release != null) {
                cleanupAllOldInstalledApks()
                _state.value = AppUpdateUiState.UpToDate(
                    versionName = BuildConfig.VERSION_NAME,
                    versionCode = BuildConfig.VERSION_CODE,
                    note = "You're on the latest version (${release.tagName}).",
                    playConnected = playConnected,
                    githubChecked = true,
                    githubRepo = release.repo
                )
            } else {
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
        usePlayStore: Boolean = true,
        forceCheck: Boolean = false,
        onPlayUnavailable: ((String) -> Unit)? = null
    ) {
        if (!forceCheck && isDownloadOrReadyActive()) {
            return
        }
        val existingCached = restoreCachedApkIfValid()
        if (!forceCheck && existingCached != null) {
            return
        }
        _state.value = AppUpdateUiState.Checking
        if (!usePlayStore) {
            checkGitHubFallback(
                playConnected = false,
                githubRepoOverride = githubRepoOverride,
                autoDownload = true
            )
            return
        }
        val task = try {
            playUpdateManager.appUpdateInfo
        } catch (_: Exception) {
            onPlayUnavailable?.invoke(
                "Checking direct release channel — update packages stream to app cache with auto cleanup."
            )
            checkGitHubFallback(playConnected = false, githubRepoOverride = githubRepoOverride, autoDownload = true)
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
                        checkGitHubFallback(
                            playConnected = true,
                            githubRepoOverride = githubRepoOverride,
                            autoDownload = true
                        )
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
                    checkGitHubFallback(
                        playConnected = false,
                        githubRepoOverride = githubRepoOverride,
                        autoDownload = true
                    )
                } else {
                    val repo = GitHubReleaseChecker.resolveEffectiveRepo(appContext, githubRepoOverride)
                    if (repo.isNotEmpty()) {
                        checkGitHubFallback(
                            playConnected = false,
                            githubRepoOverride = githubRepoOverride,
                            autoDownload = true
                        )
                    } else {
                        _state.value = AppUpdateUiState.Error(
                            message = "Could not reach update servers right now. Check your connection and try again."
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
                message = "Unable to launch Google Play background download."
            )
            false
        }
    }

    fun canRequestPackageInstalls(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            appContext.packageManager.canRequestPackageInstalls()
    }

    /**
     * 1-Tap In-App Package Installer:
     * Streams the privately cached APK into an Android PackageInstaller session (zero public storage),
     * commits immediately, and handles user confirmation + post-install cache cleanup automatically.
     */
    fun installCachedApk(onNeedInstallPermission: () -> Unit) {
        val cached = (_state.value as? AppUpdateUiState.CachedApkReady) ?: activeCachedApk ?: restoreCachedApkIfValid()
        if (cached == null) {
            _installNotice.value = "Update package not found in cache. Checking again..."
            checkForUpdate(autoStartFlexible = true, usePlayStore = true, forceCheck = true)
            return
        }
        val file = File(cached.filePath)
        if (!file.exists() || file.length() < MIN_VALID_APK_BYTES) {
            purgePrivateCacheDir(appContext)
            clearDownloadedRecord()
            activeCachedApk = null
            _installNotice.value = "Cached update needs to refresh. Re-downloading automatically..."
            checkForUpdate(autoStartFlexible = true, usePlayStore = true, forceCheck = true)
            return
        }
        if (!canRequestPackageInstalls()) {
            onNeedInstallPermission()
            return
        }

        _state.value = AppUpdateUiState.Installing
        scope.launch {
            val committed = withContext(Dispatchers.IO) {
                commitPackageInstallerSession(file)
            }
            if (!committed) {
                // Clean fallback via FileProvider ACTION_INSTALL_PACKAGE if session commit was rejected
                val launchedFallback = launchFileProviderInstaller(file)
                _state.value = cached
                if (!launchedFallback) {
                    _installNotice.value = "Could not launch system installer. Enable 'Install unknown apps' for Jimku Polam and tap Install again."
                }
            }
        }
    }

    private fun commitPackageInstallerSession(apkFile: File): Boolean {
        var session: PackageInstaller.Session? = null
        return try {
            val installer = appContext.packageManager.packageInstaller
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                setAppPackageName(appContext.packageName)
                setSize(apkFile.length())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    setInstallReason(PackageManager.INSTALL_REASON_USER)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
                }
            }
            val sessionId = installer.createSession(params)
            session = installer.openSession(sessionId)
            apkFile.inputStream().use { input ->
                session.openWrite("jimku_update.apk", 0L, apkFile.length()).use { out ->
                    input.copyTo(out, bufferSize = 32 * 1024)
                    session.fsync(out)
                }
            }
            val callbackIntent = Intent(appContext, ApkInstallStatusReceiver::class.java)
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_MUTABLE
            } else {
                0
            }
            val statusPendingIntent = PendingIntent.getBroadcast(
                appContext,
                sessionId,
                callbackIntent,
                flags
            )
            session.commit(statusPendingIntent.intentSender)
            true
        } catch (_: Exception) {
            try {
                session?.abandon()
            } catch (_: Exception) {
            }
            false
        }
    }

    private fun resolveSystemPackageInstallerPkg(intent: Intent): String? {
        return try {
            val matches = appContext.packageManager.queryIntentActivities(intent, 0)
            matches.firstOrNull {
                val pkg = it.activityInfo?.packageName.orEmpty()
                pkg == "com.google.android.packageinstaller" || pkg == "com.android.packageinstaller"
            }?.activityInfo?.packageName
                ?: matches.firstOrNull {
                    val appInfo = it.activityInfo?.applicationInfo
                    appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                }?.activityInfo?.packageName
        } catch (_: Exception) {
            null
        }
    }

    private fun launchFileProviderInstaller(apkFile: File): Boolean {
        return try {
            val contentUri = FileProvider.getUriForFile(
                appContext,
                "${appContext.packageName}.fileprovider",
                apkFile
            )
            @Suppress("DEPRECATION")
            val installIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
                putExtra(Intent.EXTRA_RETURN_RESULT, true)
            }
            resolveSystemPackageInstallerPkg(installIntent)?.let { installIntent.setPackage(it) }
            appContext.startActivity(installIntent)
            true
        } catch (_: Exception) {
            try {
                val contentUri = FileProvider.getUriForFile(
                    appContext,
                    "${appContext.packageName}.fileprovider",
                    apkFile
                )
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(contentUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                resolveSystemPackageInstallerPkg(viewIntent)?.let { viewIntent.setPackage(it) }
                appContext.startActivity(viewIntent)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun completeOneTapInstall(onNeedInstallPermission: () -> Unit = {}) {
        val current = _state.value
        if (current is AppUpdateUiState.CachedApkReady) {
            installCachedApk(onNeedInstallPermission)
            return
        }
        if (current is AppUpdateUiState.ReadyToInstall && current.isPreviewAnimation) {
            _state.value = AppUpdateUiState.UpToDate(
                versionName = BuildConfig.VERSION_NAME,
                versionCode = BuildConfig.VERSION_CODE,
                note = "Preview finished! New updates auto-download silently and apply with 1-Tap Install.",
                playConnected = false
            )
            return
        }
        _state.value = AppUpdateUiState.Installing
        playUpdateManager.completeUpdate()
            .addOnFailureListener {
                _state.value = AppUpdateUiState.Error(
                    message = "Install trigger failed. Restart the app or try checking for updates again."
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

    fun resetToIdle() {
        downloadJob?.cancel()
        _state.value = AppUpdateUiState.Idle
    }

    companion object {
        private fun cacheDirFor(context: Context): File =
            File(context.applicationContext.cacheDir, APK_CACHE_SUBDIR).apply { mkdirs() }

        private fun saveCachedRecord(context: Context, ready: AppUpdateUiState.CachedApkReady) {
            context.applicationContext.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LAST_DOWNLOAD_TAG, ready.tagName)
                .putString(KEY_LAST_DOWNLOAD_FILE, ready.filePath)
                .putLong(KEY_LAST_DOWNLOAD_SIZE, ready.apkSizeBytes)
                .putString(KEY_LAST_DOWNLOAD_RELEASE_URL, ready.releaseUrl)
                .putInt(KEY_LAST_DOWNLOAD_VERSION_CODE, ready.versionCode ?: -1)
                .putString(KEY_LAST_DOWNLOAD_VERSION_NAME, ready.versionName.orEmpty())
                .apply()
        }

        private fun clearCachedRecord(context: Context) {
            context.applicationContext.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_LAST_DOWNLOAD_ID)
                .remove(KEY_LAST_DOWNLOAD_TAG)
                .remove(KEY_LAST_DOWNLOAD_FILE)
                .remove(KEY_LAST_DOWNLOAD_SIZE)
                .remove(KEY_LAST_DOWNLOAD_URL)
                .remove(KEY_LAST_DOWNLOAD_RELEASE_URL)
                .remove(KEY_LAST_DOWNLOAD_VERSION_CODE)
                .remove(KEY_LAST_DOWNLOAD_VERSION_NAME)
                .apply()
        }

        fun getValidCachedApkForTag(context: Context, tagName: String): AppUpdateUiState.CachedApkReady? {
            val prefs = context.applicationContext.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)
            val savedTag = prefs.getString(KEY_LAST_DOWNLOAD_TAG, "").orEmpty()
            val path = prefs.getString(KEY_LAST_DOWNLOAD_FILE, "").orEmpty()
            if (savedTag != tagName || path.isBlank()) return null
            val file = File(path)
            if (!file.exists() || file.length() < MIN_VALID_APK_BYTES) return null
            return AppUpdateUiState.CachedApkReady(
                tagName = savedTag,
                versionName = prefs.getString(KEY_LAST_DOWNLOAD_VERSION_NAME, "").orEmpty().ifBlank { null },
                versionCode = prefs.getInt(KEY_LAST_DOWNLOAD_VERSION_CODE, -1).takeIf { it > 0 },
                filePath = file.absolutePath,
                apkSizeBytes = file.length(),
                releaseUrl = prefs.getString(KEY_LAST_DOWNLOAD_RELEASE_URL, "").orEmpty()
            )
        }

        fun downloadApkFileToPrivateCache(
            appContext: Context,
            apkUrl: String,
            tagName: String,
            expectedSizeBytes: Long,
            onProgress: (Long, Long) -> Unit = { _, _ -> }
        ): File? {
            purgePrivateCacheDir(appContext)
            clearCachedRecord(appContext)
            val safeTag = tagName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val dir = cacheDirFor(appContext)
            val tmpFile = File(dir, "jimku_${safeTag}.tmp")
            val finalFile = File(dir, "jimku_${safeTag}.apk")
            var conn: HttpURLConnection? = null
            return try {
                var currentUrl = apkUrl
                var hops = 0
                while (hops < 5) {
                    conn?.disconnect()
                    conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                        instanceFollowRedirects = false
                        connectTimeout = 15_000
                        readTimeout = 30_000
                        setRequestProperty("User-Agent", "JimkuPolam-Android/${BuildConfig.VERSION_NAME}")
                    }
                    val code = conn.responseCode
                    if (code in 300..399) {
                        val loc = conn.getHeaderField("Location").orEmpty()
                        if (loc.startsWith("https://")) {
                            currentUrl = loc
                            hops++
                            continue
                        }
                        return null
                    }
                    break
                }
                val activeConn = conn ?: return null
                if (activeConn.responseCode !in 200..299) return null
                val contentLength = activeConn.contentLengthLong.takeIf { it > 0L } ?: expectedSizeBytes
                var totalRead = 0L
                var lastEmitMs = 0L
                activeConn.inputStream.use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buf)
                            if (read == -1) break
                            output.write(buf, 0, read)
                            totalRead += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmitMs >= 140L) {
                                lastEmitMs = now
                                onProgress(totalRead, contentLength)
                            }
                        }
                        output.flush()
                    }
                }
                onProgress(totalRead, contentLength.coerceAtLeast(totalRead))

                if (totalRead < MIN_VALID_APK_BYTES) {
                    tmpFile.delete()
                    return null
                }
                val header = ByteArray(2)
                tmpFile.inputStream().use { it.read(header) }
                if (header[0] != 0x50.toByte() || header[1] != 0x4B.toByte()) {
                    tmpFile.delete()
                    return null
                }
                if (finalFile.exists()) finalFile.delete()
                if (!tmpFile.renameTo(finalFile)) {
                    tmpFile.copyTo(finalFile, overwrite = true)
                    tmpFile.delete()
                }
                finalFile
            } catch (_: Exception) {
                tmpFile.delete()
                null
            } finally {
                conn?.disconnect()
            }
        }

        suspend fun downloadReleaseToCacheIfNeeded(
            context: Context,
            release: GitHubReleaseInfo
        ): AppUpdateUiState.CachedApkReady? = withContext(Dispatchers.IO) {
            val appCtx = context.applicationContext
            getValidCachedApkForTag(appCtx, release.tagName)?.let { return@withContext it }
            val dlUrl = release.apkDownloadUrl ?: return@withContext null
            val file = downloadApkFileToPrivateCache(
                appContext = appCtx,
                apkUrl = dlUrl,
                tagName = release.tagName,
                expectedSizeBytes = release.apkSizeBytes
            ) ?: return@withContext null
            val ready = AppUpdateUiState.CachedApkReady(
                tagName = release.tagName,
                versionName = release.latestVersionName,
                versionCode = release.latestVersionCode,
                filePath = file.absolutePath,
                apkSizeBytes = file.length(),
                releaseUrl = release.releaseUrl
            )
            saveCachedRecord(appCtx, ready)
            ready
        }

        fun purgePrivateCacheDir(context: Context) {
            try {
                val dir = File(context.applicationContext.cacheDir, APK_CACHE_SUBDIR)
                if (dir.exists()) {
                    dir.listFiles()?.forEach { it.delete() }
                }
            } catch (_: Exception) {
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
