package com.example.ui.components

import android.speech.tts.TextToSpeech
import java.util.Locale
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.IntroVideoManager
import com.example.ui.theme.EmberAmber
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.FrostedSurface
import com.example.ui.theme.FrostedWhite
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.IronSurface
import com.example.ui.theme.LocalGymTheme
import com.example.ui.theme.NeonVolt
import com.example.ui.theme.OnNeonVolt
import com.example.ui.theme.SteelCyan
import kotlinx.coroutines.delay

/**
 * Full-screen looping realistic gym background video with a clean dark readability
 * gradient overlay. When the user turns off Background Video Loop in Settings,
 * video playback stops completely and switches to a matching frosted-glass smoky
 * charcoal-sage backdrop to keep the same visual aesthetic while saving battery.
 */
@Composable
fun AnimatedGymBackdrop(
    modifier: Modifier = Modifier,
    overlayStrength: Float = 0.72f,
    playing: Boolean = true
) {
    val context = LocalContext.current
    val gymTheme = LocalGymTheme.current
    val introSettings by IntroVideoManager.observe(context).collectAsStateWithLifecycle()
    val customBackdropPath = if (introSettings.useCustomForBackdrop) introSettings.activeCustomPath else null

    Box(modifier = modifier.background(gymTheme.background)) {
        if (introSettings.backgroundVideoLoopEnabled) {
            RealisticVideoPlayer(
                videoResId = ExerciseVideoAssets.openingMontageVideoResId,
                customVideoPath = customBackdropPath,
                posterResId = R.drawable.ex_poster_anime_intro,
                playing = playing,
                muted = true,
                looping = true,
                modifier = Modifier.fillMaxSize()
            )

            // Soft edge vignette on opening pages (center clear for background video) or themed smoked veil inside workspace
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (overlayStrength <= 0.4f) {
                            Brush.verticalGradient(
                                0.0f to gymTheme.background.copy(alpha = 0.62f),
                                0.24f to Color.Transparent,
                                0.74f to Color.Transparent,
                                1.0f to gymTheme.background.copy(alpha = 0.78f)
                            )
                        } else {
                            Brush.verticalGradient(
                                0.0f to gymTheme.backdropTopTint.copy(alpha = (overlayStrength * 0.90f).coerceIn(0.60f, 0.92f)),
                                0.42f to gymTheme.backdropMidTint.copy(alpha = (overlayStrength * 0.84f).coerceIn(0.56f, 0.88f)),
                                0.82f to gymTheme.surface.copy(alpha = (overlayStrength * 0.95f).coerceIn(0.72f, 0.94f)),
                                1.0f to gymTheme.background.copy(alpha = 0.96f)
                            )
                        }
                    )
            )
        } else {
            FrostedGlassBackdrop(modifier = Modifier.fillMaxSize())
        }
    }
}

/**
 * Atmospheric smoked frosted bokeh backdrop dynamically tinted by the active Gym Theme.
 */
