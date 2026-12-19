package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.AppRename
import dev.sebesta.dastlauncher.data.backup.BackupFolder
import dev.sebesta.dastlauncher.data.backup.BackupLayout
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.Favourite
import dev.sebesta.dastlauncher.data.backup.ListedShortcut
import dev.sebesta.dastlauncher.data.backup.ListedShortcutFolder
import dev.sebesta.dastlauncher.data.backup.StoredEntry
import dev.sebesta.dastlauncher.data.backup.StoredFolderMembership
import dev.sebesta.dastlauncher.data.backup.StoredIdentity
import dev.sebesta.dastlauncher.data.backup.StoredLauncherData
import dev.sebesta.dastlauncher.data.backup.StoredListedShortcut
import dev.sebesta.dastlauncher.data.backup.StoredListedShortcutFolder
import dev.sebesta.dastlauncher.data.backup.StoredProfile
import dev.sebesta.dastlauncher.data.backup.StoredUsage
import dev.sebesta.dastlauncher.data.backup.UsageKind
import dev.sebesta.dastlauncher.data.backup.UsageRecord
import dev.sebesta.dastlauncher.data.backup.WebSearchChoice
import dev.sebesta.dastlauncher.data.backup.WebSearchEngine
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.HiddenLevel
import dev.sebesta.dastlauncher.data.library.LaunchHistory
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.media.MusicAppRepository
import dev.sebesta.dastlauncher.data.search.WebEngineRepository
import dev.sebesta.dastlauncher.data.search.preferences.SearchPreferences
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import dev.sebesta.dastlauncher.feature.glance.MutableGlancePreferences
import dev.sebesta.dastlauncher.feature.settings.modes.ModesBackupBridge
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import kotlin.math.roundToLong
import dev.sebesta.dastlauncher.data.backup.HiddenApp as BackupHiddenApp
import dev.sebesta.dastlauncher.data.backup.HiddenLevel as BackupHiddenLevel
import dev.sebesta.dastlauncher.data.backup.PopupContentBlock as BackupPopupContentBlock
import dev.sebesta.dastlauncher.data.backup.PopupContentOverride as BackupPopupContentOverride
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfileKind

/**
 * Reads the live stores the way a backup carries them: the settings, the web search choice, the layout merged into
 * the entry records the exporter splits again, the widget placements and the launch history.
 *
 * App targets travel in the app sections. A listed shortcut (a PWA) travels in its own section with the
 * placements only it can name: its favourite row, its folder membership and its custom label. A shortcut
 * pinned from an App sheet is not listed and still has no record, so it and its label are left out.
 * Modes travel in their own section through [ModesBackupBridge]: the wallpaper reference, the NFC
 * tag id and the manual pin never leave the phone, and a Private Space entry is dropped there and
 * again in the exporter. The profile serial a live entry has on this phone is device-local: the codec never
 * writes it, so the stored records carry a placeholder the exporter drops. Per-app icon choices have no persistent
 * store today, so they export as none. Usage is the launch history of apps launched from DastLauncher; the
 * search usage store exposes no enumeration to read the rest from.
 */
