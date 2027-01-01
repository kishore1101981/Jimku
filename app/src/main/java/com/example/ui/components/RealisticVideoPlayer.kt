package com.example.ui.components

import android.content.Context
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.view.Surface
import android.view.TextureView
import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.StickFigureAnim
import com.example.ui.theme.IronObsidian
import com.example.ui.theme.NeonVolt

/**
 * Hardware-accelerated TextureView video player preserving original video sharpness
 * and aspect ratio (exact CENTER_CROP matrix so frames never stretch in portrait or landscape).
 */
@Composable
fun RealisticVideoPlayer(
    @RawRes videoResId: Int,
    modifier: Modifier = Modifier,
    customVideoPath: String? = null,
    @DrawableRes posterResId: Int? = null,
    playing: Boolean = true,
    muted: Boolean = true,
    speedMultiplier: Float = 1f,
    looping: Boolean = true,
    onProgressFraction: ((Float) -> Unit)? = null,
    onCompleted: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isPreview = LocalInspectionMode.current

    if (isPreview) {
        Box(modifier = modifier.background(IronObsidian)) {
            if (posterResId != null) {
                Image(
                    painter = painterResource(posterResId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        return
    }

    val effectiveCustomPath = remember(customVideoPath) {
        customVideoPath?.takeIf { path ->
            val f = java.io.File(path)
            f.exists() && f.length() > 0L
        }
    }
    val sourceKey = effectiveCustomPath ?: "res:$videoResId"

    var firstFrameRendered by remember(sourceKey) { mutableStateOf(false) }
    var mediaPlayerRef by remember(sourceKey) { mutableStateOf<MediaPlayer?>(null) }
    var textureViewRef by remember { mutableStateOf<TextureView?>(null) }
    var videoWidth by remember(sourceKey) { mutableStateOf(720) }
    var videoHeight by remember(sourceKey) { mutableStateOf(1280) }
    var isLifecycleResumed by remember { mutableStateOf(true) }

    fun applyCenterCrop(tv: TextureView, vw: Int, vh: Int) {
        val viewW = tv.width.toFloat()
        val viewH = tv.height.toFloat()
        if (viewW <= 0f || viewH <= 0f || vw <= 0 || vh <= 0) return

        val videoRatio = vw.toFloat() / vh.toFloat()
        val viewRatio = viewW / viewH
        var scaleX = 1f
        var scaleY = 1f
        if (videoRatio > viewRatio) {
            scaleX = videoRatio / viewRatio
        } else {
            scaleY = viewRatio / videoRatio
        }
        val pivotX = viewW / 2f
        val pivotY = viewH / 2f
        val matrix = Matrix().apply {
            setScale(scaleX, scaleY, pivotX, pivotY)
        }
        tv.setTransform(matrix)
    }

    fun applySpeed(mp: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val safeSpeed = speed.coerceIn(0.4f, 2.0f)
                val params = PlaybackParams().setSpeed(safeSpeed)
                mp.playbackParams = params
                if (!playing || !isLifecycleResumed) {
                    mp.pause()
                }
            } catch (_: Exception) {
                // Some OEM codecs ignore speed updates until prepared/started
            }
        }
    }

    // Track pause/resume so video stops cleanly when app is backgrounded
    DisposableEffect(lifecycleOwner, mediaPlayerRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    isLifecycleResumed = false
                    try {
                        mediaPlayerRef?.takeIf { it.isPlaying }?.pause()
                    } catch (_: Exception) {
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    isLifecycleResumed = true
                    try {
                        if (playing) {
                            mediaPlayerRef?.let { mp ->
                                if (!mp.isPlaying) mp.start()
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Sync play/pause toggle
    LaunchedEffect(playing, mediaPlayerRef, isLifecycleResumed) {
        val mp = mediaPlayerRef ?: return@LaunchedEffect
        try {
            if (playing && isLifecycleResumed) {
                if (!mp.isPlaying) mp.start()
                applySpeed(mp, speedMultiplier)
            } else {
                if (mp.isPlaying) mp.pause()
            }
        } catch (_: Exception) {
        }
    }

    // Sync mute toggle
    LaunchedEffect(muted, mediaPlayerRef) {
        val vol = if (muted) 0f else 1f
        try {
            mediaPlayerRef?.setVolume(vol, vol)
        } catch (_: Exception) {
        }
    }

    // Sync speed multiplier
    LaunchedEffect(speedMultiplier, mediaPlayerRef) {
        val mp = mediaPlayerRef ?: return@LaunchedEffect
        applySpeed(mp, speedMultiplier)
    }

    // Optional playback progress callback
    LaunchedEffect(onProgressFraction, mediaPlayerRef, playing) {
        if (onProgressFraction == null) return@LaunchedEffect
        while (playing) {
            try {
                val mp = mediaPlayerRef
                if (mp != null && mp.duration > 0) {
                    onProgressFraction((mp.currentPosition.toFloat() / mp.duration.toFloat()).coerceIn(0f, 1f))
                }
            } catch (_: Exception) {
            }
            kotlinx.coroutines.delay(60L)
        }
    }

    DisposableEffect(sourceKey) {
        onDispose {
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

    Box(modifier = modifier.background(IronObsidian)) {
        if (posterResId != null && effectiveCustomPath == null) {
            Image(
                painter = painterResource(posterResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (firstFrameRendered) 0f else 1f)
            )
        }

        androidx.compose.runtime.key(sourceKey) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    TextureView(ctx).apply {
                        textureViewRef = this
                        isOpaque = false
                        isClickable = false
                        isFocusable = false
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                                startVideo(
                                    context = ctx,
                                    videoResId = videoResId,
                                    customVideoPath = effectiveCustomPath,
                                    surface = Surface(surface),
                                    muted = muted,
                                    looping = looping,
                                    autoPlay = playing && isLifecycleResumed,
                                    speed = speedMultiplier,
                                    onSizeKnown = { vw, vh ->
                                        videoWidth = vw
                                        videoHeight = vh
                                        applyCenterCrop(this@apply, vw, vh)
                                    },
                                    onReady = { mp ->
                                        mediaPlayerRef = mp
                                    },
                                    onFirstFrame = {
                                        firstFrameRendered = true
                                    },
                                    onCompleted = onCompleted
                                )
                            }

                            override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
                                applyCenterCrop(this@apply, videoWidth, videoHeight)
                            }

                            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                                try {
                                    mediaPlayerRef?.release()
                                } catch (_: Exception) {
                                }
                                mediaPlayerRef = null
                                return true
                            }

                            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
                                if (!firstFrameRendered) {
                                    firstFrameRendered = true
                                }
                            }
                        }
                    }
                },
                update = { tv ->
                    applyCenterCrop(tv, videoWidth, videoHeight)
                }
            )
        }
    }
}

private fun startVideo(
    context: Context,
    @RawRes videoResId: Int,
    customVideoPath: String?,
    surface: Surface,
    muted: Boolean,
    looping: Boolean,
    autoPlay: Boolean,
    speed: Float,
    onSizeKnown: (Int, Int) -> Unit,
    onReady: (MediaPlayer) -> Unit,
    onFirstFrame: () -> Unit,
    onCompleted: (() -> Unit)?
) {
    val mp = MediaPlayer()
    var usingCustom = false
    try {
        mp.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                .build()
        )
        if (!customVideoPath.isNullOrBlank() && java.io.File(customVideoPath).exists()) {
            try {
                mp.setDataSource(customVideoPath)
                usingCustom = true
            } catch (_: Exception) {
                mp.reset()
                usingCustom = false
            }
        }
        if (!usingCustom) {
            val afd = try {
                context.resources.openRawResourceFd(videoResId)
            } catch (_: Exception) {
                null
            }
            if (afd == null) {
                try { mp.release() } catch (_: Exception) {}
                return
            }
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
        }
        mp.setSurface(surface)
        mp.isLooping = looping
        val vol = if (muted) 0f else 1f
        mp.setVolume(vol, vol)
        mp.setOnVideoSizeChangedListener { _, vw, vh ->
            if (vw > 0 && vh > 0) onSizeKnown(vw, vh)
        }
        mp.setOnInfoListener { _, what, _ ->
            if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                onFirstFrame()
            }
            false
        }
        mp.setOnErrorListener { _, _, _ ->
            if (usingCustom) {
                try { mp.release() } catch (_: Exception) {}
                startVideo(
                    context = context,
                    videoResId = videoResId,
                    customVideoPath = null,
                    surface = surface,
                    muted = muted,
                    looping = looping,
                    autoPlay = autoPlay,
                    speed = speed,
                    onSizeKnown = onSizeKnown,
                    onReady = onReady,
                    onFirstFrame = onFirstFrame,
                    onCompleted = onCompleted
                )
            }
            true
        }
        mp.setOnCompletionListener {
            onCompleted?.invoke()
        }
        mp.setOnPreparedListener { prepared ->
            if (prepared.videoWidth > 0 && prepared.videoHeight > 0) {
                onSizeKnown(prepared.videoWidth, prepared.videoHeight)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && speed != 1f) {
                try {
                    prepared.playbackParams = PlaybackParams().setSpeed(speed.coerceIn(0.4f, 2.0f))
                } catch (_: Exception) {
                }
            }
            onReady(prepared)
            if (autoPlay) {
                prepared.start()
            }
        }
        mp.prepareAsync()
    } catch (_: Exception) {
        try { mp.release() } catch (_: Exception) {}
        if (usingCustom) {
            startVideo(
                context = context,
                videoResId = videoResId,
                customVideoPath = null,
                surface = surface,
                muted = muted,
                looping = looping,
                autoPlay = autoPlay,
                speed = speed,
                onSizeKnown = onSizeKnown,
                onReady = onReady,
                onFirstFrame = onFirstFrame,
                onCompleted = onCompleted
            )
        }
    }
}

