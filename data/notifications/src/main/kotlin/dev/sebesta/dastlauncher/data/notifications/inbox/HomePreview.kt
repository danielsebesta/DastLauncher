package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef

internal data class HomePreview(
    val key: String,
    val packageName: String,
    val profile: ProfileRef,
    val text: String,
    val postedAtMillis: Long,
    val clearable: Boolean = true,
) {
    override fun toString(): String =
        "HomePreview(keyHash=${key.hashCode()}, profile=${profile.kind}, textChars=${text.length}, " +
            "postedAtMillis=$postedAtMillis)"
}
