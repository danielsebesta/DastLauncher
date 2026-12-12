package dev.sebesta.dastlauncher.core.inbox

/** One posted or updated notification, already read from the system by the caller. */
data class IncomingNotification(
    val key: String,
    val app: AppTarget,
    val postedAtMillis: Long,
    val content: NotificationContent,
    val ranking: NotificationRanking,
    val flags: NotificationFlags = NotificationFlags(),
) {
    /** Notifications spec rule 36: the key is printed only as a hash, and the content through its own redaction. */
    override fun toString(): String =
        "IncomingNotification(keyHash=${key.hashCode()}, app=$app, postedAtMillis=$postedAtMillis, " +
            "content=$content)"
}
