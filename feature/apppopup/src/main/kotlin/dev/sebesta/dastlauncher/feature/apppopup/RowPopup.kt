package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.ui.CenteredPopup
import dev.sebesta.dastlauncher.feature.apppopup.ui.ComesFromRow
import dev.sebesta.dastlauncher.feature.apppopup.ui.PopupFooterAction
import dev.sebesta.dastlauncher.feature.apppopup.ui.RowPopupContent
import dev.sebesta.dastlauncher.feature.apppopup.ui.SheetEnvironment
import dev.sebesta.dastlauncher.feature.apppopup.ui.samplePopupState

@Composable
fun RowPopup(
    state: RowPopupUiState,
    onEvent: (AppPopupEvent) -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    onExit: () -> Unit = {},
    icon: (@Composable () -> Unit)? = null,
    widget: (@Composable () -> Unit)? = null,
    rowIcon: () -> Rect? = { null },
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
        dims = state.overCard,
        maxHeightFraction = PopupMetrics.ROW_POPUP_HEIGHT_FRACTION,
        visible = visible,
        onExit = onExit,
        staysUntilExit = true,
        footer = {
            PopupFooterAction(
                text = stringResource(R.string.apppopup_more_options),
                onClick = { onEvent(AppPopupEvent.MoreOptions) },
            )
        },
    ) { reveal ->
        RowPopupContent(
            state = state,
            nowMillis = nowMillis(),
            onEvent = onEvent,
            onClose = reveal::close,
            header = { header -> ComesFromRow(rowIcon, settled = { reveal.settled }) { header() } },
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
