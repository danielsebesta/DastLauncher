package dev.sebesta.dastlauncher.data.usagebreaker

import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

interface UsageBreakerPauseSettings {
    val pauseLength: StateFlow<Duration>

    suspend fun setPauseLength(length: Duration)

    companion object {
        val DEFAULT_PAUSE_LENGTH: Duration = 5.seconds

        val PAUSE_LENGTH_RANGE_SECONDS: LongRange = 1L..60L
    }
}
