package dev.sebesta.dastlauncher.feature.home.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import dev.sebesta.dastlauncher.data.notifications.NotificationAccessPages

internal fun Context.openNotificationAccessSettings() {
    try {
        startActivity(NotificationAccessPages.access(this))
    } catch (_: ActivityNotFoundException) {
        startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}

internal fun Context.openAppInfoSettings() {
    try {
        startActivity(NotificationAccessPages.appInfo(this))
    } catch (_: ActivityNotFoundException) {
        startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}
