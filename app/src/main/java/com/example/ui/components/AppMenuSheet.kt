package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Widgets
import androidx.credentials.CredentialManager
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.annotation.ExperimentalCoilApi
import coil.imageLoader
import com.example.BuildConfig
import com.example.R
import com.example.data.AppUpdateUiState
import com.example.data.GymThemeCatalog
import com.example.data.GymThemeManager
import com.example.data.IntroVideoManager
import com.example.data.OwnerTelemetryRepository
import com.example.data.UserProfile
import com.example.data.WearSyncStatus
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.FrostedSurface
import com.example.ui.theme.FrostedWhite
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronOutline
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.LocalGymTheme
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

object CacheManager {
    fun computeCacheSizeBytes(context: Context): Long {
        var total = 0L
        try {
            total += dirSize(context.cacheDir)
            context.externalCacheDir?.let { total += dirSize(it) }
        } catch (_: Exception) {
            // Safe fallback on restricted storage
        }
        return total
    }

    private fun dirSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        var sum = 0L
        dir.listFiles()?.forEach { child ->
            sum += dirSize(child)
        }
        return sum
    }

    @OptIn(ExperimentalCoilApi::class)
    fun clearAppCache(context: Context): Long {
        val before = computeCacheSizeBytes(context)
        try {
            context.imageLoader.memoryCache?.clear()
            context.imageLoader.diskCache?.clear()
        } catch (_: Exception) {
            // Coil cache clear is best-effort
        }
        try {
            deleteChildren(context.cacheDir)
            deleteChildren(context.externalCacheDir)
        } catch (_: Exception) {
            // Safe fallback if a file is locked by the system
        }
        val after = computeCacheSizeBytes(context)
        return (before - after).coerceAtLeast(0L)
    }

    private fun deleteChildren(dir: File?) {
        if (dir == null || !dir.exists()) return
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) {
                child.deleteRecursively()
            } else {
                child.delete()
            }
        }
    }

    fun formatBytes(bytes: Long): String = when {
        bytes >= 1024L * 1024L -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
        bytes >= 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        else -> "$bytes B"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppMenuSheet(
    appUpdateState: AppUpdateUiState,
    profile: UserProfile? = null,
    wearSyncStatus: WearSyncStatus = WearSyncStatus(),
    selectedWatchBrand: String = "Wear OS",
    onCheckForUpgrade: () -> Unit,
    onOpenUpgradePage: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenWatchHub: () -> Unit,
    onExportCsv: () -> Unit,
    onCacheCleared: (String) -> Unit,
    onGoHome: () -> Unit = {},
    onPreviewOpeningVideo: () -> Unit = {},
    onOpenGymThemes: () -> Unit = {},
    onOpenIconPacks: () -> Unit = {},
    onOpenPhoneWidgets: () -> Unit = {},
    onOpenSecretOwnerMenu: () -> Unit = {},
    onAccountSwitched: () -> Unit = {},
    onSignedOut: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val gymTheme = LocalGymTheme.current
    val activeThemeId by GymThemeManager.observe(context).collectAsStateWithLifecycle()
    val isVerifiedOwner = remember(profile?.userId) {
        OwnerTelemetryRepository(context).isVerifiedOwnerSignedIn()
    }
    var switchingAccount by remember { mutableStateOf(false) }
    var accountNotice by remember { mutableStateOf<String?>(null) }
    val activeGoogleUser = remember(profile?.userId, switchingAccount) {
        com.example.data.safeFirebaseAuth(context)?.currentUser
    }
    val googleReady = remember(context) { isGoogleSignInConfigured(context) }

    var cacheBytes by remember { mutableLongStateOf(0L) }
    var clearingCache by remember { mutableStateOf(false) }

    val introVideoSettings by IntroVideoManager.observe(context).collectAsStateWithLifecycle()
    var savingIntroVideo by remember { mutableStateOf(false) }
    var introVideoStatus by remember { mutableStateOf<String?>(null) }
    var customVideoThumb by remember { mutableStateOf<Bitmap?>(null) }

    val pickIntroVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            savingIntroVideo = true
            introVideoStatus = null
            scope.launch {
                val result = IntroVideoManager.saveCustomVideo(context, uri)
                savingIntroVideo = false
                result.onSuccess { saved ->
                    introVideoStatus = "Opening video updated: ${saved.customVideoLabel}"
                    onCacheCleared("Opening app video updated!")
                }.onFailure { err ->
                    introVideoStatus = err.message ?: "Could not use that video."
                }
            }
        }
    }

    LaunchedEffect(introVideoSettings.activeCustomPath) {
        val path = introVideoSettings.activeCustomPath
        customVideoThumb = if (path != null) IntroVideoManager.loadVideoThumbnail(path) else null
    }

    LaunchedEffect(Unit) {
        cacheBytes = withContext(Dispatchers.IO) { CacheManager.computeCacheSizeBytes(context) }
    }

    val hasNewUpdate = appUpdateState is AppUpdateUiState.UpdateAvailable ||
        appUpdateState is AppUpdateUiState.GitHubUpdateAvailable ||
        appUpdateState is AppUpdateUiState.CachedApkReady ||
        (appUpdateState is AppUpdateUiState.ReadyToInstall && !appUpdateState.isPreviewAnimation)
    val upgradeBadgeText = when (appUpdateState) {
        is AppUpdateUiState.CachedApkReady -> "1-Tap Install"
        is AppUpdateUiState.ReadyToInstall -> "Install Now"
        is AppUpdateUiState.GitHubUpdateAvailable -> appUpdateState.tagName
        is AppUpdateUiState.UpdateAvailable -> "Build ${appUpdateState.availableVersionCode}"
        is AppUpdateUiState.Downloading -> "${appUpdateState.progressPercent}%"
        is AppUpdateUiState.Checking -> "Checking"
        else -> "Up to Date"
    }
    val upgradeAccent = when {
        hasNewUpdate -> com.example.ui.theme.GlassEmerald
        appUpdateState is AppUpdateUiState.Downloading -> EmberAmber
        else -> SteelCyan
    }
    val upgradeDetail = when (appUpdateState) {
        is AppUpdateUiState.CachedApkReady -> "${appUpdateState.tagName} is ready in app cache — tap for 1-Tap Install (auto-cleans after install)."
        is AppUpdateUiState.ReadyToInstall -> "New build ready for 1-tap install & restart."
        is AppUpdateUiState.GitHubUpdateAvailable -> "Release ${appUpdateState.tagName} detected."
        is AppUpdateUiState.UpdateAvailable -> "New update Build ${appUpdateState.availableVersionCode} is ready."
        is AppUpdateUiState.Downloading -> "Downloading silently to private cache (${appUpdateState.progressPercent}%)."
        is AppUpdateUiState.UpToDate -> appUpdateState.note
        is AppUpdateUiState.Checking -> "Checking for automatic updates..."
        is AppUpdateUiState.Error -> appUpdateState.message
        else -> "Auto-checks and downloads to private cache for 1-Tap Install with automatic cleanup."
    }

    val defaultSectionOrder = remember {
        listOf("home", "updates", "themes", "account", "video", "device", "cache", "utilities")
    }
    val sectionLabels = remember {
        mapOf(
            "home" to "Quick Home Access",
            "updates" to "Software Update",
            "themes" to "Gym Themes",
            "account" to "Google Account",
            "video" to "Opening Video & Backdrop",
            "device" to "Profile & Device Info",
            "cache" to "Storage & Cache",
            "utilities" to "What's New & Exports"
        )
    }
    val orderPrefs = remember(context) {
        context.applicationContext.getSharedPreferences("jimku_settings_order_prefs", Context.MODE_PRIVATE)
    }
    var sectionOrder by remember {
        val migrated = orderPrefs.getBoolean("updates_second_default_v1", false)
        val themesMigrated = orderPrefs.getBoolean("themes_third_default_v1", false)
        val raw = orderPrefs.getString("section_order", null)
        val parsed = raw?.split(",")?.filter { it in defaultSectionOrder }.orEmpty()
        val initial = if (!migrated || !themesMigrated) {
            val base = if (parsed.isEmpty()) defaultSectionOrder else (parsed + defaultSectionOrder.filterNot { it in parsed }).distinct()
            val reordered = base.filterNot { it == "updates" || it == "themes" }.toMutableList().apply {
                add(1.coerceAtMost(size), "updates")
                add(2.coerceAtMost(size), "themes")
            }
            orderPrefs.edit()
                .putString("section_order", reordered.joinToString(","))
                .putBoolean("updates_second_default_v1", true)
                .putBoolean("themes_third_default_v1", true)
                .apply()
            reordered
        } else {
            (parsed + defaultSectionOrder.filterNot { it in parsed }).distinct()
        }
        mutableStateOf(initial)
    }
    var editOrderMode by remember { mutableStateOf(false) }

    fun updateOrder(next: List<String>) {
        sectionOrder = next
        orderPrefs.edit().putString("section_order", next.joinToString(",")).apply()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = IronObsidian
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Jimku Polam v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { editOrderMode = !editOrderMode },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("settings_edit_order_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = if (editOrderMode) "Done reordering" else "Edit section order",
                            tint = if (editOrderMode) com.example.ui.theme.GlassBlue else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (editOrderMode) "Done" else "Edit",
                            color = if (editOrderMode) com.example.ui.theme.GlassBlue else Color.White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                    GlassPillTag(
                        text = "v${BuildConfig.VERSION_NAME}",
                        containerColor = com.example.ui.theme.GlassPearl,
                        contentColor = com.example.ui.theme.OnGlassPearl
                    )
                }
            }

            if (editOrderMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(com.example.ui.theme.GlassBlue.copy(alpha = 0.14f))
                        .border(1.dp, com.example.ui.theme.GlassBlue.copy(alpha = 0.40f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Use arrows to move sections up or down",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { updateOrder(defaultSectionOrder) },
                        modifier = Modifier.testTag("settings_reset_order_btn")
                    ) {
                        Text("Reset", color = com.example.ui.theme.GlassBlue, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            sectionOrder.forEachIndexed { sectionIndex, sectionKey ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (editOrderMode) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x3625303A))
                                .border(1.dp, com.example.ui.theme.FrostedBorder, RoundedCornerShape(12.dp))
                                .padding(start = 12.dp, end = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${sectionIndex + 1}. ${sectionLabels[sectionKey] ?: sectionKey}",
                                style = MaterialTheme.typography.labelMedium,
                                color = com.example.ui.theme.GlassBlue,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    enabled = sectionIndex > 0,
                                    onClick = {
                                        val mutable = sectionOrder.toMutableList()
                                        val item = mutable.removeAt(sectionIndex)
                                        mutable.add(sectionIndex - 1, item)
                                        updateOrder(mutable)
                                    },
                                    modifier = Modifier.testTag("settings_move_up_$sectionKey")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowUp,
                                        contentDescription = "Move ${sectionLabels[sectionKey]} up",
                                        tint = if (sectionIndex > 0) Color.White else Color.White.copy(alpha = 0.25f)
                                    )
                                }
                                IconButton(
                                    enabled = sectionIndex < sectionOrder.lastIndex,
                                    onClick = {
                                        val mutable = sectionOrder.toMutableList()
                                        val item = mutable.removeAt(sectionIndex)
                                        mutable.add(sectionIndex + 1, item)
                                        updateOrder(mutable)
                                    },
                                    modifier = Modifier.testTag("settings_move_down_$sectionKey")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Move ${sectionLabels[sectionKey]} down",
                                        tint = if (sectionIndex < sectionOrder.lastIndex) Color.White else Color.White.copy(alpha = 0.25f)
                                    )
                                }
                            }
                        }
                    }
                    when (sectionKey) {
                        "home" -> {
            // ---- Quick Home Page Access ----
            Button(
                onClick = {
                    onDismiss()
                    onGoHome()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonVolt,
                    contentColor = OnNeonVolt
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_go_home_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = "Open Home page",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "OPEN HOME PAGE",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
                        }
                        "account" -> {
            // ---- Google Account Switcher ----
            IronCard(borderColor = SteelCyan.copy(alpha = 0.4f)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountCircle,
                            contentDescription = "Google account",
                            tint = NeonVolt,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GOOGLE ACCOUNT",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonVolt,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activeGoogleUser?.displayName?.takeIf { it.isNotBlank() }
                                    ?: profile?.displayName
                                    ?: if (activeGoogleUser != null) "Connected" else "Guest Mode (Local only)",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activeGoogleUser?.email?.takeIf { it.isNotBlank() }
                                    ?: "Choose a Google account to sync workouts & PRs",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    accountNotice?.let { notice ->
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.bodySmall,
                            color = CoralPulse
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (googleReady) {
                            Button(
                                onClick = {
                                    if (!switchingAccount) {
                                        switchingAccount = true
                                        accountNotice = null
                                        switchGoogleAccount(
                                            context = context,
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onAccountSwitched = {
                                                switchingAccount = false
                                                onDismiss()
                                                onAccountSwitched()
                                                onCacheCleared("Switched Google account")
                                            },
                                            onCancelled = {
                                                switchingAccount = false
                                            },
                                            onError = { err ->
                                                switchingAccount = false
                                                accountNotice = err
                                            }
                                        )
                                    }
                                },
                                enabled = !switchingAccount,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SteelCyan,
                                    contentColor = IronObsidian
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("menu_switch_google_account_btn")
                            ) {
                                if (switchingAccount) {
                                    CircularProgressIndicator(
                                        color = IronObsidian,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapHoriz,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (activeGoogleUser != null) "SWITCH" else "CONNECT",
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                signOutUser(credentialManager, scope, onSignedOut)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("menu_sign_out_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = CoralPulse,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (activeGoogleUser != null) "SIGN OUT" else "ACCOUNTS",
                                color = CoralPulse,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
                        }
                        "video" -> {
            // ---- Opening App Video Customization (Zero-Permission Photo Picker) ----
            IronCard(borderColor = SteelCyan.copy(alpha = 0.45f)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Rounded.VideoLibrary,
                                contentDescription = "Opening app video settings",
                                tint = SteelCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "OPENING VIDEO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SteelCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Custom Opening App Video",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background((if (introVideoSettings.hasCustomVideo) NeonVolt else SteelCyan).copy(alpha = 0.16f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (introVideoSettings.hasCustomVideo) "CUSTOM" else "DEFAULT",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (introVideoSettings.hasCustomVideo) NeonVolt else SteelCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(86.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(IronObsidian)
                                .border(1.dp, SteelCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            val bmp = customVideoThumb
                            if (introVideoSettings.hasCustomVideo && bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Custom opening video preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.ex_poster_anime_intro),
                                    contentDescription = "Default opening video preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (introVideoSettings.hasCustomVideo) introVideoSettings.customVideoLabel else "Default Jimku Gym Video",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2
                            )
                            Text(
                                text = if (introVideoSettings.hasCustomVideo) {
                                    val sizeLabel = IntroVideoManager.formatBytes(introVideoSettings.customVideoSizeBytes)
                                    val durLabel = IntroVideoManager.formatDuration(introVideoSettings.customVideoDurationMs)
                                    listOfNotNull(sizeLabel, durLabel.takeIf { it.isNotEmpty() }).joinToString(" • ")
                                } else {
                                    "Pick any video from your gallery (up to 250 MB) to personalize the app opening."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // ---- Frosted-glass Background Video Loop Control ----
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(FrostedSurface)
                            .border(1.dp, FrostedBorder, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = "Background video loop",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = FrostedWhite,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (introVideoSettings.backgroundVideoLoopEnabled) {
                                        "Playing behind app screens. Stop to use your Gym Theme studio backdrop."
                                    } else {
                                        "Paused — showing ${gymTheme.name} studio backdrop."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FrostedWhite.copy(alpha = 0.72f)
                                )
                            }
                            Switch(
                                checked = introVideoSettings.backgroundVideoLoopEnabled,
                                onCheckedChange = { enabled ->
                                    IntroVideoManager.setBackgroundVideoLoopEnabled(context, enabled)
                                    introVideoStatus = if (enabled) {
                                        "Background video loop resumed."
                                    } else {
                                        "Background video loop stopped — frosted glass background active."
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = IronObsidian,
                                    checkedTrackColor = FrostedWhite,
                                    uncheckedThumbColor = FrostedWhite.copy(alpha = 0.85f),
                                    uncheckedTrackColor = IronObsidian.copy(alpha = 0.65f),
                                    uncheckedBorderColor = FrostedBorder
                                ),
                                modifier = Modifier.testTag("settings_bg_video_loop_toggle")
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (introVideoSettings.backgroundVideoLoopEnabled) {
                                        IronObsidian.copy(alpha = 0.55f)
                                    } else {
                                        FrostedWhite.copy(alpha = 0.16f)
                                    }
                                )
                                .border(1.dp, FrostedBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    val next = !introVideoSettings.backgroundVideoLoopEnabled
                                    IntroVideoManager.setBackgroundVideoLoopEnabled(context, next)
                                    introVideoStatus = if (next) {
                                        "Background video loop resumed."
                                    } else {
                                        "Background video loop stopped — frosted glass background active."
                                    }
                                    onCacheCleared(
                                        if (next) "Background video loop resumed"
                                        else "Background video loop stopped"
                                    )
                                }
                                .padding(horizontal = 14.dp)
                                .testTag("settings_stop_bg_video_loop_btn"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (introVideoSettings.backgroundVideoLoopEnabled) {
                                    Icons.Rounded.StopCircle
                                } else {
                                    Icons.Rounded.PlayCircle
                                },
                                contentDescription = if (introVideoSettings.backgroundVideoLoopEnabled) {
                                    "Stop app background video loop"
                                } else {
                                    "Resume app background video loop"
                                },
                                tint = FrostedWhite,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (introVideoSettings.backgroundVideoLoopEnabled) {
                                    "STOP VIDEO LOOP"
                                } else {
                                    "RESUME VIDEO LOOP"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = FrostedWhite
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Also use as background loop",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (introVideoSettings.backgroundVideoLoopEnabled) Color.White else Color.White.copy(alpha = 0.5f)
                            )
                            Text(
                                text = "Replaces the looping video behind Home and app screens",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                    alpha = if (introVideoSettings.backgroundVideoLoopEnabled) 1f else 0.5f
                                )
                            )
                        }
                        Switch(
                            checked = introVideoSettings.useCustomForBackdrop,
                            enabled = introVideoSettings.backgroundVideoLoopEnabled,
                            onCheckedChange = { IntroVideoManager.setUseCustomForBackdrop(context, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OnNeonVolt,
                                checkedTrackColor = NeonVolt
                            ),
                            modifier = Modifier.testTag("settings_intro_video_backdrop_toggle")
                        )
                    }

                    if (introVideoStatus != null) {
                        Text(
                            text = introVideoStatus.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonVolt
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                pickIntroVideoLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            enabled = !savingIntroVideo,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SteelCyan,
                                contentColor = IronObsidian
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_change_intro_video_btn")
                        ) {
                            if (savingIntroVideo) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = IronObsidian
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("SAVING...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("CHANGE VIDEO", fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onPreviewOpeningVideo()
                            },
                            enabled = !savingIntroVideo,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("settings_preview_intro_video_btn")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Preview opening video", tint = NeonVolt, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PREVIEW", color = NeonVolt, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (introVideoSettings.hasCustomVideo) {
                        OutlinedButton(
                            onClick = {
                                IntroVideoManager.resetToDefault(context)
                                introVideoStatus = "Restored default Jimku Polam opening video."
                                onCacheCleared("Default opening video restored")
                            },
                            enabled = !savingIntroVideo,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_reset_intro_video_btn")
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = "Reset opening video to default", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("RESET TO DEFAULT VIDEO", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
                        }
                        "device" -> {
            // ---- Connected User & Device Details ----
            ConnectedUserInfoCard(profile = profile)
            Spacer(Modifier.height(8.dp))
            ConnectedDeviceDetailsCard()
                        }
                        "updates" -> {
            // ---- Separate App Upgrade & Update Check Section ----
            IronCard(borderColor = upgradeAccent.copy(alpha = if (hasNewUpdate) 0.75f else 0.4f)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = "App Upgrade",
                                tint = upgradeAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Software Update",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = upgradeAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Check & Install Updates",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(upgradeAccent.copy(alpha = 0.18f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = upgradeBadgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = upgradeAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = upgradeDetail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onCheckForUpgrade,
                            enabled = appUpdateState !is AppUpdateUiState.Checking,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = upgradeAccent,
                                contentColor = OnNeonVolt
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("menu_check_upgrade_btn")
                        ) {
                            if (appUpdateState is AppUpdateUiState.Checking) {
                                CircularProgressIndicator(
                                    color = OnNeonVolt,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text("CHECK NOW", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenUpgradePage()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("menu_open_upgrade_page_btn")
                        ) {
                            Text(
                                if (hasNewUpdate) "UPGRADE" else "UPDATE HUB",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
                        }
                        "themes" -> {
            // ---- Gym Themes Section ----
            IronCard(borderColor = gymTheme.primary.copy(alpha = 0.45f)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = "Gym Themes",
                                tint = gymTheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "GYM THEMES",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = gymTheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = gymTheme.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                        }
                        GlassPillTag(
                            text = "Active",
                            containerColor = gymTheme.primary,
                            contentColor = gymTheme.onPrimary
                        )
                    }

                    Text(
                        text = gymTheme.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GymThemeCatalog.themes.forEach { spec ->
                            val isSelected = spec.id == activeThemeId
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) spec.primary.copy(alpha = 0.18f) else Color.Transparent)
                                    .clickable {
                                        GymThemeManager.setTheme(context, spec.id)
                                        onCacheCleared("Theme changed to ${spec.name}")
                                    }
                                    .testTag("settings_theme_swatch_${spec.id.wireName}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(androidx.compose.foundation.shape.CircleShape)
                                        .background(spec.primary)
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) Color.White else FrostedBorder,
                                            shape = androidx.compose.foundation.shape.CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "${spec.name} selected",
                                            tint = spec.onPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenGymThemes()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_open_all_themes_btn")
                        ) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = gymTheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("THEMES (${GymThemeCatalog.themes.size})", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenIconPacks()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_open_icon_packs_btn")
                        ) {
                            Icon(Icons.Rounded.Widgets, contentDescription = null, tint = SteelCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("ICON PACKS", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
                        }
                        "cache" -> {
            // ---- Clear Cache Section ----
            IronCard(borderColor = IronOutline) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Rounded.CleaningServices,
                                contentDescription = "Clear cache",
                                tint = CoralPulse,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "STORAGE & CACHE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CoralPulse,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Clear Temporary Cache",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                        }
                        Text(
                            text = CacheManager.formatBytes(cacheBytes),
                            style = MaterialTheme.typography.labelLarge,
                            color = SteelCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Frees cached images and temporary files. Your workouts, PRs, meals, vault photos, and sign-in stay completely safe.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        onClick = {
                            if (!clearingCache) {
                                clearingCache = true
                                scope.launch {
                                    val freed = withContext(Dispatchers.IO) { CacheManager.clearAppCache(context) }
                                    val remaining = withContext(Dispatchers.IO) { CacheManager.computeCacheSizeBytes(context) }
                                    cacheBytes = remaining
                                    clearingCache = false
                                    val msg = if (freed > 0L) {
                                        "Cleared ${CacheManager.formatBytes(freed)} of app cache"
                                    } else {
                                        "Cache is already clean"
                                    }
                                    onCacheCleared(msg)
                                }
                            }
                        },
                        enabled = !clearingCache,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("menu_clear_cache_btn")
                    ) {
                        if (clearingCache) {
                            CircularProgressIndicator(
                                color = CoralPulse,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("CLEARING...", color = CoralPulse, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CleaningServices,
                                contentDescription = null,
                                tint = CoralPulse,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("CLEAR CACHE (${CacheManager.formatBytes(cacheBytes)})", color = CoralPulse, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
                        }
                        "utilities" -> {
            // ---- Quick App Utilities ----
            IronCard(borderColor = IronOutline) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isVerifiedOwner) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clickable {
                                    onDismiss()
                                    onOpenSecretOwnerMenu()
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("menu_owner_admin_console_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = gymTheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Owner Admin Console", style = MaterialTheme.typography.bodyLarge, color = gymTheme.primary, fontWeight = FontWeight.Bold)
                                Text(
                                    "Delete created or unused groups, moderate posts & users",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(IronSurfaceHigh))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable {
                                onDismiss()
                                onOpenPhoneWidgets()
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("menu_phone_widgets_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, tint = CoralPulse, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Phone Widgets (Nothing OS)", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                            Text(
                                "Add home widget for daily, weekly, challenge, HR & steps",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(IronSurfaceHigh))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable {
                                onDismiss()
                                onOpenDiagnostics()
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("menu_app_diagnostics_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = NeonVolt, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("What's New & Previous Updates", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                            Text(
                                "See latest features and release history",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(IronSurfaceHigh))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable {
                                onDismiss()
                                onExportCsv()
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("menu_export_csv_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = NeonVolt, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Export Workouts & Macros (CSV)", style = MaterialTheme.typography.bodyLarge, color = Color.White, modifier = Modifier.weight(1f))
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(IronSurfaceHigh))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Jimku Polam v${BuildConfig.VERSION_NAME} • Build ${BuildConfig.VERSION_CODE}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
        }
    }
}
