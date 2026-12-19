package dev.sebesta.dastlauncher.data.notifications.notices

internal fun notificationShowsProgressRing(input: NotificationVisibilityInput): Boolean {
    val visibility = classifyNotificationVisibility(input)
    val kept = visibility != NotificationVisibility.Drop && visibility != NotificationVisibility.MediaOnly
    return kept && input.hasActiveProgress
}
