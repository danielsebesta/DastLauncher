package dev.sebesta.dastlauncher.data.backup

data class ImportCounts(
    val missingApps: Int,
    val missingIconPacks: Int,
    val missingWorkProfiles: Int,
    val missingShortcuts: Int = 0,
    val modeEntriesKeptForMissingApps: Int = 0,
)
