package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.AppRename
import dev.sebesta.dastlauncher.data.backup.BackupFolder
import dev.sebesta.dastlauncher.data.backup.BackupMode
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.Favourite
import dev.sebesta.dastlauncher.data.backup.HiddenApp
import dev.sebesta.dastlauncher.data.backup.IconChoice
import dev.sebesta.dastlauncher.data.backup.InstalledApp
import dev.sebesta.dastlauncher.data.backup.ListedShortcut
import dev.sebesta.dastlauncher.data.backup.PopupContentOverride
import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.SkipReason
import dev.sebesta.dastlauncher.data.backup.SkippedItem
import dev.sebesta.dastlauncher.data.backup.UsageRecord
import dev.sebesta.dastlauncher.data.backup.WebSearchChoice
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement

internal data class PlannedLists(
    val favourites: List<Favourite>?,
    val folders: List<BackupFolder>?,
    val renames: List<AppRename>?,
    val hidden: List<HiddenApp>?,
    val popupContent: List<PopupContentOverride>?,
    val icons: List<IconChoice>?,
    val widgets: List<WidgetPlacement>?,
    val usage: List<UsageRecord>?,
    val listedShortcuts: List<ListedShortcut>? = null,
    val modes: List<BackupMode>? = null,
)

internal data class AdjustedSettings(
    val settings: BackupSettings,
    val webSearch: WebSearchChoice,
    val repairs: List<String>,
)

internal class ImportDraft {
    val skipped = mutableListOf<SkippedItem>()
    val unreadableSections = mutableSetOf<BackupSection>()
    var missingApps: Int = 0
    var missingIconPacks: Int = 0
    var missingWorkProfiles: Int = 0
    var missingShortcuts: Int = 0
    var modeEntriesKeptForMissingApps: Int = 0

    fun skip(section: BackupSection, reason: SkipReason, packageName: String) {
        when (reason) {
            SkipReason.MISSING_APP -> missingApps += 1
            SkipReason.MISSING_ICON_PACK -> missingIconPacks += 1
            SkipReason.MISSING_WORK_PROFILE -> missingWorkProfiles += 1
            SkipReason.MISSING_SHORTCUT -> missingShortcuts += 1
        }
        skipped += SkippedItem(section, reason, packageName)
    }
}

internal fun sectionOpen(section: BackupSection, selected: Set<BackupSection>, invalid: Set<BackupSection>): Boolean =
    section in selected && section !in invalid

internal class InstalledIndex(apps: List<InstalledApp>) {
    private val activities = apps.map { Triple(it.packageName, it.activityName, it.profileKind) }.toSet()
    private val packages = apps.map { it.packageName to it.profileKind }.toSet()

    fun hasActivity(app: AppReference): Boolean =
        Triple(app.packageName, app.activityName, app.profileKind) in activities

    fun hasPackage(packageName: String, profile: ProfileKind): Boolean = (packageName to profile) in packages
}
