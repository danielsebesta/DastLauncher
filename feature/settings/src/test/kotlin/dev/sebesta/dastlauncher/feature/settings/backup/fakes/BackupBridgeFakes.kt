package dev.sebesta.dastlauncher.feature.settings.backup.fakes

import dev.sebesta.dastlauncher.core.datastore.InstallIdGuard
import dev.sebesta.dastlauncher.core.datastore.InstallState
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.apps.ResolvedShortcut
import dev.sebesta.dastlauncher.data.apps.ShortcutIconSource
import dev.sebesta.dastlauncher.data.apps.ShortcutResolver
import dev.sebesta.dastlauncher.data.apps.ShortcutStartResult
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.HiddenApp
import dev.sebesta.dastlauncher.data.library.LaunchHistory
import dev.sebesta.dastlauncher.data.library.LaunchHistoryEntry
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.data.library.PopupContentOverride
import dev.sebesta.dastlauncher.data.library.ProfileKind
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.ShortcutSnapshot
import dev.sebesta.dastlauncher.data.media.HeadphoneConnection
import dev.sebesta.dastlauncher.data.media.MusicAppPackageWriter
import dev.sebesta.dastlauncher.data.media.MusicAppRepository
import dev.sebesta.dastlauncher.data.media.MusicAppSuggestion
import dev.sebesta.dastlauncher.data.search.preferences.SearchPreferences
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.shortcuts.AppShortcut
import dev.sebesta.dastlauncher.data.shortcuts.ShortcutRepository
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerPauseSettings
import dev.sebesta.dastlauncher.data.widgets.WidgetStackLimits
import dev.sebesta.dastlauncher.feature.settings.backup.BackupUndoCopyStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeSettingsRepository
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetCommit
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetStackRecord
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.io.IOException
import kotlin.time.Duration
import dev.sebesta.dastlauncher.core.model.ProfileKind as ModelProfileKind

