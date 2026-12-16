package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.R

/**
 * The quick-action sheet (parity X5), the Dast Button's Quick actions action: a few routes, each an existing home
 * event.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CornerActionsSheet(onEvent: (HomeEvent) -> Unit, onDismiss: () -> Unit) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        properties = sheetPropertiesOverScreen(),
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = BottomSheetDefaults.ExpandedShape,
    ) {
        CornerActionsContent(onEvent = onEvent, onDismiss = onDismiss)
    }
}

/** Sheet body without the modal wrapper, for previews and goldens. */
@Composable
internal fun CornerActionsContent(
    onEvent: (HomeEvent) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    fun choose(event: HomeEvent) {
        onDismiss()
        onEvent(event)
    }
    // Scrolls when the rows outgrow a short window or a 200 % font, so the last action stays reachable.
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Text(
            text = stringResource(R.string.home_corner_actions),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
        SegmentedCardGroup {
            cornerActionRows(onChoose = ::choose)
        }
    }
}

private fun SegmentedCardGroupScope.cornerActionRows(onChoose: (HomeEvent) -> Unit) {
    cornerActionRow(R.string.home_action_search, Icons.Outlined.Search) {
        onChoose(HomeEvent.OpenSearchRequested)
    }
    cornerActionRow(R.string.home_action_open_app_list, Icons.Outlined.Apps) {
        onChoose(HomeEvent.OpenAppListRequested)
    }
    cornerActionRow(R.string.home_action_add_widget, Icons.Outlined.Widgets) {
        onChoose(HomeEvent.AddWidgetRequested)
    }
    cornerActionRow(R.string.home_settings_row, Icons.Outlined.Settings) {
        onChoose(HomeEvent.OpenSettingsRequested)
    }
}

private fun SegmentedCardGroupScope.cornerActionRow(
    titleRes: Int,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    item {
        SettingsNavigationRow(
            title = stringResource(titleRes),
            onClick = onClick,
            icon = rememberVectorPainter(icon),
            showChevron = false,
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun CornerActionsContentPreview() {
    DastLauncherTheme {
        CornerActionsContent(onEvent = {}, onDismiss = {})
    }
}
