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

/**
 * What home keeps about its rows: the favourites and their order, an entry's name and how much of it shows.
 * `:data:library` persists them, so they survive a restart. A Private Space entry is refused, because nothing about it
 * may be written.
 */
@Suppress("TooManyFunctions")
interface HomeLibrarySource {
    /** Every favourite row, from the top of the block to the bottom, shortcut rows included. */
    val favourites: Flow<List<FavouriteItem>>

    /** Appends the app to the end of the block. False when it is already there, or when the write is refused. */
    suspend fun addFavourite(app: AppEntry): Boolean

    suspend fun removeFavourite(app: AppEntry): Boolean

    /** Moves the row at [fromIndex] to [toIndex], counted over the whole favourites list. */
    suspend fun moveFavourite(moved: FavouriteItem, anchor: FavouriteItem): Boolean

    /** Sets the level. [HiddenLevel.Shown] clears it; favourites and folders keep the app either way. */
    suspend fun setHiddenLevel(app: AppEntry, level: HiddenLevel): Boolean

    /** The blocks each app's Row popup hides. Apps without a row show every block. */
    val popupContent: Flow<List<PopupContentOverride>>

    /** Sets the blocks [app]'s Row popup hides. An empty set restores the default. */
    suspend fun setPopupContent(app: AppEntry, hidden: Set<StoredPopupContentBlock>): Boolean

    /** Sets the custom label. Blank text returns the app to its system label. */
    suspend fun rename(app: AppEntry, label: String): Boolean

    /** Pins [shortcutId] of [app] as a favourite row (app-popup rule 14). False for private entries. */
    suspend fun addShortcutFavourite(app: AppEntry, shortcutId: String): Boolean

    /** Unpins [shortcutId] of [app] from favourites and every folder (app-popup rule 14). */
    suspend fun removeShortcutFavourite(app: AppEntry, shortcutId: String): Boolean

    /**
     * The shortcut ids of [app]'s package and profile pinned in favourites or a folder — the complete set the
     * platform's pinned report replaces, never a delta (app-popup rule 51).
     */
    suspend fun pinnedShortcutIds(app: AppEntry): Set<String>

    /** The listed shortcuts: pinned by another app, in the alphabetical list whether favourite or not. */
    val listedShortcuts: Flow<List<ShortcutKey>>

    /** The user's custom labels, apps and shortcuts alike; a shortcut row shows its own when it has one. */
    val customLabels: Flow<List<CustomLabel>>

    /** Appends a stored shortcut to favourites. False when it is already there. */
    suspend fun addShortcutFavourite(key: ShortcutKey): Boolean

    /**
     * Removes a stored shortcut's favourite row. For a listed shortcut that is all: it stays in the list,
     * its folders and its custom label. For one pinned from an App sheet it unpins everywhere.
     */
    suspend fun removeShortcutFavourite(key: ShortcutKey): Boolean

    /** Removes a listed shortcut completely: list, favourites, every folder and its custom label. */
    suspend fun removeListedShortcut(key: ShortcutKey): Boolean

    /** Renames a stored shortcut. Blank text returns it to its system label. */
    suspend fun renameShortcut(key: ShortcutKey, label: String): Boolean

    /** Everything stored about [key], read before a removal so Undo can restore it; null when unstored. */
    suspend fun snapshotShortcut(key: ShortcutKey): ShortcutSnapshot?

    /** Puts a [snapshotShortcut] back, idempotently. */
    suspend fun restoreShortcut(snapshot: ShortcutSnapshot): Boolean

    /**
     * The complete pinned set for [key]'s package and profile (rule 51), for the report after a shortcut
     * removal or restore, when there may be no owning entry to ask through.
     */
    suspend fun pinnedShortcutIds(key: ShortcutKey): Set<String>

    /*
     * The undo restore writes (queue points 71-72/82, wiring A3): put a removed row, a folder
     * member or a whole deleted folder back at the position its snapshot recorded. Each is one
     * store transaction and fail-closed: a Private Space entry writes nothing and answers false,
     * so an undo can never restore around a refusal. Positions clamp to the current list. The
     * defaults answer false so a fake that does not exercise undo stays honest instead of
     * pretending a restore landed; the real source overrides all four.
     */

    /** Inserts [target] into favourites at [index], or answers true when it is already back. */
    suspend fun insertFavouriteAt(target: LibraryTarget, index: Int): Boolean = false

    /** Inserts [member] into folder [folderId] at [index]; false when the folder is gone. */
    suspend fun insertFolderMemberAt(folderId: Long, member: LibraryTarget, index: Int): Boolean = false

    /** Re-creates folder [folderId] with [members] under its old id, at favourite row [favouriteIndex]. */
    suspend fun restoreFolder(
        folderId: Long,
        name: String,
        members: List<LibraryTarget>,
        favouriteIndex: Int?,
    ): Boolean = false

    /** Sets the stored level for [key] directly, for undo, where no [AppEntry] may exist any more. */
    suspend fun setHiddenLevel(key: AppKey, level: StoredHiddenLevel): Boolean = false
}
