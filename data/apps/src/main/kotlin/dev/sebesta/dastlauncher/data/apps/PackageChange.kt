package dev.sebesta.dastlauncher.data.apps

/** [packageName] was added, removed, updated or otherwise changed in the profile, and the index has read it again. */
data class PackageChange(
    val profileSerial: Long,
    val packageName: String,
) {
    /** The serial only: a private package's name must not reach a log line through this event. */
    override fun toString(): String = "PackageChange(profileSerial=$profileSerial)"
}
