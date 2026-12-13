package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

private val ShortcutReadWait = 150.milliseconds

/**
 * Opens and closes the Row popup and keeps what it shows. [publish] writes the session into the screen's state.
 *
 * The popup opens with its shortcuts already read when the cache has them or the read takes at most 150 ms (app popup
 * spec rules 11 and 56); otherwise it opens without them and adds them when the read completes.
 */
internal class RowPopupModel(
    private val data: RowPopupData,
    private val scope: CoroutineScope,
    private val publish: ((RowPopupSession?) -> RowPopupSession?) -> Unit,
) {
    private var job: Job? = null
    private var openFor: AppEntryId? = null

    fun open(app: AppEntry, bounds: SourceBounds) {
        job?.cancel()
        openFor = app.id
        job = scope.launch {
            val read = async { data.shortcuts.cached(app) ?: data.shortcuts.load(app) }
            val first = withTimeoutOrNull(ShortcutReadWait) { read.await() }
            publish { RowPopupSession(app.id, bounds, shortcuts = first.orEmpty()) }
            launch { collectNotifications(app) }
            if (first == null) {
                val late = read.await()
                publish { it?.copy(shortcuts = late) }
            }
        }
    }

    fun close() {
        job?.cancel()
        job = null
        openFor = null
        publish { null }
    }

    /** The popup closes when its entry disappears, or when its Private Space locks and takes the entry with it. */
    fun onIndex(index: AppIndex) {
        val id = openFor ?: return
        if (index.entryOf(id) == null) close()
    }

    fun onEvent(event: AppPopupEvent) {
        val id = openFor ?: return
        when (event) {
            is AppPopupEvent.LaunchShortcut -> startShortcut(id, event.shortcutId)

            is AppPopupEvent.OpenNotification -> leave { data.notifications.open(event.key) }

            is AppPopupEvent.NotificationAction -> leave { data.notifications.perform(event.key, event.actionId) }

            is AppPopupEvent.ReplyNotification -> if (data.notifications.reply(event.key, event.actionId, event.text)) {
                close()
            } else {
                // The reply did not fire: the popup stays open with the draft, and the host reports the failure.
                publish { it?.copy(notice = PopupNotice.ReplyFailed) }
            }

            is AppPopupEvent.DismissNotification -> data.notifications.dismiss(event.key)

            is AppPopupEvent.ClearNotifications -> data.notifications.dismissAll(event.keys)

            AppPopupEvent.DismissNotice -> publish { it?.copy(notice = null) }

            else -> Unit
        }
    }

    private suspend fun collectNotifications(app: AppEntry) {
        data.notifications.notifications(app.id.packageName, app.id.profileSerial).collect { cards ->
            publish { it?.copy(notifications = cards) }
        }
    }

    private fun startShortcut(app: AppEntryId, shortcutId: String) {
        if (data.shortcuts.start(app, shortcutId)) {
            close()
        } else {
            publish { it?.copy(notice = PopupNotice.ShortcutDisabled(message = null)) }
        }
    }

    private inline fun leave(action: () -> Unit) {
        action()
        close()
    }
}
