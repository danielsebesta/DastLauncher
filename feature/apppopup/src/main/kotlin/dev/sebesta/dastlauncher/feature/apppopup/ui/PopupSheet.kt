package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.logic.sheetFrame

/**
 * Modal bottom sheet in the standard motion scheme. Material 3 still marks the sheet experimental;
 * the design system does not wrap it, so the opt-in stays on this one composable.
 *
 * Predictive back is owned by [ModalBottomSheet]: progress peeks home behind the sheet, and a completed gesture
 * calls [onDismiss] (the same close path as a scrim tap). With reduced motion Material collapses without a preview.
 * The row popup uses its own [rememberPopupReveal] handler instead; do not register a second one here.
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
    // Capture before the dialog window: under Robolectric / after home's LTR surface, the dialog view can
    // otherwise ignore LocalLayoutDirection and draw LTR.
    val layoutDirection = LocalLayoutDirection.current
    ModalBottomSheet(
        properties = sheetPropertiesOverScreen(MaterialTheme.colorScheme.surfaceContainer),
        onDismissRequest = onDismiss,
        modifier = placed,
        sheetState = sheetState,
        sheetMaxWidth = sheetWidth,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        content = {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                ApplyDialogLayoutDirection(layoutDirection)
                Box(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier
                            .heightIn(max = window.height * PopupMetrics.MAX_HEIGHT_FRACTION)
                            .fillMaxWidth(),
                    ) {
                        Column(
                            Modifier
                                .weight(1f, fill = false)
                                .verticalScroll(scroll)
                                // Inside the scroll, so the last row scrolls clear of the navigation bar.
                                .navigationBarsPadding()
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
                            .navigationBarsPadding()
                            .padding(Spacing.Large),
                    )
                }
            }
        },
    )
}

@Composable
private fun ApplyDialogLayoutDirection(direction: LayoutDirection) {
    val view = LocalView.current
    SideEffect {
        view.layoutDirection = when (direction) {
            LayoutDirection.Rtl -> View.LAYOUT_DIRECTION_RTL
            LayoutDirection.Ltr -> View.LAYOUT_DIRECTION_LTR
        }
    }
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
