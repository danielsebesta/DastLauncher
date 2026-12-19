package dev.sebesta.dastlauncher.data.notifications.notices

internal data class NotificationVisibilityInput(
    val isOwnPackage: Boolean = false,
    val isGroupSummary: Boolean = false,
    val hasActiveGroupChild: Boolean = false,
    val isBlankContent: Boolean = false,
    val isSuspendedApp: Boolean = false,
    val isWorkProfilePaused: Boolean = false,
    val isPrivateSpaceLocked: Boolean = false,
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
