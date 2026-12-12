package dev.sebesta.dastlauncher.core.backup.internal

import dev.sebesta.dastlauncher.core.backup.AppReference
import dev.sebesta.dastlauncher.core.backup.BackupFolder
import dev.sebesta.dastlauncher.core.backup.BackupSection
import dev.sebesta.dastlauncher.core.backup.BackupSettings
import dev.sebesta.dastlauncher.core.backup.Favourite
import dev.sebesta.dastlauncher.core.backup.IconChoice
import dev.sebesta.dastlauncher.core.backup.InstalledApp
import dev.sebesta.dastlauncher.core.backup.ProfileKind
import dev.sebesta.dastlauncher.core.backup.SkipReason
import dev.sebesta.dastlauncher.core.backup.SkippedItem
import dev.sebesta.dastlauncher.core.backup.UsageRecord
import dev.sebesta.dastlauncher.core.backup.WebSearchChoice
import dev.sebesta.dastlauncher.core.backup.WidgetPlacement

internal data class PlannedLists(
    val favourites: List<Favourite>?,
    val folders: List<BackupFolder>?,
    val renames: List<dev.sebesta.dastlauncher.core.backup.AppRename>?,
    val hidden: List<dev.sebesta.dastlauncher.core.backup.HiddenApp>?,
    val icons: List<IconChoice>?,
    val widgets: List<WidgetPlacement>?,
    val usage: List<UsageRecord>?,
)

internal data class AdjustedSettings(
    val settings: BackupSettings,
    val webSearch: WebSearchChoice,
    val repairs: List<String>,
)

internal class ImportDraft {
    val skipped = mutableListOf<SkippedItem>()
    var missingApps: Int = 0
    var missingIconPacks: Int = 0
    var missingWorkProfiles: Int = 0

    fun skip(section: BackupSection, reason: SkipReason, packageName: String) {
        when (reason) {
            SkipReason.MISSING_APP -> missingApps += 1
            SkipReason.MISSING_ICON_PACK -> missingIconPacks += 1
            SkipReason.MISSING_WORK_PROFILE -> missingWorkProfiles += 1
        }
        skipped += SkippedItem(section, reason, packageName)
    }
}

internal class InstalledIndex(apps: List<InstalledApp>) {
    private val activities = apps.map { Triple(it.packageName, it.activityName, it.profileKind) }.toSet()
    private val packages = apps.map { it.packageName to it.profileKind }.toSet()

    fun hasActivity(app: AppReference): Boolean =
        Triple(app.packageName, app.activityName, app.profileKind) in activities

    fun hasPackage(packageName: String, profile: ProfileKind): Boolean = (packageName to profile) in packages
}
