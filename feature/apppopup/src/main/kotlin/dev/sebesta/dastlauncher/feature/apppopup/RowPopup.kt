package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.ui.CenteredPopup
import dev.sebesta.dastlauncher.feature.apppopup.ui.PopupFooterAction
import dev.sebesta.dastlauncher.feature.apppopup.ui.RowPopupContent
import dev.sebesta.dastlauncher.feature.apppopup.ui.SheetEnvironment
import dev.sebesta.dastlauncher.feature.apppopup.ui.samplePopupState

/**
 * The popup that grows out of an app row when the row is swiped toward the thumb edge. Its card is the Folder
 * popup's too ([CenteredPopup]): centred between equal margins, never against an edge, and left out are the blocks
 * that have nothing to show.
 *
 * It fills the window, dims what is behind it and takes every touch; a tap or a drag outside the card, Back,
 * Escape and the header's close button all end with [AppPopupEvent.Close] once the card has shrunk back into its row.
 * With reduced motion the card does not grow: it is at its place at once. Every other [AppPopupEvent] is reported
 * as it happens and the host closes the popup when it leaves home.
 *
 * @param icon the row's own icon, drawn in the header; a letter stands in when it is null.
 * @param widget the one widget the user added to this app, shown only when [state] allows it.
 * @param nowMillis the clock the notification times are relative to.
 * @param loadShortcutIcon reads a shortcut's own icon, [sizePx] wide, off the main thread; a letter stands in while
 * it is null or finds nothing. The host keeps the same function for the same entry, so icons are not read twice.
 */
@Composable
fun RowPopup(
    state: RowPopupUiState,
    onEvent: (AppPopupEvent) -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    onExit: () -> Unit = {},
    icon: (@Composable () -> Unit)? = null,
    widget: (@Composable () -> Unit)? = null,
    nowMillis: () -> Long = System::currentTimeMillis,
    loadShortcutIcon: (suspend (shortcutId: String, sizePx: Int) -> ImageBitmap?)? = null,
) {
    CenteredPopup(
        title = stringResource(R.string.apppopup_row_popup_title, state.content.shownName),
        environment = SheetEnvironment(thumbSide = state.thumbSide, fold = state.fold, notice = state.notice),
        onClose = { onEvent(AppPopupEvent.Close) },
        onEvent = onEvent,
        modifier = modifier,
        anchor = state.anchor,
        maxHeightFraction = PopupMetrics.ROW_POPUP_HEIGHT_FRACTION,
        visible = visible,
        onExit = onExit,
        footer = {
            PopupFooterAction(
                text = stringResource(R.string.apppopup_more_options),
                onClick = { onEvent(AppPopupEvent.MoreOptions) },
            )
        },
    ) { requestClose ->
        RowPopupContent(
            state = state,
            nowMillis = nowMillis(),
            onEvent = onEvent,
            onClose = requestClose,
            icon = icon,
            widget = widget,
            loadShortcutIcon = loadShortcutIcon,
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun RowPopupPreview() {
    DastLauncherTheme {
        RowPopup(
            state = samplePopupState().copy(anchor = PreviewAnchor),
            onEvent = {},
        )
    }
}

private val PreviewAnchor = RowAnchor(left = 0, top = 200, right = 1080, bottom = 360)
