package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.ProfilePauseResult
import dev.sebesta.dastlauncher.feature.home.data.AppLauncher
import dev.sebesta.dastlauncher.feature.home.data.SourceBounds
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.seconds

private val ResumeTimeout = 10.seconds

/**
 * Opens apps through the app index: the entry says which profile it lives in, a launch clears its "New" tag, and a
 * launch that fails because the app is gone makes the index read that package again (app index spec rule 4).
 */
internal class LaunchCoordinator(
    private val appIndex: AppIndexRepository,
    private val launcher: AppLauncher,
    private val scope: CoroutineScope,
    private val onUnavailable: (AppEntry) -> Unit,
    private val onPausedAppTapped: (AppEntryId) -> Unit,
) {
    fun launch(app: AppEntry, bounds: SourceBounds?) {
        val index = appIndex.index.value
        val entry = index.entryOf(app.id)
        when {
            entry == null -> unavailable(app)

            // Without the home role the system cannot be asked to resume the profile, so it explains by itself.
            entry.isProfilePaused && index.canPauseProfiles -> onPausedAppTapped(entry.id)

            else -> start(entry, bounds)
        }
    }

    fun openAppInfo(app: AppEntry) {
        val entry = appIndex.index.value.entryOf(app.id) ?: return unavailable(app)
        if (!launcher.openAppInfo(entry.id, sourceBounds = null)) unavailable(entry)
    }

    /** Resumes the profile and opens the app once it is available; after [ResumeTimeout] nothing opens. */
    fun resumeAndLaunch(id: AppEntryId) {
        scope.launch {
            val requested = appIndex.setProfilePaused(id.profileSerial, paused = false)
            if (requested != ProfilePauseResult.Requested) return@launch
            val resumed = withTimeoutOrNull(ResumeTimeout) {
                appIndex.index.first { index -> index.entryOf(id)?.isProfilePaused == false }
            }
            resumed?.entryOf(id)?.let { start(it, bounds = null) }
        }
    }

    private fun start(entry: AppEntry, bounds: SourceBounds?) {
        if (launcher.launch(entry.id, bounds)) appIndex.markLaunched(entry.id) else unavailable(entry)
    }

    private fun unavailable(entry: AppEntry) {
        onUnavailable(entry)
        appIndex.recheckPackage(entry.id.packageName, entry.id.profileSerial)
    }
}
