package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.settings.SummarySchedule

/** What the summary sheet reports back. */
sealed interface NotificationSummaryEvent {
    /** The home menu, or the summary notification, asked for the summary. */
    data object Opened : NotificationSummaryEvent

    /** "Close summary", the sheet's own dismissal, and "Not now" on the access prompt. */
    data object Dismissed : NotificationSummaryEvent

    /** Home came back to the foreground, possibly from the system's access page. */
    data object Resumed : NotificationSummaryEvent

    /** Opens the notification with this key, or its app when that notification has nothing to open. */
    data class NotificationTapped(val key: String) : NotificationSummaryEvent

    /** Cancels just this notification, when the system lets it go. */
    data class NotificationDismissed(val key: String) : NotificationSummaryEvent

    /** The app's header: opens the app. */
    data class AppTapped(val appId: AppEntryId) : NotificationSummaryEvent

    /** "Show more" or "Show less" on an app's list. */
    data class GroupExpansionToggled(val appId: AppEntryId) : NotificationSummaryEvent

    /** "Allow" on the access prompt: show the explanation first (notifications spec rule 3). */
    data object AllowAccess : NotificationSummaryEvent

    /** "Close & schedule next": arms the next scheduled summary, or opens the picker when none is set up. */
    data object CloseAndScheduleNext : NotificationSummaryEvent

    /** The picker's "Turn on", sent once the notification permission is in hand. */
    data class SchedulePicked(val schedule: SummarySchedule) : NotificationSummaryEvent

    /** The system refused the notification permission, so the picker keeps the schedule off and says why. */
    data object SchedulePermissionDenied : NotificationSummaryEvent

    data object SchedulePickerDismissed : NotificationSummaryEvent
}