internal class InMemoryBackupLibraryStore(
    favourites: List<FavouriteItem> = emptyList(),
    folders: List<Folder> = emptyList(),
    labels: List<CustomLabel> = emptyList(),
    hidden: List<HiddenApp> = emptyList(),
) : LibraryStore {
    val favouritesState = MutableStateFlow(favourites)
    val foldersState = MutableStateFlow(folders)
    val labelsState = MutableStateFlow(labels)
    val hiddenState = MutableStateFlow(hidden)
    val popupContentState = MutableStateFlow<List<PopupContentOverride>>(emptyList())
    val listedShortcutsState = MutableStateFlow<List<ShortcutKey>>(emptyList())

    var failNextAddFavourite: Boolean = false

    override val favourites: Flow<List<FavouriteItem>> = favouritesState
    override val folders: Flow<List<Folder>> = foldersState
    override val customLabels: Flow<List<CustomLabel>> = labelsState
    override val hiddenApps: Flow<List<HiddenApp>> = hiddenState
    override val popupContent: Flow<List<PopupContentOverride>> = popupContentState
    override val listedShortcuts: Flow<List<ShortcutKey>> = listedShortcutsState

    override suspend fun addFavourite(target: LibraryTarget): Boolean {
        if (failNextAddFavourite) {
            failNextAddFavourite = false
            return false
        }
        val item = target.toFavouriteItem() ?: return false
        if (item in favouritesState.value) return false
        favouritesState.update { it + item }
        return true
    }

    @Suppress("ReturnCount")
    override suspend fun removeFavourite(target: LibraryTarget): Boolean {
        val item = target.toFavouriteItem() ?: return false
        val listed = target is LibraryTarget.Shortcut && target.key in listedShortcutsState.value
        if (listed) {
            if (item !in favouritesState.value) return false
            favouritesState.update { current -> current.filterNot { it == item } }
            return true
        }
        if (item !in favouritesState.value && !inAnyFolder(target)) return false
        favouritesState.update { current -> current.filterNot { it == item } }
        removeFromFolders(target)
        return true
    }

    override suspend fun addListedShortcutFavourite(key: ShortcutKey): Boolean {
        if (key !in listedShortcutsState.value) listedShortcutsState.update { it + key }
        val item = FavouriteItem.Shortcut(key)
        if (item in favouritesState.value) return false
        favouritesState.update { it + item }
        return true
    }

    override suspend fun removeListedShortcut(key: ShortcutKey): Boolean {
        if (key !in listedShortcutsState.value) return false
        listedShortcutsState.update { current -> current.filterNot { it == key } }
        favouritesState.update { current -> current.filterNot { it == FavouriteItem.Shortcut(key) } }
        removeFromFolders(LibraryTarget.Shortcut(key))
        labelsState.update { current -> current.filterNot { it.target == LibraryTarget.Shortcut(key) } }
        return true
    }

    override suspend fun replaceListedShortcuts(keys: List<ShortcutKey>): Boolean {
        if (keys.any { it.profile == ProfileKind.Private || it.packageName.isBlank() || it.shortcutId.isBlank() }) {
            return false
        }
        listedShortcutsState.value = keys.distinct()
        return true
    }

    override suspend fun snapshotShortcut(key: ShortcutKey): ShortcutSnapshot? = null

    override suspend fun restoreShortcut(snapshot: ShortcutSnapshot): Boolean = false

    override suspend fun moveFavourite(moved: FavouriteItem, anchor: FavouriteItem): Boolean {
        val current = favouritesState.value
        val fromIndex = current.indexOf(moved)
        val toIndex = current.indexOf(anchor)
        if (fromIndex < 0 || toIndex < 0) return false
        favouritesState.update { list ->
            val moved = list.toMutableList()
            moved.add(toIndex, moved.removeAt(fromIndex))
            moved
        }
        return true
    }

    override suspend fun createFolder(name: String, member: LibraryTarget): Long? {
        val folderName = name.trim().takeIf { it.isNotEmpty() } ?: return null
        val folderMember = member.toFolderMember() ?: return null
        val id = nextFolderId()
        foldersState.update { it + Folder(id, folderName, listOf(folderMember)) }
        favouritesState.update { it + FavouriteItem.Folder(id) }
        return id
    }

    override suspend fun renameFolder(folderId: Long, name: String): Boolean {
        if (foldersState.value.none { it.id == folderId }) return false
        foldersState.update { list -> list.map { if (it.id == folderId) it.copy(name = name) else it } }
        return true
    }

    override suspend fun deleteFolder(folderId: Long): Boolean {
        if (foldersState.value.none { it.id == folderId }) return false
        foldersState.update { list -> list.filterNot { it.id == folderId } }
        favouritesState.update { list -> list.filterNot { it == FavouriteItem.Folder(folderId) } }
        return true
    }

    override suspend fun addFolderMember(folderId: Long, member: LibraryTarget): Boolean {
        val folderMember = member.toFolderMember() ?: return false
        val folder = foldersState.value.firstOrNull { it.id == folderId } ?: return false
        if (folderMember in folder.members) return false
        foldersState.update { list ->
            list.map { if (it.id == folderId) it.copy(members = it.members + folderMember) else it }
        }
        return true
    }

    override suspend fun removeFolderMember(folderId: Long, member: LibraryTarget): Boolean {
        val folderMember = member.toFolderMember() ?: return false
        val folder = foldersState.value.firstOrNull { it.id == folderId } ?: return false
        if (folderMember !in folder.members) return false
        if (folder.members.size == 1) return deleteFolder(folderId)
        foldersState.update { list ->
            list.map { if (it.id == folderId) it.copy(members = it.members - folderMember) else it }
        }
        return true
    }

    override suspend fun moveFolderMember(folderId: Long, member: LibraryTarget, toIndex: Int): Boolean {
        val folderMember = member.toFolderMember() ?: return false
        val folder = foldersState.value.firstOrNull { it.id == folderId } ?: return false
        val fromIndex = folder.members.indexOf(folderMember)
        if (fromIndex < 0 || toIndex !in folder.members.indices) return false
        foldersState.update { list ->
            list.map { current ->
                if (current.id != folderId) {
                    current
                } else {
                    val moved = current.members.toMutableList()
                    moved.add(toIndex, moved.removeAt(fromIndex))
                    current.copy(members = moved)
                }
            }
        }
        return true
    }

    override suspend fun rename(target: LibraryTarget, text: String): Boolean {
        val stored = target.toFavouriteItem() ?: return false
        if (target is LibraryTarget.Shortcut && !isPinned(target, stored)) return false
        labelsState.update { list ->
            val without = list.filterNot { it.target == target }
            if (text.isBlank()) without else without + CustomLabel(target, text)
        }
        return true
    }

    override suspend fun setHiddenLevel(key: AppKey, level: HiddenLevel): Boolean {
        if (key.profile == ProfileKind.Private) return false
        hiddenState.update { list ->
            val without = list.filterNot { it.key == key }
            if (level == HiddenLevel.Shown) without else without + HiddenApp(key, level)
        }
        return true
    }

    override suspend fun setPopupContent(key: AppKey, hidden: Set<PopupContentBlock>): Boolean {
        if (key.profile == ProfileKind.Private) return false
        popupContentState.update { list ->
            list.filterNot { it.key == key } +
                listOfNotNull(PopupContentOverride(key, hidden).takeIf { hidden.isNotEmpty() })
        }
        return true
    }

    private fun nextFolderId(): Long = (foldersState.value.maxOfOrNull { it.id } ?: 0L) + 1

    private fun inAnyFolder(target: LibraryTarget): Boolean {
        val member = target.toFolderMember() ?: return false
        return foldersState.value.any { member in it.members }
    }

    private fun isPinned(target: LibraryTarget, item: FavouriteItem): Boolean =
        item in favouritesState.value || inAnyFolder(target) ||
            (target is LibraryTarget.Shortcut && target.key in listedShortcutsState.value)

    private fun removeFromFolders(target: LibraryTarget) {
        val member = target.toFolderMember() ?: return
        for (folder in foldersState.value.toList()) {
            if (member in folder.members) {
                if (folder.members.size == 1) {
                    foldersState.update { list -> list.filterNot { it.id == folder.id } }
                    favouritesState.update { list -> list.filterNot { it == FavouriteItem.Folder(folder.id) } }
                } else {
                    foldersState.update { list ->
                        list.map { if (it.id == folder.id) it.copy(members = it.members - member) else it }
                    }
                }
            }
        }
    }

    override suspend fun insertFavouriteAt(target: LibraryTarget, index: Int): Boolean = false

    override suspend fun insertFolderMemberAt(folderId: Long, member: LibraryTarget, index: Int): Boolean = false

    override suspend fun restoreFolder(
        folderId: Long,
        name: String,
        members: List<LibraryTarget>,
        favouriteIndex: Int?,
    ): Boolean =
        false
}

