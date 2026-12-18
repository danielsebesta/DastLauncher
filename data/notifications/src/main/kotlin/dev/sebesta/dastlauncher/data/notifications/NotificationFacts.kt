package dev.sebesta.dastlauncher.data.notifications

import android.app.NotificationManager
import android.service.notification.NotificationListenerService
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.notifications.inbox.InterruptionFilter
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.notices.NotificationPrivateFacts
import dev.sebesta.dastlauncher.data.notifications.notices.dropsAsLockedPrivate

/** Ranking importance as the inbox compares it, defaulting to the system's own default when it is unknown. */
internal fun notificationImportanceOf(importance: Int?): NotificationImportance = when (importance) {
    null -> NotificationImportance.DEFAULT

    NotificationManager.IMPORTANCE_UNSPECIFIED -> NotificationImportance.DEFAULT

    NotificationManager.IMPORTANCE_NONE -> NotificationImportance.NONE

    NotificationManager.IMPORTANCE_MIN -> NotificationImportance.MIN

    NotificationManager.IMPORTANCE_LOW -> NotificationImportance.LOW

    NotificationManager.IMPORTANCE_DEFAULT -> NotificationImportance.DEFAULT

    NotificationManager.IMPORTANCE_HIGH -> NotificationImportance.HIGH

    // IMPORTANCE_MAX and anything above it; a value below the known range is unknown, not maximally important.
    else -> if (importance >= NotificationManager.IMPORTANCE_MAX) {
        NotificationImportance.MAX
    } else {
        NotificationImportance.DEFAULT
    }
}

/** The system's interruption filter as the inbox reads it. */
internal fun interruptionFilterOf(filter: Int): InterruptionFilter = when (filter) {
    NotificationListenerService.INTERRUPTION_FILTER_PRIORITY -> InterruptionFilter.PRIORITY
    NotificationListenerService.INTERRUPTION_FILTER_ALARMS -> InterruptionFilter.ALARMS
    NotificationListenerService.INTERRUPTION_FILTER_NONE -> InterruptionFilter.NONE
    else -> InterruptionFilter.ALL
}

/**
 * Whether the poster's label must not be resolved: a locked private profile (known from the index, or unknown
 * with a ready index), or a profile typed private while the index is still loading. A private profile the index
 * knows nothing about yet is the loading case, so missing facts must not fall through to a label lookup.
 */
internal fun NotificationPrivateFacts?.skipLabelLookup(kind: ProfileKind, status: AppIndexStatus): Boolean =
    if (this == null) {
        kind == ProfileKind.PRIVATE
    } else {
        dropsAsLockedPrivate(status) || (kind == ProfileKind.PRIVATE && isPrivateSpaceLocked)
    }
