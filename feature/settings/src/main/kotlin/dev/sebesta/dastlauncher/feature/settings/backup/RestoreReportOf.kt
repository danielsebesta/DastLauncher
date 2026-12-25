package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.ImportPlan

internal fun restoreReport(plan: ImportPlan): RestoreReport = RestoreReport(
    changed = BackupSection.entries.mapNotNull { section ->
        val count = plan.extras.changedCounts[section] ?: 0
        if (count == 0) null else RestoreSection(section, count, isSelected = true)
    },
    skipped = plan.skipped,
    missing = plan.counts,
    repairs = backupNotes(plan.extras.repairs),
    invalidSections = plan.notRestored(),
)

internal fun ImportPlan.notRestored(): List<BackupSection> =
    BackupSection.entries.filter { it in invalidSections || it in missingSections }
