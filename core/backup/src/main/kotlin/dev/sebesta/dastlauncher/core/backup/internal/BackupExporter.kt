package dev.sebesta.dastlauncher.core.backup.internal

import dev.sebesta.dastlauncher.core.backup.AppReference
import dev.sebesta.dastlauncher.core.backup.AppRename
import dev.sebesta.dastlauncher.core.backup.BackupCodec
import dev.sebesta.dastlauncher.core.backup.BackupDocument
import dev.sebesta.dastlauncher.core.backup.BackupFolder
import dev.sebesta.dastlauncher.core.backup.BackupLayout
import dev.sebesta.dastlauncher.core.backup.ExportRequest
import dev.sebesta.dastlauncher.core.backup.Favourite
import dev.sebesta.dastlauncher.core.backup.HiddenApp
import dev.sebesta.dastlauncher.core.backup.IconChoice
import dev.sebesta.dastlauncher.core.backup.ProfileKind
import dev.sebesta.dastlauncher.core.backup.StoredEntry
import dev.sebesta.dastlauncher.core.backup.StoredIdentity
import dev.sebesta.dastlauncher.core.backup.StoredLauncherData
import dev.sebesta.dastlauncher.core.backup.StoredProfile
import dev.sebesta.dastlauncher.core.backup.StoredUsage
import dev.sebesta.dastlauncher.core.backup.StoredWidget
import dev.sebesta.dastlauncher.core.backup.UsageRecord
import dev.sebesta.dastlauncher.core.backup.WidgetPlacement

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
        iconChoices = iconsFrom(visible),
        widgets = widgetsFrom(stored.widgets),
    )
}

private fun favouritesFrom(entries: List<VisibleEntry>): List<Favourite> = entries.mapNotNull { visible ->
    val order = visible.entry.favouriteOrder
    if (order == null) null else Favourite(visible.entry.identity.toApp(visible.kind), order)
}.sortedBy { it.order }

private fun foldersFrom(entries: List<VisibleEntry>): List<BackupFolder> {
    val grouped = linkedMapOf<String, MutableList<AppReference>>()
    val orders = linkedMapOf<String, Int>()
    for (visible in entries) {
        val folder = visible.entry.folder
        if (folder != null && folder.name.isNotBlank()) {
            grouped.getOrPut(folder.name) { mutableListOf() }.add(visible.entry.identity.toApp(visible.kind))
            if (folder.name !in orders) orders[folder.name] = folder.order
        }
    }
    return orders.map { (name, order) -> BackupFolder(name, order, grouped.getValue(name)) }
}

private fun renamesFrom(entries: List<VisibleEntry>): List<AppRename> = entries.mapNotNull { visible ->
    val label = visible.entry.customLabel?.takeIf { it.isNotBlank() }
    if (label == null) null else AppRename(visible.entry.identity.toApp(visible.kind), label)
}

private fun hiddenFrom(entries: List<VisibleEntry>): List<HiddenApp> = entries.mapNotNull { visible ->
    val level = visible.entry.hiddenLevel
    if (level == null) null else HiddenApp(visible.entry.identity.toApp(visible.kind), level)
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
