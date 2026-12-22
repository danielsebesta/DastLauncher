package dev.sebesta.dastlauncher.home

import android.content.Intent
import android.os.Build
import android.view.Window
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.HomeActivity
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.ui.power.ScreenOffEffect
import dev.sebesta.dastlauncher.core.ui.search.SearchReveal
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import androidx.core.util.Consumer as IntentConsumer
import java.util.function.Consumer as BlurStateConsumer

@Composable
internal fun HomeWithSearch(
    home: @Composable (
        onOpenSearch: (String) -> Unit,
        covered: Boolean,
        reveal: SearchReveal,
        modifier: Modifier,
    ) -> Unit,
    search: @Composable (
        initialText: String,
        onClose: (quietly: Boolean) -> Unit,
        blurred: Boolean,
        scrimProgress: () -> Float,
        peeking: Boolean,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var closingQuietly by remember { mutableStateOf(false) }
    val openSearch: (String) -> Unit = { text ->
        searchText = if (searchOpen) searchText + text else text
        closingQuietly = false
        searchOpen = true
    }
    val closeSearch: (Boolean) -> Unit = { quietly ->
        closingQuietly = quietly
        searchOpen = false
    }
    CloseOnHomeButton(enabled = searchOpen) { closeSearch(false) }
    ScreenOffEffect { if (searchOpen) closeSearch(true) }
    OpenOnSearchKey(openSearch)
    val crossWindowBlurEnabled = rememberSearchBlur(searchOpen) { closingQuietly }
    val reveal = remember { SearchReveal() }
    val overlay = rememberSearchOverlay(searchOpen, reveal) { closingQuietly }
    val density = LocalDensity.current
    val homeLift = with(density) { Sizes.SearchRevealHomeLift.toPx() }
    val searchRise = with(density) { Sizes.SearchRevealRise.toPx() }
    val overlayShown by remember(overlay) { derivedStateOf { overlay.value > 0f } }

    Box(modifier.fillMaxSize()) {
        home(
            openSearch,
            searchOpen,
            reveal,
            (if (searchOpen) Modifier.clearAndSetSemantics {} else Modifier).graphicsLayer {
                val progress = overlay.value
                compositingStrategy = CompositingStrategy.ModulateAlpha
                alpha = (1f - progress).coerceIn(0f, 1f)
                translationY = -homeLift * progress
                val scale = 1f - HOME_SHRINK * progress
                scaleX = scale
                scaleY = scale
            },
        )
        if (searchOpen || overlayShown) {
            Box(Modifier.graphicsLayer { translationY = searchRise * (1f - overlay.value) }) {
                search(searchText, closeSearch, crossWindowBlurEnabled, { overlay.value }, reveal.dragging)
            }
        }
    }
}

@Composable
private fun rememberSearchOverlay(
    searchOpen: Boolean,
    reveal: SearchReveal,
    closingQuietly: () -> Boolean,
): State<Float> {
    val overlay = remember { Animatable(if (searchOpen) 1f else 0f) }
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val currentClosingQuietly by rememberUpdatedState(closingQuietly)
    LaunchedEffect(reveal) {
        snapshotFlow { reveal.dragging to reveal.progress }.collect { (dragging, progress) ->
            if (dragging) overlay.snapTo(progress)
        }
    }
    LaunchedEffect(searchOpen, reveal.dragging, spec) {
        if (reveal.dragging) return@LaunchedEffect
        val target = if (searchOpen) 1f else 0f
        if (!searchOpen && currentClosingQuietly()) overlay.snapTo(target) else overlay.animateTo(target, spec)
    }
    return overlay.asState()
}

@Composable
private fun rememberSearchBlur(searchOpen: Boolean, closingQuietly: () -> Boolean): Boolean {
    val currentClosingQuietly by rememberUpdatedState(closingQuietly)
    var crossWindowBlurEnabled by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val window = LocalActivity.current?.window
    val windowManager = remember(context) { context.getSystemService(WindowManager::class.java) }
    val blurRadiusPx = with(LocalDensity.current) { Sizes.SearchBackgroundBlurRadius.toPx().roundToInt() }
    val blurAvailable = rememberBlurAvailable(window, windowManager)
    LaunchedEffect(searchOpen, blurAvailable, blurRadiusPx) {
        if (window == null) return@LaunchedEffect
        if (searchOpen) {
            crossWindowBlurEnabled = blurAvailable
            window.setSearchBlur(if (blurAvailable) blurRadiusPx else 0)
        } else if (crossWindowBlurEnabled) {
            if (!currentClosingQuietly()) delay(BLUR_EXIT_MILLIS)
            crossWindowBlurEnabled = false
            window.setSearchBlur(0)
        }
    }
    return crossWindowBlurEnabled
}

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
            home = { _, _, _, modifier -> Text("Home", modifier) },
            search = { _, _, _, _, _ -> Text("Search") },
        )
    }
}

private fun Window.setSearchBlur(radius: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) setBackgroundBlurRadius(radius)
}

private const val BLUR_EXIT_MILLIS = 400L

private const val HOME_SHRINK = 0.04f
