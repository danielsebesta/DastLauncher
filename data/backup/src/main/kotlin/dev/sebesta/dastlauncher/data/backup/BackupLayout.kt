package dev.sebesta.dastlauncher.data.backup

/**
 * @param listedShortcuts the listed registry, or null when the file carries no such section. Null and an
 *   empty list differ: an empty list replaces the registry with nothing, a missing section keeps it.
 * @param modes the launcher modes, or null when the file carries no such section, with the same
 *   null-versus-empty meaning. Modes never carry a wallpaper reference or an NFC tag id.
 */
data class BackupLayout(
    val favourites: List<Favourite> = emptyList(),
    val folders: List<BackupFolder> = emptyList(),
    val renames: List<AppRename> = emptyList(),
    val hiddenApps: List<HiddenApp> = emptyList(),
    val popupContent: List<PopupContentOverride> = emptyList(),
    val iconChoices: List<IconChoice> = emptyList(),
    val widgets: List<WidgetPlacement> = emptyList(),
    val listedShortcuts: List<ListedShortcut>? = null,
    val modes: List<BackupMode>? = null,
)
