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
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

/**
 * Home with search on top of it. Search is an overlay, not a destination: home stays composed underneath so Back and
 * the Home button return to it as it was (gestures spec rules 13 and 15). Only overlays register back callbacks; the
 * home root does not.
 *
 * @param home shows home; calling its first argument asks for search, and its second says whether search is
 *   open, so home treats a Home press as one that closes an overlay rather than as the binding (rule 13).
 * @param search shows search; calling its argument closes it. It registers the Back callback itself.
 */
@Composable
internal fun HomeWithSearch(
    home: @Composable (onOpenSearch: () -> Unit, covered: Boolean, modifier: Modifier) -> Unit,
    search: @Composable (onClose: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    CloseOnHomeButton(enabled = searchOpen) { searchOpen = false }

    Box(modifier.fillMaxSize()) {
        // Screen readers must not wander into the home layers behind the search surface.
        home({ searchOpen = true }, searchOpen, if (searchOpen) Modifier.clearAndSetSemantics {} else Modifier)
        AnimatedVisibility(
            visible = searchOpen,
            enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
            exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()),
        ) {
            search { searchOpen = false }
        }
    }
}

/** Pressing Home while search is open closes it and runs no binding (gestures spec rule 13). */
@Composable
private fun CloseOnHomeButton(enabled: Boolean, onClose: () -> Unit) {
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
            search = { Text("Search") },
        )
    }
}
