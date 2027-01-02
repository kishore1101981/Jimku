package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.theme.CoralPulse
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.FrostedSurface
import com.example.ui.theme.FrostedWhite
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronOutline
import com.example.ui.theme.IronSurfaceContainer
import com.example.ui.theme.IronSurfaceHigh
import com.example.ui.theme.LocalGymTheme
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

// ---- Auth Helpers (Credential Manager + One Option Per Request) ----

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun resolveDefaultWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId == 0) return null
    return try {
        context.getString(resId).takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

fun isGoogleSignInConfigured(context: Context): Boolean =
    resolveDefaultWebClientId(context) != null && com.example.data.isFirebaseReady(context)

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    val auth = com.example.data.safeFirebaseAuth(context) ?: run {
        onUnauthenticated()
        return
    }
    if (auth.currentUser != null) {
        onAuthSuccess()
    } else {
        onUnauthenticated()
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
    forceAccountPicker: Boolean = true
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to open Google Sign-In from this screen. Please restart the app and try again.")
        return
    }
    val clientId = resolveDefaultWebClientId(context)
    val auth = com.example.data.safeFirebaseAuth(context)
    if (clientId == null || auth == null) {
        Log.w("Auth", "Google Sign-In unavailable in this APK build (missing google-services.json resource).")
        onAuthError("Google Sign-In isn't configured in this build. Use Guest mode or install the latest release.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    scope.launch {
        try {
            if (forceAccountPicker) {
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (_: Exception) {
                    // Best-effort clear so Play Services displays the account chooser
                }
            }
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val result = auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                if (result.user != null || auth.currentUser != null) {
                    onAuthSuccess()
                } else {
                    onAuthError("Google account verified, but sign-in did not complete. Please try again.")
                }
            } else {
                onAuthError("Could not verify that Google account. Please try again.")
            }
        } catch (e: GetCredentialCancellationException) {
            val rawMsg = e.message.orEmpty()
            val lower = rawMsg.lowercase()
            Log.w("Auth", "Google Sign-In flow cancelled or failed: $rawMsg", e)
            val isPlayError = lower.contains("reauth") ||
                lower.contains("developer") ||
                lower.contains("console") ||
                lower.contains("config") ||
                lower.contains("blocked") ||
                lower.contains("failed") ||
                lower.contains("16:") ||
                lower.contains("10:") ||
                lower.contains("28436")
            if (isPlayError) {
                try {
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (_: Exception) {
                    // Best-effort clear of stale Play Services session
                }
                val sha1 = com.example.data.AppDiagnostics.readSigningSha1(context)
                onAuthError(
                    "Google Sign-In failed ($rawMsg).\n" +
                        "Installed APK SHA-1: $sha1\n" +
                        "Add this SHA-1 in Firebase Console → Project Settings → Your Android app, then retry."
                )
            } else {
                onAuthCancelled()
            }
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google credentials found: ${e.message}", e)
            onAuthError("No Google account found on this device. Add a Google account in Settings or continue as Guest.")
        } catch (e: GetCredentialException) {
            val detail = e.message?.take(120).orEmpty()
            Log.e("Auth", "Credential Manager error: $detail", e)
            onAuthError(
                if (detail.isNotBlank()) "Google Sign-In failed: $detail"
                else "Google Sign-In couldn't complete. Please try again or continue as Guest."
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val detail = e.message?.take(120).orEmpty()
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(
                if (detail.isNotBlank()) "Google Sign-In error: $detail"
                else "Google Sign-In couldn't complete. Please ensure a Google account is added on this device and try again."
            )
        }
    }
}

fun switchGoogleAccount(
    context: Context,
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onAccountSwitched: () -> Unit,
    onCancelled: () -> Unit = {},
    onError: (String) -> Unit
) {
    val activity = context.findActivity() ?: run {
        onError("Unable to open Google account picker from this screen.")
        return
    }
    val clientId = resolveDefaultWebClientId(context)
    val auth = com.example.data.safeFirebaseAuth(context)
    if (clientId == null || auth == null) {
        onError("Google Sign-In isn't configured in this build.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    scope.launch {
        try {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (_: Exception) {
                // Best-effort clear so the full account chooser is shown
            }
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val result = auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                if (result.user != null || auth.currentUser != null) {
                    onAccountSwitched()
                } else {
                    onError("Could not finish switching Google account. Please try again.")
                }
            } else {
                onError("Could not verify the selected Google account.")
            }
        } catch (e: GetCredentialCancellationException) {
            val rawMsg = e.message.orEmpty()
            val lower = rawMsg.lowercase()
            val isPlayError = lower.contains("reauth") ||
                lower.contains("developer") ||
                lower.contains("console") ||
                lower.contains("config") ||
                lower.contains("blocked") ||
                lower.contains("failed") ||
                lower.contains("16:") ||
                lower.contains("10:") ||
                lower.contains("28436")
            if (isPlayError) {
                val sha1 = com.example.data.AppDiagnostics.readSigningSha1(context)
                onError(
                    "Google Sign-In failed ($rawMsg).\n" +
                        "Installed APK SHA-1: $sha1\n" +
                        "Add this SHA-1 in Firebase Console → Project Settings → Your Android app, then retry."
                )
            } else {
                onCancelled()
            }
        } catch (e: NoCredentialException) {
            onError("No Google accounts found on this device. Add one in Android Settings first.")
        } catch (e: GetCredentialException) {
            val detail = e.message?.take(120).orEmpty()
            onError(if (detail.isNotBlank()) "Could not switch account: $detail" else "Could not switch Google account.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val detail = e.message?.take(120).orEmpty()
            onError(if (detail.isNotBlank()) "Account switch error: $detail" else "Could not switch Google account.")
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                try {
                    Firebase.auth.signOut()
                } catch (_: Exception) {
                    // Firebase not initialized in standalone preview build
                }
                onComplete()
            }
        }
    }
}

@Composable
fun GoogleSignInButton(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }

    val gymTheme = LocalGymTheme.current
    Button(
        onClick = {
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = { isLoading = false }
            )
        },
        enabled = !isLoading,
        colors = ButtonDefaults.buttonColors(
            containerColor = gymTheme.primary,
            contentColor = gymTheme.onPrimary
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .height(54.dp)
            .testTag("google_sign_in_button")
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = gymTheme.onPrimary,
                strokeWidth = 2.5.dp
            )
        } else {
            Text(
                text = "SIGN IN WITH GOOGLE",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

// ---- Reusable Liquid Glass UI Primitives ----

@Composable
fun IronCard(
    modifier: Modifier = Modifier,
    borderColor: Color = FrostedBorder,
    containerColor: Color = Color.Unspecified,
    content: @Composable () -> Unit
) {
    val gymTheme = LocalGymTheme.current
    val resolvedContainer = if (containerColor == Color.Unspecified) gymTheme.cardTint else containerColor
    val resolvedBorder = if (borderColor == FrostedBorder) gymTheme.cardBorderTint else borderColor
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(resolvedContainer)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.18f),
                        Color.White.copy(alpha = 0.08f),
                        Color.White.copy(alpha = 0.03f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.42f),
                        resolvedBorder.copy(alpha = (resolvedBorder.alpha * 0.85f).coerceIn(0.18f, 0.55f)),
                        Color.White.copy(alpha = 0.10f)
                    )
                ),
                shape = shape
            )
    ) {
        content()
    }
}

