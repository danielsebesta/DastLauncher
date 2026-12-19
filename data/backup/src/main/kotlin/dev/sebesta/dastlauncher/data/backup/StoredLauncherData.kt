package dev.sebesta.dastlauncher.data.backup

data class StoredLauncherData(
    val entries: List<StoredEntry> = emptyList(),
    val widgets: List<StoredWidget> = emptyList(),
    val usage: List<StoredUsage> = emptyList(),
    val listedShortcuts: List<StoredListedShortcut> = emptyList(),
    val modes: List<BackupMode> = emptyList(),
    val excludedFromFile: List<String> = emptyList(),
)
