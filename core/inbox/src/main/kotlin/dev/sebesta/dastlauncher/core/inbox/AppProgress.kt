package dev.sebesta.dastlauncher.core.inbox

/** Newest progress notification for one app. The ring still runs when the preview is hidden. */
data class AppProgress(
    val packageName: String,
    val profile: ProfileRef,
    val notificationKey: String,
    val fraction: Float?,
    val indeterminate: Boolean,
    val progressStyle: Boolean,
)
