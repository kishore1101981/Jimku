package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.JimkuNfcPayload
import com.example.data.JimkuShareType
import com.example.data.NfcShareManager
import com.example.data.NfcStatus
import com.example.data.UserProfile
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.LocalGymTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorOsNfcTouchToShareSheet(
    currentUserProfile: UserProfile?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val gymTheme = LocalGymTheme.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var nfcStatus by remember { mutableStateOf(NfcShareManager.checkNfcStatus(context)) }
    var selectedShareType by remember { mutableStateOf(JimkuShareType.WORKOUT_ROUTINE) }

    // Recheck NFC on open
    LaunchedEffect(Unit) {
        nfcStatus = NfcShareManager.checkNfcStatus(context)
    }

    val athleteName = currentUserProfile?.displayName ?: "Kishore"
    val streakDays = currentUserProfile?.streakDays ?: 14L
    val totalWorkouts = currentUserProfile?.totalWorkouts ?: 28L

    val payloadToShare = remember(selectedShareType, athleteName, streakDays, totalWorkouts) {
        when (selectedShareType) {
            JimkuShareType.WORKOUT_ROUTINE -> NfcShareManager.buildDefaultRoutinePayload(senderName = athleteName)
            JimkuShareType.ATHLETE_CARD -> NfcShareManager.buildDefaultAthleteCardPayload(
                athleteName = athleteName,
                streakDays = streakDays,
                totalWorkouts = totalWorkouts
            )
            JimkuShareType.CHALLENGE -> NfcShareManager.buildDefaultChallengePayload()
        }
    }

    // Register active payload in manager so NFC broadcasts it
    LaunchedEffect(payloadToShare) {
        NfcShareManager.setOutgoingPayload(payloadToShare)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = gymTheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color(0xFF00F0FF),
                                        gymTheme.primary
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Nfc,
                            contentDescription = "NFC Share",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Touch to Share",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ColorOS 17 Head-to-Head NFC Transfer",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // NFC Status Chip
                val (chipText, chipColor) = when (nfcStatus) {
                    NfcStatus.READY -> "NFC Ready" to Color(0xFF10B981)
                    NfcStatus.DISABLED -> "NFC Disabled" to Color(0xFFF59E0B)
                    NfcStatus.NOT_SUPPORTED -> "NFC Emulation" to Color(0xFF6B7280)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(chipColor.copy(alpha = 0.20f))
                        .border(1.dp, chipColor, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = chipText,
                        style = MaterialTheme.typography.labelSmall,
                        color = chipColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Head-to-Head Phone Tap Visual Illustration
            TwoPhonesTouchingIllustration(
                gymThemeColor = gymTheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            )

            Text(
                text = "Hold your phone and touch the top edge against another phone to instantly beam workouts & cards.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            // If NFC is disabled, provide direct link to open settings
            if (nfcStatus == NfcStatus.DISABLED) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x3DF59E0B))
                        .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "NFC is turned off",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Enable NFC in phone settings for head-to-head tap",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                try {
                                    context.startActivity(Intent(Settings.ACTION_NFC_SETTINGS))
                                } catch (_: Exception) {
                                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                                }
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF59E0B))
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Enable")
                        }
                    }
                }
            }

            // What to share selector
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Select Content to Beam",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                ShareOptionRow(
                    title = "Workout Routine",
                    subtitle = "ColorOS Full-Body Hypertrophy (4 exercises)",
                    icon = Icons.Rounded.FitnessCenter,
                    selected = selectedShareType == JimkuShareType.WORKOUT_ROUTINE,
                    onClick = { selectedShareType = JimkuShareType.WORKOUT_ROUTINE }
                )

                ShareOptionRow(
                    title = "Athlete Card",
                    subtitle = "$athleteName • Streak: $streakDays days • Level 4",
                    icon = Icons.Rounded.Person,
                    selected = selectedShareType == JimkuShareType.ATHLETE_CARD,
                    onClick = { selectedShareType = JimkuShareType.ATHLETE_CARD }
                )

                ShareOptionRow(
                    title = "30-Day Fitness Challenge",
                    subtitle = "Beast Mode Challenge • Daily training goal",
                    icon = Icons.Rounded.WorkspacePremium,
                    selected = selectedShareType == JimkuShareType.CHALLENGE,
                    onClick = { selectedShareType = JimkuShareType.CHALLENGE }
                )
            }

            // Action Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        // Trigger the full ColorOS 17 glow effect + haptic pulse immediately
                        NfcShareManager.triggerSuccessfulShare(context, payloadToShare, isSender = true)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("coloros_nfc_simulate_tap_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00D2FF),
                        contentColor = Color(0xFF001F29)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Simulate Head-to-Head NFC Tap",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Ready to transmit: touch phones top-to-top at any time.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ShareOptionRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val gymTheme = LocalGymTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) gymTheme.primary.copy(alpha = 0.18f)
                else gymTheme.surfaceContainer.copy(alpha = 0.85f)
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) gymTheme.primary else FrostedBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (selected) gymTheme.primary else gymTheme.surfaceHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) gymTheme.onPrimary else Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }

        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Selected",
                tint = gymTheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * Animated visual representation of two smartphones touching head-to-head (top to top)
 * with a luminous ColorOS 17 rainbow beam radiating where their tops meet.
 */
@Composable
private fun TwoPhonesTouchingIllustration(
    gymThemeColor: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "nfc_beam_loop")
    val pulse by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0D111A))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            val phoneW = 100.dp.toPx()
            val phoneH = 68.dp.toPx()
            val gap = 4.dp.toPx() // Touching gap

            // Top Phone (upside down, touching top to center)
            val topPhoneTop = cy - phoneH - gap / 2f
            drawRoundRect(
                color = Color(0xFF1E2533),
                topLeft = Offset(cx - phoneW / 2f, topPhoneTop),
                size = Size(phoneW, phoneH),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )
            drawRoundRect(
                color = Color(0x40FFFFFF),
                topLeft = Offset(cx - phoneW / 2f, topPhoneTop),
                size = Size(phoneW, phoneH),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(width = 1.2.dp.toPx())
            )

            // Bottom Phone (right side up, touching top to center)
            val bottomPhoneTop = cy + gap / 2f
            drawRoundRect(
                color = Color(0xFF1A2232),
                topLeft = Offset(cx - phoneW / 2f, bottomPhoneTop),
                size = Size(phoneW, phoneH),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )
            drawRoundRect(
                color = Color(0x6000F0FF),
                topLeft = Offset(cx - phoneW / 2f, bottomPhoneTop),
                size = Size(phoneW, phoneH),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(width = 1.2.dp.toPx())
            )

            // The Head-to-Head Meeting Point: Glowing ColorOS 17 Iridescent Aura!
            val beamCenter = Offset(cx, cy)
            val maxR = 48.dp.toPx() * pulse

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.95f),
                        Color(0xFF00F0FF).copy(alpha = 0.70f * pulse),
                        Color(0xFF8B5CF6).copy(alpha = 0.60f * pulse),
                        Color(0xFFFF8FA3).copy(alpha = 0.40f * pulse),
                        Color.Transparent
                    ),
                    center = beamCenter,
                    radius = maxR
                ),
                radius = maxR,
                center = beamCenter
            )

            // Top & bottom edge glow arcs
            drawCircle(
                color = Color.White.copy(alpha = 0.90f * pulse),
                radius = 16.dp.toPx() * pulse,
                center = beamCenter,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}
