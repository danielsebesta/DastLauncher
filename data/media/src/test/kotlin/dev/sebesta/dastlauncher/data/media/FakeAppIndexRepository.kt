package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.PackageChange
import dev.sebesta.dastlauncher.data.apps.ProfilePauseResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow

internal class FakeAppIndexRepository : AppIndexRepository {
    val indexFlow = MutableStateFlow(AppIndex.Loading)
    override val index: StateFlow<AppIndex> = indexFlow
    override val packageChanges: Flow<PackageChange> = emptyFlow()

    override fun refresh() = Unit

    override fun recheckPackage(packageName: String, profileSerial: Long) = Unit

    override fun markLaunched(id: AppEntryId) = Unit

    override suspend fun setProfilePaused(profileSerial: Long, paused: Boolean) = ProfilePauseResult.Failed
}
