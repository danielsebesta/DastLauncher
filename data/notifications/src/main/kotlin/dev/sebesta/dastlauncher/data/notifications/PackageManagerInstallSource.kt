package dev.sebesta.dastlauncher.data.notifications

import android.content.Context
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class PackageManagerInstallSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : InstallSource {
    /**
     * A store install names the store that installed it. A file the user installed names nothing at all, which is the
     * case Android 13+ puts behind "Allow restricted settings".
     */
    override fun isOutsideStore(): Boolean = try {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> hasNoPackageSource()
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> hasNoInstaller()
            else -> installerPackageName() == null
        }
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    // Android 13+ records where the package came from; see isOutsideStoreSource below.
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun hasNoPackageSource(): Boolean {
        val info = installSourceInfo()
        return isOutsideStoreSource(
            packageSource = info.packageSource,
            installingPackageName = info.installingPackageName,
            initiatingPackageName = info.initiatingPackageName,
        )
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun hasNoInstaller(): Boolean {
        val info = installSourceInfo()
        return info.installingPackageName == null && info.initiatingPackageName == null
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun installSourceInfo() = context.packageManager.getInstallSourceInfo(context.packageName)

    @Suppress("DEPRECATION")
    private fun installerPackageName(): String? = context.packageManager.getInstallerPackageName(context.packageName)
}

/**
 * Whether an Android 13+ install source is the local/downloaded-file case behind "Allow restricted settings".
 * A file install still names the system package installer (and often the browser or file manager that started
 * it), so the package source decides; only an unspecified source falls back to the installer names.
 */
internal fun isOutsideStoreSource(
    packageSource: Int,
    installingPackageName: String?,
    initiatingPackageName: String?,
): Boolean = when (packageSource) {
    PackageInstaller.PACKAGE_SOURCE_LOCAL_FILE,
    PackageInstaller.PACKAGE_SOURCE_DOWNLOADED_FILE,
    -> true

    PackageInstaller.PACKAGE_SOURCE_STORE -> false

    else -> installingPackageName == null && initiatingPackageName == null
}
