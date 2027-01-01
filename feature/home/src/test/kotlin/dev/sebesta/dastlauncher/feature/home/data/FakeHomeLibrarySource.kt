package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.apps.storedProfile
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.data.library.PopupContentOverride
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.ShortcutSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import dev.sebesta.dastlauncher.data.library.HiddenLevel as StoredHiddenLevel

internal class FakeHomeLibrarySource : HomeLibrarySource {
    val rows = MutableStateFlow<List<FavouriteItem>>(emptyList())
    val added = mutableListOf<AppEntry>()
    val removed = mutableListOf<AppEntry>()
    val hidden = mutableListOf<Pair<AppEntry, HiddenLevel>>()
    val restoredLevels = mutableListOf<Pair<AppKey, StoredHiddenLevel>>()
    val renamed = mutableListOf<Pair<AppEntry, String>>()
    val moves = mutableListOf<Pair<FavouriteItem, FavouriteItem>>()
    val shortcutPins = mutableListOf<Triple<AppEntry, String, Boolean>>()
    val popupOverrides = MutableStateFlow<List<PopupContentOverride>>(emptyList())
    val popupWrites = mutableListOf<Pair<AppEntry, Set<PopupContentBlock>>>()

    override val favourites: Flow<List<FavouriteItem>> = rows

    override val popupContent: Flow<List<PopupContentOverride>> = popupOverrides

    override suspend fun addFavourite(app: AppEntry): Boolean {
        if (app.profileKind == ProfileKind.Private) return false
        added += app
        val row = FavouriteItem.App(app.libraryKey())
        rows.update { if (row in it) it else it + row }
        return true
    }

    override suspend fun removeFavourite(app: AppEntry): Boolean {
        if (app.profileKind == ProfileKind.Private) return false
        removed += app
        rows.update { it - FavouriteItem.App(app.libraryKey()) }
        return true
    }

    override suspend fun moveFavourite(moved: FavouriteItem, anchor: FavouriteItem): Boolean {
        val current = rows.value.toMutableList()
        val from = current.indexOf(moved)
        val to = current.indexOf(anchor)
        if (from < 0 || to < 0) return false
        moves += moved to anchor
        current.add(to, current.removeAt(from))
        rows.value = current
        return true
    }

    override suspend fun setHiddenLevel(key: AppKey, level: StoredHiddenLevel): Boolean {
        restoredLevels += key to level
        return true
    }

    override suspend fun setHiddenLevel(app: AppEntry, level: HiddenLevel): Boolean {
        if (app.profileKind == ProfileKind.Private) return false
        hidden += app to level
        return true
    }

    override suspend fun rename(app: AppEntry, label: String): Boolean {
        if (app.profileKind == ProfileKind.Private) return false
        renamed += app to label
        return true
    }

    override suspend fun addShortcutFavourite(app: AppEntry, shortcutId: String): Boolean {
        if (app.profileKind == ProfileKind.Private || shortcutId.isBlank()) return false
        shortcutPins += Triple(app, shortcutId, true)
        val row = FavouriteItem.Shortcut(shortcutKey(app, shortcutId))
        rows.update { if (row in it) it else it + row }
        return true
    }

    override suspend fun removeShortcutFavourite(app: AppEntry, shortcutId: String): Boolean {
        if (app.profileKind == ProfileKind.Private) return false
        shortcutPins += Triple(app, shortcutId, false)
        rows.update { it - FavouriteItem.Shortcut(shortcutKey(app, shortcutId)) }
        return true
    }

    override suspend fun setPopupContent(app: AppEntry, hidden: Set<PopupContentBlock>): Boolean {
        if (app.profileKind == ProfileKind.Private) return false
        popupWrites += app to hidden
        val key = app.libraryKey()
        popupOverrides.value = popupOverrides.value.filterNot { it.key == key } +
            listOfNotNull(PopupContentOverride(key, hidden).takeIf { hidden.isNotEmpty() })
        return true
    }

    override suspend fun pinnedShortcutIds(app: AppEntry): Set<String> {
        if (app.profileKind == ProfileKind.Private) return emptySet()
        val profile = app.profileKind.storedProfile()
        return rows.value.filterIsInstance<FavouriteItem.Shortcut>()
            .map { it.key }
            .filter { it.packageName == app.id.packageName && it.profile == profile }
            .map { it.shortcutId }
            .toSet()
    }

    val listed = MutableStateFlow<List<ShortcutKey>>(emptyList())
    val labels = MutableStateFlow<List<CustomLabel>>(emptyList())
    val removedListed = mutableListOf<ShortcutKey>()
    val renamedShortcuts = mutableListOf<Pair<ShortcutKey, String>>()

    override val listedShortcuts: Flow<List<ShortcutKey>> = listed

    override val customLabels: Flow<List<CustomLabel>> = labels

    override suspend fun addShortcutFavourite(key: ShortcutKey): Boolean {
        val row = FavouriteItem.Shortcut(key)
        rows.update { if (row in it) it else it + row }
        return true
    }

    override suspend fun removeShortcutFavourite(key: ShortcutKey): Boolean {
        rows.update { it - FavouriteItem.Shortcut(key) }
        return true
    }

    override suspend fun removeListedShortcut(key: ShortcutKey): Boolean {
        removedListed += key
        rows.update { it - FavouriteItem.Shortcut(key) }
        listed.update { it - key }
        return true
    }

    override suspend fun renameShortcut(key: ShortcutKey, label: String): Boolean {
        renamedShortcuts += key to label
        return true
    }

    var keepsSnapshots = false

    override suspend fun snapshotShortcut(key: ShortcutKey): ShortcutSnapshot? {
        if (!keepsSnapshots) return null
        return ShortcutSnapshot(
            key = key,
            wasListed = key in listed.value,
            favouriteIndex = rows.value.indexOf(FavouriteItem.Shortcut(key)).takeIf { it >= 0 },
            folders = emptyList(),
            customLabel = null,
        )
    }

    override suspend fun restoreShortcut(snapshot: ShortcutSnapshot): Boolean {
        val row = FavouriteItem.Shortcut(snapshot.key)
        snapshot.favouriteIndex?.let { index ->
            rows.update { if (row in it) it else it.toMutableList().apply { add(index.coerceAtMost(size), row) } }
        }
        return true
    }

    override suspend fun starredShortcutIds(app: AppEntry): Set<String> = pinnedShortcutIds(app)

    override suspend fun pinnedShortcutIds(key: ShortcutKey): Set<String> =
        rows.value.filterIsInstance<FavouriteItem.Shortcut>()
            .map { it.key }
            .filter { it.packageName == key.packageName && it.profile == key.profile }
            .map { it.shortcutId }
            .toSet()

    private fun shortcutKey(app: AppEntry, shortcutId: String) =
        ShortcutKey(app.id.packageName, shortcutId, app.profileKind.storedProfile())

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
