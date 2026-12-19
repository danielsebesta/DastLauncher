package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntryId

@Immutable
data class NotificationSummaryGroup(
    val appId: AppEntryId,
    val label: String,
    val workProfile: Boolean,
    val notifications: List<SummaryNotification>,
) {
    val count: Int get() = notifications.size

    val postedAtMillis: Long get() = notifications.maxOf { it.postedAtMillis }

    override fun toString(): String =
        "NotificationSummaryGroup(count=$count, workProfile=$workProfile, postedAtMillis=$postedAtMillis)"

    companion object {
        const val COLLAPSED_COUNT: Int = 5
    }
}
