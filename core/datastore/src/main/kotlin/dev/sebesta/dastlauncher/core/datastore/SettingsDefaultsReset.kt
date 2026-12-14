package dev.sebesta.dastlauncher.core.datastore

/**
 * Restores every default in settings section 4 (settings rule 41). Favourites, folders, renames, hidden apps, icon
 * choices, widgets and usage history stay; only the registered settings DataStores are emptied through the install-
 * reset registry.
 */
interface SettingsDefaultsReset {
    /** Clears the settings stores and leaves library and usage data alone. */
    suspend fun reset()
}
