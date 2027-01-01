package dev.sebesta.dastlauncher.feature.glance.summary

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import dev.sebesta.dastlauncher.core.common.startActivityOrSettings
import dev.sebesta.dastlauncher.core.designsystem.component.DastBottomSheet
import dev.sebesta.dastlauncher.data.notifications.NotificationAccessPages
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummarySchedulePickerDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NotificationSummarySheet(
    state: NotificationSummaryUiState,
    onEvent: (NotificationSummaryEvent) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    DastBottomSheet(
        onDismissRequest = { onEvent(NotificationSummaryEvent.Dismissed) },
        sheetState = sheetState,
    ) {
        NotificationSummaryContent(
            state = state,
            onEvent = onEvent,
            onOpenAccessSettings = { context.startActivityOrSettings(NotificationAccessPages.access(context)) },
            onOpenAppInfo = { context.startActivityOrSettings(NotificationAccessPages.appInfo(context)) },
        )
    }
    if (state.pickerOpen) {
        SummarySchedulePickerDialog(
            initial = state.schedule.copy(enabled = true),
            permissionDenied = state.permissionDenied,
            onTurnOn = { onEvent(NotificationSummaryEvent.SchedulePicked(it)) },
            onDeny = { onEvent(NotificationSummaryEvent.SchedulePermissionDenied) },
            onDismiss = { onEvent(NotificationSummaryEvent.SchedulePickerDismissed) },
        )
    }
}
