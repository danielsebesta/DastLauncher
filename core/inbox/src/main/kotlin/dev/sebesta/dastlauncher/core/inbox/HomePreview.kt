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
)