internal class StoreBackupReader @Inject constructor(
    private val settings: SettingsRepository,
    private val launcherSettings: LauncherSettingsStore,
    private val searchPreferences: SearchPreferences,
    private val webEngines: WebEngineRepository,
    private val library: LibraryStore,
    private val launchHistory: LaunchHistory,
    private val widgetPlacements: WidgetPlacementStore,
    private val glancePreferences: MutableGlancePreferences,
    private val musicApps: MusicAppRepository,
    private val usageBreakerPause: UsageBreakerPauseSettings,
    private val modesStore: ModesStore,
) {
    suspend fun backupSettings(): BackupSettings = BackupSettingsMapping.fromLive(
        appearance = settings.appearance.first(),
        home = settings.home.first(),
        gestures = settings.gestures.first(),
        iconPacks = launcherSettings.iconPacks.first(),
        respectDoNotDisturb = launcherSettings.respectDoNotDisturb.first(),
        launchSingleMatch = searchPreferences.autoLaunch.first(),
        clockTapAction = glancePreferences.clockTapAction,
        dateTapAction = glancePreferences.dateTapAction,
        clockStyle = glancePreferences.clockStyle,
        nextEvent = glancePreferences.nextEvent,
        nextAlarm = glancePreferences.nextAlarm,
        batteryMode = glancePreferences.batteryMode,
        showRunningTimer = glancePreferences.showRunningTimer,
        weather = glancePreferences.weather,
        musicAppPackages = musicApps.markedPackages.first().sorted(),
        usageBreakerPauseSeconds = usageBreakerPause.pauseLength.first().inWholeSeconds.toInt(),
        summarySchedule = settings.summarySchedule.first(),
    )

    suspend fun webSearch(): WebSearchChoice {
        val chosen = webEngines.engine.first()
        return WebSearchChoice(
            defaultEngineId = chosen.id,
            engines = WebEngine.Defaults.map { engine ->
                WebSearchEngine(id = engine.id, enabled = engine.id == chosen.id, name = null, address = null)
            },
        )
    }

    /** The launch history as backup usage records: one app record per launched app, its decayed score as a long. */
    suspend fun usage(): List<UsageRecord> = launchHistory.ranked().first().mapNotNull { entry ->
        val kind = entry.key.profile.toBackupKind() ?: return@mapNotNull null
        UsageRecord(
            kind = UsageKind.APP,
            key = "${entry.key.packageName}/${entry.key.activityClass}",
            profileKind = kind,
            score = entry.score.roundToLong(),
            lastUsedEpochMillis = entry.lastLaunchedMillis,
        )
    }

    /** The current layout as the codec's layout records, for the import comparison. */
    suspend fun layout(): BackupLayout {
        val favourites = library.favourites.first()
        val folders = library.folders.first()
        val labels = library.customLabels.first()
        val hiddenApps = library.hiddenApps.first()
        val popupContent = library.popupContent.first()
        val listed = library.listedShortcuts.first()
        return BackupLayout(
            favourites = favourites.mapNotNull { item ->
                val app = (item as? FavouriteItem.App)?.key?.toAppReference() ?: return@mapNotNull null
                Favourite(app, favourites.indexOf(item))
            },
            // A folder holding only shortcuts has no app items to carry; the listed section carries it.
            folders = folders
                .filter { folder -> folder.members.any { it is FolderMember.App } }
                .map { folder -> folder.toBackupFolder(favourites, folders.indexOf(folder)) },
            renames = labels.mapNotNull { label ->
                val app = (label.target as? LibraryTarget.App)?.key?.toAppReference() ?: return@mapNotNull null
                AppRename(app, label.label)
            },
            hiddenApps = hiddenApps.mapNotNull { hidden ->
                val app = hidden.key.toAppReference() ?: return@mapNotNull null
                val level = hidden.level.toBackupLevel() ?: return@mapNotNull null
                BackupHiddenApp(app, level)
            },
            popupContent = popupContent.mapNotNull { choice ->
                val app = choice.key.toAppReference() ?: return@mapNotNull null
                BackupPopupContentOverride(app, choice.hidden.map { it.toBackupBlock() }.toSet())
            },
            iconChoices = emptyList(),
            widgets = widgetPlacements.list().filterNot { it.isPendingConfig }.mapNotNull { it.toBackupPlacement() },
            listedShortcuts = listed.mapNotNull { key ->
                key.toListedShortcut(favourites, folders, labels)
            },
            // Always present (empty included): the import comparison and the changed count need
            // the phone's modes even when the file's section is the one being replaced.
            modes = ModesBackupBridge.exportModes(modesStore.modes.first()),
        )
    }

    /** Every live record merged by app identity, as the exporter expects them. */
    suspend fun stored(): StoredLauncherData {
        val favourites = library.favourites.first()
        val folders = library.folders.first()
        val labels = library.customLabels.first()
        val hiddenApps = library.hiddenApps.first()
        val popupContent = library.popupContent.first()
        val listed = library.listedShortcuts.first()
        val entries = linkedMapOf<StoredIdentity, EntryBuilder>()
        fun builderFor(key: AppKey): EntryBuilder? {
            val profile = key.profile.toStoredProfile() ?: return null
            val identity = StoredIdentity(key.packageName, key.activityClass, profile, UNKNOWN_PROFILE_SERIAL)
            return entries.getOrPut(identity) { EntryBuilder() }
        }
        favourites.forEachIndexed { index, item ->
            (item as? FavouriteItem.App)?.let { builderFor(it.key)?.favouriteOrder = index }
        }
        for (folder in folders) {
            val order = folderOrderIn(favourites, folder, folders.indexOf(folder))
            for (member in folder.members) {
                (member as? FolderMember.App)?.let {
                    builderFor(it.key)?.folder =
                        StoredFolderMembership(folder.name, order)
                }
            }
        }
        for (label in labels) {
            (label.target as? LibraryTarget.App)?.let { builderFor(it.key)?.customLabel = label.label }
        }
        for (hidden in hiddenApps) {
            val level = hidden.level.toBackupLevel() ?: continue
            builderFor(hidden.key)?.hiddenLevel = level
        }
        for (choice in popupContent) {
            builderFor(choice.key)?.popupContent =
                choice.hidden.map { it.toBackupBlock() }.toSet()
        }
        return StoredLauncherData(
            entries = entries.map { (identity, builder) -> builder.toStoredEntry(identity) },
            widgets = widgetPlacements.list().filterNot { it.isPendingConfig }.map { it.toStoredWidget() },
            listedShortcuts = listed.mapNotNull { key ->
                key.toStoredListedShortcut(favourites, folders, labels)
            },
            modes = ModesBackupBridge.exportModes(modesStore.modes.first()),
            usage = usage().map { record ->
                StoredUsage(
                    kind = record.kind,
                    key = record.key,
                    profile = record.profileKind.toStoredProfile(),
                    profileSerial = UNKNOWN_PROFILE_SERIAL,
                    score = record.score,
                    lastUsedEpochMillis = record.lastUsedEpochMillis,
                )
            },
        )
    }
}

