package com.example.ui.screens

import android.Manifest
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.Challenge
import com.example.data.ChallengeActivityEvent
import com.example.data.ChallengeCompletion
import com.example.data.ChallengeParticipant
import com.example.data.ChallengeTask
import com.example.data.Exercise
import com.example.data.FeedPost
import com.example.data.FocusArea
import com.example.data.HealthDailyLog
import com.example.data.LocalPhotoVault
import com.example.data.MealLog
import com.example.data.PersonalRecord
import com.example.data.ProgressPhotoMeta
import com.example.data.ReminderScheduler
import com.example.data.ReportExporter
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.AppUpdateUiState
import com.example.data.UserProfile
import com.example.data.WorkoutLog
import com.example.data.WorkoutRoutine
import com.example.ui.components.CacheManager
import com.example.ui.components.ConnectedDeviceDetailsCard
import com.example.ui.components.ConnectedUserInfoCard
import com.example.ui.components.EditChallengeDialog
import com.example.ui.components.ExerciseMiniSample
import com.example.ui.components.ExerciseSampleDialog
import com.example.ui.components.GlassPillTag
import com.example.ui.components.GroupChallengeDetailSheet
import com.example.ui.components.IronCard
import com.example.ui.components.sampleExerciseForFocus
import com.example.ui.components.signOutUser
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.GlassAmber
import com.example.ui.theme.GlassBlue
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassPearl
import com.example.ui.theme.OnGlassPearl
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.LocalGymTheme
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.SteelCyan
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

