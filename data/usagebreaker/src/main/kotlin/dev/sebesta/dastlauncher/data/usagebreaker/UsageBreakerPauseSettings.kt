package dev.sebesta.dastlauncher.data.usagebreaker

import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * The configurable pause length (parity row T5): how long the pause screen holds before "Open anyway" unlocks.
 * Separate from [UsageBreakerRepository] so the launch path's fakes keep compiling while the settings surface
 * injects only this.
 */
interface UsageBreakerPauseSettings {
    /** The pause shown before a flagged app opens; [DEFAULT_PAUSE_LENGTH] until the user changes it. */
    val pauseLength: StateFlow<Duration>

    /** Sets the pause length, clamped to [PAUSE_LENGTH_RANGE_SECONDS]; whole seconds are stored. */
    suspend fun setPauseLength(length: Duration)

    companion object {
        /** Long enough to break the tap habit, short enough not to be a wall. */
        val DEFAULT_PAUSE_LENGTH: Duration = 5.seconds

        /** The pause length the user may choose, in whole seconds. */
        val PAUSE_LENGTH_RANGE_SECONDS: LongRange = 1L..60L
    }
}
