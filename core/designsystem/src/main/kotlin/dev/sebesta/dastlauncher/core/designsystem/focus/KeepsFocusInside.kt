package dev.sebesta.dastlauncher.core.designsystem.focus

import androidx.compose.foundation.focusGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester

@Composable
fun Modifier.keepsFocusInside(): Modifier {
    val group = remember { FocusRequester() }
    return focusRequester(group)
        .focusProperties {
            onExit = {
                when (requestedFocusDirection) {
                    FocusDirection.Next -> group.requestFocus(FocusDirection.Enter)

                    FocusDirection.Previous,
                    FocusDirection.Up,
                    FocusDirection.Down,
                    FocusDirection.Left,
                    FocusDirection.Right,
                    -> cancelFocusChange()
                }
            }
        }
        .focusGroup()
}
