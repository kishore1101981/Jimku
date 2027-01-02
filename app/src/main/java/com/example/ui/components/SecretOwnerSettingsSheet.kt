package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoDelete
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.AppUsageTelemetryDoc
import com.example.data.AppUsageTracker
import com.example.data.FeedPost
import com.example.data.FocusArea
import com.example.data.LocalActivityEntry
import com.example.data.OWNER_ADMIN_EMAIL
import com.example.data.OwnerGroupSummary
import com.example.data.OwnerPinStore
import com.example.data.OwnerTelemetryRepository
import com.example.data.PinVerifyResult
import com.example.data.ReminderScheduler
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.LocalGymTheme
import com.example.ui.theme.SteelCyan
import com.example.ui.theme.VioletSleep
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Helper to detect 3 rapid taps on the gym logo within [windowMs] milliseconds.
 */
class TripleTapDetector(
    private val requiredTaps: Int = 3,
    private val windowMs: Long = 1500L
) {
    private var tapCount = 0
    private var lastTapMs = 0L

    fun onTap(nowMs: Long = System.currentTimeMillis()): Boolean {
        tapCount = if (nowMs - lastTapMs <= windowMs) tapCount + 1 else 1
        lastTapMs = nowMs
        if (tapCount >= requiredTaps) {
            tapCount = 0
            lastTapMs = 0L
            return true
        }
        return false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecretOwnerSettingsSheet(
    currentUserName: String,
    currentWatchBrand: String,
    onOpenAppUpdates: () -> Unit = {},
    onOpenGymThemes: () -> Unit = {},
    onOpenPhoneWidgets: () -> Unit = {},
    onOpenChallenges: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val pinStore = remember(context) { OwnerPinStore(context) }
    val telemetryRepo = remember(context) { OwnerTelemetryRepository(context) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val gymTheme = LocalGymTheme.current

    var pinIsConfigured by remember { mutableStateOf(pinStore.isPinSet()) }
    var unlocked by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.statusBarsPadding(),
        contentWindowInsets = { WindowInsets.navigationBars },
        containerColor = gymTheme.surface,
        contentColor = gymTheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(gymTheme.primary.copy(alpha = 0.16f))
                            .border(1.dp, gymTheme.primary.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Lock,
                            contentDescription = "Owner console icon",
                            tint = gymTheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (unlocked) "APP OWNER ADMIN CONSOLE" else "OWNER ACCESS GATE",
                            style = MaterialTheme.typography.titleMedium,
                            color = gymTheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (unlocked) {
                                "Jimku Polam v${BuildConfig.VERSION_NAME} • Full Admin Controls"
                            } else if (!pinIsConfigured) {
                                "First-run setup • Create your private PIN/password"
                            } else {
                                "Protected Owner Access • Salted verification active"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!unlocked) {
                if (!pinIsConfigured) {
                    FirstRunPinSetupCard(
                        onPinCreated = { newPin ->
                            pinStore.setPin(newPin)
                            pinIsConfigured = true
                            unlocked = true
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    )
                } else {
                    PinUnlockGateCard(
                        pinStore = pinStore,
                        onUnlocked = {
                            unlocked = true
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    )
                }
            } else {
                OwnerDashboardContent(
                    currentUserName = currentUserName,
                    currentWatchBrand = currentWatchBrand,
                    telemetryRepo = telemetryRepo,
                    scope = scope,
                    onOpenAppUpdates = {
                        onDismiss()
                        onOpenAppUpdates()
                    },
                    onOpenGymThemes = {
                        onDismiss()
                        onOpenGymThemes()
                    },
                    onOpenPhoneWidgets = {
                        onDismiss()
                        onOpenPhoneWidgets()
                    },
                    onOpenChallenges = {
                        onDismiss()
                        onOpenChallenges()
                    },
                    onChangePin = { showChangePinDialog = true },
                    onLockMenu = { unlocked = false }
                )
            }

            Spacer(Modifier.height(18.dp))
        }
    }

    if (showChangePinDialog) {
        ChangeOwnerPinDialog(
            pinStore = pinStore,
            onDismiss = { showChangePinDialog = false },
            onPinUpdated = {
                showChangePinDialog = false
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        )
    }
}

@Composable
private fun FirstRunPinSetupCard(
    onPinCreated: (String) -> Unit
) {
    val gymTheme = LocalGymTheme.current
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var showPin by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    IronCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Key, contentDescription = null, tint = gymTheme.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Set Owner PIN / Password",
                    style = MaterialTheme.typography.titleSmall,
                    color = gymTheme.onSurface
                )
            }
            Text(
                text = "No default password is built into the app. Create a PIN or password (minimum ${OwnerPinStore.MIN_PIN_LENGTH} characters) to secure this menu. It is saved only as a salted cryptographic hash on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it; errorText = null },
                label = { Text("New PIN / Password") },
                singleLine = true,
                visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { showPin = !showPin }) {
                        Icon(
                            imageVector = if (showPin) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (showPin) "Hide PIN" else "Show PIN"
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("owner_setup_pin_input")
            )

            OutlinedTextField(
                value = confirmPin,
                onValueChange = { confirmPin = it; errorText = null },
                label = { Text("Confirm PIN / Password") },
                singleLine = true,
                visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("owner_setup_confirm_input")
            )

            errorText?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = CoralPulse)
            }

            Button(
                onClick = {
                    val trimmed = pin.trim()
                    when {
                        trimmed.length < OwnerPinStore.MIN_PIN_LENGTH ->
                            errorText = "Use at least ${OwnerPinStore.MIN_PIN_LENGTH} characters or digits."
                        trimmed != confirmPin.trim() ->
                            errorText = "PIN/password confirmation does not match."
                        else -> onPinCreated(trimmed)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("owner_setup_save_btn")
            ) {
                Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save & Unlock Console", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PinUnlockGateCard(
    pinStore: OwnerPinStore,
    onUnlocked: () -> Unit
) {
    val gymTheme = LocalGymTheme.current
    var enteredPin by remember { mutableStateOf("") }
    var showPin by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var lockoutSeconds by remember { mutableIntStateOf(pinStore.getLockoutRemainingSeconds()) }

    LaunchedEffect(lockoutSeconds) {
        if (lockoutSeconds > 0) {
            delay(1000L)
            lockoutSeconds = pinStore.getLockoutRemainingSeconds()
        }
    }

    IronCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = EmberAmber, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Enter Owner PIN / Password",
                    style = MaterialTheme.typography.titleSmall,
                    color = gymTheme.onSurface
                )
            }
            Text(
                text = "Access is protected with a salted hash check and automatic 30-second cooldown after ${OwnerPinStore.MAX_FAILED_ATTEMPTS} failed tries.",
                style = MaterialTheme.typography.bodySmall,
                color = gymTheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = enteredPin,
                onValueChange = { enteredPin = it; errorText = null },
                label = { Text("PIN / Password") },
                singleLine = true,
                enabled = lockoutSeconds == 0,
                visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { showPin = !showPin }) {
                        Icon(
                            imageVector = if (showPin) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (showPin) "Hide PIN" else "Show PIN"
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("owner_pin_input")
            )

            if (lockoutSeconds > 0) {
                Text(
                    text = "Too many failed attempts. Try again in ${lockoutSeconds}s.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoralPulse
                )
            } else {
                errorText?.let {
                    Text(text = it, style = MaterialTheme.typography.bodySmall, color = CoralPulse)
                }
            }

            Button(
                onClick = {
                    when (val result = pinStore.verifyPin(enteredPin)) {
                        is PinVerifyResult.Success -> onUnlocked()
                        is PinVerifyResult.Wrong -> {
                            enteredPin = ""
                            errorText = "Incorrect PIN/password. ${result.attemptsRemaining} attempts remaining."
                        }
                        is PinVerifyResult.LockedOut -> {
                            enteredPin = ""
                            lockoutSeconds = result.remainingSeconds
                            errorText = null
                        }
                    }
                },
                enabled = lockoutSeconds == 0 && enteredPin.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("owner_unlock_btn")
            ) {
                Text("Unlock Developer Menu", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun OwnerDashboardContent(
    currentUserName: String,
    currentWatchBrand: String,
    telemetryRepo: OwnerTelemetryRepository,
    scope: kotlinx.coroutines.CoroutineScope,
    onOpenAppUpdates: () -> Unit,
    onOpenGymThemes: () -> Unit,
    onOpenPhoneWidgets: () -> Unit,
    onOpenChallenges: () -> Unit,
    onChangePin: () -> Unit,
    onLockMenu: () -> Unit
) {
    val context = LocalContext.current
    val gymTheme = LocalGymTheme.current
    val snapshot by AppUsageTracker.snapshot.collectAsStateWithLifecycle()
    val isVerifiedOwner = remember { telemetryRepo.isVerifiedOwnerSignedIn() }
    val signedInEmail = remember { telemetryRepo.currentSignedInEmail() }

    var adminTab by remember { mutableIntStateOf(0) } // 0: Overview, 1: Groups, 2: Posts & Users, 3: Controls

    var cloudUsers by remember { mutableStateOf<List<AppUsageTelemetryDoc>>(emptyList()) }
    var loadingUsers by remember { mutableStateOf(false) }
    var cloudError by remember { mutableStateOf<String?>(null) }

    var cloudGroups by remember { mutableStateOf<List<OwnerGroupSummary>>(emptyList()) }
    var loadingGroups by remember { mutableStateOf(false) }
    var groupsError by remember { mutableStateOf<String?>(null) }
    var groupsActionNotice by remember { mutableStateOf<String?>(null) }
    var groupToEdit by remember { mutableStateOf<OwnerGroupSummary?>(null) }
    var confirmDeleteGroup by remember { mutableStateOf<OwnerGroupSummary?>(null) }
    var confirmPurgeUnused by remember { mutableStateOf(false) }

    var cloudPosts by remember { mutableStateOf<List<FeedPost>>(emptyList()) }
    var loadingPosts by remember { mutableStateOf(false) }
    var postsNotice by remember { mutableStateOf<String?>(null) }

    var notifFeedback by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val sent = ReminderScheduler.showMotivationalNotification(context, isTest = true)
            notifFeedback = if (sent) "Test motivational alert sent!" else "Unable to post notification."
        } else {
            notifFeedback = "Notification permission denied. Enable it in Android Settings to receive daily motivation."
        }
    }

    fun loadCloudUsers() {
        if (!isVerifiedOwner) return
        loadingUsers = true
        cloudError = null
        scope.launch {
            telemetryRepo.fetchAllConnectedUsersForOwner()
                .onSuccess { list -> cloudUsers = list }
                .onFailure { err -> cloudError = err.message ?: "Unable to fetch cloud users." }
            loadingUsers = false
        }
    }

    fun loadCloudGroups() {
        if (!isVerifiedOwner) return
        loadingGroups = true
        groupsError = null
        scope.launch {
            telemetryRepo.fetchAllGroupsForOwner()
                .onSuccess { list -> cloudGroups = list }
                .onFailure { err -> groupsError = err.message ?: "Unable to fetch groups." }
            loadingGroups = false
        }
    }

    fun loadCloudPosts() {
        if (!isVerifiedOwner) return
        loadingPosts = true
        scope.launch {
            telemetryRepo.fetchAllFeedPostsForOwner()
                .onSuccess { list -> cloudPosts = list }
                .onFailure { err -> postsNotice = err.message ?: "Unable to load feed posts." }
            loadingPosts = false
        }
    }

    LaunchedEffect(Unit) {
        AppUsageTracker.loadSnapshot(context)
        if (isVerifiedOwner) {
            loadCloudUsers()
            loadCloudGroups()
            loadCloudPosts()
        }
    }

    val connectedCount = if (isVerifiedOwner && cloudUsers.isNotEmpty()) cloudUsers.size else 1
    val unusedGroups = remember(cloudGroups) { cloudGroups.filter { it.isUnused } }

    // ---- Admin Navigation Tabs ----
    TabRow(
        selectedTabIndex = adminTab,
        containerColor = gymTheme.surfaceHigh,
        contentColor = gymTheme.primary,
        modifier = Modifier.clip(RoundedCornerShape(14.dp))
    ) {
        Tab(
            selected = adminTab == 0,
            onClick = { adminTab = 0 },
            text = { Text("Overview", maxLines = 1) },
            modifier = Modifier.testTag("owner_tab_overview")
        )
        Tab(
            selected = adminTab == 1,
            onClick = { adminTab = 1 },
            text = {
                Text(
                    if (cloudGroups.isNotEmpty()) "Groups (${cloudGroups.size})" else "Groups",
                    maxLines = 1
                )
            },
            modifier = Modifier.testTag("owner_tab_groups")
        )
        Tab(
            selected = adminTab == 2,
            onClick = { adminTab = 2 },
            text = { Text("Moderate", maxLines = 1) },
            modifier = Modifier.testTag("owner_tab_moderate")
        )
        Tab(
            selected = adminTab == 3,
            onClick = { adminTab = 3 },
            text = { Text("Controls", maxLines = 1) },
            modifier = Modifier.testTag("owner_tab_controls")
        )
    }

    when (adminTab) {
        0 -> {
            // ---- KPI Summary Grid ----
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OwnerKpiTile("Connected", "$connectedCount", Icons.Rounded.Group, gymTheme.primary, Modifier.weight(1f))
                OwnerKpiTile("Groups", "${cloudGroups.size}", Icons.Rounded.Groups, gymTheme.secondary, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OwnerKpiTile("Unused Groups", "${unusedGroups.size}", Icons.Rounded.AutoDelete, CoralPulse, Modifier.weight(1f))
                OwnerKpiTile("App Opens", "${snapshot.totalOpens}", Icons.Rounded.TouchApp, EmberAmber, Modifier.weight(1f))
            }

            // ---- Owner Power Shortcuts ----
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Key App Features & Shortcuts", style = MaterialTheme.typography.titleSmall, color = gymTheme.onSurface)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { adminTab = 1 },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("owner_quick_manage_groups")
                        ) {
                            Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Groups", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenGymThemes,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("owner_quick_gym_themes")
                        ) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Themes", maxLines = 1)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenAppUpdates,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("owner_quick_updates")
                        ) {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Updates", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenChallenges,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("owner_quick_social")
                        ) {
                            Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Community", maxLines = 1)
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenPhoneWidgets,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("owner_quick_phone_widgets")
                    ) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Phone Widgets (Nothing OS)", maxLines = 1)
                    }
                }
            }

            // ---- Activity Feed ----
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = EmberAmber, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Recent Activities Performed", style = MaterialTheme.typography.titleSmall, color = gymTheme.onSurface)
                    }
                    if (snapshot.recentActivities.isEmpty()) {
                        Text(
                            "No activities logged yet on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = gymTheme.onSurfaceVariant
                        )
                    } else {
                        snapshot.recentActivities.take(12).forEach { entry ->
                            ActivityEntryRow(entry)
                        }
                    }
                }
            }
        }

        1 -> {
            // ---- Full App Owner Group & Unused Group Cleanup Console ----
            IronCard(borderColor = CoralPulse.copy(alpha = 0.40f)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.Groups, contentDescription = null, tint = gymTheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Created & Unused Groups", style = MaterialTheme.typography.titleSmall, color = gymTheme.onSurface)
                                Text(
                                    "${cloudGroups.size} total • ${unusedGroups.size} unused",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = gymTheme.onSurfaceVariant
                                )
                            }
                        }
                        if (isVerifiedOwner) {
                            IconButton(
                                onClick = { loadCloudGroups() },
                                modifier = Modifier.testTag("owner_refresh_groups_btn")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh groups", tint = gymTheme.primary)
                            }
                        }
                    }

                    if (!isVerifiedOwner) {
                        OwnerSignInRequiredBanner(signedInEmail = signedInEmail)
                    } else {
                        if (unusedGroups.isNotEmpty()) {
                            Button(
                                onClick = { confirmPurgeUnused = true },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPulse, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("owner_purge_unused_groups_btn")
                            ) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("DELETE ALL UNUSED GROUPS (${unusedGroups.size})", fontWeight = FontWeight.Bold)
                            }
                        }

                        groupsActionNotice?.let { notice ->
                            Text(notice, style = MaterialTheme.typography.labelSmall, color = gymTheme.primary)
                        }
                        groupsError?.let { err ->
                            Text(err, style = MaterialTheme.typography.bodySmall, color = CoralPulse)
                        }

                        when {
                            loadingGroups -> {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = gymTheme.primary, strokeWidth = 2.dp)
                                    Text("Loading all created groups...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            cloudGroups.isEmpty() -> {
                                Text(
                                    "No group challenges found in Firestore.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            else -> {
                                cloudGroups.forEach { group ->
                                    OwnerGroupRow(
                                        group = group,
                                        onEdit = { groupToEdit = group },
                                        onDelete = { confirmDeleteGroup = group }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        2 -> {
            // ---- Who Is Connected & Stale Telemetry Cleanup ----
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = gymTheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Connected Athletes", style = MaterialTheme.typography.titleSmall, color = gymTheme.onSurface)
                        }
                        if (isVerifiedOwner) {
                            IconButton(
                                onClick = { loadCloudUsers() },
                                modifier = Modifier.testTag("owner_refresh_users_btn")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh connected users", tint = gymTheme.primary)
                            }
                        }
                    }

                    if (isVerifiedOwner) {
                        when {
                            loadingUsers -> {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = gymTheme.primary, strokeWidth = 2.dp)
                                    Text("Loading verified cloud athletes...", style = MaterialTheme.typography.bodySmall, color = gymTheme.onSurfaceVariant)
                                }
                            }
                            cloudError != null -> {
                                Text(cloudError!!, style = MaterialTheme.typography.bodySmall, color = CoralPulse)
                            }
                            cloudUsers.isEmpty() -> {
                                Text(
                                    "No cloud telemetry records yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = gymTheme.onSurfaceVariant
                                )
                            }
                            else -> {
                                cloudUsers.take(20).forEach { user ->
                                    ConnectedUserRow(
                                        name = user.displayName,
                                        subtitle = user.email.ifBlank { user.userId.take(12) },
                                        watchBrand = user.watchBrand,
                                        daysUsed = user.daysUsed,
                                        opens = user.totalOpens,
                                        lastActivity = user.lastActivity,
                                        lastOpenedMs = user.lastOpenedAtMs,
                                        onDelete = {
                                            scope.launch {
                                                telemetryRepo.deleteUserTelemetryAsOwner(user.userId)
                                                    .onSuccess {
                                                        cloudUsers = cloudUsers.filterNot { it.userId == user.userId }
                                                    }
                                                    .onFailure { err ->
                                                        cloudError = err.message ?: "Failed to remove user record."
                                                    }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        ConnectedUserRow(
                            name = currentUserName.ifBlank { "This Device Athlete" },
                            subtitle = signedInEmail ?: "Guest / Local session on this device",
                            watchBrand = currentWatchBrand,
                            daysUsed = snapshot.daysUsed,
                            opens = snapshot.totalOpens,
                            lastActivity = snapshot.recentActivities.firstOrNull()?.let { "${it.category}: ${it.detail}" } ?: "Active now",
                            lastOpenedMs = snapshot.lastOpenedEpochMs,
                            onDelete = null
                        )
                        OwnerSignInRequiredBanner(signedInEmail = signedInEmail)
                    }
                }
            }

            // ---- Community Feed Post Moderation ----
            if (isVerifiedOwner) {
                IronCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Forum, contentDescription = null, tint = gymTheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Community Posts Moderation", style = MaterialTheme.typography.titleSmall, color = gymTheme.onSurface)
                            }
                            IconButton(
                                onClick = { loadCloudPosts() },
                                modifier = Modifier.testTag("owner_refresh_posts_btn")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh posts", tint = gymTheme.primary)
                            }
                        }
                        postsNotice?.let {
                            Text(it, style = MaterialTheme.typography.labelSmall, color = gymTheme.primary)
                        }
                        when {
                            loadingPosts -> {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = gymTheme.primary, strokeWidth = 2.dp)
                                    Text("Loading community feed posts...", style = MaterialTheme.typography.bodySmall, color = gymTheme.onSurfaceVariant)
                                }
                            }
                            cloudPosts.isEmpty() -> {
                                Text("No community posts found.", style = MaterialTheme.typography.bodySmall, color = gymTheme.onSurfaceVariant)
                            }
                            else -> {
                                cloudPosts.take(20).forEach { post ->
                                    OwnerFeedPostRow(
                                        post = post,
                                        onDelete = {
                                            scope.launch {
                                                telemetryRepo.deleteFeedPostAsOwner(post.id)
                                                    .onSuccess {
                                                        cloudPosts = cloudPosts.filterNot { it.id == post.id }
                                                        postsNotice = "Deleted post by ${post.authorName}."
                                                    }
                                                    .onFailure { err ->
                                                        postsNotice = err.message ?: "Could not delete post."
                                                    }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        else -> {
            // ---- Daily Inactivity Motivational Notification ----
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = gymTheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Daily Inactivity Motivation", style = MaterialTheme.typography.titleSmall, color = gymTheme.onSurface)
                                Text(
                                    "Nudges users who haven't opened the app today",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = gymTheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = snapshot.inactivityAlertsEnabled,
                            onCheckedChange = { enabled ->
                                AppUsageTracker.setInactivityAlerts(
                                    context = context,
                                    enabled = enabled,
                                    hour = snapshot.inactivityCheckHour,
                                    minute = snapshot.inactivityCheckMinute
                                )
                                notifFeedback = if (enabled) {
                                    "Daily check scheduled for ${formatHour(snapshot.inactivityCheckHour)}."
                                } else {
                                    "Daily inactivity alerts paused."
                                }
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = gymTheme.onPrimary, checkedTrackColor = gymTheme.primary),
                            modifier = Modifier.testTag("owner_inactivity_toggle")
                        )
                    }

                    if (snapshot.inactivityAlertsEnabled) {
                        val hours = listOf(9, 12, 18, 19, 20, 21)
                        Text(
                            text = "Check Time (local):",
                            style = MaterialTheme.typography.labelSmall,
                            color = gymTheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            hours.forEach { hour ->
                                val selected = snapshot.inactivityCheckHour == hour
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        AppUsageTracker.setInactivityAlerts(
                                            context = context,
                                            enabled = true,
                                            hour = hour,
                                            minute = 0
                                        )
                                        notifFeedback = "Daily inactivity check updated to ${formatHour(hour)}."
                                    },
                                    label = { Text(formatHour(hour)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = gymTheme.primary,
                                        selectedLabelColor = gymTheme.onPrimary
                                    )
                                )
                            }
                        }
                    }

                    notifFeedback?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = gymTheme.primary)
                    }

                    OutlinedButton(
                        onClick = {
                            val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) != PackageManager.PERMISSION_GRANTED
                            if (needsPermission) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val sent = ReminderScheduler.showMotivationalNotification(context, isTest = true)
                                notifFeedback = if (sent) "Test motivational notification sent!" else "Could not post notification."
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("owner_test_notification_btn")
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Send Test Motivational Alert")
                    }
                }
            }

            // ---- Security Controls ----
            IronCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = gymTheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Security Controls", style = MaterialTheme.typography.titleSmall, color = gymTheme.onSurface)
                    }
                    Text(
                        "Protected by salted cryptographic hashing and verified Firestore owner rules ($OWNER_ADMIN_EMAIL).",
                        style = MaterialTheme.typography.labelSmall,
                        color = gymTheme.onSurfaceVariant
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onChangePin,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("owner_change_pin_btn")
                        ) {
                            Text("Change PIN")
                        }
                        Button(
                            onClick = onLockMenu,
                            colors = ButtonDefaults.buttonColors(containerColor = gymTheme.surfaceHigh, contentColor = CoralPulse),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("owner_lock_btn")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Lock Menu")
                        }
                    }
                }
            }
        }
    }

    // ---- Edit Single Group Dialog ----
    groupToEdit?.let { target ->
        EditChallengeDialog(
            initialTitle = target.title,
            initialDescription = target.description,
            initialTargetLabel = target.targetLabel,
            initialFocusArea = FocusArea.fromWire(target.focusArea),
            initialDurationDays = target.durationDays.toInt().coerceIn(1, 365),
            onDismiss = { groupToEdit = null },
            onSave = { title, desc, goal, area, days ->
                val editing = target
                groupToEdit = null
                scope.launch {
                    telemetryRepo.updateGroupAsOwner(
                        challengeId = editing.id,
                        title = title,
                        description = desc,
                        targetLabel = goal,
                        focusArea = area,
                        durationDays = days
                    ).onSuccess {
                        cloudGroups = cloudGroups.map { row ->
                            if (row.id == editing.id) {
                                row.copy(
                                    title = title,
                                    description = desc,
                                    targetLabel = goal,
                                    focusArea = area.wireName,
                                    durationDays = days.toLong()
                                )
                            } else row
                        }
                        groupsActionNotice = "Updated \"${title}\"."
                    }.onFailure { err ->
                        groupsError = err.message ?: "Failed to update group."
                    }
                }
            }
        )
    }

    // ---- Delete Single Group Confirmation ----
    confirmDeleteGroup?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmDeleteGroup = null },
            containerColor = gymTheme.surface,
            title = { Text("Delete Group?", color = gymTheme.onSurface) },
            text = {
                Text(
                    "Permanently delete \"${target.title}\" (${target.participantsCount} members, ${target.tasksCount} tasks, ${target.completionsCount} completions)? This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = gymTheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val toDelete = target
                        confirmDeleteGroup = null
                        scope.launch {
                            telemetryRepo.deleteGroupAsOwner(toDelete.id)
                                .onSuccess {
                                    cloudGroups = cloudGroups.filterNot { it.id == toDelete.id }
                                    groupsActionNotice = "Deleted \"${toDelete.title}\" and its subcollections."
                                }
                                .onFailure { err ->
                                    groupsError = err.message ?: "Failed to delete group."
                                }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse, contentColor = Color.White),
                    modifier = Modifier.testTag("owner_confirm_delete_group_btn")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteGroup = null }) { Text("Cancel") }
            }
        )
    }

    // ---- Bulk Purge Unused Groups Confirmation ----
    if (confirmPurgeUnused) {
        AlertDialog(
            onDismissRequest = { confirmPurgeUnused = false },
            containerColor = gymTheme.surface,
            title = { Text("Delete All Unused Groups?", color = gymTheme.onSurface) },
            text = {
                Text(
                    "This will permanently delete ${unusedGroups.size} unused group(s) with 1 or fewer members and 0 completed activities.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = gymTheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val currentUnused = unusedGroups
                        confirmPurgeUnused = false
                        loadingGroups = true
                        scope.launch {
                            telemetryRepo.deleteUnusedGroupsAsOwner(currentUnused)
                                .onSuccess { count ->
                                    val unusedIds = currentUnused.map { it.id }.toSet()
                                    cloudGroups = cloudGroups.filterNot { it.id in unusedIds }
                                    groupsActionNotice = "Deleted $count unused group(s)."
                                }
                                .onFailure { err ->
                                    groupsError = err.message ?: "Failed to purge unused groups."
                                }
                            loadingGroups = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse, contentColor = Color.White),
                    modifier = Modifier.testTag("owner_confirm_purge_unused_btn")
                ) {
                    Text("Delete All (${unusedGroups.size})")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmPurgeUnused = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun OwnerSignInRequiredBanner(signedInEmail: String?) {
    val gymTheme = LocalGymTheme.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(gymTheme.primary.copy(alpha = 0.1f))
            .border(1.dp, gymTheme.primary.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text(
            text = if (signedInEmail.isNullOrBlank()) {
                "Sign in with the verified owner Google account ($OWNER_ADMIN_EMAIL) to manage all cloud groups, unused cleanup, feed moderation, and user telemetry."
            } else {
                "Signed in as $signedInEmail. Cloud admin features require the verified owner account ($OWNER_ADMIN_EMAIL)."
            },
            style = MaterialTheme.typography.labelSmall,
            color = gymTheme.primary
        )
    }
}

@Composable
private fun OwnerGroupRow(
    group: OwnerGroupSummary,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val gymTheme = LocalGymTheme.current
    val focusLabel = FocusArea.fromWire(group.focusArea).label
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(gymTheme.surfaceHigh)
            .border(
                1.dp,
                if (group.isUnused) CoralPulse.copy(alpha = 0.45f) else gymTheme.cardBorderTint,
                RoundedCornerShape(12.dp)
            )
            .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = group.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = gymTheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (group.isUnused) {
                    GlassPillTag(
                        text = "UNUSED",
                        containerColor = CoralPulse.copy(alpha = 0.25f),
                        contentColor = CoralPulse
                    )
                }
            }
            Text(
                text = "By ${group.creatorName} • $focusLabel • ${formatTime(group.createdAtMs)}",
                style = MaterialTheme.typography.labelSmall,
                color = gymTheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${group.participantsCount} member(s) • ${group.tasksCount} tasks • ${group.completionsCount} completions",
                style = MaterialTheme.typography.labelSmall,
                color = if (group.isUnused) EmberAmber else gymTheme.primary
            )
        }
        IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("owner_edit_group_${group.id}")
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Edit group ${group.title}",
                tint = gymTheme.primary
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("owner_delete_group_${group.id}")
        ) {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = "Delete group ${group.title}",
                tint = CoralPulse
            )
        }
    }
}