@Composable
private fun FrostedGlassBackdrop(modifier: Modifier = Modifier) {
    val gymTheme = LocalGymTheme.current
    val isPreview = LocalInspectionMode.current
    val previewPainter = if (isPreview) painterResource(gymTheme.pausedBackdropResId) else null
    val mirrorHorizontally = gymTheme.id == com.example.data.GymThemeId.FAST_FIT_FEARLESS ||
        gymTheme.id == com.example.data.GymThemeId.TRAINER_DUOTONE

    Box(
        modifier = modifier.background(gymTheme.background)
    ) {
        // Real architectural gym room backdrop styled per active Gym Theme
        AsyncImage(
            model = gymTheme.pausedBackdropResId,
            contentDescription = "${gymTheme.name} studio backdrop",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (mirrorHorizontally) Modifier.scale(scaleX = -1f, scaleY = 1f)
                    else Modifier
                )
        )

        // Theme-tinted translucent frosted veil preserving architectural depth + white text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to gymTheme.backdropTopTint.copy(alpha = 0.64f),
                        0.32f to gymTheme.backdropMidTint.copy(alpha = 0.44f),
                        0.68f to gymTheme.surface.copy(alpha = 0.68f),
                        1.0f to gymTheme.background.copy(alpha = 0.90f)
                    )
                )
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Theme-specific signature graphic motif matching the 7 visual themes
            when (gymTheme.id) {
                com.example.data.GymThemeId.TRAINER_DUOTONE -> {
                    // Duotone lilac-left / coral-right soft split from screenshot 6
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0.0f to Color(0xFF9E8BE2).copy(alpha = 0.24f),
                            0.55f to Color(0xFF9E8BE2).copy(alpha = 0.14f),
                            0.56f to gymTheme.primary.copy(alpha = 0.26f),
                            1.0f to gymTheme.primary.copy(alpha = 0.18f)
                        )
                    )
                }
                com.example.data.GymThemeId.UV_GLOW_FLOW -> {
                    // Concentric bioluminescent UV cyan/magenta halo rings from screenshot 7
                    val center = Offset(w * 0.5f, h * 0.38f)
                    listOf(0.24f, 0.38f, 0.54f).forEachIndexed { i, r ->
                        drawCircle(
                            color = (if (i % 2 == 0) gymTheme.primary else gymTheme.secondary).copy(alpha = 0.14f),
                            radius = w * r,
                            center = center,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = (2.5f - i * 0.5f).dp.toPx())
                        )
                    }
                }
                com.example.data.GymThemeId.FAST_FIT_FEARLESS -> {
                    // Subtle concentric track target rings from screenshot 4
                    val center = Offset(w * 0.5f, h * 0.30f)
                    listOf(0.26f, 0.42f).forEach { r ->
                        drawCircle(
                            color = gymTheme.primary.copy(alpha = 0.10f),
                            radius = w * r,
                            center = center,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
                com.example.data.GymThemeId.DEFINE_YOUR_GOAL,
                com.example.data.GymThemeId.SPORTSWEAR_PRO -> {
                    // Crisp diagonal athletic sheen wedge from screenshots 2 & 5
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                gymTheme.primary.copy(alpha = 0.24f),
                                Color.Transparent
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(w, h * 0.52f)
                        )
                    )
                }
                com.example.data.GymThemeId.PERFECT_SHAPE -> {
                    // Deep navy bottom base strip echoing screenshot 1
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.72f to Color.Transparent,
                            1.0f to gymTheme.secondary.copy(alpha = 0.38f)
                        )
                    )
                }
                com.example.data.GymThemeId.PROTEIN_FUEL -> {
                    // Clean three vertical lime accent bars echoing screenshot 3 canister
                    val barW = 4.dp.toPx()
                    val startX = w * 0.10f
                    val topY = h * 0.11f
                    repeat(3) { i ->
                        drawRect(
                            color = gymTheme.primary.copy(alpha = 0.20f),
                            topLeft = Offset(startX + i * barW * 2.2f, topY),
                            size = androidx.compose.ui.geometry.Size(barW, 38.dp.toPx())
                        )
                    }
                }
            }

            // Soft primary mist bloom near top-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        gymTheme.primary.copy(alpha = 0.24f),
                        gymTheme.backdropGlow.copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.82f, h * 0.14f),
                    radius = w * 0.88f
                ),
                radius = w * 0.88f,
                center = Offset(w * 0.82f, h * 0.14f)
            )

            // Subtle warm tertiary ambient refraction
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        gymTheme.tertiary.copy(alpha = 0.18f),
                        gymTheme.tertiary.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.16f, h * 0.26f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.16f, h * 0.26f)
            )

            // Soft primary-glow center refraction
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        gymTheme.backdropGlow.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.65f, h * 0.56f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.65f, h * 0.56f)
            )

            // Muted secondary lower depth bloom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        gymTheme.secondary.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.20f, h * 0.84f),
                    radius = w * 0.80f
                ),
                radius = w * 0.80f,
                center = Offset(w * 0.20f, h * 0.84f)
            )
        }

        // Translucent frosted sheen veil for clean typography contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = 0.07f),
                        0.32f to gymTheme.backdropMidTint.copy(alpha = 0.30f),
                        0.72f to gymTheme.surface.copy(alpha = 0.62f),
                        1.0f to gymTheme.background.copy(alpha = 0.86f)
                    )
                )
        )
    }
}

