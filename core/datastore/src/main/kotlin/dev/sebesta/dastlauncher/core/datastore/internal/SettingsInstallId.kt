package dev.sebesta.dastlauncher.core.datastore.internal

/**
 * The copy of the install ID that travels with the rest of the data, because it is stored with it
 * (settings rule 66).
 */
internal interface SettingsInstallId {
    /** The stored copy, or null when the settings hold none. */
    suspend fun installId(): String?

    /** Writes [installId] beside the other settings. */
    suspend fun writeInstallId(installId: String)

    /** Clears every stored setting and keeps [installId] as the only value. */
    suspend fun replaceWith(installId: String)
}
