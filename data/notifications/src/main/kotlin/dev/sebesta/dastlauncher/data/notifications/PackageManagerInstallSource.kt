package dev.sebesta.dastlauncher.data.notifications

import android.content.Context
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

    // A store install names the store that installed it; a file install names no installer at all.
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun hasNoPackageSource(): Boolean = hasNoInstaller()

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
