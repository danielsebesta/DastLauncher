package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.PendingUndoAction
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.apps.AppShortcuts
import dev.sebesta.dastlauncher.data.usage.ScreenTime
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.ScreenTimeInfo
import dev.sebesta.dastlauncher.feature.home.data.appHiddenAction
import dev.sebesta.dastlauncher.feature.home.data.entryOf
import dev.sebesta.dastlauncher.feature.home.data.undoModeEntry
import dev.sebesta.dastlauncher.feature.home.popup.updated
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds

private val ShortcutWait = 150.milliseconds

@Suppress("TooManyFunctions")
internal class AppSheetCoordinator(
    private val appIndex: AppIndexRepository,
    private val writes: LibraryController,
    private val shortcuts: AppShortcuts,
    private val pins: ShortcutPins?,
    private val screenTime: ScreenTime,
    private val launcher: AppLauncher,
    private val isHomeApp: Flow<Boolean>,
    private val scope: CoroutineScope,
    private val background: CoroutineDispatcher,
    private val change: ((SheetState) -> SheetState) -> Unit,
    private val onUndoable: (PendingUndoAction, String) -> Unit = { _, _ -> },
) {
    private var opening: Job? = null

    fun open(app: AppEntry) {
        opening?.cancel()
        settleRemoval()
        change { SheetState(entry = app.id) }
        opening = scope.launch {
            val read = if (isHomeApp.first()) async { shortcuts.read(app.id) } else null
            val screenRead = async(background) { readScreenTimeInfo(screenTime, app) }
            val early = read?.let { withTimeoutOrNull(ShortcutWait) { it.await() } }
            change { if (it.entry == app.id) it.copy(shortcuts = early.orEmpty()) else it }
            if (read != null && early == null) {
                val late = read.await()
                change { if (it.entry == app.id) it.copy(shortcuts = late) else it }
            }
            val screenTime = withTimeoutOrNull(ShortcutWait) { screenRead.await() } ?: screenRead.await()
            change { if (it.entry == app.id && it.screenTime == null) it.copy(screenTime = screenTime) else it }
        }
    }

    fun close() {
        cancelOpening()
        settleRemoval()
        change { SheetState() }
    }

    fun cancelOpening() {
        opening?.cancel()
    }

    fun startShortcut(app: AppEntry, shortcutId: String) {
        if (shortcuts.start(app.id, shortcutId)) close() else setNotice(OptionsNotice.ActionFailed)
    }

    fun setShortcutPinned(app: AppEntry, shortcutId: String, pinned: Boolean) {
        val pins = pins ?: return setNotice(OptionsNotice.PinFailed)
        scope.launch {
            val starred = pins.setStarred(app, shortcutId, pinned)
            showNotice(
                when {
                    starred == null -> OptionsNotice.PinFailed
                    pinned -> null
                    else -> OptionsNotice.ShortcutUnpinned
                },
            )
        }
    }

    fun undoShortcutRemoval() {
        scope.launch { showNotice(OptionsNotice.PinFailed.takeIf { pins?.undoRemoval() == null }) }
    }

    fun setPerformed(key: String, actionId: String?) {
        change { it.copy(performed = it.performed.updated(key, actionId)) }
    }

    fun setReply(key: String, status: ReplyStatus?) {
        val failed = status == ReplyStatus.Failed
        change {
            it.copy(
                replies = it.replies.updated(key, status),
                notice = if (failed) OptionsNotice.ReplyFailed else it.notice,
            )
        }
    }

    fun uninstall(app: AppEntry) {
        val entry = appIndex.index.value.entryOf(app.id) ?: return
        if (entry.isSelf || !entry.canBeUninstalled) return
        if (launcher.uninstall(entry.id)) close() else setNotice(OptionsNotice.ActionFailed)
    }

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
        settleRemoval()
        showNotice(notice)
    }

    private fun showNotice(notice: OptionsNotice?) = change { it.copy(notice = notice) }

    private fun settleRemoval() {
        scope.launch { pins?.settle() }
    }
}

private fun readScreenTimeInfo(source: ScreenTime, app: AppEntry): ScreenTimeInfo? {
    if (app.profileKind == ProfileKind.Private) return null
    val packageName = app.id.packageName
    return source.screenTimeScreen(packageName)?.let {
        ScreenTimeInfo(
            minutesToday = source.todayMinutes(packageName),
            usageAccessGranted = source.hasUsageAccess(),
        )
    }
}
