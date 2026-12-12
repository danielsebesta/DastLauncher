package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import kotlinx.coroutines.flow.StateFlow

/**
 * The single in-memory list of everything the user can launch, across the personal, work, clone and private profiles.
 * Every surface reads [index], so an app looks the same everywhere at the same moment.
 */
interface AppIndexRepository {
    /** Starts as [AppIndex.Loading]; a new value is emitted only when something visible changed. */
    val index: StateFlow<AppIndex>

    /** Takes a fresh snapshot of every profile. Call it each time home returns to the foreground. */
    fun refresh()

    /** Reads one package again, for example after launching it failed because it had just gone. */
    fun recheckPackage(packageName: String, profileSerial: Long)

    /** Clears the entry's "New" tag; call it on every launch from any DastLauncher surface. */
    fun markLaunched(id: AppEntryId)

    /** Pauses or resumes a work profile, or locks or unlocks the private space. */
    suspend fun setProfilePaused(profileSerial: Long, paused: Boolean): ProfilePauseResult
}
