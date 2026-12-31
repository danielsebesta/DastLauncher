package dev.sebesta.dastlauncher.home

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.HomeActivity
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.ui.input.currentLauncherKeyHost
import dev.sebesta.dastlauncher.core.ui.input.sendsSectionKeys
import dev.sebesta.dastlauncher.core.ui.power.ScreenOffEffect
import dev.sebesta.dastlauncher.feature.home.HomeSearchTransition
import androidx.core.util.Consumer as IntentConsumer

@Composable
internal fun HomeWithSearch(
    home: @Composable (
        onOpenSearch: (String) -> Unit,
        covered: Boolean,
        modifier: Modifier,
        searchTransition: HomeSearchTransition,
    ) -> Unit,
    search: @Composable (
        initialText: String,
        onClose: (quietly: Boolean) -> Unit,
        openProgress: () -> Float,
        keyboardEnabled: Boolean,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchOpen by rememberSaveable(saver = searchOpenSaver()) { mutableStateOf(false) }
    val reducedMotion = DastTheme.reducedMotion
    val transition = rememberSearchTransition(searchOpen)
    SideEffect { searchOpen = transition.committed }
    var searchText by remember { mutableStateOf("") }
    val openSearch: (String) -> Unit = { text ->
        val fromDrag = transition.consumeDragCommit()
        val typingOn = !fromDrag && transition.mounted && transition.committed && !transition.dragging
        searchText = if (typingOn) searchText + text else text
        when {
            !transition.mounted || (!transition.committed && !transition.dragging) -> transition.open(reducedMotion)
            transition.dragging -> transition.release(commit = true, reducedMotion = reducedMotion)
        }
    }
    val closeSearch: (Boolean) -> Unit = { quietly ->
        searchText = ""
        if (quietly) transition.closeImmediately() else transition.close(reducedMotion)
    }
    CloseOnHomeButton(enabled = transition.mounted) { closeSearch(false) }
    ScreenOffEffect { if (transition.mounted) closeSearch(true) }
    OpenOnSearchKey(openSearch)

    Box(modifier.fillMaxSize().sendsSectionKeys(currentLauncherKeyHost())) {
        home(
            openSearch,
            transition.mounted,
            if (transition.mounted) Modifier.clearAndSetSemantics {} else Modifier,
            transition,
        )
        if (transition.mounted) {
            search(searchText, closeSearch, { transition.progress.floatValue }, transition.keyboardEnabled)
        }
    }
}

@Composable
private fun rememberSearchTransition(restoredOpen: Boolean): HomeSearchTransition {
    val scope = rememberCoroutineScope()
    return remember(scope) {
        HomeSearchTransition(scope).also { if (restoredOpen) it.open(reducedMotion = true) }
    }
}

@Composable
private fun OpenOnSearchKey(onKey: (String) -> Unit) {
    val activity = LocalActivity.current as? HomeActivity
    val currentOnKey by rememberUpdatedState(onKey)
    DisposableEffect(activity) {
        activity?.searchKeyListener = { text -> currentOnKey(text) }
        onDispose { activity?.searchKeyListener = null }
    }
}

@Composable
internal fun CloseOnHomeButton(enabled: Boolean, onClose: () -> Unit) {
    val activity = LocalActivity.current as? ComponentActivity
    val currentOnClose by rememberUpdatedState(onClose)
    DisposableEffect(activity, enabled) {
        val listener = IntentConsumer<Intent> { intent ->
            if (intent.hasCategory(Intent.CATEGORY_HOME)) currentOnClose()
        }
        if (enabled) activity?.addOnNewIntentListener(listener)
        onDispose { activity?.removeOnNewIntentListener(listener) }
    }
}

@Preview
@Composable
private fun HomeWithSearchPreview() {
    DastLauncherTheme {
        HomeWithSearch(
            home = { _, _, modifier, _ -> Text("Home", modifier) },
            search = { _, _, _, _ -> Text("Search") },
        )
    }
}
