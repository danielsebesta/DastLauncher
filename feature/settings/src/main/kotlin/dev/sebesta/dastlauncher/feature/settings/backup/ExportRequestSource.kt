package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.ExportRequest
import java.time.LocalDate

internal fun interface ExportRequestSource {
    suspend fun exportRequest(writtenOn: LocalDate): ExportRequest
}
