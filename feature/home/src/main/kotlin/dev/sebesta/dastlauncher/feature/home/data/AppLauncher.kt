package dev.sebesta.dastlauncher.feature.home.data

/** Where a launch should appear to come from, in screen pixels. */
data class SourceBounds(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)

interface AppLauncher {
    /** Returns false when the app can no longer be launched. */
    fun launch(key: AppKey, sourceBounds: SourceBounds?): Boolean

    fun openAppInfo(key: AppKey, sourceBounds: SourceBounds?): Boolean
}
