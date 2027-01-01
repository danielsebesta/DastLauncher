package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupDocument
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.ImportPlan

internal fun restoreSummary(
    document: BackupDocument,
    plan: ImportPlan,
    selected: Set<BackupSection>,
): RestoreSummary = RestoreSummary(
    writtenOn = document.writtenOn,
    appVersion = document.appVersion,
    sections = BackupSection.entries.map { section ->
        RestoreSection(
            section = section,
            changedCount = plan.extras.changedCounts[section] ?: 0,
            isSelected = section in selected,
        )
    },
    invalidSections = plan.notRestored(),
    warnings = backupNotes(plan.warnings),
    missing = plan.counts,
    skippedCount = plan.skipped.size,
)
