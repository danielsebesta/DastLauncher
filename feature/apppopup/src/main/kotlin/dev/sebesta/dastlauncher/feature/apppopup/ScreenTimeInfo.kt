package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/**
 * What the app sheet's Screen time row shows for one entry. Null when the system has no per-app screen-time
 * screen for the package, so the row is left out entirely.
 *
 * @property minutesToday the app's foreground minutes today from the system's usage stats; null while usage
 *   access is not granted or the read fails.
 * @property usageAccessGranted true when the user granted usage access in system settings.
 */
@Immutable
data class ScreenTimeInfo(
    val minutesToday: Int? = null,
    val usageAccessGranted: Boolean = false,
)
