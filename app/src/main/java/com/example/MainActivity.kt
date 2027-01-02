package com.example

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DirectionsRun
import android.nfc.NfcAdapter
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import com.example.data.NfcShareManager
import com.example.ui.components.ColorOsNfcGlowOverlay
import com.example.ui.components.ColorOsNfcTouchToShareSheet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppUpdateUiState
import com.example.data.AppUsageTracker
import com.example.data.Challenge
import com.example.data.ChallengeActivityEvent
import com.example.data.ChallengeCompletion
import com.example.data.ChallengeParticipant
import com.example.data.ChallengeTask
import com.example.data.DifficultyLevel
import com.example.data.ExerciseCatalog
import com.example.data.FeedPost
import com.example.data.FocusArea
import com.example.data.GroupChallengeAlertCache
import com.example.data.GymIconPackId
import com.example.data.GymThemeCatalog
import com.example.data.GymThemeManager
import com.example.data.HealthDailyLog
import com.example.data.IconPackManager
import com.example.data.IronCoreRepository
import com.example.data.JimkuAppUpdateController
import com.example.data.JoinedChallengeSummary
import com.example.data.UpdateAlertHistory
import com.example.data.MealLog
import com.example.data.NothingWidgetBridge
import com.example.data.OwnerTelemetryRepository
import com.example.data.PersonalRecord
import com.example.data.ProgressPhotoMeta
import com.example.data.ReminderScheduler
import com.example.data.ReportExporter
import com.example.data.UpdatePreferences
import com.example.data.UserProfile
import com.example.data.WatchCatalog
import com.example.data.WatchPreferences
import com.example.data.WearOsSyncManager
import com.example.data.WorkoutLog
import com.example.data.WorkoutRoutine
import com.example.data.configureAppCheck
import com.example.data.safeFirebaseAuth
import com.example.ui.components.AnimatedGymBackdrop
import com.example.ui.components.AppDiagnosticsSheet
import com.example.ui.components.AppMenuSheet
import com.example.ui.components.AppUpdateSheet
import com.example.ui.components.IronCoreGlowSplash
import com.example.ui.components.JimkuMeaningCatalog
import com.example.ui.components.JimkuMeaningEasterEggDialog
import com.example.ui.components.NothingWidgetSheet
import com.example.ui.components.SecretOwnerSettingsSheet
import com.example.ui.components.TripleTapDetector
import com.example.ui.components.WatchCompanionSheet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommunityVaultScreen
import com.example.ui.screens.ExercisesScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MealsScannerScreen
import com.example.ui.screens.RoutinesWorkoutScreen
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.FrostedWhite
import com.example.ui.theme.IronCoreTheme
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronSurface
import com.example.ui.theme.LocalGymTheme
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan
import com.example.ui.viewmodel.ActiveWorkoutState
import com.example.ui.viewmodel.DataUiState
import com.example.ui.viewmodel.GuestIronCoreViewModel
import com.example.ui.viewmodel.IronCoreViewModel
import com.example.ui.viewmodel.MealScanUiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    private var openUpdatesSignal by mutableIntStateOf(0)
    private var autoStartUpdateSignal by mutableIntStateOf(0)
    private var openChallengesSignal by mutableIntStateOf(0)
    private var widgetStartWorkoutSignal by mutableIntStateOf(0)
    private var widgetStartRoutineId by mutableStateOf("")

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val nfcPayload = NfcShareManager.parseNdefIntent(intent)
        if (nfcPayload != null) {
            NfcShareManager.triggerSuccessfulShare(this, nfcPayload, isSender = false)
        }
        if (intent.getBooleanExtra("open_app_update_sheet", false)) {
            openUpdatesSignal++
        }
        if (intent.getBooleanExtra(ReminderScheduler.EXTRA_AUTO_START_UPDATE, false)) {
            autoStartUpdateSignal++
        }
        if (intent.getBooleanExtra(ReminderScheduler.EXTRA_OPEN_CHALLENGES_TAB, false)) {
            openChallengesSignal++
        }
        when (intent.getStringExtra(NothingWidgetBridge.EXTRA_WIDGET_ACTION)) {
            NothingWidgetBridge.ACTION_START_WORKOUT -> {
                widgetStartRoutineId = intent.getStringExtra(NothingWidgetBridge.EXTRA_WIDGET_ROUTINE_ID).orEmpty()
                widgetStartWorkoutSignal++
            }
            NothingWidgetBridge.ACTION_OPEN_CHALLENGES -> {
                openChallengesSignal++
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE Compose UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)
        handleIncomingIntent(intent)

        enableEdgeToEdge()
        setContent {
            val activeThemeId by GymThemeManager.observe(applicationContext).collectAsStateWithLifecycle()
            val activeVariation by GymThemeManager.observeVariation(applicationContext).collectAsStateWithLifecycle()
            val activeIconPackId by IconPackManager.observe(applicationContext).collectAsStateWithLifecycle()
            val rawGymTheme = GymThemeCatalog.findById(activeThemeId)
            val isSystemDark = androidx.compose.foundation.isSystemInDarkTheme()
            val activeGymTheme = GymThemeManager.applyVariation(rawGymTheme, activeVariation, isSystemDark)
            IronCoreTheme(gymTheme = activeGymTheme, iconPackId = activeIconPackId) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = activeGymTheme.background
                ) {
                    IronCoreAppContent(
                        openUpdatesSignal = openUpdatesSignal,
                        autoStartUpdateSignal = autoStartUpdateSignal,
                        openChallengesSignal = openChallengesSignal,
                        widgetStartWorkoutSignal = widgetStartWorkoutSignal,
                        widgetStartRoutineId = widgetStartRoutineId
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        enableNfcReaderMode()
    }

    override fun onPause() {
        super.onPause()
        disableNfcReaderMode()
    }

    private fun enableNfcReaderMode() {
        try {
            val adapter = NfcAdapter.getDefaultAdapter(this)
            if (adapter != null && adapter.isEnabled) {
                adapter.enableReaderMode(
                    this,
                    { tag ->
                        val ndef = android.nfc.tech.Ndef.get(tag)
                        if (ndef != null) {
                            try {
                                ndef.connect()
                                val outgoing = NfcShareManager.activePayloadToShare.value
                                if (outgoing != null && ndef.isWritable) {
                                    val msg = NfcShareManager.createNdefMessage(outgoing, packageName)
                                    ndef.writeNdefMessage(msg)
                                    NfcShareManager.triggerSuccessfulShare(this@MainActivity, outgoing, isSender = true)
                                } else {
                                    val readMsg = ndef.ndefMessage
                                    if (readMsg != null) {
                                        val parsed = NfcShareManager.parseNdefMessage(readMsg)
                                        if (parsed != null) {
                                            NfcShareManager.triggerSuccessfulShare(this@MainActivity, parsed, isSender = false)
                                        }
                                    }
                                }
                            } catch (_: Exception) {
                            } finally {
                                try { ndef.close() } catch (_: Exception) {}
                            }
                        }
                    },
                    NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or NfcAdapter.FLAG_READER_NFC_F or NfcAdapter.FLAG_READER_NFC_V or NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS,
                    null
                )
            }
        } catch (_: Exception) {}
    }

    private fun disableNfcReaderMode() {
        try {
            val adapter = NfcAdapter.getDefaultAdapter(this)
            adapter?.disableReaderMode(this)
        } catch (_: Exception) {}
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }
}

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val ironCoreTabs = listOf(
    NavTab("Home", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavTab("Atlas", Icons.Rounded.DirectionsRun, Icons.Outlined.DirectionsRun),
    NavTab("Train", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
    NavTab("Macros", Icons.Rounded.CameraAlt, Icons.Outlined.CameraAlt),
    NavTab("Social", Icons.Rounded.Groups, Icons.Outlined.Groups),
)

@Composable
private fun IronCoreAppContent(
    openUpdatesSignal: Int = 0,
    autoStartUpdateSignal: Int = 0,
    openChallengesSignal: Int = 0,
    widgetStartWorkoutSignal: Int = 0,
    widgetStartRoutineId: String = ""
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val firebaseAuth = remember(context) { safeFirebaseAuth(context) }
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var wallRevealStarted by remember { mutableStateOf(false) }
    var isPreviewSplash by rememberSaveable { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf(firebaseAuth?.currentUser) }
    var guestMode by rememberSaveable { mutableStateOf(false) }
    var showSecretOwnerMenu by rememberSaveable { mutableStateOf(false) }
    val watchPrefs = remember(context) { WatchPreferences(context.applicationContext) }
    val selectedWatchId by watchPrefs.selectedWatchId.collectAsStateWithLifecycle(initialValue = "samsung")

    // Auto app update state & preferences live at the app root so checks + notifications run on EVERY app open (even before login)
    val updatePrefs = remember(context) { UpdatePreferences(context.applicationContext) }
    val autoCheckEnabled by updatePrefs.autoCheckEnabled.collectAsStateWithLifecycle(initialValue = true)
    val silentDownloadEnabled by updatePrefs.silentDownloadEnabled.collectAsStateWithLifecycle(initialValue = true)
    val notifyOnOpenEnabled by updatePrefs.notifyOnOpenEnabled.collectAsStateWithLifecycle(initialValue = true)
    val backgroundAlertsEnabled by updatePrefs.backgroundAlertsEnabled.collectAsStateWithLifecycle(initialValue = true)
    val lastCheckedEpochMs by updatePrefs.lastCheckedEpochMs.collectAsStateWithLifecycle(initialValue = 0L)
    val githubRepoOverride by updatePrefs.githubRepoOverride.collectAsStateWithLifecycle(initialValue = "")
    val playStoreUpdatesEnabled by updatePrefs.playStoreUpdatesEnabled.collectAsStateWithLifecycle(initialValue = false)
    val effectiveGithubRepo = remember(context, githubRepoOverride) {
        com.example.data.GitHubReleaseChecker.resolveEffectiveRepo(context, githubRepoOverride)
    }
    val updateController = remember(context) { JimkuAppUpdateController(context.applicationContext) }
    val appUpdateState by updateController.state.collectAsStateWithLifecycle()

    val controllerInstallNotice by updateController.installNotice.collectAsStateWithLifecycle()
    val activeThemeId by GymThemeManager.observe(context).collectAsStateWithLifecycle()
    val activeVariation by GymThemeManager.observeVariation(context).collectAsStateWithLifecycle()
    val activeIconPackId by IconPackManager.observe(context).collectAsStateWithLifecycle()
    var showAppUpdateSheet by rememberSaveable { mutableStateOf(false) }
    var showDiagnosticsSheet by rememberSaveable { mutableStateOf(false) }
    var openPhoneWidgetsSignal by remember { mutableIntStateOf(0) }
    var ownerOpenChallengesSignal by remember { mutableIntStateOf(0) }
    var showMeaningEasterEgg by rememberSaveable { mutableStateOf(false) }
    var easterEggGreeting by remember { mutableStateOf(JimkuMeaningCatalog.randomGreeting()) }
    val openMeaningEasterEgg: () -> Unit = {
        easterEggGreeting = JimkuMeaningCatalog.randomGreeting(excludeLanguage = easterEggGreeting.language)
        showMeaningEasterEgg = true
    }
    var openNotificationPending by rememberSaveable { mutableStateOf(true) }
    var openBannerTitle by remember { mutableStateOf<String?>(null) }
    var openBannerBody by remember { mutableStateOf<String?>(null) }
    var dismissedBannerKey by rememberSaveable { mutableStateOf("") }
    var installStatusNotice by remember { mutableStateOf<String?>(null) }
    var requestedNotifPermissionThisSession by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(controllerInstallNotice) {
        if (!controllerInstallNotice.isNullOrBlank()) {
            installStatusNotice = controllerInstallNotice
        }
    }

    val postUpdateNotificationIfNeeded: (AppUpdateUiState) -> Unit = { state ->
        when (state) {
            is AppUpdateUiState.UpdateAvailable -> {
                if (!UpdateAlertHistory.isPlayNotified(context, state.availableVersionCode)) {
                    val sent = ReminderScheduler.showAppUpdateNotification(
                        context,
                        "New Version Update Available",
                        "Build ${state.availableVersionCode} is available (current: Build ${BuildConfig.VERSION_CODE}). Tap to update."
                    )
                    if (sent) UpdateAlertHistory.markPlayNotified(context, state.availableVersionCode)
                }
            }
            is AppUpdateUiState.CachedApkReady -> {
                if (!UpdateAlertHistory.isReadyNotified(context, state.tagName)) {
                    val sent = ReminderScheduler.showAppUpdateNotification(
                        context,
                        "Update Ready for 1-Tap Install: ${state.tagName}",
                        "Downloaded silently to private cache. Tap to 1-tap install now."
                    )
                    if (sent) UpdateAlertHistory.markReadyNotified(context, state.tagName)
                }
            }
            is AppUpdateUiState.ReadyToInstall -> {
                val readyKey = "play_${state.availableVersionCode ?: 0}"
                if (!state.isPreviewAnimation && !UpdateAlertHistory.isReadyNotified(context, readyKey)) {
                    val sent = ReminderScheduler.showAppUpdateNotification(
                        context,
                        "New Version Update Ready to Install",
                        "Tap to restart Jimku Polam and apply your new update."
                    )
                    if (sent) UpdateAlertHistory.markReadyNotified(context, readyKey)
                }
            }
            is AppUpdateUiState.GitHubUpdateAvailable -> {
                if (!UpdateAlertHistory.isUpdateNotified(context, state.tagName)) {
                    val sent = ReminderScheduler.showAppUpdateNotification(
                        context,
                        "New Release Available: ${state.tagName}",
                        "Jimku Polam ${state.latestVersionName?.let { "v$it" } ?: state.tagName} is available (you have v${BuildConfig.VERSION_NAME}). Tap to update."
                    )
                    if (sent) UpdateAlertHistory.markUpdateNotified(context, state.tagName)
                }
            }
            else -> Unit
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (backgroundAlertsEnabled) {
                ReminderScheduler.scheduleAutoUpdateCheck(context.applicationContext, intervalHours = 2L)
            }
            if (notifyOnOpenEnabled) {
                postUpdateNotificationIfNeeded(appUpdateState)
            }
        }
    }

    val updateFlowLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { _ ->
        // Play InstallStateUpdatedListener receives progress & completion updates automatically.
    }

    val unknownSourcesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        if (updateController.canRequestPackageInstalls()) {
            installStatusNotice = null
            updateController.completeOneTapInstall()
        } else {
            installStatusNotice = "Enable 'Allow from this source' for Jimku Polam to finish 1-Tap Install."
        }
    }

    val confirmApkInstallLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ ->
        // BroadcastReceiver handles STATUS_SUCCESS / STATUS_FAILURE_ABORTED outcomes cleanly.
    }

    LaunchedEffect(updateController) {
        updateController.confirmInstallIntents.collect { confirmIntent ->
            try {
                confirmApkInstallLauncher.launch(confirmIntent)
            } catch (_: Exception) {
                try {
                    confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(confirmIntent)
                } catch (_: Exception) {
                    installStatusNotice = "Could not open the system installer prompt. Check 'Install unknown apps' in Settings and try again."
                }
            }
        }
    }

    val requestOneTapInstallWithPermCheck: () -> Unit = {
        updateController.clearInstallNotice()
        installStatusNotice = null
        updateController.completeOneTapInstall {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                installStatusNotice = "Allow Jimku Polam to install updates once — installation will resume automatically."
                val settingsIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                )
                try {
                    unknownSourcesLauncher.launch(settingsIntent)
                } catch (_: Exception) {
                    installStatusNotice = "Open Phone Settings → Apps → Jimku Polam → Install unknown apps and enable it."
                }
            }
        }
    }

    val triggerDirectUpdateDownload: () -> Unit = {
        showAppUpdateSheet = true
        when (val s = appUpdateState) {
            is AppUpdateUiState.CachedApkReady -> {
                requestOneTapInstallWithPermCheck()
            }
            is AppUpdateUiState.ReadyToInstall -> {
                if (!s.isPreviewAnimation) requestOneTapInstallWithPermCheck()
            }
            is AppUpdateUiState.UpdateAvailable -> {
                updateController.startFlexibleDownload(updateFlowLauncher)
            }
            is AppUpdateUiState.GitHubUpdateAvailable -> {
                installStatusNotice = null
                coroutineScope.launch {
                    updatePrefs.recordCheckTimestamp()
                    updateController.checkForUpdate(
                        autoStartFlexible = silentDownloadEnabled,
                        launcher = updateFlowLauncher,
                        githubRepoOverride = effectiveGithubRepo,
                        usePlayStore = playStoreUpdatesEnabled,
                        forceCheck = true,
                        onPlayUnavailable = { notice -> installStatusNotice = notice }
                    )
                }
            }
            else -> {
                installStatusNotice = null
                coroutineScope.launch {
                    updatePrefs.recordCheckTimestamp()
                    updateController.checkForUpdate(
                        autoStartFlexible = silentDownloadEnabled,
                        launcher = updateFlowLauncher,
                        githubRepoOverride = effectiveGithubRepo,
                        usePlayStore = playStoreUpdatesEnabled,
                        forceCheck = true,
                        onPlayUnavailable = { notice -> installStatusNotice = notice }
                    )
                }
            }
        }
    }

    LaunchedEffect(openUpdatesSignal) {
        if (openUpdatesSignal > 0) {
            showAppUpdateSheet = true
        }
    }

    LaunchedEffect(autoStartUpdateSignal) {
        if (autoStartUpdateSignal > 0) {
            triggerDirectUpdateDownload()
        }
    }

    // Request notification permission smoothly on Android 13+ so update alerts always show
    LaunchedEffect(notifyOnOpenEnabled, backgroundAlertsEnabled) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            (notifyOnOpenEnabled || backgroundAlertsEnabled) &&
            !requestedNotifPermissionThisSession &&
            !ReminderScheduler.hasNotificationPermission(context)
        ) {
            requestedNotifPermissionThisSession = true
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Schedule/cancel periodic background update check (never resets timer when already scheduled)
    LaunchedEffect(backgroundAlertsEnabled) {
        if (backgroundAlertsEnabled) {
            ReminderScheduler.scheduleAutoUpdateCheck(context.applicationContext, intervalHours = 2L)
        } else {
            ReminderScheduler.cancelAutoUpdateCheck(context.applicationContext)
        }
    }

    // Record daily app open, schedule daily inactivity check, and purge old installed APKs so storage stays clean
    LaunchedEffect(Unit) {
        val snap = AppUsageTracker.recordAppOpen(context)
        if (snap.inactivityAlertsEnabled) {
            ReminderScheduler.scheduleInactivityCheck(
                context = context.applicationContext,
                hour = snap.inactivityCheckHour,
                minute = snap.inactivityCheckMinute
            )
        }
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            updateController.cleanupAllOldInstalledApks()
        }
    }

    DisposableEffect(updateController) {
        updateController.startListening()
        onDispose { updateController.stopListening() }
    }

    // Re-check for updates automatically on app open & foreground resume
    val latestAutoCheck by rememberUpdatedState(autoCheckEnabled)
    val latestSilentDownload by rememberUpdatedState(silentDownloadEnabled)
    val latestNotifyOnOpen by rememberUpdatedState(notifyOnOpenEnabled)
    val latestGithubRepo by rememberUpdatedState(effectiveGithubRepo)
    val latestUsePlayStore by rememberUpdatedState(playStoreUpdatesEnabled)
    DisposableEffect(lifecycleOwner, updateController) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && latestAutoCheck) {
                if (updateController.isDownloadOrReadyActive()) {
                    return@LifecycleEventObserver
                }
                openNotificationPending = latestNotifyOnOpen
                coroutineScope.launch { updatePrefs.recordCheckTimestamp() }
                updateController.checkForUpdate(
                    autoStartFlexible = latestSilentDownload,
                    launcher = updateFlowLauncher,
                    githubRepoOverride = latestGithubRepo,
                    usePlayStore = latestUsePlayStore,
                    forceCheck = false
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Surface each new release automatically via push notification AND in-app prompt once splash finishes
    LaunchedEffect(appUpdateState, notifyOnOpenEnabled, showSplash) {
        when (val s = appUpdateState) {
            is AppUpdateUiState.UpdateAvailable -> {
                openNotificationPending = false
                openBannerTitle = null
                openBannerBody = null
                if (notifyOnOpenEnabled) {
                    postUpdateNotificationIfNeeded(s)
                }
                if (!showSplash && UpdateAlertHistory.claimPlayPrompt(context, s.availableVersionCode)) {
                    showAppUpdateSheet = true
                }
            }
            is AppUpdateUiState.CachedApkReady -> {
                openNotificationPending = false
                openBannerTitle = null
                openBannerBody = null
                if (notifyOnOpenEnabled) {
                    postUpdateNotificationIfNeeded(s)
                }
                if (!showSplash && UpdateAlertHistory.claimReadyPrompt(context, s.tagName)) {
                    showAppUpdateSheet = true
                }
            }
            is AppUpdateUiState.GitHubUpdateAvailable -> {
                openNotificationPending = false
                openBannerTitle = null
                openBannerBody = null
                if (notifyOnOpenEnabled) {
                    postUpdateNotificationIfNeeded(s)
                }
                if (!showSplash && UpdateAlertHistory.claimUpdatePrompt(context, s.tagName)) {
                    showAppUpdateSheet = true
                }
            }
            is AppUpdateUiState.ReadyToInstall -> {
                if (!s.isPreviewAnimation) {
                    openNotificationPending = false
                    openBannerTitle = null
                    openBannerBody = null
                    val readyKey = "play_${s.availableVersionCode ?: 0}"
                    if (notifyOnOpenEnabled) {
                        postUpdateNotificationIfNeeded(s)
                    }
                    if (!showSplash && UpdateAlertHistory.claimReadyPrompt(context, readyKey)) {
                        showAppUpdateSheet = true
                    }
                }
            }
            is AppUpdateUiState.UpToDate -> {
                if (openNotificationPending) {
                    openNotificationPending = false
                }
            }
            is AppUpdateUiState.Error -> {
                if (openNotificationPending) {
                    openNotificationPending = false
                }
            }
            else -> Unit
        }
    }

    // Auto-dismiss the app-open status pill after 6 seconds (update-available banners stay until tapped)
    LaunchedEffect(openBannerTitle) {
        if (openBannerTitle != null) {
            delay(6000L)
            openBannerTitle = null
            openBannerBody = null
        }
    }

    DisposableEffect(firebaseAuth) {
        if (firebaseAuth == null) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
                if (auth.currentUser != null) guestMode = false
            }
            firebaseAuth.addAuthStateListener(listener)
            onDispose { firebaseAuth.removeAuthStateListener(listener) }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(IronObsidian)) {
        // Full-screen looping realistic workout video running behind the entire app
        AnimatedGymBackdrop(
            modifier = Modifier.fillMaxSize(),
            overlayStrength = if (currentUser == null && !guestMode) 0.28f else 0.68f,
            playing = !showSplash
        )

        val triggerCheckForUpgrade: () -> Unit = {
            openNotificationPending = notifyOnOpenEnabled
            coroutineScope.launch { updatePrefs.recordCheckTimestamp() }
            updateController.checkForUpdate(
                autoStartFlexible = silentDownloadEnabled,
                launcher = updateFlowLauncher,
                githubRepoOverride = effectiveGithubRepo,
                usePlayStore = playStoreUpdatesEnabled
            )
        }

        when {
            currentUser != null -> {
                val uid = currentUser!!.uid
                key(uid) {
                    IronCoreAuthenticatedShell(
                        uid = uid,
                        openChallengesSignal = openChallengesSignal + ownerOpenChallengesSignal,
                        openPhoneWidgetsSignal = openPhoneWidgetsSignal,
                        widgetStartWorkoutSignal = widgetStartWorkoutSignal,
                        widgetStartRoutineId = widgetStartRoutineId,
                        appUpdateState = appUpdateState,
                        onOpenAppUpdates = { showAppUpdateSheet = true },
                        onCheckForUpgrade = triggerCheckForUpgrade,
                        onOpenDiagnostics = { showDiagnosticsSheet = true },
                        onOpenSecretOwnerMenu = { showSecretOwnerMenu = true },
                        onTriggerMeaningEasterEgg = openMeaningEasterEgg,
                        onPreviewOpeningVideo = {
                            isPreviewSplash = true
                            wallRevealStarted = false
                            showSplash = true
                        },
                        onAccountSwitched = {
                            currentUser = firebaseAuth?.currentUser
                            guestMode = false
                        },
                        onSignedOut = {
                            currentUser = firebaseAuth?.currentUser
                            guestMode = false
                        }
                    )
                }
            }
            guestMode -> {
                IronCoreGuestShell(
                    openChallengesSignal = openChallengesSignal + ownerOpenChallengesSignal,
                    openPhoneWidgetsSignal = openPhoneWidgetsSignal,
                    widgetStartWorkoutSignal = widgetStartWorkoutSignal,
                    widgetStartRoutineId = widgetStartRoutineId,
                    appUpdateState = appUpdateState,
                    onOpenAppUpdates = { showAppUpdateSheet = true },
                    onCheckForUpgrade = triggerCheckForUpgrade,
                    onOpenDiagnostics = { showDiagnosticsSheet = true },
                    onOpenSecretOwnerMenu = { showSecretOwnerMenu = true },
                    onTriggerMeaningEasterEgg = openMeaningEasterEgg,
                    onPreviewOpeningVideo = {
                        isPreviewSplash = true
                        wallRevealStarted = false
                        showSplash = true
                    },
                    onAccountSwitched = {
                        currentUser = firebaseAuth?.currentUser
                        guestMode = false
                    },
                    onExitGuest = { guestMode = false }
                )
            }
            else -> {
                AuthScreen(
                    onAuthSuccess = {
                        currentUser = firebaseAuth?.currentUser
                        guestMode = false
                    },
                    onContinueAsGuest = { guestMode = true },
                    isWallRevealed = wallRevealStarted || !showSplash,
                    onOpenSecretOwnerMenu = { showSecretOwnerMenu = true },
                    onOpenAppUpdates = { showAppUpdateSheet = true },
                    onOpenDiagnostics = { showDiagnosticsSheet = true },
                    onTriggerMeaningEasterEgg = openMeaningEasterEgg,
                    onReplayIntro = {
                        isPreviewSplash = false
                        wallRevealStarted = false
                        showSplash = true
                    }
                )
            }
        }

        // Persistent top update banner whenever an update is downloading, available, or ready for 1-Tap Install
        val realUpdateKey = when (val s = appUpdateState) {
            is AppUpdateUiState.CachedApkReady -> "cached_${s.tagName}"
            is AppUpdateUiState.GitHubUpdateAvailable -> "gh_${s.tagName}"
            is AppUpdateUiState.ReadyToInstall -> if (!s.isPreviewAnimation) "play_ready_${s.availableVersionCode ?: 0}" else ""
            is AppUpdateUiState.UpdateAvailable -> "play_avail_${s.availableVersionCode}"
            is AppUpdateUiState.Downloading -> if (!s.isPreviewAnimation) "downloading" else ""
            else -> ""
        }
        val isRealUpdateReady = appUpdateState is AppUpdateUiState.CachedApkReady ||
            (appUpdateState is AppUpdateUiState.ReadyToInstall && !(appUpdateState as AppUpdateUiState.ReadyToInstall).isPreviewAnimation)
        val isRealUpdateAvailable = appUpdateState is AppUpdateUiState.GitHubUpdateAvailable ||
            appUpdateState is AppUpdateUiState.UpdateAvailable
        val isRealDownloading = appUpdateState is AppUpdateUiState.Downloading &&
            !(appUpdateState as AppUpdateUiState.Downloading).isPreviewAnimation
        val showBanner = !showSplash && realUpdateKey.isNotEmpty() && dismissedBannerKey != realUpdateKey && !showAppUpdateSheet

        AnimatedVisibility(
            visible = showBanner,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(250)),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            val bannerTitle = when (val s = appUpdateState) {
                is AppUpdateUiState.CachedApkReady -> "Update Ready (${s.tagName}) • Tap to Install"
                is AppUpdateUiState.ReadyToInstall -> "New Version Update Ready • Tap to Install"
                is AppUpdateUiState.GitHubUpdateAvailable -> "New Update Available: ${s.tagName}"
                is AppUpdateUiState.UpdateAvailable -> "New Version Update Available"
                is AppUpdateUiState.Downloading -> "Downloading Update • ${s.progressPercent}%"
                else -> openBannerTitle.orEmpty()
            }
            val bannerBody = when (val s = appUpdateState) {
                is AppUpdateUiState.CachedApkReady -> "${s.versionName?.let { "v$it " } ?: ""}cached silently. Tap INSTALL NOW for 1-Tap Install."
                is AppUpdateUiState.ReadyToInstall -> "Restart & install your new version in one tap."
                is AppUpdateUiState.GitHubUpdateAvailable -> "Tap UPDATE NOW to download and install the latest release."
                is AppUpdateUiState.UpdateAvailable -> "Tap to download and install the latest build."
                is AppUpdateUiState.Downloading -> "Streaming securely to app cache — tap to view progress."
                else -> openBannerBody.orEmpty()
            }
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(IronSurface.copy(alpha = 0.96f))
                    .border(1.5.dp, NeonVolt, RoundedCornerShape(16.dp))
                    .clickable {
                        openBannerTitle = null
                        openBannerBody = null
                        if (isRealUpdateReady) requestOneTapInstallWithPermCheck()
                        else showAppUpdateSheet = true
                    }
                    .padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        Icons.Rounded.SystemUpdate,
                        contentDescription = "App update notification",
                        tint = NeonVolt,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = bannerTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonVolt,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = bannerBody,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isRealUpdateReady || isRealUpdateAvailable || isRealDownloading) {
                    Button(
                        onClick = {
                            openBannerTitle = null
                            openBannerBody = null
                            if (isRealDownloading) showAppUpdateSheet = true
                            else triggerDirectUpdateDownload()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonVolt,
                            contentColor = OnNeonVolt
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .padding(vertical = 4.dp)
                            .testTag("banner_install_now_btn")
                    ) {
                        Text(
                            text = when {
                                isRealUpdateReady -> "INSTALL NOW"
                                isRealDownloading -> "PROGRESS"
                                else -> "UPDATE NOW"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                IconButton(onClick = {
                    dismissedBannerKey = realUpdateKey
                    openBannerTitle = null
                    openBannerBody = null
                }) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Dismiss update notification",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(220))
        ) {
            IronCoreGlowSplash(
                onFinished = {
                    showSplash = false
                    isPreviewSplash = false
                    wallRevealStarted = true
                },
                onExitToLogin = {
                    showSplash = false
                    isPreviewSplash = false
                    wallRevealStarted = true
                    if (currentUser == null) {
                        guestMode = false
                    }
                },
                onWallRevealStart = { wallRevealStarted = true },
                showCardWallStage = (currentUser != null || guestMode || isPreviewSplash),
                isPreviewMode = isPreviewSplash
            )
        }

        if (showAppUpdateSheet) {
            AppUpdateSheet(
                updateState = appUpdateState,
                autoCheckEnabled = autoCheckEnabled,
                silentDownloadEnabled = silentDownloadEnabled,
                notifyOnOpenEnabled = notifyOnOpenEnabled,
                backgroundAlertsEnabled = backgroundAlertsEnabled,
                lastCheckedEpochMs = lastCheckedEpochMs,
                githubRepo = effectiveGithubRepo,
                usePlayStoreUpdates = playStoreUpdatesEnabled,
                onToggleAutoCheck = { enabled ->
                    coroutineScope.launch { updatePrefs.setAutoCheckEnabled(enabled) }
                },
                onToggleSilentDownload = { enabled ->
                    coroutineScope.launch { updatePrefs.setSilentDownloadEnabled(enabled) }
                },
                onToggleNotifyOnOpen = { enabled ->
                    coroutineScope.launch { updatePrefs.setNotifyOnOpenEnabled(enabled) }
                },
                onToggleBackgroundAlerts = { enabled ->
                    coroutineScope.launch { updatePrefs.setBackgroundAlertsEnabled(enabled) }
                },
                onTogglePlayStoreUpdates = { enabled ->
                    coroutineScope.launch {
                        updatePrefs.setPlayStoreUpdatesEnabled(enabled)
                        openNotificationPending = notifyOnOpenEnabled
                        updatePrefs.recordCheckTimestamp()
                        updateController.checkForUpdate(
                            autoStartFlexible = silentDownloadEnabled,
                            launcher = updateFlowLauncher,
                            githubRepoOverride = effectiveGithubRepo,
                            usePlayStore = enabled
                        )
                    }
                },
                onSaveGithubRepo = { repo ->
                    coroutineScope.launch {
                        updatePrefs.setGithubRepoOverride(repo)
                        openNotificationPending = notifyOnOpenEnabled
                        updatePrefs.recordCheckTimestamp()
                        updateController.checkForUpdate(
                            autoStartFlexible = silentDownloadEnabled,
                            launcher = updateFlowLauncher,
                            githubRepoOverride = repo,
                            usePlayStore = playStoreUpdatesEnabled
                        )
                    }
                },
                onTestNotification = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !ReminderScheduler.hasNotificationPermission(context)
                    ) {
                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        val sent = ReminderScheduler.showAppUpdateNotification(
                            context = context,
                            title = "New Version Update Available (Test)",
                            body = "Sample alert: you'll be notified automatically whenever a newer version is ready."
                        )
                        if (sent) {
                            openBannerTitle = "New Version Alert Test Sent!"
                            openBannerBody = "Check your phone notification shade."
                        }
                    }
                },
                onCheckNow = {
                    openNotificationPending = notifyOnOpenEnabled
                    installStatusNotice = null
                    coroutineScope.launch { updatePrefs.recordCheckTimestamp() }
                    updateController.checkForUpdate(
                        autoStartFlexible = silentDownloadEnabled,
                        launcher = updateFlowLauncher,
                        githubRepoOverride = effectiveGithubRepo,
                        usePlayStore = playStoreUpdatesEnabled,
                        forceCheck = true,
                        onPlayUnavailable = { notice -> installStatusNotice = notice }
                    )
                },
                onStartDownload = {
                    updateController.startFlexibleDownload(updateFlowLauncher)
                },
                onOpenReleaseInBrowser = {
                    triggerDirectUpdateDownload()
                },
                onOneTapInstall = {
                    requestOneTapInstallWithPermCheck()
                },
                onPreviewProgressChanged = { pct ->
                    updateController.setPreviewProgress(pct)
                },
                installStatusNotice = installStatusNotice,
                onDismiss = {
                    updateController.clearInstallNotice()
                    installStatusNotice = null
                    showAppUpdateSheet = false
                }
            )
        }

        if (showDiagnosticsSheet) {
            AppDiagnosticsSheet(
                githubRepo = effectiveGithubRepo,
                onOpenAppUpdates = { showAppUpdateSheet = true },
                onDismiss = { showDiagnosticsSheet = false }
            )
        }

        if (showMeaningEasterEgg) {
            JimkuMeaningEasterEggDialog(
                greeting = easterEggGreeting,
                onNextLanguage = {
                    easterEggGreeting = JimkuMeaningCatalog.randomGreeting(excludeLanguage = easterEggGreeting.language)
                },
                onDismiss = { showMeaningEasterEgg = false }
            )
        }

        if (showSecretOwnerMenu) {
            SecretOwnerSettingsSheet(
                currentUserName = currentUser?.displayName ?: "Athlete",
                currentWatchBrand = "Phone",
                onOpenAppUpdates = { showAppUpdateSheet = true },
                onOpenPhoneWidgets = { openPhoneWidgetsSignal++ },
                onOpenChallenges = { ownerOpenChallengesSignal++ },
                onDismiss = { showSecretOwnerMenu = false }
            )
        }

        // ColorOS 17 holographic head-to-head rainbow arc NFC glow overlay
        ColorOsNfcGlowOverlay()
    }
}

@Composable
private fun IronCoreAuthenticatedShell(
    uid: String,
    openChallengesSignal: Int = 0,
    openPhoneWidgetsSignal: Int = 0,
    widgetStartWorkoutSignal: Int = 0,
    widgetStartRoutineId: String = "",
    appUpdateState: AppUpdateUiState,
    onOpenAppUpdates: () -> Unit,
    onCheckForUpgrade: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenSecretOwnerMenu: () -> Unit,
    onOpenGymThemes: () -> Unit = {},
    onOpenIconPacks: () -> Unit = {},
    onTriggerMeaningEasterEgg: () -> Unit,
    onPreviewOpeningVideo: () -> Unit = {},
    onAccountSwitched: () -> Unit = {},
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val vm: IronCoreViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                IronCoreViewModel(repository = IronCoreRepository(context.applicationContext))
            }
        }
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val prsState by vm.personalRecordsState.collectAsStateWithLifecycle()
    val routinesState by vm.routinesState.collectAsStateWithLifecycle()
    val workoutLogsState by vm.workoutLogsState.collectAsStateWithLifecycle()
    val healthLogsState by vm.healthLogsState.collectAsStateWithLifecycle()
    val mealsState by vm.mealsState.collectAsStateWithLifecycle()
    val photosState by vm.progressPhotosState.collectAsStateWithLifecycle()
    val feedState by vm.feedState.collectAsStateWithLifecycle()
    val challengesState by vm.challengesState.collectAsStateWithLifecycle()
    val selectedChallengeId by vm.selectedChallengeId.collectAsStateWithLifecycle()
    val selectedChallengeParticipants by vm.selectedChallengeParticipants.collectAsStateWithLifecycle()
    val selectedChallengeTasks by vm.selectedChallengeTasks.collectAsStateWithLifecycle()
    val selectedChallengeCompletions by vm.selectedChallengeCompletions.collectAsStateWithLifecycle()
    val selectedChallengeEvents by vm.selectedChallengeEvents.collectAsStateWithLifecycle()
    val mealScanState by vm.mealScanState.collectAsStateWithLifecycle()
    val activeWorkout by vm.activeWorkout.collectAsStateWithLifecycle()

    val challengesList = (challengesState as? DataUiState.Success)?.data.orEmpty()
    val snackbarHostState = remember { SnackbarHostState() }
    val shellScope = rememberCoroutineScope()
    val groupNotifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderScheduler.scheduleGroupChallengeDailyReminder(context, hour = 9, minute = 0)
            val msg = GroupChallengeAlertCache.buildDailyPendingDaysMessage(context)
            if (msg != null) {
                ReminderScheduler.showGroupActivityNotification(context, msg.first, msg.second, notificationId = 1004)
            }
        }
    }

    LaunchedEffect(vm) {
        vm.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    LaunchedEffect(vm, challengesList, uid) {
        val createdByMe = challengesList.filter { it.userId == uid }
        val existingSummaries = GroupChallengeAlertCache.loadJoinedChallenges(context)
        val merged = LinkedHashMap<String, JoinedChallengeSummary>()
        existingSummaries.forEach { merged[it.id] = it }
        createdByMe.forEach { ch ->
            merged[ch.id] = JoinedChallengeSummary(
                id = ch.id,
                title = ch.title,
                startMs = ch.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                durationDays = ch.durationDays,
                tasksLeft = merged[ch.id]?.tasksLeft ?: 0L
            )
        }
        val activeIds = merged.keys.toSet()
        if (activeIds.isNotEmpty()) {
            GroupChallengeAlertCache.saveJoinedChallenges(context, merged.values.toList())
            ReminderScheduler.scheduleGroupChallengeDailyReminder(context, hour = 9, minute = 0)
            vm.syncWatchedGroupChallenges(activeIds)
        } else {
            ReminderScheduler.cancelGroupChallengeDailyReminder(context)
        }
    }

    LaunchedEffect(vm) {
        vm.newlyCreatedChallengeId.collect { createdId ->
            val ch = challengesList.firstOrNull { it.id == createdId }
            GroupChallengeAlertCache.upsertJoinedChallenge(
                context,
                JoinedChallengeSummary(
                    id = createdId,
                    title = ch?.title ?: "Group Challenge",
                    startMs = System.currentTimeMillis(),
                    durationDays = ch?.durationDays ?: 30L,
                    tasksLeft = 3L
                )
            )
            ReminderScheduler.scheduleGroupChallengeDailyReminder(context, hour = 9, minute = 0)
            val allIds = GroupChallengeAlertCache.loadJoinedChallenges(context).map { it.id } + createdId
            vm.syncWatchedGroupChallenges(allIds.toSet())
        }
    }

    LaunchedEffect(vm, uid) {
        vm.groupEventAlerts.collect { ev ->
            if (ev.actorUid == uid) return@collect
            if (GroupChallengeAlertCache.claimEventNotification(context, ev.id)) {
                val (title, body) = GroupChallengeAlertCache.formatActivityNotification(ev)
                ReminderScheduler.showGroupActivityNotification(context, title, body)
            }
        }
    }

    IronCoreDashboardScaffold(
        snackbarHostState = snackbarHostState,
        openChallengesSignal = openChallengesSignal,
        openPhoneWidgetsSignal = openPhoneWidgetsSignal,
        widgetStartWorkoutSignal = widgetStartWorkoutSignal,
        widgetStartRoutineId = widgetStartRoutineId,
        currentUserId = uid,
        profile = (profileState as? DataUiState.Success)?.data,
        prs = (prsState as? DataUiState.Success)?.data.orEmpty(),
        routines = (routinesState as? DataUiState.Success)?.data.orEmpty(),
        workoutLogs = (workoutLogsState as? DataUiState.Success)?.data.orEmpty(),
        healthLogs = (healthLogsState as? DataUiState.Success)?.data.orEmpty(),
        meals = (mealsState as? DataUiState.Success)?.data.orEmpty(),
        photos = (photosState as? DataUiState.Success)?.data.orEmpty(),
        feed = (feedState as? DataUiState.Success)?.data.orEmpty(),
        challenges = challengesList,
        selectedChallengeId = selectedChallengeId,
        challengeParticipants = selectedChallengeParticipants,
        challengeTasks = selectedChallengeTasks,
        challengeCompletions = selectedChallengeCompletions,
        challengeEvents = selectedChallengeEvents,
        onSelectChallenge = { vm.selectChallenge(it) },
        onSyncTrainExercise = { exId, exName ->
            val summaries = GroupChallengeAlertCache.loadJoinedChallenges(context)
            val candidateIds = (
                summaries.map { it.id } +
                    challengesList.filter { it.userId == uid }.map { it.id } +
                    listOfNotNull(selectedChallengeId)
                ).distinct()
            vm.syncCompletedExerciseToGroups(
                exerciseId = exId,
                exerciseName = exName,
                candidateChallengeIds = candidateIds
            ) { synced ->
                val byId = summaries.associateBy { it.id }
                synced.forEach { (chId, left) ->
                    val prev = byId[chId]
                    val ch = challengesList.firstOrNull { it.id == chId }
                    GroupChallengeAlertCache.upsertJoinedChallenge(
                        context,
                        JoinedChallengeSummary(
                            id = chId,
                            title = prev?.title ?: ch?.title ?: "Group Challenge",
                            startMs = prev?.startMs ?: ch?.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                            durationDays = prev?.durationDays ?: ch?.durationDays ?: 30L,
                            tasksLeft = left.coerceAtLeast(0L)
                        )
                    )
                }
            }
        },
        onToggleChallengeTask = { chId, gName, task, markDone ->
            vm.toggleChallengeTask(chId, gName, task, markDone)
            val ch = challengesList.firstOrNull { it.id == chId }
            val total = selectedChallengeTasks.size
            val doneNow = selectedChallengeCompletions.count { it.userId == uid } + if (markDone) 1 else -1
            GroupChallengeAlertCache.upsertJoinedChallenge(
                context,
                JoinedChallengeSummary(
                    id = chId,
                    title = gName,
                    startMs = ch?.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                    durationDays = ch?.durationDays ?: 30L,
                    tasksLeft = (total - doneNow).coerceAtLeast(0).toLong()
                )
            )
        },
        onSendTestGroupReminder = { ch ->
            GroupChallengeAlertCache.upsertJoinedChallenge(
                context,
                JoinedChallengeSummary(
                    id = ch.id,
                    title = ch.title,
                    startMs = ch.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                    durationDays = ch.durationDays,
                    tasksLeft = (selectedChallengeTasks.size - selectedChallengeCompletions.count { it.userId == uid }).coerceAtLeast(0).toLong()
                )
            )
            ReminderScheduler.scheduleGroupChallengeDailyReminder(context, hour = 9, minute = 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !ReminderScheduler.hasNotificationPermission(context)
            ) {
                groupNotifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                val msg = GroupChallengeAlertCache.buildDailyPendingDaysMessage(context)
                if (msg != null) {
                    val sent = ReminderScheduler.showGroupActivityNotification(context, msg.first, msg.second, notificationId = 1004)
                    if (sent) {
                        shellScope.launch {
                            snackbarHostState.showSnackbar("Daily reminder alert sent! Check your notifications.")
                        }
                    }
                }
            }
        },
        mealScanState = mealScanState,
        activeWorkout = activeWorkout,
        onQuickWater = { vm.addWaterQuick(it) },
        onSaveHealth = { w, s, wa, hr, sl, burn -> vm.saveTodayHealth(w, s, wa, hr, sl, burn, silent = false) },
        onAutoSyncHealth = { w, s, wa, hr, sl, burn -> vm.saveTodayHealth(w, s, wa, hr, sl, burn, silent = true) },
        onUpdateHeight = { h -> vm.updateProfile(heightCm = h) },
        onLogPr = { exId, exName, a, v, u, r, n -> vm.addPr(exId, exName, a, v, u, r, n) },
        onDeletePr = { vm.deletePr(it) },
        onStartWorkout = { name, area, ids, rest -> vm.startWorkout(name, area, ids, rest) },
        onToggleWorkoutTimer = { vm.toggleWorkoutTimer() },
        onToggleSetDone = { vm.toggleSetDone(it) },
        onUpdateSet = { i, w, r -> vm.updateSetWeightReps(i, w, r) },
        onAdjustRest = { vm.adjustRest(it) },
        onCancelWorkout = { vm.cancelActiveWorkout() },
        onFinishWorkout = { n, post -> vm.finishActiveWorkout(n, post) },
        onCreateRoutine = { n, a, l, ids, r -> vm.addCustomRoutine(n, a, l, ids, r) },
        onDeleteRoutine = { vm.deleteRoutine(it) },
        onScanBitmap = { bmp, hint, autoLog, dateKey -> vm.scanMealBitmap(bmp, hint, autoLog, dateKey) },
        onClearScan = { vm.clearMealScan() },
        onSaveMeal = { n, cal, p, c, f, fib, ai, note, dateKey -> vm.saveMeal(n, cal, p, c, f, fib, ai, note, dateKey) },
        onUpdateMeal = { id, n, cal, p, c, f, fib, note -> vm.updateMeal(id, n, cal, p, c, f, fib, note) },
        onDeleteMeal = { vm.deleteMeal(it) },
        onCreatePost = { r, a, c -> vm.createPost(r, a, c) },
        onToggleLike = { vm.toggleLike(it) },
        onDeletePost = { vm.deleteFeedPost(it) },
        onCreateChallenge = { t, d, g, a, days, exIds -> vm.createChallenge(t, d, g, a, days, exIds) },
        onJoinChallenge = { chId, gName, left ->
            vm.joinChallenge(chId, gName, left)
            val ch = challengesList.firstOrNull { it.id == chId }
            GroupChallengeAlertCache.upsertJoinedChallenge(
                context,
                JoinedChallengeSummary(
                    id = chId,
                    title = gName,
                    startMs = ch?.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                    durationDays = ch?.durationDays ?: 30L,
                    tasksLeft = left.coerceAtLeast(0L)
                )
            )
            ReminderScheduler.scheduleGroupChallengeDailyReminder(context, hour = 9, minute = 0)
            val allIds = GroupChallengeAlertCache.loadJoinedChallenges(context).map { it.id } + chId
            vm.syncWatchedGroupChallenges(allIds.toSet())
        },
        onUpdateChallenge = { id, t, d, g, a, days -> vm.updateChallenge(id, t, d, g, a, days) },
        onDeleteChallenge = { vm.deleteChallenge(it) },
        onAddProgressPhoto = { file, lbl, w, day -> vm.addProgressPhotoMeta(file, lbl, w, day) },
        onUnlockPro = { vm.updateProfile(proUnlocked = true) },
        onToggleReminder = { vm.updateProfile(reminderEnabled = it) },
        onOpenSecretOwnerMenu = onOpenSecretOwnerMenu,
        onOpenGymThemes = onOpenGymThemes,
        onOpenIconPacks = onOpenIconPacks,
        onTriggerMeaningEasterEgg = onTriggerMeaningEasterEgg,
        appUpdateState = appUpdateState,
        onOpenAppUpdates = onOpenAppUpdates,
        onCheckForUpgrade = onCheckForUpgrade,
        onOpenDiagnostics = onOpenDiagnostics,
        onPreviewOpeningVideo = onPreviewOpeningVideo,
        onAccountSwitched = onAccountSwitched,
        onSignedOut = onSignedOut
    )
}

