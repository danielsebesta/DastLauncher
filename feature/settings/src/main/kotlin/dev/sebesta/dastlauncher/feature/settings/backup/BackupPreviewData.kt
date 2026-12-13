package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.ImportCounts
import dev.sebesta.dastlauncher.data.backup.SkipReason
import dev.sebesta.dastlauncher.data.backup.SkippedItem
import java.time.LocalDate

/** The states the page's previews and screenshot tests draw. */
internal object BackupPreviewData {
    private val writtenOn: LocalDate = LocalDate.of(2026, 12, 13)

    val idle = BackupUiState()

    val exported = BackupUiState(notice = BackupNotice.Exported("DastLauncher backup 2026-12-13.json"))

    val reading = BackupUiState(step = BackupStep.Reading)

    val summary = RestoreSummary(
        writtenOn = writtenOn,
        appVersion = "0.9.0",
        sections = listOf(
            RestoreSection(BackupSection.SETTINGS, changedCount = 12, isSelected = true),
            RestoreSection(BackupSection.FAVOURITES_AND_FOLDERS, changedCount = 9, isSelected = true),
            RestoreSection(BackupSection.RENAMES, changedCount = 2, isSelected = true),
            RestoreSection(BackupSection.HIDDEN_APPS, changedCount = 0, isSelected = true),
            RestoreSection(BackupSection.ICON_CHOICES, changedCount = 3, isSelected = true),
            RestoreSection(BackupSection.WIDGETS, changedCount = 1, isSelected = true),
            RestoreSection(BackupSection.USAGE_HISTORY, changedCount = 0, isSelected = false),
        ),
        theme = RestoreTheme.Dark,
        dimPercent = 30,
        invalidSections = listOf(BackupSection.ICON_CHOICES),
        warnings = listOf(BackupNote.NewerVersion, BackupNote.AppsMayBeInstalling),
        missing = ImportCounts(missingApps = 2, missingIconPacks = 1, missingWorkProfiles = 0),
        skippedCount = 3,
    )

    val confirm = BackupUiState(step = BackupStep.Confirm(summary))

    val refused = BackupUiState(step = BackupStep.Refused(BackupRefusal.WRONG_FORMAT))

    val report = RestoreReport(
        changed = summary.sections.filter { it.changedCount > 0 },
        skipped = listOf(SkippedItem(BackupSection.FAVOURITES_AND_FOLDERS, SkipReason.MISSING_APP, "com.example.maps")),
        missing = summary.missing,
        repairs = listOf(BackupNote.SearchButtonRepaired),
        invalidSections = listOf(BackupSection.ICON_CHOICES),
    )

    val emptyReport = RestoreReport(
        changed = emptyList(),
        skipped = emptyList(),
        missing = ImportCounts(missingApps = 0, missingIconPacks = 0, missingWorkProfiles = 0),
        repairs = emptyList(),
        invalidSections = emptyList(),
    )

    val done = BackupUiState(step = BackupStep.Done(report))
}
