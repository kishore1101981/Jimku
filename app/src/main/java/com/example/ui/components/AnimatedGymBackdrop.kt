package com.example.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.IntroVideoManager
import com.example.ui.theme.PineTealDeep
import com.example.ui.theme.SlateTealMid
import com.example.ui.theme.SlateTealMist
import com.example.ui.theme.SlateTealTop
import kotlinx.coroutines.delay

/**
 * Unified frosted Slate-Teal / Sage-Mist ambient backdrop matching the reference design.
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

            // Soft pale sage-mist luminous bloom behind top-right / center matching reference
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

            // Secondary gentle mist wash mid-left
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

            // Deep pine-teal grounding vignette at bottom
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
 * Full-screen opening video splash (plays bundled R.raw.jimku_intro_video or custom clip).
 * Voice-activated TTS has been removed. Displays the app name full-screen at the end of
 * the video and exits straight to the main page once finished.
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
    val currentOnFinished by rememberUpdatedState(onFinished)

    var muted by remember { mutableStateOf(false) }
    var videoStarted by remember { mutableStateOf(false) }
    var videoCompleted by remember { mutableStateOf(false) }
    var showAppNameReveal by remember { mutableStateOf(false) }
    var videoError by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var videoWidth by remember { mutableIntStateOf(0) }
    var videoHeight by remember { mutableIntStateOf(0) }

    val videoUri = remember(introSettings.activeCustomPath, context.packageName) {
        val custom = introSettings.activeCustomPath
        if (custom != null) {
            Uri.fromFile(java.io.File(custom))
        } else {
            Uri.parse("android.resource://${context.packageName}/${R.raw.jimku_intro_video}")
        }
    }

    // Apply mute/unmute directly to active MediaPlayer
    LaunchedEffect(muted, mediaPlayerRef) {
        val vol = if (muted) 0f else 1f
        try {
            mediaPlayerRef?.setVolume(vol, vol)
        } catch (_: Exception) {
        }
    }

    // Track video progress so we can show the smooth full-screen app name reveal at the end
    LaunchedEffect(mediaPlayerRef, videoStarted, videoCompleted) {
        while (!videoCompleted && !videoError) {
            val mp = mediaPlayerRef
            if (mp != null && videoStarted) {
                try {
                    val dur = mp.duration
                    val pos = mp.currentPosition
                    if (dur > 0) {
                        progress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                        if (dur - pos <= 1_400) {
                            showAppNameReveal = true
                        }
                    }
                } catch (_: Exception) {
                }
            }
            delay(80L)
        }
    }

    // On completion or error: show full-screen "Jimku Polam" briefly, then exit straight to main page
    LaunchedEffect(videoCompleted, videoError) {
        if (videoCompleted || videoError) {
            showAppNameReveal = true
            progress = 1f
            delay(1_250L)
            currentOnFinished()
        }
    }

    // Safety fallback if preview mode or video never initializes within 4s
    LaunchedEffect(isPreview) {
        if (isPreview) {
            showAppNameReveal = true
        } else {
            delay(4_500L)
            if (!videoStarted && !videoCompleted && !videoError) {
                videoError = true
            }
        }
    }

    // Lifecycle pause / resume / cleanup
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    try {
                        mediaPlayerRef?.let { if (it.isPlaying) it.pause() }
                    } catch (_: Exception) {
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    try {
                        mediaPlayerRef?.let {
                            if (videoStarted && !videoCompleted && !it.isPlaying) {
                                it.start()
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                mediaPlayerRef?.stop()
            } catch (_: Exception) {
            }
            try {
                mediaPlayerRef?.release()
            } catch (_: Exception) {
            }
            mediaPlayerRef = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PineTealDeep)
            .testTag("splash_video_container")
    ) {
        // Real video playback via TextureView + MediaPlayer with center-crop scaling
        if (!isPreview && !videoError) {
            AndroidView(
                factory = { ctx ->
                    TextureView(ctx).apply {
                        isOpaque = false
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                startMediaPlayer(
                                    context = ctx,
                                    surfaceTexture = surfaceTexture,
                                    textureView = this@apply,
                                    videoUri = videoUri,
                                    muted = muted,
                                    onCreated = { mp -> mediaPlayerRef = mp },
                                    onSizeKnown = { vw, vh ->
                                        videoWidth = vw
                                        videoHeight = vh
                                        applyCenterCrop(this@apply, vw, vh)
                                    },
                                    onStarted = { videoStarted = true },
                                    onCompleted = { videoCompleted = true },
                                    onError = { videoError = true }
                                )
                            }

                            override fun onSurfaceTextureSizeChanged(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                if (videoWidth > 0 && videoHeight > 0) {
                                    applyCenterCrop(this@apply, videoWidth, videoHeight)
                                }
                            }

                            override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                                try {
                                    mediaPlayerRef?.release()
                                } catch (_: Exception) {
                                }
                                mediaPlayerRef = null
                                return true
                            }

                            override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            FrostedGlassBackdrop(modifier = Modifier.fillMaxSize())
        }

        // Full-screen "Jimku Polam" brand reveal at the end of the opening video
        AnimatedVisibility(
            visible = showAppNameReveal,
            enter = fadeIn(animationSpec = tween(durationMillis = 550)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to SlateTealTop.copy(alpha = 0.88f),
                            0.5f to PineTealDeep.copy(alpha = 0.92f),
                            1.0f to Color(0xFF071D1F).copy(alpha = 0.96f)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.padding(horizontal = 32.dp)
                ) {
                    ThorThunderAppSymbol(
                        iconSize = 96.dp,
                        auraSize = 116.dp,
                        compactMode = false
                    )
                    Text(
                        text = "Jimku Polam",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 38.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Minimal edge controls: Mute/Unmute & Skip inside safe drawing padding
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PineTealDeep.copy(alpha = 0.58f))
                        .border(1.dp, Color.White.copy(alpha = 0.36f), CircleShape)
                        .clickable { muted = !muted }
                        .testTag("splash_sound_toggle_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (muted) {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        },
                        contentDescription = if (muted) "Unmute opening video" else "Mute opening video",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.24f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = progress.coerceIn(0.02f, 1f))
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(PineTealDeep.copy(alpha = 0.72f))
                            .border(1.dp, Color.White.copy(alpha = 0.42f), RoundedCornerShape(50))
                            .clickable(onClick = onFinished)
                            .padding(horizontal = 18.dp, vertical = 12.dp)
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
                            contentDescription = "Skip opening video",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun startMediaPlayer(
    context: android.content.Context,
    surfaceTexture: SurfaceTexture,
    textureView: TextureView,
    videoUri: Uri,
    muted: Boolean,
    onCreated: (MediaPlayer) -> Unit,
    onSizeKnown: (Int, Int) -> Unit,
    onStarted: () -> Unit,
    onCompleted: () -> Unit,
    onError: () -> Unit
) {
    try {
        val player = MediaPlayer()
        onCreated(player)
        player.setSurface(Surface(surfaceTexture))
        player.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                .build()
        )
        val vol = if (muted) 0f else 1f
        player.setVolume(vol, vol)
        player.isLooping = false
        player.setDataSource(context, videoUri)
        player.setOnVideoSizeChangedListener { _, vw, vh ->
            if (vw > 0 && vh > 0) {
                textureView.post { onSizeKnown(vw, vh) }
            }
        }
        player.setOnPreparedListener { mp ->
            val vw = mp.videoWidth
            val vh = mp.videoHeight
            if (vw > 0 && vh > 0) {
                textureView.post { onSizeKnown(vw, vh) }
            }
            mp.start()
            onStarted()
        }
        player.setOnCompletionListener {
            onCompleted()
        }
        player.setOnErrorListener { _, _, _ ->
            onError()
            true
        }
        player.prepareAsync()
    } catch (_: Exception) {
        onError()
    }
}

private fun applyCenterCrop(textureView: TextureView, videoWidth: Int, videoHeight: Int) {
    val viewWidth = textureView.width.toFloat()
    val viewHeight = textureView.height.toFloat()
    if (viewWidth <= 0f || viewHeight <= 0f || videoWidth <= 0 || videoHeight <= 0) return

    val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()
    val viewRatio = viewWidth / viewHeight

    val scaleX: Float
    val scaleY: Float
    if (videoRatio > viewRatio) {
        scaleX = videoRatio / viewRatio
        scaleY = 1f
    } else {
        scaleX = 1f
        scaleY = viewRatio / videoRatio
    }

    val matrix = Matrix()
    matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    textureView.setTransform(matrix)
}
