package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.ImportRequest

/**
 * Reads what a restore meets from the stores: the installed apps, the current settings and layout, and the usage the
 * plan compares against. The codec plans the import; the stores are the data modules' business, so the page takes it
 * as a seam and the wiring supplies it.
 */
internal fun interface ImportRequestSource {
    /** The plan request for [ready], restricted to [selected] sections (settings spec rule 56). */
    suspend fun importRequest(ready: BackupReady, selected: Set<BackupSection>): ImportRequest
}
