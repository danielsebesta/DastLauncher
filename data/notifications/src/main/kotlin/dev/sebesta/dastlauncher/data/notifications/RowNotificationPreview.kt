package dev.sebesta.dastlauncher.data.notifications

data class RowNotificationPreview(
    val key: String,
    val text: String,
    val postedAtMillis: Long,
    val clearable: Boolean = true,
) {
    override fun toString(): String =
        "RowNotificationPreview(postedAtMillis=$postedAtMillis, clearable=$clearable, " +
            "key=<redacted>, text=<redacted>)"
}
