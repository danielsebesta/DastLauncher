package dev.sebesta.dastlauncher.data.notifications

import android.app.NotificationManager
import android.service.notification.NotificationListenerService
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.notifications.inbox.InterruptionFilter
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.notices.NotificationPrivateFacts
import dev.sebesta.dastlauncher.data.notifications.notices.dropsAsLockedPrivate

internal fun notificationImportanceOf(importance: Int?): NotificationImportance = when (importance) {
    null -> NotificationImportance.DEFAULT

    NotificationManager.IMPORTANCE_UNSPECIFIED -> NotificationImportance.DEFAULT

    NotificationManager.IMPORTANCE_NONE -> NotificationImportance.NONE

    NotificationManager.IMPORTANCE_MIN -> NotificationImportance.MIN

    NotificationManager.IMPORTANCE_LOW -> NotificationImportance.LOW

    NotificationManager.IMPORTANCE_DEFAULT -> NotificationImportance.DEFAULT

    NotificationManager.IMPORTANCE_HIGH -> NotificationImportance.HIGH

    else -> if (importance >= NotificationManager.IMPORTANCE_MAX) {
        NotificationImportance.MAX
    } else {
        NotificationImportance.DEFAULT
    }
}

internal fun interruptionFilterOf(filter: Int): InterruptionFilter = when (filter) {
    NotificationListenerService.INTERRUPTION_FILTER_PRIORITY -> InterruptionFilter.PRIORITY
    NotificationListenerService.INTERRUPTION_FILTER_ALARMS -> InterruptionFilter.ALARMS
    NotificationListenerService.INTERRUPTION_FILTER_NONE -> InterruptionFilter.NONE
    else -> InterruptionFilter.ALL
}

internal fun NotificationPrivateFacts?.skipLabelLookup(kind: ProfileKind, status: AppIndexStatus): Boolean =
    if (this == null) {
        kind == ProfileKind.PRIVATE
    } else {
        dropsAsLockedPrivate(status) || (kind == ProfileKind.PRIVATE && isPrivateSpaceLocked)
    }
