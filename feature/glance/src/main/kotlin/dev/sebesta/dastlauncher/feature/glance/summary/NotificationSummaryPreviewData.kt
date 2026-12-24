package dev.sebesta.dastlauncher.feature.glance.summary

import android.text.format.DateUtils
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.notifications.model.SheetSummary

internal object NotificationSummaryPreviewData {
    const val NOW_MILLIS: Long = 10 * DateUtils.HOUR_IN_MILLIS
    private const val WORK_SERIAL = 10L
    private const val MAIL_COUNT = 7

    val groups: List<NotificationSummaryGroup> = listOf(
        group(
            "dev.example.chat",
            "Chat",
            note("Alice", "Are we still on for lunch?", minutesAgo = 2),
            note("Alice", "Sent you the address", minutesAgo = 3),
            note("Bob", "Photos from Saturday", minutesAgo = 20),
        ),
        group(
            "dev.example.mail",
            "Mail",
            *Array(MAIL_COUNT) { index ->
                note("Weekly report from the planning team", "Part ${index + 1} of the report", 45L + index)
            },
        ),
        group(
            "dev.example.bank",
            "Bank",
            note("Payment received", "250 CZK from Alice", minutesAgo = 90, clearable = false),
        ),
        group(
            "dev.example.tasks",
            "Tasks",
            note("Review", null, minutesAgo = 300),
            note(null, "Due today", minutesAgo = 310),
            workProfile = true,
        ),
    )

    private fun note(title: String?, text: String?, minutesAgo: Long, clearable: Boolean = true) =
        SummaryNotification(
            key = "$title|$text|$minutesAgo",
            contents = SheetSummary(title.orEmpty(), text.orEmpty()),
            postedAtMillis = NOW_MILLIS - minutesAgo * DateUtils.MINUTE_IN_MILLIS,
            clearable = clearable,
        )

    private fun group(
        packageName: String,
        label: String,
        vararg notifications: SummaryNotification,
        workProfile: Boolean = false,
    ) = NotificationSummaryGroup(
        appId = AppEntryId(packageName, "$packageName.Main", if (workProfile) WORK_SERIAL else 0L),
        label = label,
        workProfile = workProfile,
        notifications = notifications.toList(),
    )
}
