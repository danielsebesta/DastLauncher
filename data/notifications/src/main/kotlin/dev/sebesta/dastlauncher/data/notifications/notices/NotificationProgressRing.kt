package dev.sebesta.dastlauncher.data.notifications.notices

/** Active progress draws the icon ring even when the Home preview is off. Media and dropped notices do not. */
internal fun notificationShowsProgressRing(input: NotificationVisibilityInput): Boolean {
    val visibility = classifyNotificationVisibility(input)
    val kept = visibility != NotificationVisibility.Drop && visibility != NotificationVisibility.MediaOnly
    return kept && input.hasActiveProgress
}
