package com.example.data

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class DistortionWave(
    val id: Long = System.currentTimeMillis(),
    val x: Float,
    val y: Float
)

object DistortionWaveManager {
    private val _waveEvents = MutableSharedFlow<DistortionWave>(extraBufferCapacity = 16)
    val waveEvents: SharedFlow<DistortionWave> = _waveEvents.asSharedFlow()

    fun triggerWave(x: Float, y: Float) {
        _waveEvents.tryEmit(DistortionWave(x = x, y = y))
    }
}