/** The placements of one listed shortcut, read from the rows that hold them. */
private class ListedPlacements(
    val favouriteOrder: Int?,
    val folderName: String?,
    val folderOrder: Int?,
    val memberOrder: Int?,
    val customLabel: String?,
)

private fun ShortcutKey.placements(
    favourites: List<FavouriteItem>,
    folders: List<Folder>,
    labels: List<dev.sebesta.dastlauncher.data.library.CustomLabel>,
): ListedPlacements {
    val folder = folders.firstOrNull { candidate ->
        candidate.members.any { it is FolderMember.Shortcut && it.key == this }
    }
    return ListedPlacements(
        favouriteOrder = favourites.indexOfFirst { it is FavouriteItem.Shortcut && it.key == this }
            .takeIf { it >= 0 },
        folderName = folder?.name,
        folderOrder = folder?.let { folderOrderIn(favourites, it, folders.indexOf(it)) },
        memberOrder = folder?.members
            ?.indexOfFirst { it is FolderMember.Shortcut && it.key == this }
            ?.takeIf { it >= 0 },
        customLabel = labels.firstOrNull { it.target == LibraryTarget.Shortcut(this) }?.label,
    )
}

private fun ShortcutKey.toListedShortcut(
    favourites: List<FavouriteItem>,
    folders: List<Folder>,
    labels: List<dev.sebesta.dastlauncher.data.library.CustomLabel>,
): ListedShortcut? {
    val kind = profile.toBackupKind() ?: return null
    val placements = placements(favourites, folders, labels)
    return ListedShortcut(
        packageName = packageName,
        shortcutId = shortcutId,
        profileKind = kind,
        favouriteOrder = placements.favouriteOrder,
        folder = placements.folderName?.let { name ->
            ListedShortcutFolder(
                name = name,
                order = placements.folderOrder ?: 0,
                memberOrder = placements.memberOrder ?: 0,
            )
        },
        customLabel = placements.customLabel,
    )
}

