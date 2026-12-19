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
    override fun isOutsideStore(): Boolean = try {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> hasNoPackageSource()
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> hasNoInstaller()
            else -> installerPackageName() == null
        }
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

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
