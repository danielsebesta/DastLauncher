package dev.sebesta.dastlauncher.data.backup

data class AppliedBackup(
    val settings: BackupSettings?,
    val webSearch: WebSearchChoice?,
    val favourites: List<Favourite>?,
    val folders: List<BackupFolder>?,
    val renames: List<AppRename>?,
    val hiddenApps: List<HiddenApp>?,
    val popupContent: List<PopupContentOverride>?,
    val iconChoices: List<IconChoice>?,
    val listedShortcuts: List<ListedShortcut>? = null,
    val modes: List<BackupMode>? = null,
)