@Composable
private fun IronCoreGuestShell(
    openChallengesSignal: Int = 0,
    openPhoneWidgetsSignal: Int = 0,
    widgetStartWorkoutSignal: Int = 0,
    widgetStartRoutineId: String = "",
    appUpdateState: AppUpdateUiState,
    onOpenAppUpdates: () -> Unit,
    onCheckForUpgrade: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenSecretOwnerMenu: () -> Unit,
    onOpenGymThemes: () -> Unit = {},
    onOpenIconPacks: () -> Unit = {},
    onTriggerMeaningEasterEgg: () -> Unit,
    onPreviewOpeningVideo: () -> Unit = {},
    onAccountSwitched: () -> Unit = {},
    onExitGuest: () -> Unit
) {
    val context = LocalContext.current
    val vm: GuestIronCoreViewModel = viewModel(
        key = "guest_session",
        factory = viewModelFactory {
            initializer { GuestIronCoreViewModel() }
        }
    )

    val profile by vm.profile.collectAsStateWithLifecycle()
    val prs by vm.personalRecords.collectAsStateWithLifecycle()
    val routines by vm.customRoutines.collectAsStateWithLifecycle()
    val workoutLogs by vm.workoutLogs.collectAsStateWithLifecycle()
    val healthLogs by vm.healthLogs.collectAsStateWithLifecycle()
    val meals by vm.meals.collectAsStateWithLifecycle()
    val photos by vm.progressPhotos.collectAsStateWithLifecycle()
    val feed by vm.feedPosts.collectAsStateWithLifecycle()
    val challenges by vm.challenges.collectAsStateWithLifecycle()
    val selectedChallengeId by vm.selectedChallengeId.collectAsStateWithLifecycle()
    val challengeParticipants by vm.challengeParticipants.collectAsStateWithLifecycle()
    val challengeTasks by vm.challengeTasks.collectAsStateWithLifecycle()
    val challengeCompletions by vm.challengeCompletions.collectAsStateWithLifecycle()
    val challengeEvents by vm.challengeEvents.collectAsStateWithLifecycle()
    val mealScanState by vm.mealScanState.collectAsStateWithLifecycle()
    val activeWorkout by vm.activeWorkout.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    IronCoreDashboardScaffold(
        snackbarHostState = snackbarHostState,
        openChallengesSignal = openChallengesSignal,
        openPhoneWidgetsSignal = openPhoneWidgetsSignal,
        widgetStartWorkoutSignal = widgetStartWorkoutSignal,
        widgetStartRoutineId = widgetStartRoutineId,
        currentUserId = "",
        profile = profile,
        prs = prs,
        routines = routines,
        workoutLogs = workoutLogs,
        healthLogs = healthLogs,
        meals = meals,
        photos = photos,
        feed = feed,
        challenges = challenges,
        selectedChallengeId = selectedChallengeId,
        challengeParticipants = challengeParticipants,
        challengeTasks = challengeTasks.filter { it.challengeId == selectedChallengeId },
        challengeCompletions = challengeCompletions.filter { it.challengeId == selectedChallengeId },
        challengeEvents = challengeEvents.filter { it.challengeId == selectedChallengeId },
        onSelectChallenge = { vm.selectedChallengeId.value = it },
        onSyncTrainExercise = { exId, exName -> vm.syncCompletedExerciseToGroups(exId, exName) },
        onToggleChallengeTask = { chId, gName, task, markDone ->
            vm.toggleChallengeTask(chId, gName, task, markDone)
        },
        onSendTestGroupReminder = { ch ->
            val msg = "${ch.title}: ${(ch.durationDays).coerceAtLeast(0L)} days left to finish your group goals."
            ReminderScheduler.showGroupActivityNotification(context, "Daily Challenge Reminder", msg, notificationId = 1004)
        },
        mealScanState = mealScanState,
        activeWorkout = activeWorkout,
        onQuickWater = { vm.addWaterQuick(it) },
        onSaveHealth = { w, s, wa, hr, sl, burn -> vm.saveTodayHealth(w, s, wa, hr, sl, burn, silent = false) },
        onAutoSyncHealth = { w, s, wa, hr, sl, burn -> vm.saveTodayHealth(w, s, wa, hr, sl, burn, silent = true) },
        onUpdateHeight = { h -> vm.updateHeightCm(h) },
        onLogPr = { exId, exName, a, v, u, r, n -> vm.addPr(exId, exName, a, v, u, r, n) },
        onDeletePr = { vm.deletePr(it) },
        onStartWorkout = { name, area, ids, rest -> vm.startWorkout(name, area, ids, rest) },
        onToggleWorkoutTimer = { vm.toggleWorkoutTimer() },
        onToggleSetDone = { vm.toggleSetDone(it) },
        onUpdateSet = { i, w, r -> vm.updateSetWeightReps(i, w, r) },
        onAdjustRest = { vm.adjustRest(it) },
        onCancelWorkout = { vm.cancelActiveWorkout() },
        onFinishWorkout = { n, post -> vm.finishActiveWorkout(n, post) },
        onCreateRoutine = { n, a, l, ids, r -> vm.addCustomRoutine(n, a, l, ids, r) },
        onDeleteRoutine = { vm.deleteRoutine(it) },
        onScanBitmap = { bmp, hint, autoLog, dateKey -> vm.scanMealBitmap(bmp, hint, autoLog, dateKey) },
        onClearScan = { vm.clearMealScan() },
        onSaveMeal = { n, cal, p, c, f, fib, ai, note, dateKey -> vm.saveMeal(n, cal, p, c, f, fib, ai, note, dateKey) },
        onUpdateMeal = { id, n, cal, p, c, f, fib, note -> vm.updateMeal(id, n, cal, p, c, f, fib, note) },
        onDeleteMeal = { vm.deleteMeal(it) },
        onCreatePost = { r, a, c -> vm.createPost(r, a, c) },
        onToggleLike = { vm.toggleLike(it) },
        onDeletePost = { vm.deletePost(it) },
        onCreateChallenge = { t, d, g, a, days, exIds -> vm.createChallenge(t, d, g, a, days, exIds) },
        onJoinChallenge = { chId, gName, _ -> vm.joinChallenge(chId, gName) },
        onUpdateChallenge = { id, t, d, g, a, days -> vm.updateChallenge(id, t, d, g, a, days) },
        onDeleteChallenge = { vm.deleteChallenge(it) },
        onAddProgressPhoto = { file, lbl, w, day -> vm.addProgressPhoto(file, lbl, w, day) },
        onUnlockPro = { vm.unlockPro() },
        onToggleReminder = { vm.toggleReminder(it) },
        onOpenSecretOwnerMenu = onOpenSecretOwnerMenu,
        onOpenGymThemes = onOpenGymThemes,
        onOpenIconPacks = onOpenIconPacks,
        onTriggerMeaningEasterEgg = onTriggerMeaningEasterEgg,
        appUpdateState = appUpdateState,
        onOpenAppUpdates = onOpenAppUpdates,
        onCheckForUpgrade = onCheckForUpgrade,
        onOpenDiagnostics = onOpenDiagnostics,
        onPreviewOpeningVideo = onPreviewOpeningVideo,
        onAccountSwitched = onAccountSwitched,
        onSignedOut = onExitGuest
    )
}

