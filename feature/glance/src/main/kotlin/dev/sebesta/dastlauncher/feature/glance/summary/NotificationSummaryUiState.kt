package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.runtime.Immutable

/**
 * Everything the summary sheet draws.
 *
 * @property open the sheet is on screen; it opens only on request, from the home menu.
 * @property accessGranted notification access is on; without it the sheet asks for it instead of listing.
 * @property explanationShown the user tapped "Allow", so the access explanation replaces the prompt.
 * @property outsideStore Android 13+ may block access behind "Allow restricted settings" for this install.
 * @property nowMillis the time the relative times are measured from.
 * @property openFailed the last tap could open neither the notification nor its app.
 */
@Immutable
data class NotificationSummaryUiState(
    val open: Boolean = false,
    val accessGranted: Boolean = false,
    val explanationShown: Boolean = false,
    val outsideStore: Boolean = false,
    val groups: List<NotificationSummaryGroup> = emptyList(),
    val nowMillis: Long = 0L,
    val openFailed: Boolean = false,
) {
    /** All notifications the summary lists, across apps. */
    val total: Int get() = groups.sumOf { it.count }
}
