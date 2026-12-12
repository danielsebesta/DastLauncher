package dev.sebesta.dastlauncher.core.inbox

/**
 * Newest deduplicated preview for one app row.
 * A newline separates an optional title from the body.
 */
data class HomePreview(
    val key: String,
    val packageName: String,
    val profile: ProfileRef,
    val text: String,
    val postedAtMillis: Long,
) {
    /** Notifications spec rule 36: the preview text is notification content, so only its length is printed. */
    override fun toString(): String =
        "HomePreview(keyHash=${key.hashCode()}, profile=${profile.kind}, textChars=${text.length}, " +
            "postedAtMillis=$postedAtMillis)"
}
