package dev.sebesta.dastlauncher.data.library

/**
 * Everything removing one shortcut takes away, captured before the removal so Undo puts it back where it
 * was instead of appending it at the end: whether it was listed, its favourite position, every folder it
 * belonged to with its position there, and its custom label.
 *
 * A folder whose only member the shortcut was is deleted by the removal, favourite row and all, so the
 * snapshot carries that folder's name and favourite position too and restoring recreates it. Positions
 * are clamped to the list they return to, because the user may have reordered while the snackbar showed.
 */
data class ShortcutSnapshot(
    val key: ShortcutKey,
    val wasListed: Boolean,
    val favouriteIndex: Int?,
    val folders: List<FolderMembership>,
    val customLabel: String?,
) {
    data class FolderMembership(
        val folderId: Long,
        val folderName: String,
        val memberIndex: Int,
        /** The folder's own favourite position, for recreating it when the removal deleted it. */
        val folderFavouriteIndex: Int?,
    )
}
