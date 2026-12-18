package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.AppLauncher
import dev.sebesta.dastlauncher.data.notifications.InstallSource
import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.feature.glance.GlanceClock
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryOpenRequests
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummaryScheduler
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

/**
 * The notification summary (notifications spec §2.9): the in-memory notifications grouped per app, read only while
 * the listener has them, and never stored; and the footer that closes it and arms the next scheduled summary.
 */
@Suppress("LongParameterList")
@HiltViewModel
class NotificationSummaryViewModel @Inject internal constructor(
    private val access: NotificationAccess,
    private val notifications: RowNotificationsSource,
    private val appIndex: AppIndexRepository,
    private val appLauncher: AppLauncher,
    private val installSource: InstallSource,
    private val clock: GlanceClock,
    private val settings: SettingsRepository,
    private val scheduler: SummaryScheduler,
    private val openRequests: SummaryOpenRequests,
    /** Runs the grouping below, so notifications are not re-grouped and re-sorted on the main thread. */
    @DefaultDispatcher private val derivationDispatcher: CoroutineDispatcher,
) : ViewModel() {
    private val sheet = MutableStateFlow(SheetFlags())

    private val schedule = combine(settings.summarySchedule, clock.changes.onStart { emit(Unit) }) { stored, _ ->
        stored to scheduler.nextFire(stored)?.toEpochMilli()
    }

    val uiState: StateFlow<NotificationSummaryUiState> = combine(
        access.granted,
        notifications.sheets,
        appIndex.index,
        sheet,
        schedule,
    ) { granted, sheets, index, flags, (stored, nextFire) ->
        NotificationSummaryUiState(
            open = flags.open,
            accessGranted = granted,
            explanationShown = flags.explanationShown && !granted,
            outsideStore = flags.outsideStore,
            groups = if (granted) summarizeNotifications(sheets.values, index) else emptyList(),
            expanded = flags.expanded,
            nowMillis = clock.nowMillis(),
            openFailed = flags.openFailed,
            schedule = stored,
            nextSummaryMillis = nextFire,
            pickerOpen = flags.pickerOpen,
            permissionDenied = flags.permissionDenied,
        )
    }
        // Only while the sheet's route is collecting (plus a short grace for a rotation or a brief stop):
        // eagerly, every notification or index change re-grouped the summary even with the sheet closed.
        // The event handlers read uiState.value, which stays fresh while that collector is subscribed.
        .flowOn(derivationDispatcher)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
            initialValue = NotificationSummaryUiState(),
        )

    init {
        viewModelScope.launch {
            openRequests.requested.filter { it }.collect {
                openRequests.consume()
                onEvent(NotificationSummaryEvent.Opened)
            }
        }
    }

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

            is NotificationSummaryEvent.NotificationTapped -> open(event.key)

            is NotificationSummaryEvent.NotificationDismissed -> dismiss(event.key)

            is NotificationSummaryEvent.AppTapped -> finishOpening(launchApp(event.appId))

            is NotificationSummaryEvent.GroupExpansionToggled -> sheet.update { it.toggled(event.appId) }

            NotificationSummaryEvent.CloseAndScheduleNext -> closeAndScheduleNext()

            is NotificationSummaryEvent.SchedulePicked -> turnOn(event.schedule)

            NotificationSummaryEvent.SchedulePermissionDenied -> sheet.update { it.copy(permissionDenied = true) }

            NotificationSummaryEvent.SchedulePickerDismissed ->
                sheet.update { it.copy(pickerOpen = false, permissionDenied = false) }
        }
    }

    private fun open(key: String) {
        val group = groupOf(key) ?: return
        finishOpening(notifications.open(key) || launchApp(group.appId))
    }

    private fun finishOpening(opened: Boolean) {
        sheet.value = if (opened) SheetFlags() else sheet.value.copy(openFailed = true)
    }

    // Notifications spec rule 17: a notification with nothing to fire falls back to its app.
    private fun launchApp(appId: AppEntryId): Boolean = appLauncher.launch(appId).also { launched ->
        if (launched) appIndex.markLaunched(appId)
    }

    private fun dismiss(key: String) {
        val notification = uiState.value.groups.firstNotNullOfOrNull { group ->
            group.notifications.firstOrNull { it.key == key }
        }
        if (notification?.clearable == true) notifications.dismiss(key)
    }

    private fun closeAndScheduleNext() {
        val stored = uiState.value.schedule
        if (stored.enabled) {
            scheduler.arm(stored)
            sheet.value = SheetFlags()
        } else {
            sheet.update { it.copy(pickerOpen = true, permissionDenied = false) }
        }
    }

    private fun turnOn(picked: SummarySchedule) {
        val enabled = picked.copy(enabled = true).normalized()
        viewModelScope.launch { settings.setSummarySchedule(enabled) }
        scheduler.arm(enabled)
        sheet.value = SheetFlags()
    }

    private fun groupOf(key: String): NotificationSummaryGroup? =
        uiState.value.groups.firstOrNull { group -> group.notifications.any { it.key == key } }

    private data class SheetFlags(
        val open: Boolean = false,
        val explanationShown: Boolean = false,
        val outsideStore: Boolean = false,
        val openFailed: Boolean = false,
        val expanded: Set<AppEntryId> = emptySet(),
        val pickerOpen: Boolean = false,
        val permissionDenied: Boolean = false,
    ) {
        fun toggled(appId: AppEntryId): SheetFlags =
            copy(expanded = if (appId in expanded) expanded - appId else expanded + appId)
    }
}