@Composable
private fun OwnerFeedPostRow(
    post: FeedPost,
    onDelete: () -> Unit
) {
    val gymTheme = LocalGymTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(gymTheme.surfaceHigh)
            .border(1.dp, gymTheme.cardBorderTint, RoundedCornerShape(12.dp))
            .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "${post.authorName} • ${post.routineName}",
                style = MaterialTheme.typography.labelLarge,
                color = gymTheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (post.caption.isNotBlank()) {
                Text(
                    text = post.caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = gymTheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "${post.setsCompleted} sets • ${post.totalVolumeKg.toInt()} kg • ${post.likesCount} likes",
                style = MaterialTheme.typography.labelSmall,
                color = gymTheme.primary
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("owner_delete_post_${post.id}")
        ) {
            Icon(Icons.Rounded.Delete, contentDescription = "Delete post", tint = CoralPulse)
        }
    }
}

@Composable
private fun OwnerKpiTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val gymTheme = LocalGymTheme.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(gymTheme.surfaceHigh)
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, color = gymTheme.onSurface, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = gymTheme.onSurfaceVariant)
    }
}

@Composable
private fun ConnectedUserRow(
    name: String,
    subtitle: String,
    watchBrand: String,
    daysUsed: Int,
    opens: Int,
    lastActivity: String,
    lastOpenedMs: Long,
    onDelete: (() -> Unit)? = null
) {
    val gymTheme = LocalGymTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(gymTheme.surfaceHigh)
            .border(1.dp, gymTheme.cardBorderTint, RoundedCornerShape(12.dp))
            .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = if (onDelete != null) 4.dp else 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(name, style = MaterialTheme.typography.labelLarge, color = gymTheme.onSurface, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Watch, contentDescription = "Watch brand", tint = gymTheme.primary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(watchBrand, style = MaterialTheme.typography.labelSmall, color = gymTheme.primary)
                }
            }
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = gymTheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = "$daysUsed day(s) used • $opens open(s) • ${formatTime(lastOpenedMs)}",
                style = MaterialTheme.typography.labelSmall,
                color = gymTheme.primary
            )
            Text(
                text = lastActivity,
                style = MaterialTheme.typography.labelSmall,
                color = gymTheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (onDelete != null) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Remove stale user telemetry", tint = CoralPulse)
            }
        }
    }
}

