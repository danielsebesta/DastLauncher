package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.InstallOrigin

/**
 * Whether the data stored on this phone belongs to this install.
 *
 * The install-ID check of settings rules 66-68 runs before any store opens and discards what came from another
 * install; [InstallOrigin.discardsStoredData] says the same thing to a reader that has not opened a store. A restore
 * asks it first, so a file is never written on top of data another phone left behind (issue #54).
 */
internal fun interface InstallOriginSource {
    suspend fun origin(): InstallOrigin
}
