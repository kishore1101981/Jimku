package com.example.data

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

private val Context.updateDataStore by preferencesDataStore(name = "jimku_update_prefs")

class UpdatePreferences(private val context: Context) {
    private val autoCheckKey = booleanPreferencesKey("auto_check_enabled")
    private val silentDownloadKey = booleanPreferencesKey("silent_download_enabled")
    private val notifyOnOpenKey = booleanPreferencesKey("notify_on_open_enabled")
    private val backgroundAlertsKey = booleanPreferencesKey("background_alerts_enabled")
    private val lastCheckedKey = longPreferencesKey("last_checked_epoch_ms")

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
        val playConnected: Boolean
    ) : AppUpdateUiState

    data class UpdateAvailable(
        val availableVersionCode: Int,
        val totalBytes: Long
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

    data object Installing : AppUpdateUiState

    data class Error(
        val message: String,
        val storeFallbackAvailable: Boolean = true
    ) : AppUpdateUiState
}

/**
 * Google Play-compliant background ("flexible") updater using Play In-App Updates API.
 * Never requests REQUEST_INSTALL_PACKAGES or sideloads raw APKs.
 */
class JimkuAppUpdateController(private val context: Context) {
    private val appContext = context.applicationContext
    private val playUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(appContext)
    private var pendingUpdateInfo: AppUpdateInfo? = null
    private var listenerRegistered = false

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

    fun checkForUpdate(
        autoStartFlexible: Boolean,
        launcher: ActivityResultLauncher<IntentSenderRequest>? = null
    ) {
        _state.value = AppUpdateUiState.Checking
        val task = try {
            playUpdateManager.appUpdateInfo
        } catch (_: Exception) {
            _state.value = AppUpdateUiState.UpToDate(
                versionName = BuildConfig.VERSION_NAME,
                versionCode = BuildConfig.VERSION_CODE,
                note = "Google Play updates are unavailable on this device. You can preview the 0%→100% gym animation below.",
                playConnected = false
            )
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
                        _state.value = AppUpdateUiState.UpToDate(
                            versionName = BuildConfig.VERSION_NAME,
                            versionCode = BuildConfig.VERSION_CODE,
                            note = "You're on the latest Google Play release.",
                            playConnected = true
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
                    _state.value = AppUpdateUiState.UpToDate(
                        versionName = BuildConfig.VERSION_NAME,
                        versionCode = BuildConfig.VERSION_CODE,
                        note = "Google Play silent updates activate automatically once installed from the Play Store. You can preview the 0%→100% gym update animation below.",
                        playConnected = false
                    )
                } else {
                    _state.value = AppUpdateUiState.Error(
                        message = "Could not reach Google Play right now. Check your connection or open the Play Store listing."
                    )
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

    fun resetToIdle() {
        _state.value = AppUpdateUiState.Idle
    }

    companion object {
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
