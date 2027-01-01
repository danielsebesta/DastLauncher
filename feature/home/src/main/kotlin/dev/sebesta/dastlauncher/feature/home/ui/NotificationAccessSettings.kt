package dev.sebesta.dastlauncher.feature.home.ui

import android.content.Context
import dev.sebesta.dastlauncher.core.common.startActivityOrSettings
import dev.sebesta.dastlauncher.data.notifications.NotificationAccessPages

internal fun Context.openNotificationAccessSettings() {
    startActivityOrSettings(NotificationAccessPages.access(this))
}

internal fun Context.openAppInfoSettings() {
    startActivityOrSettings(NotificationAccessPages.appInfo(this))
}
