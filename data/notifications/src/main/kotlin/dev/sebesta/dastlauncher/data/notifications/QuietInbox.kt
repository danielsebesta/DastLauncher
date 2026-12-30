package dev.sebesta.dastlauncher.data.notifications

import android.app.PendingIntent
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingNotification
import dev.sebesta.dastlauncher.data.notifications.inbox.summary
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef
import dev.sebesta.dastlauncher.data.notifications.model.SheetEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class QuietInbox {
    private class Item(
        val app: NotificationAppKey,
        val profile: ProfileRef,
        val entry: SheetEntry,
        val intent: PendingIntent?,
    )

    private val saved = linkedMapOf<String, Item>()
    private val state = MutableStateFlow<Map<NotificationAppKey, AppSheet>>(emptyMap())
    val sheets = state.asStateFlow()
    private var delivery: QuietSummaryDelivery? = null

    @Synchronized
    fun plan(candidates: List<IncomingNotification>, publisher: QuietSummaryDelivery, ticket: Long): Boolean {
        if (candidates.isEmpty() || saved.size + candidates.size > LIMIT) return false
        val apps = saved.values.mapTo(mutableSetOf()) { it.app.packageName }
        candidates.mapTo(apps) { it.app.packageName }
        delivery = publisher
        return publisher.show(saved.size + candidates.size, apps.size, ticket)
    }

    @Synchronized
    fun collect(notice: IncomingNotification, cancel: (String) -> Unit): Boolean {
        val serial = notice.app.profile.id.toLongOrNull() ?: return false
        val entry = SheetEntry(
            key = "quiet:${notice.postedAtMillis}:${notice.key}",
            title = "",
            body = "",
            postedAtMillis = notice.postedAtMillis,
            clearable = true,
            progress = null,
            summary = notice.summary(),
            options = notice.options,
            collected = true,
        )
        if (saved.size >= LIMIT || entry.key in saved) return false
        val app = NotificationAppKey(notice.app.packageName, serial)
        if (runCatching { cancel(notice.key) }.isFailure) return false
        saved[entry.key] = Item(app, notice.app.profile, entry, notice.contentIntent)
        publish()
        return true
    }

    @Synchronized
    fun intent(key: String) = saved[key]?.intent

    @Synchronized
    fun dismissAll(keys: Set<String>) {
        if (saved.keys.removeAll(keys)) {
            publish()
            refresh()
        }
    }

    @Synchronized
    fun dismiss(key: String): Boolean {
        if (saved.remove(key) == null) return false
        publish()
        refresh()
        return true
    }

    @Synchronized
    fun retain(allowed: (NotificationAppKey) -> Boolean) {
        if (saved.values.removeAll { !allowed(it.app) }) {
            publish()
            refresh()
        }
    }

    @Synchronized
    fun clear() {
        saved.clear()
        publish()
        refresh()
    }

    @Synchronized
    fun refresh() {
        val publisher = delivery ?: return
        if (saved.isEmpty()) publisher.clear() else publisher.show(saved.size, state.value.size, 0)
    }

    private fun publish() {
        state.value = saved.values.groupBy { it.app }.mapValues { (app, items) ->
            AppSheet(app.packageName, items.first().profile, items.map { it.entry }, emptyList())
        }
    }

    companion object {
        const val LIMIT = 100
    }
}

internal fun mergeSummarySheets(
    normal: Map<NotificationAppKey, AppSheet>,
    quiet: Map<NotificationAppKey, AppSheet>,
): Map<NotificationAppKey, AppSheet> = normal + quiet.mapValues { (app, sheet) ->
    sheet.copy(primary = normal[app]?.primary.orEmpty() + sheet.primary)
}
