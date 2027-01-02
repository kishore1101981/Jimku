package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.ImageFormat
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.ui.theme.FrostedBorder
import com.example.ui.theme.GlassBlue
import com.example.ui.theme.GlassEmerald
import com.example.ui.theme.GlassRose
import com.example.ui.theme.LocalGymTheme
import kotlin.math.max

/**
 * Real rear-camera + flash optical PPG heart-rate capture.
 * Note: Android restricts under-display fingerprint scanners to system biometric auth only
 * and does not expose optical PPG data from them to third-party apps. This uses the real
 * rear camera red-chroma (V) channel with torch illumination to detect real systolic peaks.
 */
@Composable
fun CameraHeartRateDialog(
    onSaveBpm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val gymTheme = LocalGymTheme.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDenied by remember { mutableStateOf(false) }
    var measuring by remember { mutableStateOf(hasPermission) }
    var fingerDetected by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Place your fingertip gently over the rear camera & flash") }
    var currentBpm by remember { mutableIntStateOf(0) }
    var progress by remember { mutableFloatStateOf(0f) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var measurementComplete by remember { mutableStateOf(false) }
    val waveformSamples = remember { mutableStateListOf<Float>() }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        permissionDenied = !granted
        if (granted) measuring = true
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    DisposableEffect(hasPermission, measuring) {
        if (!hasPermission || !measuring || measurementComplete) {
            onDispose { }
        } else {
            val controller = RearCameraPpgController(
                context = context.applicationContext,
                onFrame = { contact, acValue, bpmEstimate, pct, err ->
                    if (err != null) {
                        errorText = err
                        statusText = err
                        measuring = false
                    } else {
                        fingerDetected = contact
                        progress = pct
                        if (contact) {
                            waveformSamples.add(acValue)
                            if (waveformSamples.size > 70) {
                                waveformSamples.removeAt(0)
                            }
                            if (bpmEstimate > 0) {
                                currentBpm = bpmEstimate
                                statusText = if (pct >= 1f) {
                                    "Measurement complete — $bpmEstimate bpm"
                                } else {
                                    "Detecting pulse… hold steady"
                                }
                                if (pct >= 1f) {
                                    measurementComplete = true
                                    measuring = false
                                }
                            } else {
                                statusText = "Hold finger steady over rear camera & flash…"
                            }
                        } else {
                            statusText = "Cover both the rear camera lens and flash lightly"
                        }
                    }
                }
            )
            controller.start()
            onDispose { controller.stop() }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = gymTheme.surface,
        titleContentColor = gymTheme.onSurface,
        textContentColor = gymTheme.onSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = GlassRose)
                Text("Heart Rate Capture", color = gymTheme.onSurface, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Honest note about Android's fingerprint scanner restriction
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassBlue.copy(alpha = 0.14f))
                        .border(1.dp, GlassBlue.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fingerprint,
                        contentDescription = null,
                        tint = GlassBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Android locks the in-display fingerprint sensor to system unlock only. This measures your real pulse optically via the rear camera and flash.",
                        style = MaterialTheme.typography.labelSmall,
                        color = gymTheme.onSurface.copy(alpha = 0.88f)
                    )
                }

                // Live BPM readout
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (currentBpm > 0) "$currentBpm" else "—",
                        style = MaterialTheme.typography.displayMedium,
                        color = if (currentBpm > 0) GlassRose else gymTheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "BPM",
                        style = MaterialTheme.typography.labelSmall,
                        color = gymTheme.onSurfaceVariant
                    )
                }

                // Real-time optical PPG waveform drawn directly from camera red-chroma samples
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF12181F))
                        .border(1.dp, if (fingerDetected) GlassRose.copy(alpha = 0.55f) else FrostedBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    if (waveformSamples.size >= 2) {
                        val samples = waveformSamples.toList()
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val minVal = samples.minOrNull() ?: 0f
                            val maxVal = samples.maxOrNull() ?: 1f
                            val span = max(0.4f, maxVal - minVal)
                            val path = Path()
                            val stepX = size.width / (samples.size - 1).coerceAtLeast(1)
                            samples.forEachIndexed { idx, v ->
                                val x = idx * stepX
                                val norm = ((v - minVal) / span).coerceIn(0f, 1f)
                                val y = size.height - norm * size.height
                                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }
                            drawPath(
                                path = path,
                                color = if (fingerDetected) GlassRose else GlassBlue,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxWidth().height(2.dp)) {
                                drawLine(
                                    color = Color.White.copy(alpha = 0.22f),
                                    start = Offset(0f, size.height / 2f),
                                    end = Offset(size.width, size.height / 2f),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    color = if (measurementComplete) GlassEmerald else GlassRose,
                    trackColor = gymTheme.onSurface.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                Text(
                    text = errorText ?: statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = when {
                        errorText != null -> GlassRose
                        measurementComplete -> GlassEmerald
                        else -> gymTheme.onSurface.copy(alpha = 0.85f)
                    }
                )

                if (permissionDenied) {
                    OutlinedButton(
                        onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("camera_hr_grant_permission_btn")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Allow Camera Access")
                    }
                } else if (!measuring && errorText == null && measurementComplete) {
                    OutlinedButton(
                        onClick = {
                            waveformSamples.clear()
                            currentBpm = 0
                            progress = 0f
                            measurementComplete = false
                            errorText = null
                            measuring = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("camera_hr_retry_btn")
                    ) {
                        Text("Measure Again")
                    }
                }
            }
        },
        confirmButton = {
            if (currentBpm in 35..200) {
                Button(
                    onClick = { onSaveBpm(currentBpm.toLong()) },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassEmerald, contentColor = Color.White),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("camera_hr_save_btn")
                ) {
                    Text("Save $currentBpm bpm", fontWeight = FontWeight.SemiBold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = gymTheme.onSurfaceVariant)
            }
        }
    )
}

private class RearCameraPpgController(
    private val context: Context,
    private val onFrame: (contact: Boolean, acSignal: Float, bpm: Int, progress: Float, error: String?) -> Unit
) {
    private val mainHandler = Handler(context.mainLooper)
    private var bgThread: HandlerThread? = null
    private var bgHandler: Handler? = null
    private var cameraDevice: CameraDevice? = null
    private var captureSession: CameraCaptureSession? = null
    private var imageReader: ImageReader? = null
    @Volatile private var stopped = false

    // Real optical PPG signal processing buffers
    private val recentChroma = ArrayDeque<Double>()
    private val shortAvgWindow = ArrayDeque<Double>()
    private val longAvgWindow = ArrayDeque<Double>()
    private val peakTimestamps = mutableListOf<Long>()
    private var prevAc = 0.0
    private var rising = false
    private var lastPeakMs = 0L
    private var contactStartMs = 0L

    @SuppressLint("MissingPermission")
    fun start() {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: run {
            postResult(false, 0f, 0, 0f, "Camera service unavailable on this device.")
            return
        }
        val backCameraId = try {
            cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                facing == CameraCharacteristics.LENS_FACING_BACK && hasFlash
            } ?: cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING) ==
                    CameraCharacteristics.LENS_FACING_BACK
            }
        } catch (_: Exception) {
            null
        }
        if (backCameraId == null) {
            postResult(false, 0f, 0, 0f, "No rear camera found on this device.")
            return
        }

        val thread = HandlerThread("JimkuCameraPpg").also { it.start() }
        bgThread = thread
        val handler = Handler(thread.looper)
        bgHandler = handler

        val reader = ImageReader.newInstance(176, 144, ImageFormat.YUV_420_888, 2)
        imageReader = reader
        reader.setOnImageAvailableListener({ r ->
            val image = try { r.acquireLatestImage() } catch (_: Exception) { null } ?: return@setOnImageAvailableListener
            try {
                if (!stopped) processYuvFrame(image)
            } finally {
                image.close()
            }
        }, handler)

        try {
            cm.openCamera(backCameraId, object : CameraDevice.StateCallback() {
                override fun onOpened(camera: CameraDevice) {
                    if (stopped) {
                        camera.close()
                        return
                    }
                    cameraDevice = camera
                    startPreviewWithTorch(camera, reader, handler)
                }

                override fun onDisconnected(camera: CameraDevice) {
                    camera.close()
                    cameraDevice = null
                    postResult(false, 0f, 0, 0f, "Camera disconnected.")
                }

                override fun onError(camera: CameraDevice, error: Int) {
                    camera.close()
                    cameraDevice = null
                    postResult(false, 0f, 0, 0f, "Unable to open camera (code $error).")
                }
            }, handler)
        } catch (e: Exception) {
            postResult(false, 0f, 0, 0f, "Camera unavailable: ${e.message ?: "error"}")
        }
    }

    @Suppress("DEPRECATION")
    private fun startPreviewWithTorch(camera: CameraDevice, reader: ImageReader, handler: Handler) {
        try {
            val surface = reader.surface
            camera.createCaptureSession(
                listOf(surface),
                object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(session: CameraCaptureSession) {
                        if (stopped) {
                            session.close()
                            return
                        }
                        captureSession = session
                        try {
                            val req = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                                addTarget(surface)
                                set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO)
                                set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
                                set(CaptureRequest.FLASH_MODE, CaptureRequest.FLASH_MODE_TORCH)
                                set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_OFF)
                            }
                            session.setRepeatingRequest(req.build(), null, handler)
                        } catch (_: Exception) {
                            try {
                                val fallbackReq = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                                    addTarget(surface)
                                    set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON)
                                    set(CaptureRequest.FLASH_MODE, CaptureRequest.FLASH_MODE_TORCH)
                                }
                                session.setRepeatingRequest(fallbackReq.build(), null, handler)
                            } catch (_: Exception) {
                                postResult(false, 0f, 0, 0f, "Could not turn on camera flash.")
                            }
                        }
                    }

                    override fun onConfigureFailed(session: CameraCaptureSession) {
                        postResult(false, 0f, 0, 0f, "Camera configuration failed.")
                    }
                },
                handler
            )
        } catch (_: Exception) {
            postResult(false, 0f, 0, 0f, "Could not start optical capture.")
        }
    }

    private fun processYuvFrame(image: android.media.Image) {
        val width = image.width
        val height = image.height
        val yPlane = image.planes[0]
        val vPlane = image.planes[2]
        val yBuf = yPlane.buffer
        val vBuf = vPlane.buffer

        // Sample central 50% ROI using explicit rowStride and pixelStride (handles OEM padding safely)
        val yStartX = width / 4
        val yEndX = (width * 3) / 4
        val yStartY = height / 4
        val yEndY = (height * 3) / 4
        val yRowStride = yPlane.rowStride
        val yPixelStride = yPlane.pixelStride.coerceAtLeast(1)
        val yLimit = yBuf.limit()

        var ySum = 0L
        var yCount = 0
        var row = yStartY
        while (row < yEndY) {
            val rowOffset = row * yRowStride
            var col = yStartX
            while (col < yEndX) {
                val idx = rowOffset + col * yPixelStride
                if (idx in 0 until yLimit) {
                    ySum += (yBuf.get(idx).toInt() and 0xFF)
                    yCount++
                }
                col += 4
            }
            row += 4
        }
        val avgY = if (yCount > 0) ySum.toDouble() / yCount else 0.0

        val uvWidth = width / 2
        val uvHeight = height / 2
        val vStartX = uvWidth / 4
        val vEndX = (uvWidth * 3) / 4
        val vStartY = uvHeight / 4
        val vEndY = (uvHeight * 3) / 4
        val vRowStride = vPlane.rowStride
        val vPixelStride = vPlane.pixelStride.coerceAtLeast(1)
        val vLimit = vBuf.limit()

        var vSum = 0L
        var vCount = 0
        var vRow = vStartY
        while (vRow < vEndY) {
            val rowOffset = vRow * vRowStride
            var vCol = vStartX
            while (vCol < vEndX) {
                val idx = rowOffset + vCol * vPixelStride
                if (idx in 0 until vLimit) {
                    vSum += (vBuf.get(idx).toInt() and 0xFF)
                    vCount++
                }
                vCol += 2
            }
            vRow += 2
        }
        val avgV = if (vCount > 0) vSum.toDouble() / vCount else 0.0

        // Calibrated skin-over-flash contact check (reliable across skin tones & OEM torches)
        val hasContact = avgV >= 134.0 && avgY >= 20.0
        val nowMs = System.currentTimeMillis()
        if (!hasContact) {
            contactStartMs = 0L
            lastPeakMs = 0L
            rising = false
            prevAc = 0.0
            peakTimestamps.clear()
            shortAvgWindow.clear()
            longAvgWindow.clear()
            recentChroma.clear()
            postResult(false, 0f, 0, 0f, null)
            return
        }

        if (contactStartMs == 0L) contactStartMs = nowMs
        // Combine red-chroma and subtle luma shift for stronger pulse signal-to-noise ratio
        val ppgSample = avgV * 0.85 + avgY * 0.15
        recentChroma.addLast(ppgSample)
        if (recentChroma.size > 150) recentChroma.removeFirst()

        shortAvgWindow.addLast(ppgSample)
        if (shortAvgWindow.size > 3) shortAvgWindow.removeFirst()
        longAvgWindow.addLast(ppgSample)
        if (longAvgWindow.size > 24) longAvgWindow.removeFirst()

        val shortMa = shortAvgWindow.average()
        val longMa = longAvgWindow.average()
        val ac = shortMa - longMa

        // Systolic peak detection with physiological refractory window (40–185 BPM)
        if (ac > prevAc && ac > 0.03) {
            rising = true
        } else if (rising && ac < prevAc) {
            rising = false
            val sinceLast = nowMs - lastPeakMs
            if (lastPeakMs == 0L || sinceLast in 325L..1500L) {
                if (lastPeakMs > 0L) peakTimestamps.add(nowMs)
                lastPeakMs = nowMs
                if (peakTimestamps.size > 16) peakTimestamps.removeAt(0)
            } else if (sinceLast > 1500L) {
                lastPeakMs = nowMs
            }
        }
        prevAc = ac

        val intervals = mutableListOf<Long>()
        for (k in 1 until peakTimestamps.size) {
            val dt = peakTimestamps[k] - peakTimestamps[k - 1]
            if (dt in 325L..1500L) intervals.add(dt)
        }
        val bpm = if (intervals.size >= 3) {
            val sorted = intervals.sorted()
            val medianMs = sorted[sorted.size / 2]
            (60_000.0 / medianMs).toInt().coerceIn(40, 185)
        } else {
            0
        }

        val elapsedFrac = ((nowMs - contactStartMs) / 10_000f).coerceIn(0f, 1f)
        val beatFrac = (intervals.size / 6f).coerceIn(0f, 1f)
        val pct = if (bpm > 0 && intervals.size >= 4) max(elapsedFrac, beatFrac) else (elapsedFrac * 0.7f)
        postResult(true, ac.toFloat(), bpm, pct, null)
    }

    private fun postResult(contact: Boolean, acSignal: Float, bpm: Int, progress: Float, error: String?) {
        if (stopped) return
        mainHandler.post {
            if (!stopped) onFrame(contact, acSignal, bpm, progress, error)
        }
    }

    fun stop() {
        stopped = true
        try { captureSession?.stopRepeating() } catch (_: Exception) {}
        try { captureSession?.close() } catch (_: Exception) {}
        captureSession = null
        try { cameraDevice?.close() } catch (_: Exception) {}
        cameraDevice = null
        try { imageReader?.close() } catch (_: Exception) {}
        imageReader = null
        try { bgThread?.quitSafely() } catch (_: Exception) {}
        bgThread = null
        bgHandler = null
    }
}
