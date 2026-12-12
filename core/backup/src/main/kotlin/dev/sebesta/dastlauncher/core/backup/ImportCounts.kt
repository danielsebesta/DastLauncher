package dev.sebesta.dastlauncher.core.backup

data class ImportCounts(
    val missingApps: Int,
    val missingIconPacks: Int,
    val missingWorkProfiles: Int,
)
