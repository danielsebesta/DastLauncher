package dev.sebesta.dastlauncher.data.usage

import android.content.Intent
import android.provider.Settings
import androidx.core.net.toUri

internal fun screenTimeIntent(packageName: String, resolve: (Intent) -> Boolean): Intent? {
    val byExtra = Intent(Settings.ACTION_APP_USAGE_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    if (resolve(byExtra)) return byExtra
    val byData = Intent(Settings.ACTION_APP_USAGE_SETTINGS)
        .setData("package:$packageName".toUri())
    if (resolve(byData)) return byData
    return null
}

internal fun usageAccessSettingsIntent(): Intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
