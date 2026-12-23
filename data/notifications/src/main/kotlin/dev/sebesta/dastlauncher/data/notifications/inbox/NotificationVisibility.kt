package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind

internal fun IncomingNotification.showsOnHome(
    settings: NotificationSettings,
    filter: InterruptionFilter,
): Boolean = onHomeSurface() && rankingAllowsHome(settings, filter)

internal fun IncomingNotification.countsForBadge(
    settings: NotificationSettings,
    filter: InterruptionFilter,
): Boolean = ranking.showsBadge && !hiddenBySilent(settings) && !isOngoing() && !hiddenByDoNotDisturb(settings, filter)

internal fun IncomingNotification.isSilent(): Boolean = ranking.importance <= NotificationImportance.LOW

internal fun IncomingNotification.isOngoing(): Boolean = flags.ongoingEvent || !flags.clearable

internal fun InterruptionFilter.hidesFilteredNotifications(): Boolean = when (this) {
    InterruptionFilter.PRIORITY, InterruptionFilter.ALARMS, InterruptionFilter.NONE -> true
    InterruptionFilter.ALL -> false
}

private fun IncomingNotification.onHomeSurface(): Boolean = app.profile.kind != ProfileKind.PRIVATE && !flags.secret

private fun IncomingNotification.rankingAllowsHome(
    settings: NotificationSettings,
    filter: InterruptionFilter,
): Boolean = !hiddenFromHomeByImportance(settings) && !hiddenByDoNotDisturb(settings, filter)

private fun IncomingNotification.hiddenFromHomeByImportance(settings: NotificationSettings): Boolean =
    hiddenBySilent(settings) || (isOngoing() && !settings.showOngoingOnHome)

private fun IncomingNotification.hiddenBySilent(settings: NotificationSettings): Boolean {
    if (!isSilent()) return false
    return !(settings.showSilentOnHome && ranking.importance == NotificationImportance.LOW)
}

private fun IncomingNotification.hiddenByDoNotDisturb(
    settings: NotificationSettings,
    filter: InterruptionFilter,
): Boolean = settings.respectDoNotDisturb && !ranking.matchesInterruptionFilter && filter.hidesFilteredNotifications()
