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
    /**
     * The modes as the backup carries them, already stripped by the modes bridge: [BackupMode] has
     * no wallpaper reference and no NFC tag id field, so neither can reach the file from here.
     * Always written (empty included), like the listed registry, so a restore can tell "no modes"
     * from a file too old to carry the section.
     */
    val modes: List<BackupMode> = emptyList(),
    val excludedFromFile: List<String> = emptyList(),
)
