package dev.sebesta.dastlauncher.data.notifications

/**
 * The app a notification belongs to: one package in one profile.
 *
 * Notifications are keyed by profile as well as package, so a work notification does not mark the personal copy of the
 * same app.
 */
data class NotificationAppKey(
    val packageName: String,
    val profileSerial: Long,
) {
    // The package name can be a Private Space app's, so it never reaches a log through this key (spec §2.8).
    override fun toString(): String =
        "NotificationAppKey(packageName=<redacted>, profileSerial=$profileSerial)"
}
