package dev.sebesta.dastlauncher.data.usage

import android.content.Intent
import android.provider.Settings
import androidx.core.net.toUri

/**
 * The first candidate carries the package as [Settings.EXTRA_APP_PACKAGE], the second as a `package:` data
 * URI; some builds of the system settings answer only one of them, so the row is shown only when one resolves.
 */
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
