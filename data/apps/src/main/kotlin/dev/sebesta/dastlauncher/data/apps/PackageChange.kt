package dev.sebesta.dastlauncher.data.apps

/** [packageName] was added, removed, updated or otherwise changed in the profile, and the index has read it again. */
data class PackageChange(
    val profileSerial: Long,
    val packageName: String,
)
