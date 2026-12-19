package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef

internal data class AppProgress(
    val packageName: String,
    val profile: ProfileRef,
    val notificationKey: String,
    val fraction: Float?,
    val indeterminate: Boolean,
    val progressStyle: Boolean,
)
