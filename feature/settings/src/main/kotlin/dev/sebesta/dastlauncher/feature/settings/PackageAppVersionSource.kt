package dev.sebesta.dastlauncher.feature.settings

import android.content.Context
import androidx.core.content.pm.PackageInfoCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class PackageAppVersionSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppVersionSource {
    override fun versionName(): String = packageInfo().versionName.orEmpty()

    override fun versionCode(): Int = PackageInfoCompat.getLongVersionCode(packageInfo()).toInt()

    private fun packageInfo() = context.packageManager.getPackageInfo(context.packageName, 0)
}
