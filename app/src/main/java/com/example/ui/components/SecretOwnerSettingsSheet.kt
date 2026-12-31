package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Watch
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
import com.example.data.LocalActivityEntry
import com.example.data.OWNER_ADMIN_EMAIL
import com.example.data.OwnerPinStore
import com.example.data.OwnerTelemetryRepository
import com.example.data.PinVerifyResult
import com.example.data.ReminderScheduler
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronOutline
import com.example.ui.theme.IronSurface
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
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
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val pinStore = remember(context) { OwnerPinStore(context) }
    val telemetryRepo = remember(context) { OwnerTelemetryRepository(context) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var pinIsConfigured by remember { mutableStateOf(pinStore.isPinSet()) }
    var unlocked by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = IronSurface,
        contentColor = Color.White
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
                            .background(NeonVolt.copy(alpha = 0.16f))
                            .border(1.dp, NeonVolt.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Lock,
                            contentDescription = "Owner console icon",
                            tint = NeonVolt,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (unlocked) "OWNER DEVELOPER CONSOLE" else "OWNER ACCESS GATE",
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonVolt,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (unlocked) {
                                "Jimku Polam v${BuildConfig.VERSION_NAME} • Protected Controls"
                            } else if (!pinIsConfigured) {
                                "First-run setup • Create your private PIN/password"
                            } else {
                                "3-tap logo unlock • Salted verification active"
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
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var showPin by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    IronCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Key, contentDescription = null, tint = SteelCyan, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Set Owner PIN / Password",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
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
                colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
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
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = EmberAmber, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Enter Owner PIN / Password",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
            }
            Text(
                text = "Access is protected with a salted hash check and automatic 30-second cooldown after ${OwnerPinStore.MAX_FAILED_ATTEMPTS} failed tries.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt),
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
    onChangePin: () -> Unit,
    onLockMenu: () -> Unit
) {
    val context = LocalContext.current
    val snapshot by AppUsageTracker.snapshot.collectAsStateWithLifecycle()
    val isVerifiedOwner = remember { telemetryRepo.isVerifiedOwnerSignedIn() }
    val signedInEmail = remember { telemetryRepo.currentSignedInEmail() }

    var cloudUsers by remember { mutableStateOf<List<AppUsageTelemetryDoc>>(emptyList()) }
    var loadingUsers by remember { mutableStateOf(false) }
    var cloudError by remember { mutableStateOf<String?>(null) }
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

    LaunchedEffect(Unit) {
        AppUsageTracker.loadSnapshot(context)
        if (isVerifiedOwner) loadCloudUsers()
    }

    val connectedCount = if (isVerifiedOwner && cloudUsers.isNotEmpty()) cloudUsers.size else 1

    // ---- KPI Summary Grid ----
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OwnerKpiTile("Connected", "$connectedCount", Icons.Rounded.Group, NeonVolt, Modifier.weight(1f))
        OwnerKpiTile("Days Used", "${snapshot.daysUsed}", Icons.Rounded.CalendarMonth, SteelCyan, Modifier.weight(1f))
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OwnerKpiTile("App Opens", "${snapshot.totalOpens}", Icons.Rounded.TouchApp, EmberAmber, Modifier.weight(1f))
        OwnerKpiTile("Activities", "${snapshot.recentActivities.size}", Icons.Rounded.Timeline, VioletSleep, Modifier.weight(1f))
    }

    // ---- Who Is Connected ----
    IronCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = NeonVolt, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Who Is Connected", style = MaterialTheme.typography.titleSmall, color = Color.White)
                }
                if (isVerifiedOwner) {
                    IconButton(
                        onClick = { loadCloudUsers() },
                        modifier = Modifier.testTag("owner_refresh_users_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh connected users", tint = SteelCyan)
                    }
                }
            }

            if (isVerifiedOwner) {
                when {
                    loadingUsers -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NeonVolt, strokeWidth = 2.dp)
                            Text("Loading verified cloud athletes...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    cloudError != null -> {
                        Text(cloudError!!, style = MaterialTheme.typography.bodySmall, color = CoralPulse)
                    }
                    cloudUsers.isEmpty() -> {
                        Text(
                            "No cloud telemetry records yet. As signed-in athletes open Jimku Polam, they appear here automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> {
                        cloudUsers.take(15).forEach { user ->
                            ConnectedUserRow(
                                name = user.displayName,
                                subtitle = user.email.ifBlank { user.userId.take(12) },
                                watchBrand = user.watchBrand,
                                daysUsed = user.daysUsed,
                                opens = user.totalOpens,
                                lastActivity = user.lastActivity,
                                lastOpenedMs = user.lastOpenedAtMs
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
                    lastOpenedMs = snapshot.lastOpenedEpochMs
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(SteelCyan.copy(alpha = 0.1f))
                        .border(1.dp, SteelCyan.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Showing this device's usage right now. Sign in with the verified owner Google account ($OWNER_ADMIN_EMAIL) to view all connected users from Firestore.",
                        style = MaterialTheme.typography.labelSmall,
                        color = SteelCyan
                    )
                }
            }
        }
    }

    // ---- Activity Feed ----
    IronCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.FitnessCenter, contentDescription = null, tint = EmberAmber, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Recent Activities Performed", style = MaterialTheme.typography.titleSmall, color = Color.White)
            }
            if (snapshot.recentActivities.isEmpty()) {
                Text(
                    "No activities logged yet on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                snapshot.recentActivities.take(15).forEach { entry ->
                    ActivityEntryRow(entry)
                }
            }
        }
    }

    // ---- Daily Inactivity Motivational Notification ----
    IronCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = NeonVolt, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Daily Inactivity Motivation", style = MaterialTheme.typography.titleSmall, color = Color.White)
                        Text(
                            "Nudges users who haven't opened the app today",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                    colors = SwitchDefaults.colors(checkedThumbColor = OnNeonVolt, checkedTrackColor = NeonVolt),
                    modifier = Modifier.testTag("owner_inactivity_toggle")
                )
            }

            if (snapshot.inactivityAlertsEnabled) {
                val hours = listOf(9, 12, 18, 19, 20, 21)
                Text(
                    text = "Check Time (local):",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                selectedContainerColor = NeonVolt,
                                selectedLabelColor = OnNeonVolt
                            )
                        )
                    }
                }
            }

            notifFeedback?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, color = NeonVolt)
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
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = SteelCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Security Controls", style = MaterialTheme.typography.titleSmall, color = Color.White)
            }
            Text(
                "Protected by salted cryptographic hashing and verified Firestore owner rules. No hardcoded passwords are stored in code.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                    colors = ButtonDefaults.buttonColors(containerColor = IronSurfaceHigh, contentColor = CoralPulse),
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

@Composable
private fun OwnerKpiTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(IronSurfaceHigh)
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    lastOpenedMs: Long
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(IronSurfaceHigh)
            .border(1.dp, IronOutline, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(name, style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Watch, contentDescription = "Watch brand", tint = SteelCyan, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(watchBrand, style = MaterialTheme.typography.labelSmall, color = SteelCyan)
            }
        }
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            text = "$daysUsed day(s) used • $opens open(s) • ${formatTime(lastOpenedMs)}",
            style = MaterialTheme.typography.labelSmall,
            color = NeonVolt
        )
        Text(
            text = lastActivity,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ActivityEntryRow(entry: LocalActivityEntry) {
    val icon = when (entry.category) {
        "WORKOUT", "EXERCISE" -> Icons.Rounded.FitnessCenter
        "PR" -> Icons.Rounded.EmojiEvents
        "CYCLING" -> Icons.Rounded.DirectionsBike
        "MEAL" -> Icons.Rounded.Restaurant
        "WATCH" -> Icons.Rounded.Watch
        else -> Icons.Rounded.TouchApp
    }
    val tint = when (entry.category) {
        "WORKOUT", "EXERCISE" -> NeonVolt
        "PR" -> EmberAmber
        "CYCLING" -> SteelCyan
        "MEAL" -> CoralPulse
        "WATCH" -> VioletSleep
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(IronObsidian.copy(alpha = 0.6f))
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
            Text(entry.detail, style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${entry.category} • ${formatTime(entry.timestampMs)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ChangeOwnerPinDialog(
    pinStore: OwnerPinStore,
    onDismiss: () -> Unit,
    onPinUpdated: () -> Unit
) {
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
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
                colors = ButtonDefaults.buttonColors(containerColor = NeonVolt, contentColor = OnNeonVolt)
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
