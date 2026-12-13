package dev.sebesta.dastlauncher.data.icons

/**
 * One pack the system reports. The version stamp ([versionCode] with [lastUpdateTime]) says whether a read the pack
 * already had is still current (icon pack spec rule 25).
 */
internal data class InstalledIconPack(
    val packageName: String,
    val versionCode: Long,
    val lastUpdateTime: Long,
    val themed: Boolean,
    val label: String = packageName,
)
