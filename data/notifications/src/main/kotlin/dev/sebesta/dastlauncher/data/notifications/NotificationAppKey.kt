package dev.sebesta.dastlauncher.data.notifications

data class NotificationAppKey(
    val packageName: String,
    val profileSerial: Long,
) {
    override fun toString(): String =
        "NotificationAppKey(packageName=<redacted>, profileSerial=$profileSerial)"
}
