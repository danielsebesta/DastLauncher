package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Height
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LayersClear
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.widgets.R
import dev.sebesta.dastlauncher.feature.widgets.WidgetOptionsState
import dev.sebesta.dastlauncher.feature.widgets.WidgetsEvent

/**
 * Calm Material 3 modal bottom sheet opened by long-pressing a widget or triggering "Widget options".
 * The modal sheet is still experimental in Material 3, so the opt-in lives here, as in the home menus.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WidgetOptionsSheet(
    state: WidgetOptionsState,
    onEvent: (WidgetsEvent) -> Unit,
    onDismiss: () -> Unit,
) {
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
        WidgetOptionsContent(state = state, onEvent = onEvent)
    }
}

/** The sheet's rows without the modal wrapper, so previews and screenshot tests draw the same options. */
@Composable
internal fun WidgetOptionsContent(
    state: WidgetOptionsState,
    onEvent: (WidgetsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Text(
            text = state.label,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        // Three groups in the order the rows always had, so TalkBack users keep their way through the sheet: how the
        // widget looks and sits, where it goes, and Remove on its own, set apart from the routine actions.
        SegmentedCardGroup { layoutAndSettingsRows(state = state, onEvent = onEvent) }
        SegmentedCardGroup { placementRows(state = state, onEvent = onEvent) }
        SegmentedCardGroup {
            actionRow(
                titleRes = R.string.widgets_action_remove,
                icon = Icons.Outlined.DeleteOutline,
                onClick = { onEvent(WidgetsEvent.RemoveRequested) },
                destructive = true,
            )
        }
    }
}

private fun SegmentedCardGroupScope.layoutAndSettingsRows(
    state: WidgetOptionsState,
    onEvent: (WidgetsEvent) -> Unit,
) {
    if (state.canOpenSettings) {
        actionRow(
            titleRes = R.string.widgets_action_settings,
            icon = Icons.Outlined.Settings,
            onClick = { onEvent(WidgetsEvent.SettingsRequested) },
        )
    }
    if (!state.popup) toggleRows(state = state, onEvent = onEvent)
    if (state.canMove) {
        item {
            MoveWidgetRow(
                canMoveUp = state.canMoveUp,
                canMoveDown = state.canMoveDown,
                onMoveUp = { onEvent(WidgetsEvent.MoveUpRequested) },
                onMoveDown = { onEvent(WidgetsEvent.MoveDownRequested) },
            )
        }
    }
    if (state.canResize) {
        actionRow(
            titleRes = R.string.widgets_action_resize,
            icon = Icons.Outlined.Height,
            onClick = { onEvent(WidgetsEvent.ResizeRequested) },
        )
    } else {
        item { FixedHeightRow() }
    }
    if (state.canReconfigure) {
        actionRow(
            titleRes = R.string.widgets_action_reconfigure,
            icon = Icons.Outlined.Tune,
            onClick = { onEvent(WidgetsEvent.ReconfigureRequested) },
        )
    }
}

private fun SegmentedCardGroupScope.toggleRows(
    state: WidgetOptionsState,
    onEvent: (WidgetsEvent) -> Unit,
) {
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.widgets_action_replace_clock),
            summary = stringResource(R.string.widgets_action_replace_clock_summary),
            checked = state.replacesClock,
            onCheckedChange = { onEvent(WidgetsEvent.ReplacesClockChanged(it)) },
            icon = rememberVectorPainter(Icons.Outlined.Schedule),
        )
    }
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.widgets_action_fill_screen),
            summary = stringResource(R.string.widgets_action_fill_screen_summary),
            checked = state.fillsScreen,
            onCheckedChange = { onEvent(WidgetsEvent.FillsScreenChanged(it)) },
            icon = rememberVectorPainter(Icons.Outlined.OpenInFull),
        )
    }
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.widgets_action_full_width),
            summary = stringResource(R.string.widgets_action_full_width_summary),
            checked = state.fullWidth,
            onCheckedChange = { onEvent(WidgetsEvent.FullWidthChanged(it)) },
            icon = rememberVectorPainter(Icons.Outlined.AspectRatio),
        )
    }
}

