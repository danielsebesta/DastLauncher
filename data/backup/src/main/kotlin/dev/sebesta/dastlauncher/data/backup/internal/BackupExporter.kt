@file:Suppress("TooManyFunctions")

package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.AppRename
import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupDocument
import dev.sebesta.dastlauncher.data.backup.BackupFolder
import dev.sebesta.dastlauncher.data.backup.BackupLayout
import dev.sebesta.dastlauncher.data.backup.BackupMode
import dev.sebesta.dastlauncher.data.backup.ExportRequest
import dev.sebesta.dastlauncher.data.backup.Favourite
import dev.sebesta.dastlauncher.data.backup.HiddenApp
import dev.sebesta.dastlauncher.data.backup.IconChoice
import dev.sebesta.dastlauncher.data.backup.ListedShortcut
import dev.sebesta.dastlauncher.data.backup.ListedShortcutFolder
import dev.sebesta.dastlauncher.data.backup.PopupContentOverride
import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.StoredEntry
import dev.sebesta.dastlauncher.data.backup.StoredIdentity
import dev.sebesta.dastlauncher.data.backup.StoredLauncherData
import dev.sebesta.dastlauncher.data.backup.StoredProfile
import dev.sebesta.dastlauncher.data.backup.StoredUsage
import dev.sebesta.dastlauncher.data.backup.StoredWidget
import dev.sebesta.dastlauncher.data.backup.UsageRecord
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement

internal fun exportBackup(request: ExportRequest): BackupDocument {
    require(request.appVersion.isNotBlank()) { "appVersion" }
    val usage = if (request.includeUsageHistory) usageFrom(request.stored.usage) else null
    return BackupDocument(
        formatVersion = BackupCodec.FORMAT_VERSION,
        appVersion = request.appVersion,
        writtenOn = request.writtenOn,
        settings = request.settings.resolved(),
        webSearch = request.webSearch.sanitised(),
        layout = layoutFrom(request.stored),
        usageHistory = usage,
    )
}

private fun layoutFrom(stored: StoredLauncherData): BackupLayout {
    val visible = stored.entries.mapNotNull { entry ->
        val kind = entry.identity.publicKind()
        if (kind == null) null else VisibleEntry(entry, kind)
    }
    return BackupLayout(
        favourites = favouritesFrom(visible),
        folders = foldersFrom(visible),
        renames = renamesFrom(visible),
        hiddenApps = hiddenFrom(visible),
        popupContent = popupContentFrom(visible),
        iconChoices = iconsFrom(visible),
        widgets = widgetsFrom(stored.widgets),
        listedShortcuts = listedFrom(stored),
        modes = modesFrom(stored),
    )
}

private fun favouritesFrom(entries: List<VisibleEntry>): List<Favourite> = entries.mapNotNull { visible ->
    val order = visible.entry.favouriteOrder
    if (order == null) null else Favourite(visible.entry.identity.toApp(visible.kind), order)
}.sortedBy { it.order }

private fun foldersFrom(entries: List<VisibleEntry>): List<BackupFolder> {
    // Folder identity is name + order: two distinct folders may share a name.
    val grouped = linkedMapOf<Pair<String, Int>, MutableList<AppReference>>()
    for (visible in entries) {
        val folder = visible.entry.folder
        if (folder != null && folder.name.isNotBlank()) {
            grouped.getOrPut(folder.name to folder.order) { mutableListOf() }
                .add(visible.entry.identity.toApp(visible.kind))
        }
    }
    return grouped.map { (identity, items) -> BackupFolder(identity.first, identity.second, items) }
}

private fun renamesFrom(entries: List<VisibleEntry>): List<AppRename> = entries.mapNotNull { visible ->
    val label = visible.entry.customLabel?.takeIf { it.isNotBlank() }
    if (label == null) null else AppRename(visible.entry.identity.toApp(visible.kind), label)
}

private fun hiddenFrom(entries: List<VisibleEntry>): List<HiddenApp> = entries.mapNotNull { visible ->
    val level = visible.entry.hiddenLevel
    if (level == null) null else HiddenApp(visible.entry.identity.toApp(visible.kind), level)
}

private fun popupContentFrom(entries: List<VisibleEntry>): List<PopupContentOverride> = entries.mapNotNull { visible ->
    val hidden = visible.entry.popupContent?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
    PopupContentOverride(visible.entry.identity.toApp(visible.kind), hidden)
}

