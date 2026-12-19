package dev.sebesta.dastlauncher.data.apps

data class PackageChange(
    val profileSerial: Long,
    val packageName: String,
) {
    override fun toString(): String = "PackageChange(profileSerial=$profileSerial)"
}
