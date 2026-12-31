package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.PopupContentOverride
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.ShortcutSnapshot
import kotlinx.coroutines.flow.Flow
import dev.sebesta.dastlauncher.data.library.HiddenLevel as StoredHiddenLevel
import dev.sebesta.dastlauncher.data.library.PopupContentBlock as StoredPopupContentBlock

@Suppress("TooManyFunctions")
interface HomeLibrarySource {
    val favourites: Flow<List<FavouriteItem>>

    suspend fun addFavourite(app: AppEntry): Boolean

    suspend fun removeFavourite(app: AppEntry): Boolean

    suspend fun moveFavourite(moved: FavouriteItem, anchor: FavouriteItem): Boolean

    suspend fun setHiddenLevel(app: AppEntry, level: HiddenLevel): Boolean

    val popupContent: Flow<List<PopupContentOverride>>

    suspend fun setPopupContent(app: AppEntry, hidden: Set<StoredPopupContentBlock>): Boolean

    suspend fun rename(app: AppEntry, label: String): Boolean

    suspend fun addShortcutFavourite(app: AppEntry, shortcutId: String): Boolean

    suspend fun removeShortcutFavourite(app: AppEntry, shortcutId: String): Boolean

    suspend fun pinnedShortcutIds(app: AppEntry): Set<String>

    suspend fun starredShortcutIds(app: AppEntry): Set<String>

    val listedShortcuts: Flow<List<ShortcutKey>>

    val customLabels: Flow<List<CustomLabel>>

    suspend fun addShortcutFavourite(key: ShortcutKey): Boolean

    suspend fun removeShortcutFavourite(key: ShortcutKey): Boolean

    suspend fun removeListedShortcut(key: ShortcutKey): Boolean

    suspend fun renameShortcut(key: ShortcutKey, label: String): Boolean

    suspend fun snapshotShortcut(key: ShortcutKey): ShortcutSnapshot?

    suspend fun restoreShortcut(snapshot: ShortcutSnapshot): Boolean

    suspend fun pinnedShortcutIds(key: ShortcutKey): Set<String>

    suspend fun insertFavouriteAt(target: LibraryTarget, index: Int): Boolean = false

    suspend fun insertFolderMemberAt(folderId: Long, member: LibraryTarget, index: Int): Boolean = false

    suspend fun restoreFolder(
        folderId: Long,
        name: String,
        members: List<LibraryTarget>,
        favouriteIndex: Int?,
    ): Boolean = false

    suspend fun setHiddenLevel(key: AppKey, level: StoredHiddenLevel): Boolean = false
}
