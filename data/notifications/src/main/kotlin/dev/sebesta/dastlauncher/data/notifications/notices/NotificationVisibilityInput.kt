package dev.sebesta.dastlauncher.data.notifications.notices

/**
 * Caller-supplied snapshot facts for one notification. Must not carry titles, bodies, or other content
 * strings (spec §2.8).
 */
internal data class NotificationVisibilityInput(
    val isOwnPackage: Boolean = false,
    val isGroupSummary: Boolean = false,
    val hasActiveGroupChild: Boolean = false,
    val isBlankContent: Boolean = false,
    val isSuspendedApp: Boolean = false,
    val isWorkProfilePaused: Boolean = false,
    val isPrivateSpaceLocked: Boolean = false,
    /** Notification belongs to an unlocked Private Space profile (spec §2.7). */
    val isPrivateSpaceProfile: Boolean = false,
    val hasMediaSession: Boolean = false,
    val importance: Int = NoticeImportance.DEFAULT,
    val isOngoing: Boolean = false,
    val hasActiveProgress: Boolean = false,
    val isSecretVisibility: Boolean = false,
    val isSystemRedacted: Boolean = false,
    val isSuppressedByDnd: Boolean = false,
    val showSilentOnHome: Boolean = false,
    val showOngoingOnHome: Boolean = false,
    val respectDoNotDisturb: Boolean = true,
)
