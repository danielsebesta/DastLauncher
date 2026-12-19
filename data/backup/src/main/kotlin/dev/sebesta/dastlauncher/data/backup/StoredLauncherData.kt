package dev.sebesta.dastlauncher.data.backup

/**
 * @param excludedFromFile notification text, permission grants, the home role, caches and crash data.
 * The codec accepts them so a caller can pass everything it found in storage, and writes none of it.
 */
data class StoredLauncherData(
    val entries: List<StoredEntry> = emptyList(),
    val widgets: List<StoredWidget> = emptyList(),
    val usage: List<StoredUsage> = emptyList(),
    val listedShortcuts: List<StoredListedShortcut> = emptyList(),
    val excludedFromFile: List<String> = emptyList(),
)
