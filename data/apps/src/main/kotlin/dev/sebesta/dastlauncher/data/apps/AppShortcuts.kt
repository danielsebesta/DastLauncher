package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId

/**
 * The shortcuts of other apps. Reading and starting them needs the home role; without it, or in a profile that is
 * locked, [read] gives nothing and [start] fails.
 */
interface AppShortcuts {
    /** The manifest and dynamic shortcuts of the entry's activity in its profile. Reads off the main thread. */
    suspend fun read(id: AppEntryId): List<AppShortcut>

    /** Starts the shortcut in the entry's profile. False when it is gone or the system refuses. */
    fun start(id: AppEntryId, shortcutId: String): Boolean
}
