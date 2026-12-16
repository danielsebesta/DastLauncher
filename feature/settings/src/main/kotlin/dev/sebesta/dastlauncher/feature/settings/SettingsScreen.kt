package dev.sebesta.dastlauncher.feature.settings

import android.graphics.drawable.Drawable
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.AnimatedStateContent
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.settings.preview.PreviewSettingsConditions
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import dev.sebesta.dastlauncher.feature.settings.ui.LocalSettingHighlight
import dev.sebesta.dastlauncher.feature.settings.ui.SettingHighlight
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsHeader
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsRootList
import kotlinx.coroutines.CancellationException

/**
 * Settings on their own opaque surface, in the theme the user chose. Back on a page returns to the root, which is
 * where settings always open (settings spec rule 14). The backup page is the one branch that holds its own view
 * model, because its state machine and pickers are not part of the settings state this screen hoists.
 *
 * Sub-pages use [PredictiveBackHandler] so a back swipe previews a calm shrink; reduced motion skips the preview and
 * commits at once. Settings stay calm: no expressive spring.
 */
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    onLoadIconPackPreview: (suspend (String) -> Drawable?)? = null,
    clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
    clockTapAction: GlanceTapAction = GlanceTapAction.ClockDefault,
    dateTapAction: GlanceTapAction = GlanceTapAction.DateDefault,
) {
    val reducedMotion = DastTheme.reducedMotion
    var backProgress by remember { mutableFloatStateOf(0f) }
    PredictiveBackHandler(enabled = state.page != SettingsPage.Root) { progress ->
        try {
            progress.collect { event ->
                backProgress = if (reducedMotion) 0f else event.progress
            }
            onEvent(SettingsEvent.PageClosed)
        } catch (cancelled: CancellationException) {
            backProgress = 0f
            throw cancelled
        } finally {
            backProgress = 0f
        }
    }
    val highlight = SettingHighlight(state.highlight) { onEvent(SettingsEvent.HighlightShown) }
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    CompositionLocalProvider(LocalSettingHighlight provides highlight) {
        Surface(modifier = modifier.fillMaxSize()) {
            AnimatedStateContent(
                state = state,
                key = { it.page },
                transitionSpec = { fadeIn(effects) togetherWith fadeOut(effects) },
                label = "settings page",
            ) { page, pageState ->
                if (page == SettingsPage.Root) {
                    SettingsRootScaffold(state = pageState, onEvent = onEvent)
                } else {
                    SettingsSubPage(
                        state = pageState,
                        onEvent = onEvent,
                        backProgress = backProgress,
                        reducedMotion = reducedMotion,
                        onLoadIconPackPreview = onLoadIconPackPreview,
                        clockStyle = clockStyle,
                        clockTapAction = clockTapAction,
                        dateTapAction = dateTapAction,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsRootScaffold(state: SettingsUiState, onEvent: (SettingsEvent) -> Unit) {
    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        SettingsHeader(title = stringResource(SettingsPage.Root.title()))
        SettingsRootList(state, onEvent, Modifier.weight(1f))
    }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenRootPreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.root, onEvent = {}) }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenSearchResultsPreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.searchResults, onEvent = {}) }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenAppearancePreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.appearance, onEvent = {}) }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenIconPacksPreview() {
    SettingsPreviewTheme {
        SettingsScreen(state = SettingsPreviewData.iconPacks, onEvent = {})
    }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenHomePreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.home, onEvent = {}) }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenSearchPreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.search, onEvent = {}) }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenAboutPreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.about, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SettingsScreenGesturesPreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.gestures, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SettingsScreenLoadingPreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsUiState(), onEvent = {}) }
}
