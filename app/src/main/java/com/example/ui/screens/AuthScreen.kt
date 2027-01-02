package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.data.IntroVideoManager
import com.example.ui.components.GlassPillTag
import com.example.ui.components.GoogleSignInButton
import com.example.ui.components.IronCard
import com.example.ui.components.ThorThunderAppSymbol
import com.example.ui.components.TripleTapDetector
import com.example.ui.components.isGoogleSignInConfigured
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.FrostedWhite
import com.example.ui.theme.GlassBlue
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassPearl
import com.example.ui.theme.GlassRose
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.LocalGymTheme
import com.example.ui.theme.OnGlassPearl

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onContinueAsGuest: () -> Unit,
    onOpenSecretOwnerMenu: () -> Unit = {},
    onOpenAppUpdates: () -> Unit = {},
    onOpenDiagnostics: () -> Unit = {},
    onTriggerMeaningEasterEgg: () -> Unit = {}
) {
    val context = LocalContext.current
    val gymTheme = LocalGymTheme.current
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val logoTripleTap = remember { TripleTapDetector() }
    val appNameTripleTap = remember { TripleTapDetector() }
    val googleSignInReady = remember(context) { isGoogleSignInConfigured(context) }
    val introSettings by IntroVideoManager.observe(context).collectAsStateWithLifecycle()
    val videoActive = introSettings.backgroundVideoLoopEnabled
    val pillBg = if (videoActive) Color(0x55101822) else gymTheme.cardTint
    val pillBorder = if (videoActive) FrostedBorder else gymTheme.cardBorderTint
    val pillFg = if (videoActive) Color.White else gymTheme.onSurface

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Brand Header (Utility pills + App Icon & Motto anchored at the top)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top glass utility pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(pillBg)
                            .border(1.dp, pillBorder, RoundedCornerShape(50))
                            .clickable {
                                IntroVideoManager.setBackgroundVideoLoopEnabled(
                                    context,
                                    !introSettings.backgroundVideoLoopEnabled
                                )
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                            .testTag("auth_toggle_bg_video_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (videoActive) {
                                Icons.Rounded.Videocam
                            } else {
                                Icons.Rounded.VideocamOff
                            },
                            contentDescription = if (videoActive) {
                                "Switch off background video"
                            } else {
                                "Switch on background video"
                            },
                            tint = pillFg,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (videoActive) "Video On" else "Video Off",
                            style = MaterialTheme.typography.labelSmall,
                            color = pillFg
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(pillBg)
                                .border(1.dp, pillBorder, RoundedCornerShape(50))
                                .clickable { onOpenDiagnostics() }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                .testTag("auth_open_diagnostics_btn"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Open What's New and previous updates",
                                tint = pillFg,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "What's New",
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
                                .clickable { onOpenAppUpdates() }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                .testTag("auth_open_app_updates_btn"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = "Open App Updates",
                                tint = pillFg,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                color = pillFg
                            )
                        }
                    }
                }

                // Compact top brand & motto header so the background video stays completely clear in the middle
                IronCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (videoActive) Color(0x5A151D27) else gymTheme.cardTint,
                    borderColor = if (videoActive) FrostedBorder else gymTheme.cardBorderTint
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ThorThunderAppSymbol(
                            iconSize = 54.dp,
                            auraSize = 70.dp,
                            compactMode = true,
                            onClick = {
                                if (logoTripleTap.onTap()) {
                                    onOpenSecretOwnerMenu()
                                }
                            },
                            modifier = Modifier.testTag("auth_gym_logo_secret_trigger")
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Jimku Polam",
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (videoActive) Color.White else gymTheme.onSurface,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                                    ) {
                                        if (appNameTripleTap.onTap()) {
                                            onTriggerMeaningEasterEgg()
                                        }
                                    }
                                    .testTag("auth_app_name_easter_egg_trigger")
                            )
                            Text(
                                text = "Focused strength tracking, HD form guidance & macro logging in one calm workspace.",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (videoActive) Color.White.copy(alpha = 0.88f) else gymTheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Open center stage so the looping background video runs cleanly undisturbed
            Spacer(modifier = Modifier.weight(1f))

            // Bottom Sign-In Actions
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                errorMessage?.let { msg ->
                    val sha1Line = Regex("([0-9A-Fa-f]{2}:){19}[0-9A-Fa-f]{2}").find(msg)?.value
                    IronCard(
                        borderColor = GlassRose.copy(alpha = 0.65f),
                        containerColor = GlassRose.copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (videoActive) Color.White else gymTheme.onSurface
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
                                    Text(
                                        text = "Copy SHA-1",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = pillFg
                                    )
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
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = onContinueAsGuest,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, pillBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (videoActive) Color(0x30101822) else gymTheme.cardTint,
                            contentColor = pillFg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("guest_login_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonOutline,
                            contentDescription = null,
                            tint = pillFg,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Continue as Guest",
                            style = MaterialTheme.typography.titleMedium,
                            color = pillFg
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    val footColor = if (videoActive) Color.White.copy(alpha = 0.78f) else gymTheme.onSurfaceVariant
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = footColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Select any Google account to sync across devices.",
                            style = MaterialTheme.typography.labelSmall,
                            color = footColor
                        )
                    }
                } else {
                    Button(
                        onClick = onContinueAsGuest,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = gymTheme.primary,
                            contentColor = gymTheme.onPrimary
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
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    val footColor = if (videoActive) Color.White.copy(alpha = 0.78f) else gymTheme.onSurfaceVariant
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = footColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Offline mode active — workouts, macros, and PRs save locally.",
                            style = MaterialTheme.typography.labelSmall,
                            color = footColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
