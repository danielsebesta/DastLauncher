package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.ProfilePauseResult
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerDecision
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerGate
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerRepository
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.seconds

private val ResumeTimeout = 10.seconds

internal class LaunchCoordinator(
    private val appIndex: AppIndexRepository,
    private val launcher: AppLauncher,
    private val usageBreaker: UsageBreakerRepository,
    private val scope: CoroutineScope,
    private val onUnavailable: (AppEntry) -> Unit,
    private val onPausedAppTapped: (AppEntryId) -> Unit,
    private val onBreakerPause: (AppEntry, SourceBounds?) -> Unit,
    private val onStarted: (AppEntry) -> Unit = {},
) {
    fun launch(app: AppEntry, bounds: SourceBounds?) {
        val index = appIndex.index.value
        val entry = index.entryOf(app.id)
        when {
            entry == null -> unavailable(app)
            entry.isProfilePaused && index.canPauseProfiles -> onPausedAppTapped(entry.id)
            else -> openOrPause(entry, bounds)
        }
    }

    fun launchNow(app: AppEntry, bounds: SourceBounds?) {
        val entry = appIndex.index.value.entryOf(app.id) ?: return unavailable(app)
        start(entry, bounds)
    }

    fun openAppInfo(app: AppEntry) {
        val entry = appIndex.index.value.entryOf(app.id) ?: return unavailable(app)
        if (!launcher.openAppInfo(entry.id, sourceBounds = null)) unavailable(entry)
    }

    fun resumeAndLaunch(id: AppEntryId) {
        scope.launch {
            val requested = appIndex.setProfilePaused(id.profileSerial, paused = false)
            if (requested != ProfilePauseResult.Requested) return@launch
            val resumed = withTimeoutOrNull(ResumeTimeout) {
                appIndex.index.first { index -> index.entryOf(id)?.isProfilePaused == false }
            }
            resumed?.entryOf(id)?.let { openOrPause(it, bounds = null) }
        }
    }

    private fun openOrPause(entry: AppEntry, bounds: SourceBounds?) {
        val decision = UsageBreakerGate.decide(entry, usageBreaker.flaggedApps.value)
        if (decision == UsageBreakerDecision.ShowPause) {
            onBreakerPause(entry, bounds)
        } else {
            start(entry, bounds)
        }
    }

    private fun start(entry: AppEntry, bounds: SourceBounds?) {
        if (launcher.launch(entry.id, bounds)) {
            onStarted(entry)
            appIndex.markLaunched(entry.id)
        } else {
            unavailable(entry)
        }
    }

    private fun unavailable(entry: AppEntry) {
        onUnavailable(entry)
        appIndex.recheckPackage(entry.id.packageName, entry.id.profileSerial)
    }
}
