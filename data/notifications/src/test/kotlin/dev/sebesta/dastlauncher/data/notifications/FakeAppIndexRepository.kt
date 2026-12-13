package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.PackageChange
import dev.sebesta.dastlauncher.data.apps.ProfilePauseResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow

/** The index as a test sets it; starts loading, like the real one. */
internal class FakeAppIndexRepository(
    initial: AppIndex = AppIndex.Loading,
) : AppIndexRepository {
    val state = MutableStateFlow(initial)

    override val index = state

    override val packageChanges: Flow<PackageChange> = emptyFlow()

    override fun refresh() = Unit

    override fun recheckPackage(packageName: String, profileSerial: Long) = Unit

    override fun markLaunched(id: AppEntryId) = Unit

    override suspend fun setProfilePaused(profileSerial: Long, paused: Boolean): ProfilePauseResult =
        ProfilePauseResult.Failed
}
