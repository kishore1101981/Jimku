package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.MotionPhotosAuto
import androidx.compose.material.icons.rounded.MotionPhotosOff
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PineTealDeep
import com.example.ui.theme.SlateTealMid
import com.example.ui.theme.SlateTealMist
import com.example.ui.theme.SlateTealTop
import com.example.ui.theme.TangerineAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Unified frosted Slate-Teal / Sage-Mist ambient backdrop matching the dashboard theme.
 */
@Composable
fun AnimatedGymBackdrop(
    modifier: Modifier = Modifier,
    overlayStrength: Float = 0.72f,
    playing: Boolean = true
) {
    FrostedGlassBackdrop(modifier = modifier)
}

@Composable
private fun FrostedGlassBackdrop(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                0.0f to SlateTealTop,
                0.36f to SlateTealMid,
                0.72f to Color(0xFF395555),
                1.0f to PineTealDeep
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFCDE0DC).copy(alpha = 0.42f),
                        SlateTealMist.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.78f, h * 0.24f),
                    radius = w * 0.92f
                ),
                radius = w * 0.92f,
                center = Offset(w * 0.78f, h * 0.24f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFDCE8E5).copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.14f, h * 0.56f),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.14f, h * 0.56f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PineTealDeep.copy(alpha = 0.55f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 1.02f),
                    radius = w * 1.05f
                ),
                radius = w * 1.05f,
                center = Offset(w * 0.5f, h * 1.02f)
            )
        }
    }
}

/**
 * Full-screen (edge-to-edge, no phone frame) opening animation matching the reference video:
 * 1) Vibrant orange-to-red full-screen splash with clean floating white emblem
 * 2) Smooth dissolve into pure black as emblem shrinks into the orange rounded-square badge
 * 3) Immediate 3D perspective wall of 18 interactive exercise option cards flowing from top
 *
 * When [showCardWallStage] is true (signed-in/guest launches or menu preview), this composable
 * displays the entire 3-stage animation self-contained so every user always sees the card flow.
 * When [showCardWallStage] is false (signed-out cold launch), it hands off frame-accurately to
 * AuthScreen's identical live card wall with zero black gap.
 */
