package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MotionPhotosAuto
import androidx.compose.material.icons.rounded.MotionPhotosOff
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.components.ExerciseCoverWall
import com.example.ui.components.ExerciseFlowPreviewPill
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.IronCard
import com.example.ui.components.JimkuOrangeBrandBadge
import com.example.ui.components.PerspectiveExerciseOption
import com.example.ui.components.TripleTapDetector
import com.example.ui.components.isGoogleSignInConfigured
import com.example.ui.theme.GlassRose
import com.example.ui.theme.TangerineAccent

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onContinueAsGuest: () -> Unit,
    isWallRevealed: Boolean = true,
    onOpenSecretOwnerMenu: () -> Unit = {},
    onOpenAppUpdates: () -> Unit = {},
    onOpenDiagnostics: () -> Unit = {},
    onTriggerMeaningEasterEgg: () -> Unit = {},
    onReplayIntro: () -> Unit = {}
) {
    val context = LocalContext.current
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var wallMotionEnabled by remember { mutableStateOf(true) }
    var selectedExercise by remember { mutableStateOf<PerspectiveExerciseOption?>(null) }
    val logoTripleTap = remember { TripleTapDetector() }
    val appNameTripleTap = remember { TripleTapDetector() }
    val googleSignInReady = remember(context) { isGoogleSignInConfigured(context) }

    val pillBg = Color(0x99121212)
    val pillBorder = Color.White.copy(alpha = 0.20f)
    val pillFg = Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Pure black full-screen perspective highway of 18 interactive exercise option cards
        ExerciseCoverWall(
            modifier = Modifier.fillMaxSize(),
            isRevealed = isWallRevealed,
            scrollingEnabled = wallMotionEnabled,
            onExerciseSelected = { option -> selectedExercise = option }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Subtle top-corner utility pills inside status bar safe area
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(pillBg)
                            .border(1.dp, pillBorder, RoundedCornerShape(50))
                            .clickable { wallMotionEnabled = !wallMotionEnabled }
                            .padding(horizontal = 11.dp, vertical = 7.dp)
                            .testTag("auth_toggle_bg_video_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (wallMotionEnabled) Icons.Rounded.MotionPhotosAuto else Icons.Rounded.MotionPhotosOff,
                            contentDescription = if (wallMotionEnabled) "Pause background scroll" else "Resume background scroll",
                            tint = if (wallMotionEnabled) TangerineAccent else pillFg,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (wallMotionEnabled) "Motion" else "Paused",
                            style = MaterialTheme.typography.labelSmall,
                            color = pillFg
                        )
                    }
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(pillBg)
                            .border(1.dp, pillBorder, RoundedCornerShape(50))
                            .clickable { onReplayIntro() }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                            .testTag("auth_replay_intro_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = "Replay opening animation",
                            tint = pillFg,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(pillBg)
                            .border(1.dp, pillBorder, RoundedCornerShape(50))
                            .clickable { onOpenDiagnostics() }
                            .padding(horizontal = 11.dp, vertical = 7.dp)
                            .testTag("auth_open_diagnostics_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Open What's New",
                            tint = pillFg,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(text = "New", style = MaterialTheme.typography.labelSmall, color = pillFg)
                    }
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(pillBg)
                            .border(1.dp, pillBorder, RoundedCornerShape(50))
                            .clickable { onOpenAppUpdates() }
                            .padding(horizontal = 11.dp, vertical = 7.dp)
                            .testTag("auth_open_app_updates_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = "Open App Updates",
                            tint = pillFg,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(text = "v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelSmall, color = pillFg)
                    }
                }
            }

            // Open center-top stage letting the perspective exercise cards pour down cleanly
            Spacer(modifier = Modifier.weight(1f))

            // Centered Rounded-Square App Icon Badge + Welcome Copy + Pure White/Charcoal CTA Stack
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(
                    visible = selectedExercise != null,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(150))
                ) {
                    selectedExercise?.let { option ->
                        Column {
                            ExerciseFlowPreviewPill(
                                option = option,
                                ctaLabel = "Explore",
                                onAction = onContinueAsGuest,
                                onDismiss = { selectedExercise = null }
                            )
                            Spacer(Modifier.height(14.dp))
                        }
                    }
                }

                // Orange-to-red rounded-square app badge matching the shrinking splash landing slot
                JimkuOrangeBrandBadge(
                    size = 74.dp,
                    cornerRadius = 18.dp,
                    modifier = Modifier
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            if (logoTripleTap.onTap()) {
                                onOpenSecretOwnerMenu()
                            }
                        }
                        .testTag("auth_gym_logo_secret_trigger")
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    text = "Welcome to Jimku Polam.",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            if (appNameTripleTap.onTap()) {
                                onTriggerMeaningEasterEgg()
                            }
                        }
                        .testTag("auth_app_name_easter_egg_trigger")
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Discover workouts you'll love, auto-log meals with AI, and make every training session count.",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = Color(0xFFB3B3B3),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(Modifier.height(22.dp))

                errorMessage?.let { msg ->
                    val sha1Line = Regex("([0-9A-Fa-f]{2}:){19}[0-9A-Fa-f]{2}").find(msg)?.value
                    IronCard(
                        borderColor = GlassRose.copy(alpha = 0.65f),
                        containerColor = GlassRose.copy(alpha = 0.18f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                            if (sha1Line != null) {
                                OutlinedButton(
                                    onClick = {
                                        val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                        cm?.setPrimaryClip(android.content.ClipData.newPlainText("App Signing SHA-1", sha1Line))
                                        errorMessage = "Copied SHA-1: $sha1Line\nPaste this in Firebase Console → Project Settings → Your Android app, then retry."
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, pillBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("auth_copy_sha1_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy app signing SHA-1 fingerprint",
                                        tint = pillFg,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(text = "Copy SHA-1", style = MaterialTheme.typography.labelLarge, color = pillFg)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                if (googleSignInReady) {
                    GoogleSignInButton(
                        onAuthSuccess = {
                            errorMessage = null
                            onAuthSuccess()
                        },
                        onAuthError = { msg -> errorMessage = msg },
                        containerColor = Color.White,
                        contentColor = Color.Black,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))

                    Button(
                        onClick = onContinueAsGuest,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF262626),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("guest_login_button")
                    ) {
                        Text(
                            text = "Continue as guest",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                    }
                } else {
                    Button(
                        onClick = onContinueAsGuest,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("guest_login_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FitnessCenter,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Continue to Jimku Polam",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
