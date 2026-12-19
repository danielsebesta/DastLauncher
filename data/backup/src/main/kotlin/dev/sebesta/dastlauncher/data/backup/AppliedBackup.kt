package dev.sebesta.dastlauncher.data.backup

/**
 * Null replaces nothing. An empty list is a selected section whose items were all skipped.
 */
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
    /** Modes to replace-all, or null to keep the modes on this phone. Never carries wallpaper or NFC. */
    val modes: List<BackupMode>? = null,
)
