package dev.sebesta.dastlauncher.data.apps

internal data class PlatformActivity(
    val packageName: String,
    val activityName: String,
    val label: String,
    val firstInstallTime: Long,
    val isSuspended: Boolean = false,
    val isArchived: Boolean = false,
    val loadingProgress: Float = 1f,
    val isSystemApp: Boolean = false,
    val isUpdatedSystemApp: Boolean = false,
) {
    override fun toString(): String =
        "PlatformActivity(isSuspended=$isSuspended, isArchived=$isArchived, loadingProgress=$loadingProgress, " +
            "isSystemApp=$isSystemApp, isUpdatedSystemApp=$isUpdatedSystemApp)"
}
