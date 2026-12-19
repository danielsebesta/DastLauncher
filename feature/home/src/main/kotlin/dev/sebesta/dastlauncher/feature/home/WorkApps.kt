package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable

@Immutable
data class WorkApps(
    val isPaused: Boolean,
    val canPause: Boolean,
)
