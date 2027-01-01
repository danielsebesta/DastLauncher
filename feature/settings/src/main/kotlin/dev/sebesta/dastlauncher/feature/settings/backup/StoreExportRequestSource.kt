package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.ExportRequest
import dev.sebesta.dastlauncher.feature.settings.AppVersionSource
import java.time.LocalDate
import javax.inject.Inject

internal class StoreExportRequestSource @Inject constructor(
    private val reader: StoreBackupReader,
    private val appVersion: AppVersionSource,
) : ExportRequestSource {
    override suspend fun exportRequest(writtenOn: LocalDate): ExportRequest {
        reader.requireLoaded()
        return ExportRequest(
            appVersion = appVersion.versionName(),
            writtenOn = writtenOn,
            settings = reader.backupSettings(),
            webSearch = reader.webSearch(),
            stored = reader.stored(),
        )
    }
}
