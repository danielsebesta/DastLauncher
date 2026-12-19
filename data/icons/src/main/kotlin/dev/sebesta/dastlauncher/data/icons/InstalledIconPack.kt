package dev.sebesta.dastlauncher.data.icons

internal data class InstalledIconPack(
    val packageName: String,
    val versionCode: Long,
    val lastUpdateTime: Long,
    val themed: Boolean,
    val label: String = packageName,
)
