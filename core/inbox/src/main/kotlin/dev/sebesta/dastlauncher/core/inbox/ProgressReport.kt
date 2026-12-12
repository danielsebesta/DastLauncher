package dev.sebesta.dastlauncher.core.inbox

/** Progress metadata copied from a notification. No bitmap and no file. */
data class ProgressReport(
    val current: Int = 0,
    val max: Int = 0,
    val indeterminate: Boolean = false,
    val progressStyle: Boolean = false,
)
