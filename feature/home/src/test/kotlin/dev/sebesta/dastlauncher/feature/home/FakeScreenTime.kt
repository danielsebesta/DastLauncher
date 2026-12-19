package dev.sebesta.dastlauncher.feature.home

import android.content.Intent
import dev.sebesta.dastlauncher.data.usage.ScreenTime
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration

internal class FakeScreenTime : ScreenTime {
    var accessGranted = false
    var minutes: Int? = null
    var screen: Intent? = null
    var settings: Intent = Intent()
    val screenTimeRequests = mutableListOf<String>()

    override fun hasUsageAccess(): Boolean = accessGranted

    override fun todayMinutes(packageName: String): Int? = minutes

    override fun screenTimeScreen(packageName: String): Intent? {
        screenTimeRequests += packageName
        return screen
    }

    override fun usageAccessSettings(): Intent = settings
}

internal class FakeUsageBreakerPauseSettings : UsageBreakerPauseSettings {
    val length = MutableStateFlow(UsageBreakerPauseSettings.DEFAULT_PAUSE_LENGTH)
    val writes = mutableListOf<Duration>()

    override val pauseLength: StateFlow<Duration> = length

    override suspend fun setPauseLength(length: Duration) {
        writes += length
        this.length.value = length
    }
}
