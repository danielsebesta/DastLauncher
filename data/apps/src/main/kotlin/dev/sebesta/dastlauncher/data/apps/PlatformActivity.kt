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
    val isUpdatedSystemApp: Boolean = false,
) {
    /**
     * Flags only: the label and component name of a private app are private content and never print
     * (app index spec rule 65, AGENTS.md hard rule 3).
     */
    override fun toString(): String =
        "PlatformActivity(isSuspended=$isSuspended, isArchived=$isArchived, loadingProgress=$loadingProgress, " +
            "isSystemApp=$isSystemApp, isUpdatedSystemApp=$isUpdatedSystemApp)"
}
