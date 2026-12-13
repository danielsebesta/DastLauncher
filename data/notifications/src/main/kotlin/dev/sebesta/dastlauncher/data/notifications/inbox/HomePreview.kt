package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef

/**
 * Newest deduplicated preview for one app row.
 * A newline separates an optional title from the body.
 */
internal data class HomePreview(
    val key: String,
    val packageName: String,
    val profile: ProfileRef,
    val text: String,
    val postedAtMillis: Long,
    val clearable: Boolean = true,
) {
    /** Notifications spec rule 36: the preview text is notification content, so only its length is printed. */
    override fun toString(): String =
        "HomePreview(keyHash=${key.hashCode()}, profile=${profile.kind}, textChars=${text.length}, " +
            "postedAtMillis=$postedAtMillis)"
}
