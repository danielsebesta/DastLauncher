package dev.sebesta.dastlauncher.data.notifications.model

data class ProgressReport(
    val current: Int = 0,
    val max: Int = 0,
    val indeterminate: Boolean = false,
    val progressStyle: Boolean = false,
)