@Composable
private fun ActivityEntryRow(entry: LocalActivityEntry) {
    val gymTheme = LocalGymTheme.current
    val icon = when (entry.category) {
        "WORKOUT", "EXERCISE" -> Icons.Rounded.FitnessCenter
        "PR" -> Icons.Rounded.EmojiEvents
        "CYCLING" -> Icons.Rounded.DirectionsBike
        "MEAL" -> Icons.Rounded.Restaurant
        "WATCH" -> Icons.Rounded.Watch
        else -> Icons.Rounded.TouchApp
    }
    val tint = when (entry.category) {
        "WORKOUT", "EXERCISE" -> gymTheme.primary
        "PR" -> EmberAmber
        "CYCLING" -> SteelCyan
        "MEAL" -> CoralPulse
        "WATCH" -> VioletSleep
        else -> gymTheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(gymTheme.surfaceContainer)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = entry.category, tint = tint, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(entry.detail, style = MaterialTheme.typography.labelMedium, color = gymTheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${entry.category} • ${formatTime(entry.timestampMs)}", style = MaterialTheme.typography.labelSmall, color = gymTheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ChangeOwnerPinDialog(
    pinStore: OwnerPinStore,
    onDismiss: () -> Unit,
    onPinUpdated: () -> Unit
) {
    val gymTheme = LocalGymTheme.current
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = gymTheme.surface,
        titleContentColor = gymTheme.onSurface,
        textContentColor = gymTheme.onSurface,
        title = { Text("Change Owner PIN / Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = currentPin,
                    onValueChange = { currentPin = it; errorText = null },
                    label = { Text("Current PIN / Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it; errorText = null },
                    label = { Text("New PIN / Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { confirmPin = it; errorText = null },
                    label = { Text("Confirm New PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                errorText?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = CoralPulse)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when (val check = pinStore.verifyPin(currentPin)) {
                        is PinVerifyResult.LockedOut ->
                            errorText = "Locked out. Try again in ${check.remainingSeconds}s."
                        is PinVerifyResult.Wrong ->
                            errorText = "Current PIN is wrong (${check.attemptsRemaining} left)."
                        is PinVerifyResult.Success -> {
                            val trimmed = newPin.trim()
                            when {
                                trimmed.length < OwnerPinStore.MIN_PIN_LENGTH ->
                                    errorText = "Use at least ${OwnerPinStore.MIN_PIN_LENGTH} characters."
                                trimmed != confirmPin.trim() ->
                                    errorText = "Confirmation does not match."
                                else -> {
                                    pinStore.setPin(trimmed)
                                    onPinUpdated()
                                }
                            }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary)
            ) {
                Text("Update PIN")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun formatHour(hour: Int): String {
    val suffix = if (hour >= 12) "PM" else "AM"
    val h = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return "$h $suffix"
}

private fun formatTime(epochMs: Long): String {
    if (epochMs <= 0L) return "just now"
    return SimpleDateFormat("MMM d, h:mm a", Locale.US).format(Date(epochMs))
}