@Composable
fun IronCoreGlowSplash(
    onFinished: () -> Unit,
    onExitToLogin: () -> Unit = onFinished,
    onWallRevealStart: () -> Unit = {},
    showCardWallStage: Boolean = false,
    isPreviewMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    val currentOnWallRevealStart by rememberUpdatedState(onWallRevealStart)

    var replayKey by remember { mutableIntStateOf(0) }
    var wallMotionEnabled by remember { mutableStateOf(true) }
    var selectedExercise by remember { mutableStateOf<PerspectiveExerciseOption?>(null) }

    val logoScale = remember { Animatable(0.72f) }
    val bgFadeOut = remember { Animatable(0f) }
    val badgeMorph = remember { Animatable(0f) }
    val wallRevealed = remember { mutableStateOf(false) }
    val showCtaCopy = remember { mutableStateOf(false) }

    LaunchedEffect(replayKey, showCardWallStage) {
        selectedExercise = null
        wallRevealed.value = false
        showCtaCopy.value = false
        logoScale.snapTo(0.72f)
        bgFadeOut.snapTo(0f)
        badgeMorph.snapTo(0f)

        // Stage 1: Crisp floating white emblem springs into view on vibrant full-screen orange->red gradient
        logoScale.animateTo(
            targetValue = 1.0f,
            animationSpec = spring(
                dampingRatio = 0.65f,
                stiffness = 280f
            )
        )
        delay(820L)

        // Stage 2: Orange gradient dissolves directly to pure black; emblem shrinks into orange rounded badge
        launch {
            bgFadeOut.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing)
            )
        }
        launch {
            badgeMorph.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
            )
        }

        // Kick off the top-down perspective card flow IMMEDIATELY as the orange fades (no dead gap!)
        delay(180L)
        wallRevealed.value = true
        currentOnWallRevealStart()

        delay(220L)
        showCtaCopy.value = true

        if (!showCardWallStage) {
            // Wait until orange splash & morph complete, then hand off invisibly to AuthScreen
            delay(260L)
            currentOnFinished()
        }
    }

    val morph = badgeMorph.value
    val fade = bgFadeOut.value

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (showCardWallStage) Color.Black else Color.Transparent)
            .testTag("splash_video_container")
    ) {
        // Stage 3 backdrop (only inside splash overlay when already signed in / previewing)
        if (showCardWallStage) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = fade.coerceIn(0f, 1f) }
            ) {
                ExerciseCoverWall(
                    modifier = Modifier.fillMaxSize(),
                    isRevealed = wallRevealed.value,
                    scrollingEnabled = wallMotionEnabled,
                    onExerciseSelected = { option -> selectedExercise = option }
                )

                // Full-screen black welcome controls matching AuthScreen layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top utility row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x99121212))
                                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                                .clickable { wallMotionEnabled = !wallMotionEnabled }
                                .padding(horizontal = 11.dp, vertical = 7.dp)
                                .testTag("splash_toggle_motion_btn"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (wallMotionEnabled) Icons.Rounded.MotionPhotosAuto else Icons.Rounded.MotionPhotosOff,
                                contentDescription = if (wallMotionEnabled) "Pause card flow" else "Resume card flow",
                                tint = if (wallMotionEnabled) TangerineAccent else Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (wallMotionEnabled) "Motion" else "Paused",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }

                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x99121212))
                                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                                .clickable { replayKey++ }
                                .padding(horizontal = 11.dp, vertical = 7.dp)
                                .testTag("splash_replay_btn"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = "Replay opening animation",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Replay",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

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
                                        ctaLabel = if (isPreviewMode) "Done" else "Open",
                                        onAction = onFinished,
                                        onDismiss = { selectedExercise = null }
                                    )
                                    Spacer(Modifier.height(14.dp))
                                }
                            }
                        }

                        // Stationary orange rounded-square landing badge matching AuthScreen
                        JimkuOrangeBrandBadge(
                            size = 74.dp,
                            cornerRadius = 18.dp,
                            modifier = Modifier
                                .graphicsLayer { alpha = if (morph >= 0.96f) 1f else 0f }
                        )

                        Spacer(Modifier.height(18.dp))

                        AnimatedVisibility(
                            visible = showCtaCopy.value,
                            enter = fadeIn(tween(340)),
                            exit = fadeOut(tween(180))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Welcome to Jimku Polam.",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontSize = 27.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.4).sp
                                    ),
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Tap any flowing exercise card above to preview, or jump straight into your training hub.",
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                    color = Color(0xFFB3B3B3),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                                Spacer(Modifier.height(22.dp))
                                Button(
                                    onClick = onFinished,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Color.Black
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("splash_enter_gym_btn")
                                ) {
                                    Text(
                                        text = if (isPreviewMode) "Done previewing" else "Enter Jimku Polam",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = { replayKey++ },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF262626),
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("splash_replay_secondary_btn")
                                ) {
                                    Text(
                                        text = "Replay opening animation",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Stage 1: Full-screen edge-to-edge orange -> fiery red vertical gradient (no phone frame)
        if (fade < 0.999f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = (1f - fade).coerceIn(0f, 1f) }
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFFFF8C00),
                            0.46f to Color(0xFFFF4D00),
                            1.0f to Color(0xFFFF0A00)
                        )
                    )
            )
        }

        // Stage 1 -> Stage 2 morphing emblem: starts clean floating white on orange,
        // shrinks cleanly into the vibrant orange rounded-square badge right above the headline!
        if (!showCardWallStage || morph < 0.96f) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val badgeAlpha = if (showCardWallStage) 1f else (1f - ((morph - 0.80f) / 0.20f)).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            val s = logoScale.value * (1f - 0.26f * morph)
                            scaleX = s
                            scaleY = s
                            translationY = 128.dp.toPx() * morph
                            alpha = badgeAlpha
                        }
                        .size(100.dp)
                        .clip(RoundedCornerShape((24f * morph).dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFFF8F00).copy(alpha = morph),
                                    Color(0xFFFF4D00).copy(alpha = morph),
                                    Color(0xFFFF1200).copy(alpha = morph)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.26f * morph),
                            shape = RoundedCornerShape((24f * morph).dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    JimkuDiagonalEmblem(
                        modifier = Modifier.size(64.dp),
                        color = Color.White
                    )
                }
            }
        }

        // Skip button only during the brief initial orange gradient hold
        if (fade < 0.85f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.26f))
                        .border(1.dp, Color.White.copy(alpha = 0.34f), RoundedCornerShape(50))
                        .clickable(onClick = onFinished)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .graphicsLayer { alpha = (1f - fade).coerceIn(0f, 1f) }
                        .testTag("splash_skip_btn"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Skip splash",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
