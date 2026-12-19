package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.runtime.Immutable

@Immutable
data class SummaryNotification(
    val key: String,
    val title: String?,
    val text: String?,
    val postedAtMillis: Long,
    val clearable: Boolean,
) {
    val contentsHidden: Boolean get() = title == null && text == null

    override fun toString(): String =
        "SummaryNotification(hasTitle=${title != null}, hasText=${text != null}, clearable=$clearable, " +
            "postedAtMillis=$postedAtMillis)"
}
