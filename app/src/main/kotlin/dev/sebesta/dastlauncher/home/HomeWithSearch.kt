package dev.sebesta.dastlauncher.home

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.util.Consumer
import dev.sebesta.dastlauncher.HomeActivity
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

/**
 * Home with search on top of it. Search is an overlay, not a destination: home stays composed underneath so Back and
 * the Home button return to it as it was (gestures spec rules 13 and 15). Only overlays register back callbacks; the
 * home root does not.
 *
 * @param home shows home; calling its first argument asks for search, with the character a hardware key typed if
 *   there was one, and its second says whether search is open, so home treats a Home press as one that closes an
 *   overlay rather than as the binding (rule 13).
 * @param search shows search with the text it opens with; calling its argument closes it. It registers the Back
 *   callback itself.
 */
@Composable
internal fun HomeWithSearch(
    home: @Composable (onOpenSearch: (String) -> Unit, covered: Boolean, modifier: Modifier) -> Unit,
    search: @Composable (initialText: String, onClose: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var searchText by rememberSaveable { mutableStateOf("") }
    // A key pressed while search is still opening would otherwise be lost, so it joins the text it opens with (rule 2).
    val openSearch: (String) -> Unit = { text ->
        searchText = if (searchOpen) searchText + text else text
        searchOpen = true
    }
    CloseOnHomeButton(enabled = searchOpen) { searchOpen = false }
    OpenOnSearchKey(openSearch)

    Box(modifier.fillMaxSize()) {
        // Screen readers must not wander into the home layers behind the search surface.
        home(openSearch, searchOpen, if (searchOpen) Modifier.clearAndSetSemantics {} else Modifier)
        AnimatedVisibility(
            visible = searchOpen,
            enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
            exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()),
        ) {
            search(searchText) { searchOpen = false }
        }
    }
}

/** Search rule 1: on home, a printable key, the Search key or Ctrl+F opens search and the key keeps its character. */
@Composable
private fun OpenOnSearchKey(onKey: (String) -> Unit) {
    val activity = LocalActivity.current as? HomeActivity
    val currentOnKey by rememberUpdatedState(onKey)
    DisposableEffect(activity) {
        activity?.searchKeyListener = { text -> currentOnKey(text) }
        onDispose { activity?.searchKeyListener = null }
    }
}

/** Pressing Home while [enabled] runs [onClose] instead of home's binding (gestures spec rule 13). */
@Composable
internal fun CloseOnHomeButton(enabled: Boolean, onClose: () -> Unit) {
    val activity = LocalActivity.current as? ComponentActivity
    val currentOnClose by rememberUpdatedState(onClose)
    DisposableEffect(activity, enabled) {
        val listener = Consumer<Intent> { intent ->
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
            home = { _, _, modifier -> Text("Home", modifier) },
            search = { _, _ -> Text("Search") },
        )
    }
}