@Composable
fun CommunityVaultScreen(
    initialTab: Int = 0,
    profile: UserProfile?,
    feedPosts: List<FeedPost>,
    challenges: List<Challenge>,
    photos: List<ProgressPhotoMeta>,
    workouts: List<WorkoutLog>,
    routines: List<WorkoutRoutine> = emptyList(),
    prs: List<PersonalRecord>,
    healthLogs: List<HealthDailyLog>,
    meals: List<MealLog>,
    onCreatePost: (String, FocusArea, String) -> Unit,
    onToggleLike: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onCreateChallenge: (String, String, String, FocusArea, Int, List<String>) -> Unit,
    onJoinChallenge: (challengeId: String, groupName: String, tasksLeft: Long) -> Unit,
    onUpdateChallenge: (challengeId: String, title: String, description: String, targetLabel: String, focusArea: FocusArea, durationDays: Int) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteChallenge: (String) -> Unit = {},
    selectedChallengeId: String? = null,
    challengeParticipants: List<ChallengeParticipant> = emptyList(),
    challengeTasks: List<ChallengeTask> = emptyList(),
    challengeCompletions: List<ChallengeCompletion> = emptyList(),
    challengeEvents: List<ChallengeActivityEvent> = emptyList(),
    onSelectChallenge: (String?) -> Unit = {},
    onStartGroupTrain: (Challenge, List<ChallengeTask>) -> Unit = { _, _ -> },
    onToggleChallengeTask: (challengeId: String, groupName: String, task: ChallengeTask, markDone: Boolean) -> Unit = { _, _, _, _ -> },
    onSendTestGroupReminder: (Challenge) -> Unit = {},
    onAddProgressPhoto: (String, String, Double, Int) -> Unit,
    onUnlockProCoffee: () -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onOpenWatchHub: () -> Unit = {},
    appUpdateState: AppUpdateUiState = AppUpdateUiState.Idle,
    onOpenAppUpdates: () -> Unit = {},
    onOpenDiagnostics: () -> Unit = {},
    onAccountSwitched: () -> Unit = {},
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val gymTheme = LocalGymTheme.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUid = com.example.data.safeFirebaseAuth(context)?.currentUser?.uid
    val isVerifiedOwner = remember(currentUid) {
        com.example.data.OwnerTelemetryRepository(context).isVerifiedOwnerSignedIn()
    }
    var selectedTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }
    var showCreatePost by remember { mutableStateOf(false) }
    var showCreateChallenge by remember { mutableStateOf(false) }
    var shareChallengeDraft by remember { mutableStateOf<ShareChallengeInfo?>(null) }
    var challengeToEdit by remember { mutableStateOf<Challenge?>(null) }
    var challengeToDelete by remember { mutableStateOf<Challenge?>(null) }
    var sampleExercise by remember { mutableStateOf<Exercise?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderScheduler.scheduleDaily(context, (profile?.reminderHour ?: 7L).toInt(), (profile?.reminderMinute ?: 30L).toInt())
            onToggleReminder(true)
        }
    }

    val vaultPhotoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = "vault_${UUID.randomUUID()}.enc"
            val saved = LocalPhotoVault.saveEncryptedPhoto(context, uri, fileName)
            if (saved) {
                val dayNum = photos.size + 1
                val latestWeight = healthLogs.firstOrNull()?.weightKg ?: 75.0
                onAddProgressPhoto(fileName, "Day $dayNum Check-In", latestWeight, dayNum)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Community & Vault",
                style = MaterialTheme.typography.headlineLarge,
                color = gymTheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = gymTheme.primary
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Feed") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Challenges") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Vault & Pro") })
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (feedPosts.isEmpty()) {
                            item {
                                IronCard {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(26.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = EmberAmber, modifier = Modifier.size(38.dp))
                                        Spacer(Modifier.height(8.dp))
                                        Text("No sessions shared yet", style = MaterialTheme.typography.titleLarge, color = gymTheme.onSurface)
                                        Text("Complete a workout or tap + to share your session.", style = MaterialTheme.typography.bodyMedium, color = gymTheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                        items(feedPosts, key = { it.id }) { post ->
                            val postSample = remember(post.focusArea) {
                                sampleExerciseForFocus(FocusArea.fromWire(post.focusArea))
                            }
                            IronCard(borderColor = gymTheme.cardBorderTint) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ExerciseMiniSample(
                                            exercise = postSample,
                                            size = 48.dp,
                                            onClick = { sampleExercise = postSample }
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(post.authorName, style = MaterialTheme.typography.titleMedium, color = gymTheme.primary)
                                            Text(
                                                "${post.routineName} • ${FocusArea.fromWire(post.focusArea).label}",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = gymTheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                        if (post.userId == currentUid || isVerifiedOwner) {
                                            IconButton(onClick = { onDeletePost(post.id) }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Delete post", tint = CoralPulse)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(post.caption, style = MaterialTheme.typography.bodyLarge, color = gymTheme.onSurface)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "${post.setsCompleted} sets  •  ${post.totalVolumeKg.toInt()} kg vol  •  ${post.durationSeconds / 60}m  •  ${post.streakDays}d streak",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = gymTheme.secondary
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onToggleLike(post.id) },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Favorite, contentDescription = "Fist bump", tint = CoralPulse, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("${post.likesCount}")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                ReportExporter.shareWorkoutText(
                                                    context,
                                                    "Jimku Polam Workout",
                                                    "${post.authorName} completed ${post.routineName}: ${post.setsCompleted} sets, ${post.totalVolumeKg.toInt()} kg volume. #JimkuPolam"
                                                )
                                            },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Share, contentDescription = "Share workout", modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Share")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (challenges.isEmpty()) {
                            item {
                                IronCard {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(26.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(Icons.Rounded.Group, contentDescription = null, tint = gymTheme.primary, modifier = Modifier.size(38.dp))
                                        Spacer(Modifier.height(8.dp))
                                        Text("No active group challenges", style = MaterialTheme.typography.titleLarge, color = gymTheme.onSurface)
                                        Text("Tap + to challenge friends on abs, chest, legs, or full body.", style = MaterialTheme.typography.bodyMedium, color = gymTheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                        items(challenges, key = { it.id }) { ch ->
                            val chSample = remember(ch.focusArea) {
                                sampleExerciseForFocus(FocusArea.fromWire(ch.focusArea))
                            }
                            val startMs = ch.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                            val elapsedDays = ((System.currentTimeMillis() - startMs).coerceAtLeast(0L) / 86_400_000L)
                            val daysLeft = (ch.durationDays - elapsedDays).coerceAtLeast(0L)
                            IronCard(borderColor = gymTheme.cardBorderTint) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectChallenge(ch.id) }
                                        .padding(16.dp)
                                        .testTag("challenge_card_${ch.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ExerciseMiniSample(
                                            exercise = chSample,
                                            size = 48.dp,
                                            onClick = { sampleExercise = chSample }
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "${FocusArea.fromWire(ch.focusArea).label.uppercase()} • $daysLeft DAYS LEFT",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = gymTheme.secondary
                                            )
                                            Text(ch.title, style = MaterialTheme.typography.titleLarge, color = gymTheme.onSurface)
                                        }
                                        if (ch.userId == currentUid || (currentUid == null && ch.userId == "guest") || isVerifiedOwner) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = { challengeToEdit = ch },
                                                    modifier = Modifier.testTag("challenge_edit_btn_${ch.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Edit,
                                                        contentDescription = "Edit group ${ch.title}",
                                                        tint = gymTheme.primary
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { challengeToDelete = ch },
                                                    modifier = Modifier.testTag("challenge_delete_btn_${ch.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Delete,
                                                        contentDescription = "Delete group ${ch.title}",
                                                        tint = CoralPulse
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(ch.description, style = MaterialTheme.typography.bodyMedium, color = gymTheme.onSurfaceVariant)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "${ch.participantsCount} members • Goal: ${ch.targetLabel} • Tap to track activities",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = gymTheme.primary
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                shareChallengeDraft = ShareChallengeInfo(
                                                    id = ch.id,
                                                    title = ch.title,
                                                    description = ch.description,
                                                    targetLabel = ch.targetLabel,
                                                    focusLabel = FocusArea.fromWire(ch.focusArea).label,
                                                    durationDays = ch.durationDays.toInt()
                                                )
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("challenge_share_btn_${ch.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Share,
                                                contentDescription = "Share challenge invite link",
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text("Share")
                                        }
                                        Button(
                                            onClick = { onSelectChallenge(ch.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("challenge_open_btn_${ch.id}")
                                        ) {
                                            Text("OPEN GROUP")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val pro = profile?.proUnlocked == true
                    val reminderOn = profile?.reminderEnabled == true
                    val latestHr = healthLogs.firstOrNull()?.heartRateBpm ?: 68L

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 40.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // ---- Connected User & Device Details ----
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                ConnectedUserInfoCard(profile = profile)
                                ConnectedDeviceDetailsCard()
                            }
                        }

                        // ---- Encrypted Day-1 Progress Photo Vault ----
                        item {
                            IronCard(borderColor = gymTheme.cardBorderTint) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Column {
                                            Text("DAY-1 PROGRESS VAULT", style = MaterialTheme.typography.labelSmall, color = gymTheme.primary)
                                            Text("AES-256-GCM Device Encrypted", style = MaterialTheme.typography.titleLarge, color = gymTheme.onSurface)
                                        }
                                        Icon(Icons.Rounded.Lock, contentDescription = "Encrypted vault", tint = gymTheme.primary)
                                    }
                                    if (photos.size >= 2) {
                                        BeforeAfterSlider(
                                            firstFile = photos.first().localFileName,
                                            latestFile = photos.last().localFileName,
                                            firstLabel = photos.first().label,
                                            latestLabel = photos.last().label
                                        )
                                    } else if (photos.size == 1) {
                                        val bmp = remember(photos.first().localFileName) {
                                            LocalPhotoVault.loadDecryptedBytes(context, photos.first().localFileName)
                                                ?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
                                        }
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = photos.first().label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(180.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            if (pro || photos.size < 2) {
                                                vaultPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("add_vault_photo_btn")
                                    ) {
                                        Icon(Icons.Rounded.PhotoCamera, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text(if (pro || photos.size < 2) "ADD PROGRESS PHOTO (${photos.size})" else "UNLOCK PRO FOR MORE PHOTOS")
                                    }
                                }
                            }
                        }

                        // ---- Buy Me a Coffee Pro Support Card ----
                        item {
                            IronCard(borderColor = EmberAmber.copy(alpha = 0.45f)) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Coffee, contentDescription = null, tint = EmberAmber)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            if (pro) "Jimku Polam Pro Active" else "Support Development (Pro)",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = EmberAmber
                                        )
                                    }
                                    Text(
                                        if (pro) "Thank you for supporting development. Unlimited Day-1 vault slots and trainer reports are unlocked locally."
                                        else "Unlock unlimited encrypted Day-1 progress photo storage and trainer reports. (Local preview unlock — Play Billing not attached.)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = gymTheme.onSurfaceVariant
                                    )
                                    if (!pro) {
                                        Button(
                                            onClick = onUnlockProCoffee,
                                            colors = ButtonDefaults.buttonColors(containerColor = EmberAmber, contentColor = IronObsidian),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("UNLOCK PRO PREVIEW", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }
                            }
                        }

                        // ---- Export Reports ----
                        item {
                            IronCard {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("EXPORT & TRAINER REPORTS", style = MaterialTheme.typography.labelSmall, color = gymTheme.secondary)
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                        OutlinedButton(
                                            onClick = {
                                                ReportExporter.shareCsvAndReport(
                                                    context, profile?.displayName ?: "Athlete", workouts, prs, healthLogs, meals, asTrainerSummary = false
                                                )
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Export CSV")
                                        }
                                        Button(
                                            onClick = {
                                                ReportExporter.shareCsvAndReport(
                                                    context, profile?.displayName ?: "Athlete", workouts, prs, healthLogs, meals, asTrainerSummary = true
                                                )
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Text("Trainer Report")
                                        }
                                    }
                                }
                            }
                        }

                        // ---- Daily Push Reminders ----
                        item {
                            IronCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = gymTheme.primary)
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text("Daily Workout Reminder", style = MaterialTheme.typography.titleMedium, color = gymTheme.onSurface)
                                            Text("Scheduled locally at %02d:%02d".format(profile?.reminderHour ?: 7, profile?.reminderMinute ?: 30), style = MaterialTheme.typography.bodyMedium, color = gymTheme.onSurfaceVariant)
                                        }
                                    }
                                    Switch(
                                        checked = reminderOn,
                                        onCheckedChange = { enable ->
                                            if (enable) {
                                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                } else {
                                                    ReminderScheduler.scheduleDaily(context, (profile?.reminderHour ?: 7L).toInt(), (profile?.reminderMinute ?: 30L).toInt())
                                                    onToggleReminder(true)
                                                }
                                            } else {
                                                ReminderScheduler.cancel(context)
                                                onToggleReminder(false)
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        // ---- (Watch Hub removed as requested) ----

                        // ---- (App Updates moved under Settings hood as requested) ----

                        // ---- What's New & Previous Updates ----
                        item {
                            IronCard(borderColor = gymTheme.cardBorderTint) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenDiagnostics() }
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SystemUpdate,
                                            contentDescription = "What's New and previous updates",
                                            tint = gymTheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("RELEASE NOTES", style = MaterialTheme.typography.labelSmall, color = gymTheme.primary)
                                            Text("What's New & Previous Updates", style = MaterialTheme.typography.titleMedium, color = gymTheme.onSurface)
                                        }
                                    }
                                    Text(
                                        text = "View highlights from the latest release and browse changes from earlier versions of Jimku Polam.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = gymTheme.onSurfaceVariant
                                    )
                                        Button(
                                            onClick = onOpenDiagnostics,
                                            colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("settings_open_diagnostics_btn")
                                        ) {
                                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                "View What's New",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                        }
                                }
                            }
                        }

                        // ---- Clear Temporary Cache ----
                        item {
                            var cacheBytes by remember { mutableLongStateOf(0L) }
                            var clearingCache by remember { mutableStateOf(false) }
                            var cacheNotice by remember { mutableStateOf<String?>(null) }
                            LaunchedEffect(Unit) {
                                cacheBytes = withContext(Dispatchers.IO) {
                                    CacheManager.computeCacheSizeBytes(context)
                                }
                            }
                            IronCard(borderColor = CoralPulse.copy(alpha = 0.35f)) {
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
                                                Text("STORAGE & CACHE", style = MaterialTheme.typography.labelSmall, color = CoralPulse)
                                                Text("Clear Temporary Cache", style = MaterialTheme.typography.titleMedium, color = gymTheme.onSurface)
                                            }
                                        }
                                        Text(
                                            text = CacheManager.formatBytes(cacheBytes),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = gymTheme.secondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = cacheNotice ?: "Removes cached images and temp files. Your workouts, PRs, meals, vault photos, and sign-in stay safe.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (cacheNotice != null) GlassEmerald else gymTheme.onSurfaceVariant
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
                                                    cacheNotice = if (freed > 0L) {
                                                        "Cleared ${CacheManager.formatBytes(freed)} of app cache."
                                                    } else {
                                                        "Cache is already clean."
                                                    }
                                                }
                                            }
                                        },
                                        enabled = !clearingCache,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("settings_clear_cache_btn")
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
                                            Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = CoralPulse, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                "CLEAR CACHE (${CacheManager.formatBytes(cacheBytes)})",
                                                color = CoralPulse,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // ---- Encryption & Compliance Notice ----
                        item {
                            IronCard {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("SECURITY & PRIVACY", style = MaterialTheme.typography.labelSmall, color = gymTheme.primary)
                                    Text(
                                        "Cloud records are isolated per Google account in Firestore with TLS transit encryption and local offline caching. Progress photos are encrypted at rest on device with Android Keystore AES-256-GCM. Note: Full HIPAA compliance for clinical records requires a formal Business Associate Agreement (BAA) and is not certified in this standalone app.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = gymTheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // ---- Google Account & Sign Out ----
                        item {
                            val activeUser = remember(profile?.userId) {
                                com.example.data.safeFirebaseAuth(context)?.currentUser
                            }
                            val googleReady = remember(context) {
                                com.example.ui.components.isGoogleSignInConfigured(context)
                            }
                            var switching by remember { mutableStateOf(false) }
                            var switchError by remember { mutableStateOf<String?>(null) }

                            IronCard(borderColor = gymTheme.cardBorderTint) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("GOOGLE ACCOUNT", style = MaterialTheme.typography.labelSmall, color = gymTheme.primary)
                                    Text(
                                        text = activeUser?.email?.takeIf { it.isNotBlank() }
                                            ?: "Guest Mode (Local only)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = gymTheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    switchError?.let { err ->
                                        Text(
                                            text = err,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CoralPulse
                                        )
                                    }
                                    if (googleReady) {
                                        Button(
                                            onClick = {
                                                if (!switching) {
                                                    switching = true
                                                    switchError = null
                                                    com.example.ui.components.switchGoogleAccount(
                                                        context = context,
                                                        credentialManager = credentialManager,
                                                        scope = scope,
                                                        onAccountSwitched = {
                                                            switching = false
                                                            onAccountSwitched()
                                                        },
                                                        onCancelled = { switching = false },
                                                        onError = { err ->
                                                            switching = false
                                                            switchError = err
                                                        }
                                                    )
                                                }
                                            },
                                            enabled = !switching,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = gymTheme.primary,
                                                contentColor = gymTheme.onPrimary
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("settings_switch_google_account_btn")
                                        ) {
                                            if (switching) {
                                                CircularProgressIndicator(
                                                    color = gymTheme.onPrimary,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            } else {
                                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    if (activeUser != null) "SWITCH GOOGLE ACCOUNT" else "CONNECT GOOGLE ACCOUNT",
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { signOutUser(credentialManager, scope, onSignedOut) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("sign_out_btn")
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CoralPulse)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = when {
                                                profile?.userId == "guest" && !googleReady ->
                                                    "RETURN TO WELCOME SCREEN"
                                                profile?.userId == "guest" -> "EXIT GUEST MODE / SIGN IN"
                                                else -> "SIGN OUT"
                                            },
                                            color = CoralPulse
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedTab == 0 || selectedTab == 1) {
            FloatingActionButton(
                onClick = { if (selectedTab == 0) showCreatePost = true else showCreateChallenge = true },
                containerColor = gymTheme.primary,
                contentColor = gymTheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = if (selectedTab == 0) "New post" else "New challenge")
            }
        }
    }

    if (showCreatePost) {
        CreatePostDialog(
            onDismiss = { showCreatePost = false },
            onSave = { routine, area, caption ->
                onCreatePost(routine, area, caption)
                showCreatePost = false
            }
        )
    }

    if (showCreateChallenge) {
        CreateChallengeDialog(
            customRoutines = routines,
            onDismiss = { showCreateChallenge = false },
            onSave = { title, desc, target, area, days, exerciseIds ->
                onCreateChallenge(title, desc, target, area, days, exerciseIds)
                showCreateChallenge = false
                val slug = title.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').take(28)
                shareChallengeDraft = ShareChallengeInfo(
                    id = slug.ifBlank { "group-${System.currentTimeMillis()}" },
                    title = title,
                    description = desc,
                    targetLabel = target,
                    focusLabel = area.label,
                    durationDays = days
                )
            }
        )
    }

    shareChallengeDraft?.let { draft ->
        ChallengeShareDialog(
            info = draft,
            onDismiss = { shareChallengeDraft = null }
        )
    }

    val activeChallenge = remember(selectedChallengeId, challenges) {
        selectedChallengeId?.let { id -> challenges.firstOrNull { it.id == id } }
    }
    if (activeChallenge != null) {
        GroupChallengeDetailSheet(
            challenge = activeChallenge,
            currentUid = currentUid ?: (profile?.userId ?: "guest"),
            participants = challengeParticipants,
            tasks = challengeTasks,
            completions = challengeCompletions,
            events = challengeEvents,
            onJoin = {
                onJoinChallenge(activeChallenge.id, activeChallenge.title, challengeTasks.size.toLong())
            },
            onShare = {
                shareChallengeDraft = ShareChallengeInfo(
                    id = activeChallenge.id,
                    title = activeChallenge.title,
                    description = activeChallenge.description,
                    targetLabel = activeChallenge.targetLabel,
                    focusLabel = FocusArea.fromWire(activeChallenge.focusArea).label,
                    durationDays = activeChallenge.durationDays.toInt()
                )
            },
            onStartInTrain = {
                onStartGroupTrain(activeChallenge, challengeTasks)
            },
            onToggleTask = { task, markDone ->
                onToggleChallengeTask(activeChallenge.id, activeChallenge.title, task, markDone)
            },
            onSendTestReminder = { onSendTestGroupReminder(activeChallenge) },
            isOwner = isVerifiedOwner,
            onEditGroup = { title, desc, target, area, days ->
                onUpdateChallenge(activeChallenge.id, title, desc, target, area, days)
            },
            onDismiss = { onSelectChallenge(null) }
        )
    }

    challengeToEdit?.let { target ->
        EditChallengeDialog(
            initialTitle = target.title,
            initialDescription = target.description,
            initialTargetLabel = target.targetLabel,
            initialFocusArea = FocusArea.fromWire(target.focusArea),
            initialDurationDays = target.durationDays.toInt().coerceIn(1, 365),
            onDismiss = { challengeToEdit = null },
            onSave = { title, desc, goal, area, days ->
                val id = target.id
                challengeToEdit = null
                onUpdateChallenge(id, title, desc, goal, area, days)
            }
        )
    }

    challengeToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { challengeToDelete = null },
            containerColor = gymTheme.surface,
            title = { Text("Delete Group?", color = gymTheme.onSurface) },
            text = {
                Text(
                    text = "Delete \"${target.title}\" and all its group activities permanently?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = gymTheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = target.id
                        challengeToDelete = null
                        onDeleteChallenge(id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPulse, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_delete_challenge_btn")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { challengeToDelete = null }) { Text("Cancel") }
            }
        )
    }

    sampleExercise?.let { ex ->
        ExerciseSampleDialog(
            exercise = ex,
            onDismiss = { sampleExercise = null }
        )
    }
}

private data class ShareChallengeInfo(
    val id: String,
    val title: String,
    val description: String,
    val targetLabel: String,
    val focusLabel: String,
    val durationDays: Int
) {
    val joinCode: String
        get() = "JIMKU-${id.uppercase().take(12)}"

    fun apkDownloadPageUrl(repo: String): String {
        val cleanRepo = repo.trim().ifBlank { "kishore1101981/Jimku" }
        return "https://github.com/$cleanRepo/releases/latest"
    }

    fun formattedInviteMessage(repo: String): String =
        "Join my Jimku Polam Group Challenge!\n\n" +
            "Challenge: $title\n" +
            "Focus: $focusLabel • $durationDays days\n" +
            "Goal: $targetLabel\n" +
            "Join Code: $joinCode\n" +
            (if (description.isNotBlank()) "$description\n\n" else "\n") +
            "Download Jimku Polam APK (free):\n${apkDownloadPageUrl(repo)}\n\n" +
            "Install the app, open Community → Group Challenges, and join \"$title\"."
}

private fun shareAppApkWithInvite(
    context: android.content.Context,
    info: ShareChallengeInfo,
    repo: String
): Boolean {
    return try {
        val exportDir = java.io.File(context.cacheDir, "exports").apply { mkdirs() }
        val apkName = "jimku-polam-v${com.example.BuildConfig.VERSION_NAME}.apk"
        val destFile = java.io.File(exportDir, apkName)
        java.io.File(context.applicationInfo.sourceDir).copyTo(destFile, overwrite = true)
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            destFile
        )
        val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            putExtra(android.content.Intent.EXTRA_SUBJECT, "Jimku Polam Challenge: ${info.title}")
            putExtra(android.content.Intent.EXTRA_TEXT, info.formattedInviteMessage(repo))
            clipData = android.content.ClipData.newUri(context.contentResolver, apkName, uri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            android.content.Intent.createChooser(sendIntent, "Send APK & Challenge Invite")
        )
        true
    } catch (_: Exception) {
        false
    }
}

@Composable
private fun ChallengeShareDialog(
    info: ShareChallengeInfo,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val gymTheme = LocalGymTheme.current
    val effectiveRepo = remember(context) {
        com.example.data.GitHubReleaseChecker.resolveEffectiveRepo(context)
            .ifBlank { "kishore1101981/Jimku" }
    }
    val apkLink = remember(effectiveRepo, info.id) { info.apkDownloadPageUrl(effectiveRepo) }
    val inviteText = remember(effectiveRepo, info.id) { info.formattedInviteMessage(effectiveRepo) }
    var copied by remember { mutableStateOf(false) }
    var apkShareError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = gymTheme.surface,
        title = { Text("Share Challenge & App", color = gymTheme.onSurface) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = info.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = gymTheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${info.focusLabel} • ${info.durationDays} days • Target: ${info.targetLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GlassEmerald
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(gymTheme.surfaceHigh)
                        .border(1.dp, gymTheme.cardBorderTint, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Join Code: ${info.joinCode}",
                            style = MaterialTheme.typography.labelMedium,
                            color = gymTheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "APK Download: $apkLink",
                            style = MaterialTheme.typography.bodySmall,
                            color = gymTheme.primary
                        )
                    }
                }
                if (copied) {
                    Text(
                        text = "Invite message & APK link copied.",
                        style = MaterialTheme.typography.labelSmall,
                        color = GlassEmerald
                    )
                }
                if (apkShareError) {
                    Text(
                        text = "Could not attach the APK file directly. Use Share Link below instead.",
                        style = MaterialTheme.typography.labelSmall,
                        color = GlassAmber
                    )
                }
                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                        cm?.setPrimaryClip(android.content.ClipData.newPlainText("Challenge Invite & APK Link", inviteText))
                        copied = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("challenge_copy_link_btn")
                ) {
                    Text("Copy Invite & APK Link", fontWeight = FontWeight.SemiBold, color = gymTheme.onSurface)
                }
                OutlinedButton(
                    onClick = {
                        val ok = shareAppApkWithInvite(context, info, effectiveRepo)
                        apkShareError = !ok
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("challenge_share_apk_btn")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp), tint = GlassEmerald)
                    Spacer(Modifier.width(6.dp))
                    Text("Send App APK + Invite", fontWeight = FontWeight.SemiBold, color = GlassEmerald)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_SUBJECT, "Join my Jimku Polam Challenge: ${info.title}")
                        putExtra(android.content.Intent.EXTRA_TEXT, inviteText)
                    }
                    runCatching {
                        context.startActivity(
                            android.content.Intent.createChooser(sendIntent, "Share Challenge & APK Link")
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("challenge_share_via_apps_btn")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share Link", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = gymTheme.onSurfaceVariant) }
        }
    )
}

@Composable
private fun BeforeAfterSlider(
    firstFile: String,
    latestFile: String,
    firstLabel: String,
    latestLabel: String
) {
    val context = LocalContext.current
    val firstBmp = remember(firstFile) {
        LocalPhotoVault.loadDecryptedBytes(context, firstFile)?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
    }
    val latestBmp = remember(latestFile) {
        LocalPhotoVault.loadDecryptedBytes(context, latestFile)?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
    }
    var fraction by remember { mutableFloatStateOf(0.5f) }

    if (firstBmp != null && latestBmp != null) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(14.dp))
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, dragAmount ->
                        change.consume()
                        fraction = (fraction + dragAmount / size.width.toFloat()).coerceIn(0.05f, 0.95f)
                    }
                }
        ) {
            Image(latestBmp.asImageBitmap(), latestLabel, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Image(
                firstBmp.asImageBitmap(),
                firstLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        val splitX = size.width * fraction
                        clipRect(right = splitX) {
                            this@drawWithContent.drawContent()
                        }
                        drawLine(
                            color = NeonVolt,
                            start = androidx.compose.ui.geometry.Offset(splitX, 0f),
                            end = androidx.compose.ui.geometry.Offset(splitX, size.height),
                            strokeWidth = 2.5.dp.toPx()
                        )
                    }
            )
            Text(firstLabel, style = MaterialTheme.typography.labelSmall, color = NeonVolt, modifier = Modifier.align(Alignment.BottomStart).background(IronObsidian.copy(0.75f)).padding(6.dp))
            Text(latestLabel, style = MaterialTheme.typography.labelSmall, color = SteelCyan, modifier = Modifier.align(Alignment.BottomEnd).background(IronObsidian.copy(0.75f)).padding(6.dp))
        }
    }
}

