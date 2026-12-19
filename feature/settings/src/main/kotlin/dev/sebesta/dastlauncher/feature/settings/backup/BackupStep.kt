package dev.sebesta.dastlauncher.feature.settings.backup

internal sealed interface BackupStep {
    data object Idle : BackupStep

    data object Exporting : BackupStep

    data object Reading : BackupStep

    data object ExportPassword : BackupStep

    data class ImportPassword(val failed: Boolean) : BackupStep

    data class Refused(val refusal: BackupRefusal) : BackupStep

    data class Confirm(val summary: RestoreSummary) : BackupStep

    data object Applying : BackupStep

    data class Done(val report: RestoreReport) : BackupStep

    data object ConfirmReset : BackupStep
}
