package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface AppIndexRepository {
    val index: StateFlow<AppIndex>

    val firstRunAtMillis: Long
        get() = 0L

    val packageChanges: Flow<PackageChange>

    fun refresh()

    fun recheckPackage(packageName: String, profileSerial: Long)

    fun markLaunched(id: AppEntryId)

    suspend fun setProfilePaused(profileSerial: Long, paused: Boolean): ProfilePauseResult
}
