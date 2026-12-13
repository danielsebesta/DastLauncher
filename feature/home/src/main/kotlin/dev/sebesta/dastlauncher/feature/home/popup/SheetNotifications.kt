package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.model.ProgressReport
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource as NotificationStoreSource

/**
 * The Row popup's cards for one app, read from the in-memory notification store. The store is read-only for now, so
 * the card buttons ([open], dismiss and the notification's own actions) do nothing until the listener exposes them.
 */
internal class SheetNotifications(private val store: NotificationStoreSource) : RowNotificationsSource {
    override fun notifications(packageName: String, profileSerial: Long): Flow<List<RowNotification>> =
        store.sheets.map { sheets ->
            val sheet = sheets[NotificationAppKey(packageName, profileSerial)] ?: return@map emptyList()
            sheet.primary.map { it.toCard(silent = false) } + sheet.silent.map { it.toCard(silent = true) }
        }
}

private fun SheetEntry.toCard(silent: Boolean): RowNotification {
    val bar = progress?.takeIf { it.progressStyle }
    return RowNotification(
        key = key,
        title = title,
        body = body,
        postedAtMillis = postedAtMillis,
        clearable = clearable,
        silent = silent,
        progress = bar?.fraction(),
        indeterminate = bar?.indeterminate == true,
    )
}

private fun ProgressReport.fraction(): Float? =
    if (indeterminate || max <= 0) null else (current.toFloat() / max).coerceIn(0f, 1f)
