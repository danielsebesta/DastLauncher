package dev.sebesta.dastlauncher.data.notifications.notices

/**
 * Applies filtering and routing rules from [notifications-and-media.md] §2.2 and §2.7 in order for one snapshot.
 */
internal fun classifyNotificationVisibility(input: NotificationVisibilityInput): NotificationVisibility =
    when {
        shouldDropNotification(input) -> NotificationVisibility.Drop
        input.hasMediaSession -> NotificationVisibility.MediaOnly
        else -> notificationVisibilityFrom(computeLauncherVisibility(input))
    }

internal fun shouldDropNotification(input: NotificationVisibilityInput): Boolean =
    input.isOwnPackage ||
        (input.isGroupSummary && input.hasActiveGroupChild) ||
        input.isBlankContent ||
        input.isSuspendedApp ||
        input.isWorkProfilePaused ||
        input.isPrivateSpaceLocked

private data class LauncherVisibility(
    val showHomePreview: Boolean,
    val countInBadge: Boolean,
)

private fun computeLauncherVisibility(input: NotificationVisibilityInput): LauncherVisibility =
    listOf(
        ::applyNormalRule,
        ::applySilentRule,
        ::applyOngoingRule,
        ::applySecretRule,
        ::applySystemRedactedRule,
        ::applyPrivateSpaceRule,
        ::applyDndRule,
    ).fold(LauncherVisibility(showHomePreview = false, countInBadge = false)) { flags, rule ->
        rule(input, flags)
    }

private fun applyNormalRule(
    input: NotificationVisibilityInput,
    flags: LauncherVisibility,
): LauncherVisibility =
    if (input.importance >= NoticeImportance.DEFAULT && !input.isOngoing) {
        LauncherVisibility(showHomePreview = true, countInBadge = true)
    } else {
        flags
    }

private fun applySilentRule(
    input: NotificationVisibilityInput,
    flags: LauncherVisibility,
): LauncherVisibility {
    if (input.importance > NoticeImportance.LOW) {
        return flags
    }
    val showOnHome = input.showSilentOnHome && input.importance == NoticeImportance.LOW
    return LauncherVisibility(showHomePreview = showOnHome, countInBadge = showOnHome)
}

private fun applyOngoingRule(
    input: NotificationVisibilityInput,
    flags: LauncherVisibility,
): LauncherVisibility {
    if (!input.isOngoing) {
        return flags
    }
    return LauncherVisibility(
        showHomePreview = input.showOngoingOnHome,
        countInBadge = false,
    )
}

private fun applySecretRule(
    input: NotificationVisibilityInput,
    flags: LauncherVisibility,
): LauncherVisibility {
    if (!input.isSecretVisibility) {
        return flags
    }
    return flags.copy(showHomePreview = false, countInBadge = true)
}

private fun applySystemRedactedRule(
    input: NotificationVisibilityInput,
    flags: LauncherVisibility,
): LauncherVisibility =
    if (input.isSystemRedacted) {
        flags.copy(showHomePreview = false)
    } else {
        flags
    }

private fun applyPrivateSpaceRule(
    input: NotificationVisibilityInput,
    flags: LauncherVisibility,
): LauncherVisibility =
    if (input.isPrivateSpaceProfile) {
        flags.copy(showHomePreview = false)
    } else {
        flags
    }

private fun applyDndRule(
    input: NotificationVisibilityInput,
    flags: LauncherVisibility,
): LauncherVisibility =
    if (input.respectDoNotDisturb && input.isSuppressedByDnd) {
        flags.copy(showHomePreview = false, countInBadge = false)
    } else {
        flags
    }

private fun notificationVisibilityFrom(flags: LauncherVisibility): NotificationVisibility =
    when {
        flags.showHomePreview -> NotificationVisibility.HomePreview
        flags.countInBadge -> NotificationVisibility.BadgeWithoutHomeText
        else -> NotificationVisibility.AppSheetOnly
    }
