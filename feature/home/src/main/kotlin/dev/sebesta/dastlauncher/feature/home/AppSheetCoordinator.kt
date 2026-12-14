package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.AppShortcuts
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

/** App sheet rule 11: the sheet waits this long for the shortcuts, then opens without them. */
private val ShortcutWait = 150.milliseconds

/**
 * What the app sheet does: it reads the app's shortcuts when it opens, starts one, writes a hidden level or a name,
 * and asks the system to uninstall. The sheet's state lives in the view model; [change] updates it.
 *
 * The launcher's own entry is never hidden, renamed or uninstalled, even if an event asks (app index spec rule 62).
 */
internal class AppSheetCoordinator(
    private val appIndex: AppIndexRepository,
    private val writes: LibraryController,
    private val shortcuts: AppShortcuts,
    private val launcher: AppLauncher,
    private val isHomeApp: Flow<Boolean>,
    private val scope: CoroutineScope,
    private val change: ((SheetState) -> SheetState) -> Unit,
) {
    private var opening: Job? = null
    private var undo: Pair<AppEntry, HiddenLevel>? = null

    /**
     * Opens with the shortcuts when they arrive within [ShortcutWait], and adds them afterwards when they do not.
     * Without the home role the system hands out none, so none is asked for.
     */
    fun open(app: AppEntry) {
        opening?.cancel()
        opening = scope.launch {
            val read = if (isHomeApp.first()) async { shortcuts.read(app.id) } else null
            val early = read?.let { withTimeoutOrNull(ShortcutWait) { it.await() } }
            change { SheetState(entry = app.id, shortcuts = early.orEmpty()) }
            if (read != null && early == null) {
                val late = read.await()
                change { if (it.entry == app.id) it.copy(shortcuts = late) else it }
            }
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
        if (shortcuts.start(app.id, shortcutId)) close() else fail()
    }

    fun uninstall(app: AppEntry) {
        val entry = appIndex.index.value.entryOf(app.id) ?: return
        if (entry.isSelf || !entry.canBeUninstalled) return
        if (launcher.uninstall(entry.id)) close() else fail()
    }

    /** Writes the level and offers Undo, which returns the previous one. */
    fun hide(app: AppEntry, level: HiddenLevel) {
        val entry = appIndex.index.value.entryOf(app.id) ?: return
        if (entry.isSelf || entry.profileKind == ProfileKind.Private) return
        writes.hide(entry, level)
        undo = entry to entry.hiddenLevel
        setNotice(OptionsNotice.VisibilityChanged(level, previous = entry.hiddenLevel))
    }

    fun undoHide() {
        val (entry, previous) = undo ?: return
        writes.hide(entry, previous)
        setNotice(null)
    }

    fun rename(app: AppEntry, label: String) {
        if (!app.isSelf) writes.rename(app, label)
    }

    fun setNotice(notice: OptionsNotice?) {
        if (notice == null) undo = null
        change { it.copy(notice = notice) }
    }

    private fun fail() = setNotice(OptionsNotice.ActionFailed)
}
