package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState

/**
 * The Dast Button's chooser over home (parity L7, X5), opened by a long-press: every action a tap can run, the one in
 * use marked, and a route to Settings for the rest. A pick is written at once and closes the sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DastButtonChooserSheet(state: DastButtonState, onEvent: (HomeEvent) -> Unit) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        onDismissRequest = { onEvent(HomeEvent.DastButtonChooserDismissed) },
        sheetState = sheetState,
        shape = BottomSheetDefaults.ExpandedShape,
    ) {
        DastButtonChooserContent(state = state, onEvent = onEvent)
    }
}

/** Sheet body without the modal wrapper, for previews and goldens. */
@Composable
internal fun DastButtonChooserContent(
    state: DastButtonState,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium)
            .verticalScroll(rememberScrollState())
            .testTag(HomeTestTags.DAST_CHOOSER),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Text(
            text = stringResource(R.string.home_dast_chooser_title),
            style = MaterialTheme.typography.titleMedium,
        )
        SegmentedCardGroup {
            chooserRows(state, onEvent)
        }
        // The full picker, with every app and the shortcut of any app, is on the Home page in Settings.
        SegmentedCardGroup {
            item {
                SettingsNavigationRow(
                    title = stringResource(R.string.home_dast_chooser_more),
                    onClick = {
                        onEvent(HomeEvent.DastButtonChooserDismissed)
                        onEvent(HomeEvent.OpenSettingsRequested)
                    },
                    icon = rememberVectorPainter(Icons.Outlined.Settings),
                )
            }
        }
    }
}

private fun SegmentedCardGroupScope.chooserRows(state: DastButtonState, onEvent: (HomeEvent) -> Unit) {
    state.choices.forEach { action ->
        item {
            SettingsNavigationRow(
                title = action.label(torchOn = state.torchOn, app = state.appOf(action)),
                summary = stringResource(R.string.home_dast_chooser_current).takeIf { action == state.tap },
                onClick = { onEvent(HomeEvent.DastButtonTapChosen(action)) },
                icon = rememberVectorPainter(action.icon(state.torchOn)),
                showChevron = false,
            )
        }
    }
}

/** The installed app a chooser row names; only an app or a shortcut row names one. */
private fun DastButtonState.appOf(action: DastButtonAction): AppEntry? = when (action) {
    tap -> tapApp
    swipeUp -> swipeApp
    else -> null
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun DastButtonChooserContentPreview() {
    DastLauncherTheme {
        DastButtonChooserContent(state = DastButtonState(), onEvent = {})
    }
}
