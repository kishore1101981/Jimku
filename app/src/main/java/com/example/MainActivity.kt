package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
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
import com.example.data.DifficultyLevel
import com.example.data.ExerciseCatalog
import com.example.data.FeedPost
import com.example.data.FocusArea
import com.example.data.HealthDailyLog
import com.example.data.IronCoreRepository
import com.example.data.JimkuAppUpdateController
import com.example.data.MealLog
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE Compose UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        if (intent?.getBooleanExtra("open_app_update_sheet", false) == true) {
            openUpdatesSignal++
        }
        if (intent?.getBooleanExtra(ReminderScheduler.EXTRA_AUTO_START_UPDATE, false) == true) {
            autoStartUpdateSignal++
        }
        enableEdgeToEdge()
        setContent {
            IronCoreTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = IronObsidian
                ) {
                    IronCoreAppContent(
                        openUpdatesSignal = openUpdatesSignal,
                        autoStartUpdateSignal = autoStartUpdateSignal
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra("open_app_update_sheet", false)) {
            openUpdatesSignal++
        }
        if (intent.getBooleanExtra(ReminderScheduler.EXTRA_AUTO_START_UPDATE, false)) {
            autoStartUpdateSignal++
        }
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
    autoStartUpdateSignal: Int = 0
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val firebaseAuth = remember(context) { safeFirebaseAuth(context) }
    var showSplash by rememberSaveable { mutableStateOf(true) }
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

    var showAppUpdateSheet by rememberSaveable { mutableStateOf(false) }
    var showDiagnosticsSheet by rememberSaveable { mutableStateOf(false) }
    var showMeaningEasterEgg by rememberSaveable { mutableStateOf(false) }
    var easterEggGreeting by remember { mutableStateOf(JimkuMeaningCatalog.randomGreeting()) }
    val openMeaningEasterEgg: () -> Unit = {
        easterEggGreeting = JimkuMeaningCatalog.randomGreeting(excludeLanguage = easterEggGreeting.language)
        showMeaningEasterEgg = true
    }
    var openNotificationPending by rememberSaveable { mutableStateOf(true) }
    var openBannerTitle by remember { mutableStateOf<String?>(null) }
    var openBannerBody by remember { mutableStateOf<String?>(null) }
    var installStatusNotice by remember { mutableStateOf<String?>(null) }
    var lastNotifiedReleaseTag by rememberSaveable { mutableStateOf<String?>(null) }
    var lastNotifiedPlayBuildCode by rememberSaveable { mutableStateOf<Int?>(null) }
    var requestedNotifPermissionThisSession by rememberSaveable { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && openNotificationPending && notifyOnOpenEnabled) {
            when (val s = appUpdateState) {
                is AppUpdateUiState.UpdateAvailable -> ReminderScheduler.showAppUpdateNotification(
                    context,
                    "New Version Update Available",
                    "Build ${s.availableVersionCode} is available (current: Build ${BuildConfig.VERSION_CODE}). Tap to update."
                )
                is AppUpdateUiState.ReadyToInstall -> if (!s.isPreviewAnimation) {
                    ReminderScheduler.showAppUpdateNotification(
                        context,
                        "New Version Update Ready to Install",
                        "Tap to restart Jimku Polam and apply your new update."
                    )
                }
                is AppUpdateUiState.GitHubUpdateAvailable -> ReminderScheduler.showAppUpdateNotification(
                    context,
                    "New Version Update Available: ${s.tagName}",
                    "Jimku Polam ${s.latestVersionName?.let { "v$it" } ?: s.tagName} is available (you have v${BuildConfig.VERSION_NAME}). Tap to update now."
                )
                else -> Unit
            }
        }
    }

    val updateFlowLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { _ ->
        // Play InstallStateUpdatedListener receives progress & completion updates automatically.
    }

    val triggerDirectUpdateDownload: () -> Unit = {
        showAppUpdateSheet = true
        when (val s = appUpdateState) {
            is AppUpdateUiState.ReadyToInstall -> {
                if (!s.isPreviewAnimation) updateController.completeOneTapInstall()
            }
            is AppUpdateUiState.GitHubUpdateAvailable -> {
                val opened = JimkuAppUpdateController.openDirectApkDownload(
                    context = context,
                    apkDownloadUrl = s.apkDownloadUrl,
                    fallbackReleaseUrl = s.releaseUrl
                )
                installStatusNotice = if (opened) {
                    "Download opened for ${s.tagName} in your browser. Once finished, tap the downloaded file to install it over your current app."
                } else {
                    "Could not open your browser to download ${s.tagName}. Please check that a web browser is enabled on this device."
                }
            }
            else -> {
                installStatusNotice = null
                coroutineScope.launch {
                    updatePrefs.recordCheckTimestamp()
                    val repo = effectiveGithubRepo
                    val release = if (repo.isNotEmpty()) {
                        com.example.data.GitHubReleaseChecker.fetchLatestRelease(repo)
                    } else null
                    if (release != null && release.isNewer) {
                        val opened = JimkuAppUpdateController.openDirectApkDownload(
                            context = context,
                            apkDownloadUrl = release.apkDownloadUrl,
                            fallbackReleaseUrl = release.releaseUrl
                        )
                        updateController.checkForUpdate(
                            autoStartFlexible = false,
                            launcher = updateFlowLauncher,
                            githubRepoOverride = repo,
                            usePlayStore = false
                        )
                        installStatusNotice = if (opened) {
                            "Download opened for ${release.tagName} in your browser. Once finished, tap the downloaded file to install it over your current app."
                        } else {
                            "Could not open your browser to download ${release.tagName}. Please check that a web browser is enabled on this device."
                        }
                    } else {
                        updateController.checkForUpdate(
                            autoStartFlexible = false,
                            launcher = updateFlowLauncher,
                            githubRepoOverride = repo,
                            usePlayStore = false
                        )
                    }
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

    // Schedule/cancel periodic background update check alarm
    LaunchedEffect(backgroundAlertsEnabled) {
        if (backgroundAlertsEnabled) {
            ReminderScheduler.scheduleAutoUpdateCheck(context.applicationContext, intervalHours = 6L)
        } else {
            ReminderScheduler.cancelAutoUpdateCheck(context.applicationContext)
        }
    }

    // Record daily app open & schedule daily inactivity motivational check
    LaunchedEffect(Unit) {
        val snap = AppUsageTracker.recordAppOpen(context)
        if (snap.inactivityAlertsEnabled) {
            ReminderScheduler.scheduleInactivityCheck(
                context = context.applicationContext,
                hour = snap.inactivityCheckHour,
                minute = snap.inactivityCheckMinute
            )
        }
    }

    DisposableEffect(updateController) {
        updateController.startListening()
        onDispose { updateController.stopListening() }
    }

    // Re-check for updates automatically on EVERY app open & foreground resume (direct release channel)
    val latestAutoCheck by rememberUpdatedState(autoCheckEnabled)
    val latestNotifyOnOpen by rememberUpdatedState(notifyOnOpenEnabled)
    val latestGithubRepo by rememberUpdatedState(effectiveGithubRepo)
    DisposableEffect(lifecycleOwner, updateController) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && latestAutoCheck) {
                openNotificationPending = latestNotifyOnOpen
                coroutineScope.launch { updatePrefs.recordCheckTimestamp() }
                updateController.checkForUpdate(
                    autoStartFlexible = false,
                    launcher = updateFlowLauncher,
                    githubRepoOverride = latestGithubRepo,
                    usePlayStore = false
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Post real Android system notification + in-app alert banner whenever an update check finishes on app open
    LaunchedEffect(appUpdateState, notifyOnOpenEnabled) {
        when (val s = appUpdateState) {
            is AppUpdateUiState.UpdateAvailable -> {
                openNotificationPending = false
                openBannerTitle = null
                openBannerBody = null
                if (lastNotifiedPlayBuildCode != s.availableVersionCode) {
                    lastNotifiedPlayBuildCode = s.availableVersionCode
                    ReminderScheduler.showAppUpdateNotification(
                        context = context,
                        title = "New Version Update Available",
                        body = "Build ${s.availableVersionCode} is available (current: Build ${BuildConfig.VERSION_CODE}). Tap to download and install."
                    )
                }
            }
            is AppUpdateUiState.GitHubUpdateAvailable -> {
                openNotificationPending = false
                openBannerTitle = null
                openBannerBody = null
                if (lastNotifiedReleaseTag != s.tagName) {
                    lastNotifiedReleaseTag = s.tagName
                    ReminderScheduler.showAppUpdateNotification(
                        context = context,
                        title = "New Version Update Available: ${s.tagName}",
                        body = "Jimku Polam ${s.latestVersionName?.let { "v$it" } ?: s.tagName} is available (you have v${BuildConfig.VERSION_NAME}). Tap Download Update to install."
                    )
                }
            }
            is AppUpdateUiState.ReadyToInstall -> {
                if (!s.isPreviewAnimation) {
                    openNotificationPending = false
                    openBannerTitle = null
                    openBannerBody = null
                    ReminderScheduler.showAppUpdateNotification(
                        context = context,
                        title = "New Version Update Ready to Install",
                        body = "Tap to restart Jimku Polam and apply your new update."
                    )
                }
            }
            is AppUpdateUiState.UpToDate -> {
                // Only send a system notification when a newer version is actually available;
                // keep the up-to-date confirmation as a brief in-app banner only.
                if (openNotificationPending && notifyOnOpenEnabled) {
                    openNotificationPending = false
                    openBannerTitle = "Jimku Polam v${s.versionName} • Up to Date"
                    openBannerBody = when {
                        s.githubChecked -> "Checked automatically: latest build (${s.versionCode}) installed."
                        s.playConnected -> "Checked on open: latest build (${s.versionCode}) installed."
                        else -> "Build ${s.versionCode} active. Tap to open Update Hub."
                    }
                }
            }
            is AppUpdateUiState.Error -> {
                if (openNotificationPending && notifyOnOpenEnabled) {
                    openNotificationPending = false
                    openBannerTitle = "Update Check Paused"
                    openBannerBody = "Tap to check for automatic updates again."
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
            overlayStrength = 0.68f,
            playing = !showSplash
        )

        val triggerCheckForUpgrade: () -> Unit = {
            openNotificationPending = notifyOnOpenEnabled
            coroutineScope.launch { updatePrefs.recordCheckTimestamp() }
            updateController.checkForUpdate(
                autoStartFlexible = false,
                launcher = updateFlowLauncher,
                githubRepoOverride = effectiveGithubRepo,
                usePlayStore = false
            )
        }

        when {
            currentUser != null -> {
                val uid = currentUser!!.uid
                key(uid) {
                    IronCoreAuthenticatedShell(
                        uid = uid,
                        appUpdateState = appUpdateState,
                        onOpenAppUpdates = { showAppUpdateSheet = true },
                        onCheckForUpgrade = triggerCheckForUpgrade,
                        onOpenDiagnostics = { showDiagnosticsSheet = true },
                        onOpenSecretOwnerMenu = { showSecretOwnerMenu = true },
                        onTriggerMeaningEasterEgg = openMeaningEasterEgg,
                        onPreviewOpeningVideo = { showSplash = true },
                        onSignedOut = {
                            currentUser = firebaseAuth?.currentUser
                            guestMode = false
                        }
                    )
                }
            }
            guestMode -> {
                IronCoreGuestShell(
                    appUpdateState = appUpdateState,
                    onOpenAppUpdates = { showAppUpdateSheet = true },
                    onCheckForUpgrade = triggerCheckForUpgrade,
                    onOpenDiagnostics = { showDiagnosticsSheet = true },
                    onOpenSecretOwnerMenu = { showSecretOwnerMenu = true },
                    onTriggerMeaningEasterEgg = openMeaningEasterEgg,
                    onPreviewOpeningVideo = { showSplash = true },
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
                    onOpenSecretOwnerMenu = { showSecretOwnerMenu = true },
                    onOpenAppUpdates = { showAppUpdateSheet = true },
                    onOpenDiagnostics = { showDiagnosticsSheet = true },
                    onTriggerMeaningEasterEgg = openMeaningEasterEgg
                )
            }
        }

        // Persistent banner when a real update is available or ready, OR auto-hiding banner on app open check
        val isRealUpdateReady = appUpdateState is AppUpdateUiState.ReadyToInstall &&
            !(appUpdateState as AppUpdateUiState.ReadyToInstall).isPreviewAnimation
        val isRealUpdateAvailable = appUpdateState is AppUpdateUiState.UpdateAvailable
        val gitHubUpdate = appUpdateState as? AppUpdateUiState.GitHubUpdateAvailable
        val showBanner = !showSplash && !showAppUpdateSheet &&
            (isRealUpdateAvailable || isRealUpdateReady || gitHubUpdate != null || openBannerTitle != null)

        AnimatedVisibility(
            visible = showBanner,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(250)),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            val bannerTitle = when {
                isRealUpdateReady -> "New Version Update Ready • Tap to Install"
                gitHubUpdate != null -> "New Version Update Available: ${gitHubUpdate.tagName}"
                isRealUpdateAvailable -> "New Version Update Available"
                else -> openBannerTitle.orEmpty()
            }
            val bannerBody = when {
                isRealUpdateReady -> "Restart & install your new version in one tap."
                gitHubUpdate != null -> "You have v${BuildConfig.VERSION_NAME} → Tap to update to ${gitHubUpdate.releaseName}."
                isRealUpdateAvailable -> "Tap to download and install the latest build."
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
                        if (isRealUpdateReady) updateController.completeOneTapInstall()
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
                if (isRealUpdateReady || isRealUpdateAvailable || gitHubUpdate != null) {
                    Button(
                        onClick = {
                            openBannerTitle = null
                            openBannerBody = null
                            triggerDirectUpdateDownload()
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
                            text = "INSTALL NOW",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                IconButton(onClick = {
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
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(450))
        ) {
            IronCoreGlowSplash(
                onFinished = { showSplash = false },
                onExitToLogin = {
                    showSplash = false
                    if (currentUser == null) {
                        guestMode = false
                    }
                }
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
                    lastNotifiedReleaseTag = null
                    coroutineScope.launch { updatePrefs.recordCheckTimestamp() }
                    updateController.checkForUpdate(
                        autoStartFlexible = false,
                        launcher = updateFlowLauncher,
                        githubRepoOverride = effectiveGithubRepo,
                        usePlayStore = false
                    )
                },
                onStartDownload = {
                    updateController.startFlexibleDownload(updateFlowLauncher)
                },
                onStartAutoInstall = triggerDirectUpdateDownload,
                onOneTapInstall = {
                    updateController.completeOneTapInstall()
                },
                onPreviewProgressChanged = { pct ->
                    updateController.setPreviewProgress(pct)
                },
                installStatusNotice = installStatusNotice,
                onDismiss = {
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
            val watchBrand = WatchCatalog.byId(selectedWatchId).brand
            SecretOwnerSettingsSheet(
                currentUserName = currentUser?.displayName ?: "Athlete",
                currentWatchBrand = watchBrand,
                onDismiss = { showSecretOwnerMenu = false }
            )
        }
    }
}

@Composable
private fun IronCoreAuthenticatedShell(
    uid: String,
    appUpdateState: AppUpdateUiState,
    onOpenAppUpdates: () -> Unit,
    onCheckForUpgrade: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenSecretOwnerMenu: () -> Unit,
    onTriggerMeaningEasterEgg: () -> Unit,
    onPreviewOpeningVideo: () -> Unit = {},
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
    val mealScanState by vm.mealScanState.collectAsStateWithLifecycle()
    val activeWorkout by vm.activeWorkout.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    IronCoreDashboardScaffold(
        snackbarHostState = snackbarHostState,
        profile = (profileState as? DataUiState.Success)?.data,
        prs = (prsState as? DataUiState.Success)?.data.orEmpty(),
        routines = (routinesState as? DataUiState.Success)?.data.orEmpty(),
        workoutLogs = (workoutLogsState as? DataUiState.Success)?.data.orEmpty(),
        healthLogs = (healthLogsState as? DataUiState.Success)?.data.orEmpty(),
        meals = (mealsState as? DataUiState.Success)?.data.orEmpty(),
        photos = (photosState as? DataUiState.Success)?.data.orEmpty(),
        feed = (feedState as? DataUiState.Success)?.data.orEmpty(),
        challenges = (challengesState as? DataUiState.Success)?.data.orEmpty(),
        mealScanState = mealScanState,
        activeWorkout = activeWorkout,
        onQuickWater = { vm.addWaterQuick(it) },
        onSaveHealth = { w, s, wa, hr, sl, burn -> vm.saveTodayHealth(w, s, wa, hr, sl, burn) },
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
        onScanBitmap = { bmp, hint -> vm.scanMealBitmap(bmp, hint) },
        onClearScan = { vm.clearMealScan() },
        onSaveMeal = { n, cal, p, c, f, fib, ai, note -> vm.saveMeal(n, cal, p, c, f, fib, ai, note) },
        onDeleteMeal = { vm.deleteMeal(it) },
        onCreatePost = { r, a, c -> vm.createPost(r, a, c) },
        onToggleLike = { vm.toggleLike(it) },
        onDeletePost = { vm.deleteFeedPost(it) },
        onCreateChallenge = { t, d, g, a, days -> vm.createChallenge(t, d, g, a, days) },
        onJoinChallenge = { vm.joinChallenge(it) },
        onAddProgressPhoto = { file, lbl, w, day -> vm.addProgressPhotoMeta(file, lbl, w, day) },
        onUnlockPro = { vm.updateProfile(proUnlocked = true) },
        onToggleReminder = { vm.updateProfile(reminderEnabled = it) },
        onOpenSecretOwnerMenu = onOpenSecretOwnerMenu,
        onTriggerMeaningEasterEgg = onTriggerMeaningEasterEgg,
        appUpdateState = appUpdateState,
        onOpenAppUpdates = onOpenAppUpdates,
        onCheckForUpgrade = onCheckForUpgrade,
        onOpenDiagnostics = onOpenDiagnostics,
        onPreviewOpeningVideo = onPreviewOpeningVideo,
        onSignedOut = onSignedOut
    )
}

@Composable
private fun IronCoreGuestShell(
    appUpdateState: AppUpdateUiState,
    onOpenAppUpdates: () -> Unit,
    onCheckForUpgrade: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenSecretOwnerMenu: () -> Unit,
    onTriggerMeaningEasterEgg: () -> Unit,
    onPreviewOpeningVideo: () -> Unit = {},
    onExitGuest: () -> Unit
) {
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
    val mealScanState by vm.mealScanState.collectAsStateWithLifecycle()
    val activeWorkout by vm.activeWorkout.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    IronCoreDashboardScaffold(
        snackbarHostState = snackbarHostState,
        profile = profile,
        prs = prs,
        routines = routines,
        workoutLogs = workoutLogs,
        healthLogs = healthLogs,
        meals = meals,
        photos = photos,
        feed = feed,
        challenges = challenges,
        mealScanState = mealScanState,
        activeWorkout = activeWorkout,
        onQuickWater = { vm.addWaterQuick(it) },
        onSaveHealth = { w, s, wa, hr, sl, burn -> vm.saveTodayHealth(w, s, wa, hr, sl, burn) },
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
        onScanBitmap = { bmp, hint -> vm.scanMealBitmap(bmp, hint) },
        onClearScan = { vm.clearMealScan() },
        onSaveMeal = { n, cal, p, c, f, fib, ai, note -> vm.saveMeal(n, cal, p, c, f, fib, ai, note) },
        onDeleteMeal = { vm.deleteMeal(it) },
        onCreatePost = { r, a, c -> vm.createPost(r, a, c) },
        onToggleLike = { vm.toggleLike(it) },
        onDeletePost = { vm.deletePost(it) },
        onCreateChallenge = { t, d, g, a, days -> vm.createChallenge(t, d, g, a, days) },
        onJoinChallenge = { vm.joinChallenge(it) },
        onAddProgressPhoto = { file, lbl, w, day -> vm.addProgressPhoto(file, lbl, w, day) },
        onUnlockPro = { vm.unlockPro() },
        onToggleReminder = { vm.toggleReminder(it) },
        onOpenSecretOwnerMenu = onOpenSecretOwnerMenu,
        onTriggerMeaningEasterEgg = onTriggerMeaningEasterEgg,
        appUpdateState = appUpdateState,
        onOpenAppUpdates = onOpenAppUpdates,
        onCheckForUpgrade = onCheckForUpgrade,
        onOpenDiagnostics = onOpenDiagnostics,
        onPreviewOpeningVideo = onPreviewOpeningVideo,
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
    mealScanState: MealScanUiState,
    activeWorkout: ActiveWorkoutState?,
    onQuickWater: (Long) -> Unit,
    onSaveHealth: (Double, Long, Long, Long, Double, Long) -> Unit,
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
    onScanBitmap: (android.graphics.Bitmap, String) -> Unit,
    onClearScan: () -> Unit,
    onSaveMeal: (String, Int, Double, Double, Double, Double, Boolean, String) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onCreatePost: (String, FocusArea, String) -> Unit,
    onToggleLike: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onCreateChallenge: (String, String, String, FocusArea, Int) -> Unit,
    onJoinChallenge: (String) -> Unit,
    onAddProgressPhoto: (String, String, Double, Int) -> Unit,
    onUnlockPro: () -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onOpenSecretOwnerMenu: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val watchPrefs = remember(context) { WatchPreferences(context.applicationContext) }
    val selectedWatchId by watchPrefs.selectedWatchId.collectAsStateWithLifecycle(initialValue = "samsung")
    val autoSyncEnabled by watchPrefs.autoSyncEnabled.collectAsStateWithLifecycle(initialValue = true)
    val usageSnapshot by AppUsageTracker.snapshot.collectAsStateWithLifecycle()
    val telemetryRepo = remember(context) { OwnerTelemetryRepository(context.applicationContext) }
    val latestHealthState = rememberUpdatedState(healthLogs.firstOrNull())
    val saveHealthState = rememberUpdatedState(onSaveHealth)

    // Sync minimal non-clinical usage telemetry to Firestore for verified owner analytics
    LaunchedEffect(
        profile?.userId,
        profile?.displayName,
        selectedWatchId,
        usageSnapshot.daysUsed,
        usageSnapshot.totalOpens,
        usageSnapshot.recentActivities.size
    ) {
        if (safeFirebaseAuth(context)?.currentUser != null) {
            telemetryRepo.syncMyUsageToCloud(
                displayName = profile?.displayName ?: "Athlete",
                watchBrand = WatchCatalog.byId(selectedWatchId).brand,
                snapshot = usageSnapshot
            )
        }
    }

    val coroutineScope = rememberCoroutineScope()
    val latestAutoSyncState = rememberUpdatedState(autoSyncEnabled)
    var lastMajorSyncToastMs by remember { mutableStateOf(0L) }

    val syncManager = remember(context) {
        WearOsSyncManager(
            context = context.applicationContext,
            onWatchMetricsReceived = { watchSteps, watchHr, watchSleep, watchCalories ->
                val curr = latestHealthState.value
                saveHealthState.value(
                    curr?.weightKg ?: 75.0,
                    watchSteps ?: (curr?.steps ?: 0L),
                    curr?.waterMl ?: 0L,
                    watchHr ?: (curr?.heartRateBpm ?: 68L),
                    watchSleep ?: (curr?.sleepHours ?: 7.0),
                    watchCalories ?: (curr?.caloriesBurned ?: 0L)
                )
            },
            onTaskSynced = { summary, delivered, nodeName ->
                val now = System.currentTimeMillis()
                if (delivered && latestAutoSyncState.value && (now - lastMajorSyncToastMs) > 2500L) {
                    lastMajorSyncToastMs = now
                    coroutineScope.launch {
                        val target = nodeName ?: "paired watch"
                        snackbarHostState.showSnackbar("Synced to $target: $summary")
                    }
                }
            }
        )
    }
    val wearSyncStatus by syncManager.status.collectAsStateWithLifecycle()

    fun syncTaskToWatch(
        taskType: String,
        title: String,
        detail: String,
        notifyUser: Boolean = false
    ) {
        if (autoSyncEnabled) {
            syncManager.syncTaskCompleted(
                taskType = taskType,
                title = title,
                detail = detail,
                watchId = selectedWatchId,
                notifyCallback = notifyUser
            )
        }
    }

    DisposableEffect(syncManager) {
        syncManager.startListening()
        onDispose { syncManager.stopListening() }
    }

    // Auto-sync daily steps, water, HR, sleep, and calories to Wear OS whenever updated
    val latestDaily = healthLogs.firstOrNull()
    LaunchedEffect(
        autoSyncEnabled,
        selectedWatchId,
        latestDaily?.steps,
        latestDaily?.waterMl,
        latestDaily?.heartRateBpm,
        latestDaily?.sleepHours,
        latestDaily?.caloriesBurned
    ) {
        if (autoSyncEnabled && latestDaily != null) {
            syncManager.syncDailyMetrics(
                steps = latestDaily.steps,
                waterMl = latestDaily.waterMl,
                heartRateBpm = latestDaily.heartRateBpm,
                sleepHours = latestDaily.sleepHours,
                caloriesBurned = latestDaily.caloriesBurned,
                weightKg = latestDaily.weightKg,
                watchId = selectedWatchId
            )
        }
    }

    // Auto-sync newly completed workout logs
    val latestWorkout = workoutLogs.firstOrNull()
    LaunchedEffect(autoSyncEnabled, latestWorkout?.id) {
        if (autoSyncEnabled && latestWorkout != null) {
            syncManager.syncCompletedWorkout(latestWorkout)
        }
    }

    // Auto-sync active workout session (throttled to set changes or every 10s)
    val activeDoneSets = activeWorkout?.sets?.count { it.done } ?: 0
    val activeTickBucket = (activeWorkout?.elapsedSeconds ?: 0L) / 10L
    LaunchedEffect(autoSyncEnabled, activeWorkout?.routineName, activeDoneSets, activeWorkout?.resting, activeTickBucket) {
        val aw = activeWorkout
        if (autoSyncEnabled && aw != null) {
            syncManager.syncActiveWorkout(
                routineName = aw.routineName,
                focusArea = aw.focusArea.wireName,
                elapsedSeconds = aw.elapsedSeconds,
                setsCompleted = activeDoneSets,
                totalSets = aw.sets.size,
                resting = aw.resting,
                restRemainingSeconds = aw.restRemainingSeconds
            )
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var socialInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var showWatchSheet by rememberSaveable { mutableStateOf(false) }
    var showAppMenu by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = IronSurface.copy(alpha = 0.94f),
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        ironCoreTabs.forEachIndexed { idx, tab ->
                            val selected = selectedTab == idx
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = OnNeonVolt,
                                    selectedTextColor = NeonVolt,
                                    indicatorColor = NeonVolt,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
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
                    NavigationRail(containerColor = IronSurface.copy(alpha = 0.94f)) {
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
                                    selectedIconColor = OnNeonVolt,
                                    selectedTextColor = NeonVolt,
                                    indicatorColor = NeonVolt
                                )
                            )
                        }
                    }
                }

                val topBarTitle = when (selectedTab) {
                    0 -> "Jimku Polam"
                    1 -> "Exercise Atlas"
                    2 -> "Train & Routines"
                    3 -> "AI Macros"
                    else -> "Social & Vault"
                }
                val topBarTitleTripleTap = remember { TripleTapDetector() }
                val topBarLogoTripleTap = remember { TripleTapDetector() }
                val hasUpdateReady = appUpdateState is AppUpdateUiState.UpdateAvailable ||
                    appUpdateState is AppUpdateUiState.GitHubUpdateAvailable ||
                    (appUpdateState is AppUpdateUiState.ReadyToInstall && !appUpdateState.isPreviewAnimation)

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(IronSurface.copy(alpha = 0.82f))
                            .padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                                    ) {
                                        if (topBarLogoTripleTap.onTap()) {
                                            onOpenSecretOwnerMenu()
                                        }
                                    }
                                    .testTag("topbar_glowing_logo_trigger"),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.foundation.Canvas(modifier = Modifier.size(40.dp)) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                FrostedWhite.copy(alpha = 0.35f),
                                                androidx.compose.ui.graphics.Color.Transparent
                                            )
                                        )
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .border(1.2.dp, FrostedBorder, CircleShape)
                                ) {
                                    AsyncImage(
                                        model = R.drawable.ic_frosted_gym_icon_1798794750398,
                                        contentDescription = "Jimku Polam frosted glass icon",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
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
                                onClick = onOpenAppUpdates,
                                modifier = Modifier.testTag("topbar_upgrade_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.SystemUpdate,
                                        contentDescription = if (hasUpdateReady) "New version update available" else "App updater",
                                        tint = if (hasUpdateReady) NeonVolt else SteelCyan
                                    )
                                    if (hasUpdateReady) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(NeonVolt)
                                                .border(1.dp, IronObsidian, CircleShape)
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { showAppMenu = true },
                                modifier = Modifier.testTag("topbar_settings_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Open Settings",
                                    tint = androidx.compose.ui.graphics.Color.White
                                )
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
                        onQuickWater = { ml ->
                            onQuickWater(ml)
                            syncTaskToWatch("HYDRATION", "Water logged", "+${ml}ml", notifyUser = false)
                        },
                        onSaveHealth = { w, s, wa, hr, sl, burn ->
                            onSaveHealth(w, s, wa, hr, sl, burn)
                            syncTaskToWatch("HEALTH", "Health log saved", "$s steps • $hr bpm", notifyUser = true)
                        },
                        watchMetricsSynced = wearSyncStatus.lastWatchMetricsMs > 0L || wearSyncStatus.connectedNodeCount > 0,
                        onOpenScanner = { selectedTab = 3 },
                        onStartQuickRoutine = { area ->
                            val starter = ExerciseCatalog.starterRoutines.firstOrNull { it.focusArea == area }
                                ?: ExerciseCatalog.starterRoutines.first()
                            onStartWorkout(starter.name, starter.focusArea, starter.exerciseIds, starter.restSeconds)
                            syncTaskToWatch("WORKOUT", "Started ${starter.name}", starter.focusArea.label, notifyUser = false)
                            selectedTab = 2
                        },
                        onOpenWearPreview = { showWatchSheet = true },
                        onOpenSecretOwnerMenu = onOpenSecretOwnerMenu,
                        onTriggerMeaningEasterEgg = onTriggerMeaningEasterEgg,
                        appUpdateState = appUpdateState,
                        onOpenAppUpdates = onOpenAppUpdates
                    )

                    1 -> ExercisesScreen(
                        onLogPr = { ex, value, unit, reps, note ->
                            AppUsageTracker.logActivity(context, "PR", "${ex.name} • $value $unit x $reps")
                            onLogPr(ex.id, ex.name, ex.focusArea, value, unit, reps, note)
                            syncTaskToWatch("PR", "New PR: ${ex.name}", "$value $unit × $reps", notifyUser = true)
                        },
                        onExerciseCompleted = { ex ->
                            AppUsageTracker.logActivity(context, "EXERCISE", "Completed ${ex.name}")
                            if (autoSyncEnabled) {
                                syncManager.syncExerciseCompleted(
                                    exerciseId = ex.id,
                                    exerciseName = ex.name,
                                    category = ex.category.name,
                                    focusArea = ex.focusArea.wireName,
                                    setsCompleted = ex.defaultSets,
                                    repsLabel = ex.defaultReps
                                )
                            }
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
                            syncTaskToWatch("WORKOUT", "Started $name", area.label, notifyUser = false)
                        },
                        onToggleWorkoutTimer = onToggleWorkoutTimer,
                        onToggleSetDone = { idx ->
                            val setBefore = activeWorkout?.sets?.getOrNull(idx)
                            onToggleSetDone(idx)
                            if (setBefore != null && !setBefore.done) {
                                syncTaskToWatch(
                                    taskType = "SET",
                                    title = "Set done: ${setBefore.exerciseName}",
                                    detail = "Set ${setBefore.setNumber} • ${setBefore.weightKg}kg × ${setBefore.reps}",
                                    notifyUser = false
                                )
                            }
                        },
                        onUpdateSet = onUpdateSet,
                        onAdjustRest = onAdjustRest,
                        onCancelWorkout = onCancelWorkout,
                        onFinishWorkout = { n, post ->
                            AppUsageTracker.logActivity(context, "WORKOUT", "Finished ${activeWorkout?.routineName ?: "session"}")
                            onFinishWorkout(n, post)
                        },
                        onCreateRoutine = { n, a, l, ids, r ->
                            onCreateRoutine(n, a, l, ids, r)
                            syncTaskToWatch("ROUTINE", "Routine created: $n", "${ids.size} exercises", notifyUser = true)
                        },
                        onDeleteRoutine = onDeleteRoutine,
                        onAddPr = { exId, exName, a, v, u, r, n ->
                            AppUsageTracker.logActivity(context, "PR", "$exName • $v $u x $r")
                            onLogPr(exId, exName, a, v, u, r, n)
                            syncTaskToWatch("PR", "New PR: $exName", "$v $u × $r", notifyUser = true)
                        },
                        onDeletePr = onDeletePr,
                        onExerciseCompleted = { exId, exName, area, setsDone, repsLbl ->
                            AppUsageTracker.logActivity(context, "EXERCISE", "Completed $exName")
                            if (autoSyncEnabled) {
                                syncManager.syncExerciseCompleted(
                                    exerciseId = exId,
                                    exerciseName = exName,
                                    category = "WORKOUT",
                                    focusArea = area.wireName,
                                    setsCompleted = setsDone,
                                    repsLabel = repsLbl
                                )
                            }
                        }
                    )

                    3 -> MealsScannerScreen(
                        meals = meals,
                        scanState = mealScanState,
                        onScanBitmap = onScanBitmap,
                        onClearScan = onClearScan,
                        onSaveMeal = { n, cal, p, c, f, fib, ai, note ->
                            AppUsageTracker.logActivity(context, "MEAL", "$n • $cal kcal")
                            onSaveMeal(n, cal, p, c, f, fib, ai, note)
                            syncTaskToWatch("MEAL", "Meal logged: $n", "$cal kcal • ${p.toInt()}g P", notifyUser = true)
                        },
                        onDeleteMeal = onDeleteMeal
                    )

                    4 -> CommunityVaultScreen(
                        initialTab = socialInitialTab,
                        profile = profile,
                        feedPosts = feed,
                        challenges = challenges,
                        photos = photos,
                        workouts = workoutLogs,
                        prs = prs,
                        healthLogs = healthLogs,
                        meals = meals,
                        onCreatePost = { r, a, c ->
                            onCreatePost(r, a, c)
                            syncTaskToWatch("COMMUNITY", "Workout shared", "$r • ${a.label}", notifyUser = false)
                        },
                        onToggleLike = onToggleLike,
                        onDeletePost = onDeletePost,
                        onCreateChallenge = { t, d, g, a, days ->
                            onCreateChallenge(t, d, g, a, days)
                            syncTaskToWatch("CHALLENGE", "Challenge created: $t", "$days days", notifyUser = true)
                        },
                        onJoinChallenge = { chId ->
                            val title = challenges.firstOrNull { it.id == chId }?.title ?: "Challenge"
                            onJoinChallenge(chId)
                            syncTaskToWatch("CHALLENGE", "Challenge joined", title, notifyUser = true)
                        },
                        onAddProgressPhoto = { file, lbl, w, day ->
                            onAddProgressPhoto(file, lbl, w, day)
                            syncTaskToWatch("VAULT", "Progress check-in", "$lbl • Day $day", notifyUser = true)
                        },
                        onUnlockProCoffee = onUnlockPro,
                        onToggleReminder = onToggleReminder,
                        onOpenWatchHub = { showWatchSheet = true },
                        appUpdateState = appUpdateState,
                        wearSyncStatus = wearSyncStatus,
                        onOpenAppUpdates = onOpenAppUpdates,
                        onOpenDiagnostics = onOpenDiagnostics,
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
                wearSyncStatus = wearSyncStatus,
                selectedWatchBrand = WatchCatalog.byId(selectedWatchId).brand,
                onCheckForUpgrade = onCheckForUpgrade,
                onOpenUpgradePage = onOpenAppUpdates,
                onOpenDiagnostics = onOpenDiagnostics,
                onOpenWatchHub = { showWatchSheet = true },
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
                onDismiss = { showAppMenu = false }
            )
        }

        if (showWatchSheet) {
            val latestHealth = healthLogs.firstOrNull()
            val liveTimer = activeWorkout?.let {
                "%02d:%02d".format(it.elapsedSeconds / 60, it.elapsedSeconds % 60)
            } ?: "00:00"
            val completedSets = activeWorkout?.sets?.count { it.done } ?: 0
            WatchCompanionSheet(
                heartRateBpm = latestHealth?.heartRateBpm ?: 68L,
                steps = latestHealth?.steps ?: 0L,
                waterMl = latestHealth?.waterMl ?: 0L,
                timerText = liveTimer,
                setsCompleted = completedSets,
                syncStatus = wearSyncStatus,
                onSyncNow = {
                    val h = latestHealth
                    syncManager.syncDailyMetrics(
                        steps = h?.steps ?: 0L,
                        waterMl = h?.waterMl ?: 0L,
                        heartRateBpm = h?.heartRateBpm ?: 68L,
                        sleepHours = h?.sleepHours ?: 7.0,
                        caloriesBurned = h?.caloriesBurned ?: 0L,
                        weightKg = h?.weightKg ?: 75.0,
                        watchId = selectedWatchId
                    )
                    activeWorkout?.let { aw ->
                        syncManager.syncActiveWorkout(
                            routineName = aw.routineName,
                            focusArea = aw.focusArea.wireName,
                            elapsedSeconds = aw.elapsedSeconds,
                            setsCompleted = completedSets,
                            totalSets = aw.sets.size,
                            resting = aw.resting,
                            restRemainingSeconds = aw.restRemainingSeconds
                        )
                    }
                    latestWorkout?.let { syncManager.syncCompletedWorkout(it) }
                    AppUsageTracker.logActivity(context, "WATCH", "Synced with ${WatchCatalog.byId(selectedWatchId).brand}")
                },
                onLogCycling = { distKm, mins, avgHr, kcal ->
                    val h = latestHealth
                    onSaveHealth(
                        h?.weightKg ?: 75.0,
                        h?.steps ?: 0L,
                        h?.waterMl ?: 0L,
                        avgHr,
                        h?.sleepHours ?: 7.0,
                        (h?.caloriesBurned ?: 0L) + kcal
                    )
                    syncManager.syncCyclingSession(
                        distanceKm = distKm,
                        durationMinutes = mins,
                        avgHeartRate = avgHr,
                        caloriesBurned = kcal
                    )
                    AppUsageTracker.logActivity(context, "CYCLING", "${"%.1f".format(distKm)} km in ${mins}m")
                },
                onQuickWater = { onQuickWater(250L) },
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
                onDismiss = { showWatchSheet = false }
            )
        }
    }
}