/**
 * Translucent frosted liquid-glass squircle icon tile with monochrome/tinted vector icon,
 * top-left specular glass border rim, and optional corner notification badge count.
 */
@Composable
fun LiquidGlassSquircleIcon(
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 52.dp,
    iconSize: androidx.compose.ui.unit.Dp = 24.dp,
    cornerRadius: androidx.compose.ui.unit.Dp = 16.dp,
    tint: Color = Color.White,
    accentWash: Color = Color.Transparent,
    badgeCount: Int = 0,
    iconPackOverride: com.example.data.GymIconPackId? = null,
    activeHighlight: Boolean = false
) {
    val activePack = iconPackOverride ?: com.example.data.LocalIconPack.current
    val resolvedShape = when (activePack) {
        com.example.data.GymIconPackId.LIQUID_FROST -> RoundedCornerShape(cornerRadius)
        com.example.data.GymIconPackId.NOTHING_BLACK -> RoundedCornerShape((cornerRadius * 0.92f).coerceAtLeast(8.dp))
        com.example.data.GymIconPackId.COLOR_OS_GLASS -> CircleShape
        com.example.data.GymIconPackId.NOTHING_REDLINE -> CircleShape
    }
    val glyphTint = when (activePack) {
        com.example.data.GymIconPackId.LIQUID_FROST -> tint
        com.example.data.GymIconPackId.NOTHING_BLACK -> Color.White
        com.example.data.GymIconPackId.COLOR_OS_GLASS -> if (activeHighlight) Color(0xFF1D5EFF) else tint
        com.example.data.GymIconPackId.NOTHING_REDLINE -> if (activeHighlight) Color.White else tint
    }

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(resolvedShape)
                .then(
                    when (activePack) {
                        com.example.data.GymIconPackId.LIQUID_FROST -> {
                            Modifier
                                .background(accentWash.copy(alpha = if (accentWash == Color.Transparent) 0f else 0.20f))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.26f),
                                            Color.White.copy(alpha = 0.12f),
                                            Color.White.copy(alpha = 0.06f)
                                        )
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.62f),
                                            Color.White.copy(alpha = 0.24f),
                                            Color.White.copy(alpha = 0.12f)
                                        )
                                    ),
                                    shape = resolvedShape
                                )
                        }
                        com.example.data.GymIconPackId.NOTHING_BLACK -> {
                            Modifier
                                .background(Color(0xFF0E0F12))
                                .border(1.dp, Color.White.copy(alpha = 0.24f), resolvedShape)
                        }
                        com.example.data.GymIconPackId.COLOR_OS_GLASS -> {
                            if (activeHighlight) {
                                Modifier
                                    .background(Color.White.copy(alpha = 0.94f))
                                    .border(1.dp, Color.White, resolvedShape)
                            } else {
                                Modifier
                                    .background(accentWash.copy(alpha = if (accentWash == Color.Transparent) 0f else 0.26f))
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.28f),
                                                Color.White.copy(alpha = 0.12f)
                                            )
                                        )
                                    )
                                    .border(1.dp, Color.White.copy(alpha = 0.44f), resolvedShape)
                            }
                        }
                        com.example.data.GymIconPackId.NOTHING_REDLINE -> {
                            Modifier
                                .background(if (activeHighlight) Color(0xFFD71920) else Color(0xFF141517))
                                .border(
                                    width = 1.2.dp,
                                    color = if (activeHighlight) Color(0xFFD71920) else Color.White.copy(alpha = 0.28f),
                                    shape = resolvedShape
                                )
                        }
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (activePack == com.example.data.GymIconPackId.NOTHING_BLACK) {
                // Signature Nothing Black dotted orbital ring around glyph
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val dots = 16
                    val r = (this.size.minDimension / 2f) - 4.5.dp.toPx()
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    for (i in 0 until dots) {
                        val angle = (2.0 * kotlin.math.PI * i) / dots
                        val dx = center.x + (r * kotlin.math.cos(angle)).toFloat()
                        val dy = center.y + (r * kotlin.math.sin(angle)).toFloat()
                        drawCircle(
                            color = Color.White.copy(alpha = if (i % 2 == 0) 0.72f else 0.28f),
                            radius = 1.15.dp.toPx(),
                            center = Offset(dx, dy)
                        )
                    }
                }
            }
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = glyphTint,
                modifier = Modifier.size(if (activePack == com.example.data.GymIconPackId.NOTHING_BLACK) iconSize * 0.86f else iconSize)
            )
        }
        if (badgeCount > 0) {
            val badgeBg = if (activePack == com.example.data.GymIconPackId.NOTHING_REDLINE || activePack == com.example.data.GymIconPackId.NOTHING_BLACK) {
                Color(0xFFD71920)
            } else {
                Color.White
            }
            val badgeTextColor = if (badgeBg == Color.White) Color(0xFF141820) else Color.White
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(badgeBg)
                    .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 99) "99" else badgeCount.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = badgeTextColor,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Square widget tile adapting cleanly across all Icon Packs (Liquid Frost specular glass,
 * Nothing Black obsidian matrix, ColorOS soft depth glass, and Nothing Redline monochrome).
 */
