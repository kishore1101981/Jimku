package com.example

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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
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
import androidx.compose.runtime.rememberUpdatedState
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
import com.example.ui.components.AppUpdateSheet
import com.example.ui.components.IronCoreGlowSplash
import com.example.ui.components.SecretOwnerSettingsSheet
import com.example.ui.components.WatchCompanionSheet
import kotlinx.coroutines.launch
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommunityVaultScreen
import com.example.ui.screens.ExercisesScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MealsScannerScreen
import com.example.ui.screens.RoutinesWorkoutScreen
import com.example.ui.theme.IronCoreTheme
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronSurface
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.viewmodel.ActiveWorkoutState
import com.example.ui.viewmodel.DataUiState
import com.example.ui.viewmodel.GuestIronCoreViewModel
import com.example.ui.viewmodel.IronCoreViewModel
import com.example.ui.viewmodel.MealScanUiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE Compose UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        val openUpdatesFromNotif = intent?.getBooleanExtra("open_app_update_sheet", false) == true
        enableEdgeToEdge()
        setContent {
            IronCoreTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = IronObsidian
                ) {
                    IronCoreAppContent(initialOpenUpdates = openUpdatesFromNotif)
                }
            }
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
private fun IronCoreAppContent(initialOpenUpdates: Boolean = false) {
    val context = LocalContext.current
    val firebaseAuth = remember(context) { safeFirebaseAuth(context) }
    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(firebaseAuth?.currentUser) }
    var guestMode by remember { mutableStateOf(false) }
    var showSecretOwnerMenu by remember { mutableStateOf(false) }
    val watchPrefs = remember(context) { WatchPreferences(context.applicationContext) }
    val selectedWatchId by watchPrefs.selectedWatchId.collectAsStateWithLifecycle(initialValue = "samsung")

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
        // Subtle animated video-style backdrop running smoothly behind the entire app
        AnimatedGymBackdrop(modifier = Modifier.fillMaxSize(), overlayStrength = 0.88f)

        when {
            currentUser != null -> {
                val uid = currentUser!!.uid
                key(uid) {
                    IronCoreAuthenticatedShell(
                        uid = uid,
                        initialOpenUpdates = initialOpenUpdates,
                        onOpenSecretOwnerMenu = { showSecretOwnerMenu = true },
                        onSignedOut = {
                            currentUser = firebaseAuth?.currentUser
                            guestMode = false
                        }
                    )
                }
            }
            guestMode -> {
                IronCoreGuestShell(
                    initialOpenUpdates = initialOpenUpdates,
                    onOpenSecretOwnerMenu = { showSecretOwnerMenu = true },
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
                    onOpenSecretOwnerMenu = { showSecretOwnerMenu = true }
                )
            }
        }

        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(450))
        ) {
            IronCoreGlowSplash(onFinished = { showSplash = false })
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
    initialOpenUpdates: Boolean = false,
    onOpenSecretOwnerMenu: () -> Unit,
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
        initialOpenUpdates = initialOpenUpdates,
        onSignedOut = onSignedOut
    )
}

@Composable
private fun IronCoreGuestShell(
    initialOpenUpdates: Boolean = false,
    onOpenSecretOwnerMenu: () -> Unit,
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
        initialOpenUpdates = initialOpenUpdates,
        onSignedOut = onExitGuest
    )
}