private fun LibraryTarget.toFavouriteItem(): FavouriteItem? = when (this) {
    is LibraryTarget.App -> FavouriteItem.App(key).takeIf { key.profile != ProfileKind.Private }
    is LibraryTarget.Shortcut -> FavouriteItem.Shortcut(key).takeIf { key.profile != ProfileKind.Private }
}

private fun LibraryTarget.toFolderMember(): FolderMember? = when (this) {
    is LibraryTarget.App -> FolderMember.App(key).takeIf { key.profile != ProfileKind.Private }
    is LibraryTarget.Shortcut -> FolderMember.Shortcut(key).takeIf { key.profile != ProfileKind.Private }
}

internal class InMemoryWidgetPlacementStore(
    placements: List<WidgetPlacement> = emptyList(),
    stacks: List<WidgetStackRecord> = emptyList(),
) : WidgetPlacementStore {
    val placementsState = MutableStateFlow(placements)
    val stacksState = MutableStateFlow(stacks)
    private var createdStacks: Int = stacks.size

    override fun observeHomeInline(): Flow<WidgetPlacement?> =
        placementsState.map { list -> list.firstOrNull { !it.isPendingConfig } }

    override suspend fun list(): List<WidgetPlacement> = placementsState.value

    override suspend fun get(uuid: String): WidgetPlacement? = placementsState.value.firstOrNull { it.uuid == uuid }

    override suspend fun save(placement: WidgetPlacement) {
        placementsState.update { list -> list.filterNot { it.uuid == placement.uuid } + placement }
    }

    override suspend fun commit(uuid: String): WidgetCommit? {
        val placed = get(uuid)?.takeIf { it.isPendingConfig } ?: return null
        val replaced = placementsState.value.filter {
            it.surface == placed.surface && it.uuid != uuid &&
                !it.isPendingConfig
        }
        placementsState.update { list ->
            list.filterNot { candidate ->
                candidate.uuid != uuid && candidate.surface == placed.surface &&
                    !candidate.isPendingConfig
            }
                .map { if (it.uuid == uuid) it.copy(isPendingConfig = false) else it }
        }
        return WidgetCommit(placed.copy(isPendingConfig = false), replaced)
    }

    override fun observeStacks(): Flow<List<WidgetStackRecord>> = stacksState

    override suspend fun stacks(): List<WidgetStackRecord> = stacksState.value

    override suspend fun createStack(memberUuids: List<String>, activeIndex: Int): String? {
        val requested = memberUuids.distinct()
            .mapNotNull { uuid -> get(uuid)?.takeIf { !it.isPendingConfig && it.hostAppKey == null } }
        val surface = requested.firstOrNull()?.surface ?: return null
        val members = requested.filter { it.surface == surface }.take(WidgetStackLimits.MAX_WIDGETS)
        if (members.size < MIN_STACK_SIZE) return null
        createdStacks += 1
        val stackId = "stack-$createdStacks"
        val sortOrder = members.minOf { it.sortOrder }
        placementsState.update { list ->
            list.map { placement ->
                val page = members.indexOfFirst { it.uuid == placement.uuid }
                if (page < 0) placement else placement.copy(stackId = stackId, stackOrder = page, sortOrder = sortOrder)
            }
        }
        stacksState.update { list ->
            list + WidgetStackRecord(
                id = stackId,
                surface = surface,
                sortOrder = sortOrder,
                selectedPage = activeIndex.coerceIn(0, members.lastIndex),
                memberUuids = members.map { it.uuid },
            )
        }
        return stackId
    }

    override suspend fun resize(uuid: String, heightDp: Int) {
        placementsState.update { list -> list.map { if (it.uuid == uuid) it.copy(heightDp = heightDp) else it } }
    }

    override suspend fun delete(uuid: String) {
        val stack = stacksState.value.firstOrNull { uuid in it.memberUuids }
        placementsState.update { list -> list.filterNot { it.uuid == uuid } }
        if (stack == null) return
        val remaining = stack.memberUuids.filterNot { it == uuid }
        if (remaining.size >= MIN_STACK_SIZE) {
            stacksState.update { list ->
                list.map { if (it.id == stack.id) it.copy(memberUuids = remaining) else it }
            }
            placementsState.update { list ->
                list.map { placement ->
                    val page = remaining.indexOf(placement.uuid)
                    if (page < 0) placement else placement.copy(stackOrder = page)
                }
            }
        } else {
            stacksState.update { list -> list.filterNot { it.id == stack.id } }
            placementsState.update { list ->
                list.map { if (it.uuid in remaining) it.copy(stackId = null, stackOrder = 0) else it }
            }
        }
    }

    override fun observePopupWidgets(): Flow<List<WidgetPlacement>> = flowOf(emptyList())

    override suspend fun setFullWidth(uuid: String, fullWidth: Boolean) = Unit

    override suspend fun setFillsScreen(uuid: String, fillsScreen: Boolean) = Unit

    override suspend fun setReplacesClock(uuid: String, replacesClock: Boolean) = Unit

    override suspend fun moveOrder(uuid: String, delta: Int) = Unit

    override suspend fun stackTogether(anchorUuid: String, uuid: String): Boolean = false

    override suspend fun moveInStack(uuid: String, delta: Int): Boolean = false

    override suspend fun removeFromStack(uuid: String): Boolean = false

    override suspend fun selectStackPage(stackId: String, page: Int) = Unit
}

