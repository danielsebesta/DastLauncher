package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import kotlinx.coroutines.flow.dropWhile
import kotlinx.coroutines.flow.first

@Stable
internal class PopupFocusReturn {
    val row = FocusRequester()
    var waits by mutableStateOf(false)
}

@Composable
internal fun rememberPopupFocusReturn(popupOpen: () -> Boolean): PopupFocusReturn {
    val focusReturn = remember { PopupFocusReturn() }
    val inputMode = LocalInputModeManager.current
    val currentPopupOpen by rememberUpdatedState(popupOpen)
    if (focusReturn.waits) {
        LaunchedEffect(focusReturn) {
            snapshotFlow { currentPopupOpen() }.dropWhile { open -> !open }.first { open -> !open }
            if (inputMode.inputMode == InputMode.Keyboard) focusReturn.row.requestFocus()
            focusReturn.waits = false
        }
    }
    return focusReturn
}
