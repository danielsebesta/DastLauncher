package dev.sebesta.dastlauncher.data.notifications

/**
 * The newest notification of one app, as the line under its row shows it.
 *
 * [text] and [key] are notification content, so [toString] redacts them: nothing about a notification may reach a log
 * (spec §2.8).
 */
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
