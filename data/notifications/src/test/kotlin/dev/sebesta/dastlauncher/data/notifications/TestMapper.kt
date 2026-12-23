package dev.sebesta.dastlauncher.data.notifications

import android.content.Context

internal fun testMapper(context: Context) = StatusBarNotificationMapper(
    context,
    FakeAppIndexRepository(),
    NotificationContentReader(NotificationProgressReader(context)),
)
