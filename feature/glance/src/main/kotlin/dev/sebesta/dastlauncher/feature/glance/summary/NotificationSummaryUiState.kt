package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.settings.SummarySchedule

@Immutable
data class NotificationSummaryUiState(
    val open: Boolean = false,
    val quietOnly: Boolean = false,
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
    val pendingQuietClearId: Long? = null,
) {
    val total: Int get() = groups.sumOf { it.count }

    val hasQuietNotifications: Boolean
        get() = groups.any { group -> group.notifications.any { it.collected } }
}
