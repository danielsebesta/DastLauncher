package dev.sebesta.dastlauncher.feature.glance.summary

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.data.notifications.NotificationAccessPages
import dev.sebesta.dastlauncher.feature.glance.summary.digest.SummarySchedulePickerDialog

/** The summary as a modal sheet; the host draws it while [NotificationSummaryUiState.open] is true. */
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
    ModalBottomSheet(
        properties = sheetPropertiesOverScreen(),
        onDismissRequest = { onEvent(NotificationSummaryEvent.Dismissed) },
        sheetState = sheetState,
        shape = BottomSheetDefaults.ExpandedShape,
    ) {
        NotificationSummaryContent(
            state = state,
            onEvent = onEvent,
            modifier = Modifier.navigationBarsPadding(),
            onOpenAccessSettings = { context.startOrSettings(NotificationAccessPages.access(context)) },
            onOpenAppInfo = { context.startOrSettings(NotificationAccessPages.appInfo(context)) },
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

/** A device without the page falls back to the general settings, so the user is never left on a dead tap. */
private fun Context.startOrSettings(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        startActivity(Intent(Settings.ACTION_SETTINGS))
    }
}
