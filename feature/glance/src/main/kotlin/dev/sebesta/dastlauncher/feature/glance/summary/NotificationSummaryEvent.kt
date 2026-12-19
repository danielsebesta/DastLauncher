package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.settings.SummarySchedule

sealed interface NotificationSummaryEvent {
    data object Opened : NotificationSummaryEvent

    data object Dismissed : NotificationSummaryEvent

    data object Resumed : NotificationSummaryEvent

    data class NotificationTapped(val key: String) : NotificationSummaryEvent

    data class NotificationDismissed(val key: String) : NotificationSummaryEvent

    data class AppTapped(val appId: AppEntryId) : NotificationSummaryEvent

    data class GroupExpansionToggled(val appId: AppEntryId) : NotificationSummaryEvent

    data object AllowAccess : NotificationSummaryEvent

    data object CloseAndScheduleNext : NotificationSummaryEvent

    data class SchedulePicked(val schedule: SummarySchedule) : NotificationSummaryEvent

    data object SchedulePermissionDenied : NotificationSummaryEvent

    data object SchedulePickerDismissed : NotificationSummaryEvent
}
