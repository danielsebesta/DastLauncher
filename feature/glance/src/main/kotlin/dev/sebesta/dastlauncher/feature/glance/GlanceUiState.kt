package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Immutable

/**
 * Everything the glance header shows at one moment (glance spec 2.1 and 2.3).
 *
 * @property clock the local time without seconds, in the device's 12- or 24-hour format.
 * @property date the date as the user's locale writes it.
 * @property slot the one contextual item that qualifies now, or null when none does and the line collapses.
 * @property calendarPermissionToAsk true once, when the prompt was tapped and the screen should ask for
 *   `READ_CALENDAR`; only the screen can show the system dialog.
 */
@Immutable
data class GlanceUiState(
    val clock: String,
    val date: String,
    val slot: GlanceSlot? = null,
    val calendarPermissionToAsk: Boolean = false,
)
