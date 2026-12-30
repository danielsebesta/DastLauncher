package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryOpenRequests.Target
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind as NotificationProfileKind

internal fun summarizeNotifications(
    sheets: Collection<AppSheet>,
    index: AppIndex,
    target: Target? = null,
): List<NotificationSummaryGroup> =
    sheets
        .asSequence()
        .map { sheet ->
            if (target == null) {
                sheet
            } else {
                sheet.copy(primary = sheet.primary.filter { it.collected == (target == Target.Quiet) })
            }
        }
        .filter { it.profile.kind != NotificationProfileKind.PRIVATE && it.primary.isNotEmpty() }
        .mapNotNull { sheet -> sheet.toGroup(index) }
        .sortedWith(compareByDescending<NotificationSummaryGroup> { it.postedAtMillis }.thenBy { it.label })
        .toList()

private fun AppSheet.toGroup(index: AppIndex): NotificationSummaryGroup? {
    val serial = profile.id.toLongOrNull() ?: return null
    val entry = index.entriesOf(packageName, serial).firstOrNull { !it.isSelf } ?: return null
    if (entry.profileKind == ProfileKind.Private) return null
    return NotificationSummaryGroup(
        appId = entry.id,
        label = entry.label,
        workProfile = entry.profileKind == ProfileKind.Work,
        notifications = primary.sortedByDescending { it.postedAtMillis }.map { it.toSummaryNotification() },
    )
}

private fun SheetEntry.toSummaryNotification() = SummaryNotification(
    key = key,
    contents = summary,
    options = options,
    collected = collected,
    avatar = avatar,
    postedAtMillis = postedAtMillis,
    clearable = clearable,
)
