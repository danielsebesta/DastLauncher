package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.ExportRequest
import java.time.LocalDate

/**
 * Reads everything an export writes from the stores, at the moment the user picks the document.
 *
 * The codec writes the file; turning stored settings, layout records and usage into [ExportRequest] belongs to the
 * data modules that own them, so the page takes it as a seam and the wiring supplies it.
 */
internal fun interface ExportRequestSource {
    /** The export of [writtenOn]; the usage switch in the stored settings decides `includeUsageHistory` (rule 46). */
    suspend fun exportRequest(writtenOn: LocalDate): ExportRequest
}
