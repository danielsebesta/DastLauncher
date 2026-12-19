@file:Suppress("TooManyFunctions")

package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.AppliedBackup
import dev.sebesta.dastlauncher.data.backup.AppliedExtras
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupDocument
import dev.sebesta.dastlauncher.data.backup.BackupFolder
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.DeviceSnapshot
import dev.sebesta.dastlauncher.data.backup.Favourite
import dev.sebesta.dastlauncher.data.backup.IconChoice
import dev.sebesta.dastlauncher.data.backup.ImportCounts
import dev.sebesta.dastlauncher.data.backup.ImportOutcome
import dev.sebesta.dastlauncher.data.backup.ImportPlan
import dev.sebesta.dastlauncher.data.backup.ImportRefusal
import dev.sebesta.dastlauncher.data.backup.ImportRefused
import dev.sebesta.dastlauncher.data.backup.ImportRequest
import dev.sebesta.dastlauncher.data.backup.ImportSummary
import dev.sebesta.dastlauncher.data.backup.InstalledApp
import dev.sebesta.dastlauncher.data.backup.ListedShortcut
import dev.sebesta.dastlauncher.data.backup.PopupContentOverride
import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.backup.SkipReason
import dev.sebesta.dastlauncher.data.backup.SkippedItem
import dev.sebesta.dastlauncher.data.backup.UsageKind
import dev.sebesta.dastlauncher.data.backup.UsageRecord
import dev.sebesta.dastlauncher.data.backup.WebSearchChoice
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement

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
    val popupContent = appliedPopupContent(document, invalid, selected, request.device, index, draft)
    val icons = appliedIcons(document, invalid, selected, request.device, index, draft)
    val widgets = appliedWidgets(document, invalid, selected, request.device, index, draft)
    val usage = appliedUsage(document, invalid, selected, request.device, index, draft)
    val listed = appliedListedShortcuts(document, invalid, selected, request.device, index, draft)
    val modes = appliedModes(document, invalid, selected, index, draft)
    val counts = changedCounts(
        request,
        settings,
        PlannedLists(favourites, folders, renames, hidden, popupContent, icons, widgets, usage, listed, modes),
    )
    return ImportPlan(
        warnings = warnings(document, request.device, index, request.ready.missingSections),
        counts = ImportCounts(
            draft.missingApps,
            draft.missingIconPacks,
            draft.missingWorkProfiles,
            draft.missingShortcuts,
            draft.modeEntriesKeptForMissingApps,
        ),
        skipped = draft.skipped,
        invalidSections = invalid,
        applied = AppliedBackup(
            settings = settings?.settings,
            webSearch = settings?.webSearch,
            favourites = favourites,
            folders = folders,
            renames = renames,
            hiddenApps = hidden,
            popupContent = popupContent,
            iconChoices = icons,
            listedShortcuts = listed,
            modes = modes,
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
    return document.layout.favourites.distinctBy { it.app }.filter { favourite ->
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
    return document.layout.folders.distinctBy { it.name to it.order }.map { folder ->
        folder.copy(
            items = folder.items.distinct().filter { item ->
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
): List<dev.sebesta.dastlauncher.data.backup.AppRename>? {
    if (!sectionOpen(BackupSection.RENAMES, selected, invalid)) return null
    return document.layout.renames.distinctBy { it.app }.filter { rename ->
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
): List<dev.sebesta.dastlauncher.data.backup.HiddenApp>? {
    if (!sectionOpen(BackupSection.HIDDEN_APPS, selected, invalid)) return null
    return document.layout.hiddenApps.distinctBy { it.app }.filter { hidden ->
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
    return document.layout.iconChoices.distinctBy { it.app }
        .mapNotNull { choice -> keptIcon(choice, device, index, draft) }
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
    return document.layout.widgets.distinct().filter { widget ->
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
    return if (records == null || !open) {
        null
    } else {
        records.distinctBy { Triple(it.kind, it.key, it.profileKind) }
            .filter { keepUsage(it, device, index, draft) }
    }
}

/**
 * The listed registry the restore writes, or null when it writes nothing: the section was not
 * selected, was unreadable, or the file does not carry it at all. A missing section keeps the
 * registry on this phone exactly as it is, placements included.
 */
private fun appliedListedShortcuts(
    document: BackupDocument,
    invalid: Set<BackupSection>,
    selected: Set<BackupSection>,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): List<ListedShortcut>? {
    val records = document.layout.listedShortcuts
    val open = sectionOpen(BackupSection.LISTED_SHORTCUTS, selected, invalid)
    return if (records == null || !open) {
        null
    } else {
        records.distinctBy { Triple(it.packageName, it.shortcutId, it.profileKind) }
            .filter { listed -> keepListed(listed, device, index, draft) }
    }
}

/**
 * The modes the restore writes, or null when it writes nothing: the section was not selected, was
 * unreadable, or the file does not carry it. Entries naming uninstalled apps are kept (they may
 * install later) and counted by the settings-layer bridge in its import report, so nothing is
 * pruned here; Private Space entries were already dropped at decode.
 */
private fun appliedModes(
    document: BackupDocument,
    invalid: Set<BackupSection>,
    selected: Set<BackupSection>,
    index: InstalledIndex,
    draft: ImportDraft,
): List<dev.sebesta.dastlauncher.data.backup.BackupMode>? {
    val records = document.layout.modes
    val open = sectionOpen(BackupSection.MODES, selected, invalid)
    if (records == null || !open) return null
    val modes = records.distinctBy { it.id }
    // Kept, not skipped (see ImportCounts): counted once per entry, after dedup, so the
    // confirmation and the report agree with what the bridge counts at apply time.
    draft.modeEntriesKeptForMissingApps += modes.sumOf { mode ->
        (mode.favourites + mode.hidden).count { app -> !index.hasActivity(app) }
    }
    return modes
}
