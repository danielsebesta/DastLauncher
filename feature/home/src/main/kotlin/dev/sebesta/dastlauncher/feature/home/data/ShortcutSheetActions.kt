package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.feature.home.HomeShortcut

/** Where a Shortcut sheet was opened from, which decides the membership actions it offers. */
internal sealed interface ShortcutSheetOrigin {
    /** A favourite row, or the alphabetical list: favourite membership is the question. */
    data object Home : ShortcutSheetOrigin

    /** A folder's member row: leaving that folder is offered beside the favourite actions. */
    data class Folder(val folderId: Long) : ShortcutSheetOrigin
}

/**
 * One action of the Shortcut sheet, in the order the sheet draws them. The sheet renders this list and
 * nothing else, so which actions exist for a listed, pinned, favourite or folder shortcut is one pure
 * decision with tests, not conditions scattered through the composable.
 */
internal sealed interface ShortcutSheetAction {
    data object Rename : ShortcutSheetAction

    /** The folder picker: every folder with a checkbox, plus "New folder" (app-popup rule 34). */
    data object Folder : ShortcutSheetAction

    /** Opens the owning app's App sheet in place. Offered only when the index has that entry. */
    data object OpenOwnerSheet : ShortcutSheetAction

    /** Appends the shortcut to favourites. Offered when it is not a favourite yet. */
    data object AddToFavourites : ShortcutSheetAction

    /** Leaves the folder the sheet was opened from. The shortcut stays listed and stays a favourite. */
    data class RemoveFromFolder(val folderId: Long) : ShortcutSheetAction

    /**
     * Removes the favourite row. For a listed shortcut that is all it does: the row stays in the
     * alphabetical list, its folders and its custom label. For a shortcut pinned from an App sheet it
     * unpins it everywhere, as before. Either way the snackbar offers Undo.
     */
    data object RemoveFromFavourites : ShortcutSheetAction

    /**
     * Takes a listed shortcut out completely: list, favourites, every folder and its custom label, in
     * the error colour, with Undo. Never offered for a shortcut that is not listed, because there is no
     * list row to remove and "Remove from favourites" already unpins it.
     */
    data object RemoveFromList : ShortcutSheetAction
}

/**
 * The Shortcut sheet's actions for [shortcut]. An action that does not apply is left out, never shown
 * disabled, as the App sheet's grid does (app-popup rule 20).
 *
 * @param isFavourite the shortcut currently has a favourite row.
 * @param origin where the sheet was opened from.
 */
internal fun shortcutSheetActions(
    shortcut: HomeShortcut,
    isFavourite: Boolean,
    origin: ShortcutSheetOrigin,
): List<ShortcutSheetAction> = buildList {
    add(ShortcutSheetAction.Rename)
    add(ShortcutSheetAction.Folder)
    if (shortcut.ownerEntry != null) add(ShortcutSheetAction.OpenOwnerSheet)
    if (origin is ShortcutSheetOrigin.Folder) {
        add(ShortcutSheetAction.RemoveFromFolder(origin.folderId))
    }
    if (isFavourite) {
        add(ShortcutSheetAction.RemoveFromFavourites)
    } else {
        add(ShortcutSheetAction.AddToFavourites)
    }
    if (shortcut.isListed) add(ShortcutSheetAction.RemoveFromList)
}
