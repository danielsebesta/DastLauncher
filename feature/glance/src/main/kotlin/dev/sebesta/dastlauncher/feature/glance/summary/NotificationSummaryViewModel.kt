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
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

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
    @DefaultDispatcher private val derivationDispatcher: CoroutineDispatcher,
) : ViewModel() {
    private val sheet = MutableStateFlow(SheetFlags())
    private val quietClearing = QuietNotificationsClearing(notifications)

    private val schedule = combine(settings.summarySchedule, clock.changes.onStart { emit(Unit) }) { stored, _ ->
        stored to scheduler.nextFire(stored)?.toEpochMilli()
    }

    val uiState: StateFlow<NotificationSummaryUiState> = combine(
        access.granted,
        notifications.summarySheets,
        appIndex.index,
        combine(sheet, quietClearing.pending, ::Pair),
        schedule,
    ) { granted, sheets, index, (flags, pendingClear), (stored, nextFire) ->
        val visibleSheets = pendingClear?.hideFrom(sheets.values) ?: sheets.values
        NotificationSummaryUiState(
            open = flags.open,
            quietOnly = flags.target == SummaryOpenRequests.Target.Quiet,
            accessGranted = granted,
            explanationShown = flags.explanationShown && !granted,
            outsideStore = flags.outsideStore,
            groups = if (granted) summarizeNotifications(visibleSheets, index, flags.target) else emptyList(),
            expanded = flags.expanded,
            nowMillis = clock.nowMillis(),
            openFailed = flags.openFailed,
            schedule = stored,
            nextSummaryMillis = nextFire,
            pickerOpen = flags.pickerOpen,
            permissionDenied = flags.permissionDenied,
            pendingQuietClearId = pendingClear?.id,
        )
    }
        .flowOn(derivationDispatcher)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
            initialValue = NotificationSummaryUiState(),
        )

    init {
        viewModelScope.launch {
            openRequests.requested.filterNotNull().collect { target ->
                openRequests.consume()
                access.refresh()
                sheet.value = SheetFlags(open = true, target = target)
            }
        }
    }

    fun onEvent(event: NotificationSummaryEvent) {
        when (event) {
            NotificationSummaryEvent.Opened -> {
                access.refresh()
                sheet.value = SheetFlags(open = true)
            }

            NotificationSummaryEvent.Dismissed -> close()

            NotificationSummaryEvent.Resumed -> access.refresh()

            NotificationSummaryEvent.AllowAccess -> sheet.update {
                it.copy(explanationShown = true, outsideStore = installSource.isOutsideStore())
            }

            is NotificationSummaryEvent.NotificationTapped -> open(event.key)

            is NotificationSummaryEvent.NotificationDismissed -> dismiss(event.key)

            is NotificationSummaryEvent.AppTapped -> finishOpening(launchApp(event.appId))

            is NotificationSummaryEvent.GroupExpansionToggled -> sheet.update { it.toggled(event.appId) }

            is NotificationSummaryEvent.Schedule -> onScheduleEvent(event)

            is NotificationSummaryEvent.Snooze -> notifications.snooze(event.key, event.duration)

            is NotificationSummaryEvent.RuleChanged -> notifications.changeRule(event.change)

            is NotificationSummaryEvent.QuietClear -> quietClearing.onEvent(event, uiState.value.groups)
        }
    }

    private fun onScheduleEvent(event: NotificationSummaryEvent.Schedule) {
        when (event) {
            NotificationSummaryEvent.CloseAndScheduleNext -> closeAndScheduleNext()

            is NotificationSummaryEvent.SchedulePicked -> turnOn(event.schedule)

            NotificationSummaryEvent.SchedulePermissionDenied -> sheet.update { it.copy(permissionDenied = true) }

            NotificationSummaryEvent.SchedulePickerDismissed ->
                sheet.update { it.copy(pickerOpen = false, permissionDenied = false) }
        }
    }

    override fun onCleared() = quietClearing.commit()

    private fun close() {
        quietClearing.commit()
        sheet.value = SheetFlags()
    }

    private fun open(key: String) {
        val group = groupOf(key) ?: return
        val opened = notifications.open(key) || launchApp(group.appId)
        if (opened) notifications.markSummaryRead(key)
        finishOpening(opened)
    }

    private fun finishOpening(opened: Boolean) {
        if (opened) close() else sheet.update { it.copy(openFailed = true) }
    }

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
            close()
        } else {
            sheet.update { it.copy(pickerOpen = true, permissionDenied = false) }
        }
    }

    private fun turnOn(picked: SummarySchedule) {
        val enabled = picked.copy(enabled = true).normalized()
        viewModelScope.launch { settings.setSummarySchedule(enabled) }
        scheduler.arm(enabled)
        close()
    }

    private fun groupOf(key: String): NotificationSummaryGroup? =
        uiState.value.groups.firstOrNull { group -> group.notifications.any { it.key == key } }

    private data class SheetFlags(
        val open: Boolean = false,
        val target: SummaryOpenRequests.Target? = null,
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
