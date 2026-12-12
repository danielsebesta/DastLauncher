package dev.sebesta.dastlauncher.core.backup.internal

import dev.sebesta.dastlauncher.core.backup.AppReference
import dev.sebesta.dastlauncher.core.backup.AppliedBackup
import dev.sebesta.dastlauncher.core.backup.AppliedExtras
import dev.sebesta.dastlauncher.core.backup.BackupCodec
import dev.sebesta.dastlauncher.core.backup.BackupDocument
import dev.sebesta.dastlauncher.core.backup.BackupFolder
import dev.sebesta.dastlauncher.core.backup.BackupSection
import dev.sebesta.dastlauncher.core.backup.BackupSettings
import dev.sebesta.dastlauncher.core.backup.DeviceSnapshot
import dev.sebesta.dastlauncher.core.backup.Favourite
import dev.sebesta.dastlauncher.core.backup.IconChoice
import dev.sebesta.dastlauncher.core.backup.ImportCounts
import dev.sebesta.dastlauncher.core.backup.ImportOutcome
import dev.sebesta.dastlauncher.core.backup.ImportPlan
import dev.sebesta.dastlauncher.core.backup.ImportRefusal
import dev.sebesta.dastlauncher.core.backup.ImportRefused
import dev.sebesta.dastlauncher.core.backup.ImportRequest
import dev.sebesta.dastlauncher.core.backup.ImportSummary
import dev.sebesta.dastlauncher.core.backup.InstalledApp
import dev.sebesta.dastlauncher.core.backup.ProfileKind
import dev.sebesta.dastlauncher.core.backup.SettingKey
import dev.sebesta.dastlauncher.core.backup.SkipReason
import dev.sebesta.dastlauncher.core.backup.SkippedItem
import dev.sebesta.dastlauncher.core.backup.UsageKind
import dev.sebesta.dastlauncher.core.backup.UsageRecord
import dev.sebesta.dastlauncher.core.backup.WebSearchChoice
import dev.sebesta.dastlauncher.core.backup.WidgetPlacement

internal fun planBackupImport(request: ImportRequest): ImportOutcome {
    val loaded = request.device.appIndexLoaded && request.device.installedApps.isNotEmpty()
    return if (loaded) ImportSummary(buildPlan(request)) else ImportRefused(ImportRefusal.APP_LIST_NOT_LOADED)
}

private fun buildPlan(request: ImportRequest): ImportPlan {
    val document = request.ready.document
    val invalid = request.ready.invalidSections
    val index = InstalledIndex(request.device.installedApps)
    val draft = ImportDraft()
    val selected = request.selectedSections
    val settings = appliedSettings(request, document, invalid, index, draft, selected)
    val favourites = appliedFavourites(document, invalid, selected, request.device, index, draft)
    val folders = appliedFolders(document, invalid, selected, request.device, index, draft)
    val renames = appliedRenames(document, invalid, selected, request.device, index, draft)
    val hidden = appliedHidden(document, invalid, selected, request.device, index, draft)
    val icons = appliedIcons(document, invalid, selected, request.device, index, draft)
    val widgets = appliedWidgets(document, invalid, selected, request.device, index, draft)
    val usage = appliedUsage(document, invalid, selected, request.device, index, draft)
    val counts = changedCounts(
        request,
        settings,
        PlannedLists(favourites, folders, renames, hidden, icons, widgets, usage),
    )
    return ImportPlan(
        warnings = warnings(document, request.device, index),
        counts = ImportCounts(draft.missingApps, draft.missingIconPacks, draft.missingWorkProfiles),
        skipped = draft.skipped,
        invalidSections = invalid,
        applied = AppliedBackup(
            settings = settings?.settings,
            webSearch = settings?.webSearch,
            favourites = favourites,
            folders = folders,
            renames = renames,
            hiddenApps = hidden,
            iconChoices = icons,
        ),
        extras = AppliedExtras(
            widgets = widgets,
            usageHistory = usage,
            repairs = settings?.repairs.orEmpty(),
            changedCounts = counts,
        ),
    )
}

