package dev.sebesta.dastlauncher.data.notifications

/**
 * What one app row says about its notifications: how many count toward a badge, and the newest one worth a preview.
 *
 * The count stops at 99 and [exceedsCap] asks the row to show a 99+ marker instead. [preview] is the newest eligible
 * notification, or null when the app has only notifications that Home keeps out of sight (silent, ongoing, DND).
 */
data class AppNotifications(
    val key: NotificationAppKey,
    val count: Int,
    val exceedsCap: Boolean,
    val preview: RowNotificationPreview?,
) {
    override fun toString(): String =
        "AppNotifications(key=$key, count=$count, exceedsCap=$exceedsCap, preview=${preview != null})"
}
