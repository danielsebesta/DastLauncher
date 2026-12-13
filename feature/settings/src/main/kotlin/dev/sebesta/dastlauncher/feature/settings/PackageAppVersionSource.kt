package dev.sebesta.dastlauncher.feature.settings

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class PackageAppVersionSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : AppVersionSource {
    override fun versionName(): String =
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
}
