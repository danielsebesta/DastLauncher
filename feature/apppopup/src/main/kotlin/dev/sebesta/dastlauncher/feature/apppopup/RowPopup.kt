package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.ui.PopupNoticeHost
import dev.sebesta.dastlauncher.feature.apppopup.ui.PopupScrim
import dev.sebesta.dastlauncher.feature.apppopup.ui.RowPopupCard
import dev.sebesta.dastlauncher.feature.apppopup.ui.RowPopupLayout
import dev.sebesta.dastlauncher.feature.apppopup.ui.rememberPopupReveal
import dev.sebesta.dastlauncher.feature.apppopup.ui.samplePopupState

/**
 * The popup that grows out of an app row when the row is swiped toward the thumb edge.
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
    icon: (@Composable () -> Unit)? = null,
    widget: (@Composable () -> Unit)? = null,
    nowMillis: () -> Long = System::currentTimeMillis,
    loadShortcutIcon: (suspend (shortcutId: String, sizePx: Int) -> ImageBitmap?)? = null,
) {
    ExpressiveMotion {
        val reveal = rememberPopupReveal(onClose = { onEvent(AppPopupEvent.Close) })
        Box(
            modifier
                .fillMaxSize()
                .onPreviewKeyEvent { event ->
                    val escape = event.key == Key.Escape && event.type == KeyEventType.KeyUp
                    if (escape) reveal.close()
                    escape
                },
        ) {
            PopupScrim(alpha = { reveal.progress }, onDismiss = reveal::close)
            RowPopupLayout(
                anchor = state.anchor,
                thumbSide = state.thumbSide,
                fold = state.fold,
                reveal = { reveal.growth },
                alpha = { reveal.opacity },
            ) {
                RowPopupCard(
                    state = state,
                    nowMillis = nowMillis(),
                    onEvent = onEvent,
                    onClose = reveal::close,
                    icon = icon,
                    widget = widget,
                    loadShortcutIcon = loadShortcutIcon,
                )
            }
            PopupNoticeHost(
                notice = state.notice,
                onEvent = onEvent,
                modifier = Modifier.align(Alignment.BottomCenter).safeDrawingPadding().padding(Spacing.Large),
            )
        }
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
