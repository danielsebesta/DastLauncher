package dev.sebesta.dastlauncher.data.library

/** An app entry whose [level] is not [HiddenLevel.Shown]. */
data class HiddenApp(
    val key: AppKey,
    val level: HiddenLevel,
)
