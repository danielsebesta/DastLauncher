package dev.sebesta.dastlauncher.data.backup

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
