package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.notifications.model.SheetSummary

@Immutable
data class SummaryNotification(
    val key: String,
    val contents: SheetSummary,
    val postedAtMillis: Long,
    val clearable: Boolean,
) {
    override fun toString(): String =
        "SummaryNotification(contents=$contents, clearable=$clearable, " +
            "postedAtMillis=$postedAtMillis)"
}