private const val MIN_STACK_SIZE: Int = 2

internal class FakeLauncherSettingsStore(
    iconPacks: List<String> = emptyList(),
    respectDoNotDisturb: Boolean = true,
) : LauncherSettingsStore {
    val iconPacksState = MutableStateFlow(iconPacks)
    val themeState = MutableStateFlow(ThemeMode.System)
    val respectState = MutableStateFlow(respectDoNotDisturb)

    override val iconPacks: StateFlow<List<String>> = iconPacksState
    override val respectDoNotDisturb: Flow<Boolean> = respectState
    override val themeMode: Flow<ThemeMode> = themeState
    override val iconShape: Flow<String?> = MutableStateFlow(null)
    override val useSystemFont: Flow<Boolean> = MutableStateFlow(false)

    override suspend fun setIconPacks(ordered: List<String>) {
        iconPacksState.value = ordered.filter { it.isNotBlank() }.distinct()
    }

    override suspend fun setRespectDoNotDisturb(respect: Boolean) {
        respectState.value = respect
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        themeState.value = mode
    }

    override suspend fun setIconShape(key: String) = Unit

    override suspend fun setUseSystemFont(value: Boolean) = Unit

    override val originalIcons: Flow<Boolean> = flowOf(false)

    override suspend fun setOriginalIcons(on: Boolean) = Unit

    override val notificationRules: Flow<Set<String>> = flowOf(emptySet())

    override suspend fun updateNotificationRules(transform: (Set<String>) -> Set<String>) = Unit

    override val pitchBlack: Flow<Boolean> = flowOf(false)

    override suspend fun setPitchBlack(on: Boolean) = Unit

    override val homeBlockOffsetDp: Flow<Int> = flowOf(LauncherSettingsStore.DEFAULT_HOME_BLOCK_OFFSET_DP)

    override suspend fun setHomeBlockOffsetDp(offsetDp: Int) = Unit
}

