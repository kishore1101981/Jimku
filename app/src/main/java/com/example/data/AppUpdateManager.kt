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
        val sizeBytes: Long
    ) : AppUpdateUiState

    data object Installing : AppUpdateUiState

    data class Error(
        val message: String,
        val storeFallbackAvailable: Boolean = true
    ) : AppUpdateUiState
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

    fun resolveEffectiveRepo(context: Context, overrideRepo: String? = null): String {
        val fromOverride = overrideRepo?.let { normalizeRepo(it) }.orEmpty()
        if (fromOverride.isNotEmpty()) return fromOverride
        val saved = context.getSharedPreferences(GITHUB_REPO_PREFS, Context.MODE_PRIVATE)
            .getString(KEY_GITHUB_REPO, "")
            .orEmpty()
        val fromPrefs = normalizeRepo(saved)
        if (fromPrefs.isNotEmpty()) return fromPrefs
        return normalizeRepo(BuildConfig.GITHUB_REPO)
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

    private val _state = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Idle)
    val state: StateFlow<AppUpdateUiState> = _state.asStateFlow()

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
        githubRepoOverride: String?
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
            } else if (release != null) {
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
        usePlayStore: Boolean = false,
        onPlayUnavailable: ((String) -> Unit)? = null
    ) {
        _state.value = AppUpdateUiState.Checking
        // Direct release channel mode: check published releases immediately without Play Store blocking.
        if (!usePlayStore) {
            checkGitHubFallback(playConnected = false, githubRepoOverride = githubRepoOverride)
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
        tagName: String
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
        val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: run {
            _state.value = AppUpdateUiState.Error(
                message = "Download service is unavailable on this device."
            )
            return false
        }
        val safeName = apkFileName
            ?.trim()
            ?.replace(Regex("[^A-Za-z0-9._-]"), "_")
            ?.takeIf { it.endsWith(".apk", ignoreCase = true) }
            ?: "jimku-polam-${tagName.replace(Regex("[^A-Za-z0-9._-]"), "_")}.apk"

        return try {
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setTitle("Jimku Polam $tagName")
                setDescription("Downloading update in background...")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(false)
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
                            val status = if (statusIdx >= 0) c.getInt(statusIdx) else DownloadManager.STATUS_PENDING
                            val soFar = if (soFarIdx >= 0) c.getLong(soFarIdx).coerceAtLeast(0L) else 0L
                            val total = if (totalIdx >= 0) c.getLong(totalIdx).coerceAtLeast(0L) else 0L
                            when (status) {
                                DownloadManager.STATUS_SUCCESSFUL -> {
                                    finished = true
                                    _state.value = AppUpdateUiState.DownloadedToDevice(
                                        fileName = safeName,
                                        tagName = tagName,
                                        sizeBytes = if (total > 0L) total else soFar
                                    )
                                }
                                DownloadManager.STATUS_FAILED -> {
                                    finished = true
                                    _state.value = AppUpdateUiState.Error(
                                        message = "Download failed for $tagName. Check your internet connection and tap Check Again."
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