@Composable
fun LiquidGlassSquareWidget(
    modifier: Modifier = Modifier,
    badgeIcon: ImageVector? = null,
    badgeTint: Color = Color.White,
    accentWash: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    val gymTheme = LocalGymTheme.current
    val activePack = com.example.data.LocalIconPack.current
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .then(
                when (activePack) {
                    com.example.data.GymIconPackId.NOTHING_BLACK,
                    com.example.data.GymIconPackId.NOTHING_REDLINE -> {
                        Modifier
                            .background(Color(0xFF141517))
                            .border(
                                width = 1.dp,
                                color = if (activePack == com.example.data.GymIconPackId.NOTHING_REDLINE) {
                                    Color(0x66D71920)
                                } else {
                                    Color.White.copy(alpha = 0.22f)
                                },
                                shape = shape
                            )
                    }
                    com.example.data.GymIconPackId.COLOR_OS_GLASS -> {
                        Modifier
                            .background(
                                if (accentWash == Color.Transparent) Color(0x46202836)
                                else accentWash.copy(alpha = 0.30f)
                            )
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.26f),
                                        Color.White.copy(alpha = 0.08f)
                                    )
                                )
                            )
                            .border(1.2.dp, Color.White.copy(alpha = 0.48f), shape)
                    }
                    com.example.data.GymIconPackId.LIQUID_FROST -> {
                        Modifier
                            .background(
                                if (accentWash == Color.Transparent) gymTheme.surface.copy(alpha = 0.34f)
                                else accentWash.copy(alpha = 0.26f)
                            )
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.24f),
                                        Color.White.copy(alpha = 0.11f),
                                        Color.White.copy(alpha = 0.05f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.56f),
                                        Color.White.copy(alpha = 0.20f),
                                        Color.White.copy(alpha = 0.10f)
                                    )
                                ),
                                shape = shape
                            )
                    }
                }
            )
    ) {
        if (badgeIcon != null) {
            val badgeContainer = when (activePack) {
                com.example.data.GymIconPackId.NOTHING_REDLINE -> Color(0xFFD71920)
                com.example.data.GymIconPackId.NOTHING_BLACK -> Color(0xFF23252A)
                com.example.data.GymIconPackId.COLOR_OS_GLASS -> Color.White.copy(alpha = 0.88f)
                com.example.data.GymIconPackId.LIQUID_FROST -> Color.White.copy(alpha = 0.18f)
            }
            val resolvedBadgeTint = if (activePack == com.example.data.GymIconPackId.COLOR_OS_GLASS) Color(0xFF1D5EFF) else badgeTint
            val badgeShape = if (activePack == com.example.data.GymIconPackId.COLOR_OS_GLASS || activePack == com.example.data.GymIconPackId.NOTHING_REDLINE) CircleShape else RoundedCornerShape(8.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(26.dp)
                    .clip(badgeShape)
                    .background(badgeContainer)
                    .border(0.8.dp, Color.White.copy(alpha = 0.40f), badgeShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = null,
                    tint = resolvedBadgeTint,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
        content()
    }
}

@Composable
fun GlassPillTag(
    text: String,
    containerColor: Color,
    contentColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun MetricPill(
    label: String,
    value: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    IronCard(
        modifier = modifier,
        borderColor = FrostedBorder,
        containerColor = Color(0x34242E38)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiquidGlassSquircleIcon(
                    icon = icon,
                    contentDescription = label,
                    size = 32.dp,
                    iconSize = 17.dp,
                    cornerRadius = 10.dp,
                    tint = Color.White,
                    accentWash = accent
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun BmiGaugeBar(bmi: Double, modifier: Modifier = Modifier) {
    val clamped = bmi.coerceIn(14.0, 38.0)
    val progress = ((clamped - 14.0) / 24.0).toFloat()
    val (zoneLabel, zoneColor) = when {
        bmi < 18.5 -> "Underweight" to com.example.ui.theme.GlassBlue
        bmi < 25.0 -> "Optimal" to com.example.ui.theme.GlassEmerald
        bmi < 30.0 -> "Overweight" to EmberAmber
        else -> "High" to CoralPulse
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "BMI ${"%.1f".format(bmi)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            GlassPillTag(
                text = zoneLabel,
                containerColor = zoneColor,
                contentColor = Color.White
            )
        }
        Spacer(Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        ) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(com.example.ui.theme.GlassBlue, com.example.ui.theme.GlassEmerald, EmberAmber, CoralPulse)
                ),
                size = size
            )
            val markerX = (size.width * progress).coerceIn(6f, size.width - 6f)
            drawCircle(
                color = IronObsidian,
                radius = 6.5.dp.toPx(),
                center = Offset(markerX, size.height / 2f)
            )
            drawCircle(
                color = Color.White,
                radius = 3.8.dp.toPx(),
                center = Offset(markerX, size.height / 2f)
            )
        }
    }
}

@Composable
fun MacroRings(
    proteinG: Double,
    carbsG: Double,
    fatG: Double,
    targetProtein: Double = 160.0,
    targetCarbs: Double = 240.0,
    targetFat: Double = 70.0,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        SingleRing("Protein", "${proteinG.toInt()}g", (proteinG / targetProtein).toFloat().coerceIn(0f, 1f), com.example.ui.theme.GlassBlue)
        SingleRing("Carbs", "${carbsG.toInt()}g", (carbsG / targetCarbs).toFloat().coerceIn(0f, 1f), com.example.ui.theme.GlassEmerald)
        SingleRing("Fat", "${fatG.toInt()}g", (fatG / targetFat).toFloat().coerceIn(0f, 1f), EmberAmber)
    }
}

