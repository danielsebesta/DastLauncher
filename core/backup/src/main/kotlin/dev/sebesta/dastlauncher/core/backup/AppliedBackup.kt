package dev.sebesta.dastlauncher.core.backup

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
    val iconChoices: List<IconChoice>?,
)
