package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.PackageChange
import dev.sebesta.dastlauncher.data.apps.ProfilePauseResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow

/** An index the test controls, recording every call a screen makes to it. */
internal class FakeAppIndexRepository(initial: AppIndex = PreviewData.index) : AppIndexRepository {
    val current = MutableStateFlow(initial)
    var refreshCount = 0
        private set
    val rechecked = mutableListOf<Pair<String, Long>>()
    val launched = mutableListOf<AppEntryId>()
    val pauseRequests = mutableListOf<Pair<Long, Boolean>>()
    var pauseResult = ProfilePauseResult.Requested

    override val index: StateFlow<AppIndex> = current
    override val packageChanges: Flow<PackageChange> = emptyFlow()

    override fun refresh() {
        refreshCount++
    }

    override fun recheckPackage(packageName: String, profileSerial: Long) {
        rechecked += packageName to profileSerial
    }

    override fun markLaunched(id: AppEntryId) {
        launched += id
    }

    override suspend fun setProfilePaused(profileSerial: Long, paused: Boolean): ProfilePauseResult {
        pauseRequests += profileSerial to paused
        return pauseResult
    }
}
