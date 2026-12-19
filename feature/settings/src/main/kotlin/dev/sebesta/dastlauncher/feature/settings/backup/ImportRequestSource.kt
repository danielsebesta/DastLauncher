package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupReady
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.ImportRequest

internal fun interface ImportRequestSource {
    suspend fun importRequest(ready: BackupReady, selected: Set<BackupSection>): ImportRequest
}
