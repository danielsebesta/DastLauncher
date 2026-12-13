package dev.sebesta.dastlauncher.feature.search.fakes

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.PackageChange
import dev.sebesta.dastlauncher.data.apps.ProfilePauseResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow

internal class FakeAppIndexRepository(initial: AppIndex = AppIndex.Loading) : AppIndexRepository {
    override val index: MutableStateFlow<AppIndex> = MutableStateFlow(initial)
    override val packageChanges: Flow<PackageChange> = emptyFlow()
    val launched = mutableListOf<AppEntryId>()
    val rechecked = mutableListOf<Pair<String, Long>>()
    val profilePauses = mutableListOf<Pair<Long, Boolean>>()

    override fun refresh() = Unit

    override fun recheckPackage(packageName: String, profileSerial: Long) {
        rechecked += packageName to profileSerial
    }

    override fun markLaunched(id: AppEntryId) {
        launched += id
    }

    override suspend fun setProfilePaused(profileSerial: Long, paused: Boolean): ProfilePauseResult {
        profilePauses += profileSerial to paused
        return ProfilePauseResult.Requested
    }
}
