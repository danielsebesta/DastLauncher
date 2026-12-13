package dev.sebesta.dastlauncher.data.notifications.notices

import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingNotification
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationSettings
import dev.sebesta.dastlauncher.data.notifications.inbox.hasVisibleContent
import dev.sebesta.dastlauncher.data.notifications.inbox.isPresent
import dev.sebesta.dastlauncher.core.model.ProfileKind as ModelProfileKind

/**
 * What the app index says about the profile a notification belongs to. Flags only, so the text form can never
 * carry a serial or a label (notifications spec rule 36).
 */
internal data class NotificationPrivateFacts(
    val isPrivateSpaceProfile: Boolean,
    val isPrivateSpaceLocked: Boolean,
    val isWorkProfilePaused: Boolean,
    val isProfileKnown: Boolean,
)

/**
 * The private and work facts of [profileSerial] from this index. A serial the index does not list at all — in
 * neither the shared profiles nor the private space — is treated as a locked private profile: it may be a private
 * space the system did not describe, and nothing of it may be shown. Callers apply that fail-safe only once the
 * index is ready; while it is still loading, an unknown serial proves nothing yet.
 */
internal fun AppIndex.notificationPrivateFacts(profileSerial: Long): NotificationPrivateFacts {
    val space = privateSpace?.takeIf { it.serial == profileSerial }
    if (space != null) {
        return NotificationPrivateFacts(
            isPrivateSpaceProfile = true,
            isPrivateSpaceLocked = space.isLocked,
            isWorkProfilePaused = false,
            isProfileKnown = true,
        )
    }
    val shared = profiles.firstOrNull { it.serial == profileSerial }
    if (shared != null) {
        return NotificationPrivateFacts(
            isPrivateSpaceProfile = false,
            isPrivateSpaceLocked = false,
            isWorkProfilePaused = shared.isPaused && shared.kind != ModelProfileKind.Personal,
            isProfileKnown = true,
        )
    }
    return NotificationPrivateFacts(
        isPrivateSpaceProfile = true,
        isPrivateSpaceLocked = true,
        isWorkProfilePaused = false,
        isProfileKnown = false,
    )
}

/** True when a notification of this profile must be dropped as locked-private, fail-safe included (spec rule 8). */
internal fun NotificationPrivateFacts.dropsAsLockedPrivate(indexStatus: AppIndexStatus): Boolean =
    isPrivateSpaceLocked && (isProfileKnown || indexStatus == AppIndexStatus.Ready)

/**
 * Builds the classifier input of one notification from the record itself and this index. Only the private, work
 * and suspended facts come from the index; everything else is read off the notification, so a caller needs no
 * Android facts of its own. [hasActiveGroupChild] is the one fact a single record cannot know.
 */
internal fun AppIndex.notificationVisibilityInput(
    notification: IncomingNotification,
    ownPackageName: String,
    hasActiveGroupChild: Boolean,
    settings: NotificationSettings,
): NotificationVisibilityInput {
    val serial = notification.app.profile.id.toLongOrNull()
    val facts = serial?.let(::notificationPrivateFacts)
    val entry = serial?.let { entriesOf(notification.app.packageName, it).firstOrNull() }
    return NotificationVisibilityInput(
        isOwnPackage = notification.app.packageName == ownPackageName,
        isGroupSummary = notification.flags.group?.summary == true,
        hasActiveGroupChild = hasActiveGroupChild,
        isBlankContent = !notification.content.hasVisibleContent(),
        isSuspendedApp = notification.app.suspended || entry?.isSuspended == true,
        isWorkProfilePaused = facts?.isWorkProfilePaused == true,
        isPrivateSpaceLocked = facts?.dropsAsLockedPrivate(status) == true,
        isPrivateSpaceProfile = facts?.isPrivateSpaceProfile == true && facts.isPrivateSpaceLocked == false,
        hasMediaSession = notification.flags.mediaSession,
        importance = notification.ranking.importance.toNoticeImportance(),
        isOngoing = notification.flags.ongoingEvent,
        hasActiveProgress = notification.content.progress?.isPresent() == true,
        isSecretVisibility = notification.flags.secret,
        isSystemRedacted = notification.content.systemRedacted,
        isSuppressedByDnd = !notification.ranking.matchesInterruptionFilter,
        showSilentOnHome = settings.showSilentOnHome,
        showOngoingOnHome = settings.showOngoingOnHome,
        respectDoNotDisturb = settings.respectDoNotDisturb,
    )
}

private fun NotificationImportance.toNoticeImportance(): Int = when (this) {
    NotificationImportance.NONE -> 0
    NotificationImportance.MIN -> NoticeImportance.MIN
    NotificationImportance.LOW -> NoticeImportance.LOW
    NotificationImportance.DEFAULT -> NoticeImportance.DEFAULT
    NotificationImportance.HIGH -> NoticeImportance.HIGH
    NotificationImportance.MAX -> NoticeImportance.MAX
}
