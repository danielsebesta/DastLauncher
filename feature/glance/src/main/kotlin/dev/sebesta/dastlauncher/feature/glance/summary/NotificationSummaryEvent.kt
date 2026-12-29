package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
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

    sealed interface Schedule : NotificationSummaryEvent

    data object CloseAndScheduleNext : Schedule

    data class SchedulePicked(val schedule: SummarySchedule) : Schedule

    data object SchedulePermissionDenied : Schedule

    data object SchedulePickerDismissed : Schedule

    data class Snooze(val key: String, val duration: NoticeSnooze) : NotificationSummaryEvent {
        override fun toString() = "Snooze(duration=$duration)"
    }

    data class RuleChanged(val change: NoticeRuleChange) : NotificationSummaryEvent

    sealed interface QuietClear : NotificationSummaryEvent {
        data object Requested : QuietClear

        data class Undone(val id: Long) : QuietClear

        data class Expired(val id: Long) : QuietClear
    }
}
