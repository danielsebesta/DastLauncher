package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarOverlay
import dev.sebesta.dastlauncher.core.designsystem.systembars.registerSystemBarOverlay
import dev.sebesta.dastlauncher.feature.apppopup.R

/**
 * The standard scrim. It takes every touch away from home, and a tap or the start of a drag on it closes the popup,
 * so scrolling home never moves the list under an open popup. It has no semantics: the header's close button is the
 * accessible way out.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PopupScrim(
    alpha: () -> Float,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentDismiss by rememberUpdatedState(onDismiss)
    val closeLabel = stringResource(R.string.apppopup_close)
    val color = BottomSheetDefaults.ScrimColor
    // The scrim lies over both bars too: their icons are chosen against it, not against the theme (second pass, bug 5).
    registerSystemBarOverlay(SystemBarOverlay.scrim(color))
    Box(
        modifier
            .fillMaxSize()
            .focusProperties { canFocus = false }
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(closeLabel) {
                        currentDismiss()
                        true
                    },
                )
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    awaitTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
                    currentDismiss()
                }
            }
            .drawBehind { drawRect(color = color, alpha = alpha().coerceIn(0f, 1f)) },
    )
}
