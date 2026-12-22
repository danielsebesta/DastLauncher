package dev.sebesta.dastlauncher.feature.settings.whatsnew

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay

private const val CHECK_MILLIS = 250L
private const val CALM_CHECKS = 4

@Composable
fun WhatsNewAfterUpdate(
    isHomeCalm: () -> Boolean,
    whileShown: @Composable (close: () -> Unit) -> Unit,
) {
    var wasCalm by rememberSaveable { mutableStateOf(false) }
    if (wasCalm) UnreadNotes(whileShown) else FirstCalmMoment(isHomeCalm) { wasCalm = true }
}

@Composable
private fun UnreadNotes(
    whileShown: @Composable (close: () -> Unit) -> Unit,
    model: WhatsNewViewModel = hiltViewModel(),
) {
    val state by model.state.collectAsStateWithLifecycle()
    LaunchedEffect(model) { model.showAfterUpdate() }
    state?.let {
        whileShown(model::close)
        WhatsNewSheet(it, onClose = model::close)
    }
}

@Composable
private fun FirstCalmMoment(isHomeCalm: () -> Boolean, onCalm: () -> Unit) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val window = LocalWindowInfo.current
    val currentIsHomeCalm by rememberUpdatedState(isHomeCalm)
    val currentOnCalm by rememberUpdatedState(onCalm)
    LaunchedEffect(lifecycle, window) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var calm = 0
            while (calm < CALM_CHECKS) {
                delay(CHECK_MILLIS)
                calm = if (window.isWindowFocused && currentIsHomeCalm()) calm + 1 else 0
            }
            currentOnCalm()
        }
    }
}
