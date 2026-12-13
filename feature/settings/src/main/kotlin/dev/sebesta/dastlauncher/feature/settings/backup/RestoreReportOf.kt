package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.ImportPlan

/** What [plan] wrote, as the report shows it (settings spec rules 57-59). */
internal fun restoreReport(plan: ImportPlan): RestoreReport = RestoreReport(
    changed = BackupSection.entries.mapNotNull { section ->
        val count = plan.extras.changedCounts[section] ?: 0
        if (count == 0) null else RestoreSection(section, count, isSelected = true)
    },
    skipped = plan.skipped,
    missing = plan.counts,
    repairs = backupNotes(plan.extras.repairs),
    invalidSections = BackupSection.entries.filter { it in plan.invalidSections },
)
