package dev.sebesta.dastlauncher.data.backup

data class ImportCounts(
    val missingApps: Int,
    val missingIconPacks: Int,
    val missingWorkProfiles: Int,
    val missingShortcuts: Int = 0,
    /**
     * Mode entries naming apps that are not installed yet. Unlike the counts above nothing is
     * skipped: the entry stays in its mode and starts working when the app installs, so the
     * confirmation says "kept", never "left out".
     */
    val modeEntriesKeptForMissingApps: Int = 0,
)
