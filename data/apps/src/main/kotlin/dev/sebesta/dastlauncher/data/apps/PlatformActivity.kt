package dev.sebesta.dastlauncher.data.apps

/** One launcher activity as the system lists it, with the raw system label. */
internal data class PlatformActivity(
    val packageName: String,
    val activityName: String,
    val label: String,
    val firstInstallTime: Long,
    val isSuspended: Boolean = false,
    val isArchived: Boolean = false,
    val loadingProgress: Float = 1f,
    val isSystemApp: Boolean = false,
)
