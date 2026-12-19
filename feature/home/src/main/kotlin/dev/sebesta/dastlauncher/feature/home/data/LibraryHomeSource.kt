package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.apps.storedLevel
import dev.sebesta.dastlauncher.data.apps.storedProfile
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.data.library.PopupContentOverride
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.ShortcutSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import dev.sebesta.dastlauncher.data.library.HiddenLevel as StoredHiddenLevel
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

/** Home's rows and writes, kept by `:data:library`. */
@Suppress("TooManyFunctions")
internal class LibraryHomeSource @Inject constructor(private val store: LibraryStore) : HomeLibrarySource {
    override val favourites: Flow<List<FavouriteItem>> = store.favourites

    override val popupContent: Flow<List<PopupContentOverride>> = store.popupContent

    override val listedShortcuts: Flow<List<ShortcutKey>> = store.listedShortcuts

    override val customLabels: Flow<List<CustomLabel>> = store.customLabels

    override suspend fun addFavourite(app: AppEntry): Boolean =
        app.libraryTarget()?.let { store.addFavourite(it) } ?: false

    override suspend fun removeFavourite(app: AppEntry): Boolean =
        app.libraryTarget()?.let { store.removeFavourite(it) } ?: false

    override suspend fun moveFavourite(moved: FavouriteItem, anchor: FavouriteItem): Boolean =
        store.moveFavourite(moved, anchor)

    override suspend fun setHiddenLevel(app: AppEntry, level: HiddenLevel): Boolean =
        app.libraryAppKey()?.let { store.setHiddenLevel(it, level.storedLevel()) } ?: false

    override suspend fun setPopupContent(app: AppEntry, hidden: Set<PopupContentBlock>): Boolean =
        app.libraryAppKey()?.let { store.setPopupContent(it, hidden) } ?: false

    override suspend fun rename(app: AppEntry, label: String): Boolean =
        app.libraryTarget()?.let { store.rename(it, label) } ?: false

    override suspend fun addShortcutFavourite(app: AppEntry, shortcutId: String): Boolean =
        app.shortcutTarget(shortcutId)?.let { store.addFavourite(it) } ?: false

    override suspend fun removeShortcutFavourite(app: AppEntry, shortcutId: String): Boolean =
        app.shortcutTarget(shortcutId)?.let { store.removeFavourite(it) } ?: false

    override suspend fun addShortcutFavourite(key: ShortcutKey): Boolean =
        store.addFavourite(LibraryTarget.Shortcut(key))

    override suspend fun removeShortcutFavourite(key: ShortcutKey): Boolean =
        store.removeFavourite(LibraryTarget.Shortcut(key))

    override suspend fun removeListedShortcut(key: ShortcutKey): Boolean = store.removeListedShortcut(key)

    override suspend fun renameShortcut(key: ShortcutKey, label: String): Boolean =
        store.rename(LibraryTarget.Shortcut(key), label)

    override suspend fun snapshotShortcut(key: ShortcutKey): ShortcutSnapshot? = store.snapshotShortcut(key)

    override suspend fun restoreShortcut(snapshot: ShortcutSnapshot): Boolean = store.restoreShortcut(snapshot)

    override suspend fun pinnedShortcutIds(key: ShortcutKey): Set<String> {
        val keys = store.favourites.first().filterIsInstance<FavouriteItem.Shortcut>().map { it.key } +
            store.folders.first().flatMap { it.members }.filterIsInstance<FolderMember.Shortcut>().map { it.key } +
            store.listedShortcuts.first()
        return pinnedIdsIn(keys, key.packageName, key.profile)
    }

    override suspend fun insertFavouriteAt(target: LibraryTarget, index: Int): Boolean =
        if (target.isPrivate()) false else store.insertFavouriteAt(target, index)

    override suspend fun insertFolderMemberAt(folderId: Long, member: LibraryTarget, index: Int): Boolean =
        if (member.isPrivate()) false else store.insertFolderMemberAt(folderId, member, index)

    override suspend fun restoreFolder(
        folderId: Long,
        name: String,
        members: List<LibraryTarget>,
        favouriteIndex: Int?,
    ): Boolean =
        if (members.any { it.isPrivate() }) {
            false
        } else {
            store.restoreFolder(folderId, name, members, favouriteIndex)
        }

    override suspend fun setHiddenLevel(key: AppKey, level: StoredHiddenLevel): Boolean =
        if (key.profile == StoredProfileKind.Private) false else store.setHiddenLevel(key, level)

    override suspend fun pinnedShortcutIds(app: AppEntry): Set<String> {
        if (app.profileKind == ProfileKind.Private) return emptySet()
        val packageName = app.id.packageName
        val profile = app.profileKind.storedProfile()
        // Listed shortcuts join the union: the platform report replaces the package's whole pinned set (rule 51),
        // so leaving a listed PWA out would unpin it on the platform while it stays in the alphabetical list.
        val keys = store.favourites.first().filterIsInstance<FavouriteItem.Shortcut>().map { it.key } +
            store.folders.first().flatMap { it.members }.filterIsInstance<FolderMember.Shortcut>().map { it.key } +
            store.listedShortcuts.first()
        return pinnedIdsIn(keys, packageName, profile)
    }
}

/** Null for a private app or a blank shortcut id, so no write for it ever reaches the store. */
internal fun AppEntry.shortcutTarget(shortcutId: String): LibraryTarget.Shortcut? {
    if (profileKind == ProfileKind.Private || shortcutId.isBlank()) return null
    return LibraryTarget.Shortcut(
        ShortcutKey(packageName = id.packageName, shortcutId = shortcutId, profile = profileKind.storedProfile()),
    )
}

/** The ids of [keys] that belong to [packageName] in [profile]; the pinned set is keyed by package, not activity. */
internal fun pinnedIdsIn(
    keys: List<ShortcutKey>,
    packageName: String,
    profile: StoredProfileKind,
): Set<String> = keys
    .filter { it.packageName == packageName && it.profile == profile }
    .map { it.shortcutId }
    .toSet()

/** Null for a private app, so no write for it ever reaches the store. */
internal fun AppEntry.libraryTarget(): LibraryTarget? = libraryAppKey()?.let(LibraryTarget::App)

/** A stored Private Space identity never reaches a restore write, whatever snapshot named it. */
private fun LibraryTarget.isPrivate(): Boolean = when (this) {
    is LibraryTarget.App -> key.profile == StoredProfileKind.Private
    is LibraryTarget.Shortcut -> key.profile == StoredProfileKind.Private
}

private fun AppEntry.libraryAppKey(): AppKey? =
    if (profileKind == ProfileKind.Private) null else libraryKey()