@Composable
private fun CreatePostDialog(
    onDismiss: () -> Unit,
    onSave: (String, FocusArea, String) -> Unit
) {
    val gymTheme = LocalGymTheme.current
    var routine by remember { mutableStateOf("") }
    var caption by remember { mutableStateOf("") }
    var area by remember { mutableStateOf(FocusArea.FULL_BODY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = gymTheme.surface,
        titleContentColor = gymTheme.onSurface,
        textContentColor = gymTheme.onSurface,
        title = { Text("Share Workout to Feed") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(routine, { routine = it }, label = { Text("Workout / Routine Name") }, singleLine = true)
                OutlinedTextField(caption, { caption = it }, label = { Text("Caption") }, maxLines = 3)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FocusArea.entries.forEach { a ->
                        FilterChip(selected = area == a, onClick = { area = a }, label = { Text(a.label) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (routine.isNotBlank()) onSave(routine, area, caption) },
                colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary)
            ) { Text("Post") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private data class TrainRoutineChoice(
    val id: String,
    val name: String,
    val focusArea: FocusArea,
    val exerciseIds: List<String>
)

@Composable
private fun CreateChallengeDialog(
    customRoutines: List<WorkoutRoutine>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, FocusArea, Int, List<String>) -> Unit
) {
    val gymTheme = LocalGymTheme.current
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("20 workouts") }
    var days by remember { mutableStateOf("30") }
    var area by remember { mutableStateOf(FocusArea.FULL_BODY) }

    val routineChoices = remember(customRoutines, area) {
        val all = customRoutines.map {
            TrainRoutineChoice(it.id, it.name, FocusArea.fromWire(it.focusArea), it.exerciseIds)
        } + com.example.data.ExerciseCatalog.starterRoutines.map {
            TrainRoutineChoice(it.id, it.name, it.focusArea, it.exerciseIds)
        }
        all.sortedByDescending { it.focusArea == area }
    }
    var selectedRoutineId by remember(area) {
        mutableStateOf(routineChoices.firstOrNull()?.id ?: "")
    }
    val chosenRoutine = routineChoices.firstOrNull { it.id == selectedRoutineId } ?: routineChoices.firstOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = gymTheme.surface,
        titleContentColor = gymTheme.onSurface,
        textContentColor = gymTheme.onSurface,
        title = { Text("Launch Group Challenge") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Challenge Title") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, maxLines = 2)
                OutlinedTextField(target, { target = it }, label = { Text("Goal (e.g., Complete Train Plan)") }, singleLine = true)
                OutlinedTextField(days, { days = it }, label = { Text("Duration (days)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                Text("Focus Area:", style = MaterialTheme.typography.labelSmall, color = gymTheme.secondary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FocusArea.entries.forEach { a ->
                        FilterChip(selected = area == a, onClick = { area = a }, label = { Text(a.label) })
                    }
                }
                Text("Connect Train Routine (Group Activities):", style = MaterialTheme.typography.labelSmall, color = gymTheme.primary)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    routineChoices.forEach { rt ->
                        FilterChip(
                            selected = chosenRoutine?.id == rt.id,
                            onClick = { selectedRoutineId = rt.id },
                            label = { Text(rt.name) }
                        )
                    }
                }
                if (chosenRoutine != null) {
                    val names = chosenRoutine.exerciseIds.mapNotNull { com.example.data.ExerciseCatalog.byId(it)?.name }
                    Text(
                        text = "Exercises (${names.size}): ${names.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = gymTheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().length >= 3 && desc.trim().length >= 3) {
                        onSave(
                            title,
                            desc,
                            target,
                            area,
                            days.toIntOrNull() ?: 30,
                            chosenRoutine?.exerciseIds.orEmpty()
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = gymTheme.primary, contentColor = gymTheme.onPrimary),
                modifier = Modifier.height(48.dp)
            ) { Text("Launch") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
