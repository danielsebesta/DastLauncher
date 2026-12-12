package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntryId

/** Where a launch should appear to come from, in screen pixels. */
data class SourceBounds(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)

interface AppLauncher {
    /** Opens the entry's activity in the entry's own profile. Returns false when it can no longer be launched. */
    fun launch(id: AppEntryId, sourceBounds: SourceBounds?): Boolean

    fun openAppInfo(id: AppEntryId, sourceBounds: SourceBounds?): Boolean
}
