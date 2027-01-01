package dev.sebesta.dastlauncher.data.backup

data class StoredLauncherData(
    val entries: List<StoredEntry> = emptyList(),
    val widgets: List<StoredWidget> = emptyList(),
    val listedShortcuts: List<StoredListedShortcut> = emptyList(),
    val modes: List<BackupMode> = emptyList(),
)
