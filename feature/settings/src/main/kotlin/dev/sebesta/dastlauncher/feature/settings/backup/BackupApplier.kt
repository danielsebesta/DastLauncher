package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.ImportPlan

internal fun interface BackupApplier {
    suspend fun apply(plan: ImportPlan)
}
