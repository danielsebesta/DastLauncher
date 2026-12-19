package dev.sebesta.dastlauncher.data.backup

/**
 * One listed shortcut (a PWA another app asked DastLauncher to pin) as a backup carries it: the identity
 * the alphabetical list holds it by, plus the placements no other section can name. A shortcut favourite
 * row, a shortcut folder member and a shortcut's custom label have no app record to travel in, so they
 * travel here, on the listed record itself.
 *
 * The section is written as a top-level `listedShortcuts` list. A decoder from before this section
 * existed reads the fields it knows and never sees it, so an older build imports the rest of the file
 * and leaves its own listed registry alone. A file with no `listedShortcuts` field at all (written by
 * such a build) likewise leaves the registry alone on import: absence is not an empty list.
 *
 * @param favouriteOrder the row's position in the whole favourites block, apps and folders included, or
 *   null when the shortcut is listed but not a favourite.
 * @param folder the folder it belongs to, or null. A shortcut belongs to at most one folder.
 * @param customLabel the user's name for it, or null when it goes by its own label.
 */
data class ListedShortcut(
    val packageName: String,
    val shortcutId: String,
    val profileKind: ProfileKind,
    val favouriteOrder: Int? = null,
    val folder: ListedShortcutFolder? = null,
    val customLabel: String? = null,
)

/**
 * The folder a listed shortcut belongs to. A folder is named by its name and its own favourite position,
 * the same identity the folders section uses, so a folder holding apps and a shortcut is one folder in
 * both sections, and a folder holding only shortcuts exists in this section alone.
 *
 * @param memberOrder the shortcut's position in the folder's whole member list, app members included.
 */
data class ListedShortcutFolder(
    val name: String,
    val order: Int,
    val memberOrder: Int,
)

/** The identity a listed record is kept, pruned and reported by: package, shortcut id and profile. */
data class ShortcutReference(
    val packageName: String,
    val shortcutId: String,
    val profileKind: ProfileKind,
)

internal fun ListedShortcut.reference(): ShortcutReference =
    ShortcutReference(packageName, shortcutId, profileKind)