private fun iconsFrom(entries: List<VisibleEntry>): List<IconChoice> = entries.mapNotNull { visible ->
    val icon = visible.entry.icon
    val pack = icon?.packPackage?.takeIf { it.isNotBlank() }
    val name = icon?.iconName?.takeIf { it.isNotBlank() }
    if (pack == null || name == null) {
        null
    } else {
        IconChoice(visible.entry.identity.toApp(visible.kind), pack, name)
    }
}

/**
 * The listed registry, always written (an empty list included), so a restore can tell "no listed
 * shortcuts" from a file too old to carry the section. Private and blank records are dropped, never
 * written as personal. The order is the identity's, so the same registry writes the same file.
 */
private fun listedFrom(stored: StoredLauncherData): List<ListedShortcut> = stored.listedShortcuts
    .mapNotNull { record ->
        val kind = record.profile.publicKind()
        val named = record.packageName.isNotBlank() && record.shortcutId.isNotBlank()
        if (kind == null || !named) {
            null
        } else {
            ListedShortcut(
                packageName = record.packageName,
                shortcutId = record.shortcutId,
                profileKind = kind,
                favouriteOrder = record.favouriteOrder?.coerceAtLeast(0),
                folder = record.folder
                    ?.takeIf { it.name.isNotBlank() }
                    ?.let { folder ->
                        ListedShortcutFolder(
                            name = folder.name,
                            order = folder.order.coerceAtLeast(0),
                            memberOrder = folder.memberOrder.coerceAtLeast(0),
                        )
                    },
                customLabel = record.customLabel?.takeIf { it.isNotBlank() },
            )
        }
    }
    .distinctBy { Triple(it.packageName, it.shortcutId, it.profileKind) }
    .sortedWith(compareBy({ it.profileKind }, { it.packageName }, { it.shortcutId }))

/**
 * The modes section, always written (an empty list included). The bridge already stripped the
 * wallpaper reference, the NFC tag id, the manual pin and every Private Space entry; this is the
 * second, codec-side gate, so a caller that hand-builds [StoredLauncherData] still cannot write
 * a blank, over-cap or partial-schedule mode. [BackupMode] itself has no wallpaper/NFC field.
 */
private fun modesFrom(stored: StoredLauncherData): List<BackupMode> = stored.modes
    .filter { it.id.isNotBlank() && it.name.isNotBlank() }
    .distinctBy { it.id }
    .take(MAX_EXPORTED_MODES)
    .map { mode ->
        val days = mode.scheduleDays?.filter { it in 1..7 }?.distinct()?.sorted()
        val scheduled = !days.isNullOrEmpty() &&
            mode.scheduleStartMinute in 0 until MINUTES_PER_DAY &&
            mode.scheduleEndMinute in 0 until MINUTES_PER_DAY
        mode.copy(
            name = mode.name.trim().take(MAX_EXPORTED_MODE_NAME),
            favourites = mode.favourites.filter { it.packageName.isNotBlank() }.distinct(),
            hidden = mode.hidden.filter { it.packageName.isNotBlank() }.distinct(),
            scheduleDays = if (scheduled) days else null,
            scheduleStartMinute = if (scheduled) mode.scheduleStartMinute else null,
            scheduleEndMinute = if (scheduled) mode.scheduleEndMinute else null,
        )
    }

private const val MAX_EXPORTED_MODES: Int = 16
private const val MAX_EXPORTED_MODE_NAME: Int = 40
private const val MINUTES_PER_DAY: Int = 24 * 60

private fun widgetsFrom(widgets: List<StoredWidget>): List<WidgetPlacement> = widgets.mapNotNull { widget ->
    val kind = widget.profile.publicKind()
    val named = widget.providerPackage.isNotBlank() && widget.providerClass.isNotBlank()
    if (kind == null || !named) {
        null
    } else {
        WidgetPlacement(widget.providerPackage, widget.providerClass, kind, widget.layout)
    }
}

private fun usageFrom(usage: List<StoredUsage>): List<UsageRecord> = usage.mapNotNull { record ->
    val kind = record.profile.publicKind()
    if (kind == null || record.key.isBlank()) {
        null
    } else {
        UsageRecord(record.kind, record.key, kind, record.score, record.lastUsedEpochMillis)
    }
}

private data class VisibleEntry(val entry: StoredEntry, val kind: ProfileKind)
