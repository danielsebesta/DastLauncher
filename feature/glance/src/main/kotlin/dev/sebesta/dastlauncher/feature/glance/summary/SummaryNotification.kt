package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.data.notifications.model.SheetSummary

@Immutable
data class SummaryNotification(
    val key: String,
    val contents: SheetSummary,
    val postedAtMillis: Long,
    val clearable: Boolean,
    val options: NoticeOptions? = null,
    val collected: Boolean = false,
    val avatar: NotificationPicture? = null,
) {
    override fun toString(): String =
        "SummaryNotification(contents=$contents, clearable=$clearable, " +
            "postedAtMillis=$postedAtMillis)"
}
