package com.example.ui.components

import android.media.AudioAttributes
import android.media.MediaPlayer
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
    val introSettings by IntroVideoManager.observe(context).collectAsStateWithLifecycle()
    val customBackdropPath = if (introSettings.useCustomForBackdrop) introSettings.activeCustomPath else null

    Box(modifier = modifier.background(IronObsidian)) {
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

            // Soft smoked-slate frosted veil so glass cards float cleanly over motion
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFF1F2730).copy(alpha = (overlayStrength * 0.92f).coerceIn(0.60f, 0.92f)),
                            0.42f to Color(0xFF28313A).copy(alpha = (overlayStrength * 0.85f).coerceIn(0.56f, 0.88f)),
                            0.82f to Color(0xFF151C22).copy(alpha = (overlayStrength * 0.95f).coerceIn(0.72f, 0.94f)),
                            1.0f to IronObsidian.copy(alpha = 0.96f)
                        )
                    )
            )
        } else {
            FrostedGlassBackdrop(modifier = Modifier.fillMaxSize())
        }
    }
}

/**
 * Atmospheric smoked-slate frosted bokeh backdrop inspired by the Liquid Glass card look.
 */
@Composable
private fun FrostedGlassBackdrop(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                0.0f to Color(0xFF2A323A),
                0.35f to Color(0xFF39434C),
                0.68f to Color(0xFF222A32),
                1.0f to Color(0xFF12171D)
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft cool mist bloom near top-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFB4C6D8).copy(alpha = 0.24f),
                        Color(0xFF6B7F92).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.82f, h * 0.14f),
                    radius = w * 0.88f
                ),
                radius = w * 0.88f,
                center = Offset(w * 0.82f, h * 0.14f)
            )

            // Subtle warm amber-copper ambient refraction (matches blurred movie poster warmth)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFB57249).copy(alpha = 0.22f),
                        Color(0xFF7D533C).copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.16f, h * 0.26f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.16f, h * 0.26f)
            )

            // Soft cobalt-slate center refraction
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF4A82F5).copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.65f, h * 0.56f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.65f, h * 0.56f)
            )

            // Muted sage-emerald lower depth bloom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3A6C64).copy(alpha = 0.18f),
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
                        0.0f to Color.White.copy(alpha = 0.08f),
                        0.32f to Color(0xFF28323C).copy(alpha = 0.30f),
                        0.72f to Color(0xFF151C23).copy(alpha = 0.62f),
                        1.0f to IronObsidian.copy(alpha = 0.84f)
                    )
                )
        )
    }
}

/**
 * Full-screen realistic gym opening video paired with our 16-second exercise phonk
 * intro track, glowing Jimku Polam icon, random-language meaning card, mute toggle,
 * and instant Skip control.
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
    var muted by remember { mutableStateOf(false) }
    var introProgress by remember { mutableFloatStateOf(0f) }

    val introDurationMs = 16_000L

    // Dedicated MediaPlayer for the 16-second drift-phonk gym intro music
    val phonkPlayer = remember {
        if (isPreview) null
        else {
            val afd = try {
                context.resources.openRawResourceFd(ExerciseVideoAssets.openingPhonkAudioResId)
            } catch (_: Exception) {
                null
            }
            if (afd == null) null
            else {
                MediaPlayer().apply {
                    try {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                        isLooping = false
                        setVolume(0.95f, 0.95f)
                        setOnCompletionListener { onFinished() }
                        prepare()
                        start()
                    } catch (_: Exception) {
                        try { afd.close() } catch (_: Exception) {}
                        try { release() } catch (_: Exception) {}
                    }
                }
            }
        }
    }

    LaunchedEffect(muted, phonkPlayer) {
        val vol = if (muted) 0f else 0.95f
        try {
            phonkPlayer?.setVolume(vol, vol)
        } catch (_: Exception) {
        }
    }

    DisposableEffect(lifecycleOwner, phonkPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            try {
                when (event) {
                    Lifecycle.Event.ON_PAUSE -> phonkPlayer?.takeIf { it.isPlaying }?.pause()
                    Lifecycle.Event.ON_RESUME -> phonkPlayer?.let { if (!it.isPlaying) it.start() }
                    else -> Unit
                }
            } catch (_: Exception) {
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try { phonkPlayer?.stop() } catch (_: Exception) {}
            try { phonkPlayer?.release() } catch (_: Exception) {}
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

        // Subtle cinematic gradient for sharp legibility without dulling the realistic footage
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to IronObsidian.copy(alpha = 0.68f),
                        0.20f to Color.Transparent,
                        0.58f to Color.Transparent,
                        0.80f to IronObsidian.copy(alpha = 0.72f),
                        1.0f to IronObsidian.copy(alpha = 0.95f)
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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top HUD: Frosted glass emblem + subtle Audio toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x451D2630))
                        .border(1.dp, FrostedBorder, RoundedCornerShape(50))
                        .padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp)
                ) {
                    ThorThunderAppSymbol(
                        iconSize = 38.dp,
                        auraSize = 48.dp,
                        compactMode = true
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
                                text = if (muted) "Audio muted" else "Intro reel",
                                style = MaterialTheme.typography.labelSmall,
                                color = FrostedWhite.copy(alpha = 0.72f)
                            )
                        }
                    }
                }

                // Mute / Unmute Audio Pill
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x451D2630))
                        .border(1.dp, FrostedBorder, RoundedCornerShape(50))
                        .clickable { muted = !muted }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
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

            // Hero Centerpiece: Clean frosted glass emblem
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                ThorThunderAppSymbol(
                    iconSize = 118.dp,
                    auraSize = 164.dp,
                    onClick = onExitToLogin,
                    modifier = Modifier.testTag("splash_hero_thor_symbol")
                )
            }

            // Bottom HUD: Glass quote card + subtle progress bar + clean buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0x521B242E))
                        .border(1.dp, FrostedBorder, RoundedCornerShape(22.dp))
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                        .testTag("splash_meaning_card"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassPillTag(
                            text = greeting.language,
                            containerColor = com.example.ui.theme.GlassBlue,
                            contentColor = Color.White
                        )
                        Text(
                            text = "Jimku Polam",
                            style = MaterialTheme.typography.labelSmall,
                            color = FrostedWhite.copy(alpha = 0.78f)
                        )
                    }
                    Text(
                        text = greeting.nativeText,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    if (greeting.transliteration != null) {
                        Text(
                            text = "${greeting.transliteration} • ${greeting.englishMeaning}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = FrostedWhite.copy(alpha = 0.80f),
                            textAlign = TextAlign.Center
                        )
                    } else if (greeting.language != "English") {
                        Text(
                            text = greeting.englishMeaning,
                            style = MaterialTheme.typography.bodyMedium,
                            color = FrostedWhite.copy(alpha = 0.80f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Subtle frosted progress track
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

                // Bottom row: Skip to Sign In + Enter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(Color(0x451D2630))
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
