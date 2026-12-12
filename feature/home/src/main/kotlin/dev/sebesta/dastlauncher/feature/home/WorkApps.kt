package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable

/**
 * The "Work apps" row, shown whenever a work profile exists.
 *
 * @property canPause the switch works only while DastLauncher is the home app (app index spec rule 46).
 */
@Immutable
data class WorkApps(
    val isPaused: Boolean,
    val canPause: Boolean,
)
