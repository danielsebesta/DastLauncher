package dev.sebesta.dastlauncher.feature.glance.clockstyle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSliderRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.DotMatrixClockOptions
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.R

/**
 * The clock-style picker: a sheet with a grid of live previews. A tap on a style applies it; the sheet then closes,
 * except for the dot matrix, whose controls appear under the grid so its dots can be set while the preview above
 * them is still in reach. The settings list offers the same styles by name; these controls live here, with the
 * preview they change.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ClockStyleSheet(
    selected: GlanceClockStyle,
    clock: String,
    onSelect: (GlanceClockStyle) -> Unit,
    onDismiss: () -> Unit,
    dotMatrix: DotMatrixClockOptions = DotMatrixClockOptions(),
    onDotMatrixChange: (DotMatrixClockOptions) -> Unit = {},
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
        ClockStyleSheetContent(
            selected = selected,
            clock = clock,
            onSelect = onSelect,
            dotMatrix = dotMatrix,
            onDotMatrixChange = onDotMatrixChange,
        )
    }
}

/** The sheet body without the modal wrapper, for previews and goldens. */
@Composable
internal fun ClockStyleSheetContent(
    selected: GlanceClockStyle,
    clock: String,
    onSelect: (GlanceClockStyle) -> Unit,
    modifier: Modifier = Modifier,
    dotMatrix: DotMatrixClockOptions = DotMatrixClockOptions(),
    onDotMatrixChange: (DotMatrixClockOptions) -> Unit = {},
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
            text = stringResource(R.string.glance_menu_clock_style),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        ClockStyleGrid(selected = selected, clock = clock, onSelect = onSelect, dotMatrix = dotMatrix)
        if (selected == GlanceClockStyle.DotMatrix) {
            DotMatrixControls(options = dotMatrix.normalized(), onChange = onDotMatrixChange)
        }
    }
}

/** Brightness, dot size, seconds and date for the dot matrix, in the settings rows the rest of the app uses. */
@Composable
private fun DotMatrixControls(
    options: DotMatrixClockOptions,
    onChange: (DotMatrixClockOptions) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
        Text(
            text = stringResource(R.string.glance_clock_style_dot_matrix),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() },
        )
        SegmentedCardGroup {
            item {
                SettingsSliderRow(
                    title = stringResource(R.string.glance_dot_matrix_brightness),
                    value = options.brightnessPercent,
                    valueRange = DotMatrixClockOptions.MIN_BRIGHTNESS_PERCENT..DotMatrixClockOptions.MAX_PERCENT,
                    step = PERCENT_STEP,
                    valueLabel = { stringResource(R.string.glance_dot_matrix_percent, it) },
                    onValueChangeFinished = { onChange(options.copy(brightnessPercent = it)) },
                )
            }
            item {
                SettingsSliderRow(
                    title = stringResource(R.string.glance_dot_matrix_dot_size),
                    value = options.dotSizePercent,
                    valueRange = DotMatrixClockOptions.MIN_DOT_SIZE_PERCENT..DotMatrixClockOptions.MAX_DOT_SIZE_PERCENT,
                    step = PERCENT_STEP,
                    valueLabel = { stringResource(R.string.glance_dot_matrix_percent, it) },
                    onValueChangeFinished = { onChange(options.copy(dotSizePercent = it)) },
                )
            }
            item {
                SettingsSwitchRow(
                    title = stringResource(R.string.glance_dot_matrix_seconds),
                    summary = stringResource(R.string.glance_dot_matrix_seconds_summary),
                    checked = options.showSeconds,
                    onCheckedChange = { onChange(options.copy(showSeconds = it)) },
                )
            }
            item {
                SettingsSwitchRow(
                    title = stringResource(R.string.glance_dot_matrix_date),
                    summary = stringResource(R.string.glance_dot_matrix_date_summary),
                    checked = options.showDate,
                    onCheckedChange = { onChange(options.copy(showDate = it)) },
                )
            }
        }
    }
}

private const val PERCENT_STEP = 5

@Preview(widthDp = 360, heightDp = 900)
@Composable
private fun ClockStyleSheetContentPreview() {
    DastLauncherTheme {
        ClockStyleSheetContent(selected = GlanceClockStyle.TonalTwoLine, clock = "08:45", onSelect = {})
    }
}

@Preview(widthDp = 360, heightDp = 1200)
@Composable
private fun ClockStyleSheetDotMatrixPreview() {
    DastLauncherTheme {
        ClockStyleSheetContent(selected = GlanceClockStyle.DotMatrix, clock = "08:45", onSelect = {})
    }
}
