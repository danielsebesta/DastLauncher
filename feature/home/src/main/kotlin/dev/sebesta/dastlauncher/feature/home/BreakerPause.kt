package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable

/** A flagged app waiting behind its pause: home shows the pause screen for [appLabel] until the user decides. */
@Immutable
data class BreakerPause(
    val appLabel: String,
)
