package dev.sebesta.dastlauncher.home

import android.content.Intent
import android.os.Build
import android.view.Window
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.HomeActivity
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import androidx.core.util.Consumer as IntentConsumer
import java.util.function.Consumer as BlurStateConsumer

/**
 * Home with search on top of it. Search is an overlay, not a destination: home stays composed underneath so Back and
 * the Home button return to it as it was (gestures spec rules 13 and 15). Only overlays register back callbacks; the
 * home root does not.
 *
 * @param home shows home; calling its first argument asks for search, with the character a hardware key typed if
 *   there was one, and its second says whether search is open, so home treats a Home press as one that closes an
 *   overlay rather than as the binding (rule 13).
 * @param search shows search with its opening text, blur availability and draw-phase overlay progress; its close
 *   callback closes it. Search registers the Back callback itself.
 */
@Composable
internal fun HomeWithSearch(
    home: @Composable (onOpenSearch: (String) -> Unit, covered: Boolean, modifier: Modifier) -> Unit,
    search: @Composable (
        initialText: String,
        onClose: () -> Unit,
        blurred: Boolean,
        scrimProgress: () -> Float,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    // Not saveable: the opening text is typed text, and rule 66 keeps it in memory only.
    var searchText by remember { mutableStateOf("") }
    var crossWindowBlurEnabled by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = LocalActivity.current
    val window = activity?.window
    val windowManager = remember(context) { context.getSystemService(WindowManager::class.java) }
    val blurRadiusPx = with(LocalDensity.current) { Sizes.SearchBackgroundBlurRadius.toPx().roundToInt() }
    // A key pressed while search is still opening would otherwise be lost, so it joins the text it opens with (rule 2).
    val openSearch: (String) -> Unit = { text ->
        searchText = if (searchOpen) searchText + text else text
        searchOpen = true
    }
    CloseOnHomeButton(enabled = searchOpen) { searchOpen = false }
    OpenOnSearchKey(openSearch)

    val blurAvailable = rememberBlurAvailable(window, windowManager)
    LaunchedEffect(searchOpen, blurAvailable, blurRadiusPx) {
        if (window == null) return@LaunchedEffect
        if (searchOpen) {
            crossWindowBlurEnabled = blurAvailable
            window.setSearchBlur(if (blurAvailable) blurRadiusPx else 0)
        } else if (crossWindowBlurEnabled) {
            // Keep the blur through the exit fade, then drop it; reopening cancels the wait.
            delay(BLUR_EXIT_MILLIS)
            crossWindowBlurEnabled = false
            window.setSearchBlur(0)
        }
    }

    val transition = updateTransition(targetState = searchOpen, label = "search overlay")
    val overlayProgress = transition.animateFloat(
        transitionSpec = { MaterialTheme.motionScheme.defaultEffectsSpec() },
        label = "search overlay progress",
    ) { open -> if (open) 1f else 0f }

    Box(modifier.fillMaxSize()) {
        // Screen readers must not wander into the home layers behind the search surface.
        home(
            openSearch,
            searchOpen,
            (if (searchOpen) Modifier.clearAndSetSemantics {} else Modifier).graphicsLayer {
                alpha = 1f - overlayProgress.value
            },
        )
        AnimatedVisibility(
            visible = searchOpen,
            enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
            exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()),
        ) {
            search(searchText, { searchOpen = false }, crossWindowBlurEnabled) { overlayProgress.value }
        }
    }
}

/**
 * Whether the window can blur behind search. The listener lives as long as the window does, not as long as search is
 * open: keying it on the open flag dropped the blur (and jumped the scrim alpha) at the start of the exit fade.
 */
@Composable
private fun rememberBlurAvailable(window: Window?, windowManager: WindowManager?): Boolean {
    var available by remember { mutableStateOf(false) }
    DisposableEffect(window, windowManager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || window == null || windowManager == null) {
            available = false
            onDispose { }
        } else {
            val listener = BlurStateConsumer<Boolean> { enabled -> available = enabled }
            windowManager.addCrossWindowBlurEnabledListener(listener)
            onDispose {
                windowManager.removeCrossWindowBlurEnabledListener(listener)
                window.setSearchBlur(0)
            }
        }
    }
    return available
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
            home = { _, _, modifier -> Text("Home", modifier) },
            search = { _, _, _, _ -> Text("Search") },
        )
    }
}

/**
 * Blurs behind the window on Android S and later, where the effect exists at all: on earlier releases the call is
 * absent from the platform, so it must not run there even though the listener is only wired from S onwards.
 */
private fun Window.setSearchBlur(radius: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) setBackgroundBlurRadius(radius)
}

/** How long the background blur outlives closing search, covering the exit fade. */
private const val BLUR_EXIT_MILLIS = 400L
