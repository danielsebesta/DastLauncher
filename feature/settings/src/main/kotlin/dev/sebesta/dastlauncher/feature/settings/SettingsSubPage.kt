package dev.sebesta.dastlauncher.feature.settings

import android.graphics.drawable.Drawable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.sebesta.dastlauncher.core.designsystem.component.rememberDastTopAppBarScroll
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.settings.backup.BackupRoute
import dev.sebesta.dastlauncher.feature.settings.modes.ModesRoute
import dev.sebesta.dastlauncher.feature.settings.ui.AboutSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.AppearanceSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.GesturesSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.HomeSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.IconPackPickerPage
import dev.sebesta.dastlauncher.feature.settings.ui.NotificationsSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.PrivacySettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.SearchSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsHeader
import dev.sebesta.dastlauncher.feature.settings.ui.ThemePresetsPage
import dev.sebesta.dastlauncher.feature.settings.ui.ThemeRevealHost

/**
 * One settings section under the page header, with the calm predictive-back shrink applied to the whole column.
 */
@Composable
internal fun SettingsSubPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    backProgress: () -> Float,
    reducedMotion: Boolean,
    onLoadIconPackPreview: (suspend (String) -> Drawable?)?,
    clockStyle: GlanceClockStyle,
    clockTapAction: GlanceTapAction,
    dateTapAction: GlanceTapAction,
) {
    ThemeRevealHost(
        request = if (state.page == SettingsPage.Themes) state.themeReveal else null,
        onFinish = { onEvent(SettingsEvent.ThemeRevealFinished) },
        modifier = Modifier.fillMaxSize(),
    ) {
        // Each page starts with nothing under its bar: the scroll state is the page's own.
        val scroll = key(state.page) { rememberDastTopAppBarScroll() }
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                )
                .nestedScroll(scroll.nestedScrollConnection)
                .graphicsLayer {
                    val progress = backProgress()
                    val scale = settingsBackScale(progress, reducedMotion)
                    scaleX = scale
                    scaleY = scale
                    alpha = settingsBackAlpha(progress, reducedMotion)
                },
        ) {
            SettingsHeader(
                title = stringResource(state.page.title()),
                scroll = scroll,
                onBack = { onEvent(SettingsEvent.PageClosed) },
            )
            SettingsSubPageBody(
                state = state,
                onEvent = onEvent,
                onLoadIconPackPreview = onLoadIconPackPreview,
                clockStyle = clockStyle,
                clockTapAction = clockTapAction,
                dateTapAction = dateTapAction,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SettingsSubPageBody(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    onLoadIconPackPreview: (suspend (String) -> Drawable?)?,
    clockStyle: GlanceClockStyle,
    clockTapAction: GlanceTapAction,
    dateTapAction: GlanceTapAction,
    modifier: Modifier = Modifier,
) {
    when (state.page) {
        SettingsPage.Root -> Unit

        SettingsPage.Appearance -> AppearanceSettingsPage(state, onEvent, modifier)

        SettingsPage.Themes -> ThemePresetsPage(state, onEvent, modifier)

        SettingsPage.IconPacks -> IconPackPickerPage(
            state = state,
            onEvent = onEvent,
            modifier = modifier,
            onLoadPreview = onLoadIconPackPreview,
        )

        SettingsPage.Home -> HomeSettingsPage(
            state,
            onEvent,
            modifier,
            clockStyle,
            clockTapAction,
            dateTapAction,
        )

        // Like Backup, Modes owns its view model behind a route; the search highlight rides along so a
        // result plates its row on the page it opened.
        SettingsPage.Modes -> ModesRoute(highlight = state.highlight, modifier = modifier)

        SettingsPage.Search -> SearchSettingsPage(state, onEvent, modifier)

        SettingsPage.Notifications -> NotificationsSettingsPage(state, onEvent, modifier)

        SettingsPage.Gestures -> GesturesSettingsPage(state, onEvent, modifier)

        SettingsPage.Privacy -> PrivacySettingsPage(state, onEvent, modifier)

        SettingsPage.Backup -> BackupRoute(viewModel = hiltViewModel(), modifier = modifier)

        SettingsPage.About -> AboutSettingsPage(state, onEvent, modifier)
    }
}
