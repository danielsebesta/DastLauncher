package dev.sebesta.dastlauncher.feature.glance.summary

import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind as NotificationProfileKind

/**
 * Groups the active notifications per app for the summary, newest app first (notifications spec §2.9 rules 39–42).
 *
 * Only the normal notifications count: silent ones stay in the app's own popup, as they stay off Home. Private Space
 * notifications never appear here (spec rule 32), and an app with no launcher entry in [index] is left out, because
 * the summary has no name, icon or app to open for it.
 */
internal fun summarizeNotifications(sheets: Collection<AppSheet>, index: AppIndex): List<NotificationSummaryGroup> =
    sheets
        .asSequence()
        .filter { it.profile.kind != NotificationProfileKind.PRIVATE && it.primary.isNotEmpty() }
        .mapNotNull { sheet -> sheet.toGroup(index) }
        .sortedWith(compareByDescending<NotificationSummaryGroup> { it.postedAtMillis }.thenBy { it.label })
        .toList()

private fun AppSheet.toGroup(index: AppIndex): NotificationSummaryGroup? {
    val serial = profile.id.toLongOrNull() ?: return null
    val entry = index.entriesOf(packageName, serial).firstOrNull { !it.isSelf } ?: return null
    if (entry.profileKind == ProfileKind.Private) return null
    val newest = primary.maxWith(compareBy<SheetEntry> { it.postedAtMillis })
    return NotificationSummaryGroup(
        appId = entry.id,
        label = entry.label,
        workProfile = entry.profileKind == ProfileKind.Work,
        count = primary.size,
        title = newest.lockScreenTitle,
        postedAtMillis = newest.postedAtMillis,
        newestKey = newest.key,
        clearableKeys = primary.filter { it.clearable }.map { it.key },
    )
}
