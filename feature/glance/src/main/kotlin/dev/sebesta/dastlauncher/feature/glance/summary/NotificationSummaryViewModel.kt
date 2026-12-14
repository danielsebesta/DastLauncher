package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.notifications.InstallSource
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.feature.glance.GlanceClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * The on-demand notification summary (notifications spec §2.9): the in-memory notifications grouped per app, read
 * only while the listener has them, and never stored.
 */
@HiltViewModel
class NotificationSummaryViewModel @Inject internal constructor(
    private val access: NotificationAccess,
    private val notifications: RowNotificationsSource,
    private val appIndex: AppIndexRepository,
    private val appLauncher: AppLauncher,
    private val installSource: InstallSource,
    private val clock: GlanceClock,
) : ViewModel() {
    private val sheet = MutableStateFlow(SheetFlags())

    val uiState: StateFlow<NotificationSummaryUiState> = combine(
        access.granted,
        notifications.sheets,
        appIndex.index,
        sheet,
        clock.changes.onStart { emit(Unit) },
    ) { granted, sheets, index, flags, _ ->
        NotificationSummaryUiState(
            open = flags.open,
            accessGranted = granted,
            explanationShown = flags.explanationShown && !granted,
            outsideStore = flags.outsideStore,
            groups = if (granted) summarizeNotifications(sheets.values, index) else emptyList(),
            nowMillis = clock.nowMillis(),
            openFailed = flags.openFailed,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, NotificationSummaryUiState())

    fun onEvent(event: NotificationSummaryEvent) {
        when (event) {
            NotificationSummaryEvent.Opened -> {
                access.refresh()
                sheet.value = SheetFlags(open = true)
            }

            NotificationSummaryEvent.Dismissed -> sheet.value = SheetFlags()

            NotificationSummaryEvent.Resumed -> access.refresh()

            NotificationSummaryEvent.AllowAccess -> sheet.update {
                it.copy(explanationShown = true, outsideStore = installSource.isOutsideStore())
            }

            is NotificationSummaryEvent.GroupTapped -> open(event.appId)

            is NotificationSummaryEvent.GroupDismissed -> dismiss(event.appId)
        }
    }

    private fun open(appId: AppEntryId) {
        val group = groupOf(appId) ?: return
        val opened = notifications.open(group.newestKey) || launchApp(appId)
        sheet.value = if (opened) SheetFlags() else sheet.value.copy(openFailed = true)
    }

    // Notifications spec rule 17: a notification with nothing to fire falls back to its app.
    private fun launchApp(appId: AppEntryId): Boolean = appLauncher.launch(appId).also { launched ->
        if (launched) appIndex.markLaunched(appId)
    }

    private fun dismiss(appId: AppEntryId) {
        val keys = groupOf(appId)?.clearableKeys.orEmpty()
        if (keys.isNotEmpty()) notifications.dismissAll(keys)
    }

    private fun groupOf(appId: AppEntryId): NotificationSummaryGroup? =
        uiState.value.groups.firstOrNull { it.appId == appId }

    private data class SheetFlags(
        val open: Boolean = false,
        val explanationShown: Boolean = false,
        val outsideStore: Boolean = false,
        val openFailed: Boolean = false,
    )
}
