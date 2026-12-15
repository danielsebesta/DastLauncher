package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.settings.SummarySchedule

/**
 * Everything the summary sheet draws.
 *
 * @property open the sheet is on screen; it opens only on request, from the home menu or the summary notification.
 * @property accessGranted notification access is on; without it the sheet asks for it instead of listing.
 * @property explanationShown the user tapped "Allow", so the access explanation replaces the prompt.
 * @property outsideStore Android 13+ may block access behind "Allow restricted settings" for this install.
 * @property expanded the apps whose full list shows, not only the first few notifications.
 * @property nowMillis the time the relative times are measured from.
 * @property openFailed the last tap could open neither the notification nor its app.
 * @property schedule the stored schedule of the scheduled summary, for the footer and the picker.
 * @property nextSummaryMillis when the next scheduled summary fires, or null while the schedule is off.
 * @property pickerOpen the schedule picker shows, because "Close & schedule next" found no schedule.
 * @property permissionDenied the picker's last attempt was refused the notification permission.
 */
@Immutable
data class NotificationSummaryUiState(
    val open: Boolean = false,
    val accessGranted: Boolean = false,
    val explanationShown: Boolean = false,
    val outsideStore: Boolean = false,
    val groups: List<NotificationSummaryGroup> = emptyList(),
    val expanded: Set<AppEntryId> = emptySet(),
    val nowMillis: Long = 0L,
    val openFailed: Boolean = false,
    val schedule: SummarySchedule = SummarySchedule(),
    val nextSummaryMillis: Long? = null,
    val pickerOpen: Boolean = false,
    val permissionDenied: Boolean = false,
) {
    /** All notifications the summary lists, across apps. */
    val total: Int get() = groups.sumOf { it.count }
}
