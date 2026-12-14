package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.model.AppEntryId

/** What the summary sheet reports back. */
sealed interface NotificationSummaryEvent {
    /** The home menu asked for the summary. */
    data object Opened : NotificationSummaryEvent

    data object Dismissed : NotificationSummaryEvent

    /** Home came back to the foreground, possibly from the system's access page. */
    data object Resumed : NotificationSummaryEvent

    /** Opens the app's newest notification, or the app itself when that notification has nothing to open. */
    data class GroupTapped(val appId: AppEntryId) : NotificationSummaryEvent

    /** Cancels every notification of the app that the system lets go. */
    data class GroupDismissed(val appId: AppEntryId) : NotificationSummaryEvent

    /** "Allow" on the access prompt: show the explanation first (notifications spec rule 3). */
    data object AllowAccess : NotificationSummaryEvent
}
