package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable

/**
 * How the private header presents the space: [expanded] shows the apps under it, [offersSettings] adds the system's
 * private space settings on Android 16+. Memory only; nothing here is stored (app index spec rules 52 and 56).
 */
@Immutable
data class PrivateSectionState(
    val expanded: Boolean = true,
    val offersSettings: Boolean = false,
)
