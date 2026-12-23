package dev.sebesta.dastlauncher.core.designsystem.input

import android.view.KeyEvent
import android.view.View
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.findViewTreeOnBackPressedDispatcherOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalView

internal class EscapeGoesBack {
    var window: OnBackPressedDispatcher? = null

    fun goBack() {
        window?.onBackPressed()
    }
}

internal fun Modifier.escapeGoesBack(escape: EscapeGoesBack): Modifier = onPreviewKeyEvent { event ->
    if (event.key != Key.Escape) return@onPreviewKeyEvent false
    if (event.type == KeyEventType.KeyUp) escape.goBack()
    true
}

@Composable
internal fun EscapeWithoutFocusGoesBack(escape: EscapeGoesBack) {
    val view = LocalView.current
    val currentEscape by rememberUpdatedState(escape)
    DisposableEffect(view) {
        val listener = View.OnUnhandledKeyEventListener { _, event ->
            if (event.keyCode != KeyEvent.KEYCODE_ESCAPE) return@OnUnhandledKeyEventListener false
            if (event.action == KeyEvent.ACTION_UP) currentEscape.goBack()
            true
        }
        view.addOnUnhandledKeyEventListener(listener)
        onDispose { view.removeOnUnhandledKeyEventListener(listener) }
    }
    DisposableEffect(view, escape) {
        escape.window = view.findViewTreeOnBackPressedDispatcherOwner()?.onBackPressedDispatcher
        onDispose { escape.window = null }
    }
}