/**
 * Full-quality realistic video guide used in exercise details, form dialogs, and PR sheets.
 */
@Composable
fun RealisticExerciseVideoGuide(
    anim: StickFigureAnim,
    modifier: Modifier = Modifier,
    playing: Boolean = true,
    speedMultiplier: Float = 1f,
    showPhaseBadge: Boolean = true,
    accentColor: Color = NeonVolt
) {
    val clip = remember(anim) { ExerciseVideoAssets.clipFor(anim) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(IronObsidian)
    ) {
        RealisticVideoPlayer(
            videoResId = clip.videoResId,
            posterResId = clip.posterResId,
            playing = playing,
            muted = true,
            speedMultiplier = speedMultiplier,
            looping = true,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle readability vignette at edges
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.25f),
                        0.28f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.52f)
                    )
                )
        )

        if (showPhaseBadge) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(IronObsidian.copy(alpha = 0.78f))
                    .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = clip.categoryTag,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = accentColor
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(IronObsidian.copy(alpha = 0.78f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (playing) accentColor else Color.Gray)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (!playing) "PAUSED" else if (speedMultiplier != 1f) "${speedMultiplier}× HD" else "HD LOOP",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    color = if (playing) Color.White else Color.LightGray
                )
            }
        }
    }
}

/**
 * Lightweight, razor-sharp realistic photo frame thumbnail for scrollable exercise lists
 * and mini-previews — avoids spawning dozens of hardware video decoders while scrolling.
 */
@Composable
fun RealisticExerciseThumbnail(
    anim: StickFigureAnim,
    modifier: Modifier = Modifier,
    accentColor: Color = NeonVolt,
    showPlayBadge: Boolean = true,
    contentDescription: String? = null
) {
    val clip = remember(anim) { ExerciseVideoAssets.clipFor(anim) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF1A222B))
    ) {
        BiomechanicsMotionGuide(
            anim = anim,
            playing = false,
            animated = false,
            compact = true,
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.68f to Color.Transparent,
                        1.0f to IronObsidian.copy(alpha = 0.50f)
                    )
                )
        )
        if (showPlayBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(IronObsidian.copy(alpha = 0.85f))
                    .border(1.dp, accentColor.copy(alpha = 0.75f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = contentDescription ?: "View ${clip.label} form guide",
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
