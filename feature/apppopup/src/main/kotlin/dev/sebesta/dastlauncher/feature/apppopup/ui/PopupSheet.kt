package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.ThumbSide
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.logic.sheetFrame

/**
 * Modal bottom sheet in the standard motion scheme. Material 3 still marks the sheet experimental;
 * the design system does not wrap it, so the opt-in stays on this one composable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PopupSheet(
    environment: SheetEnvironment,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onEvent: (AppPopupEvent) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val window = windowSize()
    val frame = sheetFrame(window.width, environment.thumbSide, environment.fold)
    val sheetWidth = frame.width.takeIf { it > 0.dp } ?: Dp.Unspecified
    val placed = if (frame.width > 0.dp) modifier.thumbSideSheet(frame) else modifier
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scroll = rememberScrollState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = placed,
        sheetState = sheetState,
        sheetMaxWidth = sheetWidth,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        dragHandle = null,
        content = {
            Box(Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .heightIn(max = window.height * PopupMetrics.MAX_HEIGHT_FRACTION)
                        .fillMaxWidth(),
                ) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        BottomSheetDefaults.DragHandle()
                    }
                    Column(
                        Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(scroll)
                            .fillMaxWidth(),
                    ) {
                        content()
                    }
                }
                PopupNoticeHost(
                    notice = environment.notice,
                    onEvent = onEvent,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(Spacing.Large),
                )
            }
        },
    )
}

@Preview
@Composable
private fun PopupSheetPreview() {
    DastLauncherTheme {
        PopupSheet(environment = SheetEnvironment(thumbSide = ThumbSide.Right), onDismiss = {}) {
            SheetHeader(header = HeaderModel(title = sampleApp().shownName), onClose = {})
        }
    }
}
