package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.yield
import kotlin.time.Duration.Companion.milliseconds

private val ShortcutReadWait = 150.milliseconds

/**
 * Opens and closes the Row popup and keeps what it shows. [publish] writes the session into the screen's state.
 *
 * The popup opens with its shortcuts already read when the cache has them or the read takes at most 150 ms (app popup
 * spec rules 11 and 56); otherwise it opens without them and adds them when the read completes. When the read and the
 * notification store both answered in that time and there is nothing to show, the popup does not open: [onEmpty]
 * gets the entry, and the host opens its App sheet instead.
 */
internal class RowPopupModel(
    private val data: RowPopupData,
    private val scope: CoroutineScope,
    private val publish: ((RowPopupSession?) -> RowPopupSession?) -> Unit,
    private val onEmpty: (AppEntry) -> Unit = {},
) {
    private var job: Job? = null
    private var openFor: AppEntryId? = null
    private var openEntry: AppEntry? = null
    private var undoPinShortcut: String? = null
    private var pinnedWrites = 0

    fun open(app: AppEntry, bounds: SourceBounds) {
        job?.cancel()
        openFor = app.id
        openEntry = app
        undoPinShortcut = null
        val pinsAtOpen = pinnedWrites
        job = scope.launch {
            // A block the user switched off is not read at all (parity P9).
            val hidden = data.popupContent?.hiddenBlocks(app) ?: emptySet()
            val readShortcuts = PopupContentBlock.Shortcuts !in hidden
            val readNotifications = PopupContentBlock.Notifications !in hidden
            val read = if (readShortcuts) {
                async { data.shortcuts.cached(app) ?: data.shortcuts.load(app) }
            } else {
                null
            }
            val cards = if (readNotifications) {
                async { data.notifications.notifications(app.id.packageName, app.id.profileSerial).first() }
            } else {
                null
            }
            val first = read?.let { withTimeoutOrNull(ShortcutReadWait) { it.await() } }
            // The store is in memory, so its first answer is there by now; if it is not, the popup opens to be safe.
            val firstCards = popupFirstCards(cards)
            cards?.cancel()
            if (popupOpensToSheet(app, data.shortcuts.isHost(), readShortcuts, first, firstCards)) {
                openFor = null
                openEntry = null
                onEmpty(app)
                return@launch
            }
            publish {
                RowPopupSession(
                    app.id,
                    bounds,
                    shortcuts = first.orEmpty(),
                    notifications = firstCards.orEmpty(),
                )
            }
            if (readNotifications) launch { collectNotifications(app) }
            if (read != null && first == null) {
                val late = read.await()
                publish { it?.copy(shortcuts = late) }
            }
        }
        // The stored pinned set arrives after the popup is up; a pin write that lands meanwhile wins instead.
        scope.launch {
            val ids = pinsAwait(app, pinsAtOpen)
            if (ids != null) publish { it?.copy(pinnedIds = ids) }
        }
    }

    /** The stored pinned ids, or null when a pin write already updated the session itself. */
    private suspend fun pinsAwait(app: AppEntry, pinsAtOpen: Int): Set<String>? {
        val deferred = data.pins ?: return null
        val ids = deferred.pinnedIds(app)
        return ids.takeIf { pinnedWrites == pinsAtOpen }
    }

    fun close() {
        job?.cancel()
        job = null
        openFor = null
        openEntry = null
        undoPinShortcut = null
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

            is AppPopupEvent.PinShortcut -> pinShortcut(event.shortcutId, event.pinned)

            AppPopupEvent.Undo -> undoPin()

            is AppPopupEvent.OpenNotification -> leave { data.notifications.open(event.key) }

            is AppPopupEvent.NotificationAction -> leave { data.notifications.perform(event.key, event.actionId) }

            is AppPopupEvent.ReplyNotification -> reply(event.key, event.actionId, event.text)

            is AppPopupEvent.DismissNotification -> data.notifications.dismiss(event.key)

            is AppPopupEvent.ClearNotifications -> data.notifications.dismissAll(event.keys)

            AppPopupEvent.DismissNotice -> {
                undoPinShortcut = null
                publish { it?.copy(notice = null, undoPinShortcut = null) }
            }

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

    /**
     * The pin write runs off the UI path; the session's pinned set follows the reported one, so the star flips
     * without waiting for the next shortcut read. An unpin offers Undo through [RowPopupSession.undoPinShortcut].
     */
    private fun pinShortcut(shortcutId: String, pinned: Boolean) {
        val entry = openEntry ?: return
        val pins = data.pins ?: return publish { it?.copy(notice = PopupNotice.PinFailed) }
        pinnedWrites++
        scope.launch {
            val reported = pins.setPinned(entry, shortcutId, pinned)
            if (reported == null) {
                publish { it?.copy(notice = PopupNotice.PinFailed) }
            } else {
                undoPinShortcut = if (pinned) null else shortcutId
                publish {
                    it?.copy(
                        pinnedIds = reported,
                        undoPinShortcut = undoPinShortcut,
                        notice = if (pinned) null else PopupNotice.RemovedFromFavourites,
                    )
                }
            }
        }
    }

    private fun undoPin() {
        val shortcutId = undoPinShortcut ?: return
        val entry = openEntry ?: return
        val pins = data.pins ?: return
        pinnedWrites++
        scope.launch {
            pins.setPinned(entry, shortcutId, pinned = true)?.let { reported ->
                undoPinShortcut = null
                publish { it?.copy(pinnedIds = reported, undoPinShortcut = null, notice = null) }
            }
        }
    }

    /**
     * The sending key is set while the reply intent fires and cleared when it resolves; a refused reply keeps the
     * popup and its draft and raises the failure notice instead (app-popup rule for typed replies). The yield lets
     * the sending state reach the card before the intent fires.
     */
    private fun reply(key: String, actionId: String, text: String) {
        publish { it?.copy(sendingReplyKeys = it.sendingReplyKeys + key) }
        scope.launch {
            yield()
            val sent = data.notifications.reply(key, actionId, text)
            publish { it?.copy(sendingReplyKeys = it.sendingReplyKeys - key) }
            if (sent) {
                close()
            } else {
                // The reply did not fire: the popup stays open with the draft, and the host reports the failure.
                publish { it?.copy(notice = PopupNotice.ReplyFailed) }
            }
        }
    }

    private inline fun leave(action: () -> Unit) {
        action()
        close()
    }
}