@Composable
private fun IronCoreDashboardScaffold(
    initialOpenUpdates: Boolean = false,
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

    val syncManager = remember(context) {
        WearOsSyncManager(
            context = context.applicationContext,
            onWatchMetricsReceived = { watchSteps, watchHr ->
                val curr = latestHealthState.value
                saveHealthState.value(
                    curr?.weightKg ?: 75.0,
                    watchSteps ?: (curr?.steps ?: 0L),
                    curr?.waterMl ?: 0L,
                    watchHr ?: (curr?.heartRateBpm ?: 68L),
                    curr?.sleepHours ?: 7.0,
                    curr?.caloriesBurned ?: 0L
                )
            }
        )
    }
    val wearSyncStatus by syncManager.status.collectAsStateWithLifecycle()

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

    var selectedTab by remember { mutableIntStateOf(0) }
    var socialInitialTab by remember { mutableIntStateOf(0) }
    var showWatchSheet by remember { mutableStateOf(false) }
    var showAppUpdateSheet by remember(initialOpenUpdates) { mutableStateOf(initialOpenUpdates) }
    val coroutineScope = rememberCoroutineScope()

    val updatePrefs = remember(context) { UpdatePreferences(context.applicationContext) }
    val autoCheckEnabled by updatePrefs.autoCheckEnabled.collectAsStateWithLifecycle(initialValue = true)
    val silentDownloadEnabled by updatePrefs.silentDownloadEnabled.collectAsStateWithLifecycle(initialValue = true)
    val lastCheckedEpochMs by updatePrefs.lastCheckedEpochMs.collectAsStateWithLifecycle(initialValue = 0L)
    val updateController = remember(context) { JimkuAppUpdateController(context.applicationContext) }
    val appUpdateState by updateController.state.collectAsStateWithLifecycle()

    val updateFlowLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { _ ->
        // Play InstallStateUpdatedListener receives progress & completion updates automatically.
    }

    DisposableEffect(updateController) {
        updateController.startListening()
        onDispose { updateController.stopListening() }
    }

    // Automatically check Google Play on launch when Auto-Check is enabled
    LaunchedEffect(autoCheckEnabled, silentDownloadEnabled) {
        if (autoCheckEnabled) {
            updatePrefs.recordCheckTimestamp()
            updateController.checkForUpdate(
                autoStartFlexible = silentDownloadEnabled,
                launcher = updateFlowLauncher
            )
        }
    }

    // Show in-app notification + system notification whenever a real update is available or ready
    LaunchedEffect(appUpdateState) {
        when (val s = appUpdateState) {
            is AppUpdateUiState.UpdateAvailable -> {
                ReminderScheduler.showAppUpdateNotification(
                    context = context,
                    title = "New Jimku Polam Update Available",
                    body = "Build ${s.availableVersionCode} is ready to download silently in the background."
                )
                snackbarHostState.showSnackbar("New app update available (Build ${s.availableVersionCode}). Tap Settings → App Updates.")
            }
            is AppUpdateUiState.ReadyToInstall -> {
                if (!s.isPreviewAnimation) {
                    ReminderScheduler.showAppUpdateNotification(
                        context = context,
                        title = "Update Ready • One-Tap Install",
                        body = "Tap to restart Jimku Polam and apply the latest update."
                    )
                    snackbarHostState.showSnackbar("Update downloaded! Open App Updates to install in one tap.")
                }
            }
            else -> Unit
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

                when (selectedTab) {
                    0 -> HomeDashboardScreen(
                        profile = profile,
                        healthLogs = healthLogs,
                        meals = meals,
                        workoutLogs = workoutLogs,
                        prs = prs,
                        onQuickWater = onQuickWater,
                        onSaveHealth = onSaveHealth,
                        onOpenScanner = { selectedTab = 3 },
                        onStartQuickRoutine = { area ->
                            val starter = ExerciseCatalog.starterRoutines.firstOrNull { it.focusArea == area }
                                ?: ExerciseCatalog.starterRoutines.first()
                            onStartWorkout(starter.name, starter.focusArea, starter.exerciseIds, starter.restSeconds)
                            selectedTab = 2
                        },
                        onOpenWearPreview = { showWatchSheet = true },
                        onOpenSecretOwnerMenu = onOpenSecretOwnerMenu
                    )

                    1 -> ExercisesScreen(
                        onLogPr = { ex, value, unit, reps, note ->
                            AppUsageTracker.logActivity(context, "PR", "${ex.name} • $value $unit x $reps")
                            onLogPr(ex.id, ex.name, ex.focusArea, value, unit, reps, note)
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
                        },
                        onToggleWorkoutTimer = onToggleWorkoutTimer,
                        onToggleSetDone = onToggleSetDone,
                        onUpdateSet = onUpdateSet,
                        onAdjustRest = onAdjustRest,
                        onCancelWorkout = onCancelWorkout,
                        onFinishWorkout = { n, post ->
                            AppUsageTracker.logActivity(context, "WORKOUT", "Finished ${activeWorkout?.routineName ?: "session"}")
                            onFinishWorkout(n, post)
                        },
                        onCreateRoutine = onCreateRoutine,
                        onDeleteRoutine = onDeleteRoutine,
                        onAddPr = { exId, exName, a, v, u, r, n ->
                            AppUsageTracker.logActivity(context, "PR", "$exName • $v $u x $r")
                            onLogPr(exId, exName, a, v, u, r, n)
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
                        onCreatePost = onCreatePost,
                        onToggleLike = onToggleLike,
                        onDeletePost = onDeletePost,
                        onCreateChallenge = onCreateChallenge,
                        onJoinChallenge = onJoinChallenge,
                        onAddProgressPhoto = onAddProgressPhoto,
                        onUnlockProCoffee = onUnlockPro,
                        onToggleReminder = onToggleReminder,
                        onOpenWatchHub = { showWatchSheet = true },
                        appUpdateState = appUpdateState,
                        onOpenAppUpdates = { showAppUpdateSheet = true },
                        onSignedOut = onSignedOut
                    )
                }
            }
        }

        // Floating in-app notification pill when a new update is ready or available
        val showUpdateAlertBanner = appUpdateState is AppUpdateUiState.UpdateAvailable ||
            (appUpdateState is AppUpdateUiState.ReadyToInstall && !(appUpdateState as AppUpdateUiState.ReadyToInstall).isPreviewAnimation)
        if (showUpdateAlertBanner && !showAppUpdateSheet) {
            val isReady = appUpdateState is AppUpdateUiState.ReadyToInstall
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(IronSurface.copy(alpha = 0.96f))
                    .border(1.5.dp, NeonVolt, RoundedCornerShape(16.dp))
                    .clickable {
                        if (isReady) updateController.completeOneTapInstall()
                        else showAppUpdateSheet = true
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.SystemUpdate, contentDescription = "App update alert", tint = NeonVolt, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isReady) "Update Downloaded • Tap to Install" else "New App Update Available!",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonVolt,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isReady) "Restart & install in one tap." else "Tap to download silently with 0%→100% gym animation.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (showAppUpdateSheet) {
            AppUpdateSheet(
                updateState = appUpdateState,
                autoCheckEnabled = autoCheckEnabled,
                silentDownloadEnabled = silentDownloadEnabled,
                lastCheckedEpochMs = lastCheckedEpochMs,
                onToggleAutoCheck = { enabled ->
                    coroutineScope.launch { updatePrefs.setAutoCheckEnabled(enabled) }
                },
                onToggleSilentDownload = { enabled ->
                    coroutineScope.launch { updatePrefs.setSilentDownloadEnabled(enabled) }
                },
                onCheckNow = {
                    coroutineScope.launch { updatePrefs.recordCheckTimestamp() }
                    updateController.checkForUpdate(
                        autoStartFlexible = silentDownloadEnabled,
                        launcher = updateFlowLauncher
                    )
                },
                onStartDownload = {
                    updateController.startFlexibleDownload(updateFlowLauncher)
                },
                onOneTapInstall = {
                    updateController.completeOneTapInstall()
                },
                onPreviewProgressChanged = { pct ->
                    updateController.setPreviewProgress(pct)
                },
                onDismiss = { showAppUpdateSheet = false }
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
