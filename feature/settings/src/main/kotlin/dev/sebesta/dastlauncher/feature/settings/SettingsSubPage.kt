package dev.sebesta.dastlauncher.feature.settings

import android.graphics.drawable.Drawable
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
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
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothSheetState
import dev.sebesta.dastlauncher.feature.settings.backup.BackupRoute
import dev.sebesta.dastlauncher.feature.settings.modes.ModesRoute
import dev.sebesta.dastlauncher.feature.settings.ui.AboutSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.DastButtonSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.GesturesSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.GlanceSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.HomeSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.IconsSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.NotificationsSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.PrivacySettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.RailSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.SearchSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsHeader
import dev.sebesta.dastlauncher.feature.settings.ui.TextSettingsPage
import dev.sebesta.dastlauncher.feature.settings.ui.ThemeSettingsPage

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
    bluetooth: BluetoothSheetState,
) {
    val scroll = key(state.page) { rememberDastTopAppBarScroll() }
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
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
            title = stringResource(state.page.title),
            scroll = scroll,
            onBack = {
                if (backDispatcher != null) backDispatcher.onBackPressed() else onEvent(SettingsEvent.PageClosed)
            },
        )
        SettingsSubPageBody(
            state = state,
            onEvent = onEvent,
            onLoadIconPackPreview = onLoadIconPackPreview,
            clockStyle = clockStyle,
            clockTapAction = clockTapAction,
            dateTapAction = dateTapAction,
            bluetooth = bluetooth,
            modifier = Modifier.weight(1f),
        )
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
    bluetooth: BluetoothSheetState,
    modifier: Modifier = Modifier,
) {
    when (state.page) {
        SettingsPage.Icons -> IconsSettingsPage(state, onEvent, modifier, onLoadPreview = onLoadIconPackPreview)

        SettingsPage.Glance -> GlanceSettingsPage(
            state = state,
            onEvent = onEvent,
            clockStyle = clockStyle,
            clockTapAction = clockTapAction,
            dateTapAction = dateTapAction,
            bluetooth = bluetooth,
            modifier = modifier,
        )

        SettingsPage.Modes -> ModesRoute(highlight = state.highlight, modifier = modifier)

        SettingsPage.Backup -> BackupRoute(viewModel = hiltViewModel(), modifier = modifier)

        else -> SettingsRowsPage(state, onEvent, modifier)
    }
}

@Composable
private fun SettingsRowsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state.page) {
        SettingsPage.Theme -> ThemeSettingsPage(state, onEvent, modifier)
        SettingsPage.Text -> TextSettingsPage(state, onEvent, modifier)
        SettingsPage.Home -> HomeSettingsPage(state, onEvent, modifier)
        SettingsPage.Rail -> RailSettingsPage(state, onEvent, modifier)
        SettingsPage.DastButton -> DastButtonSettingsPage(state, onEvent, modifier)
        SettingsPage.Search -> SearchSettingsPage(state, onEvent, modifier)
        SettingsPage.Notifications -> NotificationsSettingsPage(state, onEvent, modifier)
        SettingsPage.Gestures -> GesturesSettingsPage(state, onEvent, modifier)
        SettingsPage.Privacy -> PrivacySettingsPage(state, onEvent, modifier)
        SettingsPage.About -> AboutSettingsPage(state, onEvent, modifier)
        else -> Unit
    }
}
