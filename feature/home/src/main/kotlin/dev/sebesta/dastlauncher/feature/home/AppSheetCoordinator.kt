package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.AppShortcuts
import dev.sebesta.dastlauncher.data.usage.ScreenTime
import dev.sebesta.dastlauncher.feature.apppopup.ScreenTimeInfo
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

/** App sheet rule 11: shortcuts that arrive within this window are ready when the sheet settles. */
private val ShortcutWait = 150.milliseconds

/**
 * What the app sheet does: it reads the app's shortcuts and screen-time row when it opens, starts one, pins or
 * unpins one, writes a hidden level or a name, and asks the system to uninstall. The sheet's state lives in the
 * view model; [change] updates it.
 *
 * The launcher's own entry is never hidden, renamed or uninstalled, even if an event asks (app index spec rule 62).
 */
internal class AppSheetCoordinator(
    private val appIndex: AppIndexRepository,
    private val writes: LibraryController,
    private val shortcuts: AppShortcuts,
    private val pins: ShortcutPins?,
    private val screenTime: ScreenTime,
    private val launcher: AppLauncher,
    private val isHomeApp: Flow<Boolean>,
    private val scope: CoroutineScope,
    private val change: ((SheetState) -> SheetState) -> Unit,
) {
    private var opening: Job? = null
    private var undo: UndoAction? = null

    /**
     * Opens immediately, adds shortcuts and the Screen time row when they arrive within [ShortcutWait], then fills
     * them in later when they do not. Without the home role the system hands out no shortcuts, so none is asked for.
     */
    fun open(app: AppEntry) {
        opening?.cancel()
        change { SheetState(entry = app.id) }
        opening = scope.launch {
            val read = if (isHomeApp.first()) async { shortcuts.read(app.id) } else null
            val screenRead = async { readScreenTimeInfo(screenTime, app) }
            val early = read?.let { withTimeoutOrNull(ShortcutWait) { it.await() } }
            change { if (it.entry == app.id) it.copy(shortcuts = early.orEmpty()) else it }
            if (read != null && early == null) {
                val late = read.await()
                change { if (it.entry == app.id) it.copy(shortcuts = late) else it }
            }
            // The row waits for the read at most ShortcutWait, then fills in whenever it lands (parity P8).
            val screenTime = withTimeoutOrNull(ShortcutWait) { screenRead.await() } ?: screenRead.await()
            change { if (it.entry == app.id && it.screenTime == null) it.copy(screenTime = screenTime) else it }
        }
    }

    fun close() {
        cancelOpening()
        undo = null
        change { SheetState() }
    }

    /** Stops a read still waiting, for a caller that resets the sheet's state itself. */
    fun cancelOpening() {
        opening?.cancel()
    }

    fun startShortcut(app: AppEntry, shortcutId: String) {
        if (shortcuts.start(app.id, shortcutId)) close() else setNotice(OptionsNotice.ActionFailed)
    }

    /** Pins or unpins [shortcutId] of [app]; a failure keeps the sheet open with a notice. */
    fun setShortcutPinned(app: AppEntry, shortcutId: String, pinned: Boolean) {
        val pins = pins ?: return setNotice(OptionsNotice.PinFailed)
        scope.launch {
            val reported = pins.setPinned(app, shortcutId, pinned)
            if (reported == null) {
                setNotice(OptionsNotice.PinFailed)
            } else if (!pinned) {
                undo = UndoAction.PinShortcut(app, shortcutId)
                setNotice(OptionsNotice.ShortcutUnpinned)
            }
        }
    }

    /** Marks the notification key's reply as in flight, or clears it when the send resolved. */
    fun setSendingReply(key: String, sending: Boolean) {
        change {
            it.copy(
                sendingReplyKeys = if (sending) it.sendingReplyKeys + key else it.sendingReplyKeys - key,
            )
        }
    }

    fun uninstall(app: AppEntry) {
        val entry = appIndex.index.value.entryOf(app.id) ?: return
        if (entry.isSelf || !entry.canBeUninstalled) return
        if (launcher.uninstall(entry.id)) close() else setNotice(OptionsNotice.ActionFailed)
    }

    /** Writes the level and offers Undo, which returns the previous one. */
    fun hide(app: AppEntry, level: HiddenLevel) {
        val entry = appIndex.index.value.entryOf(app.id) ?: return
        if (entry.isSelf || entry.profileKind == ProfileKind.Private) return
        writes.hide(entry, level)
        undo = UndoAction.Hide(entry, entry.hiddenLevel)
        setNotice(OptionsNotice.VisibilityChanged(level, previous = entry.hiddenLevel))
    }

    fun undo() {
        when (val action = undo) {
            is UndoAction.Hide -> writes.hide(action.entry, action.previous)

            is UndoAction.PinShortcut -> pins?.let { p ->
                scope.launch { p.setPinned(action.app, action.shortcutId, pinned = true) }
            }

            null -> Unit
        }
        setNotice(null)
    }

    fun rename(app: AppEntry, label: String) {
        if (!app.isSelf) writes.rename(app, label)
    }

    fun setNotice(notice: OptionsNotice?) {
        if (notice == null) undo = null
        change { it.copy(notice = notice) }
    }

    private sealed interface UndoAction {
        data class Hide(val entry: AppEntry, val previous: HiddenLevel) : UndoAction

        /** Pins [shortcutId] of [app] again after an unpin. */
        data class PinShortcut(val app: AppEntry, val shortcutId: String) : UndoAction
    }
}

/** The row's data, or null when the system has no per-app screen-time screen for the package. */
private suspend fun readScreenTimeInfo(source: ScreenTime, app: AppEntry): ScreenTimeInfo? {
    if (app.profileKind == ProfileKind.Private) return null
    return withContext(Dispatchers.Default) {
        val packageName = app.id.packageName
        source.screenTimeScreen(packageName)?.let {
            ScreenTimeInfo(
                minutesToday = source.todayMinutes(packageName),
                usageAccessGranted = source.hasUsageAccess(),
            )
        }
    }
}
