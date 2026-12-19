package dev.sebesta.dastlauncher.data.notifications

data class AppNotifications(
    val key: NotificationAppKey,
    val count: Int,
    val exceedsCap: Boolean,
    val preview: RowNotificationPreview?,
) {
    override fun toString(): String =
        "AppNotifications(key=$key, count=$count, exceedsCap=$exceedsCap, preview=${preview != null})"
}