private fun SegmentedCardGroupScope.placementRows(
    state: WidgetOptionsState,
    onEvent: (WidgetsEvent) -> Unit,
) {
    if (state.canAddToStack) {
        actionRow(
            titleRes = R.string.widgets_action_add_to_stack,
            icon = Icons.Outlined.Layers,
            onClick = { onEvent(WidgetsEvent.AddToStackRequested) },
        )
    }
    if (state.canRemoveFromStack) {
        actionRow(
            titleRes = R.string.widgets_action_remove_from_stack,
            icon = Icons.Outlined.LayersClear,
            onClick = { onEvent(WidgetsEvent.RemoveFromStackRequested) },
        )
    }
    if (!state.popup) {
        actionRow(
            titleRes = R.string.widgets_action_add_another,
            icon = Icons.Outlined.Add,
            onClick = { onEvent(WidgetsEvent.AddAnotherRequested) },
        )
    }
    actionRow(
        titleRes = R.string.widgets_action_replace,
        icon = Icons.Outlined.SwapHoriz,
        onClick = { onEvent(WidgetsEvent.ReplaceRequested) },
    )
}

private fun SegmentedCardGroupScope.actionRow(
    titleRes: Int,
    icon: ImageVector,
    onClick: () -> Unit,
    destructive: Boolean = false,
) {
    item {
        SettingsNavigationRow(
            title = stringResource(titleRes),
            onClick = onClick,
            icon = rememberVectorPainter(icon),
            showChevron = false,
            destructive = destructive,
        )
    }
}

@Composable
private fun MoveWidgetRow(
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { Icon(painter = rememberVectorPainter(Icons.Outlined.SwapVert), contentDescription = null) },
        trailingContent = {
            Row {
                IconButton(
                    onClick = onMoveUp,
                    enabled = canMoveUp,
                    modifier = Modifier.sizeIn(minWidth = Sizes.MinTouchTarget, minHeight = Sizes.MinTouchTarget),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowUpward,
                        contentDescription = stringResource(R.string.widgets_action_move_up),
                    )
                }
                IconButton(
                    onClick = onMoveDown,
                    enabled = canMoveDown,
                    modifier = Modifier.sizeIn(minWidth = Sizes.MinTouchTarget, minHeight = Sizes.MinTouchTarget),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowDownward,
                        contentDescription = stringResource(R.string.widgets_action_move_down),
                    )
                }
            }
        },
    ) {
        Text(text = stringResource(R.string.widgets_action_move))
    }
}

@Composable
private fun FixedHeightRow() {
    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            Icon(
                painter = rememberVectorPainter(Icons.Outlined.Height),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    ) {
        Text(
            text = stringResource(R.string.widgets_action_fixed_height),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun WidgetOptionsSheetPreview() {
    DastLauncherTheme {
        WidgetOptionsSheet(
            state = WidgetOptionsState(
                uuid = "preview",
                label = "Weather",
                canResize = true,
                canReconfigure = true,
                canOpenSettings = true,
                fullWidth = false,
                canMoveUp = true,
                canMoveDown = true,
            ),
            onEvent = {},
            onDismiss = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun WidgetOptionsContentPreview() {
    DastLauncherTheme {
        WidgetOptionsContent(
            state = WidgetOptionsState(
                uuid = "preview",
                label = "Weather",
                canResize = true,
                canReconfigure = true,
                canOpenSettings = true,
                fullWidth = false,
                canMoveUp = true,
                canMoveDown = true,
            ),
            onEvent = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun WidgetOptionsFixedHeightPreview() {
    DastLauncherTheme {
        WidgetOptionsContent(
            state = WidgetOptionsState(
                uuid = "preview",
                label = "Clock",
                canResize = false,
                canReconfigure = false,
                canOpenSettings = false,
                fullWidth = true,
                fillsScreen = true,
                canMoveUp = false,
                canMoveDown = false,
            ),
            onEvent = {},
        )
    }
}
