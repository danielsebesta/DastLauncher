package dev.sebesta.dastlauncher.data.library

import kotlinx.coroutines.flow.Flow

/**
 * Favourites, folders, custom labels and hidden level for personal and work entries. DastLauncher's own entry
 * can never be renamed or hidden, so settings always stays reachable from the app list.
 *
 * Private Space targets are refused and nothing about them is written. A folder holds apps and pinned shortcuts;
 * removing its last member deletes the folder. Blank text clears a custom label. Hiding an app leaves it in
 * favourites and folders.
 */
@Suppress("TooManyFunctions")
interface LibraryStore {
    /** Favourite rows from the top of the block to the bottom. */
    val favourites: Flow<List<FavouriteItem>>

    /** Folders in favourite order. Each folder's members run from top to bottom. */
    val folders: Flow<List<Folder>>

    /** Custom labels. Absent entries use their system or shortcut label. */
    val customLabels: Flow<List<CustomLabel>>

    /** Apps that are not [HiddenLevel.Shown]. */
    val hiddenApps: Flow<List<HiddenApp>>

    /** Row popup overrides. Apps without a row show every block. */
    val popupContent: Flow<List<PopupContentOverride>>

    /**
     * Shortcuts another app asked DastLauncher to pin. They belong to the alphabetical list independently of
     * favourites and folders (app-popup rule 28).
     */
    val listedShortcuts: Flow<List<ShortcutKey>>

    /** Appends [target]. Returns false when it is already a favourite, or when it is private or blank. */
    suspend fun addFavourite(target: LibraryTarget): Boolean

    /**
     * Removes an app from favourites and leaves its folder membership alone. A listed shortcut loses only its
     * favourite row and stays in the alphabetical list, its folders and its custom label. Any other shortcut is
     * unpinned from favourites and every folder; a folder that loses its last member is deleted.
     */
    suspend fun removeFavourite(target: LibraryTarget): Boolean

    /**
     * Lists [key] in the alphabetical list and appends it to favourites, atomically. False when [key] is private
     * or blank. Listing an already listed shortcut only restores its favourite row.
     */
    suspend fun addListedShortcutFavourite(key: ShortcutKey): Boolean

    /** Removes [key] from the list, favourites and every folder, with its custom label. */
    suspend fun removeListedShortcut(key: ShortcutKey): Boolean

    /**
     * Replaces the listed registry with [keys] in one transaction, touching nothing else: favourite
     * rows, folder memberships and custom labels stay, for the caller (a backup restore) to reconcile
     * with the placements it carries. False, with nothing written, when any key may not be stored
     * (private or blank); duplicates are stored once.
     */
    suspend fun replaceListedShortcuts(keys: List<ShortcutKey>): Boolean

    /** Moves the favourite row [moved] to where [anchor] stands. False when either is not a favourite. */
    suspend fun moveFavourite(moved: FavouriteItem, anchor: FavouriteItem): Boolean

    /**
     * Creates a folder named [name], puts [member] in it and appends the folder to the favourites.
     * Returns null when the name is blank or [member] cannot be stored.
     */
    suspend fun createFolder(name: String, member: LibraryTarget): Long?

    /** Renames a folder. Blank text is refused, so a folder never loses its name. */
    suspend fun renameFolder(folderId: Long, name: String): Boolean

    /** Deletes the folder, its favourite row, and unpins shortcuts that were only in it. */
    suspend fun deleteFolder(folderId: Long): Boolean

    /** Appends [member] to the folder. Returns false when it is already a member or cannot be stored. */
    suspend fun addFolderMember(folderId: Long, member: LibraryTarget): Boolean

    /** Removes [member]. Deleting the last member deletes the folder. */
    suspend fun removeFolderMember(folderId: Long, member: LibraryTarget): Boolean

    /**
     * Moves [member] to [toIndex] in the folder's order, a position in the current member list. Returns false when
     * either is unknown.
     */
    suspend fun moveFolderMember(folderId: Long, member: LibraryTarget, toIndex: Int): Boolean

    /**
     * Sets a custom label. Empty or blank text clears it. A shortcut can be renamed only while it is pinned
     * or listed.
     */
    suspend fun rename(target: LibraryTarget, text: String): Boolean

    /** Sets the hidden level of an app. [HiddenLevel.Shown] clears the stored level. */
    suspend fun setHiddenLevel(key: AppKey, level: HiddenLevel): Boolean

    /** Sets the blocks an app's Row popup hides. An empty set restores the default. Private entries are refused. */
    suspend fun setPopupContent(key: AppKey, hidden: Set<PopupContentBlock>): Boolean

    /**
     * Everything stored about [key] — listed record, favourite and folder positions, custom label — read
     * before a removal so the snackbar's Undo can put it back exactly. Null when nothing is stored, or the
     * key may not be stored (private or blank).
     */
    suspend fun snapshotShortcut(key: ShortcutKey): ShortcutSnapshot?

    /** Puts a [snapshotShortcut] back, idempotently. False only for a snapshot that may not be stored. */
    suspend fun restoreShortcut(snapshot: ShortcutSnapshot): Boolean

    /**
     * Inserts [target] as a favourite at [index], clamped to the current list, pushing rows below it
     * down. For undo: the row returns to its old slot, not the end. True when the target is a
     * favourite afterwards — already being one (pinned again while the snackbar showed) is left
     * where it is and also true. False when [target] is private or blank. The default refuses, so a
     * store without undo support fails closed instead of appending.
     */
    suspend fun insertFavouriteAt(target: LibraryTarget, index: Int): Boolean = false

    /**
     * Inserts [member] into the folder at [index], clamped to its current members. For undo of a
     * favourite removal that unpinned a shortcut from its folders. True when the member is in the
     * folder afterwards; false when the folder does not exist (the caller recreates it with
     * [restoreFolder] first) or [member] is private or blank.
     */
    suspend fun insertFolderMemberAt(folderId: Long, member: LibraryTarget, index: Int): Boolean = false

    /**
     * Recreates a deleted folder under its old [folderId], with [name], [members] in order and its
     * favourite row at [favouriteIndex] (clamped; null for no row), in one transaction. For undo of
     * a folder delete, so anything still holding the id finds the same folder. All-or-nothing:
     * false, writing nothing, when the id is not positive, the name is blank or too long, [members]
     * is empty, duplicated, or holds a private or blank entry, or a folder with this id already
     * exists — an existing folder is never clobbered or merged into.
     */
    suspend fun restoreFolder(
        folderId: Long,
        name: String,
        members: List<LibraryTarget>,
        favouriteIndex: Int?,
    ): Boolean = false
}