@Composable
private fun SingleRing(label: String, value: String, progress: Float, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 6.5.dp.toPx()
                drawArc(
                    color = Color.White.copy(alpha = 0.14f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke)
                )
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke)
                )
            }
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SparklineChart(
    values: List<Float>,
    color: Color = com.example.ui.theme.GlassBlue,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (values.size < 2) {
            drawLine(
                color = color.copy(alpha = 0.35f),
                start = Offset(0f, size.height * 0.5f),
                end = Offset(size.width, size.height * 0.5f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            return@Canvas
        }
        val min = values.minOrNull() ?: 0f
        val max = values.maxOrNull() ?: 1f
        val range = (max - min).takeIf { it > 0.001f } ?: 1f
        val stepX = size.width / (values.size - 1)
        val path = Path()
        values.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height - ((v - min) / range) * size.height * 0.8f - size.height * 0.1f
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
        val lastX = (values.size - 1) * stepX
        val lastY = size.height - ((values.last() - min) / range) * size.height * 0.8f - size.height * 0.1f
        drawCircle(color.copy(alpha = 0.25f), radius = 7.dp.toPx(), center = Offset(lastX, lastY))
        drawCircle(Color.White, radius = 3.5.dp.toPx(), center = Offset(lastX, lastY))
    }
}

@Composable
fun WearOsPreviewDial(
    heartRate: Long,
    timerText: String,
    setsCompleted: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(148.dp)
            .clip(CircleShape)
            .background(IronObsidian),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 6.dp.toPx()
            drawCircle(
                color = IronSurfaceHigh,
                style = Stroke(stroke)
            )
            drawArc(
                color = NeonVolt,
                startAngle = -90f,
                sweepAngle = 240f,
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round),
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Jimku Polam", style = MaterialTheme.typography.labelSmall, color = SteelCyan)
            Text(timerText, style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$heartRate bpm", style = MaterialTheme.typography.labelSmall, color = CoralPulse)
                Spacer(Modifier.width(6.dp))
                Text("$setsCompleted sets", style = MaterialTheme.typography.labelSmall, color = SteelCyan)
            }
        }
    }
}
