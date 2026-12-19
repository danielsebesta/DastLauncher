package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.BackupDocument
import dev.sebesta.dastlauncher.data.backup.BackupFolder
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.DeviceSnapshot
import dev.sebesta.dastlauncher.data.backup.Favourite
import dev.sebesta.dastlauncher.data.backup.ImportRequest
import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.backup.WebSearchChoice

internal fun warnings(
    document: BackupDocument,
    device: DeviceSnapshot,
    index: InstalledIndex,
    missingSections: Set<BackupSection> = emptySet(),
): List<String> {
    val found = mutableListOf<String>()
    if (document.formatVersion > BackupCodec.FORMAT_VERSION) found += BackupCodec.NEWER_VERSION_WARNING
    if (missingSections.isNotEmpty()) found += BackupCodec.MISSING_SECTIONS_WARNING
    val mentions = mentionsIn(document)
    val installed = mentions.count { (packageName, profile) -> mentionInstalled(packageName, profile, device, index) }
    if (mentions.isNotEmpty() && installed.toLong() * 2 < mentions.size.toLong()) {
        found += BackupCodec.MAY_STILL_BE_INSTALLING
    }
    return found
}

internal fun changedCounts(
    request: ImportRequest,
    settings: AdjustedSettings?,
    planned: PlannedLists,
): Map<BackupSection, Int> {
    val counts = linkedMapOf<BackupSection, Int>()
    if (settings != null) {
        val count = settingsChanged(
            request.currentSettings,
            settings.settings,
            request.currentWebSearch,
            settings.webSearch,
        )
        if (count > 0) counts[BackupSection.SETTINGS] = count
    }
    putCount(counts, BackupSection.FAVOURITES_AND_FOLDERS, favouriteCount(request, planned.favourites, planned.folders))
    putCount(counts, BackupSection.RENAMES, listCount(request.currentLayout.renames, planned.renames))
    putCount(counts, BackupSection.HIDDEN_APPS, listCount(request.currentLayout.hiddenApps, planned.hidden))
    putCount(counts, BackupSection.POPUP_CONTENT, listCount(request.currentLayout.popupContent, planned.popupContent))
    putCount(counts, BackupSection.ICON_CHOICES, listCount(request.currentLayout.iconChoices, planned.icons))
    putCount(counts, BackupSection.WIDGETS, listCount(request.currentLayout.widgets, planned.widgets))
    putCount(counts, BackupSection.USAGE_HISTORY, listCount(request.currentUsage, planned.usage))
    putCount(
        counts,
        BackupSection.LISTED_SHORTCUTS,
        listCount(request.currentLayout.listedShortcuts.orEmpty(), planned.listedShortcuts),
    )
    // Without this the picker row reads "No change" and the report omits modes entirely, even
    // though the section is selected by default and replace-all would clear the phone's modes.
    putCount(
        counts,
        BackupSection.MODES,
        listCount(request.currentLayout.modes.orEmpty(), planned.modes),
    )
    return counts
}

private fun mentionsIn(document: BackupDocument): Set<Pair<String, ProfileKind>> {
    val mentions = linkedSetOf<Pair<String, ProfileKind>>()
    addApps(mentions, document.layout.favourites.map { it.app })
    document.layout.folders.forEach { folder -> addApps(mentions, folder.items) }
    addApps(mentions, document.layout.renames.map { it.app })
    addApps(mentions, document.layout.hiddenApps.map { it.app })
    addApps(mentions, document.layout.popupContent.map { it.app })
    addApps(mentions, document.layout.iconChoices.map { it.app })
    document.layout.widgets.forEach { mentions += it.providerPackage to it.profileKind }
    document.layout.listedShortcuts.orEmpty().forEach { mentions += it.packageName to it.profileKind }
    document.layout.modes.orEmpty().forEach { mode ->
        addApps(mentions, mode.favourites)
        addApps(mentions, mode.hidden)
    }
    document.usageHistory.orEmpty().forEach { record ->
        val mention = usageMention(record)
        if (mention != null) mentions += mention.packageName to mention.profileKind
    }
    val settings = document.settings.resolved()
    val packageKeys = listOf(
        SettingKey.CLOCK_TAP_PACKAGE,
        SettingKey.DATE_TAP_PACKAGE,
        SettingKey.GLANCE_WEATHER_PACKAGE,
    )
    packageKeys.forEach { key ->
        val packageName = settings.texts[key].orEmpty()
        if (packageName.isNotBlank()) mentions += packageName to ProfileKind.PERSONAL
    }
    return mentions
}

private fun addApps(
    mentions: MutableSet<Pair<String, ProfileKind>>,
    apps: List<dev.sebesta.dastlauncher.data.backup.AppReference>,
) {
    apps.forEach { mentions += it.packageName to it.profileKind }
}

private fun mentionInstalled(
    packageName: String,
    profile: ProfileKind,
    device: DeviceSnapshot,
    index: InstalledIndex,
): Boolean {
    val workMissing = profile == ProfileKind.WORK && !device.workProfilePresent
    return !workMissing && index.hasPackage(packageName, profile)
}

private fun putCount(counts: MutableMap<BackupSection, Int>, section: BackupSection, count: Int) {
    if (count > 0) counts[section] = count
}

private fun settingsChanged(
    current: BackupSettings,
    applied: BackupSettings,
    currentWeb: WebSearchChoice,
    appliedWeb: WebSearchChoice,
): Int {
    val left = current.resolved()
    val right = applied.resolved()
    var count = left.flags.count { right.flags[it.key] != it.value }
    count += left.numbers.count { right.numbers[it.key] != it.value }
    count += left.texts.count { right.texts[it.key] != it.value }
    count += left.choices.count { right.choices[it.key] != it.value }
    count += left.lists.count { right.lists[it.key] != it.value }
    if (currentWeb.sanitised() != appliedWeb.sanitised()) count += 1
    return count
}

private fun favouriteCount(request: ImportRequest, favourites: List<Favourite>?, folders: List<BackupFolder>?): Int {
    val favouriteChanges = listCount(request.currentLayout.favourites, favourites)
    val folderChanges = listCount(request.currentLayout.folders, folders)
    return favouriteChanges + folderChanges
}

private fun <T> listCount(current: List<T>, applied: List<T>?): Int = when {
    applied == null || applied == current -> 0
    applied.isEmpty() -> current.size
    else -> applied.size
}