internal class FakeSearchPreferences(autoLaunch: Boolean = false) : SearchPreferences {
    val autoLaunchState = MutableStateFlow(autoLaunch)

    override val autoLaunch: StateFlow<Boolean> = autoLaunchState

    override suspend fun setAutoLaunch(enabled: Boolean) {
        autoLaunchState.value = enabled
    }
}

internal class FakeLaunchHistory(entries: List<LaunchHistoryEntry> = emptyList()) : LaunchHistory {
    val entriesState = MutableStateFlow(entries)

    override fun topApps(n: Int): Flow<List<LaunchHistoryEntry>> =
        entriesState.map { list -> list.sortedByDescending { it.score }.take(n) }

    override suspend fun recordLaunch(app: AppKey): Boolean {
        if (app.profile == ProfileKind.Private) return false
        entriesState.update { list ->
            val existing = list.firstOrNull { it.key == app }
            val updated = LaunchHistoryEntry(app, (existing?.score ?: 0.0) + 1, System.currentTimeMillis())
            list.filterNot { it.key == app } + updated
        }
        return true
    }

    override suspend fun forgetPackage(packageName: String, profile: ProfileKind) {
        entriesState.update { list ->
            list.filterNot { it.key.packageName == packageName && it.key.profile == profile }
        }
    }

    override suspend fun pruneTo(present: List<AppKey>) {
        entriesState.update { list -> list.filter { it.key in present } }
    }

    override suspend fun clear() {
        entriesState.value = emptyList()
    }
}

internal class FakeMusicAppStore : MusicAppRepository, MusicAppPackageWriter {
    val marked = MutableStateFlow<Set<String>>(emptySet())
    val connectionFlow = MutableStateFlow<HeadphoneConnection?>(null)
    val suggestionFlow = MutableStateFlow<MusicAppSuggestion?>(null)
    val replacedPackages = mutableListOf<Set<String>>()
    var loaded: CompletableDeferred<Unit> = CompletableDeferred(Unit)

    override val markedPackages: StateFlow<Set<String>> = marked
    override val connection: StateFlow<HeadphoneConnection?> = connectionFlow
    override val suggestion: StateFlow<MusicAppSuggestion?> = suggestionFlow

