package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupDocument
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.BackupTheme
import dev.sebesta.dastlauncher.data.backup.ImportPlan
import dev.sebesta.dastlauncher.data.backup.SettingKey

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
    theme = RestoreTheme.of(
        choice = BackupTheme.choice(document.settings),
        blackBackground = BackupTheme.blackBackground(document.settings),
    ),
    dimPercent = document.settings.numbers[SettingKey.HOME_DIM_PERCENT] ?: 0,
    invalidSections = BackupSection.entries.filter { it in plan.invalidSections },
    warnings = backupNotes(plan.warnings),
    missing = plan.counts,
    skippedCount = plan.skipped.size,
)