private fun ShortcutKey.toStoredListedShortcut(
    favourites: List<FavouriteItem>,
    folders: List<Folder>,
    labels: List<dev.sebesta.dastlauncher.data.library.CustomLabel>,
): StoredListedShortcut? {
    val storedProfile = profile.toStoredProfile() ?: return null
    val placements = placements(favourites, folders, labels)
    return StoredListedShortcut(
        packageName = packageName,
        shortcutId = shortcutId,
        profile = storedProfile,
        favouriteOrder = placements.favouriteOrder,
        folder = placements.folderName?.let { name ->
            StoredListedShortcutFolder(
                name = name,
                order = placements.folderOrder ?: 0,
                memberOrder = placements.memberOrder ?: 0,
            )
        },
        customLabel = placements.customLabel,
    )
}

private class EntryBuilder(
    var favouriteOrder: Int? = null,
    var folder: StoredFolderMembership? = null,
    var customLabel: String? = null,
    var hiddenLevel: BackupHiddenLevel? = null,
    var popupContent: Set<BackupPopupContentBlock>? = null,
) {
    fun toStoredEntry(identity: StoredIdentity): StoredEntry = StoredEntry(
        identity = identity,
        favouriteOrder = favouriteOrder,
        folder = folder,
        customLabel = customLabel,
        hiddenLevel = hiddenLevel,
        icon = null,
        popupContent = popupContent,
    )
}

private const val UNKNOWN_PROFILE_SERIAL: Long = 0L

private fun folderOrderIn(favourites: List<FavouriteItem>, folder: Folder, folderIndex: Int): Int {
    val rowIndex = favourites.indexOfFirst { item -> item is FavouriteItem.Folder && item.id == folder.id }
    return if (rowIndex >= 0) rowIndex else folderIndex
}

private fun Folder.toBackupFolder(favourites: List<FavouriteItem>, folderIndex: Int): BackupFolder = BackupFolder(
    name = name,
    order = folderOrderIn(favourites, this, folderIndex),
    items = members.mapNotNull { member -> (member as? FolderMember.App)?.key?.toAppReference() },
)

private fun AppKey.toAppReference(): AppReference? {
    val kind = profile.toBackupKind() ?: return null
    return AppReference(packageName, activityClass, kind)
}

private fun LibraryProfileKind.toBackupKind(): BackupProfileKind? = when (this) {
    LibraryProfileKind.Personal -> BackupProfileKind.PERSONAL
    LibraryProfileKind.Work -> BackupProfileKind.WORK
    LibraryProfileKind.Private -> null
}

private fun BackupProfileKind.toStoredProfile(): StoredProfile = when (this) {
    BackupProfileKind.PERSONAL -> StoredProfile.PERSONAL
    BackupProfileKind.WORK -> StoredProfile.WORK
}

private fun LibraryProfileKind.toStoredProfile(): StoredProfile? = when (this) {
    LibraryProfileKind.Personal -> StoredProfile.PERSONAL
    LibraryProfileKind.Work -> StoredProfile.WORK
    LibraryProfileKind.Private -> null
}

private fun PopupContentBlock.toBackupBlock(): BackupPopupContentBlock = when (this) {
    PopupContentBlock.Widget -> BackupPopupContentBlock.WIDGET
    PopupContentBlock.Notifications -> BackupPopupContentBlock.NOTIFICATIONS
    PopupContentBlock.Shortcuts -> BackupPopupContentBlock.SHORTCUTS
}

private fun HiddenLevel.toBackupLevel(): BackupHiddenLevel? = when (this) {
    HiddenLevel.Shown -> null
    HiddenLevel.SearchOnly -> BackupHiddenLevel.SEARCH_ONLY
    HiddenLevel.Never -> BackupHiddenLevel.NEVER
}
