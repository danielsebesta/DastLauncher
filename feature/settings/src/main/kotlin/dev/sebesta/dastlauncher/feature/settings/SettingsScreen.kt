package dev.sebesta.dastlauncher.feature.settings

import android.graphics.drawable.Drawable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.rememberDastTopAppBarScroll
import dev.sebesta.dastlauncher.core.designsystem.motion.AnimatedStateContent
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.ui.back.BackPreviewHandler
import dev.sebesta.dastlauncher.core.ui.back.rememberBackPreview
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.settings.preview.PreviewSettingsConditions
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import dev.sebesta.dastlauncher.feature.settings.ui.LocalSettingHighlight
import dev.sebesta.dastlauncher.feature.settings.ui.SettingHighlight
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsHeader
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsRootList

/**
 * Settings on their own opaque surface, in the theme the user chose. Back on a page returns to the root, which is
 * where settings always open (settings spec rule 14). The backup page is the one branch that holds its own view
 * model, because its state machine and pickers are not part of the settings state this screen hoists.
 *
 * Sub-pages use a predictive back preview, so a back swipe previews a calm shrink and a cancelled one eases back;
 * reduced motion skips the preview and commits at once. Settings stay calm: no expressive spring.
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
    // Read only while the sub-page draws, so the gesture's frames do not recompose settings. A committed gesture
    // leaves its page shrunk while it fades out; the preview starts over for the page that comes next.
    val backPreview = rememberBackPreview()
    BackPreviewHandler(backPreview, enabled = state.page != SettingsPage.Root) { onEvent(SettingsEvent.PageClosed) }
    LaunchedEffect(state.page) { backPreview.reset() }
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
                        backProgress = rememberPageBackProgress(backPreview, leaving = page != state.page),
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
    val scroll = rememberDastTopAppBarScroll()
    Column(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            )
            .nestedScroll(scroll.nestedScrollConnection),
    ) {
        SettingsHeader(title = stringResource(SettingsPage.Root.title()), scroll = scroll)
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
