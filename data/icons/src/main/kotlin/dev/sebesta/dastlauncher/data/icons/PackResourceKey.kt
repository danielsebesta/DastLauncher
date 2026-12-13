package dev.sebesta.dastlauncher.data.icons

import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.Resources

internal data class PackResourceKey(
    val packPackage: String,
    val uiModeNight: Int,
)

internal fun loadPackResources(
    packageManager: PackageManager,
    packPackage: String,
    host: Configuration,
): Resources? = try {
    val base = packageManager.getResourcesForApplication(packPackage)
    val pack = Configuration(host)
    Resources(base.assets, base.displayMetrics, pack)
} catch (_: PackageManager.NameNotFoundException) {
    null
}