@Composable
private fun IronCoreDashboardScaffold(
    appUpdateState: AppUpdateUiState,
    onOpenAppUpdates: () -> Unit,
    onCheckForUpgrade: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onTriggerMeaningEasterEgg: () -> Unit,
    onPreviewOpeningVideo: () -> Unit = {},
    openChallengesSignal: Int = 0,
    openPhoneWidgetsSignal: Int = 0,
    widgetStartWorkoutSignal: Int = 0,
    widgetStartRoutineId: String = "",
    currentUserId: String = "",
    snackbarHostState: SnackbarHostState,
    profile: UserProfile?,
    prs: List<PersonalRecord>,
    routines: List<WorkoutRoutine>,
    workoutLogs: List<WorkoutLog>,
    healthLogs: List<HealthDailyLog>,
    meals: List<MealLog>,
    photos: List<ProgressPhotoMeta>,
    feed: List<FeedPost>,
    challenges: List<Challenge>,
    selectedChallengeId: String? = null,
    challengeParticipants: List<ChallengeParticipant> = emptyList(),
    challengeTasks: List<ChallengeTask> = emptyList(),
    challengeCompletions: List<ChallengeCompletion> = emptyList(),
    challengeEvents: List<ChallengeActivityEvent> = emptyList(),
    onSelectChallenge: (String?) -> Unit = {},
    onSyncTrainExercise: (String, String) -> Unit = { _, _ -> },
    onToggleChallengeTask: (String, String, ChallengeTask, Boolean) -> Unit = { _, _, _, _ -> },
    onSendTestGroupReminder: (Challenge) -> Unit = {},
    mealScanState: MealScanUiState,
    activeWorkout: ActiveWorkoutState?,
    onQuickWater: (Long) -> Unit,
    onSaveHealth: (Double, Long, Long, Long, Double, Long) -> Unit,
    onAutoSyncHealth: (Double, Long, Long, Long, Double, Long) -> Unit = onSaveHealth,
    onUpdateHeight: (Double) -> Unit = {},
    onLogPr: (String, String, FocusArea, Double, String, Int, String) -> Unit,
    onDeletePr: (String) -> Unit,
    onStartWorkout: (String, FocusArea, List<String>, Int) -> Unit,
    onToggleWorkoutTimer: () -> Unit,
    onToggleSetDone: (Int) -> Unit,
    onUpdateSet: (Int, Double, Int) -> Unit,
    onAdjustRest: (Int) -> Unit,
    onCancelWorkout: () -> Unit,
    onFinishWorkout: (String, Boolean) -> Unit,
    onCreateRoutine: (String, FocusArea, DifficultyLevel, List<String>, Int) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onScanBitmap: (android.graphics.Bitmap, String, Boolean, String) -> Unit,
    onClearScan: () -> Unit,
    onSaveMeal: (String, Int, Double, Double, Double, Double, Boolean, String, String) -> Unit,
    onUpdateMeal: (String, String, Int, Double, Double, Double, Double, String) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onCreatePost: (String, FocusArea, String) -> Unit,
    onToggleLike: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onCreateChallenge: (String, String, String, FocusArea, Int, List<String>) -> Unit,
    onJoinChallenge: (String, String, Long) -> Unit,
    onUpdateChallenge: (String, String, String, String, FocusArea, Int) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteChallenge: (String) -> Unit = {},
    onAddProgressPhoto: (String, String, Double, Int) -> Unit,
    onUnlockPro: () -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onOpenSecretOwnerMenu: () -> Unit,
    onOpenGymThemes: () -> Unit = {},
    onOpenIconPacks: () -> Unit = {},
    onAccountSwitched: () -> Unit = {},
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val gymTheme = LocalGymTheme.current
    val usageSnapshot by AppUsageTracker.snapshot.collectAsStateWithLifecycle()
    val telemetryRepo = remember(context) { OwnerTelemetryRepository(context.applicationContext) }

    // Sync minimal non-clinical usage telemetry to Firestore for verified owner analytics
    LaunchedEffect(
        profile?.userId,
        profile?.displayName,
        usageSnapshot.daysUsed,
        usageSnapshot.totalOpens,
        usageSnapshot.recentActivities.size
    ) {
        if (safeFirebaseAuth(context)?.currentUser != null) {
            telemetryRepo.syncMyUsageToCloud(
                displayName = profile?.displayName ?: "Athlete",
                watchBrand = "Phone",
                snapshot = usageSnapshot
            )
        }
    }

    val coroutineScope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var socialInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var showAppMenu by rememberSaveable { mutableStateOf(false) }
    var showNothingWidgetSheet by rememberSaveable { mutableStateOf(false) }
    var showNfcShareSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(openChallengesSignal) {
        if (openChallengesSignal > 0) {
            socialInitialTab = 1
            selectedTab = 4
        }
    }

    LaunchedEffect(openPhoneWidgetsSignal) {
        if (openPhoneWidgetsSignal > 0) {
            showNothingWidgetSheet = true
        }
    }

    val startRoutineById: (String) -> Unit = { routineId ->
        val custom = routines.firstOrNull { it.id == routineId }
        val starter = ExerciseCatalog.starterRoutines.firstOrNull { it.id == routineId }
            ?: ExerciseCatalog.starterRoutines.first()
        if (activeWorkout == null) {
            if (custom != null) {
                AppUsageTracker.logActivity(context, "WORKOUT", "Widget started ${custom.name}")
                onStartWorkout(
                    custom.name,
                    FocusArea.fromWire(custom.focusArea),
                    custom.exerciseIds,
                    custom.restSeconds.toInt()
                )
            } else {
                AppUsageTracker.logActivity(context, "WORKOUT", "Widget started ${starter.name}")
                onStartWorkout(starter.name, starter.focusArea, starter.exerciseIds, starter.restSeconds)
            }
        }
        selectedTab = 2
    }

    LaunchedEffect(widgetStartWorkoutSignal) {
        if (widgetStartWorkoutSignal > 0) {
            val targetId = widgetStartRoutineId.ifBlank {
                NothingWidgetBridge.loadSnapshot(context).quickRoutineId
            }
            startRoutineById(targetId)
        }
    }

    LaunchedEffect(
        workoutLogs,
        activeWorkout,
        healthLogs,
        challenges,
        selectedChallengeId,
        challengeTasks,
        challengeCompletions,
        routines,
        currentUserId
    ) {
        NothingWidgetBridge.saveSnapshotFromState(
            context = context,
            workoutLogs = workoutLogs,
            activeWorkout = activeWorkout,
            healthLogs = healthLogs,
            challenges = challenges,
            selectedChallengeId = selectedChallengeId,
            selectedTasks = challengeTasks,
            selectedCompletions = challengeCompletions,
            routines = routines,
            currentUserId = currentUserId
        )
    }

    // Pressing Back never exits the app: close Settings if open, otherwise navigate to Home
    BackHandler(enabled = true) {
        when {
            showAppMenu -> showAppMenu = false
            selectedTab != 0 -> selectedTab = 0
            else -> {
                // Stay on Home page instead of exiting the app
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(36.dp))
                                .background(com.example.ui.theme.PineTealDeep.copy(alpha = 0.96f))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(36.dp))
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ironCoreTabs.forEachIndexed { idx, tab ->
                                val selected = selectedTab == idx
                                if (selected) {
                                    Row(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(Color.White)
                                            .clickable { selectedTab = idx }
                                            .padding(horizontal = 16.dp)
                                            .testTag("nav_tab_${tab.label.lowercase()}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = tab.selectedIcon,
                                            contentDescription = tab.label,
                                            tint = com.example.ui.theme.PineTealDeep,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = com.example.ui.theme.PineTealDeep,
                                            maxLines = 1
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.94f))
                                            .clickable { selectedTab = idx }
                                            .testTag("nav_tab_${tab.label.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = tab.unselectedIcon,
                                            contentDescription = tab.label,
                                            tint = com.example.ui.theme.PineTealDeep,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = gymTheme.surface.copy(alpha = 0.86f)) {
                        ironCoreTabs.forEachIndexed { idx, tab ->
                            val selected = selectedTab == idx
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = gymTheme.onPrimary,
                                    selectedTextColor = Color.White,
                                    indicatorColor = gymTheme.primary
                                )
                            )
                        }
                    }
                }

                val topBarTitle = when (selectedTab) {
                    0 -> "Jimku Polam"
                    1 -> "Exercise Atlas"
                    2 -> "Training & Records"
                    3 -> "Nutrition & Macros"
                    else -> "Community & Vault"
                }
                val topBarTitleTripleTap = remember { TripleTapDetector() }
                val topBarLogoTripleTap = remember { TripleTapDetector() }
                val hasUpdateReady = appUpdateState is AppUpdateUiState.UpdateAvailable ||
                    appUpdateState is AppUpdateUiState.GitHubUpdateAvailable ||
                    appUpdateState is AppUpdateUiState.CachedApkReady ||
                    (appUpdateState is AppUpdateUiState.ReadyToInstall && !appUpdateState.isPreviewAnimation)

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(androidx.compose.ui.graphics.Color(0x36203A3B))
                            .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            com.example.ui.components.ThorThunderAppSymbol(
                                iconSize = 40.dp,
                                auraSize = 54.dp,
                                compactMode = true,
                                onClick = {
                                    if (topBarLogoTripleTap.onTap()) {
                                        onOpenSecretOwnerMenu()
                                    }
                                },
                                modifier = Modifier.testTag("topbar_glowing_logo_trigger")
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = topBarTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = androidx.compose.ui.graphics.Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                modifier = Modifier
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                                    ) {
                                        if (selectedTab == 0 && topBarTitleTripleTap.onTap()) {
                                            onTriggerMeaningEasterEgg()
                                        }
                                    }
                                    .testTag("topbar_app_name_easter_egg_trigger")
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showNfcShareSheet = true },
                                modifier = Modifier.testTag("topbar_nfc_share_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Nfc,
                                    contentDescription = "ColorOS Touch to Share (NFC)",
                                    tint = androidx.compose.ui.graphics.Color(0xFFAAD0C9)
                                )
                            }
                            IconButton(
                                onClick = { showAppMenu = true },
                                modifier = Modifier.testTag("topbar_settings_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = if (hasUpdateReady) "Open Settings — update available" else "Open Settings",
                                        tint = androidx.compose.ui.graphics.Color.White
                                    )
                                    if (hasUpdateReady) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(gymTheme.primary)
                                                .border(1.dp, IronObsidian, CircleShape)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (selectedTab) {
                    0 -> HomeDashboardScreen(
                        profile = profile,
                        healthLogs = healthLogs,
                        meals = meals,
                        workoutLogs = workoutLogs,
                        prs = prs,
                        onQuickWater = onQuickWater,
                        onSaveHealth = onSaveHealth,
                        onAutoSyncHealth = onAutoSyncHealth,
                        onUpdateHeight = onUpdateHeight,
                        watchMetricsSynced = false,
                        onOpenScanner = { selectedTab = 3 },
                        onStartQuickRoutine = { area ->
                            val starter = ExerciseCatalog.starterRoutines.firstOrNull { it.focusArea == area }
                                ?: ExerciseCatalog.starterRoutines.first()
                            onStartWorkout(starter.name, starter.focusArea, starter.exerciseIds, starter.restSeconds)
                            selectedTab = 2
                        },
                        onOpenWearPreview = {},
                        onOpenSecretOwnerMenu = onOpenSecretOwnerMenu,
                        onTriggerMeaningEasterEgg = onTriggerMeaningEasterEgg,
                        onOpenPhoneWidgets = { showNothingWidgetSheet = true },
                        onOpenNfcShare = { showNfcShareSheet = true },
                        appUpdateState = appUpdateState,
                        onOpenAppUpdates = onOpenAppUpdates
                    )

                    1 -> ExercisesScreen(
                        onLogPr = { ex, value, unit, reps, note ->
                            AppUsageTracker.logActivity(context, "PR", "${ex.name} • $value $unit x $reps")
                            onLogPr(ex.id, ex.name, ex.focusArea, value, unit, reps, note)
                        },
                        onExerciseCompleted = { ex ->
                            AppUsageTracker.logActivity(context, "EXERCISE", "Completed ${ex.name}")
                            onSyncTrainExercise(ex.id, ex.name)
                        }
                    )

                    2 -> RoutinesWorkoutScreen(
                        customRoutines = routines,
                        workoutLogs = workoutLogs,
                        prs = prs,
                        activeWorkout = activeWorkout,
                        onStartWorkout = { name, area, ids, rest ->
                            AppUsageTracker.logActivity(context, "WORKOUT", "Started $name")
                            onStartWorkout(name, area, ids, rest)
                        },
                        onToggleWorkoutTimer = onToggleWorkoutTimer,
                        onToggleSetDone = onToggleSetDone,
                        onUpdateSet = onUpdateSet,
                        onAdjustRest = onAdjustRest,
                        onCancelWorkout = onCancelWorkout,
                        onFinishWorkout = { n, post ->
                            val completedExercises = activeWorkout?.sets
                                ?.groupBy { it.exerciseId }
                                ?.filterValues { list -> list.isNotEmpty() && list.all { it.done } }
                                ?.mapValues { (_, list) -> list.first().exerciseName }
                                .orEmpty()
                            AppUsageTracker.logActivity(context, "WORKOUT", "Finished ${activeWorkout?.routineName ?: "session"}")
                            onFinishWorkout(n, post)
                            completedExercises.forEach { (exId, exName) ->
                                onSyncTrainExercise(exId, exName)
                            }
                        },
                        onCreateRoutine = onCreateRoutine,
                        onDeleteRoutine = onDeleteRoutine,
                        onAddPr = { exId, exName, a, v, u, r, n ->
                            AppUsageTracker.logActivity(context, "PR", "$exName • $v $u x $r")
                            onLogPr(exId, exName, a, v, u, r, n)
                        },
                        onDeletePr = onDeletePr,
                        onExerciseCompleted = { exId, exName, _, _, _ ->
                            AppUsageTracker.logActivity(context, "EXERCISE", "Completed $exName")
                            onSyncTrainExercise(exId, exName)
                        }
                    )

                    3 -> MealsScannerScreen(
                        meals = meals,
                        scanState = mealScanState,
                        onScanBitmap = onScanBitmap,
                        onClearScan = onClearScan,
                        onSaveMeal = { n, cal, p, c, f, fib, ai, note, dateKey ->
                            AppUsageTracker.logActivity(context, "MEAL", "$n • $cal kcal")
                            onSaveMeal(n, cal, p, c, f, fib, ai, note, dateKey)
                        },
                        onUpdateMeal = onUpdateMeal,
                        onDeleteMeal = onDeleteMeal
                    )

                    4 -> CommunityVaultScreen(
                        initialTab = socialInitialTab,
                        profile = profile,
                        feedPosts = feed,
                        challenges = challenges,
                        photos = photos,
                        workouts = workoutLogs,
                        routines = routines,
                        prs = prs,
                        healthLogs = healthLogs,
                        meals = meals,
                        onCreatePost = onCreatePost,
                        onToggleLike = onToggleLike,
                        onDeletePost = onDeletePost,
                        onCreateChallenge = onCreateChallenge,
                        onJoinChallenge = onJoinChallenge,
                        onUpdateChallenge = onUpdateChallenge,
                        onDeleteChallenge = onDeleteChallenge,
                        selectedChallengeId = selectedChallengeId,
                        challengeParticipants = challengeParticipants,
                        challengeTasks = challengeTasks,
                        challengeCompletions = challengeCompletions,
                        challengeEvents = challengeEvents,
                        onSelectChallenge = onSelectChallenge,
                        onStartGroupTrain = { ch, tasks ->
                            val area = FocusArea.fromWire(ch.focusArea)
                            val taskExIds = tasks.mapNotNull { t ->
                                val cleanTitle = t.title.trim()
                                ExerciseCatalog.exercises.firstOrNull {
                                    it.name.equals(cleanTitle, ignoreCase = true) ||
                                        cleanTitle.contains(it.name, ignoreCase = true)
                                }?.id
                            }.distinct()
                            val resolvedIds = taskExIds.ifEmpty {
                                routines.firstOrNull { FocusArea.fromWire(it.focusArea) == area }?.exerciseIds
                                    ?: ExerciseCatalog.starterRoutines.firstOrNull { it.focusArea == area }?.exerciseIds
                                    ?: ExerciseCatalog.starterRoutines.first().exerciseIds
                            }
                            AppUsageTracker.logActivity(context, "WORKOUT", "Started ${ch.title} in Train")
                            onStartWorkout("${ch.title} • Group Train", area, resolvedIds, 60)
                            onSelectChallenge(null)
                            selectedTab = 2
                        },
                        onToggleChallengeTask = onToggleChallengeTask,
                        onSendTestGroupReminder = onSendTestGroupReminder,
                        onAddProgressPhoto = onAddProgressPhoto,
                        onUnlockProCoffee = onUnlockPro,
                        onToggleReminder = onToggleReminder,
                        appUpdateState = appUpdateState,
                        onOpenAppUpdates = onOpenAppUpdates,
                        onOpenDiagnostics = onOpenDiagnostics,
                        onAccountSwitched = onAccountSwitched,
                        onSignedOut = onSignedOut
                    )
                        }
                    }
                }
            }
        }

        if (showAppMenu) {
            AppMenuSheet(
                appUpdateState = appUpdateState,
                profile = profile,
                onCheckForUpgrade = onCheckForUpgrade,
                onOpenUpgradePage = onOpenAppUpdates,
                onOpenDiagnostics = onOpenDiagnostics,
                onOpenWatchHub = {},
                onExportCsv = {
                    ReportExporter.shareCsvAndReport(
                        context = context,
                        displayName = profile?.displayName ?: "Athlete",
                        workouts = workoutLogs,
                        prs = prs,
                        healthLogs = healthLogs,
                        meals = meals,
                        asTrainerSummary = false
                    )
                },
                onCacheCleared = { msg ->
                    coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                },
                onGoHome = {
                    selectedTab = 0
                    showAppMenu = false
                },
                onPreviewOpeningVideo = onPreviewOpeningVideo,
                onOpenGymThemes = onOpenGymThemes,
                onOpenIconPacks = onOpenIconPacks,
                onOpenPhoneWidgets = { showNothingWidgetSheet = true },
                onOpenSecretOwnerMenu = onOpenSecretOwnerMenu,
                onAccountSwitched = onAccountSwitched,
                onSignedOut = onSignedOut,
                onDismiss = { showAppMenu = false }
            )
        }

        if (showNothingWidgetSheet) {
            NothingWidgetSheet(
                customRoutines = routines,
                onStartRoutineFromPreview = { routineId -> startRoutineById(routineId) },
                onOpenChallengesFromPreview = {
                    socialInitialTab = 1
                    selectedTab = 4
                },
                onDismiss = { showNothingWidgetSheet = false }
            )
        }

        if (showNfcShareSheet) {
            ColorOsNfcTouchToShareSheet(
                currentUserProfile = profile,
                onDismiss = { showNfcShareSheet = false }
            )
        }
    }
}
