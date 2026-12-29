package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

private val ShortcutReadWait = 150.milliseconds

internal class RowPopupModel(
    private val data: RowPopupData,
    private val scope: CoroutineScope,
    private val publish: ((RowPopupSession?) -> RowPopupSession?) -> Unit,
    private val onEmpty: (app: AppEntry, felt: Boolean) -> Unit = { _, _ -> },
    private val onLaunch: (AppEntry) -> Unit = {},
    private val onGone: (AppEntry) -> Unit = {},
) {
    private var job: Job? = null
    private var openFor: AppEntryId? = null
    private var openEntry: AppEntry? = null
    private var undoPinShortcut: String? = null
    private var held = false
    private var emptyWhileHeld: AppEntry? = null
    private var pinnedWrites = 0
    private var shown: List<RowNotification> = emptyList()
    private val commands = NotificationCommands(
        source = data.notifications,
        scope = scope,
        onReply = { key, status ->
            publish { session ->
                session.changedFor(key) {
                    it.copy(
                        replies = it.replies.updated(key, status),
                        notice = if (status == ReplyStatus.Failed) PopupNotice.ReplyFailed else it.notice,
                    )
                }
            }
        },
        onPerformed = { key, actionId ->
            publish { session ->
                session.changedFor(key) { it.copy(performed = it.performed.updated(key, actionId)) }
            }
        },
    )

    fun open(app: AppEntry, bounds: SourceBounds, held: Boolean = false) {
        job?.cancel()
        this.held = held
        emptyWhileHeld = null
        openFor = app.id
        openEntry = app
        undoPinShortcut = null
        val pinsAtOpen = pinnedWrites
        job = scope.launch {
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
            val firstCards = popupFirstCards(cards)
            cards?.cancel()
            if (popupOpensToSheet(app, data.shortcuts.isHost(), readShortcuts, first, firstCards)) {
                openFor = null
                openEntry = null
                if (this@RowPopupModel.held) emptyWhileHeld = app else onEmpty(app, held)
                return@launch
            }
            shown = firstCards.orEmpty()
            publish {
                RowPopupSession(
                    app.id,
                    bounds,
                    shortcuts = first.orEmpty(),
                    notifications = firstCards.orEmpty(),
                    shortcutsRead = first != null || !readShortcuts,
                    hadNotifications = !firstCards.isNullOrEmpty(),
                )
            }
            if (readNotifications) launch { collectNotifications(app) }
            if (read != null && first == null) {
                val late = read.await()
                publish { it?.copy(shortcuts = late, shortcutsRead = true) }
            }
        }
        scope.launch {
            val ids = data.pins?.pinnedIds(app)
            if (ids != null && pinnedWrites == pinsAtOpen) publish { it?.copy(pinnedIds = ids) }
        }
    }

    fun onReleased() {
        held = false
        emptyWhileHeld?.let { onEmpty(it, true) }
        emptyWhileHeld = null
    }

    fun close() {
        held = false
        emptyWhileHeld = null
        job?.cancel()
        job = null
        openFor = null
        openEntry = null
        undoPinShortcut = null
        shown = emptyList()
        publish { null }
    }

    fun onIndex(index: AppIndex) {
        val id = openFor ?: return
        if (index.entryOf(id) != null) return
        val gone = openEntry
        close()
        gone?.let(onGone)
    }

    fun onEvent(event: AppPopupEvent) {
        val id = openFor ?: return
        when (event) {
            is AppPopupEvent.LaunchShortcut -> startShortcut(id, event.shortcutId)

            is AppPopupEvent.PinShortcut -> pinShortcut(event.shortcutId, event.pinned)

            AppPopupEvent.Undo -> undoPin()

            AppPopupEvent.DismissNotice -> {
                undoPinShortcut = null
                publish { it?.copy(notice = null, undoPinShortcut = null) }
            }

            else -> handleNotification(event)
        }
    }

    private fun handleNotification(event: AppPopupEvent) {
        when (event) {
            is AppPopupEvent.Snooze -> data.notifications.snooze(event.key, event.duration)

            is AppPopupEvent.RuleChanged -> data.notifications.changeRule(event.change)

            is AppPopupEvent.OpenNotification -> leave {
                if (!data.notifications.open(event.key)) openEntry?.let(onLaunch)
            }

            is AppPopupEvent.NotificationAction -> when {
                !commands.perform(event) -> publish { it?.copy(notice = PopupNotice.ActionFailed) }
                shown.opensApp(event) -> close()
            }

            is AppPopupEvent.ReplyNotification -> commands.reply(event)

            is AppPopupEvent.DismissNotification -> data.notifications.dismiss(event.key)

            is AppPopupEvent.ClearNotifications -> data.notifications.dismissAll(event.keys)

            else -> Unit
        }
    }

    private suspend fun collectNotifications(app: AppEntry) {
        data.notifications.notifications(app.id.packageName, app.id.profileSerial).collect { cards ->
            shown = cards
            publish {
                it?.copy(notifications = cards, hadNotifications = it.hadNotifications || cards.isNotEmpty())
            }
        }
    }

    private fun startShortcut(app: AppEntryId, shortcutId: String) {
        if (data.shortcuts.start(app, shortcutId)) {
            close()
        } else {
            publish { it?.copy(notice = PopupNotice.ShortcutDisabled(message = null)) }
        }
    }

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

    private inline fun leave(action: () -> Unit) {
        action()
        close()
    }
}