    override suspend fun awaitLoaded() = loaded.await()

    override suspend fun setMarked(entry: AppEntry, marked: Boolean) {
        this.marked.value = if (marked) {
            this.marked.value + entry.id.packageName
        } else {
            this.marked.value - entry.id.packageName
        }
    }

    override fun dismissSuggestion() {
        suggestionFlow.value = null
    }

    override suspend fun replaceMarkedPackages(packages: Set<String>) {
        replacedPackages += packages
        marked.value = packages
    }
}

internal class FakeUsageBreakerPauseSettings(
    pause: Duration = UsageBreakerPauseSettings.DEFAULT_PAUSE_LENGTH,
) : UsageBreakerPauseSettings {
    val pauseState = MutableStateFlow(pause)

    override val pauseLength: StateFlow<Duration> = pauseState

    override suspend fun setPauseLength(length: Duration) {
        pauseState.value = length
    }
}

internal class FakeInstallIdGuard(var state: InstallState = InstallState.Unchanged) : InstallIdGuard {
    var checks: Int = 0
        private set

    override fun check(): InstallState {
        checks += 1
        return state
    }
}

internal class FakeUndoCopyStore(initial: ByteArray? = null) : BackupUndoCopyStore {
    var savedBytes: ByteArray? = initial
        private set

    override suspend fun save(bytes: ByteArray) {
        savedBytes = bytes
    }

    override suspend fun read(): ByteArray? = savedBytes

    override suspend fun clear() {
        savedBytes = null
    }
}

internal class FailingSettingsRepository(
    private val delegate: FakeSettingsRepository,
) : SettingsRepository by delegate {
    override suspend fun setGestures(
        bindings: dev.sebesta.dastlauncher.core.gestures.GestureBindings,
    ): Unit = throw IOException("store refused")
}

internal class FakeShortcutResolver : ShortcutResolver {
    override val changes: Flow<String> = emptyFlow()

    override suspend fun resolve(
        keys: Collection<ShortcutKey>,
        profiles: List<AppProfile>,
    ): Map<ShortcutKey, ResolvedShortcut> = keys.associateWith { key ->
        val wanted = when (key.profile) {
            ProfileKind.Personal -> ModelProfileKind.Personal
            ProfileKind.Work -> ModelProfileKind.Work
            ProfileKind.Private -> null
        }
        val profile = wanted?.let { kind -> profiles.firstOrNull { it.kind == kind } }
        ResolvedShortcut(
            key = key,
            label = key.packageName,
            ownerLabel = null,
            activityName = null,
            profileKind = profile?.kind ?: ModelProfileKind.Personal,
            profileSerial = profile?.serial,
            state = if (profile == null) {
                ResolvedShortcut.State.Unavailable
            } else {
                ResolvedShortcut.State.Ready
            },
        )
    }

    override suspend fun icon(
        key: ShortcutKey,
        profiles: List<AppProfile>,
        densityDpi: Int,
    ): ShortcutIconSource? = null

    override suspend fun start(
        key: ShortcutKey,
        profiles: List<AppProfile>,
        sourceBounds: SourceBounds?,
    ): ShortcutStartResult = ShortcutStartResult.Refused

    override fun invalidateAll() = Unit
}

internal class FakeShortcutRepository : ShortcutRepository {
    val pinnedReports = mutableListOf<Pair<AppEntryId, List<String>>>()

    override fun isHost(): Boolean = false

    override fun cached(app: AppEntry): List<AppShortcut>? = null

    override suspend fun load(app: AppEntry): List<AppShortcut> = emptyList()

    override suspend fun icon(app: AppEntry, shortcutId: String, sizePx: Int): android.graphics.Bitmap? = null

    override suspend fun symbol(app: AppEntry, shortcutId: String): android.graphics.drawable.Drawable? = null

    override fun start(app: AppEntryId, shortcutId: String): Boolean = false

    override fun canPin(app: AppEntryId, shortcutId: String): Boolean = false

    override fun reportPinnedSet(app: AppEntryId, shortcutIds: List<String>) {
        pinnedReports += app to shortcutIds
    }
}
