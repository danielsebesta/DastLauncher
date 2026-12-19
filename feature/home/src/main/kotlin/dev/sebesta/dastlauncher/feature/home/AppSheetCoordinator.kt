package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.PendingUndoAction
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.AppShortcuts
import dev.sebesta.dastlauncher.data.usage.ScreenTime
import dev.sebesta.dastlauncher.feature.apppopup.ScreenTimeInfo
import dev.sebesta.dastlauncher.feature.home.data.appHiddenAction
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import dev.sebesta.dastlauncher.feature.home.data.undoModeEntry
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
    /**
     * A hide that can be taken back, handed to the view model's one undo slot with the label to
     * announce. The sheet keeps no snapshot of its own: two pending undos could restore positions
     * into a list the other changed. An unhide, a no-op level and a Private Space entry offer
     * nothing, and the notice below stays a plain announcement either way.
     */
    private val onUndoable: (PendingUndoAction, String) -> Unit = { _, _ -> },
) {
    private var opening: Job? = null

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
                // No undo for an unpin: re-pinning is one tap in this same sheet, and a second
                // pending snapshot beside the view model's slot is the bug the one slot removes.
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

    /**
     * Writes the level, announces it in the sheet, and offers Undo through [onUndoable] — except
     * an unhide or a level the app already has, which need no undo and offer none.
     */
    fun hide(app: AppEntry, level: HiddenLevel) {
        val entry = appIndex.index.value.entryOf(app.id) ?: return
        if (entry.isSelf || entry.profileKind == ProfileKind.Private) return
        val previous = entry.hiddenLevel
        writes.hide(entry, level)
        setNotice(OptionsNotice.VisibilityChanged(level, previous = previous))
        if (level != HiddenLevel.Shown && level != previous) {
            entry.undoModeEntry()?.let { modeEntry ->
                onUndoable(appHiddenAction(modeEntry, previous, level), entry.label)
            }
        }
    }

    fun rename(app: AppEntry, label: String) {
        if (!app.isSelf) writes.rename(app, label)
    }

    fun setNotice(notice: OptionsNotice?) {
        change { it.copy(notice = notice) }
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
