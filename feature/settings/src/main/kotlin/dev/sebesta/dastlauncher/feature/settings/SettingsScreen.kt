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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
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
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothSheetState
import dev.sebesta.dastlauncher.feature.settings.preview.PreviewSettingsConditions
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import dev.sebesta.dastlauncher.feature.settings.ui.LocalSettingHighlight
import dev.sebesta.dastlauncher.feature.settings.ui.SettingHighlight
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsHeader
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsRootList

@Composable
internal fun SettingsScreen(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    onLoadIconPackPreview: (suspend (String) -> Drawable?)? = null,
    clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
    clockTapAction: GlanceTapAction = GlanceTapAction.ClockDefault,
    dateTapAction: GlanceTapAction = GlanceTapAction.DateDefault,
    bluetooth: BluetoothSheetState = BluetoothSheetState(),
) {
    val reducedMotion = DastTheme.reducedMotion
    val backPreview = rememberBackPreview()
    BackPreviewHandler(backPreview, enabled = state.page != SettingsPage.Root) { onEvent(SettingsEvent.PageClosed) }
    LaunchedEffect(state.page) { backPreview.reset() }
    val highlight = SettingHighlight(state.highlight) { onEvent(SettingsEvent.HighlightShown) }
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val rootList = rememberLazyListState()
    CompositionLocalProvider(LocalSettingHighlight provides highlight) {
        Surface(modifier = modifier.fillMaxSize()) {
            AnimatedStateContent(
                state = state,
                key = { it.page },
                transitionSpec = { fadeIn(effects) togetherWith fadeOut(effects) },
                label = "settings page",
            ) { page, pageState ->
                if (page == SettingsPage.Root) {
                    SettingsRootScaffold(state = pageState, onEvent = onEvent, list = rootList)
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
                        bluetooth = bluetooth,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsRootScaffold(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    list: LazyListState,
) {
    val scroll = rememberDastTopAppBarScroll()
    Column(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            )
            .nestedScroll(scroll.nestedScrollConnection),
    ) {
        SettingsHeader(title = stringResource(SettingsPage.Root.title), scroll = scroll)
        SettingsRootList(state, onEvent, Modifier.weight(1f), list)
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
private fun SettingsScreenThemePreview() {
    SettingsPreviewTheme { SettingsScreen(state = SettingsPreviewData.theme, onEvent = {}) }
}

@PreviewSettingsConditions
@Composable
private fun SettingsScreenIconsPreview() {
    SettingsPreviewTheme {
        SettingsScreen(state = SettingsPreviewData.icons, onEvent = {})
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
