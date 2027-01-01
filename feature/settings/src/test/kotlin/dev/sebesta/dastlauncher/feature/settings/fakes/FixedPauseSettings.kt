package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration

internal object FixedPauseSettings : UsageBreakerPauseSettings {
    override val pauseLength: StateFlow<Duration> = MutableStateFlow(UsageBreakerPauseSettings.DEFAULT_PAUSE_LENGTH)

    override suspend fun setPauseLength(length: Duration) = Unit
}
