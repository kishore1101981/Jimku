package com.example.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.sqrt

enum class SensorAvailability {
    PERMISSION_REQUIRED,
    ACTIVE,
    NO_HARDWARE_SENSOR
}

data class PhoneSensorState(
    val stepsToday: Long = 0L,
    val stepStatus: SensorAvailability = SensorAvailability.PERMISSION_REQUIRED,
    val stepSourceLabel: String = "Permission needed",
    val hasStepHardware: Boolean = false,
    val usingAccelerometerFallback: Boolean = false,
    val heartRateBpm: Long = 0L,
    val hrStatus: SensorAvailability = SensorAvailability.PERMISSION_REQUIRED,
    val hrSourceLabel: String = "Permission needed",
    val hasHrHardware: Boolean = false,
    val lastUpdatedEpochMs: Long = 0L
)

/**
 * Captures real steps and heart rate directly from the phone's hardware sensors.
 * - Steps: TYPE_STEP_COUNTER (preferred, daily baseline persisted per date) →
 *          TYPE_STEP_DETECTOR → TYPE_ACCELEROMETER motion peak detector fallback.
 * - Heart Rate: TYPE_HEART_RATE strictly from hardware sensor (never simulated).
 */
class PhoneSensorTracker(private val context: Context) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(SensorManager::class.java)
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val stepCounterSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val stepDetectorSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
    private val accelerometerSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val heartRateSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_HEART_RATE)

    private val _state = MutableStateFlow(buildInitialState())
    val state: StateFlow<PhoneSensorState> = _state.asStateFlow()

    private var registered = false
    private var lastAccelMagnitude = SensorManager.GRAVITY_EARTH.toDouble()
    private var smoothedDelta = 0.0
    private var lastStepPeakMs = 0L
    private var inPeak = false

    private fun buildInitialState(): PhoneSensorState {
        val todayKey = IronCoreRepository.todayDateKey()
        val savedDate = prefs.getString(KEY_DATE, null)
        val savedSteps = if (savedDate == todayKey) prefs.getLong(KEY_TODAY_STEPS, 0L) else 0L
        val activityGranted = hasActivityRecognitionPermission(appContext)
        val bodySensorsGranted = hasBodySensorsPermission(appContext)
        val hasHardwareSteps = stepCounterSensor != null || stepDetectorSensor != null
        val canTrackSteps = hasHardwareSteps || accelerometerSensor != null

        val stepStatus = when {
            hasHardwareSteps && !activityGranted -> SensorAvailability.PERMISSION_REQUIRED
            canTrackSteps -> SensorAvailability.ACTIVE
            else -> SensorAvailability.NO_HARDWARE_SENSOR
        }
        val stepSource = when {
            hasHardwareSteps && !activityGranted -> "Grant motion access"
            stepCounterSensor != null -> "Step counter"
            stepDetectorSensor != null -> "Step detector"
            accelerometerSensor != null -> "Motion sensor"
            else -> "Unavailable"
        }

        val hrStatus = when {
            heartRateSensor == null -> SensorAvailability.NO_HARDWARE_SENSOR
            !bodySensorsGranted -> SensorAvailability.PERMISSION_REQUIRED
            else -> SensorAvailability.ACTIVE
        }
        val hrSource = when {
            heartRateSensor == null -> "No built-in HR sensor"
            !bodySensorsGranted -> "Grant sensor access"
            else -> "Optical HR sensor"
        }

        return PhoneSensorState(
            stepsToday = savedSteps,
            stepStatus = stepStatus,
            stepSourceLabel = stepSource,
            hasStepHardware = hasHardwareSteps,
            usingAccelerometerFallback = !hasHardwareSteps && accelerometerSensor != null,
            heartRateBpm = 0L,
            hrStatus = hrStatus,
            hrSourceLabel = hrSource,
            hasHrHardware = heartRateSensor != null
        )
    }

    fun start() {
        val sm = sensorManager ?: return
        if (registered) stop()

        val activityGranted = hasActivityRecognitionPermission(appContext)
        val bodySensorsGranted = hasBodySensorsPermission(appContext)

        var stepStatus = SensorAvailability.NO_HARDWARE_SENSOR
        var stepSource = "Unavailable"
        var usingAccelFallback = false

        when {
            stepCounterSensor != null -> {
                if (activityGranted) {
                    sm.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI)
                    stepStatus = SensorAvailability.ACTIVE
                    stepSource = "Step counter"
                } else {
                    stepStatus = SensorAvailability.PERMISSION_REQUIRED
                    stepSource = "Grant motion access"
                }
            }
            stepDetectorSensor != null -> {
                if (activityGranted) {
                    sm.registerListener(this, stepDetectorSensor, SensorManager.SENSOR_DELAY_UI)
                    stepStatus = SensorAvailability.ACTIVE
                    stepSource = "Step detector"
                } else {
                    stepStatus = SensorAvailability.PERMISSION_REQUIRED
                    stepSource = "Grant motion access"
                }
            }
            accelerometerSensor != null -> {
                sm.registerListener(this, accelerometerSensor, SensorManager.SENSOR_DELAY_GAME)
                stepStatus = SensorAvailability.ACTIVE
                stepSource = "Motion sensor"
                usingAccelFallback = true
            }
        }

        var hrStatus = SensorAvailability.NO_HARDWARE_SENSOR
        var hrSource = "No built-in HR sensor"
        if (heartRateSensor != null) {
            if (bodySensorsGranted) {
                sm.registerListener(this, heartRateSensor, SensorManager.SENSOR_DELAY_NORMAL)
                hrStatus = SensorAvailability.ACTIVE
                hrSource = "Optical HR sensor"
            } else {
                hrStatus = SensorAvailability.PERMISSION_REQUIRED
                hrSource = "Grant sensor access"
            }
        }

        registered = true
        val todayKey = IronCoreRepository.todayDateKey()
        val savedDate = prefs.getString(KEY_DATE, null)
        val savedSteps = if (savedDate == todayKey) prefs.getLong(KEY_TODAY_STEPS, 0L) else 0L

        _state.value = _state.value.copy(
            stepsToday = savedSteps,
            stepStatus = stepStatus,
            stepSourceLabel = stepSource,
            hasStepHardware = stepCounterSensor != null || stepDetectorSensor != null,
            usingAccelerometerFallback = usingAccelFallback,
            hrStatus = hrStatus,
            hrSourceLabel = hrSource,
            hasHrHardware = heartRateSensor != null
        )
    }

    fun stop() {
        if (!registered) return
        try {
            sensorManager?.unregisterListener(this)
        } catch (_: Exception) {
        }
        registered = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        val todayKey = IronCoreRepository.todayDateKey()
        val nowMs = System.currentTimeMillis()

        when (event.sensor.type) {
            Sensor.TYPE_STEP_COUNTER -> {
                val rawSinceBoot = event.values.firstOrNull()?.toLong() ?: return
                val savedDate = prefs.getString(KEY_DATE, null)
                var baseline = prefs.getLong(KEY_COUNTER_BASELINE, -1L)
                if (savedDate != todayKey || baseline < 0L || rawSinceBoot < baseline) {
                    baseline = rawSinceBoot
                    prefs.edit()
                        .putString(KEY_DATE, todayKey)
                        .putLong(KEY_COUNTER_BASELINE, baseline)
                        .putLong(KEY_TODAY_STEPS, 0L)
                        .apply()
                }
                val computedSteps = (rawSinceBoot - baseline).coerceAtLeast(0L)
                prefs.edit().putLong(KEY_TODAY_STEPS, computedSteps).apply()
                _state.value = _state.value.copy(
                    stepsToday = computedSteps,
                    stepStatus = SensorAvailability.ACTIVE,
                    stepSourceLabel = "Step counter",
                    lastUpdatedEpochMs = nowMs
                )
            }

            Sensor.TYPE_STEP_DETECTOR -> {
                val inc = (event.values.firstOrNull()?.toLong() ?: 1L).coerceAtLeast(1L)
                incrementTodaySteps(todayKey, inc, "Step detector", nowMs)
            }

            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0].toDouble()
                val y = event.values[1].toDouble()
                val z = event.values[2].toDouble()
                val magnitude = sqrt(x * x + y * y + z * z)
                val delta = magnitude - lastAccelMagnitude
                lastAccelMagnitude = magnitude
                smoothedDelta = smoothedDelta * 0.72 + delta * 0.28

                // Filtered walking-cadence peak detector (prevents micro-jitter false counts)
                if (smoothedDelta > STEP_PEAK_THRESHOLD && !inPeak && (nowMs - lastStepPeakMs) >= MIN_STEP_INTERVAL_MS) {
                    inPeak = true
                    lastStepPeakMs = nowMs
                    incrementTodaySteps(todayKey, 1L, "Motion sensor", nowMs)
                } else if (smoothedDelta < STEP_VALLEY_THRESHOLD) {
                    inPeak = false
                }
            }

            Sensor.TYPE_HEART_RATE -> {
                val bpm = event.values.firstOrNull()?.toLong() ?: return
                if (bpm in 30L..240L) {
                    _state.value = _state.value.copy(
                        heartRateBpm = bpm,
                        hrStatus = SensorAvailability.ACTIVE,
                        hrSourceLabel = "Optical HR sensor",
                        lastUpdatedEpochMs = nowMs
                    )
                }
            }
        }
    }

    private fun incrementTodaySteps(todayKey: String, delta: Long, source: String, nowMs: Long) {
        val savedDate = prefs.getString(KEY_DATE, null)
        val current = if (savedDate == todayKey) prefs.getLong(KEY_TODAY_STEPS, 0L) else 0L
        val next = current + delta
        prefs.edit()
            .putString(KEY_DATE, todayKey)
            .putLong(KEY_TODAY_STEPS, next)
            .apply()
        _state.value = _state.value.copy(
            stepsToday = next,
            stepStatus = SensorAvailability.ACTIVE,
            stepSourceLabel = source,
            lastUpdatedEpochMs = nowMs
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op; sensor accuracy handled naturally by valid range checks
    }

    companion object {
        private const val PREFS_NAME = "jimku_phone_sensors"
        private const val KEY_DATE = "sensor_date"
        private const val KEY_COUNTER_BASELINE = "step_counter_baseline"
        private const val KEY_TODAY_STEPS = "today_steps"
        private const val STEP_PEAK_THRESHOLD = 1.65
        private const val STEP_VALLEY_THRESHOLD = 0.35
        private const val MIN_STEP_INTERVAL_MS = 320L

        fun requiredPermissions(): Array<String> = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(Manifest.permission.ACTIVITY_RECOGNITION)
            }
            add(Manifest.permission.BODY_SENSORS)
        }.toTypedArray()

        fun hasActivityRecognitionPermission(context: Context): Boolean =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }

        fun hasBodySensorsPermission(context: Context): Boolean =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BODY_SENSORS
            ) == PackageManager.PERMISSION_GRANTED
    }
}