private fun appliedSettings(
    request: ImportRequest,
    document: BackupDocument,
    invalid: Set<BackupSection>,
    index: InstalledIndex,
    draft: ImportDraft,
    selected: Set<BackupSection>,
): AdjustedSettings? {
    if (BackupSection.SETTINGS !in selected || BackupSection.SETTINGS in invalid) return null
    val adjusted = adjustSettings(document.settings, request.device, index, draft)
    val repaired = repairLockOut(adjusted)
    return AdjustedSettings(repaired.first, document.webSearch.sanitised(), repaired.second)
}

private fun appliedFavourites(
    document: BackupDocument,
    invalid: Set<BackupSection>,
    selected: Set<BackupSection>,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): List<Favourite>? {
    if (!sectionOpen(BackupSection.FAVOURITES_AND_FOLDERS, selected, invalid)) return null
    return document.layout.favourites.filter { favourite ->
        keepApp(favourite.app, BackupSection.FAVOURITES_AND_FOLDERS, device, index, draft, packageOnly = false)
    }
}

private fun appliedFolders(
    document: BackupDocument,
    invalid: Set<BackupSection>,
    selected: Set<BackupSection>,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): List<BackupFolder>? {
    if (!sectionOpen(BackupSection.FAVOURITES_AND_FOLDERS, selected, invalid)) return null
    return document.layout.folders.map { folder ->
        folder.copy(
            items = folder.items.filter { item ->
                keepApp(item, BackupSection.FAVOURITES_AND_FOLDERS, device, index, draft, packageOnly = false)
            },
        )
    }
}

private fun appliedRenames(
    document: BackupDocument,
    invalid: Set<BackupSection>,
    selected: Set<BackupSection>,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): List<dev.sebesta.dastlauncher.core.backup.AppRename>? {
    if (!sectionOpen(BackupSection.RENAMES, selected, invalid)) return null
    return document.layout.renames.filter { rename ->
        keepApp(rename.app, BackupSection.RENAMES, device, index, draft, packageOnly = false)
    }
}

private fun appliedHidden(
    document: BackupDocument,
    invalid: Set<BackupSection>,
    selected: Set<BackupSection>,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): List<dev.sebesta.dastlauncher.core.backup.HiddenApp>? {
    if (!sectionOpen(BackupSection.HIDDEN_APPS, selected, invalid)) return null
    return document.layout.hiddenApps.filter { hidden ->
        keepApp(hidden.app, BackupSection.HIDDEN_APPS, device, index, draft, packageOnly = false)
    }
}

private fun appliedIcons(
    document: BackupDocument,
    invalid: Set<BackupSection>,
    selected: Set<BackupSection>,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): List<IconChoice>? {
    if (!sectionOpen(BackupSection.ICON_CHOICES, selected, invalid)) return null
    return document.layout.iconChoices.mapNotNull { choice -> keptIcon(choice, device, index, draft) }
}

private fun appliedWidgets(
    document: BackupDocument,
    invalid: Set<BackupSection>,
    selected: Set<BackupSection>,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): List<WidgetPlacement>? {
    if (!sectionOpen(BackupSection.WIDGETS, selected, invalid)) return null
    return document.layout.widgets.filter { widget ->
        val app = AppReference(widget.providerPackage, widget.providerClass, widget.profileKind)
        keepApp(app, BackupSection.WIDGETS, device, index, draft, packageOnly = true)
    }
}

private fun appliedUsage(
    document: BackupDocument,
    invalid: Set<BackupSection>,
    selected: Set<BackupSection>,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): List<UsageRecord>? {
    val records = document.usageHistory
    val open = sectionOpen(BackupSection.USAGE_HISTORY, selected, invalid)
    return if (records == null || !open) null else records.filter { keepUsage(it, device, index, draft) }
}

private fun sectionOpen(section: BackupSection, selected: Set<BackupSection>, invalid: Set<BackupSection>): Boolean =
    section in selected && section !in invalid