private val gymMotivationalLines = listOf(
    "Show up, lock in your form, and earn today's session.",
    "Discipline beats motivation. One controlled rep at a time.",
    "Respect the iron. Focus on breathing, tempo, and control.",
    "Consistency builds real strength. Make this hour count.",
    "Good posture, clean reps, steady progress. Let's get to work.",
    "Stronger than yesterday starts with the very next set."
)

/**
 * Full-screen realistic gym opening video paired with a calm motivational spoken cue,
 * frosted Jimku Polam emblem, random-language meaning card, audio toggle, and Skip control.
 */
@Composable
fun IronCoreGlowSplash(
    onFinished: () -> Unit,
    onExitToLogin: () -> Unit = onFinished,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isPreview = LocalInspectionMode.current
    val introSettings by IntroVideoManager.observe(context).collectAsStateWithLifecycle()
    val greeting = remember { JimkuMeaningCatalog.randomGreeting() }
    val dailyQuote = remember { gymMotivationalLines.random() }
    var muted by remember { mutableStateOf(false) }
    var introProgress by remember { mutableFloatStateOf(0f) }

    val introDurationMs = 9_000L

    // Calm, on-device spoken motivational gym cue (no loud phonk music or sound effects)
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        if (isPreview) null
        else {
            var instance: TextToSpeech? = null
            instance = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    instance?.language = Locale.US
                    instance?.setSpeechRate(0.92f)
                    instance?.setPitch(0.95f)
                    ttsReady = true
                }
            }
            instance
        }
    }

    LaunchedEffect(ttsReady, muted, dailyQuote) {
        if (ttsReady && !muted) {
            try {
                tts?.speak(dailyQuote, TextToSpeech.QUEUE_FLUSH, null, "jimku_intro_quote")
            } catch (_: Exception) {
            }
        } else if (muted) {
            try {
                tts?.stop()
            } catch (_: Exception) {
            }
        }
    }

    DisposableEffect(lifecycleOwner, tts) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                try { tts?.stop() } catch (_: Exception) {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try { tts?.stop() } catch (_: Exception) {}
            try { tts?.shutdown() } catch (_: Exception) {}
        }
    }

    // Track 16-second progress cleanly and auto-enter when complete
    LaunchedEffect(Unit) {
        val startMs = System.currentTimeMillis()
        while (true) {
            val elapsed = System.currentTimeMillis() - startMs
            introProgress = (elapsed.toFloat() / introDurationMs.toFloat()).coerceIn(0f, 1f)
            if (elapsed >= introDurationMs) {
                onFinished()
                break
            }
            delay(50L)
        }
    }

    // No continuous pulsing glow on the splash emblem — glow responds only to touch

    val iconPreview = if (isPreview) {
        painterResource(R.drawable.ic_anime_arnold_icon)
    } else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(IronObsidian)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onExitToLogin
            )
            .testTag("splash_tap_anywhere_to_login")
    ) {
        if (introSettings.backgroundVideoLoopEnabled) {
            // Full-screen original quality opening workout video (or user-selected custom video)
            RealisticVideoPlayer(
                videoResId = ExerciseVideoAssets.openingMontageVideoResId,
                customVideoPath = introSettings.activeCustomPath,
                posterResId = R.drawable.ex_poster_anime_intro,
                playing = true,
                muted = true,
                looping = true,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            FrostedGlassBackdrop(modifier = Modifier.fillMaxSize())
        }

        // Subtle edge gradient for top/bottom text legibility while leaving the middle background video undisturbed
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to IronObsidian.copy(alpha = 0.68f),
                        0.26f to Color.Transparent,
                        0.78f to Color.Transparent,
                        1.0f to IronObsidian.copy(alpha = 0.80f)
                    )
                )
        )

        // Dedicated full-screen tap overlay ABOVE the TextureView so any tap exits to Login
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onExitToLogin
                )
                .testTag("splash_overlay_tap_to_login")
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section: App Icon, Brand & Motto pinned cleanly at top without blocking center video
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0x521D2630))
                            .border(1.dp, FrostedBorder, RoundedCornerShape(50))
                            .padding(start = 6.dp, end = 14.dp, top = 5.dp, bottom = 5.dp)
                    ) {
                        ThorThunderAppSymbol(
                            iconSize = 46.dp,
                            auraSize = 58.dp,
                            compactMode = true,
                            onClick = onExitToLogin,
                            modifier = Modifier.testTag("splash_hero_thor_symbol")
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Jimku Polam",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = FrostedWhite.copy(alpha = 0.72f),
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = if (muted) "Voice muted" else greeting.nativeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FrostedWhite.copy(alpha = 0.80f),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    // Video On/Off + Sound Mute/Unmute Pills
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (introSettings.backgroundVideoLoopEnabled) Color(0x521D2630)
                                    else Color(0x66FFFFFF)
                                )
                                .border(1.dp, FrostedBorder, RoundedCornerShape(50))
                                .clickable {
                                    IntroVideoManager.setBackgroundVideoLoopEnabled(
                                        context,
                                        !introSettings.backgroundVideoLoopEnabled
                                    )
                                }
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .testTag("splash_video_toggle_btn"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (introSettings.backgroundVideoLoopEnabled) {
                                    Icons.Rounded.Videocam
                                } else {
                                    Icons.Rounded.VideocamOff
                                },
                                contentDescription = if (introSettings.backgroundVideoLoopEnabled) {
                                    "Switch off background video"
                                } else {
                                    "Switch on background video"
                                },
                                tint = if (introSettings.backgroundVideoLoopEnabled) Color.White else IronObsidian,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (introSettings.backgroundVideoLoopEnabled) "Video" else "No Vid",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (introSettings.backgroundVideoLoopEnabled) Color.White else IronObsidian
                            )
                        }

                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x521D2630))
                                .border(1.dp, FrostedBorder, RoundedCornerShape(50))
                                .clickable { muted = !muted }
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .testTag("splash_sound_toggle_btn"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (muted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = if (muted) "Unmute intro music" else "Mute intro music",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (muted) "Off" else "On",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }
                }

                // Compact Motto Pill at the Top (keeps full center video unobstructed)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x451B242E))
                        .border(1.dp, FrostedBorder, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("splash_meaning_card"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "\"$dailyQuote\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (greeting.transliteration != null) {
                            "${greeting.language}: ${greeting.transliteration} • ${greeting.englishMeaning}"
                        } else {
                            "${greeting.language} • ${greeting.englishMeaning}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = FrostedWhite.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }

            // Open center stage so the looping background video plays completely undisturbed
            Spacer(modifier = Modifier.weight(1f))

            // Bottom HUD: Slim progress bar + clean Skip / Enter controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(FrostedWhite.copy(alpha = 0.22f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = introProgress.coerceIn(0.03f, 1f))
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(Color(0x521D2630))
                            .border(1.dp, FrostedBorder, RoundedCornerShape(50))
                            .clickable(onClick = onExitToLogin)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("splash_exit_to_login_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Skip to sign in screen",
                            tint = FrostedWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Sign In",
                            style = MaterialTheme.typography.labelLarge,
                            color = FrostedWhite
                        )
                    }

                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(com.example.ui.theme.GlassBlue)
                            .clickable(onClick = onFinished)
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                            .testTag("splash_skip_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Enter",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Skip intro and enter app",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
