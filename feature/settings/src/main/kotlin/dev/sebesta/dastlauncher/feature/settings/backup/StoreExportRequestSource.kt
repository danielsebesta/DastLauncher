package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.ExportRequest
import dev.sebesta.dastlauncher.feature.settings.AppVersionSource
import java.time.LocalDate
import javax.inject.Inject

/**
 * The live [ExportRequest]: the stored settings, web search choice and layout records of [StoreBackupReader], under
 * the installed version name.
 *
 * Usage history is never included today: the "include usage history in exports" switch of settings rule 46 has no
 * stored setting yet, so its catalog default (off) is the only value an export can carry.
 */
internal class StoreExportRequestSource @Inject constructor(
    private val reader: StoreBackupReader,
    private val appVersion: AppVersionSource,
) : ExportRequestSource {
    override suspend fun exportRequest(writtenOn: LocalDate): ExportRequest = ExportRequest(
        appVersion = appVersion.versionName(),
        writtenOn = writtenOn,
        includeUsageHistory = false,
        settings = reader.backupSettings(),
        webSearch = reader.webSearch(),
        stored = reader.stored(),
    )
}
