package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * The single in-memory list of everything the user can launch, across the personal, work, clone and private profiles.
 * Every surface reads [index], so an app looks the same everywhere at the same moment.
 */
interface AppIndexRepository {
    /** Starts as [AppIndex.Loading]; a new value is emitted only when something visible changed. */
    val index: StateFlow<AppIndex>

    /**
     * When DastLauncher first ran on this device. Apps installed at or before this time are not "recently
     * installed" (same cutoff as the New tag). Default 0 keeps fakes and tests permissive.
     */
    val firstRunAtMillis: Long
        get() = 0L

    /**
     * One value for each package the index read again after the system reported it changed, sent once the new state is
     * in [index]. Surfaces that cache something per package, such as icons, forget it here. Hot: a collector sees only
     * what happens after it starts, and a slow collector may miss changes.
     */
    val packageChanges: Flow<PackageChange>

    /** Takes a fresh snapshot of every profile. Call it each time home returns to the foreground. */
    fun refresh()

    /** Reads one package again, for example after launching it failed because it had just gone. */
    fun recheckPackage(packageName: String, profileSerial: Long)

    /** Clears the entry's "New" tag; call it on every launch from any DastLauncher surface. */
    fun markLaunched(id: AppEntryId)

    /** Pauses or resumes a work profile, or locks or unlocks the private space. */
    suspend fun setProfilePaused(profileSerial: Long, paused: Boolean): ProfilePauseResult
}
