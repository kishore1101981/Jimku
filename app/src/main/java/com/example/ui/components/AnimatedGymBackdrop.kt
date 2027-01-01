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
                posterResId = R.drawable.ex_poster_chest_press,
                playing = playing,
                muted = true,
                looping = true,
                modifier = Modifier.fillMaxSize()
            )

            // Clean dark readability vignette gradient over the live looping video
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to IronObsidian.copy(alpha = (overlayStrength * 0.72f).coerceIn(0f, 0.94f)),
                            0.40f to IronObsidian.copy(alpha = (overlayStrength * 0.62f).coerceIn(0f, 0.92f)),
                            0.78f to IronObsidian.copy(alpha = (overlayStrength * 0.85f).coerceIn(0f, 0.96f)),
                            1.0f to IronObsidian.copy(alpha = 0.95f)
                        )
                    )
            )
        } else {
            FrostedGlassBackdrop(modifier = Modifier.fillMaxSize())
        }
    }
}

/**
 * Static frosted-glass dark smoky charcoal-sage backdrop matching the frosted open-arc
 * glass aesthetic when the background video loop is stopped in Settings.
 */
@Composable
private fun FrostedGlassBackdrop(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                0.0f to Color(0xFF101514),
                0.30f to Color(0xFF1C2522),
                0.65f to Color(0xFF151C1A),
                1.0f to Color(0xFF0C100F)
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft muted sage-white frosted glow near upper-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF9EA89D).copy(alpha = 0.22f),
                        Color(0xFF5D6A64).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.82f, h * 0.16f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.82f, h * 0.16f)
            )

            // Warm subtle smoky amber refraction on upper-left (echoes glass bokeh)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF9B5A40).copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.12f, h * 0.22f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.12f, h * 0.22f)
            )

            // Soft center frosted mist bloom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        FrostedWhite.copy(alpha = 0.11f),
                        FrostedWhite.copy(alpha = 0.03f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.48f, h * 0.46f),
                    radius = w * 0.92f
                ),
                radius = w * 0.92f,
                center = Offset(w * 0.48f, h * 0.46f)
            )

            // Cool deep smoky vignette accent near lower-left
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3E4B47).copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.18f, h * 0.82f),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.18f, h * 0.82f)
            )
        }

        // Translucent frosted glass sheen layer for crisp foreground readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to FrostedWhite.copy(alpha = 0.05f),
                        0.28f to FrostedSurface.copy(alpha = 0.28f),
                        0.68f to IronObsidian.copy(alpha = 0.56f),
                        1.0f to IronObsidian.copy(alpha = 0.82f)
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

    val infinite = rememberInfiniteTransition(label = "opening_glow")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val iconScale by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "icon_scale"
    )

    val iconPreview = if (isPreview) {
        painterResource(R.drawable.ic_frosted_gym_icon_1798794750398)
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
            posterResId = R.drawable.ex_poster_chest_press,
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
            // Top HUD: Glowing Icon + Title + Phonk Sound toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(FrostedSurface)
                        .border(1.dp, FrostedBorder, RoundedCornerShape(50))
                        .padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .scale(iconScale)
                            .clip(CircleShape)
                            .background(FrostedSurface)
                            .border(1.2.dp, FrostedWhite.copy(alpha = 0.45f + 0.45f * glowPulse), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = R.drawable.ic_frosted_gym_icon_1798794750398,
                            contentDescription = "Jimku Polam frosted icon",
                            placeholder = iconPreview,
                            error = iconPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "JIMKU POLAM",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            ),
                            color = Color.White
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = NeonVolt,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = if (muted) "PHONK MUTED" else "PHONK INTRO • 16S",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = NeonVolt
                            )
                        }
                    }
                }

                // Mute / Unmute Audio Pill
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(IronObsidian.copy(alpha = 0.78f))
                        .border(1.dp, if (muted) Color.White.copy(alpha = 0.35f) else NeonVolt, RoundedCornerShape(50))
                        .clickable { muted = !muted }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("splash_sound_toggle_btn"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (muted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (muted) "Unmute phonk intro music" else "Mute phonk intro music",
                        tint = if (muted) Color.White else NeonVolt,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (muted) "OFF" else "ON",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (muted) Color.White else NeonVolt
                    )
                }
            }

            // Bottom HUD: Random-language meaning card + 16s progress bar + Skip button
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(IronSurface.copy(alpha = 0.84f))
                        .border(1.dp, NeonVolt.copy(alpha = 0.35f + 0.3f * glowPulse), RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("splash_meaning_card"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "JIMKU POLAM MEANS",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                            color = EmberAmber,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SteelCyan.copy(alpha = 0.18f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = SteelCyan,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = greeting.language,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = SteelCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = greeting.nativeText,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = NeonVolt.copy(alpha = 0.86f + 0.14f * glowPulse),
                        textAlign = TextAlign.Center
                    )
                    if (greeting.transliteration != null) {
                        Text(
                            text = "${greeting.transliteration} • ${greeting.englishMeaning}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center
                        )
                    } else if (greeting.language != "English") {
                        Text(
                            text = greeting.englishMeaning,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Full-width frosted progress track
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(FrostedWhite.copy(alpha = 0.22f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = introProgress.coerceIn(0.03f, 1f))
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                Brush.horizontalGradient(listOf(FrostedWhite.copy(alpha = 0.65f), FrostedWhite))
                            )
                    )
                }

                // Bottom row: Exit to Login hint + Enter button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(FrostedSurface)
                            .border(1.dp, FrostedBorder, RoundedCornerShape(50))
                            .clickable(onClick = onExitToLogin)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("splash_exit_to_login_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Exit opening page to login screen",
                            tint = FrostedWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "EXIT TO LOGIN",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp),
                            color = FrostedWhite
                        )
                    }

                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(FrostedWhite)
                            .clickable(onClick = onFinished)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("splash_skip_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ENTER",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.6.sp),
                            color = IronObsidian
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Skip opening video and enter app",
                            tint = IronObsidian,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = "Tap anywhere on the screen to go to Login",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.5.sp),
                    color = FrostedWhite.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
