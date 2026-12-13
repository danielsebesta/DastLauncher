package dev.sebesta.dastlauncher.data.notifications.notices

/**
 * Mirrors [android.app.NotificationManager] importance values so callers can map [android.app.NotificationChannel]
 * importance without this module depending on the Android SDK.
 */
internal object NoticeImportance {
    const val MIN: Int = 1
    const val LOW: Int = 2
    const val DEFAULT: Int = 3
    const val HIGH: Int = 4
    const val MAX: Int = 5
}
