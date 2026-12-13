package dev.sebesta.dastlauncher.feature.home.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import dev.sebesta.dastlauncher.data.notifications.NotificationAccessPages

/**
 * Opens the system page where the user allows DastLauncher to read notifications (notifications spec rule 3).
 *
 * A device without that page falls back to the general settings, so the user is never left on a dead tap.
 */
internal fun Context.openNotificationAccessSettings() {
    try {
        startActivity(NotificationAccessPages.access(this))
    } catch (_: ActivityNotFoundException) {
        startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}

/**
 * Opens DastLauncher's App info page, where "Allow restricted settings" lives on Android 13+ (settings spec rule 22).
 */
internal fun Context.openAppInfoSettings() {
    try {
        startActivity(NotificationAccessPages.appInfo(this))
    } catch (_: ActivityNotFoundException) {
        startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}
