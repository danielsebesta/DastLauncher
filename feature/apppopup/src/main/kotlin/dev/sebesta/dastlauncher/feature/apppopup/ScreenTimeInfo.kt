package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class ScreenTimeInfo(
    val minutesToday: Int? = null,
    val usageAccessGranted: Boolean = false,
)
