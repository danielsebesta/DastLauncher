package dev.sebesta.dastlauncher.data.apps

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class InstalledBrowsers @Inject constructor(@ApplicationContext context: Context) {
    private val packageManager = context.packageManager

    fun mayInclude(packageName: String): Boolean = !isVisible(packageName) || opensAnyWebPage(packageName)

    private fun isVisible(packageName: String): Boolean = try {
        packageManager.getPackageInfo(packageName, 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    @SuppressLint("QueryPermissionsNeeded")
    private fun opensAnyWebPage(packageName: String): Boolean =
        packageManager.queryIntentActivities(anyWebPage.setPackage(packageName), PackageManager.MATCH_ALL).isNotEmpty()

    private val anyWebPage: Intent
        get() = Intent(Intent.ACTION_VIEW, Uri.fromParts("http", "", null)).addCategory(Intent.CATEGORY_BROWSABLE)
}
